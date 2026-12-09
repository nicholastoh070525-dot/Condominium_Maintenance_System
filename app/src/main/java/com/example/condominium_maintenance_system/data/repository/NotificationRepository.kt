package com.example.condominium_maintenance_system.data.repository

import com.example.condominium_maintenance_system.data.model.AnnouncementReadRow
import com.example.condominium_maintenance_system.data.model.CommunityAnnouncementRow
import com.example.condominium_maintenance_system.data.model.CondoNotificationRow
import com.example.condominium_maintenance_system.data.model.ContentLimits
import com.example.condominium_maintenance_system.data.model.DeviceTokenPayload
import com.example.condominium_maintenance_system.data.model.NewAnnouncementReadPayload
import com.example.condominium_maintenance_system.data.model.NewCommunityAnnouncementPayload
import com.example.condominium_maintenance_system.data.model.NewCondoNotificationPayload
import com.example.condominium_maintenance_system.data.model.NotificationEventPayload
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.data.model.CommunityAnnouncement
import com.example.condominium_maintenance_system.data.model.CondoNotification
import com.example.condominium_maintenance_system.data.model.NotificationCategory
import com.example.condominium_maintenance_system.data.model.UserProfile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.example.condominium_maintenance_system.data.model.UserRole

class NotificationRepository {
    private val client
        get() = SupabaseProvider.client

    suspend fun loadNotifications(userId: String): List<CondoNotification> =
        client.from(NOTIFICATIONS_TABLE)
            .select {
                filter { eq("recipient_id", userId) }
                order("created_at", Order.DESCENDING)
                limit(150)
            }
            .decodeList<CondoNotificationRow>()
            .map { it.toDomain() }

    suspend fun markNotificationRead(notificationId: String, userId: String) {
        client.from(NOTIFICATIONS_TABLE).update(
            { set("is_read", true) }
        ) {
            filter {
                eq("id", notificationId)
                eq("recipient_id", userId)
            }
        }
    }

    suspend fun deleteNotification(notificationId: String, userId: String) {
        client.from(NOTIFICATIONS_TABLE).delete {
            filter {
                eq("id", notificationId)
                eq("recipient_id", userId)
            }
        }
        check(
            client.from(NOTIFICATIONS_TABLE)
                .select {
                    filter {
                        eq("id", notificationId)
                        eq("recipient_id", userId)
                    }
                    limit(1)
                }
                .decodeList<CondoNotificationRow>()
                .isEmpty()
        ) {
            "Notification could not be deleted."
        }
    }

    suspend fun markAllNotificationsRead(
        userId: String,
        categoryNames: Collection<String>
    ) {
        categoryNames.forEach { category ->
            client.from(NOTIFICATIONS_TABLE).update(
                { set("is_read", true) }
            ) {
                filter {
                    eq("recipient_id", userId)
                    eq("category", category)
                    eq("is_read", false)
                }
            }
        }
    }

    suspend fun clearNotifications(
        userId: String,
        categoryNames: Collection<String>
    ) {
        categoryNames.forEach { category ->
            client.from(NOTIFICATIONS_TABLE).delete {
                filter {
                    eq("recipient_id", userId)
                    eq("category", category)
                }
            }
        }
        check(
            client.from(NOTIFICATIONS_TABLE)
                .select {
                    filter { eq("recipient_id", userId) }
                }
                .decodeList<CondoNotificationRow>()
                .filter { it.category in categoryNames }
                .isEmpty()
        ) {
            "Your notifications could not be cleared."
        }
    }

    suspend fun emit(event: NotificationEventPayload): Boolean {
        val edgeDelivered = runCatching {
            client.functions.invoke(function = SEND_PUSH_FUNCTION, body = event)
        }.isSuccess
        if (edgeDelivered) return true

        // Keep the in-app inbox working while Firebase or the edge function is
        // still being configured. Cross-user delivery is completed by the edge
        // function because it alone may target other accounts.
        val userId = client.auth.currentUserOrNull()?.id ?: return false
        runCatching {
            client.from(NOTIFICATIONS_TABLE).insert(
                NewCondoNotificationPayload(
                    recipientId = userId,
                    category = event.category,
                    title = event.title,
                    body = event.body,
                    route = event.route,
                    dedupKey = event.dedupKey
                )
            )
        }
        return false
    }

    suspend fun saveDeviceToken(token: String) {
        val userId = client.auth.currentUserOrNull()?.id ?: return
        val claimed = runCatching {
            client.postgrest.rpc(
                function = CLAIM_DEVICE_TOKEN_FUNCTION,
                parameters = DeviceTokenClaim(token)
            )
        }.isSuccess
        if (claimed) return

        // Fallback for projects that have not applied the token-claim migration yet.
        val existing = client.from(DEVICE_TOKENS_TABLE)
            .select {
                filter { eq("token", token) }
                limit(1)
            }
            .decodeList<DeviceTokenPayload>()
            .firstOrNull()

        if (existing == null) {
            client.from(DEVICE_TOKENS_TABLE).insert(
                DeviceTokenPayload(userId = userId, token = token)
            )
        } else if (existing.userId != userId) {
            client.from(DEVICE_TOKENS_TABLE).update(
                { set("user_id", userId) }
            ) {
                filter { eq("token", token) }
            }
        }
    }

    suspend fun loadAnnouncements(userId: String): List<CommunityAnnouncement> {
        val announcements = client.from(ANNOUNCEMENTS_TABLE)
            .select {
                order("pinned", Order.DESCENDING)
                order("created_at", Order.DESCENDING)
                limit(80)
            }
            .decodeList<CommunityAnnouncementRow>()
        val reads = client.from(ANNOUNCEMENT_READS_TABLE)
            .select { filter { eq("user_id", userId) } }
            .decodeList<AnnouncementReadRow>()
            .mapTo(mutableSetOf()) { it.announcementId }
        return announcements.map { row ->
            CommunityAnnouncement(
                id = row.id,
                authorId = row.authorId,
                authorName = row.authorName,
                title = row.title,
                body = row.body,
                pinned = row.pinned,
                createdAt = row.createdAt,
                read = row.id in reads
            )
        }
    }

    suspend fun postAnnouncement(
        profile: UserProfile,
        title: String,
        body: String,
        pinned: Boolean
    ): CommunityAnnouncement {
        require(profile.role == com.example.condominium_maintenance_system.data.model.UserRole.MANAGEMENT) {
            "Only management can publish announcements."
        }
        require(title.trim().length <= ContentLimits.ANNOUNCEMENT_TITLE) {
            "Announcement title must not exceed ${ContentLimits.ANNOUNCEMENT_TITLE} characters."
        }
        require(body.trim().length <= ContentLimits.ANNOUNCEMENT_BODY) {
            "Announcement message must not exceed ${ContentLimits.ANNOUNCEMENT_BODY} characters."
        }
        client.from(ANNOUNCEMENTS_TABLE).insert(
            NewCommunityAnnouncementPayload(
                authorId = profile.id,
                authorName = profile.fullName,
                title = title.trim(),
                body = body.trim(),
                pinned = pinned
            )
        )
        return loadAnnouncements(profile.id).first()
    }

    suspend fun markAnnouncementRead(announcementId: String, userId: String) {
        runCatching {
            client.from(ANNOUNCEMENT_READS_TABLE).insert(
                NewAnnouncementReadPayload(
                    announcementId = announcementId,
                    userId = userId
                )
            )
        }.onFailure { error ->
            val receiptExists = runCatching {
                client.from(ANNOUNCEMENT_READS_TABLE)
                    .select {
                        filter {
                            eq("announcement_id", announcementId)
                            eq("user_id", userId)
                        }
                        limit(1)
                    }
                    .decodeList<AnnouncementReadRow>()
                    .isNotEmpty()
            }.getOrDefault(false)
            if (!receiptExists && !error.isDuplicateReadReceipt()) throw error
        }
    }

    suspend fun deleteAnnouncement(announcementId: String) {
        client.from(ANNOUNCEMENTS_TABLE).delete {
            filter { eq("id", announcementId) }
        }
        check(
            client.from(ANNOUNCEMENTS_TABLE)
                .select {
                    filter { eq("id", announcementId) }
                    limit(1)
                }
                .decodeList<CommunityAnnouncementRow>()
                .isEmpty()
        ) {
            "Announcement could not be deleted."
        }
    }

    private fun Throwable.isDuplicateReadReceipt(): Boolean {
        val message = message.orEmpty().lowercase()
        return "23505" in message ||
            "duplicate key" in message ||
            "announcement_reads_pkey" in message
    }

    private fun CondoNotificationRow.toDomain() = CondoNotification(
        id = id,
        recipientId = recipientId,
        category = NotificationCategory.fromDatabase(category),
        title = title,
        body = body,
        route = AppDestination.entries.firstOrNull {
            it.name.equals(route.trim(), ignoreCase = true)
        } ?: AppDestination.HOME,
        isRead = isRead,
        createdAt = createdAt,
        dedupKey = dedupKey
    )
}

@Serializable
private data class DeviceTokenClaim(
    @SerialName("p_token") val token: String
)

private const val NOTIFICATIONS_TABLE = "condotrack_notifications"
private const val DEVICE_TOKENS_TABLE = "condotrack_device_tokens"
private const val ANNOUNCEMENTS_TABLE = "condotrack_announcements"
private const val ANNOUNCEMENT_READS_TABLE = "condotrack_announcement_reads"
private const val SEND_PUSH_FUNCTION = "send-push"
private const val CLAIM_DEVICE_TOKEN_FUNCTION = "claim_condotrack_device_token"
