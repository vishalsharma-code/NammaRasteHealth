package com.nammaraste.health.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nammaraste.health.data.local.entity.Road
import com.nammaraste.health.data.local.entity.DamageReport
import com.nammaraste.health.data.local.entity.MaintenanceLog
import com.nammaraste.health.data.local.entity.User

@Database(entities = [Road::class, DamageReport::class, MaintenanceLog::class, User::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun roadDao(): RoadDao
    abstract fun damageReportDao(): DamageReportDao
    abstract fun maintenanceLogDao(): MaintenanceLogDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "namma_raste_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
