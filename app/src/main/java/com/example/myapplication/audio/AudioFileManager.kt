package com.example.myapplication.audio

import android.content.Context
import java.io.File
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioFileManager @Inject constructor(private val context: Context) {
    
    companion object {
        private const val MAX_FILENAME_LENGTH = 60
        private const val AUDIO_EXTENSION = ".m4a"
        private val INVALID_CHARS_PATTERN = Pattern.compile("[^a-z0-9_-]")
    }

    /**
     * Sanitizes the user input to create a valid filename
     * - Convert to lowercase
     * - Replace spaces with underscores
     * - Remove invalid characters (keep only alphanumeric, underscore, hyphen)
     * - Truncate to 60 characters
     */
    fun sanitizeFilename(userInput: String): String {
        if (userInput.isBlank()) {
            return "recording"
        }
        
        return userInput
            .lowercase()
            .replace(" ", "_")
            .let { INVALID_CHARS_PATTERN.matcher(it).replaceAll("") }
            .let { if (it.length > MAX_FILENAME_LENGTH) it.take(MAX_FILENAME_LENGTH) else it }
            .let { if (it.isEmpty()) "recording" else it }
    }

    /**
     * Generates a unique file path for the recording
     * If the file already exists, appends -1, -2, etc. until unique
     */
    fun generateUniqueFilePath(sanitizedFilename: String): String {
        val filesDir = context.filesDir
        var counter = 0
        var fileName = sanitizedFilename
        var file = File(filesDir, "$fileName$AUDIO_EXTENSION")
        
        while (file.exists()) {
            counter++
            fileName = "$sanitizedFilename-$counter"
            file = File(filesDir, "$fileName$AUDIO_EXTENSION")
        }
        
        return file.absolutePath
    }

    /**
     * Gets the display name for a file (without extension)
     */
    fun getDisplayName(filePath: String): String {
        val fileName = File(filePath).nameWithoutExtension
        return fileName.replace("_", " ").replace("-", " ")
    }

    /**
     * Deletes a recording file
     */
    fun deleteFile(filePath: String): Boolean {
        return try {
            File(filePath).delete()
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Checks if a file exists
     */
    fun fileExists(filePath: String): Boolean {
        return File(filePath).exists()
    }

    /**
     * Gets the size of a file in bytes
     */
    fun getFileSize(filePath: String): Long {
        return try {
            File(filePath).length()
        } catch (e: Exception) {
            0L
        }
    }
}
