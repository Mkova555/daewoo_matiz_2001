package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EncyclopediaData
import com.example.data.EncyclopediaMatch
import com.example.data.MatizDefaults
import com.example.data.MatizRepository
import com.example.data.TaskWithStatus
import com.example.data.local.GaragePhotoEntity
import com.example.data.local.MaintenanceTaskEntity
import com.example.data.local.MatizDatabase
import com.example.data.local.ServiceLogEntity
import com.example.data.local.VehicleProfileEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String, val label: String) {
    OVERVIEW("overview", "Pregled"),
    REMINDERS("reminders", "Podsjetnici"),
    ENCYCLOPEDIA("encyclopedia", "Enciklopedija"),
    LOGBOOK("logbook", "Dnevnik")
}

data class GlobalSearchResult(
    val chapters: List<EncyclopediaMatch> = emptyList(),
    val tasks: List<TaskWithStatus> = emptyList(),
    val logs: List<ServiceLogEntity> = emptyList()
)

data class MatizUiState(
    val profile: VehicleProfileEntity = MatizDefaults.defaultProfile(),
    val tasks: List<TaskWithStatus> = emptyList(),
    val dueTasks: List<TaskWithStatus> = emptyList(),
    val logs: List<ServiceLogEntity> = emptyList(),
    val totalLogCost: Double = 0.0,
    val photos: List<GaragePhotoEntity> = emptyList(),
    val activeTab: AppTab = AppTab.OVERVIEW,
    val reminderCategoryFilter: String = "Sve",
    val encQuery: String = "",
    val encCategory: String = "Sve",
    val expandedChapterId: String? = "engine",
    val encMatches: List<EncyclopediaMatch> = EncyclopediaData.search("", "Sve"),
    val isLoaded: Boolean = false
)

class MatizViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MatizRepository(
        dao = MatizDatabase.getInstance(application).matizDao(),
        context = application
    )

    private val _activeTab = MutableStateFlow(AppTab.OVERVIEW)
    private val _reminderCategoryFilter = MutableStateFlow("Sve")
    private val _encQuery = MutableStateFlow("")
    private val _encCategory = MutableStateFlow("Sve")
    private val _expandedChapterId = MutableStateFlow<String?>("engine")
    private val _isLoaded = MutableStateFlow(false)

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isLoaded.value = true
        }
    }

    private val encyclopediaState = combine(
        _encQuery,
        _encCategory,
        _expandedChapterId
    ) { query, cat, expandedId ->
        Triple(query, cat, expandedId)
    }

    private val uiFilters = combine(
        _activeTab,
        _reminderCategoryFilter,
        encyclopediaState,
        _isLoaded
    ) { tab, remCat, encTriple, loaded ->
        FilterBundle(
            activeTab = tab,
            reminderCategory = remCat,
            encQuery = encTriple.first,
            encCategory = encTriple.second,
            expandedChapterId = encTriple.third,
            isLoaded = loaded
        )
    }

    val uiState: StateFlow<MatizUiState> = combine(
        repository.profileFlow,
        repository.tasksFlow,
        repository.logsFlow,
        repository.photosFlow,
        uiFilters
    ) { profile, tasks, logs, photos, filters ->
        val taskWithStatusList = tasks.map { task ->
            TaskWithStatus(
                task = task,
                status = MatizRepository.computeTaskStatus(task, profile.currentKm)
            )
        }
        val dueList = taskWithStatusList.filter { it.status.isDue }
        val matches = EncyclopediaData.search(filters.encQuery, filters.encCategory)
        val effectiveExpanded = if (
            filters.encQuery.isNotBlank() &&
            matches.isNotEmpty() &&
            matches.none { it.chapter.id == filters.expandedChapterId }
        ) {
            matches.first().chapter.id
        } else {
            filters.expandedChapterId
        }

        MatizUiState(
            profile = profile,
            tasks = taskWithStatusList,
            dueTasks = dueList,
            logs = logs,
            totalLogCost = logs.sumOf { it.cost },
            photos = photos,
            activeTab = filters.activeTab,
            reminderCategoryFilter = filters.reminderCategory,
            encQuery = filters.encQuery,
            encCategory = filters.encCategory,
            expandedChapterId = effectiveExpanded,
            encMatches = matches,
            isLoaded = filters.isLoaded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MatizUiState()
    )

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectReminderCategory(category: String) {
        _reminderCategoryFilter.value = category
    }

    fun updateEncQuery(query: String) {
        _encQuery.value = query
    }

    fun selectEncCategory(category: String) {
        _encCategory.value = category
    }

    fun toggleChapterExpanded(chapterId: String) {
        _expandedChapterId.value = if (_expandedChapterId.value == chapterId) null else chapterId
    }

    fun resetEncyclopediaFilters() {
        _encQuery.value = ""
        _encCategory.value = "Sve"
    }

    fun jumpToEncyclopediaChapter(query: String, chapterId: String) {
        _encQuery.value = query
        _encCategory.value = "Sve"
        _expandedChapterId.value = chapterId
        _activeTab.value = AppTab.ENCYCLOPEDIA
    }

    fun updateProfile(currentKm: Int, plateNumber: String, vinNumber: String) {
        viewModelScope.launch {
            repository.updateProfile(currentKm, plateNumber, vinNumber)
            _snackbarMessage.emit("Podaci vozila su spremljeni.")
        }
    }

    fun completeTask(task: MaintenanceTaskEntity, cost: Double, notes: String) {
        viewModelScope.launch {
            repository.completeTask(task, cost, notes)
            _snackbarMessage.emit("Zapisano u dnevnik: ${task.title}")
        }
    }

    fun addTask(
        title: String,
        category: String,
        intervalDays: Int?,
        intervalKm: Int?,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addTask(title, category, intervalDays, intervalKm, notes)
            _snackbarMessage.emit("Dodan podsjetnik: $title")
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repository.deleteTask(id)
            _snackbarMessage.emit("Podsjetnik uklonjen.")
        }
    }

    fun addManualLog(title: String, km: Int, cost: Double, notes: String) {
        viewModelScope.launch {
            repository.addManualLog(title, km, cost, notes)
            _snackbarMessage.emit("Servisni zapis spremljen.")
        }
    }

    fun deleteLog(id: String) {
        viewModelScope.launch {
            repository.deleteLog(id)
            _snackbarMessage.emit("Zapis iz dnevnika obrisan.")
        }
    }

    fun savePickedPhoto(uri: Uri) {
        viewModelScope.launch {
            val ok = repository.savePickedPhoto(uri)
            _snackbarMessage.emit(
                if (ok) "Fotografija spremljena u galeriju."
                else "Nije moguće učitati odabranu sliku."
            )
        }
    }

    fun deletePhoto(photo: GaragePhotoEntity) {
        viewModelScope.launch {
            repository.deletePhoto(photo)
            _snackbarMessage.emit("Fotografija uklonjena.")
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val ok = repository.importBackupJson(rawJson)
            _snackbarMessage.emit(
                if (ok) "Podaci uspješno učitani iz sigurnosne kopije!"
                else "Neispravna backup JSON datoteka."
            )
        }
    }

    fun runGlobalSearch(query: String): GlobalSearchResult {
        val clean = EncyclopediaData.normalizeCroatian(query.trim())
        if (clean.isEmpty()) return GlobalSearchResult()
        val state = uiState.value
        val chHits = EncyclopediaData.search(query, "Sve")
        val tHits = state.tasks.filter {
            val haystack = EncyclopediaData.normalizeCroatian("${it.task.title} ${it.task.notes} ${it.task.category}")
            haystack.contains(clean)
        }
        val lHits = state.logs.filter {
            val haystack = EncyclopediaData.normalizeCroatian("${it.title} ${it.notes} ${it.date}")
            haystack.contains(clean)
        }
        return GlobalSearchResult(chapters = chHits, tasks = tHits, logs = lHits)
    }

    private data class FilterBundle(
        val activeTab: AppTab,
        val reminderCategory: String,
        val encQuery: String,
        val encCategory: String,
        val expandedChapterId: String?,
        val isLoaded: Boolean
    )
}
