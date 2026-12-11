package com.example.condominium_maintenance_system.ui.useraccess

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.local.AuthSessionStore
import com.example.condominium_maintenance_system.data.model.AccountStatusRules
import com.example.condominium_maintenance_system.data.model.RegistrationRules
import com.example.condominium_maintenance_system.data.model.AuthSignInRules
import com.example.condominium_maintenance_system.data.model.RecoveryRules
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
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.components.userMessage

data class AuthUiState(
    val loading: Boolean = true,
    val busy: Boolean = false,
    val profile: UserProfile? = null,
    val pendingSignup: RegistrationDraft? = null,
    val registrationDraft: RegistrationDraft? = null,
    val registrationResendVersion: Int = 0,
    val recoveryEmail: String? = null,
    val recoveryResendVersion: Int = 0,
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
        val validationMessage = AuthSignInRules.validationMessage(email, password)
        if (validationMessage != null) {
            _state.update { it.copy(error = validationMessage, busy = false) }
            return
        }
        execute("Signing in…") {
            val normalizedEmail = email.trim().lowercase()
            val profileLookup = runCatching {
                profileRepository.getProfileByEmail(normalizedEmail)
            }
            val existingProfile = profileLookup.getOrNull()
            if (existingProfile != null &&
                !AccountStatusRules.canSignIn(existingProfile.accountStatus)
            ) {
                error(AccountStatusRules.DEACTIVATED_LOGIN_MESSAGE)
            }
            val signIn = authRepository.signIn(normalizedEmail, password)
            if (signIn.isFailure) {
                val cause = signIn.exceptionOrNull()
                    ?: error("Sign in failed.")
                val rest = cause as? RestException
                val emailRegistered = if (profileLookup.isSuccess) {
                    profileLookup.getOrNull() != null
                } else {
                    null
                }
                val mapped = AuthSignInRules.signInFailureMessage(
                    error = rest?.error ?: cause.message,
                    description = rest?.description ?: cause.cause?.message,
                    emailRegistered = emailRegistered
                )
                error(mapped ?: cause.message ?: "Sign in failed.")
            }
            val userId = authRepository.currentUserId() ?: error("Account could not be loaded.")
            val profile = profileRepository.getProfile(userId)
                ?: error("Your CondoTrack profile is missing.")
            if (!AccountStatusRules.canSignIn(profile.accountStatus)) {
                authRepository.signOut()
                error(AccountStatusRules.DEACTIVATED_LOGIN_MESSAGE)
            }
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
            var registration = authRepository
                .startRegistration(draft.email, draft.password)
                .getOrThrow()
            var repairedIncompleteRegistration = false
            if (registration == RegistrationStartResult.ALREADY_PENDING) {
                val incompleteAccountSignIn = authRepository.signIn(draft.email, draft.password)
                if (incompleteAccountSignIn.isSuccess) {
                    authRepository.deleteOwnAccount().getOrThrow()
                    runCatching { authRepository.signOut() }
                    registration = authRepository
                        .startRegistration(draft.email, draft.password)
                        .getOrThrow()
                    if (registration == RegistrationStartResult.ALREADY_PENDING) {
                        error("The previous incomplete registration could not be reset.")
                    }
                    repairedIncompleteRegistration = true
                } else {
                    authRepository.resendRegistrationOtp(draft.email).getOrThrow()
                }
            }
            _state.update {
                it.copy(
                    pendingSignup = draft,
                    registrationDraft = draft,
                    registrationResendVersion = 0,
                    loading = false,
                    busy = false,
                    error = null,
                    message = if (repairedIncompleteRegistration) {
                        "Previous incomplete registration was cleared. A new six-digit code was sent to " +
                            "${draft.email}. Check Inbox and Spam."
                    } else if (registration == RegistrationStartResult.ALREADY_PENDING) {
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
        val validationMessage = RecoveryRules.emailValidationMessage(email)
        if (validationMessage != null) {
            _state.update { it.copy(error = validationMessage, busy = false) }
            return
        }
        execute("Sending recovery code…") {
            val normalizedEmail = email.trim().lowercase()
            requireActiveRecoveryEmail(normalizedEmail)
            authRepository.requestPasswordReset(normalizedEmail).getOrThrow()
            _state.update {
                it.copy(
                    recoveryEmail = normalizedEmail,
                    recoveryResendVersion = 0,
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
            val verification = authRepository.verifyRecoveryOtp(email, code)
            if (verification.isFailure) {
                val cause = verification.exceptionOrNull()
                    ?: error("Verification failed.")
                val rest = cause as? RestException
                val mapped = RecoveryRules.verificationErrorMessage(
                    error = rest?.error ?: cause.message,
                    description = rest?.description ?: cause.cause?.message,
                    codeResent = _state.value.recoveryResendVersion > 0
                )
                error(mapped ?: cause.message ?: "Verification failed.")
            }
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
            requireActiveRecoveryEmail(email)
            authRepository.requestPasswordReset(email).getOrThrow()
            _state.update {
                it.copy(
                    busy = false,
                    recoveryResendVersion = it.recoveryResendVersion + 1,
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
                    recoveryResendVersion = 0,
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
                recoveryResendVersion = 0,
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

    fun completeAccountDeactivation() {
        viewModelScope.launch {
            runCatching { authRepository.signOut() }
            sessionStore.clear()
            _state.value = AuthUiState(
                loading = false,
                message = "Your account is deactivated. Contact management to reactivate it."
            )
        }
    }

    fun cacheProfile(profile: UserProfile) {
        if (_state.value.profile?.id != profile.id) return
        sessionStore.save(profile)
        _state.update { it.copy(profile = profile) }
    }

    private suspend fun requireActiveRecoveryEmail(email: String) {
        val profile = profileRepository.getProfileByEmail(email) ?: return
        if (!AccountStatusRules.canSignIn(profile.accountStatus)) {
            error(AccountStatusRules.DEACTIVATED_LOGIN_MESSAGE)
        }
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
                    error = SessionRestoreRules.NO_NETWORK_MESSAGE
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
        if (!AccountStatusRules.canSignIn(stored.accountStatus)) {
            runCatching { authRepository.signOut() }
            sessionStore.clear()
            return SessionRestoreResult(
                profile = null,
                error = AccountStatusRules.DEACTIVATED_LOGIN_MESSAGE
            )
        }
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
