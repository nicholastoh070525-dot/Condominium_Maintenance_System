package com.example.condominium_maintenance_system.ui.announcements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.model.NotificationEventPayload
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.NotificationRepository
import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.data.model.CommunityAnnouncement
import com.example.condominium_maintenance_system.data.model.CondoNotification
import com.example.condominium_maintenance_system.data.model.NotificationCategory
import com.example.condominium_maintenance_system.data.model.NotificationScope
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.scope
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.condominium_maintenance_system.ui.components.userMessage

data class NotificationUiState(
    val notifications: List<CondoNotification> = emptyList(),
    val announcements: List<CommunityAnnouncement> = emptyList(),
    val loading: Boolean = false,
    val posting: Boolean = false,
    val error: String? = null,
    val message: String? = null
) {
    val unreadCount: Int
        get() = notifications.count { !it.isRead }

    val unreadAnnouncementCount: Int
        get() = announcements.count { !it.read }
}

class NotificationViewModel(
    private val repository: NotificationRepository = NotificationRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(NotificationUiState())
    val state: StateFlow<NotificationUiState> = _state.asStateFlow()

    private var currentProfile: UserProfile? = null
    private var welcomedDeviceToken: String? = null

    fun load(profile: UserProfile) {
        currentProfile = profile
        if (!SupabaseProvider.isConfigured) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repository.loadNotifications(profile.id) to
                    repository.loadAnnouncements(profile.id)
            }.onSuccess { (notifications, announcements) ->
                _state.update {
                    it.copy(
                        notifications = notifications,
                        announcements = announcements,
                        loading = false
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.userMessage("Unable to load notifications.")
                    )
                }
            }
        }
    }

    fun refresh() {
        currentProfile?.let(::load)
    }

    fun sendWelcomeOnce(
        profile: UserProfile,
        targetDeviceToken: String
    ) {
        if (welcomedDeviceToken == targetDeviceToken) return
        welcomedDeviceToken = targetDeviceToken
        val roleLine = if (profile.role.name == "MANAGEMENT") {
            "Management tools are ready."
        } else {
            "Your resident dashboard is ready."
        }
        viewModelScope.launch {
            repository.emit(
                NotificationEventPayload(
                    eventType = "LOGIN",
                    category = NotificationCategory.LOGIN.name,
                    title = "Welcome to CondoTrack",
                    body = "$roleLine Tap the bell anytime to see updates.",
                    route = AppDestination.HOME.name,
                    audience = "CURRENT_USER",
                    dedupKey = "welcome:${profile.id}:${targetDeviceToken}:${UUID.randomUUID()}",
                    metadata = mapOf("_target_device_token" to targetDeviceToken)
                )
            )
            refresh()
        }
    }

    fun markRead(notification: CondoNotification) {
        val profile = currentProfile ?: return
        viewModelScope.launch {
            runCatching {
                repository.markNotificationRead(notification.id, profile.id)
                repository.loadNotifications(profile.id)
            }.onSuccess { refreshed ->
                _state.update { it.copy(notifications = refreshed) }
            }.onFailure { error ->
                _state.update {
                    it.copy(error = error.userMessage("Unable to update the notification."))
                }
            }
        }
    }

    fun deleteNotification(notification: CondoNotification) {
        val profile = currentProfile ?: return
        val previous = _state.value.notifications
        _state.update {
            it.copy(
                notifications = it.notifications.filterNot { item -> item.id == notification.id },
                error = null,
                message = null
            )
        }
        viewModelScope.launch {
            runCatching {
                repository.deleteNotification(notification.id, profile.id)
            }.onSuccess {
                _state.update { it.copy(message = "Notification deleted.") }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        notifications = previous,
                        error = error.userMessage("Unable to delete the notification.")
                    )
                }
            }
        }
    }

    fun markAllRead(scope: NotificationScope) {
        val profile = currentProfile ?: return
        val categories = NotificationCategory.entries
            .filter { it.scope == scope }
            .map { it.name }
        viewModelScope.launch {
            runCatching {
                repository.markAllNotificationsRead(profile.id, categories)
                repository.loadNotifications(profile.id)
            }.onSuccess { refreshed ->
                _state.update { it.copy(notifications = refreshed) }
            }.onFailure { error ->
                _state.update {
                    it.copy(error = error.userMessage("Unable to mark notifications as read."))
                }
            }
        }
    }

    fun clearAll(scope: NotificationScope) {
        val profile = currentProfile ?: return
        val categories = NotificationCategory.entries
            .filter { it.scope == scope }
            .map { it.name }
        if (_state.value.notifications.none { it.category.name in categories }) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repository.clearNotifications(profile.id, categories)
                repository.loadNotifications(profile.id)
            }
                .onSuccess { refreshed ->
                    _state.update {
                        it.copy(
                            notifications = refreshed,
                            loading = false,
                            message = "${scope.label} notifications cleared."
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = error.userMessage("Unable to clear notifications.")
                        )
                    }
                }
        }
    }

    fun postAnnouncement(
        profile: UserProfile,
        title: String,
        body: String,
        pinned: Boolean
    ) {
        if (title.isBlank() || body.isBlank()) {
            _state.update { it.copy(error = "Add a title and message before publishing.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(posting = true, error = null) }
            runCatching {
                repository.postAnnouncement(profile, title, body, pinned)
            }.onSuccess { announcement ->
                repository.emit(
                    NotificationEventPayload(
                        eventType = "ANNOUNCEMENT_POSTED",
                        category = NotificationCategory.ANNOUNCEMENT.name,
                        title = announcement.title,
                        body = announcement.body,
                        route = AppDestination.ANNOUNCEMENTS.name,
                        audience = "ALL",
                        dedupKey = "announcement:${announcement.id}",
                        metadata = mapOf("announcement_id" to announcement.id)
                    )
                )
                _state.update {
                    it.copy(posting = false, message = "Announcement published to the community.")
                }
                load(profile)
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        posting = false,
                        error = error.userMessage("Unable to publish the announcement.")
                    )
                }
            }
        }
    }

    fun deleteAnnouncement(
        announcement: CommunityAnnouncement,
        onDeleted: () -> Unit = {}
    ) {
        val profile = currentProfile ?: return
        if (profile.role.name != "MANAGEMENT") {
            _state.update { it.copy(error = "Only management can delete announcements.") }
            return
        }
        val previous = _state.value.announcements
        _state.update {
            it.copy(
                announcements = it.announcements.filterNot { item -> item.id == announcement.id },
                error = null
            )
        }
        viewModelScope.launch {
            runCatching { repository.deleteAnnouncement(announcement.id) }
            .onSuccess {
                _state.update {
                    it.copy(
                        message = "Announcement deleted."
                    )
                }
                onDeleted()
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        announcements = previous,
                        error = error.userMessage("Unable to delete the announcement.")
                    )
                }
            }
        }
    }

    fun markAnnouncementRead(announcement: CommunityAnnouncement) {
        val profile = currentProfile ?: return
        viewModelScope.launch {
            runCatching {
                repository.markAnnouncementRead(announcement.id, profile.id)
                repository.loadAnnouncements(profile.id)
            }.onSuccess { refreshed ->
                _state.update { it.copy(announcements = refreshed) }
            }.onFailure { error ->
                _state.update {
                    it.copy(error = error.userMessage("Unable to update the announcement."))
                }
            }
        }
    }

    fun clearFeedback() {
        _state.update { it.copy(error = null, message = null) }
    }

    fun event(
        eventType: String,
        category: NotificationCategory,
        title: String,
        body: String,
        route: AppDestination,
        recipientId: String? = null,
        recipientRole: String? = null,
        audience: String = "CURRENT_USER",
        metadata: Map<String, String> = emptyMap(),
        dedupSuffix: String = UUID.randomUUID().toString()
    ): NotificationEventPayload = NotificationEventPayload(
        eventType = eventType,
        category = category.name,
        title = title,
        body = body,
        route = route.name,
        recipientId = recipientId,
        recipientRole = recipientRole,
        audience = audience,
        dedupKey = "$eventType:$dedupSuffix",
        metadata = metadata
    )
}
