package com.example.myapplication.di

import android.content.Context
import com.example.myapplication.audio.AudioFileManager
import com.example.myapplication.data.dao.RecordingDao
import com.example.myapplication.data.dao.UserDao
import com.example.myapplication.data.database.AppDatabase
import com.example.myapplication.data.repository.VoiceRecorderRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideRecordingDao(database: AppDatabase): RecordingDao {
        return database.recordingDao()
    }

    @Provides
    @Singleton
    fun provideVoiceRecorderRepository(
        userDao: UserDao,
        recordingDao: RecordingDao
    ): VoiceRecorderRepository {
        return VoiceRecorderRepository(userDao, recordingDao)
    }

    @Provides
    @Singleton
    fun provideAudioFileManager(@ApplicationContext context: Context): AudioFileManager {
        return AudioFileManager(context)
    }
}
