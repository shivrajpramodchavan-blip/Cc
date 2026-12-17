package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ScanLogEntity::class], version = 1, exportSchema = false)
abstract class SafeCheckDatabase : RoomDatabase() {
    abstract fun scanLogDao(): ScanLogDao

    companion object {
        @Volatile
        private var INSTANCE: SafeCheckDatabase? = null

        fun getInstance(context: Context): SafeCheckDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SafeCheckDatabase::class.java,
                    "safecheck_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
