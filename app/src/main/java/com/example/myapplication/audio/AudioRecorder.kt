package com.example.myapplication.audio

import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRecorder @Inject constructor() {
    
    companion object {
        private const val TAG = "AudioRecorder"
    }

    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false
    private var recordingStartTime: Long = 0L

    private val _recordingState = MutableStateFlow(RecordingState.IDLE)
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()

    private val _recordingDuration = MutableStateFlow(0L)
    val recordingDuration: StateFlow<Long> = _recordingDuration.asStateFlow()

    suspend fun startRecording(filePath: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (isRecording) {
                return@withContext Result.failure(Exception("Already recording"))
            }

            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96000) // 96 kbps
                setAudioSamplingRate(44100) // 44.1 kHz
                setOutputFile(filePath)
                
                prepare()
                start()
            }

            isRecording = true
            recordingStartTime = System.currentTimeMillis()
            _recordingState.value = RecordingState.RECORDING
            _recordingDuration.value = 0L

            Log.d(TAG, "Recording started to: $filePath")
            Result.success(Unit)

        } catch (e: IOException) {
            Log.e(TAG, "Failed to start recording", e)
            cleanup()
            Result.failure(e)
        } catch (e: IllegalStateException) {
            Log.e(TAG, "Failed to start recording - illegal state", e)
            cleanup()
            Result.failure(e)
        }
    }

    suspend fun stopRecording(): Result<Long> = withContext(Dispatchers.IO) {
        try {
            if (!isRecording) {
                return@withContext Result.failure(Exception("Not currently recording"))
            }

            mediaRecorder?.apply {
                stop()
                release()
            }

            val duration = System.currentTimeMillis() - recordingStartTime
            cleanup()

            Log.d(TAG, "Recording stopped. Duration: ${duration}ms")
            Result.success(duration)

        } catch (e: RuntimeException) {
            Log.e(TAG, "Failed to stop recording", e)
            cleanup()
            Result.failure(e)
        }
    }

    private fun cleanup() {
        try {
            mediaRecorder?.release()
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing MediaRecorder", e)
        }
        
        mediaRecorder = null
        isRecording = false
        _recordingState.value = RecordingState.IDLE
        _recordingDuration.value = 0L
    }

    fun getCurrentDuration(): Long {
        return if (isRecording) {
            System.currentTimeMillis() - recordingStartTime
        } else {
            0L
        }
    }

    fun isCurrentlyRecording(): Boolean = isRecording
}

enum class RecordingState {
    IDLE,
    RECORDING
}
