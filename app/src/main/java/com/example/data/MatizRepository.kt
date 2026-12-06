package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.data.local.GaragePhotoEntity
import com.example.data.local.MaintenanceTaskEntity
import com.example.data.local.MatizDao
import com.example.data.local.ServiceLogEntity
import com.example.data.local.VehicleProfileEntity
import com.example.util.DateHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class TaskStatus(
    val daysRemaining: Int?,
    val kmRemaining: Int?,
    val isDue: Boolean
)

data class TaskWithStatus(
    val task: MaintenanceTaskEntity,
    val status: TaskStatus
)

class MatizRepository(
    private val dao: MatizDao,
    private val context: Context
) {
    val profileFlow: Flow<VehicleProfileEntity> =
        dao.observeProfile().map { it ?: MatizDefaults.defaultProfile() }

    val tasksFlow: Flow<List<MaintenanceTaskEntity>> = dao.observeTasks()
    val logsFlow: Flow<List<ServiceLogEntity>> = dao.observeLogs()
    val photosFlow: Flow<List<GaragePhotoEntity>> = dao.observePhotos()

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(MatizDefaults.defaultProfile())
            }
            if (dao.getTaskCount() == 0) {
                dao.upsertTasks(MatizDefaults.defaultTasks())
            }
        }
    }

    suspend fun updateProfile(currentKm: Int, plateNumber: String, vinNumber: String) {
        withContext(Dispatchers.IO) {
            val existing = dao.getProfileOnce() ?: MatizDefaults.defaultProfile()
            dao.upsertProfile(
                existing.copy(
                    currentKm = currentKm,
                    plateNumber = plateNumber.ifBlank { existing.plateNumber },
                    vinNumber = vinNumber.ifBlank { existing.vinNumber }
                )
            )
        }
    }

    suspend fun addTask(
        title: String,
        category: String,
        intervalDays: Int?,
        intervalKm: Int?,
        notes: String
    ) {
        withContext(Dispatchers.IO) {
            val profile = dao.getProfileOnce() ?: MatizDefaults.defaultProfile()
            val task = MaintenanceTaskEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                category = category,
                intervalDays = intervalDays,
                intervalKm = intervalKm,
                lastDoneDate = DateHelper.todayIso(),
                lastDoneKm = profile.currentKm,
                notes = notes.trim(),
                sortOrder = (dao.getTaskCount() + 1)
            )
            dao.upsertTask(task)
        }
    }

    suspend fun completeTask(task: MaintenanceTaskEntity, cost: Double, notes: String) {
        withContext(Dispatchers.IO) {
            val profile = dao.getProfileOnce() ?: MatizDefaults.defaultProfile()
            val today = DateHelper.todayIso()
            dao.upsertTask(
                task.copy(
                    lastDoneDate = today,
                    lastDoneKm = profile.currentKm
                )
            )
            val log = ServiceLogEntity(
                id = UUID.randomUUID().toString(),
                date = today,
                km = profile.currentKm,
                title = task.title,
                cost = cost,
                notes = notes.trim(),
                createdAt = System.currentTimeMillis()
            )
            dao.insertLog(log)
        }
    }

    suspend fun addManualLog(title: String, km: Int, cost: Double, notes: String) {
        withContext(Dispatchers.IO) {
            val log = ServiceLogEntity(
                id = UUID.randomUUID().toString(),
                date = DateHelper.todayIso(),
                km = km,
                title = title.trim(),
                cost = cost,
                notes = notes.trim(),
                createdAt = System.currentTimeMillis()
            )
            dao.insertLog(log)
        }
    }

    suspend fun deleteTask(id: String) {
        withContext(Dispatchers.IO) {
            dao.deleteTaskById(id)
        }
    }

    suspend fun deleteLog(id: String) {
        withContext(Dispatchers.IO) {
            dao.deleteLogById(id)
        }
    }

    suspend fun savePickedPhoto(uri: Uri, caption: String = ""): Boolean = withContext(Dispatchers.IO) {
        try {
            val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext false
            val original = input.use { BitmapFactory.decodeStream(it) } ?: return@withContext false
            val scaled = scaleBitmapDown(original, 1080)
            val id = UUID.randomUUID().toString()
            val destFile = File(photosDir, "matiz_$id.jpg")
            FileOutputStream(destFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }
            if (scaled !== original) scaled.recycle()
            original.recycle()

            dao.insertPhoto(
                GaragePhotoEntity(
                    id = id,
                    filePath = destFile.absolutePath,
                    caption = caption.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deletePhoto(photo: GaragePhotoEntity) {
        withContext(Dispatchers.IO) {
            runCatching { File(photo.filePath).delete() }
            dao.deletePhotoById(photo.id)
        }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val profile = dao.getProfileOnce() ?: MatizDefaults.defaultProfile()
        val tasks = dao.getTasksOnce()
        val logs = dao.getLogsOnce()
        val photos = dao.getPhotosOnce()

        val root = JSONObject()
        root.put("profile", JSONObject().apply {
            put("modelName", profile.modelName)
            put("engineSpec", profile.engineSpec)
            put("plateNumber", profile.plateNumber)
            put("vinNumber", profile.vinNumber)
            put("currentKm", profile.currentKm)
        })

        val tasksArr = JSONArray()
        tasks.forEach { t ->
            tasksArr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("category", t.category)
                put("intervalDays", t.intervalDays ?: JSONObject.NULL)
                put("intervalKm", t.intervalKm ?: JSONObject.NULL)
                put("lastDoneDate", t.lastDoneDate)
                put("lastDoneKm", t.lastDoneKm)
                put("notes", t.notes)
            })
        }
        root.put("tasks", tasksArr)

        val logsArr = JSONArray()
        logs.forEach { l ->
            logsArr.put(JSONObject().apply {
                put("id", l.id)
                put("date", l.date)
                put("km", l.km)
                put("title", l.title)
                put("cost", l.cost)
                put("notes", l.notes)
            })
        }
        root.put("logs", logsArr)

        val photosArr = JSONArray()
        photos.forEach { p ->
            val file = File(p.filePath)
            if (file.exists()) {
                val bytes = file.readBytes()
                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                photosArr.put("data:image/jpeg;base64,$b64")
            }
        }
        root.put("photos", photosArr)

        root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(rawJson)
            val pObj = root.optJSONObject("profile") ?: return@withContext false
            val tasksArr = root.optJSONArray("tasks") ?: return@withContext false

            val defaultProfile = MatizDefaults.defaultProfile()
            val profile = VehicleProfileEntity(
                id = 1,
                modelName = pObj.optString("modelName", defaultProfile.modelName),
                engineSpec = pObj.optString("engineSpec", defaultProfile.engineSpec),
                plateNumber = pObj.optString("plateNumber", defaultProfile.plateNumber),
                vinNumber = pObj.optString("vinNumber", defaultProfile.vinNumber),
                currentKm = pObj.optInt("currentKm", defaultProfile.currentKm)
            )

            val parsedTasks = mutableListOf<MaintenanceTaskEntity>()
            for (i in 0 until tasksArr.length()) {
                val tObj = tasksArr.optJSONObject(i) ?: continue
                parsedTasks.add(
                    MaintenanceTaskEntity(
                        id = tObj.optString("id", UUID.randomUUID().toString()),
                        title = tObj.optString("title", "Podsjetnik"),
                        category = tObj.optString("category", "Servis i mehanika"),
                        intervalDays = if (tObj.isNull("intervalDays")) null else tObj.optInt("intervalDays"),
                        intervalKm = if (tObj.isNull("intervalKm")) null else tObj.optInt("intervalKm"),
                        lastDoneDate = tObj.optString("lastDoneDate", DateHelper.todayIso()),
                        lastDoneKm = tObj.optInt("lastDoneKm", profile.currentKm),
                        notes = tObj.optString("notes", ""),
                        sortOrder = i + 1
                    )
                )
            }

            val parsedLogs = mutableListOf<ServiceLogEntity>()
            val logsArr = root.optJSONArray("logs")
            if (logsArr != null) {
                for (i in 0 until logsArr.length()) {
                    val lObj = logsArr.optJSONObject(i) ?: continue
                    parsedLogs.add(
                        ServiceLogEntity(
                            id = lObj.optString("id", UUID.randomUUID().toString()),
                            date = lObj.optString("date", DateHelper.todayIso()),
                            km = lObj.optInt("km", profile.currentKm),
                            title = lObj.optString("title", "Servis"),
                            cost = lObj.optDouble("cost", 0.0),
                            notes = lObj.optString("notes", ""),
                            createdAt = System.currentTimeMillis() - i
                        )
                    )
                }
            }

            dao.upsertProfile(profile)
            dao.clearAllTasks()
            dao.upsertTasks(parsedTasks)
            dao.clearAllLogs()
            if (parsedLogs.isNotEmpty()) {
                dao.insertLogs(parsedLogs)
            }

            val photosArr = root.optJSONArray("photos")
            if (photosArr != null && photosArr.length() > 0) {
                val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
                dao.clearAllPhotos()
                for (i in 0 until photosArr.length()) {
                    val dataUrl = photosArr.optString(i, "")
                    val base64Part = dataUrl.substringAfter("base64,", "")
                    if (base64Part.isNotEmpty()) {
                        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                        val id = UUID.randomUUID().toString()
                        val destFile = File(photosDir, "matiz_$id.jpg")
                        FileOutputStream(destFile).use { it.write(bytes) }
                        dao.insertPhoto(
                            GaragePhotoEntity(
                                id = id,
                                filePath = destFile.absolutePath,
                                createdAt = System.currentTimeMillis() - i
                            )
                        )
                    }
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimension && h <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / maxOf(w, h).toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    companion object {
        fun computeTaskStatus(
            task: MaintenanceTaskEntity,
            currentKm: Int,
            todayIso: String = DateHelper.todayIso()
        ): TaskStatus {
            val daysRem = task.intervalDays?.let { interval ->
                DateHelper.daysBetween(todayIso, DateHelper.addDays(task.lastDoneDate, interval))
            }
            val kmRem = task.intervalKm?.let { interval ->
                (task.lastDoneKm + interval) - currentKm
            }
            val warnDays = if (task.category.contains("Tehni", ignoreCase = true)) 14 else 5
            val isDue = (daysRem != null && daysRem <= warnDays) || (kmRem != null && kmRem <= 500)
            return TaskStatus(daysRemaining = daysRem, kmRemaining = kmRem, isDue = isDue)
        }
    }
}
