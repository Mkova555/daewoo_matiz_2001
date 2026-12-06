package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        VehicleProfileEntity::class,
        MaintenanceTaskEntity::class,
        ServiceLogEntity::class,
        GaragePhotoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MatizDatabase : RoomDatabase() {
    abstract fun matizDao(): MatizDao

    companion object {
        @Volatile
        private var INSTANCE: MatizDatabase? = null

        fun getInstance(context: Context): MatizDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MatizDatabase::class.java,
                    "matiz_2001_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
