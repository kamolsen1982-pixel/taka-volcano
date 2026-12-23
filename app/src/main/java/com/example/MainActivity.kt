package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.data.AdminRepository
import com.example.data.TakaRepository
import com.example.data.UiState
import com.example.data.local.SessionManager
import com.example.data.remote.SupabaseClient
import kotlinx.coroutines.delay
import com.example.ui.components.AnnouncementMarqueeBanner
import com.example.ui.navigation.Routes
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AppDownloadScreen
import com.example.ui.screens.AppLoginUnlockScreen
import com.example.ui.screens.AuthLandingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickWhatsAppTaskDialog
import com.example.ui.screens.ReferralScreen
import com.example.ui.screens.RewardDetailsScreen
import com.example.ui.screens.SmsEarningScreen
import com.example.ui.screens.SubmissionDetailScreen
import com.example.ui.screens.TaskDetailScreen
import com.example.ui.screens.TasksDashboardScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WelcomeBonusModalDialog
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
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var deepLinkReferralCode by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractReferralCode(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(DeepBlack.toArgb(), DeepBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.light(ObsidianSurface.toArgb(), ObsidianSurface.toArgb())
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
        val lastSeg = uri.lastPathSegment?.lowercase()
        val code = uri.getQueryParameter("ref")
            ?: uri.getQueryParameter("code")
            ?: lastSeg?.takeIf { it !in setOf("ref", "register", "taka-volcano", "") }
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
    val client = remember { SupabaseClient() }
    val session = remember(context) { SessionManager(context) }
    val authRepository = remember(client, session) { TakaRepository(client, session) }

    val activeUserId by session.activeUserId.collectAsStateWithLifecycle()
    var pendingAuthToast by remember { mutableStateOf<String?>(null) }
    var showWelcomeOnEntry by remember { mutableStateOf(false) }

    val uid = activeUserId
    if (uid.isNullOrBlank()) {
        AuthLandingScreen(
            repository = authRepository,
            pendingReferralCode = capturedReferralCode,
            onAuthCompleted = { justRegistered, message ->
                pendingAuthToast = message
                showWelcomeOnEntry = justRegistered
                if (justRegistered) {
                    onReferralConsumed()
                }
            }
        )
    } else {
        key(uid) {
            AuthenticatedApp(
                currentUserId = uid,
                session = session,
                initialAuthMessage = pendingAuthToast,
                initialShowWelcome = showWelcomeOnEntry,
                onConsumeAuthMessage = { pendingAuthToast = null },
                onConsumeWelcome = { showWelcomeOnEntry = false },
                onSignOut = {
                    pendingAuthToast = null
                    showWelcomeOnEntry = false
                    session.clearSession()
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
    session: SessionManager,
    initialAuthMessage: String?,
    initialShowWelcome: Boolean,
    onConsumeAuthMessage: () -> Unit,
    onConsumeWelcome: () -> Unit,
    onSignOut: () -> Unit
) {
    val vm: TakaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                TakaViewModel(
                    repository = TakaRepository(SupabaseClient(), session),
                    currentUserId = currentUserId,
                    initialIsAdmin = session.activeUserRole.value == "admin"
                )
            }
        }
    )

    val adminVm: AdminViewModel = viewModel(
        key = "admin_$currentUserId",
        factory = viewModelFactory {
            initializer {
                AdminViewModel(AdminRepository(SupabaseClient(), session))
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
    val vmShowWelcome by vm.justRegisteredWithWelcome.collectAsStateWithLifecycle()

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

    if (profileState is UiState.Error) {
        val errMsg = (profileState as UiState.Error).message
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Could Not Load Account",
                style = MaterialTheme.typography.headlineSmall,
                color = VolcanoGold
            )
            Spacer(modifier = Modifier.padding(top = 8.dp))
            Text(
                text = errMsg,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            Spacer(modifier = Modifier.padding(top = 16.dp))
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VolcanoGold,
                    contentColor = Color.White
                )
            ) {
                Text("Back to Login")
            }
        }
        return
    }

    if (profile == null) {
        LaunchedEffect(Unit) { onSignOut() }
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
                    onSwitchAccount = { vm.logout(onSignOut) }
                )
            }
        }
        return
    }

    LaunchedEffect(profile.userId) {
        while (true) {
            delay(8_000L)
            vm.refreshDashboard(silent = true)
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.bottomTabs

    var showWelcomeModal by remember(profile.userId) { mutableStateOf(true) }
    var showQuickWhatsAppModal by remember { mutableStateOf(false) }

    val completedTodayCount = remember(smsRecords, whatsAppRequests) {
        val now = java.util.Calendar.getInstance()
        val y = now.get(java.util.Calendar.YEAR)
        val d = now.get(java.util.Calendar.DAY_OF_YEAR)
        val cal = java.util.Calendar.getInstance()
        val smsToday = smsRecords.filter { rec ->
            if (rec.status != "approved") return@filter false
            val dt = rec.updatedAt?.toDate() ?: rec.createdAt?.toDate() ?: return@filter false
            cal.time = dt
            cal.get(java.util.Calendar.YEAR) == y && cal.get(java.util.Calendar.DAY_OF_YEAR) == d
        }.sumOf { it.deliveredCount.toLong() }
        val waToday = whatsAppRequests.count { req ->
            if (req.request_status != "active") return@count false
            val dt = req.updated_at?.toDate() ?: req.created_at?.toDate() ?: return@count false
            cal.time = dt
            cal.get(java.util.Calendar.YEAR) == y && cal.get(java.util.Calendar.DAY_OF_YEAR) == d
        }.toLong()
        smsToday + waToday
    }

    val creditedDailyTiers = remember(transactions) {
        val now = java.util.Calendar.getInstance()
        val y = now.get(java.util.Calendar.YEAR)
        val d = now.get(java.util.Calendar.DAY_OF_YEAR)
        val cal = java.util.Calendar.getInstance()
        transactions.mapNotNull { tx ->
            if (tx.type != "daily_bonus") return@mapNotNull null
            val dt = tx.createdAt?.toDate() ?: return@mapNotNull null
            cal.time = dt
            if (cal.get(java.util.Calendar.YEAR) != y || cal.get(java.util.Calendar.DAY_OF_YEAR) != d) return@mapNotNull null
            when {
                tx.id.contains("_1000_") || tx.referenceId.endsWith("_1000") -> 1000
                tx.id.contains("_500_") || tx.referenceId.endsWith("_500") -> 500
                tx.id.contains("_100_") || tx.referenceId.endsWith("_100") -> 100
                else -> null
            }
        }.toSet()
    }

    LaunchedEffect(currentRoute, isAdmin, showQuickWhatsAppModal) {
        if (currentRoute == Routes.ADMIN_PANEL && isAdmin) {
            adminVm.refreshOverview(silent = false)
            while (true) {
                delay(6_000L)
                adminVm.refreshOverview(silent = true)
            }
        } else if (currentRoute == Routes.WHATSAPP_CONNECT || showQuickWhatsAppModal) {
            vm.refreshDashboard(silent = true)
            while (true) {
                delay(4_000L)
                vm.refreshDashboard(silent = true)
            }
        }
    }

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
                    contentColor = Color.White
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    color = ObsidianSurface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .height(68.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val leftTabs = mainBottomTabs.take(2)
                        val rightTabs = mainBottomTabs.drop(2)

                        leftTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            CompactNavTab(
                                tab = tab,
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                modifier = Modifier.weight(1f).testTag("bottom_tab_${tab.route}")
                            )
                        }

                        // Center quick-action ⚡ button (opens WhatsApp Task modal from any tab)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Surface(
                                onClick = { showQuickWhatsAppModal = true },
                                shape = CircleShape,
                                color = VolcanoGold,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("bottom_tab_quick_bolt")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = "Quick WhatsApp Task",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        rightTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            CompactNavTab(
                                tab = tab,
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                modifier = Modifier.weight(1f).testTag("bottom_tab_${tab.route}")
                            )
                        }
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
                        completedTodayCount = completedTodayCount,
                        creditedDailyTiers = creditedDailyTiers,
                        smsRewardRate = appConfig.smsRewardRate,
                        whatsappTaskReward = appConfig.whatsappTaskReward,
                        whatsappStatus = profile.whatsappStatus,
                        isAdmin = isAdmin,
                        unreadNotificationCount = unreadCount,
                        onProfileClick = { navigateTab(Routes.PROFILE) },
                        onAdminPanelClick = { navController.navigate(Routes.ADMIN_PANEL) },
                        onWithdrawClick = { navigateTab(Routes.WITHDRAW) },
                        onMyTeamClick = { navigateTab(Routes.REFERRAL) },
                        onWhatsAppClick = { navController.navigate(Routes.WHATSAPP_CONNECT) },
                        onQuickWhatsAppClick = { showQuickWhatsAppModal = true },
                        onTasksClick = { navController.navigate(Routes.TASKS) },
                        onSmsEarningClick = { navController.navigate(Routes.SMS_EARNING) },
                        onNotificationClick = { navController.navigate(Routes.NOTIFICATIONS) },
                        onMessage = ::showToast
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
                        onSavePassword = vm::changeAppPassword,
                        onLockSession = vm::lockAppSession,
                        onOpenWithdraw = { navigateTab(Routes.WITHDRAW) },
                        onOpenTasks = { navController.navigate(Routes.TASKS) },
                        onOpenRewardDetails = { navController.navigate(Routes.REWARD_DETAILS) },
                        onOpenWhatsApp = { navController.navigate(Routes.WHATSAPP_CONNECT) },
                        onOpenSmsEarning = { navController.navigate(Routes.SMS_EARNING) },
                        onOpenAppDownload = { navController.navigate(Routes.APP_DOWNLOAD) },
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenAdminPanel = { navController.navigate(Routes.ADMIN_PANEL) },
                        onLogout = { vm.logout(onSignOut) }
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
                        wallet = wallet,
                        smsRecords = smsRecords,
                        smsRewardRate = appConfig.smsRewardRate,
                        whatsappTaskReward = appConfig.whatsappTaskReward,
                        requests = whatsAppRequests,
                        privateCode = activePrivateCode,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onRequestLink = { code, num -> vm.createWhatsAppRequest(profile, code, num) },
                        onDisconnect = vm::disconnectWhatsApp,
                        onOpenSmsEarning = { navController.navigate(Routes.SMS_EARNING) },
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
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(DeepBlack)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Access Denied",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VolcanoGold
                            )
                            Spacer(modifier = Modifier.padding(top = 8.dp))
                            Text(
                                text = "This section is unavailable for your account.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.padding(top = 16.dp))
                            Button(
                                onClick = { navController.popBackStack() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoGold,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Go Back")
                            }
                        }
                    }
                }
            }
        }
    }

    if (initialShowWelcome || vmShowWelcome) {
        WelcomeInstallPromptDialog(
            bonusAmount = appConfig.welcomeBonus,
            onInstallApp = {
                onConsumeWelcome()
                vm.clearWelcomeFlag()
                navController.navigate(Routes.APP_DOWNLOAD)
            },
            onDismiss = {
                onConsumeWelcome()
                vm.clearWelcomeFlag()
            }
        )
    } else if (showWelcomeModal) {
        WelcomeBonusModalDialog(
            config = appConfig,
            latestAnnouncement = announcements.firstOrNull(),
            onInviteFriends = { navigateTab(Routes.REFERRAL) },
            onDismiss = { showWelcomeModal = false }
        )
    }

    if (showQuickWhatsAppModal) {
        QuickWhatsAppTaskDialog(
            profile = profile,
            requests = whatsAppRequests,
            whatsappTaskReward = appConfig.whatsappTaskReward,
            isBusy = isBusy,
            onRequestLink = { code, num -> vm.createWhatsAppRequest(profile, code, num) },
            onOpenFullScreen = { navController.navigate(Routes.WHATSAPP_CONNECT) },
            onMessage = ::showToast,
            onDismiss = { showQuickWhatsAppModal = false }
        )
    }
}

@Composable
private fun CompactNavTab(
    tab: BottomNavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) VolcanoGold else TextMuted
    Column(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) VolcanoPurpleContainer else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
                tint = contentColor,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
