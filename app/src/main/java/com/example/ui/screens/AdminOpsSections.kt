package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AdminLog
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.SmsRecord
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.formatTaka
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright

@Composable
fun AdminSmsSection(
    records: List<SmsRecord>,
    isBusy: Boolean,
    onReviewSms: (SmsRecord, String, Long, String) -> Unit
) {
    var selected by remember { mutableStateOf<SmsRecord?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            val pending = records.count { it.status == "pending" }
            val failed = records.count { it.status == "failed" || it.status == "rejected" }
            Text("SMS Records • $pending Pending • $failed Failed/Rejected", style = MaterialTheme.typography.titleMedium, color = TextWhite)
        }
        if (records.isEmpty()) {
            item { EmptyStateView(icon = Icons.Filled.Sms, title = "No SMS logs", subtitle = "Submitted SMS delivery reports appear here.") }
        } else {
            items(records, key = { it.id }) { rec ->
                TakaCard(onClick = if (rec.status == "pending") ({ selected = rec }) else null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.campaignName, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                            Text("User: ${rec.userName.ifBlank { rec.userId.take(8) }} • Msg ID: ${rec.providerMessageId}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = TextMuted)
                            Text("Delivered: ${rec.deliveredCount}/${rec.recipientCount} • Rate: ${formatTaka(rec.ratePerSms)}", style = MaterialTheme.typography.bodySmall, color = VolcanoGold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusPill(rec.status)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(formatTaka(rec.rewardAmount), style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = StatusSuccess)
                        }
                    }
                }
            }
        }
    }

    selected?.let { rec ->
        var verifiedStr by remember(rec.id) { mutableStateOf(rec.deliveredCount.toString()) }
        var note by remember(rec.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { selected = null },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Verify SMS Delivery") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Campaign: ${rec.campaignName}", color = VolcanoGold)
                    Text("Provider Batch ID: ${rec.providerMessageId}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    OutlinedTextField(
                        value = verifiedStr,
                        onValueChange = { verifiedStr = it.filter(Char::isDigit) },
                        label = { Text("Verified Delivered Count (max ${rec.recipientCount})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Admin Note") }, singleLine = true)
                    Text(
                        text = "Calculated Reward: ${formatTaka((verifiedStr.toLongOrNull() ?: 0L) * rec.ratePerSms)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = StatusSuccess
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReviewSms(rec, "approved", verifiedStr.toLongOrNull() ?: rec.deliveredCount, note)
                        selected = null
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                ) { Text("Approve") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { onReviewSms(rec, "failed", 0L, note); selected = null }) {
                        Text("Fail (৳0)", color = StatusPending)
                    }
                    TextButton(onClick = { onReviewSms(rec, "rejected", 0L, note); selected = null }) {
                        Text("Reject", color = StatusFailed)
                    }
                }
            }
        )
    }
}

@Composable
fun AdminWithdrawalsSection(
    withdrawals: List<WithdrawalRequest>,
    isBusy: Boolean,
    onProcess: (WithdrawalRequest, String, String, String) -> Unit
) {
    var selected by remember { mutableStateOf<WithdrawalRequest?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            InfoNoticeBanner(
                text = "Marking a referred user's FIRST withdrawal as Paid automatically credits the ৳50 referral bonus to their referrer inside an atomic transaction."
            )
        }
        if (withdrawals.isEmpty()) {
            item { EmptyStateView(title = "No withdrawal requests", subtitle = "User Nagad withdrawal requests appear here.") }
        } else {
            items(withdrawals, key = { it.id }) { wd ->
                val canEdit = wd.status == "pending" || wd.status == "approved"
                TakaCard(onClick = if (canEdit) ({ selected = wd }) else null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${wd.method.uppercase()} • ${wd.accountNumber}", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                            Text("User: ${wd.userName.ifBlank { wd.userId.take(8) }} • ${formatTimestamp(wd.createdAt)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            if (wd.paymentReference.isNotBlank()) {
                                Text("Ref: ${wd.paymentReference}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = StatusSuccess)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatTaka(wd.amount), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = VolcanoGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusPill(wd.status)
                        }
                    }
                }
            }
        }
    }

    selected?.let { wd ->
        var paymentRef by remember(wd.id) { mutableStateOf(wd.paymentReference) }
        var note by remember(wd.id) { mutableStateOf(wd.adminNote) }
        AlertDialog(
            onDismissRequest = { selected = null },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Process Withdrawal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${formatTaka(wd.amount)} via ${wd.method.uppercase()} → ${wd.accountNumber}", color = VolcanoGold)
                    OutlinedTextField(value = paymentRef, onValueChange = { paymentRef = it }, label = { Text("Payment Reference / TrxID") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Admin Note") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onProcess(wd, "paid", paymentRef.ifBlank { "MANUAL-PAID" }, note)
                        selected = null
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                ) { Text("Mark Paid") }
            },
            dismissButton = {
                Row {
                    if (wd.status == "pending") {
                        TextButton(onClick = { onProcess(wd, "approved", paymentRef, note); selected = null }) {
                            Text("Approve", color = VolcanoGold)
                        }
                    }
                    TextButton(onClick = { onProcess(wd, "rejected", paymentRef, note); selected = null }) {
                        Text("Reject", color = StatusFailed)
                    }
                }
            }
        )
    }
}

@Composable
fun AdminAnnouncementsSection(
    announcements: List<Announcement>,
    users: List<UserProfile>,
    isBusy: Boolean,
    onSave: (String?, String, String, Boolean) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onSendUserNotice: (String, String, String, String) -> Unit
) {
    var editing by remember { mutableStateOf<Announcement?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var showDirectPicker by remember { mutableStateOf(false) }
    var directTarget by remember { mutableStateOf<UserProfile?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            InfoNoticeBanner(
                text = "Broadcast banners repeat continuously across the top of EVERY user's app until turned OFF. Direct notices repeat across the top of a SPECIFIC user's app until they open Notifications."
            )
        }
        item {
            TakaCard(borderColor = VolcanoGold.copy(alpha = 0.5f)) {
                Text(
                    text = "Send Notification to Specific User",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = VolcanoGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose any registered member to display a live repeating banner across the top of their app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDirectPicker = true },
                    enabled = users.isNotEmpty() && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick User & Send Notice", color = VolcanoGold, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Broadcast Banners (All Users)", style = MaterialTheme.typography.titleLarge, color = TextWhite, modifier = Modifier.weight(1f))
                Button(
                    onClick = { editing = null; showEditor = true },
                    colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Publish", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (announcements.isEmpty()) {
            item { EmptyStateView(icon = Icons.Filled.Campaign, title = "No broadcast banners", subtitle = "Published banners scroll repeatedly across the top of every user's app until turned OFF.") }
        } else {
            items(announcements, key = { it.id }) { ann ->
                TakaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ann.title, style = MaterialTheme.typography.titleMedium, color = VolcanoGold)
                            Text(ann.message, style = MaterialTheme.typography.bodySmall, color = TextWhite.copy(alpha = 0.88f))
                        }
                        IconButton(onClick = { editing = ann; showEditor = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit announcement", tint = VolcanoPurpleBright)
                        }
                        Switch(
                            checked = ann.active,
                            onCheckedChange = { onToggle(ann.id, it) },
                            enabled = !isBusy
                        )
                    }
                }
            }
        }
    }

    if (showDirectPicker) {
        AlertDialog(
            onDismissRequest = { showDirectPicker = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Select User") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(users.take(40), key = { it.userId.ifBlank { it.id } }) { u ->
                        TakaCard(onClick = {
                            showDirectPicker = false
                            directTarget = u
                        }) {
                            Text(u.fullName.ifBlank { "Member" }, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                            Text("${u.mobileNumber} • ID: ${u.userId.take(12)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDirectPicker = false }) { Text("Close", color = TextMuted) }
            }
        )
    }

    directTarget?.let { u ->
        SendDirectNoticeDialog(
            recipientName = u.fullName.ifBlank { "Member" },
            recipientSub = "${u.mobileNumber} • ID: ${u.userId.take(12)}",
            isBusy = isBusy,
            onDismiss = { directTarget = null },
            onSend = { title, message ->
                onSendUserNotice(u.userId, u.fullName, title, message)
                directTarget = null
            }
        )
    }

    if (showEditor) {
        var title by remember { mutableStateOf(editing?.title.orEmpty()) }
        var msg by remember { mutableStateOf(editing?.message.orEmpty()) }
        var active by remember { mutableStateOf(editing?.active ?: true) }
        AlertDialog(
            onDismissRequest = { showEditor = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text(if (editing == null) "Publish Announcement" else "Edit Announcement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Scrolling Banner Message") }, maxLines = 4)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Visible on Homepage", color = TextWhite, modifier = Modifier.weight(1f))
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && msg.trim().length >= 2) {
                            onSave(editing?.id, title, msg, active)
                            showEditor = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200))
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("Cancel", color = TextMuted) } }
        )
    }
}

@Composable
fun AdminConfigSection(
    config: AppConfig,
    isBusy: Boolean,
    onSave: (AppConfig) -> Unit
) {
    var welcome by remember(config.welcomeBonus) { mutableStateOf(config.welcomeBonus.toInt().toString()) }
    var referral by remember(config.referralBonus) { mutableStateOf(config.referralBonus.toInt().toString()) }
    var smsRate by remember(config.smsRewardRate) { mutableStateOf(config.smsRewardRate.toString()) }
    var minWd by remember(config.minWithdrawal) { mutableStateOf(config.minWithdrawal.toInt().toString()) }
    var apkVersion by remember(config.apkVersion) { mutableStateOf(config.apkVersion) }
    var apkSize by remember(config.apkSize) { mutableStateOf(config.apkSize) }
    var apkUrl by remember(config.apkDownloadUrl) { mutableStateOf(config.apkDownloadUrl) }
    var apkSha by remember(config.apkSha256) { mutableStateOf(config.apkSha256) }
    var apkNotes by remember(config.apkReleaseNotes) { mutableStateOf(config.apkReleaseNotes) }
    var waTaskReward by remember(config.whatsappTaskReward) { mutableStateOf(config.whatsappTaskReward.toInt().toString()) }
    var lifetimeShare by remember(config.lifetimeShareEnabled) { mutableStateOf(config.lifetimeShareEnabled) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            TakaCard {
                Text("Bonus & Payout Rules", style = MaterialTheme.typography.titleMedium, color = VolcanoGold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = welcome, onValueChange = { welcome = it.filter(Char::isDigit) }, label = { Text("Welcome (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = referral, onValueChange = { referral = it.filter(Char::isDigit) }, label = { Text("Referral (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = smsRate, onValueChange = { smsRate = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text("SMS Rate (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = minWd, onValueChange = { minWd = it.filter(Char::isDigit) }, label = { Text("Min WD (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = waTaskReward,
                    onValueChange = { waTaskReward = it.filter(Char::isDigit) },
                    label = { Text("WhatsApp Task Reward (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable Lifetime Share", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                        Text("Show Lifetime Share milestone on Team page", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Switch(checked = lifetimeShare, onCheckedChange = { lifetimeShare = it })
                }
            }
        }
        item {
            TakaCard {
                Text("Official APK Download Settings", style = MaterialTheme.typography.titleMedium, color = VolcanoPurpleBright)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = apkVersion, onValueChange = { apkVersion = it }, label = { Text("Version") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = apkSize, onValueChange = { apkSize = it }, label = { Text("File Size") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = apkUrl, onValueChange = { apkUrl = it }, label = { Text("Secure HTTPS APK URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = apkSha, onValueChange = { apkSha = it }, label = { Text("SHA-256 Signature Checksum") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = apkNotes, onValueChange = { apkNotes = it }, label = { Text("Release Notes") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            Button(
                onClick = {
                    onSave(
                        AppConfig(
                            welcomeBonus = welcome.toDoubleOrNull() ?: 100.0,
                            referralBonus = referral.toDoubleOrNull() ?: 50.0,
                            smsRewardRate = smsRate.toDoubleOrNull() ?: 2.0,
                            minWithdrawal = minWd.toDoubleOrNull() ?: 250.0,
                            apkVersion = apkVersion,
                            apkSize = apkSize,
                            apkDownloadUrl = apkUrl,
                            apkSha256 = apkSha,
                            apkReleaseNotes = apkNotes,
                            lifetimeShareEnabled = lifetimeShare,
                            whatsappTaskReward = waTaskReward.toDoubleOrNull() ?: 200.0
                        )
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Save Configuration", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminLogsSection(logs: List<AdminLog>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (logs.isEmpty()) {
            item { EmptyStateView(icon = Icons.Filled.History, title = "No audit logs", subtitle = "Every admin action is recorded here immutably.") }
        } else {
            items(logs, key = { it.id }) { log ->
                TakaCard {
                    Text(log.action.replace('_', ' ').uppercase(), style = MaterialTheme.typography.labelMedium, color = VolcanoGold)
                    Text(log.details, style = MaterialTheme.typography.bodySmall, color = TextWhite)
                    Text(
                        text = "${log.targetPath} • ${formatTimestamp(log.createdAt)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = TextMuted
                    )
                }
            }
        }
    }
}
