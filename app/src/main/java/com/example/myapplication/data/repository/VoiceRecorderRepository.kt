package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.RecordingDao
import com.example.myapplication.data.dao.UserDao
import com.example.myapplication.data.entity.Recording
import com.example.myapplication.data.entity.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceRecorderRepository @Inject constructor(
    private val userDao: UserDao,
    private val recordingDao: RecordingDao
) {
    // User operations
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    
    suspend fun getUserById(userId: Long): User? = userDao.getUserById(userId)
    
    suspend fun insertUser(user: User): Long = userDao.insertUser(user)
    
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    
    suspend fun deleteUser(user: User) = userDao.deleteUser(user)
    
    suspend fun getUserCount(): Int = userDao.getUserCount()

    // Recording operations
    fun getRecordingsByUserId(userId: Long): Flow<List<Recording>> = 
        recordingDao.getRecordingsByUserId(userId)
    
    suspend fun getRecordingById(recordingId: Long): Recording? = 
        recordingDao.getRecordingById(recordingId)
    
    suspend fun insertRecording(recording: Recording): Long = 
        recordingDao.insertRecording(recording)
    
    suspend fun updateRecording(recording: Recording) = 
        recordingDao.updateRecording(recording)
    
    suspend fun deleteRecording(recording: Recording) = 
        recordingDao.deleteRecording(recording)
    
    suspend fun getRecordingCountForUser(userId: Long): Int = 
        recordingDao.getRecordingCountForUser(userId)
    
    suspend fun deleteAllRecordingsForUser(userId: Long) = 
        recordingDao.deleteAllRecordingsForUser(userId)
}
