package com.example.condominium_maintenance_system

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.condominium_maintenance_system.navigation.AppNavGraph
import com.example.condominium_maintenance_system.data.local.AppSettingsStore
import com.example.condominium_maintenance_system.ui.theme.Condominium_Maintenance_SystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsStore = remember { AppSettingsStore(context) }
            val systemDarkMode = isSystemInDarkTheme()
            var darkMode by remember {
                mutableStateOf(settingsStore.darkMode ?: systemDarkMode)
            }
            var notificationsEnabled by remember {
                mutableStateOf(settingsStore.notificationsEnabled)
            }
            val notificationPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    settingsStore.setNotificationsEnabled(false)
                    notificationsEnabled = false
                }
            }
            LaunchedEffect(notificationsEnabled) {
                if (notificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            Condominium_Maintenance_SystemTheme(darkTheme = darkMode) {
                AppNavGraph(
                    notificationsEnabled = notificationsEnabled,
                    darkMode = darkMode,
                    onNotificationsChanged = {
                        settingsStore.setNotificationsEnabled(it)
                        notificationsEnabled = it
                    },
                    onDarkModeChanged = {
                        settingsStore.setDarkMode(it)
                        darkMode = it
                    }
                )
            }
        }
    }
}
