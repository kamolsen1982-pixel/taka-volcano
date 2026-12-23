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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Savings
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppConfig
import com.example.data.AppNotification
import com.example.data.UserProfile
import com.example.data.WhatsAppConnectionRequest
import com.example.data.WhatsAppPrivateCode
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.TakaTopBar
import com.example.ui.components.formatTaka
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PureWhite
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
    wallet: com.example.data.Wallet?,
    smsRecords: List<com.example.data.SmsRecord>,
    smsRewardRate: Double,
    whatsappTaskReward: Double,
    requests: List<WhatsAppConnectionRequest>,
    privateCode: WhatsAppPrivateCode?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRequestLink: (countryCode: String, number: String) -> Unit,
    onDisconnect: () -> Unit,
    onOpenSmsEarning: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var countryCode by remember(profile?.whatsappCountryCode) {
        mutableStateOf(profile?.whatsappCountryCode.orEmpty().ifBlank { "+880" })
    }
    var number by remember(profile?.whatsappNumber) {
        mutableStateOf(profile?.whatsappNumber.orEmpty())
    }
    var showTutorialDialog by remember { mutableStateOf(false) }
    var showAuthModal by remember { mutableStateOf(false) }
    var showWaitingModal by remember { mutableStateOf(false) }
    var codeCopied by remember { mutableStateOf(false) }
    var lastShownCode by remember { mutableStateOf("") }

    val latestRequest = requests.firstOrNull()
    val displayStatus = latestRequest?.request_status ?: (profile?.whatsappStatus ?: "disconnected")
    val decodedFromLatest = remember(latestRequest?.admin_note) {
        com.example.util.WhatsAppCodeCodec.decode(latestRequest?.admin_note.orEmpty())
    }
    val genuinePairingCode = privateCode?.pairing_code.orEmpty().trim()
        .ifBlank { decodedFromLatest.first }
    val hasGenuineCode = genuinePairingCode.isNotEmpty()
    val isAuthorized = displayStatus == "active"
    val isWaitingForAdmin = latestRequest != null &&
        displayStatus in listOf("request_submitted", "pending_approval", "waiting_for_connection") &&
        !hasGenuineCode

    // Close waiting modal & open the 3-step Authorization Code modal automatically when Admin sends a real code
    androidx.compose.runtime.LaunchedEffect(genuinePairingCode) {
        if (genuinePairingCode.isNotBlank() && genuinePairingCode != lastShownCode) {
            lastShownCode = genuinePairingCode
            codeCopied = false
            showWaitingModal = false
            showAuthModal = true
        }
    }

    val copyCodeAction = {
        if (hasGenuineCode) {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText("WhatsApp Pairing Code", genuinePairingCode))
            codeCopied = true
            onMessage("Auth code copied: $genuinePairingCode")
        }
    }

    if (showTutorialDialog) {
        WhatsAppTutorialDialog(onDismiss = { showTutorialDialog = false })
    }

    if (showWaitingModal && !hasGenuineCode && !isAuthorized) {
        WhatsAppWaitingModal(
            whatsappNumber = latestRequest?.whatsapp_number.orEmpty().ifBlank { "$countryCode$number" },
            onDismiss = { showWaitingModal = false }
        )
    }

    if (showAuthModal && hasGenuineCode) {
        WhatsAppAuthCodeModal(
            pairingCode = genuinePairingCode,
            whatsappNumber = latestRequest?.whatsapp_number.orEmpty().ifBlank { "$countryCode$number" },
            codeCopied = codeCopied,
            isAuthorized = isAuthorized,
            adminNote = decodedFromLatest.second,
            onCopyCode = copyCodeAction,
            onDismiss = { showAuthModal = false }
        )
    }

    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "${formatTaka(whatsappTaskReward)}/কাজ", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Purple-to-Violet Hero Card (modeled on video frame 00:03 — real dynamic reward!)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF8B7BFF), Color(0xFF6B5BFF))
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Auto-pilot after auth",
                        color = PureWhite.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatTaka(whatsappTaskReward),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "Per linked WhatsApp account",
                        color = PureWhite.copy(alpha = 0.88f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite.copy(alpha = 0.18f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Auto Sync", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Every 4s live", color = PureWhite.copy(alpha = 0.82f), fontSize = 10.sp)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite.copy(alpha = 0.18f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Savings, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Auto Credit", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("On verification", color = PureWhite.copy(alpha = 0.82f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Dual Tutorial Gradient Cards (Video Tutorial | Image & Text Tutorial — matching frame 00:03)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { showTutorialDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .testTag("whatsapp_tutorial_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF0A9E6F), Color(0xFF077050)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Video Tutorial",
                                    tint = Color(0xFF0A9E6F),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Video Tutorial",
                                color = PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Surface(
                    onClick = { showTutorialDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF20BE6B), Color(0xFF139150)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = "Image & Text Tutorial",
                                tint = PureWhite,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Image & Text Tutorial",
                                color = PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Clean White "Enter your WhatsApp number" Card (matching frame 00:03)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Enter your WhatsApp number",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyText
                            )
                            if (latestRequest != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Submitted: ${latestRequest.whatsapp_number}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = WhatsAppGreen
                                )
                            }
                        }
                        StatusPill(displayStatus)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6B5BFF),
                        unfocusedBorderColor = Color(0xFFE5E7EB),
                        focusedTextColor = NavyText,
                        unfocusedTextColor = NavyText,
                        focusedLabelColor = Color(0xFF6B5BFF),
                        unfocusedLabelColor = TextMuted,
                        focusedContainerColor = Color(0xFFF6F7FB),
                        unfocusedContainerColor = Color(0xFFF6F7FB)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = countryCode,
                            onValueChange = { input ->
                                countryCode = input.filter { it == '+' || it.isDigit() }.take(6)
                            },
                            label = { Text("Code") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.width(96.dp).testTag("whatsapp_country_code_input")
                        )
                        OutlinedTextField(
                            value = number,
                            onValueChange = { number = it.filter(Char::isDigit).take(15) },
                            label = { Text("Number") },
                            trailingIcon = if (number.isNotEmpty()) {
                                {
                                    androidx.compose.material3.IconButton(onClick = { number = "" }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Clear number", tint = TextMuted)
                                    }
                                }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("whatsapp_number_input")
                        )
                    }

                    if (isWaitingForAdmin) {
                        Spacer(modifier = Modifier.height(12.dp))
                        WhatsAppWaitingCard(
                            whatsappNumber = latestRequest?.whatsapp_number.orEmpty(),
                            modifier = Modifier.clickable { showWaitingModal = true }
                        )
                    }

                    if (hasGenuineCode) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF5F3FF),
                            border = BorderStroke(1.2.dp, if (isAuthorized) StatusSuccess else Color(0xFF6B5BFF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAuthModal = true }
                                .testTag("whatsapp_pairing_code_box")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                Text(
                                    text = if (isAuthorized) "Authorized Code" else "Authorization code — tap to open steps",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isAuthorized) StatusSuccess else Color(0xFF6B5BFF)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = genuinePairingCode,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = if (isAuthorized) StatusSuccess else Color(0xFF6B4BFF),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            copyCodeAction()
                                            launchWhatsAppChooser(context, genuinePairingCode)
                                            showAuthModal = true
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (codeCopied || isAuthorized) StatusSuccess else Color(0xFF149E9C),
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("whatsapp_inline_copy_button")
                                    ) {
                                        Icon(
                                            imageVector = if (codeCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                            contentDescription = "Copy Pairing Code",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (codeCopied) "Copied" else "Copy",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (decodedFromLatest.second.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Admin note: ${decodedFromLatest.second}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VolcanoPurpleBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-Width Primary "Start task" Button (matching frame 00:03!)
            when {
                hasGenuineCode -> {
                    Button(
                        onClick = { showAuthModal = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAuthorized) StatusSuccess else Color(0xFF149E9C),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("whatsapp_copy_code_button")
                    ) {
                        Icon(
                            imageVector = if (isAuthorized) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAuthorized) "Authorized • View Code" else "Open 3-Step Auth Code",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onRequestLink(countryCode, number)
                            showWaitingModal = true
                        },
                        enabled = !isBusy && number.length >= 7,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF6B5BFF).copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("whatsapp_get_code_button")
                    ) {
                        Text("Request New Code", color = Color(0xFF6B5BFF), fontWeight = FontWeight.SemiBold)
                    }
                }
                else -> {
                    Button(
                        onClick = {
                            onRequestLink(countryCode, number)
                            showWaitingModal = true
                        },
                        enabled = !isBusy && number.length >= 7,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8B7BFF),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFD5D1F5),
                            disabledContentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("whatsapp_get_code_button")
                    ) {
                        Text(
                            text = if (isWaitingForAdmin) "Waiting for Code…" else "Start task",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            if (displayStatus != "disconnected") {
                OutlinedButton(
                    onClick = onDisconnect,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StatusFailed.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.LinkOff, contentDescription = null, tint = StatusFailed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Local Status", color = StatusFailed, fontWeight = FontWeight.Medium)
                }
            }

            // Live Verified SMS Counter & Earned Balance Card (100% real data from Supabase, auto-refreshes every 4s)
            val verifiedSmsCount = remember(smsRecords) {
                smsRecords.filter { it.status == "approved" }.sumOf { it.deliveredCount.toLong() }
            }
            val pendingSmsCount = remember(smsRecords) {
                smsRecords.filter { it.status == "pending" }.sumOf { it.deliveredCount.toLong() }
            }
            val smsEarnings = wallet?.smsEarnings ?: 0.0
            val mainBalance = wallet?.mainBalance ?: 0.0

            TakaCard(borderColor = StatusSuccess.copy(alpha = 0.6f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Sms, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Live SMS Counter & Earnings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${formatTaka(smsRewardRate)} / SMS",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = VolcanoGold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        label = "SMS Sent (Verified)",
                        value = verifiedSmsCount.toString(),
                        accent = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Pending Review",
                        value = pendingSmsCount.toString(),
                        accent = StatusPending,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        label = "SMS Earnings",
                        value = formatTaka(smsEarnings),
                        accent = VolcanoGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Main Balance",
                        value = formatTaka(mainBalance),
                        accent = VolcanoPurpleBright,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenSmsEarning,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("whatsapp_open_sms_button")
                ) {
                    Icon(Icons.Filled.Sms, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Submit / View SMS Records", color = StatusSuccess, fontWeight = FontWeight.Bold)
                }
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
                    val (reqCode, reqNote) = remember(req.admin_note) {
                        com.example.util.WhatsAppCodeCodec.decode(req.admin_note)
                    }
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
                        if (reqCode.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Code: $reqCode",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VolcanoGold,
                                modifier = Modifier.clickable {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("WhatsApp Pairing Code", reqCode))
                                    onMessage("Pairing code copied: $reqCode")
                                }
                            )
                        }
                        if (reqNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Admin Note: $reqNote", style = MaterialTheme.typography.bodySmall, color = VolcanoPurpleBright)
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
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color.White),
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
                    text = "In-app notifications and admin notices sync live from the online database. Keep the app open or refresh to receive updates immediately.",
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
                        Text(
                            com.example.util.WhatsAppCodeCodec.formatMarkers(notif.message),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextWhite.copy(alpha = 0.88f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        }
    }
}
