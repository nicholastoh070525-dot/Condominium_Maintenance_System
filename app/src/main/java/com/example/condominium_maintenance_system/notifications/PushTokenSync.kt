package com.example.condominium_maintenance_system.notifications

import android.content.Context
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.NotificationRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object PushTokenSync {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun sync(
        context: Context,
        onToken: (String) -> Unit = {}
    ) {
        if (!SupabaseProvider.isConfigured) return
        if (FirebaseApp.getApps(context).isEmpty()) return
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            val token = task.result?.takeIf { task.isSuccessful && it.isNotBlank() } ?: return@addOnCompleteListener
            scope.launch {
                runCatching {
                    SupabaseProvider.client.auth.awaitInitialization()
                    NotificationRepository().saveDeviceToken(token)
                    withContext(Dispatchers.Main) {
                        onToken(token)
                    }
                }
            }
        }
    }
}
