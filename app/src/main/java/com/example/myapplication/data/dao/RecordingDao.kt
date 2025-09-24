package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.entity.Recording
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordingDao {
    @Query("SELECT * FROM recordings WHERE userId = :userId ORDER BY createdAt DESC")
    fun getRecordingsByUserId(userId: Long): Flow<List<Recording>>

    @Query("SELECT * FROM recordings WHERE id = :recordingId")
    suspend fun getRecordingById(recordingId: Long): Recording?

    @Insert
    suspend fun insertRecording(recording: Recording): Long

    @Update
    suspend fun updateRecording(recording: Recording)

    @Delete
    suspend fun deleteRecording(recording: Recording)

    @Query("SELECT COUNT(*) FROM recordings WHERE userId = :userId")
    suspend fun getRecordingCountForUser(userId: Long): Int

    @Query("DELETE FROM recordings WHERE userId = :userId")
    suspend fun deleteAllRecordingsForUser(userId: Long)
}
