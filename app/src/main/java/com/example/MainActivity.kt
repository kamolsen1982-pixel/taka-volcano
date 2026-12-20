package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.performSignOut
import com.example.data.AdminRepository
import com.example.data.TakaRepository
import com.example.data.UiState
import com.example.ui.components.AnnouncementMarqueeBanner
import com.example.ui.navigation.Routes
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AppDownloadScreen
import com.example.ui.screens.AppLoginUnlockScreen
import com.example.ui.screens.AuthLandingScreen
import com.example.ui.screens.CompleteRegistrationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferralScreen
import com.example.ui.screens.RewardDetailsScreen
import com.example.ui.screens.SmsEarningScreen
import com.example.ui.screens.SubmissionDetailScreen
import com.example.ui.screens.TaskDetailScreen
import com.example.ui.screens.TasksDashboardScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WelcomeInstallPromptDialog
import com.example.ui.screens.WhatsAppConnectScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TakaVolcanoTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurpleContainer
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.AppFeedback
import com.example.viewmodel.TakaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var deepLinkReferralCode by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractReferralCode(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(DeepBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianSurface.toArgb())
        )

        setContent {
            TakaVolcanoTheme {
                TakaVolcanoRoot(
                    capturedReferralCode = deepLinkReferralCode,
                    onReferralConsumed = { deepLinkReferralCode = "" }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractReferralCode(intent)
    }

    private fun extractReferralCode(intent: Intent?) {
        val uri = intent?.data ?: return
        val code = uri.getQueryParameter("code")
            ?: uri.getQueryParameter("ref")
            ?: uri.lastPathSegment?.takeIf { it != "ref" }
        val clean = code?.trim()?.uppercase()?.filter { it.isLetterOrDigit() }.orEmpty()
        if (clean.length in 4..24) {
            deepLinkReferralCode = clean
        }
    }
}

@Composable
private fun TakaVolcanoRoot(
    capturedReferralCode: String,
    onReferralConsumed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authRepository = remember(context) {
        val dbId = context.getString(R.string.firestore_database_id)
        TakaRepository(FirebaseFirestore.getInstance(dbId))
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var draftFullName by remember { mutableStateOf("") }
    var draftMobileNumber by remember { mutableStateOf("") }
    var draftReferralCode by remember { mutableStateOf("") }
    var draftPassword by remember { mutableStateOf("") }
    var pendingAuthToast by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthLandingScreen(
            repository = authRepository,
            pendingReferralCode = capturedReferralCode,
            onSaveRegistrationDraft = { name, mobile, ref, password ->
                draftFullName = name
                draftMobileNumber = mobile
                draftReferralCode = ref
                draftPassword = password
            },
            onAuthCompleted = { _, message ->
                pendingAuthToast = message
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedApp(
                currentUserId = user.uid,
                defaultDisplayName = draftFullName.ifBlank { user.displayName.orEmpty() },
                defaultMobileNumber = user.phoneNumber.orEmpty().ifBlank { draftMobileNumber },
                defaultPassword = draftPassword,
                verifiedEmail = user.email.orEmpty(),
                initialAuthMessage = pendingAuthToast,
                onConsumeAuthMessage = { pendingAuthToast = null },
                capturedReferralCode = capturedReferralCode.ifBlank { draftReferralCode },
                onReferralConsumed = {
                    draftFullName = ""
                    draftMobileNumber = ""
                    draftReferralCode = ""
                    draftPassword = ""
                    onReferralConsumed()
                },
                onSignOut = {
                    draftFullName = ""
                    draftMobileNumber = ""
                    draftReferralCode = ""
                    draftPassword = ""
                    pendingAuthToast = null
                    performSignOut(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainBottomTabs = listOf(
    BottomNavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(Routes.REFERRAL, "Team", Icons.Filled.GroupAdd, Icons.Outlined.GroupAdd),
    BottomNavTab(Routes.WITHDRAW, "Withdraw", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    BottomNavTab(Routes.PROFILE, "My Account", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
private fun AuthenticatedApp(
    currentUserId: String,
    defaultDisplayName: String,
    defaultMobileNumber: String,
    defaultPassword: String,
    verifiedEmail: String,
    initialAuthMessage: String?,
    onConsumeAuthMessage: () -> Unit,
    capturedReferralCode: String,
    onReferralConsumed: () -> Unit,
    onSignOut: () -> Unit
) {
    val vm: TakaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                TakaViewModel(TakaRepository(db), currentUserId)
            }
        }
    )

    val adminVm: AdminViewModel = viewModel(
        key = "admin_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                AdminViewModel(AdminRepository(db))
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val walletState by vm.walletState.collectAsStateWithLifecycle()
    val appConfig by vm.appConfig.collectAsStateWithLifecycle()
    val announcements by vm.announcements.collectAsStateWithLifecycle()
    val tasksState by vm.activeTasks.collectAsStateWithLifecycle()
    val submissionsState by vm.submissions.collectAsStateWithLifecycle()
    val smsState by vm.smsRecords.collectAsStateWithLifecycle()
    val transactionsState by vm.transactions.collectAsStateWithLifecycle()
    val withdrawalsState by vm.withdrawals.collectAsStateWithLifecycle()
    val referralsState by vm.referrals.collectAsStateWithLifecycle()
    val referralRewards by vm.referralRewards.collectAsStateWithLifecycle()
    val todayEarnings by vm.todayEarnings.collectAsStateWithLifecycle()
    val notificationsState by vm.notifications.collectAsStateWithLifecycle()
    val hasAppPassword by vm.hasAppPassword.collectAsStateWithLifecycle()
    val appSessionUnlocked by vm.appSessionUnlocked.collectAsStateWithLifecycle()
    val whatsAppRequests by vm.whatsAppRequests.collectAsStateWithLifecycle()
    val activePrivateCode by vm.activePrivateCode.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val showWelcomeDialog by vm.justRegisteredWithWelcome.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showToast(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    LaunchedEffect(initialAuthMessage) {
        if (!initialAuthMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(initialAuthMessage)
            onConsumeAuthMessage()
        }
    }

    LaunchedEffect(Unit) {
        vm.feedback.collect { fb ->
            when (fb) {
                is AppFeedback.Success -> snackbarHostState.showSnackbar(fb.message)
                is AppFeedback.Error -> snackbarHostState.showSnackbar("Error: ${fb.message}")
            }
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val wallet = (walletState as? UiState.Success)?.data
    val tasks = (tasksState as? UiState.Success)?.data ?: emptyList()
    val submissions = (submissionsState as? UiState.Success)?.data ?: emptyList()
    val smsRecords = (smsState as? UiState.Success)?.data ?: emptyList()
    val transactions = (transactionsState as? UiState.Success)?.data ?: emptyList()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data ?: emptyList()
    val referrals = (referralsState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val unreadCount = notifications.count { !it.read }

    var autoSubmitAttempted by remember { mutableStateOf(false) }

    LaunchedEffect(profileState, autoSubmitAttempted) {
        val loaded = profileState is UiState.Success
        if (!loaded) return@LaunchedEffect
        if (profile != null) {
            if (defaultPassword.isNotEmpty()) {
                onReferralConsumed()
            }
            return@LaunchedEffect
        }
        val validPhone = defaultMobileNumber.filter(Char::isDigit).length >= 10
        if (!autoSubmitAttempted && defaultDisplayName.trim().length >= 2 && validPhone && defaultPassword.length >= 6) {
            autoSubmitAttempted = true
            vm.registerUser(
                fullName = defaultDisplayName.trim(),
                mobileNumber = defaultMobileNumber.trim(),
                referralCode = capturedReferralCode,
                password = defaultPassword
            ) {
                onReferralConsumed()
            }
        }
    }

    if (profileState is UiState.Loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = VolcanoGold)
        }
        return
    }

    if (profile == null) {
        Scaffold(
            containerColor = DeepBlack,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (data.visuals.message.startsWith("Error:")) StatusFailed else VolcanoPurpleContainer,
                        contentColor = TextWhite
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                CompleteRegistrationScreen(
                    defaultName = defaultDisplayName,
                    verifiedPhone = defaultMobileNumber,
                    verifiedEmail = verifiedEmail,
                    defaultPassword = defaultPassword,
                    initialReferralCode = capturedReferralCode,
                    welcomeBonusAmount = appConfig.welcomeBonus,
                    isBusy = isBusy,
                    onSubmit = { name, phone, refCode, password ->
                        vm.registerUser(name, phone, refCode, password) {
                            onReferralConsumed()
                        }
                    },
                    onChangeNumber = onSignOut
                )
            }
        }
        return
    }

    if (hasAppPassword && !appSessionUnlocked) {
        Scaffold(
            containerColor = DeepBlack,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (data.visuals.message.startsWith("Error:")) StatusFailed else VolcanoPurpleContainer,
                        contentColor = TextWhite
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AppLoginUnlockScreen(
                    profile = profile,
                    isBusy = isBusy,
                    onLogin = { mobileNumber, password ->
                        vm.verifyAppLogin(mobileNumber, password, profile)
                    },
                    onResetPassword = { newPass, onDone ->
                        vm.setOrResetAppPassword(newPass, onDone)
                    },
                    onSwitchAccount = onSignOut
                )
            }
        }
        return
    }

    LaunchedEffect(profile.userId) {
        vm.refreshLastSeen()
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.bottomTabs

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = DeepBlack,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (data.visuals.message.startsWith("Error:")) StatusFailed else StatusSuccess,
                    contentColor = Color(0xFF0A0812)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = ObsidianSurface,
                    tonalElevation = 0.dp
                ) {
                    mainBottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = VolcanoGold,
                                selectedTextColor = VolcanoGold,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = VolcanoPurpleContainer
                            ),
                            modifier = Modifier.testTag("bottom_tab_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { padding ->
        val unreadAdminNotices = notifications.filter { it.type == "admin_notice" && !it.read }
        val bannerParts = buildList {
            unreadAdminNotices.forEach { add("${it.title}: ${it.message}") }
            announcements.forEach { add("${it.title}: ${it.message}") }
        }
        val showGlobalBanner = bannerParts.isNotEmpty() && currentRoute != Routes.ADMIN_PANEL

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (showGlobalBanner) {
                AnnouncementMarqueeBanner(
                    title = if (unreadAdminNotices.isNotEmpty()) "ADMIN MESSAGE" else "NOTICE",
                    message = bannerParts.joinToString("   ★   "),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable { navController.navigate(Routes.NOTIFICATIONS) }
                        .testTag("global_admin_marquee_banner")
                )
            }

            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
            composable(Routes.HOME) {
                HomeScreen(
                    userName = profile.fullName,
                    referralCode = profile.referralCode,
                    wallet = wallet,
                    todayEarnings = todayEarnings,
                    whatsappTaskReward = appConfig.whatsappTaskReward,
                    whatsappStatus = profile.whatsappStatus,
                    isAdmin = isAdmin,
                    unreadNotificationCount = unreadCount,
                    onProfileClick = { navigateTab(Routes.PROFILE) },
                    onAdminPanelClick = { navController.navigate(Routes.ADMIN_PANEL) },
                    onWithdrawClick = { navigateTab(Routes.WITHDRAW) },
                    onWhatsAppClick = { navController.navigate(Routes.WHATSAPP_CONNECT) },
                    onTasksClick = { navController.navigate(Routes.TASKS) },
                    onSmsEarningClick = { navController.navigate(Routes.SMS_EARNING) },
                    onNotificationClick = { navController.navigate(Routes.NOTIFICATIONS) }
                )
            }

            composable(Routes.TASKS) {
                TasksDashboardScreen(
                    tasks = tasks,
                    submissions = submissions,
                    onOpenTask = { taskId -> navController.navigate(Routes.taskDetail(taskId)) },
                    onOpenSubmission = { subId -> navController.navigate(Routes.submissionDetail(subId)) },
                    onOpenSmsEarning = { navController.navigate(Routes.SMS_EARNING) }
                )
            }

            composable(Routes.REFERRAL) {
                ReferralScreen(
                    profile = profile,
                    referrals = referrals,
                    referralRewards = referralRewards,
                    referralBonusAmount = appConfig.referralBonus,
                    lifetimeShareEnabled = appConfig.lifetimeShareEnabled,
                    onMessage = ::showToast,
                    onInstallAppClick = { navController.navigate(Routes.APP_DOWNLOAD) }
                )
            }

            composable(Routes.WALLET) {
                WalletScreen(
                    wallet = wallet,
                    transactions = transactions,
                    onWithdrawClick = { navigateTab(Routes.WITHDRAW) }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    profile = profile,
                    wallet = wallet,
                    isAdmin = isAdmin,
                    hasAppPassword = hasAppPassword,
                    unreadCount = unreadCount,
                    onMessage = ::showToast,
                    onUpdateName = vm::updateFullName,
                    onSavePassword = vm::setOrResetAppPassword,
                    onLockSession = vm::lockAppSession,
                    onOpenWithdraw = { navigateTab(Routes.WITHDRAW) },
                    onOpenTasks = { navController.navigate(Routes.TASKS) },
                    onOpenRewardDetails = { navController.navigate(Routes.REWARD_DETAILS) },
                    onOpenWhatsApp = { navController.navigate(Routes.WHATSAPP_CONNECT) },
                    onOpenSmsEarning = { navController.navigate(Routes.SMS_EARNING) },
                    onOpenAppDownload = { navController.navigate(Routes.APP_DOWNLOAD) },
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenAdminPanel = { navController.navigate(Routes.ADMIN_PANEL) },
                    onLogout = {
                        if (hasAppPassword) vm.lockAppSession() else onSignOut()
                    }
                )
            }

            composable(Routes.WITHDRAW) {
                WithdrawScreen(
                    userName = profile.fullName,
                    referralCode = profile.referralCode,
                    wallet = wallet,
                    todayEarnings = todayEarnings,
                    minWithdrawal = appConfig.minWithdrawal,
                    withdrawals = withdrawals,
                    transactions = transactions,
                    isBusy = isBusy,
                    onBack = null,
                    onSubmitWithdrawal = { method, acct, amt, onDone ->
                        vm.submitWithdrawal(profile.fullName, method, acct, amt, onDone)
                    }
                )
            }

            composable(Routes.REWARD_DETAILS) {
                RewardDetailsScreen(
                    config = appConfig,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.WHATSAPP_CONNECT) {
                WhatsAppConnectScreen(
                    profile = profile,
                    requests = whatsAppRequests,
                    privateCode = activePrivateCode,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onRequestLink = { code, num -> vm.createWhatsAppRequest(profile, code, num) },
                    onDisconnect = vm::disconnectWhatsApp,
                    onMessage = ::showToast
                )
            }

            composable(Routes.SMS_EARNING) {
                SmsEarningScreen(
                    userName = profile.fullName,
                    ratePerSms = appConfig.smsRewardRate,
                    smsRecords = smsRecords,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onSubmitSms = { campaign, rCount, dCount, msgId, consent, onDone ->
                        vm.submitSmsRecord(profile.fullName, campaign, rCount, dCount, msgId, consent, onDone)
                    }
                )
            }

            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen(
                    notifications = notifications,
                    onBack = { navController.popBackStack() },
                    onMarkRead = vm::markNotificationRead,
                    onMarkAllRead = { vm.markAllNotificationsRead(notifications) }
                )
            }

            composable(Routes.APP_DOWNLOAD) {
                AppDownloadScreen(
                    config = appConfig,
                    onBack = { navController.popBackStack() },
                    onMessage = ::showToast
                )
            }

            composable(
                route = Routes.TASK_DETAIL,
                arguments = listOf(navArgument("taskId") { type = NavType.StringType })
            ) { entry ->
                val taskId = entry.arguments?.getString("taskId").orEmpty()
                val task = tasks.find { it.id == taskId }
                TaskDetailScreen(
                    task = task,
                    userName = profile.fullName,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onSubmit = { t, uName, details ->
                        vm.submitTask(t, uName, details) { newSubId ->
                            navController.navigate(Routes.submissionDetail(newSubId)) {
                                popUpTo(Routes.TASKS)
                            }
                        }
                    }
                )
            }

            composable(
                route = Routes.SUBMISSION_DETAIL,
                arguments = listOf(navArgument("submissionId") { type = NavType.StringType })
            ) { entry ->
                val subId = entry.arguments?.getString("submissionId").orEmpty()
                val sub = submissions.find { it.id == subId }
                SubmissionDetailScreen(
                    submission = sub,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ADMIN_PANEL) {
                if (isAdmin) {
                    AdminPanelScreen(
                        adminVm = adminVm,
                        currentConfig = appConfig,
                        onFeedback = { fb ->
                            showToast(
                                when (fb) {
                                    is AppFeedback.Success -> fb.message
                                    is AppFeedback.Error -> "Error: ${fb.message}"
                                }
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    val ctx = LocalContext.current
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepBlack)
                            .padding(24.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Admin Access Required",
                            style = MaterialTheme.typography.headlineSmall,
                            color = VolcanoGold
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        Text(
                            text = "Mobile: ${profile.mobileNumber}\nUser ID: ${profile.userId}\n\nTo grant Admin Panel access to this mobile account, add this User ID as a document in Firestore collection 'admins'.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                        androidx.compose.material3.Button(
                            onClick = {
                                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("Admin User ID", profile.userId))
                                showToast("User ID copied!")
                            },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = VolcanoGold,
                                contentColor = Color(0xFF1A1200)
                            )
                        ) {
                            Text("Copy User ID")
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        androidx.compose.material3.OutlinedButton(onClick = { vm.refreshAdminStatus() }) {
                            Text("Re-check Admin Access", color = TextWhite)
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        androidx.compose.material3.OutlinedButton(onClick = onSignOut) {
                            Text("Switch Account / Admin Login", color = VolcanoGold)
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        androidx.compose.material3.TextButton(onClick = { navController.popBackStack() }) {
                            Text("Go Back", color = TextMuted)
                        }
                    }
                }
            }
            }
        }
    }

    if (showWelcomeDialog) {
        WelcomeInstallPromptDialog(
            bonusAmount = appConfig.welcomeBonus,
            onInstallApp = {
                vm.clearWelcomeFlag()
                navController.navigate(Routes.APP_DOWNLOAD)
            },
            onDismiss = { vm.clearWelcomeFlag() }
        )
    }
}
