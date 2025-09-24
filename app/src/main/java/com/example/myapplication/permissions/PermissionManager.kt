package com.example.myapplication.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class PermissionManager {
    
    companion object {
        const val RECORD_AUDIO_PERMISSION = Manifest.permission.RECORD_AUDIO
        
        fun hasRecordAudioPermission(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                RECORD_AUDIO_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }
}

@Composable
fun rememberPermissionState(
    permission: String,
    onPermissionResult: (Boolean) -> Unit = {}
): PermissionState {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        onPermissionResult(isGranted)
    }

    return remember(permission) {
        PermissionState(
            permission = permission,
            launcher = launcher
        )
    }
}

data class PermissionState(
    val permission: String,
    val launcher: androidx.activity.result.ActivityResultLauncher<String>
) {
    fun requestPermission() {
        launcher.launch(permission)
    }
}
