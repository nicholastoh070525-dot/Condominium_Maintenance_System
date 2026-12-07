package com.example.condominium_maintenance_system.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.condominium_maintenance_system.MainActivity
import com.example.condominium_maintenance_system.R

object CondoTrackNotificationPresenter {
    const val CHANNEL_ID = "condotrack_updates"

    fun show(
        context: Context,
        title: String,
        body: String,
        category: String,
        route: String,
        notificationId: String
    ) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        createChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("condotrack_route", route)
            putExtra("condotrack_notification_id", notificationId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val accent = categoryColor(category)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.condotrack_mark)
            .setColor(accent)
            .setColorized(true)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setGroup("condotrack_updates")
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(notificationId.hashCode(), notification)
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "CondoTrack updates",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Maintenance, payments, bookings, visitors and community announcements."
            enableLights(true)
            lightColor = Color.rgb(76, 124, 243)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    private fun categoryColor(category: String): Int = when (category.uppercase()) {
        "MAINTENANCE" -> Color.rgb(231, 122, 101)
        "PAYMENT" -> Color.rgb(57, 114, 93)
        "BOOKING", "LOGIN" -> Color.rgb(49, 92, 199)
        "LOST_FOUND" -> Color.rgb(232, 180, 74)
        "VISITOR" -> Color.rgb(128, 105, 214)
        else -> Color.rgb(21, 42, 85)
    }
}
