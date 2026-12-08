package com.example.condominium_maintenance_system.ui.useraccess

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.local.AuthSessionStore
import com.example.condominium_maintenance_system.data.model.RegistrationRules
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.AuthRepository
import com.example.condominium_maintenance_system.data.repository.ProfileRepository
import com.example.condominium_maintenance_system.data.repository.RegistrationStartResult
import com.example.condominium_maintenance_system.data.model.RegistrationDraft
import com.example.condominium_maintenance_system.data.model.UserProfile
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import com.example.condominium_maintenance_system.data.model.UserRole

private const val NO_NETWORK_MESSAGE =
    SessionRestoreRules.NO_NETWORK_MESSAGE

private val noNetworkMessageMarkers = listOf(
    "unable to resolve host",
    "no address associated with hostname",
    "network is unreachable",
    "no route to host",
    "no network connection"
)

data class AuthUiState(
    val loading: Boolean = true,
    val busy: Boolean = false,
    val profile: UserProfile? = null,
    val pendingSignup: RegistrationDraft? = null,
    val registrationDraft: RegistrationDraft? = null,
    val registrationResendVersion: Int = 0,
    val recoveryEmail: String? = null,
    val recoveryVerified: Boolean = false,
    val passwordUpdated: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

internal fun AuthUiState.returnToRegistrationForm(): AuthUiState = copy(
    pendingSignup = null,
    registrationDraft = pendingSignup ?: registrationDraft,
    registrationResendVersion = 0,
    busy = false,
    error = null,
    message = null
)

internal fun AuthUiState.clearRegistrationFlow(): AuthUiState = copy(
    pendingSignup = null,
    registrationDraft = null,
    registrationResendVersion = 0,
    busy = false,
    error = null,
    message = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository()
    private val profileRepository = ProfileRepository()
    private val sessionStore = AuthSessionStore(application)
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        restoreSession()
    }

    fun clearFeedback() {
        _state.update { it.copy(error = null, message = null) }
    }

    fun signIn(email: String, password: String) {
        execute("Signing in…") {
            authRepository.signIn(email, password).getOrThrow()
            val userId = authRepository.currentUserId() ?: error("Account could not be loaded.")
            val profile = profileRepository.getProfile(userId)
                ?: error("Your CondoTrack profile is missing.")
            sessionStore.save(profile)
            _state.update {
                it.copy(profile = profile, loading = false, busy = false, message = "Welcome back.")
            }
        }
    }

    fun beginRegistration(draft: RegistrationDraft) {
        execute("Preparing email verification…") {
            profileRepository.getProfileByEmail(draft.email)?.let { existing ->
                error(
                    "This email is already registered as ${existing.role.displayName}. " +
                        "Sign in or use Forgot Password instead."
                )
            }
            val registration = authRepository
                .startRegistration(draft.email, draft.password)
                .getOrThrow()
            if (registration == RegistrationStartResult.ALREADY_PENDING) {
                authRepository.resendRegistrationOtp(draft.email).getOrThrow()
            }
            _state.update {
                it.copy(
                    pendingSignup = draft,
                    registrationDraft = draft,
                    registrationResendVersion = 0,
                    loading = false,
                    busy = false,
                    error = null,
                    message = if (registration == RegistrationStartResult.ALREADY_PENDING) {
                        "This email is awaiting verification. A new six-digit code was sent to " +
                            "${draft.email}. Check Inbox and Spam."
                    } else {
                        "Verification request accepted. Check ${draft.email} Inbox and Spam for the six-digit code."
                    }
                )
            }
        }
    }

    fun verifyRegistration(code: String) {
        val draft = _state.value.pendingSignup ?: return
        execute("Verifying code…") {
            val verification = authRepository.verifyRegistrationOtp(draft.email, code)
            if (verification.isFailure) {
                val cause = verification.exceptionOrNull()
                    ?: error("Verification failed.")
                val rest = cause as? RestException
                val mapped = RegistrationRules.verificationErrorMessage(
                    error = rest?.error ?: cause.message,
                    description = rest?.description ?: cause.cause?.message,
                    codeResent = _state.value.registrationResendVersion > 0
                )
                error(mapped ?: cause.message ?: "Verification failed.")
            }
            val userId = authRepository.currentUserId() ?: error("Verified account could not be loaded.")
            val profile = profileRepository.createProfile(userId, draft)
            sessionStore.save(profile)
            _state.update {
                it.copy(
                    profile = profile,
                    pendingSignup = null,
                    registrationDraft = null,
                    registrationResendVersion = 0,
                    loading = false,
                    busy = false,
                    message = "Email verified. Your account is active."
                )
            }
        }
    }

    fun resendRegistrationCode() {
        val email = _state.value.pendingSignup?.email ?: return
        execute("Sending a new code…") {
            authRepository.resendRegistrationOtp(email).getOrThrow()
            _state.update {
                it.copy(
                    busy = false,
                    registrationResendVersion = it.registrationResendVersion + 1,
                    message = "A new verification request was submitted. Check Inbox and Spam."
                )
            }
        }
    }

    fun returnToRegistrationScreen() {
        _state.update(AuthUiState::returnToRegistrationForm)
    }

    fun requestPasswordReset(email: String) {
        execute("Sending recovery code…") {
            authRepository.requestPasswordReset(email).getOrThrow()
            _state.update {
                it.copy(
                    recoveryEmail = email.trim().lowercase(),
                    recoveryVerified = false,
                    busy = false,
                    message = "If the account exists, a recovery code was sent."
                )
            }
        }
    }

    fun verifyRecoveryCode(code: String) {
        val email = _state.value.recoveryEmail ?: return
        execute("Verifying recovery code…") {
            authRepository.verifyRecoveryOtp(email, code).getOrThrow()
            _state.update {
                it.copy(
                    recoveryVerified = true,
                    busy = false,
                    message = "Code verified. Create a new password."
                )
            }
        }
    }

    fun resendRecoveryCode() {
        val email = _state.value.recoveryEmail ?: return
        execute("Sending a new code…") {
            authRepository.requestPasswordReset(email).getOrThrow()
            _state.update {
                it.copy(
                    busy = false,
                    message = "A new recovery request was submitted. Check Inbox and Spam."
                )
            }
        }
    }

    fun setNewPassword(password: String) {
        execute("Updating password…") {
            authRepository.updatePassword(password).getOrThrow()
            authRepository.signOut().getOrThrow()
            _state.update {
                it.copy(
                    passwordUpdated = true,
                    busy = false,
                    error = null,
                    message = null
                )
            }
        }
    }

    fun continueToApp() {
        execute("Signing in…") {
            val userId = authRepository.currentUserId() ?: error("Account could not be loaded.")
            val profile = profileRepository.getProfile(userId)
                ?: error("Your CondoTrack profile is missing.")
            sessionStore.save(profile)
            _state.update {
                it.copy(
                    profile = profile,
                    recoveryEmail = null,
                    recoveryVerified = false,
                    passwordUpdated = false,
                    loading = false,
                    busy = false,
                    message = null
                )
            }
        }
    }

    fun cancelPendingFlow() {
        val recoverySessionActive = _state.value.recoveryVerified
        _state.update {
            it.clearRegistrationFlow().copy(
                recoveryEmail = null,
                recoveryVerified = false,
                passwordUpdated = false,
            )
        }
        if (recoverySessionActive) {
            viewModelScope.launch {
                authRepository.signOut()
            }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            val userId = authRepository.currentUserId() ?: return@launch
            val profile = profileRepository.getProfile(userId) ?: return@launch
            val authEmail = authRepository.currentEmail()
            val synced = if (profile.role == com.example.condominium_maintenance_system.data.model.UserRole.MANAGEMENT &&
                authEmail != null && authEmail != profile.email
            ) {
                profileRepository.syncManagementEmail(userId, authEmail) ?: profile
            } else {
                profile
            }
            sessionStore.save(synced)
            _state.update { it.copy(profile = synced) }
        }
    }

    fun signOut() {
        execute("Signing out…") {
            authRepository.signOut().getOrThrow()
            sessionStore.clear()
            _state.value = AuthUiState(loading = false, message = "Signed out.")
        }
    }

    fun cacheProfile(profile: UserProfile) {
        if (_state.value.profile?.id != profile.id) return
        sessionStore.save(profile)
        _state.update { it.copy(profile = profile) }
    }

    private fun restoreSession() {
        if (!SupabaseProvider.isConfigured) {
            _state.value = AuthUiState(
                loading = false,
                error = "Supabase is not configured. Add its URL and publishable key to local.properties."
            )
            return
        }
        sessionStore.load()?.let { cached ->
            _state.value = AuthUiState(loading = false, profile = cached)
        }
        viewModelScope.launch {
            val result = withTimeoutOrNull(15_000) { restoreSessionProfile() }
            if (result == null) {
                val cached = sessionStore.load()
                _state.value = AuthUiState(
                    loading = false,
                    profile = cached,
                    error = NO_NETWORK_MESSAGE
                )
            } else {
                if (result.profile == null && result.error == null) {
                    sessionStore.clear()
                }
                _state.value = AuthUiState(
                    loading = false,
                    profile = result.profile,
                    error = result.error
                )
            }
        }
    }

    private suspend fun restoreSessionProfile(): SessionRestoreResult {
        val cached = sessionStore.load()
        val userId = runCatching {
            authRepository.restoreSession().getOrThrow()
        }.getOrElse { error ->
            return SessionRestoreRules.recover(
                userId = cached?.id,
                remoteProfile = null,
                cachedProfile = cached,
                networkFailed = true
            ).copy(error = error.userMessage("Unable to restore your session."))
        }

        if (userId == null) return SessionRestoreResult(profile = null, error = null)

        val remoteResult = runCatching { profileRepository.getProfile(userId) }
        if (remoteResult.isFailure) {
            return SessionRestoreRules.recover(
                userId = userId,
                remoteProfile = null,
                cachedProfile = cached,
                networkFailed = true
            )
        }

        val stored = remoteResult.getOrNull()
            ?: return SessionRestoreResult(profile = null, error = null)
        val authEmail = authRepository.currentEmail()
        val synced = if (stored.role == com.example.condominium_maintenance_system.data.model.UserRole.MANAGEMENT &&
            authEmail != null && stored.email != authEmail
        ) {
            runCatching { profileRepository.syncManagementEmail(userId, authEmail) }
                .getOrNull()
                ?: stored
        } else {
            stored
        }
        sessionStore.save(synced)
        return SessionRestoreResult(profile = synced, error = null)
    }

    private fun execute(status: String, operation: suspend () -> Unit) {
        _state.update { it.copy(busy = true, error = null, message = status) }
        viewModelScope.launch {
            runCatching { operation() }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            busy = false,
                            error = error.userMessage("Something went wrong."),
                            message = null
                        )
                    }
                }
        }
    }
}

internal fun Throwable.userMessage(fallback: String): String {
    if (hasNoNetworkCause()) return NO_NETWORK_MESSAGE

    val raw = message?.takeIf { it.isNotBlank() } ?: return fallback
    val normalized = raw.lowercase()
    if (noNetworkMessageMarkers.any(normalized::contains)) return NO_NETWORK_MESSAGE

    val retrySeconds = Regex("""after\s+(\d+)\s+seconds?""", RegexOption.IGNORE_CASE)
        .find(raw)
        ?.groupValues
        ?.getOrNull(1)
    return when {
        "error sending confirmation email" in normalized ||
            "error sending recovery email" in normalized ||
            "unexpected_failure" in normalized ->
            "Authentication email could not be sent. Confirm Supabase custom SMTP is enabled and the SMTP credentials and sender are valid."

        "invalid login credentials" in normalized ->
            "Email or password is incorrect."

        "email not confirmed" in normalized ->
            "Verify your email code before signing in."

        "otp_expired" in normalized ||
            "token has expired" in normalized ||
            "invalid otp" in normalized ->
            "Wrong verification code."

        "user already registered" in normalized ->
            "An account with this email already exists. Sign in or reset your password."

        "request timeout has expired" in normalized ||
            "request_timeout" in normalized ->
            "The request timed out. The email may still arrive, so check Inbox and Spam before trying again."

        "rate limit" in normalized ||
            "too many requests" in normalized ||
            "security purposes" in normalized ->
            retrySeconds?.let {
                "Please wait $it seconds before requesting another email code."
            } ?: "Too many email requests. Please wait before requesting another code."

        else -> raw.lineSequence().firstOrNull()?.trim().orEmpty().ifBlank { fallback }
    }
}

private fun Throwable.hasNoNetworkCause(): Boolean {
    var current: Throwable? = this
    val visited = mutableSetOf<Throwable>()
    while (current != null && visited.add(current)) {
        if (current is UnknownHostException ||
            current is ConnectException ||
            current is NoRouteToHostException
        ) {
            return true
        }
        current = current.cause
    }
    return false
}
