package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppConfig
import com.example.data.EarningTask
import com.example.data.TaskSubmission
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.TakaTopBar
import com.example.ui.components.formatTaka
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.AppFeedback

private val adminTabs = listOf(
    "Dashboard",
    "Task Box",
    "Users",
    "Tasks",
    "SMS",
    "Withdrawals",
    "Notifications",
    "Config",
    "Logs"
)

@Composable
fun AdminPanelScreen(
    adminVm: AdminViewModel,
    currentConfig: AppConfig,
    onFeedback: (AppFeedback) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val users by adminVm.users.collectAsStateWithLifecycle()
    val wallets by adminVm.wallets.collectAsStateWithLifecycle()
    val tasks by adminVm.tasks.collectAsStateWithLifecycle()
    val submissions by adminVm.submissions.collectAsStateWithLifecycle()
    val smsRecords by adminVm.smsRecords.collectAsStateWithLifecycle()
    val withdrawals by adminVm.withdrawals.collectAsStateWithLifecycle()
    val referrals by adminVm.referrals.collectAsStateWithLifecycle()
    val announcements by adminVm.announcements.collectAsStateWithLifecycle()
    val whatsAppRequests by adminVm.whatsAppRequests.collectAsStateWithLifecycle()
    val logs by adminVm.logs.collectAsStateWithLifecycle()
    val isBusy by adminVm.isBusy.collectAsStateWithLifecycle()

    val pendingWaCount = whatsAppRequests.count {
        it.request_status in listOf("request_submitted", "pending_approval")
    }

    LaunchedEffect(Unit) {
        adminVm.feedback.collect { onFeedback(it) }
    }

    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "Admin Panel", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                adminTabs.forEachIndexed { idx, label ->
                    val chipText = if (idx == 1 && pendingWaCount > 0) "$label ($pendingWaCount)" else label
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(chipText) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (idx == 1 && pendingWaCount > 0) VolcanoGold else VolcanoPurple,
                            selectedLabelColor = if (idx == 1 && pendingWaCount > 0) Color(0xFF1A1200) else TextWhite,
                            containerColor = ObsidianSurface,
                            labelColor = if (idx == 1 && pendingWaCount > 0) VolcanoGold else TextMuted
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminDashboardSection(
                    users = users,
                    wallets = wallets,
                    submissions = submissions,
                    smsRecords = smsRecords,
                    withdrawals = withdrawals,
                    referrals = referrals,
                    pendingWaCount = pendingWaCount,
                    onOpenTaskBox = { selectedTab = 1 }
                )
                1 -> AdminWhatsAppSection(
                    requests = whatsAppRequests,
                    whatsappTaskReward = currentConfig.whatsappTaskReward,
                    isBusy = isBusy,
                    onUpdateRequest = adminVm::updateWhatsAppRequest,
                    onSendPairingCode = adminVm::sendWhatsAppPairingCode,
                    onSendUserNotice = adminVm::sendUserNotification,
                    onMessage = { msg -> onFeedback(AppFeedback.Success(msg)) }
                )
                2 -> AdminUsersSection(
                    users = users,
                    wallets = wallets,
                    referrals = referrals,
                    isBusy = isBusy,
                    onSetStatus = { uid, status -> adminVm.setUserStatus(uid, status) },
                    onSendUserNotice = adminVm::sendUserNotification
                )
                3 -> AdminTasksSection(
                    tasks = tasks,
                    submissions = submissions,
                    isBusy = isBusy,
                    onCreateTask = adminVm::createTask,
                    onUpdateTask = adminVm::updateTask,
                    onDeleteTask = adminVm::deleteTask,
                    onReviewSubmission = adminVm::reviewSubmission
                )
                4 -> AdminSmsSection(smsRecords, isBusy, adminVm::reviewSms)
                5 -> AdminWithdrawalsSection(withdrawals, isBusy, adminVm::processWithdrawal)
                6 -> AdminAnnouncementsSection(
                    announcements = announcements,
                    users = users,
                    isBusy = isBusy,
                    onSave = adminVm::saveAnnouncement,
                    onToggle = adminVm::toggleAnnouncement,
                    onSendUserNotice = adminVm::sendUserNotification
                )
                7 -> AdminConfigSection(currentConfig, isBusy, adminVm::updateAppConfig)
                8 -> AdminLogsSection(logs)
            }
        }
    }
}

@Composable
private fun AdminDashboardSection(
    users: List<com.example.data.UserProfile>,
    wallets: List<com.example.data.Wallet>,
    submissions: List<TaskSubmission>,
    smsRecords: List<com.example.data.SmsRecord>,
    withdrawals: List<com.example.data.WithdrawalRequest>,
    referrals: List<com.example.data.ReferralRecord>,
    pendingWaCount: Int,
    onOpenTaskBox: () -> Unit
) {
    val totalUsers = users.size
    val activeUsers = users.count { it.status == "active" }
    val fiveMinAgoMs = System.currentTimeMillis() - (5 * 60 * 1000L)
    val onlineUsers = users.count { (it.lastSeenAt?.toDate()?.time ?: 0L) >= fiveMinAgoMs }
    val totalEarnings = wallets.sumOf { it.totalEarnings }
    val totalUserBalance = wallets.sumOf { it.mainBalance }
    val totalTaskCount = submissions.size + smsRecords.size
    val successTasks = submissions.count { it.status == "approved" } + smsRecords.count { it.status == "approved" }
    val failedTasks = submissions.count { it.status == "failed" || it.status == "rejected" } +
        smsRecords.count { it.status == "failed" || it.status == "rejected" }
    val pendingTasks = submissions.count { it.status == "pending" } + smsRecords.count { it.status == "pending" }
    val pendingWithdrawals = withdrawals.count { it.status == "pending" || it.status == "approved" }
    val totalPaidWithdrawals = withdrawals.filter { it.status == "paid" }.sumOf { it.amount }
    val totalRefBonuses = referrals.filter { it.bonusCredited }.sumOf { it.bonusAmount }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (pendingWaCount > 0) {
            item {
                TakaCard(
                    borderColor = VolcanoGold,
                    onClick = onOpenTaskBox
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$pendingWaCount WhatsApp number(s) in Task Box",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VolcanoGold
                            )
                            Text(
                                text = "Tap to view submitted numbers, copy, approve, or send a notice.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
        item { Text("Platform Overview", style = MaterialTheme.typography.titleLarge, color = TextWhite) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Total Users", "$totalUsers", TextWhite, Modifier.weight(1f))
                    StatTile("Active Users", "$activeUsers", StatusSuccess, Modifier.weight(1f))
                    StatTile("Online (5m)", "$onlineUsers", VolcanoGold, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Total User Balance", formatTaka(totalUserBalance), VolcanoGold, Modifier.weight(1f))
                    StatTile("Total Earnings", formatTaka(totalEarnings), StatusSuccess, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Ref Bonuses", formatTaka(totalRefBonuses), VolcanoPurpleBright, Modifier.weight(1f))
                    StatTile("Paid WD Total", formatTaka(totalPaidWithdrawals), StatusSuccess, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Total Tasks", "$totalTaskCount", TextWhite, Modifier.weight(1f))
                    StatTile("Successful", "$successTasks", StatusSuccess, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Pending Tasks", "$pendingTasks", StatusPending, Modifier.weight(1f))
                    StatTile("Failed/Rejected", "$failedTasks", StatusFailed, Modifier.weight(1f))
                }
                StatTile("Pending Withdrawals", "$pendingWithdrawals", StatusPending, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun AdminUsersSection(
    users: List<com.example.data.UserProfile>,
    wallets: List<com.example.data.Wallet>,
    referrals: List<com.example.data.ReferralRecord>,
    isBusy: Boolean,
    onSetStatus: (String, String) -> Unit,
    onSendUserNotice: (String, String, String, String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var notifyUser by remember { mutableStateOf<com.example.data.UserProfile?>(null) }
    val walletMap = remember(wallets) { wallets.associateBy { it.userId } }
    val refCountMap = remember(referrals) { referrals.groupingBy { it.referrerId }.eachCount() }

    val filtered = remember(users, query) {
        if (query.isBlank()) users
        else users.filter {
            it.fullName.contains(query, ignoreCase = true) ||
                it.mobileNumber.contains(query, ignoreCase = true) ||
                it.userId.contains(query, ignoreCase = true) ||
                it.referralCode.contains(query, ignoreCase = true) ||
                it.referredByCode.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = VolcanoPurpleBright) },
                placeholder = { Text("Search name, mobile, user ID, or ref code...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) {
            item { EmptyStateView(title = "No users found", subtitle = "Registered accounts appear here.") }
        } else {
            items(filtered, key = { it.userId.ifBlank { it.id } }) { u ->
                val w = walletMap[u.userId]
                val refCount = refCountMap[u.userId] ?: 0
                val regDate = formatTimestamp(u.createdAt)
                val referredInfo = if (u.referredByCode.isNotBlank()) "By: ${u.referredByCode}" else "Direct signup"
                TakaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.fullName.ifBlank { "Member" }, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                            Text(
                                text = "Mobile: ${u.mobileNumber}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = VolcanoGold
                            )
                            Text(
                                text = "ID: ${u.userId.take(16)}  •  Joined: $regDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = "Bal: ${formatTaka(w?.mainBalance ?: 0.0)}  •  WD: ${formatTaka(w?.totalWithdrawn ?: 0.0)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = StatusSuccess
                            )
                            Text(
                                text = "Code: ${u.referralCode}  •  $referredInfo  •  Refs: $refCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = VolcanoPurpleBright
                            )
                        }
                        StatusPill(u.status)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val targetStatus = if (u.status == "active") "suspended" else "active"
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSetStatus(u.userId, targetStatus) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (targetStatus == "suspended") StatusFailed else StatusSuccess),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(
                                if (targetStatus == "suspended") Icons.Filled.Block else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (targetStatus == "suspended") StatusFailed else StatusSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (targetStatus == "suspended") "Suspend" else "Activate",
                                color = if (targetStatus == "suspended") StatusFailed else StatusSuccess
                            )
                        }
                        Button(
                            onClick = { notifyUser = u },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Notify", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    notifyUser?.let { u ->
        SendDirectNoticeDialog(
            recipientName = u.fullName.ifBlank { "Member" },
            recipientSub = "${u.mobileNumber} • ID: ${u.userId.take(12)}",
            isBusy = isBusy,
            onDismiss = { notifyUser = null },
            onSend = { title, message ->
                onSendUserNotice(u.userId, u.fullName, title, message)
                notifyUser = null
            }
        )
    }
}

@Composable
private fun AdminTasksSection(
    tasks: List<EarningTask>,
    submissions: List<TaskSubmission>,
    isBusy: Boolean,
    onCreateTask: (String, String, String, Double, String) -> Unit,
    onUpdateTask: (String, String, String, String, Double, String, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
    onReviewSubmission: (TaskSubmission, String, Double, String) -> Unit
) {
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<EarningTask?>(null) }
    var reviewTarget by remember { mutableStateOf<TaskSubmission?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Catalog Tasks (${tasks.size})", style = MaterialTheme.typography.titleLarge, color = TextWhite, modifier = Modifier.weight(1f))
                Button(
                    onClick = { editingTask = null; showTaskDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Task", fontWeight = FontWeight.Bold)
                }
            }
        }
        items(tasks, key = { it.id }) { task ->
            TakaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                        Text("${task.category.uppercase()} • ${formatTaka(task.rewardAmount)}", style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), color = VolcanoGold)
                    }
                    StatusPill(if (task.active) "active" else "suspended")
                    IconButton(onClick = { editingTask = task; showTaskDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit task", tint = VolcanoPurpleBright)
                    }
                    IconButton(onClick = { onDeleteTask(task.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete task", tint = StatusFailed)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Pending & Recent Submissions (${submissions.size})", style = MaterialTheme.typography.titleLarge, color = TextWhite)
        }
        items(submissions, key = { it.id }) { sub ->
            TakaCard(onClick = if (sub.status == "pending") ({ reviewTarget = sub }) else null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sub.taskTitle, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                        Text("${sub.userName.ifBlank { sub.userId.take(8) }} • ${formatTimestamp(sub.createdAt)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(sub.submissionDetails, style = MaterialTheme.typography.bodySmall, color = TextWhite.copy(alpha = 0.85f), maxLines = 2)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusPill(sub.status)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(formatTaka(if (sub.status == "approved") sub.rewardAmount else sub.requestedReward), style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = VolcanoGold)
                    }
                }
            }
        }
    }

    if (showTaskDialog) {
        TaskEditorDialog(
            existing = editingTask,
            onDismiss = { showTaskDialog = false },
            onSave = { title, desc, cat, reward, inst, active ->
                val cur = editingTask
                if (cur == null) onCreateTask(title, desc, cat, reward, inst)
                else onUpdateTask(cur.id, title, desc, cat, reward, inst, active)
                showTaskDialog = false
            }
        )
    }

    reviewTarget?.let { sub ->
        var rewardStr by remember(sub.id) { mutableStateOf(sub.requestedReward.toInt().toString()) }
        var note by remember(sub.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Review Submission") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(sub.taskTitle, style = MaterialTheme.typography.titleSmall, color = VolcanoGold)
                    Text(sub.submissionDetails, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    OutlinedTextField(
                        value = rewardStr,
                        onValueChange = { rewardStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Reward Amount (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Admin Note (Optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReviewSubmission(sub, "approved", rewardStr.toDoubleOrNull() ?: sub.requestedReward, note)
                        reviewTarget = null
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                ) { Text("Approve") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { onReviewSubmission(sub, "failed", 0.0, note); reviewTarget = null }) {
                        Text("Fail", color = StatusPending)
                    }
                    TextButton(onClick = { onReviewSubmission(sub, "rejected", 0.0, note); reviewTarget = null }) {
                        Text("Reject", color = StatusFailed)
                    }
                }
            }
        )
    }
}

@Composable
private fun TaskEditorDialog(
    existing: EarningTask?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var desc by remember { mutableStateOf(existing?.description.orEmpty()) }
    var category by remember { mutableStateOf(existing?.category ?: "general") }
    var reward by remember { mutableStateOf(existing?.rewardAmount?.toInt()?.toString() ?: "10") }
    var instructions by remember { mutableStateOf(existing?.instructions.orEmpty()) }
    var active by remember { mutableStateOf(existing?.active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        titleContentColor = TextWhite,
        title = { Text(if (existing == null) "Create Task" else "Edit Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("general", "sms", "whatsapp", "social").forEach { cat ->
                        Surface(
                            onClick = { category = cat },
                            shape = RoundedCornerShape(8.dp),
                            color = if (category == cat) VolcanoPurple else ObsidianSurface,
                            border = BorderStroke(1.dp, BorderViolet)
                        ) {
                            Text(cat.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = reward,
                    onValueChange = { reward = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Reward (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions") }, maxLines = 3)
                if (existing != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Active", color = TextWhite, modifier = Modifier.weight(1f))
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2 && desc.trim().length >= 2 && instructions.trim().isNotBlank()) {
                        onSave(title, desc, category, reward.toDoubleOrNull() ?: 0.0, instructions, active)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200))
            ) { Text("Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}
