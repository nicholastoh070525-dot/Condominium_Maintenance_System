package com.example.condominium_maintenance_system.notifications

import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.NotificationRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CondoTrackMessagingService : FirebaseMessagingService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        if (!SupabaseProvider.isConfigured) return
        scope.launch {
            runCatching {
                SupabaseProvider.client.auth.awaitInitialization()
                NotificationRepository().saveDeviceToken(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = data["title"].orEmpty().ifBlank {
            message.notification?.title.orEmpty().ifBlank { "CondoTrack update" }
        }
        val body = data["body"].orEmpty().ifBlank {
            message.notification?.body.orEmpty().ifBlank { "You have a new community update." }
        }
        val category = data["category"].orEmpty().ifBlank { "ANNOUNCEMENT" }
        val route = data["route"].orEmpty().ifBlank { "NOTIFICATIONS" }
        val id = data["notification_id"].orEmpty().ifBlank {
            message.messageId ?: System.currentTimeMillis().toString()
        }
        CondoTrackNotificationPresenter.show(
            context = this,
            title = title,
            body = body,
            category = category,
            route = route,
            notificationId = id
        )
    }
}
