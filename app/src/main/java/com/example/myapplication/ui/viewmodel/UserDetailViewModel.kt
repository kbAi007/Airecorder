package com.example.myapplication.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.audio.AudioFileManager
import com.example.myapplication.audio.AudioPlayer
import com.example.myapplication.audio.AudioRecorder
import com.example.myapplication.audio.PlaybackState
import com.example.myapplication.audio.RecordingState
import com.example.myapplication.data.entity.Recording
import com.example.myapplication.data.entity.User
import com.example.myapplication.data.repository.VoiceRecorderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val repository: VoiceRecorderRepository,
    private val audioRecorder: AudioRecorder,
    private val audioPlayer: AudioPlayer,
    private val audioFileManager: AudioFileManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserDetailUiState())
    val uiState: StateFlow<UserDetailUiState> = _uiState.asStateFlow()

    private var currentUser: User? = null

    fun initialize(userId: Long) {
        currentUser = User(id = userId, name = "")
        loadUserAndRecordings(userId)
        observeRecordingState()
        observePlaybackState()
    }

    private fun loadUserAndRecordings(userId: Long) {
        viewModelScope.launch {
            try {
                val user = repository.getUserById(userId)
                if (user != null) {
                    currentUser = user
                    _uiState.value = _uiState.value.copy(user = user)
                    
                    repository.getRecordingsByUserId(userId).collect { recordings ->
                        _uiState.value = _uiState.value.copy(recordings = recordings)
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "User not found"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to load user data: ${e.message}"
                )
            }
        }
    }

    private fun observeRecordingState() {
        viewModelScope.launch {
            combine(
                audioRecorder.recordingState,
                audioRecorder.recordingDuration
            ) { state, duration ->
                _uiState.value = _uiState.value.copy(
                    isRecording = state == RecordingState.RECORDING,
                    recordingDuration = duration
                )
            }.collect { }
        }
    }

    private fun observePlaybackState() {
        viewModelScope.launch {
            audioPlayer.playbackState.collect { state ->
                _uiState.value = _uiState.value.copy(
                    playbackState = state,
                    isPlaying = state == PlaybackState.PLAYING
                )
            }
        }
    }

    fun updateRecordingName(name: String) {
        _uiState.value = _uiState.value.copy(recordingName = name)
    }

    fun startRecording() {
        val name = _uiState.value.recordingName.trim()
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter a recording name"
            )
            return
        }

        val user = currentUser ?: return
        val sanitizedFilename = audioFileManager.sanitizeFilename(name)
        val filePath = audioFileManager.generateUniqueFilePath(sanitizedFilename)

        viewModelScope.launch {
            val result = audioRecorder.startRecording(filePath)
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to start recording: ${result.exceptionOrNull()?.message}"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    currentRecordingPath = filePath,
                    errorMessage = null
                )
            }
        }
    }

    fun stopRecording() {
        viewModelScope.launch {
            val result = audioRecorder.stopRecording()
            if (result.isSuccess) {
                val duration = result.getOrThrow()
                val user = currentUser ?: return@launch
                val recordingName = _uiState.value.recordingName.trim()
                
                val path = _uiState.value.currentRecordingPath
                if (path.isNullOrEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Recording file path missing"
                    )
                    return@launch
                }

                val recording = Recording(
                    userId = user.id,
                    title = recordingName,
                    filePath = path,
                    durationMs = duration
                )

                try {
                    repository.insertRecording(recording)
                    val sanitizedFilename = audioFileManager.sanitizeFilename(recordingName)
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Saved as $sanitizedFilename.m4a",
                        recordingName = "",
                        currentRecordingPath = null
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to save recording: ${e.message}"
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to stop recording: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun playRecording(recording: Recording) {
        viewModelScope.launch {
            val result = audioPlayer.loadAudio(recording.filePath)
            if (result.isSuccess) {
                audioPlayer.play()
            } else {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to load recording: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun pausePlayback() {
        viewModelScope.launch {
            audioPlayer.pause()
        }
    }

    fun stopPlayback() {
        viewModelScope.launch {
            audioPlayer.stopPlayback()
        }
    }

    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            try {
                // Delete file from storage
                audioFileManager.deleteFile(recording.filePath)
                
                // Delete from database
                repository.deleteRecording(recording)
                
                _uiState.value = _uiState.value.copy(
                    successMessage = "Recording deleted successfully"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to delete recording: ${e.message}"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            audioRecorder.stopRecording()
            audioPlayer.stopPlayback()
        }
    }
}

data class UserDetailUiState(
    val user: User? = null,
    val recordings: List<Recording> = emptyList(),
    val recordingName: String = "",
    val isRecording: Boolean = false,
    val recordingDuration: Long = 0L,
    val currentRecordingPath: String? = null,
    val playbackState: PlaybackState = PlaybackState.IDLE,
    val isPlaying: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
