package com.example.condominium_maintenance_system.ui.useraccess

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.VisitorRepository
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.data.model.VisitorRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.condominium_maintenance_system.ui.components.userMessage

data class VisitorUiState(
    val requests: List<VisitorRequest> = emptyList(),
    val loading: Boolean = false,
    val processingId: String? = null,
    val activePass: VisitorRequest? = null,
    val error: String? = null,
    val message: String? = null
)

class VisitorViewModel(
    private val repository: VisitorRepository = VisitorRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(VisitorUiState())
    val state: StateFlow<VisitorUiState> = _state.asStateFlow()

    fun load(role: UserRole, userId: String) {
        if (!SupabaseProvider.isConfigured) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                if (role == UserRole.MANAGEMENT) repository.getAllRequests()
                else repository.getMyRequests(userId)
            }.onSuccess { requests ->
                _state.update { it.copy(requests = requests, loading = false) }
            }.onFailure { error ->
                _state.update {
                    it.copy(loading = false, error = error.userMessage("Unable to load visitor requests."))
                }
            }
        }
    }

    fun add(
        profile: UserProfile,
        visitor: VisitorRequest,
        onSubmitted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repository.createRequest(profile, visitor) }
                .onSuccess {
                    _state.update { it.copy(loading = false, message = "Visitor request submitted.") }
                    load(UserRole.RESIDENT, profile.id)
                    onSubmitted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.userMessage("Unable to submit request."))
                    }
                }
        }
    }

    fun review(
        request: VisitorRequest,
        status: String,
        role: UserRole,
        userId: String,
        reviewerName: String? = null,
        onReviewed: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(processingId = request.id, error = null) }
            runCatching {
                repository.reviewRequest(
                    requestId = request.id,
                    status = status,
                    reviewerId = userId.takeIf { role == UserRole.MANAGEMENT },
                    reviewerName = reviewerName.takeIf { role == UserRole.MANAGEMENT }
                )
                if (role == UserRole.MANAGEMENT) repository.getAllRequests()
                else repository.getMyRequests(userId)
            }
                .onSuccess { refreshed ->
                    _state.update {
                        it.copy(
                            requests = refreshed,
                            processingId = null,
                            message = "Visitor request $status."
                        )
                    }
                    onReviewed()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to update visitor request.")
                        )
                    }
                }
        }
    }

    fun openPass(request: VisitorRequest, residentId: String) {
        viewModelScope.launch {
            _state.update { it.copy(processingId = request.id, error = null) }
            runCatching { repository.openPass(request.id, residentId) }
                .onSuccess { pass ->
                    _state.update {
                        it.copy(
                            activePass = pass,
                            processingId = null,
                            requests = it.requests.map { row ->
                                if (row.id == pass.id) pass else row
                            }
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to open the vehicle pass.")
                        )
                    }
                }
        }
    }

    fun closePass() {
        _state.update { it.copy(activePass = null) }
    }

    fun clearFeedback() {
        _state.update { it.copy(error = null, message = null) }
    }
}
