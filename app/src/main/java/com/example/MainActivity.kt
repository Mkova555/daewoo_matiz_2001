package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.GaragePhotoEntity
import com.example.data.local.MaintenanceTaskEntity
import com.example.ui.AppTab
import com.example.ui.MatizViewModel
import com.example.ui.components.AddManualLogDialog
import com.example.ui.components.AddTaskDialog
import com.example.ui.components.CompleteTaskDialog
import com.example.ui.components.DueSummaryDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.GlobalSearchDialog
import com.example.ui.components.PhotoPreviewDialog
import com.example.ui.screens.EncyclopediaScreen
import com.example.ui.screens.LogbookScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.theme.Matiz2001Theme
import com.example.util.DateHelper
import com.example.util.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Matiz2001Theme {
                MatizApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatizApp(viewModel: MatizViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showEditProfile by remember { mutableStateOf(false) }
    var taskToComplete by remember { mutableStateOf<MaintenanceTaskEntity?>(null) }
    var showAddTask by remember { mutableStateOf(false) }
    var showAddManualLog by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var showDueSummary by remember { mutableStateOf(false) }
    var photoToPreview by remember { mutableStateOf<GaragePhotoEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.savePickedPhoto(uri)
        }
    }

    // SAF Export JSON Backup
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }.isSuccess
                }
                snackbarHostState.showSnackbar(
                    if (ok) "Sigurnosna kopija spremljena."
                    else "Greška pri spremanju kopije."
                )
            }
        }
    }

    // SAF Import JSON Backup
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                            it.readText()
                        }
                    }.getOrNull()
                }
                if (raw != null) {
                    viewModel.importBackupJson(raw)
                } else {
                    snackbarHostState.showSnackbar("Nije moguće pročitati odabranu datoteku.")
                }
            }
        }
    }

    // Runtime notification permission for Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            NotificationHelper.showDueTasksNotification(
                context = context,
                dueTitles = uiState.dueTasks.map { it.task.title }
            )
        }
        showDueSummary = true
    }

    val hasAnyModal = showEditProfile ||
        taskToComplete != null ||
        showAddTask ||
        showAddManualLog ||
        showGlobalSearch ||
        showDueSummary ||
        photoToPreview != null

    BackHandler(enabled = hasAnyModal || uiState.activeTab != AppTab.OVERVIEW) {
        when {
            photoToPreview != null -> photoToPreview = null
            showGlobalSearch -> showGlobalSearch = false
            showDueSummary -> showDueSummary = false
            showEditProfile -> showEditProfile = false
            taskToComplete != null -> taskToComplete = null
            showAddTask -> showAddTask = false
            showAddManualLog -> showAddManualLog = false
            uiState.activeTab != AppTab.OVERVIEW -> viewModel.selectTab(AppTab.OVERVIEW)
        }
    }

    val dueCount = uiState.dueTasks.size

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Daewoo Matiz 2001",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    actions = {
                        IconButton(
                            onClick = { showGlobalSearch = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Pretraži sve"
                            )
                        }
                        IconButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                } else {
                                    NotificationHelper.showDueTasksNotification(
                                        context = context,
                                        dueTitles = uiState.dueTasks.map { it.task.title }
                                    )
                                    showDueSummary = true
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (dueCount > 0) {
                                        Badge(containerColor = Color(0xFFFF5252)) {
                                            Text(dueCount.toString(), color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Podsjetnici"
                                )
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                AnimatedVisibility(visible = uiState.activeTab == AppTab.REMINDERS) {
                    FloatingActionButton(
                        onClick = { showAddTask = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("fab_add_task")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Dodaj podsjetnik"
                        )
                    }
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab = tab, selected = selected) },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab = tab, selected = selected) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                when (uiState.activeTab) {
                    AppTab.OVERVIEW -> OverviewScreen(
                        uiState = uiState,
                        onEditProfile = { showEditProfile = true },
                        onOpenEncyclopedia = { viewModel.selectTab(AppTab.ENCYCLOPEDIA) },
                        onOpenReminders = { viewModel.selectTab(AppTab.REMINDERS) },
                        onCompleteDueTask = { task -> taskToComplete = task },
                        onExportBackup = {
                            exportLauncher.launch("matiz-2001-backup-${DateHelper.todayIso()}.json")
                        },
                        onImportBackup = {
                            importLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        modifier = Modifier.weight(1f)
                    )

                    AppTab.REMINDERS -> RemindersScreen(
                        uiState = uiState,
                        onSelectCategory = viewModel::selectReminderCategory,
                        onCompleteTask = { task -> taskToComplete = task },
                        onDeleteTask = viewModel::deleteTask,
                        modifier = Modifier.weight(1f)
                    )

                    AppTab.ENCYCLOPEDIA -> EncyclopediaScreen(
                        uiState = uiState,
                        onQueryChange = viewModel::updateEncQuery,
                        onCategorySelect = viewModel::selectEncCategory,
                        onToggleChapter = viewModel::toggleChapterExpanded,
                        onResetFilters = viewModel::resetEncyclopediaFilters,
                        modifier = Modifier.weight(1f)
                    )

                    AppTab.LOGBOOK -> LogbookScreen(
                        uiState = uiState,
                        onAddPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onPreviewPhoto = { photo -> photoToPreview = photo },
                        onDeletePhoto = viewModel::deletePhoto,
                        onAddManualLog = { showAddManualLog = true },
                        onDeleteLog = viewModel::deleteLog,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showEditProfile) {
        EditProfileDialog(
            profile = uiState.profile,
            onDismiss = { showEditProfile = false },
            onSave = { km, plate, vin ->
                viewModel.updateProfile(km, plate, vin)
                showEditProfile = false
            }
        )
    }

    taskToComplete?.let { task ->
        CompleteTaskDialog(
            task = task,
            currentKm = uiState.profile.currentKm,
            onDismiss = { taskToComplete = null },
            onConfirm = { cost, notes ->
                viewModel.completeTask(task, cost, notes)
                taskToComplete = null
            }
        )
    }

    if (showAddTask) {
        AddTaskDialog(
            onDismiss = { showAddTask = false },
            onAdd = { title, cat, days, km, notes ->
                viewModel.addTask(title, cat, days, km, notes)
                showAddTask = false
            }
        )
    }

    if (showAddManualLog) {
        AddManualLogDialog(
            currentKm = uiState.profile.currentKm,
            onDismiss = { showAddManualLog = false },
            onAdd = { title, km, cost, notes ->
                viewModel.addManualLog(title, km, cost, notes)
                showAddManualLog = false
            }
        )
    }

    if (showGlobalSearch) {
        GlobalSearchDialog(
            onDismiss = { showGlobalSearch = false },
            onSearch = viewModel::runGlobalSearch,
            onSelectChapter = { q, chId ->
                showGlobalSearch = false
                viewModel.jumpToEncyclopediaChapter(q, chId)
            },
            onOpenReminders = {
                showGlobalSearch = false
                viewModel.selectTab(AppTab.REMINDERS)
            },
            onOpenLogbook = {
                showGlobalSearch = false
                viewModel.selectTab(AppTab.LOGBOOK)
            }
        )
    }

    if (showDueSummary) {
        DueSummaryDialog(
            dueTasks = uiState.dueTasks,
            onDismiss = { showDueSummary = false },
            onOpenReminders = {
                showDueSummary = false
                viewModel.selectTab(AppTab.REMINDERS)
            }
        )
    }

    photoToPreview?.let { photo ->
        PhotoPreviewDialog(
            photo = photo,
            onDismiss = { photoToPreview = null },
            onDelete = {
                viewModel.deletePhoto(photo)
                photoToPreview = null
            }
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.OVERVIEW -> if (selected) Icons.Rounded.DirectionsCar else Icons.Outlined.DirectionsCar
        AppTab.REMINDERS -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
        AppTab.ENCYCLOPEDIA -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
        AppTab.LOGBOOK -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    }
    Icon(imageVector = icon, contentDescription = tab.label)
}
