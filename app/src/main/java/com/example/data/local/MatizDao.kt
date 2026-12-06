package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatizDao {
    @Query("SELECT * FROM vehicle_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<VehicleProfileEntity?>

    @Query("SELECT * FROM vehicle_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): VehicleProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: VehicleProfileEntity)

    @Query("SELECT * FROM maintenance_tasks ORDER BY sortOrder ASC, title ASC")
    fun observeTasks(): Flow<List<MaintenanceTaskEntity>>

    @Query("SELECT * FROM maintenance_tasks ORDER BY sortOrder ASC, title ASC")
    suspend fun getTasksOnce(): List<MaintenanceTaskEntity>

    @Query("SELECT COUNT(*) FROM maintenance_tasks")
    suspend fun getTaskCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: MaintenanceTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(tasks: List<MaintenanceTaskEntity>)

    @Query("DELETE FROM maintenance_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)

    @Query("DELETE FROM maintenance_tasks")
    suspend fun clearAllTasks()

    @Query("SELECT * FROM service_logs ORDER BY createdAt DESC, date DESC")
    fun observeLogs(): Flow<List<ServiceLogEntity>>

    @Query("SELECT * FROM service_logs ORDER BY createdAt DESC, date DESC")
    suspend fun getLogsOnce(): List<ServiceLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ServiceLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<ServiceLogEntity>)

    @Query("DELETE FROM service_logs WHERE id = :id")
    suspend fun deleteLogById(id: String)

    @Query("DELETE FROM service_logs")
    suspend fun clearAllLogs()

    @Query("SELECT * FROM garage_photos ORDER BY createdAt DESC")
    fun observePhotos(): Flow<List<GaragePhotoEntity>>

    @Query("SELECT * FROM garage_photos ORDER BY createdAt DESC")
    suspend fun getPhotosOnce(): List<GaragePhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: GaragePhotoEntity)

    @Query("DELETE FROM garage_photos WHERE id = :id")
    suspend fun deletePhotoById(id: String)

    @Query("DELETE FROM garage_photos")
    suspend fun clearAllPhotos()
}
