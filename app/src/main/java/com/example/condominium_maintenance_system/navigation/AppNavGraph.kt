package com.example.condominium_maintenance_system.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.condominium_maintenance_system.data.model.BillingRules
import com.example.condominium_maintenance_system.data.model.BillingSelectionRules
import com.example.condominium_maintenance_system.data.model.ManagementOverviewRules
import com.example.condominium_maintenance_system.data.repository.NotificationRepository
import com.example.condominium_maintenance_system.data.remote.RealtimeSyncRepository
import com.example.condominium_maintenance_system.notifications.PushTokenSync
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.PullRefreshContainer
import com.example.condominium_maintenance_system.navigation.AppNavigationState
import com.example.condominium_maintenance_system.navigation.NavigationDestinationRules
import com.example.condominium_maintenance_system.navigation.VisitorParkingTab
import com.example.condominium_maintenance_system.ui.useraccess.home.AccountScreen
import com.example.condominium_maintenance_system.ui.useraccess.order.AddVisitorScreen
import com.example.condominium_maintenance_system.ui.useraccess.menu.ApprovedOutcomesScreen
import com.example.condominium_maintenance_system.ui.useraccess.home.EditProfileScreen
import com.example.condominium_maintenance_system.ui.useraccess.menu.PendingActionsScreen
import com.example.condominium_maintenance_system.ui.useraccess.menu.UserDirectoryScreen
import com.example.condominium_maintenance_system.ui.useraccess.order.VisitorDetailScreen
import com.example.condominium_maintenance_system.ui.useraccess.order.VisitorParkingScreen
import com.example.condominium_maintenance_system.ui.announcements.home.AnnouncementsScreen
import com.example.condominium_maintenance_system.ui.useraccess.activity.AuthScreen
import com.example.condominium_maintenance_system.ui.billing.order.BillCardPaymentScreen
import com.example.condominium_maintenance_system.ui.billing.order.BillCheckoutScreen
import com.example.condominium_maintenance_system.ui.billing.home.BillingScreen
import com.example.condominium_maintenance_system.ui.billing.menu.CreateBillsScreen
import com.example.condominium_maintenance_system.ui.billing.menu.ManagementBillingScreen
import com.example.condominium_maintenance_system.ui.billing.order.PaymentReviewScreen
import com.example.condominium_maintenance_system.ui.billing.order.PaymentReceiptScreen
import com.example.condominium_maintenance_system.ui.booking.home.BookingScreen
import com.example.condominium_maintenance_system.ui.lostfound.home.CommunityScreen
import com.example.condominium_maintenance_system.ui.lostfound.detail.LostFoundDetailScreen
import com.example.condominium_maintenance_system.ui.home.HomeScreen
import com.example.condominium_maintenance_system.ui.announcements.notification.NotificationHistoryScreen
import com.example.condominium_maintenance_system.ui.maintenance.order.NewRequestScreen
import com.example.condominium_maintenance_system.ui.maintenance.order.RequestSubmittedDialog
import com.example.condominium_maintenance_system.ui.maintenance.home.RequestsScreen
import com.example.condominium_maintenance_system.ui.useraccess.menu.SettingsScreen
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.Canvas
import com.example.condominium_maintenance_system.ui.useraccess.AuthViewModel
import com.example.condominium_maintenance_system.ui.billing.BillingViewModel
import com.example.condominium_maintenance_system.ui.booking.BookingViewModel
import com.example.condominium_maintenance_system.ui.maintenance.MaintenanceViewModel
import com.example.condominium_maintenance_system.ui.billing.ManagementBillingViewModel
import com.example.condominium_maintenance_system.ui.lostfound.LostFoundViewModel
import com.example.condominium_maintenance_system.ui.announcements.NotificationViewModel
import com.example.condominium_maintenance_system.ui.useraccess.ProfileViewModel
import com.example.condominium_maintenance_system.ui.useraccess.VisitorViewModel
import kotlinx.coroutines.launch
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.data.model.MaintenanceRequestDraft
import com.example.condominium_maintenance_system.data.model.NotificationCategory
import com.example.condominium_maintenance_system.data.model.MaintenanceFee
import com.example.condominium_maintenance_system.data.model.BillingScopeMode
import com.example.condominium_maintenance_system.data.model.BillingScope
import com.example.condominium_maintenance_system.data.model.UserProfile

private val appNavigationStateSaver = listSaver<AppNavigationState, String>(
    save = { state ->
        listOf("v2", state.current.name, state.visitorParkingTab.name) +
            state.backStack.map(AppDestination::name)
    },
    restore = { values ->
        if (values.firstOrNull() == "v2") {
            AppNavigationState(
                current = AppDestination.valueOf(values[1]),
                backStack = values.drop(3).map(AppDestination::valueOf),
                visitorParkingTab = VisitorParkingTab.valueOf(values[2])
            )
        } else {
            AppNavigationState(
                current = AppDestination.valueOf(values.first()),
                backStack = values.drop(1).map(AppDestination::valueOf)
            )
        }
    }
)

private val screenOwnedRefreshDestinations = setOf(
    AppDestination.MAINTENANCE,
    AppDestination.BOOKINGS,
    AppDestination.USER_DIRECTORY,
    AppDestination.PENDING_ACTIONS,
    AppDestination.APPROVED_OUTCOMES
)

@Composable
fun AppNavGraph(
    notificationsEnabled: Boolean = true,
    darkMode: Boolean = false,
    onNotificationsChanged: (Boolean) -> Unit = {},
    onDarkModeChanged: (Boolean) -> Unit = {}
) {
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.state.collectAsState()

    when {
        authState.loading -> LoadingScreen()
        authState.profile == null -> AuthScreen(
            state = authState,
            onSignIn = authViewModel::signIn,
            onRegister = authViewModel::beginRegistration,
            onVerifyRegistration = authViewModel::verifyRegistration,
            onResendRegistration = authViewModel::resendRegistrationCode,
            onReturnToRegistration = authViewModel::returnToRegistrationScreen,
            onRequestPasswordReset = authViewModel::requestPasswordReset,
            onVerifyRecovery = authViewModel::verifyRecoveryCode,
            onResendRecovery = authViewModel::resendRecoveryCode,
            onResetPassword = authViewModel::setNewPassword,
            onLogin = authViewModel::continueToApp,
            onCancelFlow = authViewModel::cancelPendingFlow,
            onClearFeedback = authViewModel::clearFeedback
        )

        else -> {
            val profile = authState.profile ?: return
            AuthenticatedCondoTrack(
                signedInProfile = profile,
                onSignedOut = authViewModel::signOut,
                onAccountDeactivated = authViewModel::completeAccountDeactivation,
                authError = authState.error,
                onClearAuthError = authViewModel::clearFeedback,
                onProfileCached = authViewModel::cacheProfile,
                notificationsEnabled = notificationsEnabled,
                darkMode = darkMode,
                onNotificationsChanged = onNotificationsChanged,
                onDarkModeChanged = onDarkModeChanged
            )
        }
    }
}

@Composable
private fun AuthenticatedCondoTrack(
    signedInProfile: UserProfile,
    onSignedOut: () -> Unit,
    onAccountDeactivated: () -> Unit,
    authError: String?,
    onClearAuthError: () -> Unit,
    onProfileCached: (UserProfile) -> Unit,
    notificationsEnabled: Boolean,
    darkMode: Boolean,
    onNotificationsChanged: (Boolean) -> Unit,
    onDarkModeChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val profileViewModel: ProfileViewModel = viewModel(key = "profile:${signedInProfile.id}")
    val visitorViewModel: VisitorViewModel = viewModel(key = "visitor:${signedInProfile.id}")
    val billingViewModel: BillingViewModel = viewModel(key = "billing:${signedInProfile.id}")
    val bookingViewModel: BookingViewModel = viewModel(key = "booking:${signedInProfile.id}")
    val maintenanceViewModel: MaintenanceViewModel = viewModel(key = "maintenance:${signedInProfile.id}")
    val managementBillingViewModel: ManagementBillingViewModel =
        viewModel(key = "management-billing:${signedInProfile.id}")
    val lostFoundViewModel: LostFoundViewModel = viewModel(key = "lost-found:${signedInProfile.id}")
    val notificationViewModel: NotificationViewModel =
        viewModel(key = "notifications:${signedInProfile.id}")
    val notificationRepository = remember { NotificationRepository() }

    val profileState by profileViewModel.state.collectAsState()
    val visitorState by visitorViewModel.state.collectAsState()
    val billingState by billingViewModel.state.collectAsState()
    val bookingState by bookingViewModel.state.collectAsState()
    val maintenanceState by maintenanceViewModel.state.collectAsState()
    val managementBillingState by managementBillingViewModel.state.collectAsState()
    val lostFoundState by lostFoundViewModel.state.collectAsState()
    val notificationState by notificationViewModel.state.collectAsState()
    val currentProfile = profileState.profile
        ?.takeIf { it.id == signedInProfile.id }
        ?: signedInProfile
    val role = signedInProfile.role

    LaunchedEffect(currentProfile) {
        onProfileCached(currentProfile)
    }

    val rootDestination = AppDestination.HOME
    var navigation by rememberSaveable(
        signedInProfile.id,
        stateSaver = appNavigationStateSaver
    ) {
        mutableStateOf(AppNavigationState(current = rootDestination))
    }
    val destination = navigation.current
    var focusedMaintenanceRequestId by rememberSaveable(signedInProfile.id) {
        mutableStateOf<String?>(null)
    }
    var autoManageFocusedRequest by rememberSaveable(signedInProfile.id) {
        mutableStateOf(false)
    }
    var focusedMaintenanceTaskId by rememberSaveable(signedInProfile.id) {
        mutableStateOf<String?>(null)
    }
    var focusedVisitorId by rememberSaveable(signedInProfile.id) {
        mutableStateOf<String?>(null)
    }
    var selectedLostFoundPostId by rememberSaveable(signedInProfile.id) {
        mutableStateOf<String?>(null)
    }
    var selectedBillId by rememberSaveable(signedInProfile.id) {
        mutableStateOf<String?>(null)
    }
    var selectedPaymentMethod by rememberSaveable(signedInProfile.id) {
        mutableStateOf("")
    }
    var selectedReceiptNumber by rememberSaveable(signedInProfile.id) {
        mutableStateOf<String?>(null)
    }
    var homeDrawerOpen by rememberSaveable(signedInProfile.id) { mutableStateOf(false) }
    var deviceToken by remember(signedInProfile.id) { mutableStateOf<String?>(null) }
    var showRequestSubmitted by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }
    val emitNotification: (
        String,
        NotificationCategory,
        String,
        String,
        AppDestination,
        String?,
        String?,
        String
    ) -> Unit = { eventType, category, title, body, route, recipientId, recipientRole, audience ->
        scope.launch {
            notificationRepository.emit(
                notificationViewModel.event(
                    eventType = eventType,
                    category = category,
                    title = title,
                    body = body,
                    route = route,
                    recipientId = recipientId,
                    recipientRole = recipientRole,
                    audience = audience
                )
            )
            notificationViewModel.refresh()
        }
    }
    val authenticatedRefreshing =
        profileState.loading ||
            visitorState.loading ||
            bookingState.loading ||
            maintenanceState.loading ||
            lostFoundState.loading ||
            notificationState.loading ||
            billingState.loading ||
            managementBillingState.loading ||
            billingState.paying ||
            managementBillingState.saving ||
            managementBillingState.deletingBills

    fun refreshCurrentUserData() {
        profileViewModel.load(signedInProfile.id, role)
        visitorViewModel.load(role, signedInProfile.id)
        bookingViewModel.load(currentProfile.id)
        maintenanceViewModel.load(role, signedInProfile.id, currentProfile.unitCode)
        lostFoundViewModel.load()
        notificationViewModel.load(currentProfile)
        when (role) {
            UserRole.RESIDENT -> {
                currentProfile.unitId?.let { unitId ->
                    billingViewModel.load(currentProfile.id, unitId)
                }
            }
            UserRole.MANAGEMENT -> managementBillingViewModel.load()
        }
    }

    val realtimeSync = remember(signedInProfile.id) { RealtimeSyncRepository() }
    DisposableEffect(realtimeSync) {
        realtimeSync.start(scope, ::refreshCurrentUserData)
        onDispose { realtimeSync.stop() }
    }

    LaunchedEffect(signedInProfile.id, role, currentProfile.unitId, notificationsEnabled) {
        profileViewModel.load(signedInProfile.id, role)
        visitorViewModel.load(role, signedInProfile.id)
        bookingViewModel.load(currentProfile.id)
        lostFoundViewModel.load()
        maintenanceViewModel.load(role, signedInProfile.id, currentProfile.unitCode)
        notificationViewModel.load(currentProfile)
        if (notificationsEnabled) {
            PushTokenSync.sync(context) { deviceToken = it }
        }
        if (role == UserRole.RESIDENT && currentProfile.unitId != null) {
            billingViewModel.load(currentProfile.id, currentProfile.unitId)
        } else if (role == UserRole.MANAGEMENT) {
            managementBillingViewModel.load()
        }
    }
    LaunchedEffect(signedInProfile.id, deviceToken, notificationsEnabled) {
        val token = deviceToken
        if (notificationsEnabled && !token.isNullOrBlank()) {
            notificationViewModel.sendWelcomeOnce(currentProfile, token)
        }
    }

    LaunchedEffect(profileState.message, profileState.error) {
        if (profileState.error != null || profileState.message != null) {
            profileState.error?.let { showMessage(it) }
            profileViewModel.clearFeedback()
        }
    }
    LaunchedEffect(visitorState.error) {
        visitorState.error?.let { showMessage(it) }
    }
    LaunchedEffect(billingState.error) {
        billingState.error?.let { showMessage(it) }
    }
    LaunchedEffect(bookingState.message, bookingState.error) {
        if (bookingState.error != null || bookingState.message != null) {
            bookingState.error?.let { showMessage(it) }
            bookingViewModel.clearFeedback()
        }
    }
    LaunchedEffect(maintenanceState.message, maintenanceState.error) {
        if (maintenanceState.error != null || maintenanceState.message != null) {
            maintenanceState.error?.let { showMessage(it) }
            maintenanceViewModel.clearFeedback()
        }
    }
    LaunchedEffect(managementBillingState.message, managementBillingState.error) {
        if (managementBillingState.error != null || managementBillingState.message != null) {
            managementBillingState.error?.let { showMessage(it) }
            managementBillingViewModel.clearFeedback()
        }
    }
    LaunchedEffect(lostFoundState.message, lostFoundState.error) {
        if (lostFoundState.error != null || lostFoundState.message != null) {
            lostFoundState.error?.let { showMessage(it) }
            lostFoundViewModel.clearFeedback()
        }
    }
    LaunchedEffect(notificationState.message, notificationState.error) {
        if (notificationState.error != null || notificationState.message != null) {
            notificationState.error?.let { showMessage(it) }
            notificationViewModel.clearFeedback()
        }
    }
    LaunchedEffect(destination, role) {
        if (destination == AppDestination.BOOKINGS) {
            bookingViewModel.load(currentProfile.id)
        }
        if (role == UserRole.MANAGEMENT &&
            destination in setOf(AppDestination.BILLING, AppDestination.APPROVED_OUTCOMES)
        ) {
            managementBillingViewModel.load()
        }
    }

    LaunchedEffect(signedInProfile.id, billingState.bills) {
        if (role == UserRole.RESIDENT) {
            val outstanding = BillingSelectionRules.outstandingBills(
                billingState.bills,
                BillingRules.todayIso()
            )
            val current = selectedBillId
            val stillValid = current != null && outstanding.any { it.id == current }
            selectedBillId = if (stillValid) current else BillingSelectionRules.initialSelection(outstanding)
        }
    }

    fun navigate(next: AppDestination) {
        val target = NavigationDestinationRules.resolve(role, next)
        navigation = navigation.navigateTo(target)
    }

    fun navigateTab(next: AppDestination) {
        val target = NavigationDestinationRules.resolve(role, next)
        navigation = navigation.selectTab(target)
        homeDrawerOpen = false
    }

    fun goBack() {
        navigation = navigation.goBack(rootDestination)
    }

    fun goRoot() {
        navigation = navigation.selectTab(rootDestination)
    }

    fun replaceDestination(next: AppDestination) {
        navigation = navigation.replace(next)
    }

    fun navigateToReceipt() {
        navigation = navigation.navigateToReceipt()
    }

    fun processBillPayment(
        bill: MaintenanceFee,
        residentId: String,
        unitId: String,
        method: String
    ) {
        billingViewModel.pay(
            bill = bill,
            residentId = residentId,
            unitId = unitId,
            method = method
        ) { payment ->
            emitNotification(
                "PAYMENT_SUCCESS",
                NotificationCategory.PAYMENT,
                "Payment successful",
                "${payment.amount} was received. Receipt ${payment.receiptNumber} is ready.",
                AppDestination.BILLING,
                currentProfile.id,
                null,
                "USER"
            )
            emitNotification(
                "PAYMENT_RECEIVED_FOR_MANAGEMENT",
                NotificationCategory.PAYMENT,
                "Maintenance payment received",
                "${currentProfile.unitCode ?: "A resident"} paid ${payment.amount}.",
                AppDestination.BILLING,
                null,
                "MANAGEMENT",
                "ROLE"
            )
            selectedReceiptNumber = payment.receiptNumber
            navigateToReceipt()
        }
    }

    BackHandler(enabled = destination != rootDestination || homeDrawerOpen) {
        if (homeDrawerOpen) {
            homeDrawerOpen = false
        } else {
            goBack()
        }
    }

    val pendingActionCount = ManagementOverviewRules.pendingCount(
        visitors = visitorState.requests,
        bookings = bookingState.bookings,
        maintenance = maintenanceState.requests
    )
    val approvedOutcomeCount = ManagementOverviewRules.completedCount(
        visitors = visitorState.requests,
        bookings = bookingState.bookings,
        maintenance = maintenanceState.requests,
        paidBills = managementBillingState.paidBills
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            authError?.let { message ->
                SessionErrorBanner(
                    message = message,
                    onDismiss = onClearAuthError
                )
            }
        },
        bottomBar = {
            if (!homeDrawerOpen && destination !in setOf(
                    AppDestination.NEW_REQUEST,
                    AppDestination.VISITOR_PARKING,
                    AppDestination.ADD_VISITOR,
                    AppDestination.LOST_FOUND_DETAIL,
                    AppDestination.SETTINGS,
                    AppDestination.EDIT_PROFILE,
                    AppDestination.USER_DIRECTORY,
                    AppDestination.PENDING_ACTIONS,
                    AppDestination.APPROVED_OUTCOMES,
                    AppDestination.CREATE_BILLS,
                    AppDestination.VISITOR_DETAIL,
                    AppDestination.BILL_CHECKOUT,
                    AppDestination.BILL_CARD_PAYMENT,
                    AppDestination.BILL_PAYMENT_REVIEW,
                    AppDestination.BILL_RECEIPT
                )
            ) {
                CondoBottomBar(
                    role = role,
                    current = destination,
                    onNavigate = ::navigateTab
                )
            }
        }
    ) { innerPadding ->
        PullRefreshContainer(
            refreshing = authenticatedRefreshing,
            onRefresh = ::refreshCurrentUserData,
            enabled = destination !in screenOwnedRefreshDestinations,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        ) {
            when (destination) {
                AppDestination.HOME -> HomeScreen(
                    role = role,
                    profile = currentProfile,
                    announcements = notificationState.announcements,
                    unreadCount = notificationState.unreadCount,
                    loading = notificationState.loading,
                    maintenanceRequests = maintenanceState.requests,
                    maintenanceTasks = maintenanceState.tasks,
                    bookings = bookingState.bookings,
                    pendingVisitorCount = visitorState.requests.count {
                        it.status.equals("Pending", ignoreCase = true)
                    },
                    unpaidBillCount = billingState.bills.count {
                        it.status.equals("UNPAID", ignoreCase = true)
                    },
                    notificationsEnabled = notificationsEnabled,
                    onNavigate = ::navigate,
                    onOpenNotifications = {
                        notificationViewModel.refresh()
                        navigate(AppDestination.NOTIFICATIONS)
                    },
                    onAnnouncementRead = {
                        notificationViewModel.markAnnouncementRead(it)
                    },
                    onDeleteAnnouncement = {
                        notificationViewModel.deleteAnnouncement(it)
                    },
                    onOpenMaintenanceRequest = { requestId ->
                        focusedMaintenanceTaskId = null
                        focusedMaintenanceRequestId = requestId
                        autoManageFocusedRequest = true
                        navigate(AppDestination.MAINTENANCE)
                    },
                    onOpenMaintenanceTask = { taskId, _ ->
                        focusedMaintenanceRequestId = null
                        autoManageFocusedRequest = false
                        focusedMaintenanceTaskId = taskId
                        navigate(AppDestination.MAINTENANCE)
                    },
                    onDrawerOpenChanged = { homeDrawerOpen = it }
                )

                AppDestination.NOTIFICATIONS -> NotificationHistoryScreen(
                    notifications = notificationState.notifications,
                    loading = notificationState.loading,
                    onBack = ::goBack,
                    onMarkAllRead = notificationViewModel::markAllRead,
                    onClearAll = notificationViewModel::clearAll,
                    onDelete = notificationViewModel::deleteNotification,
                    onOpen = { notification ->
                        notificationViewModel.markRead(notification)
                        navigate(notification.route)
                    }
                )

                AppDestination.ACCESS -> AccountScreen(
                    role = role,
                    profile = currentProfile,
                    profiles = profileState.profiles,
                    loading = profileState.loading,
                    unpaidBillCount = billingState.bills.count {
                        it.status.equals("UNPAID", ignoreCase = true)
                    },
                    pendingActionCount = pendingActionCount,
                    approvedOutcomeCount = approvedOutcomeCount,
                    onBack = ::goBack,
                    onOpenBilling = { navigate(AppDestination.BILLING) },
                    onOpenAnnouncements = { navigate(AppDestination.ANNOUNCEMENTS) },
                    onOpenFacilityBooking = { navigate(AppDestination.BOOKINGS) },
                    onOpenMaintenance = { navigate(AppDestination.MAINTENANCE) },
                    onOpenLostFound = { navigate(AppDestination.LOST_FOUND) },
                    onOpenSettings = { navigate(AppDestination.SETTINGS) },
                    onOpenUserDirectory = { navigate(AppDestination.USER_DIRECTORY) },
                    onOpenPendingActions = { navigate(AppDestination.PENDING_ACTIONS) },
                    onOpenApprovedOutcomes = { navigate(AppDestination.APPROVED_OUTCOMES) },
                    onOpenVisitorForm = { navigate(AppDestination.VISITOR_PARKING) },
                    onSignOut = onSignedOut
                )

                AppDestination.SETTINGS -> SettingsScreen(
                    profile = currentProfile,
                    notificationsEnabled = notificationsEnabled,
                    darkMode = darkMode,
                    deletingAccount = profileState.deletingAccount,
                    onBack = ::goBack,
                    onEditProfile = { navigate(AppDestination.EDIT_PROFILE) },
                    onNotificationsChanged = onNotificationsChanged,
                    onDarkModeChanged = onDarkModeChanged,
                    onDeactivateAccount = { password ->
                        profileViewModel.deactivateAccount(password) { deactivated ->
                            if (deactivated) onAccountDeactivated()
                        }
                    }
                )

                AppDestination.EDIT_PROFILE -> EditProfileScreen(
                    profile = currentProfile,
                    saving = profileState.saving,
                    onBack = ::goBack,
                    onUploadAvatar = { uri, resolver ->
                        profileViewModel.uploadAvatar(signedInProfile.id, uri, resolver)
                    },
                    onSave = { update ->
                        profileViewModel.save(
                            userId = signedInProfile.id,
                            update = update
                        ) { saved ->
                            if (saved) goBack()
                        }
                    }
                )

                AppDestination.MAINTENANCE -> RequestsScreen(
                    role = role,
                    profile = currentProfile,
                    requests = maintenanceState.requests,
                    tasks = maintenanceState.tasks,
                    facilities = bookingState.facilities,
                    managementProfiles = profileState.profiles.filter {
                        it.role == UserRole.MANAGEMENT
                    },
                    loading = maintenanceState.loading,
                    saving = maintenanceState.saving,
                    processingId = maintenanceState.processingId,
                    initialRequestId = focusedMaintenanceRequestId,
                    autoManageInitialRequest = autoManageFocusedRequest,
                    initialTaskId = focusedMaintenanceTaskId,
                    onBack = ::goBack,
                    onNewRequest = { navigate(AppDestination.NEW_REQUEST) },
                    onRefresh = ::refreshCurrentUserData,
                    onUpdateRequest = { request, update ->
                        maintenanceViewModel.updateRequest(
                            request = request,
                            update = update,
                            resolver = context.contentResolver,
                            actorId = currentProfile.id.takeIf { role == UserRole.MANAGEMENT },
                            actorName = currentProfile.fullName.takeIf { role == UserRole.MANAGEMENT }
                        ) {
                            val statusLabel = update.status.replace('_', ' ').lowercase()
                                .replaceFirstChar { it.uppercase() }
                            emitNotification(
                                "MAINTENANCE_STATUS",
                                NotificationCategory.MAINTENANCE,
                                "Maintenance request $statusLabel",
                                "${request.title}: your request status was updated.",
                                AppDestination.MAINTENANCE,
                                request.residentId,
                                null,
                                "USER"
                            )
                        }
                    },
                    onDeleteRequest = { request ->
                        maintenanceViewModel.deleteRequest(request, currentProfile.id) {
                            emitNotification(
                                "MAINTENANCE_DELETED",
                                NotificationCategory.MAINTENANCE,
                                "Request deleted",
                                "${request.title} was removed from your active requests.",
                                AppDestination.MAINTENANCE,
                                currentProfile.id,
                                null,
                                "USER"
                            )
                        }
                    },
                    onCreateTask = { draft ->
                        maintenanceViewModel.createTask(currentProfile, draft) {
                            emitNotification(
                                "MAINTENANCE_TASK_CREATED",
                                NotificationCategory.MAINTENANCE,
                                "Maintenance task scheduled",
                                "${draft.title} has been added to the maintenance calendar.",
                                AppDestination.MAINTENANCE,
                                currentProfile.id,
                                null,
                                "USER"
                            )
                            maintenanceViewModel.refresh()
                            bookingViewModel.load(currentProfile.id)
                        }
                    },
                    onStartTask = { task, assignment ->
                        maintenanceViewModel.startTask(
                            task = task,
                            managerId = currentProfile.id,
                            assignment = assignment
                        ) {
                            bookingViewModel.load(currentProfile.id)
                        }
                    },
                    onUpdateTask = { task, status, report, photos ->
                        maintenanceViewModel.updateTask(
                            task = task,
                            managerId = currentProfile.id,
                            status = status,
                            report = report,
                            resolver = context.contentResolver,
                            photoUris = photos
                        ) {
                            emitNotification(
                                "MAINTENANCE_TASK_STATUS",
                                NotificationCategory.MAINTENANCE,
                                if (status == "COMPLETED") "Task completed" else "Task started",
                                "${task.title} is now ${status.replace('_', ' ').lowercase()}.",
                                AppDestination.MAINTENANCE,
                                currentProfile.id,
                                null,
                                "USER"
                            )
                            bookingViewModel.load(currentProfile.id)
                        }
                    },
                    onDeleteTask = { task ->
                        maintenanceViewModel.deleteTask(task)
                    },
                    onInitialRequestHandled = {
                        focusedMaintenanceRequestId = null
                        autoManageFocusedRequest = false
                    },
                    onInitialTaskHandled = { focusedMaintenanceTaskId = null }
                )

                AppDestination.BOOKINGS -> BookingScreen(
                    role = role,
                    residentUnit = currentProfile.unitCode ?: "",
                    bookings = bookingState.bookings,
                    facilities = bookingState.facilities,
                    facilityBlocks = bookingState.facilityBlocks,
                    loading = bookingState.loading,
                    processingId = bookingState.processingId,
                    onBack = ::goBack,
                    onRefresh = ::refreshCurrentUserData,
                    onAddBooking = { booking ->
                        bookingViewModel.add(currentProfile, booking) {
                            emitNotification(
                                "BOOKING_SUBMITTED",
                                NotificationCategory.BOOKING,
                                "Booking request received",
                                "${booking.facility} on ${booking.time} is waiting for management approval.",
                                AppDestination.BOOKINGS,
                                currentProfile.id,
                                null,
                                "USER"
                            )
                            emitNotification(
                                "BOOKING_NEW_FOR_MANAGEMENT",
                                NotificationCategory.BOOKING,
                                "New facility booking",
                                "${currentProfile.unitCode ?: "A resident"} requested ${booking.facility} on ${booking.time}.",
                                AppDestination.BOOKINGS,
                                null,
                                "MANAGEMENT",
                                "ROLE"
                            )
                        }
                    },
                    onBookingAction = { target, status ->
                        bookingViewModel.updateStatus(
                            booking = target,
                            status = status,
                            reviewerId = currentProfile.id.takeIf { role == UserRole.MANAGEMENT },
                            reviewerName = currentProfile.fullName.takeIf { role == UserRole.MANAGEMENT }
                        ) {
                            emitNotification(
                                "BOOKING_STATUS",
                                NotificationCategory.BOOKING,
                                "Booking $status",
                                "${target.facility} on ${target.time} is now $status.",
                                AppDestination.BOOKINGS,
                                target.residentId.takeIf { it.isNotBlank() },
                                null,
                                "USER"
                            )
                        }
                    },
                    onDeleteBooking = { booking ->
                        bookingViewModel.deleteBooking(booking, currentProfile.id)
                    },
                    onDismissBookingHistory = { booking ->
                        bookingViewModel.dismissBookingHistory(booking, currentProfile.id)
                    },
                    onClearBookingHistory = { bookings ->
                        bookingViewModel.clearBookingHistory(bookings, currentProfile.id)
                    },
                    onAddFacility = { name, symbol -> bookingViewModel.addFacility(name, symbol) },
                    onDeleteFacility = { bookingViewModel.deleteFacility(it) },
                    onAction = showMessage
                )

                AppDestination.LOST_FOUND -> CommunityScreen(
                    currentProfile = currentProfile,
                    items = lostFoundState.items,
                    loading = lostFoundState.loading,
                    onBack = ::goBack,
                    onAddPost = { kind, title, description, contact, onPosted ->
                        lostFoundViewModel.addPost(
                            currentProfile,
                            kind,
                            title,
                            description,
                            contact
                        ) {
                            emitNotification(
                                "LOST_FOUND_POSTED",
                                NotificationCategory.LOST_FOUND,
                                "$kind item posted",
                                "$title · $description",
                                AppDestination.LOST_FOUND,
                                null,
                                null,
                                "ALL"
                            )
                            onPosted()
                        }
                    },
                    onOpenPost = { item ->
                        selectedLostFoundPostId = item.id
                        navigate(AppDestination.LOST_FOUND_DETAIL)
                    }
                )

                AppDestination.LOST_FOUND_DETAIL -> {
                    val selectedItem = lostFoundState.items.firstOrNull {
                        it.id == selectedLostFoundPostId
                    }
                    LostFoundDetailScreen(
                        item = selectedItem,
                        profile = currentProfile,
                        loading = lostFoundState.loading,
                        onBack = {
                            selectedLostFoundPostId = null
                            goBack()
                        },
                        onToggleClaimStatus = { item ->
                            val status = item.toggledClaimStatus()
                            lostFoundViewModel.toggleClaimStatus(currentProfile, item) {
                                emitNotification(
                                    "LOST_FOUND_STATUS",
                                    NotificationCategory.LOST_FOUND,
                                    "Lost & found updated",
                                    "${item.title} is now $status.",
                                    AppDestination.LOST_FOUND,
                                    null,
                                    null,
                                    "ALL"
                                )
                            }
                        },
                        onDeletePost = { item ->
                            lostFoundViewModel.deletePost(currentProfile, item) {
                                selectedLostFoundPostId = null
                                goBack()
                            }
                        },
                        onAddComment = { item, body ->
                            lostFoundViewModel.addComment(currentProfile, item, body)
                        },
                        onDeleteComment = {
                            lostFoundViewModel.deleteComment(currentProfile, it)
                        }
                    )
                }

                AppDestination.ANNOUNCEMENTS -> AnnouncementsScreen(
                    role = role,
                    announcements = notificationState.announcements,
                    loading = notificationState.loading,
                    onBack = ::goBack,
                    onPost = { title, body, pinned ->
                        notificationViewModel.postAnnouncement(currentProfile, title, body, pinned)
                    },
                    onMarkRead = notificationViewModel::markAnnouncementRead,
                    onDelete = { notificationViewModel.deleteAnnouncement(it) },
                    onAction = showMessage
                )

                AppDestination.BILLING -> {
                    if (role == UserRole.RESIDENT) {
                        BillingScreen(
                            bills = billingState.bills,
                            payments = billingState.payments,
                            loading = billingState.loading,
                            paying = billingState.paying,
                            selectedBillId = selectedBillId,
                            onBillSelected = { selectedBillId = it },
                            onContinuePayment = { navigate(AppDestination.BILL_CHECKOUT) },
                            onOpenReceipt = { payment ->
                                selectedReceiptNumber = payment.receiptNumber
                                navigateToReceipt()
                            },
                            onBack = ::goBack
                        )
                    } else {
                        ManagementBillingScreen(
                            month = managementBillingState.month,
                            bills = managementBillingState.bills,
                            monthLabel = managementBillingState.monthLabel,
                            loading = managementBillingState.loading,
                            deletingBills = managementBillingState.deletingBills,
                            onBack = ::goBack,
                            onCreateBills = { navigate(AppDestination.CREATE_BILLS) },
                            onDeleteMonth = { password, onSuccess ->
                                managementBillingViewModel.deleteMonthBills(password, onSuccess)
                            },
                            onPreviousMonth = { managementBillingViewModel.changeMonth(-1) },
                            onNextMonth = { managementBillingViewModel.changeMonth(1) }
                        )
                    }
                }

                AppDestination.BILL_CHECKOUT -> {
                    val unitId = currentProfile.unitId
                    val bill = billingState.bills.firstOrNull {
                        it.id == selectedBillId && !it.status.equals("PAID", ignoreCase = true)
                    }
                    if (bill != null && unitId != null) {
                        BillCheckoutScreen(
                            bill = bill,
                            unitCode = currentProfile.unitCode ?: "",
                            selectedMethod = selectedPaymentMethod,
                            paying = billingState.paying,
                            onBack = ::goBack,
                            onMethodSelected = { selectedPaymentMethod = it },
                            onConfirm = {
                                navigate(BillingRules.paymentDestination(selectedPaymentMethod))
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) { replaceDestination(AppDestination.BILLING) }
                    }
                }

                AppDestination.BILL_CARD_PAYMENT -> {
                    val unitId = currentProfile.unitId
                    val bill = billingState.bills.firstOrNull {
                        it.id == selectedBillId && !it.status.equals("PAID", ignoreCase = true)
                    }
                    if (bill != null &&
                        unitId != null &&
                        BillingRules.requiresCardDetails(selectedPaymentMethod)
                    ) {
                        BillCardPaymentScreen(
                            bill = bill,
                            unitCode = currentProfile.unitCode ?: "",
                            paymentMethod = selectedPaymentMethod,
                            processing = billingState.paying,
                            onBack = ::goBack,
                            onPay = {
                                processBillPayment(
                                    bill,
                                    currentProfile.id,
                                    unitId,
                                    selectedPaymentMethod
                                )
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) { replaceDestination(AppDestination.BILL_CHECKOUT) }
                    }
                }

                AppDestination.BILL_PAYMENT_REVIEW -> {
                    val unitId = currentProfile.unitId
                    val bill = billingState.bills.firstOrNull {
                        it.id == selectedBillId && !it.status.equals("PAID", ignoreCase = true)
                    }
                    if (bill != null &&
                        unitId != null &&
                        BillingRules.isSupportedPaymentMethod(selectedPaymentMethod)
                    ) {
                        PaymentReviewScreen(
                            bill = bill,
                            unitCode = currentProfile.unitCode ?: "",
                            paymentMethod = selectedPaymentMethod,
                            processing = billingState.paying,
                            onBack = ::goBack,
                            onProcessPayment = {
                                processBillPayment(
                                    bill,
                                    currentProfile.id,
                                    unitId,
                                    selectedPaymentMethod
                                )
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) { replaceDestination(AppDestination.BILL_CHECKOUT) }
                    }
                }

                AppDestination.BILL_RECEIPT -> {
                    val payment = billingState.payments.firstOrNull {
                        it.receiptNumber == selectedReceiptNumber
                    }
                    val bill = payment?.let { p ->
                        billingState.bills.firstOrNull { it.id == p.billId }
                    }
                    if (payment != null && bill != null) {
                        PaymentReceiptScreen(
                            payment = payment,
                            bill = bill,
                            unitCode = currentProfile.unitCode ?: "",
                            onBackToBills = ::goBack,
                            onBackHome = ::goRoot
                        )
                    } else {
                        LaunchedEffect(Unit) { replaceDestination(AppDestination.BILLING) }
                    }
                }

                AppDestination.USER_DIRECTORY -> UserDirectoryScreen(
                    profiles = profileState.profiles,
                    onBack = ::goBack,
                    activatingProfileId = profileState.activatingAccountId,
                    onActivateAccount = { profile ->
                        profileViewModel.activateAccount(profile.id)
                    },
                    refreshing = authenticatedRefreshing,
                    onRefresh = ::refreshCurrentUserData
                )

                AppDestination.PENDING_ACTIONS -> PendingActionsScreen(
                    visitors = visitorState.requests,
                    bookings = bookingState.bookings,
                    maintenanceRequests = maintenanceState.requests,
                    visitorProcessingId = visitorState.processingId,
                    maintenanceProcessingId = maintenanceState.processingId,
                    bookingProcessingId = bookingState.processingId,
                    onBack = ::goBack,
                    refreshing = authenticatedRefreshing,
                    onRefresh = ::refreshCurrentUserData,
                    onVisitorDecision = { visitor, status ->
                        visitorViewModel.review(
                            request = visitor,
                            status = status,
                            role = role,
                            userId = currentProfile.id,
                            reviewerName = currentProfile.fullName
                        ) {
                            emitNotification(
                                "VISITOR_REVIEWED",
                                NotificationCategory.VISITOR,
                                "Visitor pass $status",
                                "${visitor.name}'s visitor request was $status.",
                                AppDestination.ACCESS,
                                visitor.residentId.takeIf { it.isNotBlank() },
                                null,
                                "USER"
                            )
                        }
                    },
                    onBookingDecision = { booking, status ->
                        bookingViewModel.updateStatus(
                            booking = booking,
                            status = status,
                            reviewerId = currentProfile.id,
                            reviewerName = currentProfile.fullName
                        ) {
                            emitNotification(
                                "BOOKING_STATUS",
                                NotificationCategory.BOOKING,
                                "Booking $status",
                                "${booking.facility} on ${booking.time} is now $status.",
                                AppDestination.BOOKINGS,
                                booking.residentId.takeIf { it.isNotBlank() },
                                null,
                                "USER"
                            )
                        }
                    },
                    onReviewMaintenance = { request ->
                        focusedMaintenanceTaskId = null
                        focusedMaintenanceRequestId = request.id
                        autoManageFocusedRequest = false
                        navigate(AppDestination.MAINTENANCE)
                    }
                )

                AppDestination.APPROVED_OUTCOMES -> ApprovedOutcomesScreen(
                    visitors = visitorState.requests,
                    bookings = bookingState.bookings,
                    maintenanceRequests = maintenanceState.requests,
                    bills = managementBillingState.paidBills,
                    onBack = ::goBack,
                    refreshing = authenticatedRefreshing,
                    onRefresh = ::refreshCurrentUserData
                )

                AppDestination.CREATE_BILLS -> CreateBillsScreen(
                    month = managementBillingState.month,
                    monthLabel = managementBillingState.monthLabel,
                    units = managementBillingState.units,
                    existingBills = managementBillingState.bills,
                    loading = managementBillingState.loading,
                    saving = managementBillingState.saving,
                    onBack = ::goBack,
                    onMonthSelected = managementBillingViewModel::selectMonth,
                    onIssue = { amount, dueDate ->
                        managementBillingViewModel.issueBills(
                            scope = com.example.condominium_maintenance_system.data.model.BillingScope(
                                mode = com.example.condominium_maintenance_system.data.model.BillingScopeMode.ALL
                            ),
                            amountText = amount,
                            dueDateText = dueDate
                        ) {
                            emitNotification(
                                "BILLS_ISSUED",
                                NotificationCategory.PAYMENT,
                                "New maintenance bill",
                                "A new maintenance bill is available in your account.",
                                AppDestination.BILLING,
                                null,
                                "RESIDENT",
                                "ROLE"
                            )
                            goBack()
                        }
                    }
                )

                AppDestination.NEW_REQUEST -> NewRequestScreen(
                    onBack = ::goBack,
                    submitting = maintenanceState.saving,
                    onSubmit = { category, title, description, urgency, photos ->
                        maintenanceViewModel.submitRequest(
                            profile = currentProfile,
                            draft = MaintenanceRequestDraft(
                                title = title,
                                category = category,
                                description = description,
                                urgency = urgency,
                                photoUris = photos
                            ),
                            resolver = context.contentResolver
                        ) {
                            emitNotification(
                                "MAINTENANCE_SUBMITTED",
                                NotificationCategory.MAINTENANCE,
                                "Request received",
                                "$title is pending management review.",
                                AppDestination.MAINTENANCE,
                                currentProfile.id,
                                null,
                                "USER"
                            )
                            emitNotification(
                                "MAINTENANCE_NEW_FOR_MANAGEMENT",
                                NotificationCategory.MAINTENANCE,
                                "New maintenance request",
                                "${currentProfile.unitCode ?: "A resident"} submitted: $title.",
                                AppDestination.MAINTENANCE,
                                null,
                                "MANAGEMENT",
                                "ROLE"
                            )
                            goBack()
                            showRequestSubmitted = true
                        }
                    }
                )

                AppDestination.VISITOR_PARKING -> VisitorParkingScreen(
                    visitors = visitorState.requests,
                    loading = visitorState.loading,
                    processingId = visitorState.processingId,
                    activePass = visitorState.activePass,
                    selectedTab = navigation.visitorParkingTab,
                    onBack = ::goBack,
                    onTabSelected = { navigation = navigation.selectVisitorParkingTab(it) },
                    onAddVisitor = { navigate(AppDestination.ADD_VISITOR) },
                    onOpenPass = { visitor -> visitorViewModel.openPass(visitor, currentProfile.id) },
                    onOpenDetail = { visitor ->
                        focusedVisitorId = visitor.id
                        navigate(AppDestination.VISITOR_DETAIL)
                    },
                    onClosePass = visitorViewModel::closePass
                )

                AppDestination.ADD_VISITOR -> AddVisitorScreen(
                    submitting = visitorState.loading,
                    onBack = ::goBack,
                    onSubmit = {
                        visitorViewModel.add(currentProfile, it) {
                            emitNotification(
                                "VISITOR_SUBMITTED",
                                NotificationCategory.VISITOR,
                                "Visitor request submitted",
                                "${it.name} will be checked by management before arrival.",
                                AppDestination.VISITOR_PARKING,
                                currentProfile.id,
                                null,
                                "USER"
                            )
                            emitNotification(
                                "VISITOR_NEW_FOR_MANAGEMENT",
                                NotificationCategory.VISITOR,
                                "New visitor request",
                                "${currentProfile.unitCode ?: "A resident"} requested a visitor pass for ${it.name}.",
                                AppDestination.PENDING_ACTIONS,
                                null,
                                "MANAGEMENT",
                                "ROLE"
                            )
                            goBack()
                        }
                    }
                )

                AppDestination.VISITOR_DETAIL -> {
                    val visitor = visitorState.requests.firstOrNull { it.id == focusedVisitorId }
                    if (visitor != null) {
                        VisitorDetailScreen(
                            visitor = visitor,
                            onBack = {
                                focusedVisitorId = null
                                goBack()
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) { goBack() }
                    }
                }
            }
        }
    }

    if (showRequestSubmitted) {
        RequestSubmittedDialog(
            onDismiss = { showRequestSubmitted = false }
        )
    }
}

@Composable
private fun SessionErrorBanner(
    message: String,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            IconButton(onClick = onDismiss) {
                Glyph(
                    type = GlyphType.CLOSE,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primaryContainer, Canvas)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = BlueDeep)
            Text(
                "Restoring your CondoTrack session…",
                modifier = Modifier.padding(top = 14.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
