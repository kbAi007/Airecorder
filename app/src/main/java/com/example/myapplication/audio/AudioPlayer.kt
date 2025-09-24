package com.example.myapplication.audio

import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioPlayer @Inject constructor() {
    
    companion object {
        private const val TAG = "AudioPlayer"
    }

    private var mediaPlayer: MediaPlayer? = null
    private var currentFilePath: String? = null

    private val _playbackState = MutableStateFlow(PlaybackState.IDLE)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _currentPosition = MutableStateFlow(0)
    val currentPosition: StateFlow<Int> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0)
    val duration: StateFlow<Int> = _duration.asStateFlow()

    suspend fun loadAudio(filePath: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            stopPlayback()
            
            mediaPlayer = MediaPlayer().apply {
                setDataSource(filePath)
                setOnPreparedListener { mp ->
                    _duration.value = mp.duration
                    _playbackState.value = PlaybackState.READY
                }
                setOnCompletionListener {
                    _playbackState.value = PlaybackState.COMPLETED
                    _currentPosition.value = 0
                }
                setOnErrorListener { _, _, _ ->
                    _playbackState.value = PlaybackState.ERROR
                    true
                }
                prepareAsync()
            }
            
            currentFilePath = filePath
            Log.d(TAG, "Audio loaded: $filePath")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to load audio", e)
            _playbackState.value = PlaybackState.ERROR
            Result.failure(e)
        }
    }

    suspend fun play(): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            val player = mediaPlayer ?: return@withContext Result.failure(Exception("No audio loaded"))
            
            if (_playbackState.value == PlaybackState.PAUSED) {
                player.start()
                _playbackState.value = PlaybackState.PLAYING
            } else if (_playbackState.value == PlaybackState.READY || _playbackState.value == PlaybackState.COMPLETED) {
                player.start()
                _playbackState.value = PlaybackState.PLAYING
            }
            
            Log.d(TAG, "Playback started")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to start playback", e)
            _playbackState.value = PlaybackState.ERROR
            Result.failure(e)
        }
    }

    suspend fun pause(): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            val player = mediaPlayer ?: return@withContext Result.failure(Exception("No audio loaded"))
            
            if (_playbackState.value == PlaybackState.PLAYING) {
                player.pause()
                _playbackState.value = PlaybackState.PAUSED
                _currentPosition.value = player.currentPosition
            }
            
            Log.d(TAG, "Playback paused")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to pause playback", e)
            Result.failure(e)
        }
    }

    suspend fun stopPlayback(): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
            
            mediaPlayer = null
            currentFilePath = null
            _playbackState.value = PlaybackState.IDLE
            _currentPosition.value = 0
            _duration.value = 0
            
            Log.d(TAG, "Playback stopped")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop playback", e)
            Result.failure(e)
        }
    }

    suspend fun seekTo(position: Int): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            val player = mediaPlayer ?: return@withContext Result.failure(Exception("No audio loaded"))
            
            player.seekTo(position)
            _currentPosition.value = position
            
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to seek to position", e)
            Result.failure(e)
        }
    }

    fun getCurrentFilePath(): String? = currentFilePath

    fun isCurrentlyPlaying(): Boolean = _playbackState.value == PlaybackState.PLAYING

    fun cleanup() {
        mediaPlayer?.release()
        mediaPlayer = null
        currentFilePath = null
        _playbackState.value = PlaybackState.IDLE
        _currentPosition.value = 0
        _duration.value = 0
    }
}

enum class PlaybackState {
    IDLE,
    LOADING,
    READY,
    PLAYING,
    PAUSED,
    COMPLETED,
    ERROR
}
