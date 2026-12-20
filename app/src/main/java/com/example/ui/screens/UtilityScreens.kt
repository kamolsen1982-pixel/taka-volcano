package com.example.ui.screens

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.data.AppNotification
import com.example.data.UserProfile
import com.example.data.WhatsAppConnectionRequest
import com.example.data.WhatsAppPrivateCode
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InfoNoticeBanner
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
import com.example.ui.theme.WhatsAppGreen

@Composable
fun RewardDetailsScreen(
    config: AppConfig,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "Reward Details", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RewardRuleCard(
                icon = Icons.Filled.CardGiftcard,
                title = "Automatic Welcome Bonus",
                value = formatTaka(config.welcomeBonus),
                description = "Credited automatically once to every verified new user's Main Balance after registration. Duplicate mobile numbers and repeat claims are blocked."
            )
            RewardRuleCard(
                icon = Icons.Filled.Sms,
                title = "SMS Earning Rate",
                value = "${formatTaka(config.smsRewardRate)} / SMS",
                description = "1 SMS = ${formatTaka(config.smsRewardRate)} • 10 SMS = ${formatTaka(config.smsRewardRate * 10)} • 50 SMS = ${formatTaka(config.smsRewardRate * 50)} • 100 SMS = ${formatTaka(config.smsRewardRate * 100)}. Only verified delivered messages approved by Admin receive rewards. Failed messages receive ৳0."
            )
            RewardRuleCard(
                icon = Icons.Filled.GroupAdd,
                title = "Referral Bonus",
                value = formatTaka(config.referralBonus),
                description = "Awarded once per referred friend only after they register, complete eligible tasks, and receive their first Admin-paid withdrawal."
            )
            RewardRuleCard(
                icon = Icons.Filled.TaskAlt,
                title = "Task Rewards",
                value = "Per Task",
                description = "Each task specifies its exact reward. Submissions are reviewed for delivery verification and approved by Admin before crediting."
            )
            RewardRuleCard(
                icon = Icons.Filled.VerifiedUser,
                title = "Minimum Withdrawal",
                value = formatTaka(config.minWithdrawal),
                description = "Available via Nagad only. Every payout is reviewed and marked Paid by Admin with a permanent transaction reference."
            )
        }
    }
}

@Composable
private fun RewardRuleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    description: String
) {
    TakaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextWhite, modifier = Modifier.weight(1f))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = VolcanoGold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

@Composable
fun WhatsAppConnectScreen(
    profile: UserProfile?,
    requests: List<WhatsAppConnectionRequest>,
    privateCode: WhatsAppPrivateCode?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRequestLink: (countryCode: String, number: String) -> Unit,
    onDisconnect: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var countryCode by remember(profile?.whatsappCountryCode) {
        mutableStateOf(profile?.whatsappCountryCode.orEmpty().ifBlank { "+880" })
    }
    var number by remember(profile?.whatsappNumber) {
        mutableStateOf(profile?.whatsappNumber.orEmpty())
    }

    val latestRequest = requests.firstOrNull()
    val displayStatus = latestRequest?.request_status ?: (profile?.whatsappStatus ?: "disconnected")
    val verifiedStatus = latestRequest?.verified_connection_status ?: "unverified"
    val genuinePairingCode = privateCode?.pairing_code.orEmpty().trim()
    val hasGenuineCode = genuinePairingCode.isNotEmpty()

    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "WhatsApp Connect", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TakaCard(borderColor = WhatsAppGreen.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Connection Status", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        Text(
                            text = latestRequest?.whatsapp_number?.ifBlank { "No active request" } ?: "Not connected",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = TextWhite
                        )
                    }
                    StatusPill(displayStatus)
                }
                if (latestRequest != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Verification: ${verifiedStatus.replace('_', ' ').replaceFirstChar { it.uppercase() }} • Request ID: ${latestRequest.request_id.take(10)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            InfoNoticeBanner(
                text = "Your WhatsApp number is sent directly to the Admin Task Box for review. Any reply or update from Admin will scroll across the top of your app. TAKA volcano never collects personal WhatsApp OTPs or passwords and never fabricates pairing codes."
            )

            TakaCard {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WhatsAppGreen,
                    unfocusedBorderColor = BorderViolet,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = DeepBlack,
                    unfocusedContainerColor = DeepBlack
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = countryCode,
                        onValueChange = { input ->
                            countryCode = input.filter { it == '+' || it.isDigit() }.take(6)
                        },
                        label = { Text("Code") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.width(96.dp).testTag("whatsapp_country_code_input")
                    )
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it.filter(Char::isDigit).take(15) },
                        label = { Text("WhatsApp Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f).testTag("whatsapp_number_input")
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onRequestLink(countryCode, number) },
                    enabled = !isBusy && number.length >= 7,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color(0xFF041D0C)),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("whatsapp_get_code_button")
                ) {
                    Text("Get Code", fontWeight = FontWeight.Bold)
                }

                if (displayStatus != "disconnected") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onDisconnect,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StatusFailed.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.LinkOff, contentDescription = null, tint = StatusFailed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Local Status", color = StatusFailed)
                    }
                }
            }

            // Private Linking Code Display Area (strictly owner-only from official WhatsApp backend)
            TakaCard(borderColor = if (hasGenuineCode) VolcanoGold else BorderViolet) {
                Text("Private Linking Code", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (hasGenuineCode) genuinePairingCode else "Awaiting Official Code",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (hasGenuineCode) VolcanoGold else TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("WhatsApp Linking Code", genuinePairingCode))
                            onMessage("Linking code copied.")
                        },
                        enabled = hasGenuineCode,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (hasGenuineCode) VolcanoGold else BorderViolet),
                        modifier = Modifier.height(48.dp).testTag("whatsapp_copy_code_button")
                    ) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = "Copy Code",
                            tint = if (hasGenuineCode) VolcanoGold else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Code", color = if (hasGenuineCode) VolcanoGold else TextMuted)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (hasGenuineCode) {
                        "Private to your account only. Enter this genuine pairing code in WhatsApp Linked Devices. Source: ${privateCode?.source.orEmpty().ifBlank { "Official WhatsApp API" }}"
                    } else {
                        "No genuine pairing code has been issued yet. Connect your official WhatsApp Business linking backend webhook to deliver pairing codes privately to this user session. Admin approval alone never creates a pairing code."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasGenuineCode) StatusSuccess else StatusPending
                )
            }

            // Status history
            Text("My Connection Requests (${requests.size})", style = MaterialTheme.typography.titleMedium, color = TextWhite)
            if (requests.isEmpty()) {
                TakaCard {
                    EmptyStateView(
                        icon = Icons.Filled.Chat,
                        title = "No requests yet",
                        subtitle = "Enter your country code and WhatsApp number above, then tap Get Code."
                    )
                }
            } else {
                requests.forEach { req ->
                    TakaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = req.whatsapp_number,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextWhite
                                )
                                Text(
                                    text = "ID: ${req.request_id.take(12)} • ${formatTimestamp(req.created_at)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            StatusPill(req.request_status)
                        }
                        if (req.admin_note.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Admin Note: ${req.admin_note}", style = MaterialTheme.typography.bodySmall, color = VolcanoPurpleBright)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppDownloadScreen(
    config: AppConfig,
    onBack: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val configuredUrl = config.apkDownloadUrl.trim()
    val isValidHttps = configuredUrl.startsWith("https://", ignoreCase = true)
    var downloadStarted by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "Official App Download", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_apk_shield_1797738032999),
                contentDescription = "Verified APK shield",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            TakaCard(borderColor = VolcanoGold.copy(alpha = 0.45f)) {
                Text("TAKA volcano for Android", style = MaterialTheme.typography.headlineMedium, color = TextWhite)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Latest Version", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(config.apkVersion, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = VolcanoGold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("File Size", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(config.apkSize, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = TextWhite)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Update Information", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(config.apkReleaseNotes, style = MaterialTheme.typography.bodySmall, color = TextWhite.copy(alpha = 0.9f))
            }

            if (config.apkSha256.isNotBlank()) {
                TakaCard {
                    Text("APK Integrity (SHA-256 Checksum)", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = config.apkSha256,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = StatusSuccess
                    )
                }
            }

            if (!isValidHttps) {
                InfoNoticeBanner(
                    text = "Official HTTPS APK download URL is not configured yet. Admins can set the verified HTTPS URL and SHA-256 signature inside Admin Panel → Bonus & APK Config."
                )
            }

            Button(
                onClick = {
                    if (!isValidHttps) {
                        onMessage("Configure a verified HTTPS APK URL in Admin Panel first.")
                        return@Button
                    }
                    try {
                        val request = DownloadManager.Request(Uri.parse(configuredUrl)).apply {
                            setTitle("TAKA volcano ${config.apkVersion}")
                            setDescription("Downloading official Android APK")
                            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            setDestinationInExternalPublicDir(
                                Environment.DIRECTORY_DOWNLOADS,
                                "TAKA-volcano-${config.apkVersion}.apk"
                            )
                        }
                        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        dm.enqueue(request)
                        downloadStarted = true
                        onMessage("Download started. Follow the installation instructions below after download completes.")
                    } catch (e: Exception) {
                        onMessage("Unable to start download: ${e.localizedMessage ?: "Invalid URL"}")
                    }
                },
                enabled = isValidHttps,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("download_apk_button")
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("DOWNLOAD APP", fontWeight = FontWeight.Bold)
            }

            if (downloadStarted || isValidHttps) {
                TakaCard(borderColor = if (downloadStarted) StatusSuccess.copy(alpha = 0.6f) else BorderViolet) {
                    Text(
                        text = if (downloadStarted) "Download Started — Installation Instructions" else "Installation Instructions",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (downloadStarted) StatusSuccess else VolcanoGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1. Wait for the APK download notification to complete.\n" +
                            "2. Tap the downloaded TAKA-volcano-${config.apkVersion}.apk file from your Downloads folder or notification shade.\n" +
                            "3. If prompted by Android, enable \"Install unknown apps\" for your browser/files app, verify the SHA-256 checksum, and confirm Install.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite.copy(alpha = 0.9f)
                    )
                }
            }

            Text(
                text = "Note: Download uses Android's DownloadManager over HTTPS only. Always verify the SHA-256 signature before installing; the app never claims installation succeeded before the OS confirms it.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val unread = notifications.count { !it.read }

    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            TakaTopBar(
                title = "Notifications",
                onBack = onBack,
                actions = {
                    if (unread > 0) {
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Filled.DoneAll, contentDescription = "Mark all read", tint = VolcanoGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Read All", color = VolcanoGold)
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                InfoNoticeBanner(
                    text = "In-app notifications sync live from Firestore. Background push delivery requires Firebase Cloud Messaging (FCM) server configuration in the Firebase Console.",
                    tint = VolcanoPurpleBright,
                    background = ObsidianSurface
                )
            }

            if (notifications.isEmpty()) {
                item {
                    TakaCard {
                        EmptyStateView(
                            icon = Icons.Filled.Notifications,
                            title = "All caught up",
                            subtitle = "Bonus credits, task approvals, withdrawals, and admin announcements will appear here."
                        )
                    }
                }
            } else {
                items(notifications, key = { it.id }) { notif ->
                    TakaCard(
                        containerColor = if (notif.read) ObsidianSurface else SurfaceElevated,
                        borderColor = if (notif.read) BorderViolet.copy(alpha = 0.45f) else VolcanoGold.copy(alpha = 0.5f),
                        onClick = { if (!notif.read) onMarkRead(notif.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = notif.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (notif.read) TextWhite else VolcanoGold,
                                modifier = Modifier.weight(1f)
                            )
                            if (!notif.read) {
                                Surface(shape = RoundedCornerShape(999.dp), color = VolcanoPurple) {
                                    Text(
                                        text = "NEW",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextWhite,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(notif.message, style = MaterialTheme.typography.bodySmall, color = TextWhite.copy(alpha = 0.88f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        }
    }
}
