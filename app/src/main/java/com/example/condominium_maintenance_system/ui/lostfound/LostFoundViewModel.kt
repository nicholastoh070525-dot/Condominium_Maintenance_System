package com.example.condominium_maintenance_system.ui.lostfound

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.LostFoundRepository
import com.example.condominium_maintenance_system.data.model.LostFoundComment
import com.example.condominium_maintenance_system.data.model.LostFoundItem
import com.example.condominium_maintenance_system.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.condominium_maintenance_system.ui.components.userMessage

data class LostFoundUiState(
    val items: List<LostFoundItem> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class LostFoundViewModel(
    private val repository: LostFoundRepository = LostFoundRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(LostFoundUiState())
    val state: StateFlow<LostFoundUiState> = _state.asStateFlow()

    fun load() {
        if (!SupabaseProvider.isConfigured) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repository.getAll() }
                .onSuccess { items ->
                    _state.update { it.copy(items = items, loading = false) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.userMessage("Unable to load posts."))
                    }
                }
        }
    }

    fun addPost(
        profile: UserProfile,
        kind: String,
        title: String,
        description: String,
        contact: String,
        onPosted: () -> Unit = {}
    ) {
        val cleanTitle = title.trim()
        val cleanDescription = description.trim()
        if (cleanTitle.isEmpty()) {
            _state.update { it.copy(error = "Please enter the item name.") }
            return
        }
        if (cleanDescription.isEmpty()) {
            _state.update { it.copy(error = "Please describe the item and the place.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repository.createItem(profile, kind, cleanTitle, cleanDescription, contact.trim())
                repository.getAll()
            }
                .onSuccess { items ->
                    _state.update { it.copy(items = items, loading = false, message = "Post published.") }
                    onPosted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.userMessage("Unable to publish the post."))
                    }
                }
        }
    }

    fun toggleClaimStatus(
        profile: UserProfile,
        item: LostFoundItem,
        onUpdated: () -> Unit = {}
    ) {
        if (!item.canToggleClaimStatus(profile)) {
            _state.update { it.copy(error = "Only the person who posted this item can change its claim status.") }
            return
        }
        val newStatus = item.toggledClaimStatus()
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            runCatching {
                repository.updateStatus(item.id, newStatus, profile.id)
                repository.getAll()
            }
                .onSuccess { items ->
                    _state.update { it.copy(items = items, message = "Marked as $newStatus.") }
                    onUpdated()
                }
                .onFailure { error ->
                    _state.update { it.copy(error = error.userMessage("Unable to update the post.")) }
                }
        }
    }

    fun deletePost(
        profile: UserProfile,
        item: LostFoundItem,
        onDeleted: () -> Unit = {}
    ) {
        if (!item.canDelete(profile)) {
            _state.update { it.copy(error = "You can only delete your own post.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            runCatching {
                repository.deleteItem(item.id)
                repository.getAll()
            }
                .onSuccess { items ->
                    _state.update { it.copy(items = items, message = "Post deleted.") }
                    onDeleted()
                }
                .onFailure { error ->
                    _state.update { it.copy(error = error.userMessage("Unable to delete the post.")) }
                }
        }
    }

    fun addComment(profile: UserProfile, item: LostFoundItem, body: String, onSent: () -> Unit = {}) {
        val clean = body.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            runCatching {
                repository.addComment(profile, item.id, clean)
                repository.getAll()
            }
                .onSuccess { items ->
                    _state.update { it.copy(items = items) }
                    onSent()
                }
                .onFailure { error ->
                    _state.update { it.copy(error = error.userMessage("Unable to send the comment.")) }
                }
        }
    }

    fun deleteComment(profile: UserProfile, comment: LostFoundComment) {
        if (!comment.canDelete(profile)) {
            _state.update { it.copy(error = "You can only delete your own comment.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            runCatching {
                repository.deleteComment(comment.id)
                repository.getAll()
            }
                .onSuccess { items ->
                    _state.update { it.copy(items = items, message = "Comment deleted.") }
                }
                .onFailure { error ->
                    _state.update { it.copy(error = error.userMessage("Unable to delete the comment.")) }
                }
        }
    }

    fun clearFeedback() {
        _state.update { it.copy(error = null, message = null) }
    }
}
