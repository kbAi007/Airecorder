package com.example.myapplication.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.myapplication.data.dao.RecordingDao
import com.example.myapplication.data.dao.UserDao
import com.example.myapplication.data.entity.Recording
import com.example.myapplication.data.entity.User

@Database(
    entities = [User::class, Recording::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recordingDao(): RecordingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "voice_recorder_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
