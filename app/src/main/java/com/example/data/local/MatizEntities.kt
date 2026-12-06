package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicle_profile")
data class VehicleProfileEntity(
    @PrimaryKey val id: Int = 1,
    val modelName: String,
    val engineSpec: String,
    val plateNumber: String,
    val vinNumber: String,
    val currentKm: Int
)

@Entity(tableName = "maintenance_tasks")
data class MaintenanceTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val intervalDays: Int?,
    val intervalKm: Int?,
    val lastDoneDate: String,
    val lastDoneKm: Int,
    val notes: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "service_logs")
data class ServiceLogEntity(
    @PrimaryKey val id: String,
    val date: String,
    val km: Int,
    val title: String,
    val cost: Double,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "garage_photos")
data class GaragePhotoEntity(
    @PrimaryKey val id: String,
    val filePath: String,
    val caption: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
