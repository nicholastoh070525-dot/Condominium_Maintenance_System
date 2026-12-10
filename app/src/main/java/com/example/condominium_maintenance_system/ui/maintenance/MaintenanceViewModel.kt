package com.example.condominium_maintenance_system.ui.maintenance

import android.content.ContentResolver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.MaintenanceRepository
import com.example.condominium_maintenance_system.data.model.MaintenanceRequest
import com.example.condominium_maintenance_system.data.model.MaintenanceRequestDraft
import com.example.condominium_maintenance_system.data.model.MaintenanceRequestUpdate
import com.example.condominium_maintenance_system.data.model.MaintenanceTask
import com.example.condominium_maintenance_system.data.model.MaintenanceTaskAssignment
import com.example.condominium_maintenance_system.data.model.MaintenanceTaskDraft
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.condominium_maintenance_system.ui.components.userMessage

data class MaintenanceUiState(
    val requests: List<MaintenanceRequest> = emptyList(),
    val tasks: List<MaintenanceTask> = emptyList(),
    val loading: Boolean = false,
    val saving: Boolean = false,
    val processingId: String? = null,
    val error: String? = null,
    val message: String? = null
)

class MaintenanceViewModel(
    private val repository: MaintenanceRepository = MaintenanceRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(MaintenanceUiState())
    val state: StateFlow<MaintenanceUiState> = _state.asStateFlow()

    private var currentRole = UserRole.RESIDENT
    private var currentUserId = ""
    private var currentUnitCode: String? = null

    fun load(role: UserRole, userId: String, unitCode: String?) {
        currentRole = role
        currentUserId = userId
        currentUnitCode = unitCode
        if (!SupabaseProvider.isConfigured) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { loadData() }
                .onSuccess { (requests, tasks) ->
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            loading = false
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = error.userMessage("Unable to load maintenance data.")
                        )
                    }
                }
        }
    }

    fun refresh() {
        if (currentUserId.isBlank()) return
        load(currentRole, currentUserId, currentUnitCode)
    }

    fun submitRequest(
        profile: UserProfile,
        draft: MaintenanceRequestDraft,
        resolver: ContentResolver,
        onSubmitted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, message = null) }
            runCatching {
                repository.submitRequest(profile, draft, resolver)
                loadData()
            }
                .onSuccess { (requests, tasks) ->
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            saving = false,
                            message = null
                        )
                    }
                    onSubmitted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            saving = false,
                            error = error.userMessage("Unable to submit maintenance request.")
                        )
                    }
                }
        }
    }

    fun updateRequest(
        request: MaintenanceRequest,
        update: MaintenanceRequestUpdate,
        resolver: ContentResolver,
        actorId: String? = null,
        actorName: String? = null,
        onUpdated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(processingId = request.id, error = null, message = null) }
            runCatching {
                repository.updateRequest(
                    requestId = request.id,
                    update = update,
                    resolver = resolver,
                    actorId = actorId,
                    actorName = actorName
                )
                loadData()
            }
                .onSuccess { (requests, tasks) ->
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            processingId = null,
                            message = "Maintenance request updated."
                        )
                    }
                    onUpdated()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to update maintenance request.")
                        )
                    }
                }
        }
    }

    fun deleteRequest(
        request: MaintenanceRequest,
        residentId: String,
        onDeleted: () -> Unit = {}
    ) {
        if (request.residentId != residentId) {
            _state.update { it.copy(error = "You can only delete your own complaints.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(processingId = request.id, error = null, message = null) }
            runCatching {
                repository.deleteRequest(request.id, residentId) to loadData()
            }
                .onSuccess { (photosRemoved, refreshed) ->
                    val (requests, tasks) = refreshed
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            processingId = null,
                            message = if (photosRemoved) {
                                "Maintenance request deleted."
                            } else {
                                "Complaint deleted. Some photos could not be removed from storage."
                            }
                        )
                    }
                    onDeleted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to delete maintenance request.")
                        )
                    }
                }
        }
    }

    fun createTask(
        profile: UserProfile,
        draft: MaintenanceTaskDraft,
        onCreated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, message = null) }
            runCatching {
                repository.createTask(profile, draft)
                loadData()
            }
                .onSuccess { (requests, tasks) ->
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            saving = false,
                            message = "Maintenance task scheduled."
                        )
                    }
                    onCreated()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            saving = false,
                            error = error.userMessage("Unable to schedule maintenance task.")
                        )
                    }
                }
        }
    }

    fun startTask(
        task: MaintenanceTask,
        managerId: String,
        assignment: MaintenanceTaskAssignment,
        onStarted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(processingId = task.id, error = null, message = null) }
            runCatching {
                repository.startTask(task.id, managerId, assignment)
                loadData()
            }
                .onSuccess { (requests, tasks) ->
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            processingId = null,
                            message = "Maintenance task started."
                        )
                    }
                    onStarted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to start maintenance task.")
                        )
                    }
                }
        }
    }

    fun updateTask(
        task: MaintenanceTask,
        managerId: String,
        status: String,
        report: String?,
        resolver: ContentResolver,
        photoUris: List<android.net.Uri> = emptyList(),
        onUpdated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(processingId = task.id, error = null, message = null) }
            runCatching {
                repository.updateTask(
                    taskId = task.id,
                    managerId = managerId,
                    status = status,
                    report = report,
                    photoUris = photoUris,
                    resolver = resolver
                )
                loadData()
            }
                .onSuccess { (requests, tasks) ->
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            processingId = null,
                            message = if (status == "COMPLETED") {
                                "Maintenance task completed."
                            } else {
                                "Maintenance task started."
                            }
                        )
                    }
                    onUpdated()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to update maintenance task.")
                        )
                    }
                }
        }
    }

    fun deleteTask(
        task: MaintenanceTask,
        onDeleted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(processingId = task.id, error = null, message = null) }
            runCatching {
                repository.deleteTask(task.id)
                loadData()
            }
                .onSuccess { (requests, tasks) ->
                    _state.update {
                        it.copy(
                            requests = requests,
                            tasks = tasks,
                            processingId = null,
                            message = "Maintenance task deleted."
                        )
                    }
                    onDeleted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to delete maintenance task.")
                        )
                    }
                }
        }
    }

    fun clearFeedback() {
        _state.update { it.copy(error = null, message = null) }
    }

    private suspend fun loadData(): Pair<List<MaintenanceRequest>, List<MaintenanceTask>> =
        repository.getRequests(currentRole, currentUserId) to
                repository.getTasks(currentRole, currentUnitCode)
}
