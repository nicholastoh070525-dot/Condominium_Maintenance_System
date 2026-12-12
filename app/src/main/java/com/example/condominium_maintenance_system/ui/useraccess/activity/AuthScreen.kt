package com.example.condominium_maintenance_system.ui.useraccess.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.data.model.EmailRules
import com.example.condominium_maintenance_system.data.model.FullNameRules
import com.example.condominium_maintenance_system.data.model.PasswordRules
import com.example.condominium_maintenance_system.data.model.PhoneRules
import com.example.condominium_maintenance_system.data.model.VerificationCodeRules
import com.example.condominium_maintenance_system.data.model.RegistrationDraft
import com.example.condominium_maintenance_system.data.model.RecoveryRules
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.components.CondoCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.BrandLockup
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.useraccess.AuthUiState
import kotlinx.coroutines.delay

private const val OTP_RESEND_COOLDOWN_SECONDS = 30

private enum class AuthPage {
    LOGIN,
    REGISTER,
    REGISTER_OTP,
    FORGOT_EMAIL,
    RECOVERY_OTP,
    NEW_PASSWORD
}

@Composable
fun AuthScreen(
    state: AuthUiState,
    onSignIn: (String, String) -> Unit,
    onRegister: (RegistrationDraft) -> Unit,
    onVerifyRegistration: (String) -> Unit,
    onResendRegistration: () -> Unit,
    onReturnToRegistration: () -> Unit,
    onRequestPasswordReset: (String) -> Unit,
    onVerifyRecovery: (String) -> Unit,
    onResendRecovery: () -> Unit,
    onResetPassword: (String) -> Unit,
    onLogin: () -> Unit,
    onCancelFlow: () -> Unit,
    onClearFeedback: () -> Unit
) {
    var page by remember { mutableStateOf(AuthPage.LOGIN) }

    LaunchedEffect(state.pendingSignup?.email) {
        if (state.pendingSignup != null) page = AuthPage.REGISTER_OTP
    }
    LaunchedEffect(state.recoveryEmail, state.recoveryVerified) {
        page = when {
            state.recoveryEmail != null && state.recoveryVerified -> AuthPage.NEW_PASSWORD
            state.recoveryEmail != null -> AuthPage.RECOVERY_OTP
            else -> page
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (page == AuthPage.NEW_PASSWORD) {
                item {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = {
                                onCancelFlow()
                                onClearFeedback()
                                page = AuthPage.FORGOT_EMAIL
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .semantics {
                                    contentDescription = "Back to forgot password"
                                }
                        ) {
                            Glyph(
                                type = GlyphType.BACK,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            }
            item { BrandLockup() }
            item {
                Text(
                    when (page) {
                        AuthPage.LOGIN -> "Home life,\nhandled calmly."
                        AuthPage.REGISTER -> "Create your\nCondoTrack account."
                        AuthPage.REGISTER_OTP -> "Verify your\nemail address."
                        AuthPage.FORGOT_EMAIL -> "Recover your\nCondoTrack account."
                        AuthPage.RECOVERY_OTP -> "Enter your\nrecovery code."
                        AuthPage.NEW_PASSWORD -> "Create a new\npassword."
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    when (page) {
                        AuthPage.LOGIN -> "Maintenance, bookings, notices and fees in one place."
                        AuthPage.REGISTER -> "Residents and management can register with a verified email."
                        AuthPage.REGISTER_OTP -> "We sent a six-digit code to ${state.pendingSignup?.email.orEmpty()}."
                        AuthPage.FORGOT_EMAIL -> "Enter your account email to receive a six-digit recovery code."
                        AuthPage.RECOVERY_OTP -> "Enter the code sent to ${state.recoveryEmail.orEmpty()}."
                        AuthPage.NEW_PASSWORD -> "Your code is verified. Choose a strong new password."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                FeedbackBanner(state.error, state.message)
            }

            item {
                when (page) {
                    AuthPage.LOGIN -> LoginPage(
                        busy = state.busy,
                        onSignIn = onSignIn,
                        onClearFeedback = onClearFeedback,
                        onRegister = {
                            onCancelFlow()
                            page = AuthPage.REGISTER
                        },
                        onForgot = {
                            onClearFeedback()
                            page = AuthPage.FORGOT_EMAIL
                        }
                    )

                    AuthPage.REGISTER -> RegistrationPage(
                        busy = state.busy,
                        initialDraft = state.registrationDraft,
                        onBack = {
                            onCancelFlow()
                            page = AuthPage.LOGIN
                        },
                        onClearFeedback = onClearFeedback,
                        onRegister = onRegister
                    )

                    AuthPage.REGISTER_OTP -> OtpPage(
                        email = state.pendingSignup?.email.orEmpty(),
                        busy = state.busy,
                        resendVersion = state.registrationResendVersion,
                        onVerify = onVerifyRegistration,
                        onResend = onResendRegistration,
                        onClearFeedback = onClearFeedback,
                        onBack = {
                            onReturnToRegistration()
                            page = AuthPage.REGISTER
                        }
                    )

                    AuthPage.FORGOT_EMAIL -> ForgotEmailPage(
                        busy = state.busy,
                        onBack = {
                            onCancelFlow()
                            page = AuthPage.LOGIN
                        },
                        onClearFeedback = onClearFeedback,
                        onSubmit = onRequestPasswordReset
                    )

                    AuthPage.RECOVERY_OTP -> OtpPage(
                        email = state.recoveryEmail.orEmpty(),
                        busy = state.busy,
                        resendVersion = state.recoveryResendVersion,
                        onVerify = onVerifyRecovery,
                        onResend = onResendRecovery,
                        onClearFeedback = onClearFeedback,
                        onBack = {
                            onCancelFlow()
                            page = AuthPage.FORGOT_EMAIL
                        }
                    )

                    AuthPage.NEW_PASSWORD -> NewPasswordPage(
                        busy = state.busy,
                        passwordUpdated = state.passwordUpdated,
                        onSubmit = onResetPassword,
                        onLogin = onLogin,
                        onClearFeedback = onClearFeedback,
                        onBackToSignIn = {
                            onCancelFlow()
                            onClearFeedback()
                            page = AuthPage.LOGIN
                        },
                        onBack = {
                            onCancelFlow()
                            onClearFeedback()
                            page = AuthPage.FORGOT_EMAIL
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginPage(
    busy: Boolean,
    onSignIn: (String, String) -> Unit,
    onClearFeedback: () -> Unit,
    onRegister: () -> Unit,
    onForgot: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    CondoCard {
        Text("Sign in", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(5.dp))
        Text(
            "Your role and permissions are loaded securely from your profile.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        AuthField(
            "Email",
            email,
            {
                email = it
                onClearFeedback()
            },
            KeyboardType.Email,
            onClear = {
                email = ""
                onClearFeedback()
            }
        )
        Spacer(Modifier.height(10.dp))
        AuthField(
            "Password",
            password,
            {
                password = it
                onClearFeedback()
            },
            isPassword = true
        )
        Spacer(Modifier.height(16.dp))
        AuthPrimaryButton("Sign in", busy) {
            onSignIn(email, password)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onForgot) { Text("Forgot password?") }
            TextButton(onClick = onRegister) { Text("Create account") }
        }
    }
}

@Composable
private fun RegistrationPage(
    busy: Boolean,
    initialDraft: RegistrationDraft?,
    onBack: () -> Unit,
    onClearFeedback: () -> Unit,
    onRegister: (RegistrationDraft) -> Unit
) {
    val restoredPhone = PhoneRules.inputDigits(initialDraft?.phone.orEmpty()).removePrefix("60")
    var name by remember(initialDraft) { mutableStateOf(initialDraft?.fullName.orEmpty()) }
    var email by remember(initialDraft) { mutableStateOf(initialDraft?.email.orEmpty()) }
    var phone by remember(initialDraft) { mutableStateOf(restoredPhone) }
    var password by remember(initialDraft) { mutableStateOf(initialDraft?.password.orEmpty()) }
    var confirmPassword by remember(initialDraft) { mutableStateOf(initialDraft?.password.orEmpty()) }
    var role by remember(initialDraft) { mutableStateOf(initialDraft?.role ?: UserRole.RESIDENT) }
    var block by remember(initialDraft) { mutableStateOf(initialDraft?.block ?: "A") }
    var floor by remember(initialDraft) { mutableIntStateOf(initialDraft?.floor ?: 11) }
    var room by remember(initialDraft) { mutableIntStateOf(initialDraft?.room ?: 1) }
    var validation by remember { mutableStateOf<String?>(null) }
    var showValidation by remember { mutableStateOf(false) }
    val nameValidationError = name
        .takeIf { it.isNotBlank() }
        ?.let(FullNameRules::validationMessage)
    val phoneTypingError = phone
        .let(PhoneRules::typingValidationMessage)
    val phoneValidationError = phone
        .takeIf { it.isNotBlank() }
        ?.let(PhoneRules::validationMessage)
    val nameError = when {
        !showValidation -> null
        name.isBlank() -> "Enter your full name."
        else -> nameValidationError
    }
    val phoneError = when {
        !showValidation -> null
        phone.isBlank() -> "Enter your phone number."
        else -> phoneTypingError ?: phoneValidationError
    }

    CondoCard {
        Text("Register", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            RoleChoice(UserRole.RESIDENT, role, { role = it }, Modifier.weight(1f))
            RoleChoice(UserRole.MANAGEMENT, role, { role = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        AuthField(
            label = "Full name",
            value = name,
            onValueChange = {
                name = FullNameRules.updateTypedInput(name, it)
                showValidation = false
                validation = null
                onClearFeedback()
            },
            isError = nameError != null,
            supportingText = nameError,
            autoCorrectEnabled = false,
            onClear = {
                name = ""
                showValidation = false
                validation = null
                onClearFeedback()
            }
        )
        Spacer(Modifier.height(9.dp))
        AuthField(
            "Email",
            email,
            {
                email = it
                showValidation = false
                validation = null
                onClearFeedback()
            },
            KeyboardType.Email,
            onClear = {
                email = ""
                showValidation = false
                validation = null
                onClearFeedback()
            }
        )
        Spacer(Modifier.height(9.dp))
        AuthField(
            label = "Phone number",
            value = phone,
            onValueChange = {
                phone = PhoneRules.limitInput(it)
                showValidation = false
                validation = null
                onClearFeedback()
            },
            prefix = "+60 ",
            isError = phoneError != null,
            supportingText = phoneError
        )
        if (role == UserRole.RESIDENT) {
            Spacer(Modifier.height(14.dp))
            Text("Residential unit", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectorField("Block", block, listOf("A", "B"), Modifier.weight(1f)) { block = it }
                SelectorField("Floor", floor.toString(), (11..40).map(Int::toString), Modifier.weight(1f)) {
                    floor = it.toInt()
                }
                SelectorField(
                    "Room",
                    room.toString().padStart(2, '0'),
                    (1..28).map { it.toString().padStart(2, '0') },
                    Modifier.weight(1f)
                ) { room = it.toInt() }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Unit ${block}-${floor.toString().padStart(2, '0')}-${room.toString().padStart(2, '0')} · Skyline Residences",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(12.dp))
        AuthField(
            "Password",
            password,
            {
                password = it
                showValidation = false
                validation = null
                onClearFeedback()
            },
            isPassword = true
        )
        Spacer(Modifier.height(9.dp))
        AuthField(
            "Confirm password",
            confirmPassword,
            {
                confirmPassword = it
                showValidation = false
                validation = null
                onClearFeedback()
            },
            isPassword = true
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Use 8–16 characters with at least one letter and one number.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        validation?.takeIf { it != nameError && it != phoneError }?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(16.dp))
        AuthPrimaryButton("Create account", busy) {
            showValidation = true
            validation = when {
                name.isBlank() -> "Enter your full name."
                nameValidationError != null -> nameValidationError
                EmailRules.validationMessage(email) != null -> EmailRules.validationMessage(email)
                phone.isBlank() -> "Enter your phone number."
                phoneValidationError != null -> phoneTypingError ?: phoneValidationError
                PasswordRules.validationMessage(password) != null ->
                    PasswordRules.validationMessage(password)
                password != confirmPassword -> "Passwords do not match."
                else -> null
            }
            if (validation == null) {
                onRegister(
                    RegistrationDraft(
                        fullName = name,
                        email = email,
                        phone = phone,
                        password = password,
                        role = role,
                        block = block.takeIf { role == UserRole.RESIDENT },
                        floor = floor.takeIf { role == UserRole.RESIDENT },
                        room = room.takeIf { role == UserRole.RESIDENT }
                    )
                )
            }
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to sign in")
        }
    }
}

@Composable
private fun OtpPage(
    email: String,
    busy: Boolean,
    resendVersion: Int = 0,
    onVerify: (String) -> Unit,
    onResend: () -> Unit,
    onClearFeedback: () -> Unit,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var verifyError by remember { mutableStateOf<String?>(null) }
    var seconds by remember { mutableIntStateOf(OTP_RESEND_COOLDOWN_SECONDS) }

    LaunchedEffect(resendVersion) {
        if (resendVersion > 0) {
            code = ""
            verifyError = null
        }
    }

    LaunchedEffect(email, seconds) {
        if (seconds > 0) {
            delay(1000)
            seconds -= 1
        }
    }

    CondoCard {
        Text("Six-digit verification", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(5.dp))
        Text(
            email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "The code expires after 10 minutes. A resent code replaces the previous code.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        val codeError = verifyError
        OutlinedTextField(
            value = code,
            onValueChange = {
                code = VerificationCodeRules.limitInput(it)
                verifyError = null
                onClearFeedback()
            },
            label = { Text("Verification code") },
            singleLine = true,
            isError = codeError != null,
            supportingText = codeError?.let { message -> { Text(message) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                autoCorrectEnabled = false
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp)
        )
        Spacer(Modifier.height(16.dp))
        AuthPrimaryButton("Verify code", busy) {
            val validationMessage = VerificationCodeRules.submissionValidationMessage(code)
            verifyError = validationMessage
            if (validationMessage == null) onVerify(code)
        }
        TextButton(
            onClick = {
                if (seconds == 0) {
                    onResend()
                    seconds = OTP_RESEND_COOLDOWN_SECONDS
                }
            },
            enabled = seconds == 0 && !busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (seconds > 0) "Resend code in ${seconds}s" else "Resend code")
        }
        Text(
            if (seconds > 0) {
                "Please wait for the countdown before requesting another code."
            } else {
                "You can request one new code at a time."
            },
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

@Composable
private fun ForgotEmailPage(
    busy: Boolean,
    onBack: () -> Unit,
    onClearFeedback: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    CondoCard {
        Text("Forgot password", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(5.dp))
        Text(
            "We will send a six-digit recovery code if the account exists.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        AuthField(
            label = "Email",
            value = email,
            onValueChange = {
                email = it
                emailError = null
                onClearFeedback()
            },
            keyboardType = KeyboardType.Email,
            isError = emailError != null,
            supportingText = emailError,
            onClear = {
                email = ""
                emailError = null
                onClearFeedback()
            }
        )
        Spacer(Modifier.height(16.dp))
        AuthPrimaryButton("Send recovery code", busy) {
            onClearFeedback()
            val validationMessage = RecoveryRules.emailValidationMessage(email)
            if (validationMessage != null) {
                emailError = validationMessage
            } else {
                emailError = null
                onSubmit(email)
            }
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to sign in")
        }
    }
}

@Composable
private fun NewPasswordPage(
    busy: Boolean,
    passwordUpdated: Boolean,
    onSubmit: (String) -> Unit,
    onLogin: () -> Unit,
    onClearFeedback: () -> Unit,
    onBackToSignIn: () -> Unit,
    onBack: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    CondoCard {
        if (passwordUpdated) {
            Text("Password updated", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(5.dp))
            Text(
                "You can now sign in with your new password.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            AuthPrimaryButton("Back to sign in", busy = false) { onBackToSignIn() }
        } else {
            Text("Set new password", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(5.dp))
            Text(
                "Use 8–16 characters with at least one letter and one number.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            AuthField(
                "New password",
                password,
                {
                    password = it
                    error = null
                    onClearFeedback()
                },
                isPassword = true
            )
            Spacer(Modifier.height(9.dp))
            AuthField(
                "Confirm new password",
                confirmation,
                {
                    confirmation = it
                    error = null
                    onClearFeedback()
                },
                isPassword = true
            )
            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(16.dp))
            AuthPrimaryButton("Reset password", busy) {
                error = when {
                    PasswordRules.validationMessage(password) != null ->
                        PasswordRules.validationMessage(password)
                    password != confirmation -> "Passwords do not match."
                    else -> null
                }
                if (error == null) onSubmit(password)
            }
            TextButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
                Text("Log in without changing password")
            }
        }
    }
}

@Composable
private fun FeedbackBanner(error: String?, message: String?) {
    if (error == null && message == null) return
    val isError = error != null
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = error ?: message.orEmpty(),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null,
    isPassword: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    autoCorrectEnabled: Boolean? = null,
    onFocusChanged: (Boolean) -> Unit = {},
    onClear: (() -> Unit)? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(passwordVisible) {
        if (passwordVisible) {
            delay(5_000)
            passwordVisible = false
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        prefix = prefix?.let { { Text(it) } },
        singleLine = true,
        isError = isError,
        supportingText = supportingText?.let { text -> { Text(text) } },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            autoCorrectEnabled = autoCorrectEnabled
        ),
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation(mask = '*')
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        trailingIcon = when {
            isPassword -> {
                {
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier.semantics {
                        contentDescription = if (passwordVisible) {
                            "Hide password"
                        } else {
                            "Show password"
                        }
                    }
                ) {
                    Glyph(
                        type = if (passwordVisible) GlyphType.EYE_OFF else GlyphType.EYE,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
            }
            onClear != null && value.isNotEmpty() -> {
                {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.semantics {
                            contentDescription = "Clear $label"
                        }
                    ) {
                        Glyph(
                            type = GlyphType.CLOSE,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
            else -> null
        },
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { onFocusChanged(it.isFocused) },
        shape = RoundedCornerShape(15.dp)
    )
}

@Composable
private fun AuthPrimaryButton(
    text: String,
    busy: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled && !busy,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(15.dp)
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RoleChoice(
    role: UserRole,
    selected: UserRole,
    onSelect: (UserRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable { onSelect(role) },
        shape = RoundedCornerShape(14.dp),
        color = if (role == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            role.displayName,
            modifier = Modifier.padding(vertical = 12.dp),
            color = if (role == selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SelectorField(
    label: String,
    value: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            shape = RoundedCornerShape(13.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.labelLarge)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
