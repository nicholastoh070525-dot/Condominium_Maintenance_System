package com.example.condominium_maintenance_system.data.repository

import com.example.condominium_maintenance_system.data.model.RegistrationRules
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.model.AccountDeletionRules
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.OtpVerifyResult
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.functions.functions

enum class RegistrationStartResult {
    VERIFICATION_SENT,
    ALREADY_PENDING
}

class AuthRepository {
    private val auth
        get() = SupabaseProvider.client.auth

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWith(Email) {
            this.email = email.trim().lowercase()
            this.password = password
        }
    }

    suspend fun startRegistration(
        email: String,
        password: String
    ): Result<RegistrationStartResult> = runCatching {
        try {
            val user = auth.signUpWith(Email) {
                this.email = email.trim().lowercase()
                this.password = password
            }
            if (user?.identities?.isEmpty() == true) {
                RegistrationStartResult.ALREADY_PENDING
            } else {
                RegistrationStartResult.VERIFICATION_SENT
            }
        } catch (error: RestException) {
            if (RegistrationRules.isExistingAuthAccount(error.error, error.description)) {
                RegistrationStartResult.ALREADY_PENDING
            } else {
                throw error
            }
        }
    }

    suspend fun verifyRegistrationOtp(email: String, code: String): Result<Unit> = runCatching {
        val result = auth.verifyEmailOtp(
            type = OtpType.Email.SIGNUP,
            email = email.trim().lowercase(),
            token = code.trim()
        )
        if (result is OtpVerifyResult.Authenticated) {
            auth.importSession(result.session)
        }
        Unit
    }

    suspend fun resendRegistrationOtp(email: String): Result<Unit> = runCatching {
        auth.resendEmail(OtpType.Email.SIGNUP, email.trim().lowercase())
    }

    suspend fun requestPasswordReset(email: String): Result<Unit> = runCatching {
        auth.resetPasswordForEmail(email.trim().lowercase(), redirectUrl = null)
    }

    suspend fun verifyRecoveryOtp(email: String, code: String): Result<Unit> = runCatching {
        val result = auth.verifyEmailOtp(
            type = OtpType.Email.RECOVERY,
            email = email.trim().lowercase(),
            token = code.trim()
        )
        if (result is OtpVerifyResult.Authenticated) {
            auth.importSession(result.session)
        }
        Unit
    }

    suspend fun updatePassword(newPassword: String): Result<Unit> = runCatching {
        auth.updateUser { password = newPassword }
    }

    suspend fun requestEmailChange(newEmail: String): Result<Unit> = runCatching {
        auth.updateUser { email = newEmail.trim().lowercase() }
    }

    suspend fun deleteOwnAccount(): Result<Unit> = runCatching {
        val response = SupabaseProvider.client.functions.invoke("delete-account")
        check(response.status.value in 200..299) {
            "The account could not be deleted."
        }
    }

    suspend fun deactivateOwnAccount(): Result<Unit> = runCatching {
        val response = SupabaseProvider.client.functions.invoke("deactivate-account")
        check(response.status.value in 200..299) {
            "Your account could not be deactivated."
        }
    }

    suspend fun currentUserId(): String? = auth.currentUserOrNull()?.id

    suspend fun currentEmail(): String? = auth.currentUserOrNull()?.email

    suspend fun verifyCurrentAccountPassword(password: String): Result<Unit> = runCatching {
        AccountDeletionRules.passwordError(password)?.let(::error)
        val currentUser = auth.currentUserOrNull()
            ?: error("Your account session has expired. Sign in again.")
        val email = currentUser.email?.takeIf { it.isNotBlank() }
            ?: error("Your account email could not be loaded.")

        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }

        check(auth.currentUserOrNull()?.id == currentUser.id) {
            "The password did not verify the current account."
        }
    }

    suspend fun restoreSession(): Result<String?> = runCatching {
        auth.awaitInitialization()
        auth.currentUserOrNull()?.id
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        auth.clearSession()
    }
}
