package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.UserProfile
import com.example.data.WhatsAppConnectionRequest
import com.example.ui.components.TakaCard
import com.example.ui.components.formatTaka
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright
import com.example.ui.theme.VolcanoPurpleContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.util.WhatsAppCodeCodec

/**
 * Welcome popup shown once per session on Home entry (inspired by the user's reference video),
 * pulling live bonus amounts and active Admin announcements straight from Supabase.
 */
@Composable
fun WelcomeBonusModalDialog(
    config: AppConfig,
    latestAnnouncement: Announcement?,
    onInviteFriends: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = SurfaceElevated,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, VolcanoGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_bonus_modal")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VolcanoPurple, VolcanoGold.copy(alpha = 0.85f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = TextWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "Welcome to TAKA volcano!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VolcanoGold,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        color = ObsidianSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderViolet.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BonusBulletLine("Welcome Bonus on registration: ${formatTaka(config.welcomeBonus)}")
                            BonusBulletLine("WhatsApp Linking Task: ${formatTaka(config.whatsappTaskReward)} / approved link")
                            BonusBulletLine("Friend Referral Bonus: ${formatTaka(config.referralBonus)} after friend's first payout")
                            BonusBulletLine("Verified SMS Rate: ${formatTaka(config.smsRewardRate)} / eligible SMS")
                        }
                    }

                    if (latestAnnouncement != null) {
                        Surface(
                            color = VolcanoPurpleContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VolcanoPurpleBright.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = latestAnnouncement.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = VolcanoGold
                                )
                                Text(
                                    text = latestAnnouncement.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onInviteFriends()
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VolcanoGold,
                            contentColor = Color(0xFF1A1200)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("welcome_modal_invite_button")
                    ) {
                        Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Invite Friends & Earn", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("welcome_modal_start_button")
                    ) {
                        Text("Start Earning Now", color = WhatsAppGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Circular X close button below the dialog card (matching the video)
            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderViolet),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("welcome_modal_close_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Close, contentDescription = "Close welcome notice", tint = TextWhite)
                }
            }
        }
    }
}

@Composable
private fun BonusBulletLine(text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = StatusSuccess,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextWhite.copy(alpha = 0.92f)
        )
    }
}

private data class DailyMilestone(val target: Int, val reward: Double)

private val dailyBonusMilestones = listOf(
    DailyMilestone(target = 100, reward = 50.0),
    DailyMilestone(target = 500, reward = 250.0),
    DailyMilestone(target = 1000, reward = 1000.0)
)

/**
 * Daily WhatsApp Bonus milestone card (100% live counts from Supabase; never fabricates progress).
 */
@Composable
fun DailyWhatsAppBonusCard(
    completedToday: Long,
    creditedTodayTiers: Set<Int> = emptySet(),
    onStartTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TakaCard(
        borderColor = BorderViolet.copy(alpha = 0.7f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily WhatsApp Bonus",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite
                )
                Text(
                    text = "Completed today: $completedToday",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = VolcanoGold
                )
                Text(
                    text = "Auto-credited to Main Balance once target is met",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusSuccess
                )
            }
            TextButton(onClick = onStartTaskClick) {
                Text("View Task", color = WhatsAppGreen, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        dailyBonusMilestones.forEach { milestone ->
            val credited = milestone.target in creditedTodayTiers
            val unlocked = completedToday >= milestone.target || credited
            val progress = (completedToday.toFloat() / milestone.target.toFloat()).coerceIn(0f, 1f)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Complete ${milestone.target}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextWhite
                        )
                        Text(
                            text = formatTaka(milestone.reward),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (unlocked) StatusSuccess else VolcanoGold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (unlocked) StatusSuccess.copy(alpha = 0.2f) else ObsidianSurface,
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) StatusSuccess else BorderViolet
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (unlocked) StatusSuccess else TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when {
                                    credited -> "Credited"
                                    unlocked -> "Unlocked"
                                    else -> "Locked"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (unlocked) StatusSuccess else TextMuted
                            )
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = if (unlocked) StatusSuccess else VolcanoPurpleBright,
                    trackColor = DeepBlack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

/**
 * Quick WhatsApp Connect pop-up modal matching the video's Start task → Sending... →
 * Pairing code — tap to copy → Waiting for WhatsApp... flow.
 * Shows ONLY real admin-submitted pairing codes from Supabase (never fabricates codes).
 */
@Composable
fun QuickWhatsAppTaskDialog(
    profile: UserProfile?,
    requests: List<WhatsAppConnectionRequest>,
    whatsappTaskReward: Double,
    isBusy: Boolean,
    onRequestLink: (countryCode: String, number: String) -> Unit,
    onOpenFullScreen: () -> Unit,
    onMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var countryCode by remember(profile?.whatsappCountryCode) {
        mutableStateOf(profile?.whatsappCountryCode.orEmpty().ifBlank { "+880" })
    }
    var number by remember(profile?.whatsappNumber) {
        mutableStateOf(profile?.whatsappNumber.orEmpty())
    }
    var showTutorial by remember { mutableStateOf(false) }

    val latestRequest = requests.firstOrNull()
    val displayStatus = latestRequest?.request_status ?: (profile?.whatsappStatus ?: "disconnected")
    val (pairingCode, cleanNote) = remember(latestRequest?.admin_note) {
        WhatsAppCodeCodec.decode(latestRequest?.admin_note.orEmpty())
    }
    var codeCopied by remember(pairingCode) { mutableStateOf(false) }
    val hasCode = pairingCode.isNotBlank()
    val isAuthorized = displayStatus == "active"
    val isWaitingForAdmin = latestRequest != null &&
        displayStatus in listOf("request_submitted", "pending_approval", "waiting_for_connection") &&
        !hasCode

    val copyCode = {
        if (hasCode) {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText("WhatsApp Pairing Code", pairingCode))
            codeCopied = true
            onMessage("Copied code: $pairingCode")
        }
    }

    if (showTutorial) {
        WhatsAppTutorialDialog(onDismiss = { showTutorial = false })
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = SurfaceElevated,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, WhatsAppGreen.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("quick_whatsapp_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Please enter your WhatsApp number",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Text(
                            text = "Reward: ${formatTaka(whatsappTaskReward)} once Admin taps Accept & Pay",
                            style = MaterialTheme.typography.labelSmall,
                            color = VolcanoGold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                // Code + Number inputs
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WhatsAppGreen,
                    unfocusedBorderColor = BorderViolet,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedLabelColor = WhatsAppGreen,
                    unfocusedLabelColor = TextMuted,
                    focusedContainerColor = DeepBlack,
                    unfocusedContainerColor = DeepBlack
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = countryCode,
                        onValueChange = { countryCode = it.filter { c -> c == '+' || c.isDigit() }.take(6) },
                        label = { Text("Code") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.width(92.dp)
                    )
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it.filter(Char::isDigit).take(15) },
                        label = { Text("Number") },
                        trailingIcon = if (number.isNotEmpty()) {
                            {
                                IconButton(onClick = { number = "" }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Tutorial banner button
                Surface(
                    onClick = { showTutorial = true },
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, BorderViolet.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "How to link tutorial",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextWhite
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                    }
                }

                // Numbered 1–5 instructions
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    listOf(
                        "1. Enter number, tap Start task",
                        "2. Tap the code to copy it",
                        "3. WhatsApp > Settings > Linked devices",
                        "4. Link a device",
                        "5. Link with phone number > enter number + code"
                    ).forEach { line ->
                        Text(text = line, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }

                // Live Pairing Code with explicit Copy button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DeepBlack,
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            isAuthorized -> StatusSuccess
                            hasCode -> VolcanoGold
                            else -> BorderViolet
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = hasCode, onClick = copyCode)
                        .testTag("quick_whatsapp_code_box")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = if (hasCode) "Pairing code — tap Copy button" else "Pairing code",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isAuthorized) StatusSuccess else if (hasCode) VolcanoGold else TextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when {
                                    hasCode -> pairingCode
                                    isWaitingForAdmin -> "Waiting for Admin code…"
                                    else -> "Not requested yet"
                                },
                                style = if (hasCode) {
                                    MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                } else {
                                    MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                                },
                                color = if (isAuthorized) StatusSuccess else if (hasCode) VolcanoGold else TextMuted,
                                modifier = Modifier.weight(1f)
                            )
                            if (hasCode) {
                                Button(
                                    onClick = copyCode,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (codeCopied || isAuthorized) StatusSuccess else VolcanoGold,
                                        contentColor = Color(0xFF1A1200)
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("quick_whatsapp_copy_button")
                                ) {
                                    Icon(
                                        imageVector = if (codeCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                        contentDescription = "Copy pairing code",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (codeCopied) "Copied" else "Copy",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        if (cleanNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Note: $cleanNote", style = MaterialTheme.typography.bodySmall, color = VolcanoPurpleBright)
                        }
                    }
                }

                // Action Pill Button (Start task → Sending… → Copy Code → Waiting for WhatsApp… → Authorized)
                Button(
                    onClick = {
                        when {
                            hasCode && !isAuthorized -> copyCode()
                            else -> onRequestLink(countryCode, number)
                        }
                    },
                    enabled = !isBusy && (hasCode || number.length >= 7),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            isAuthorized -> StatusSuccess
                            hasCode && !codeCopied -> WhatsAppGreen
                            hasCode -> VolcanoPurple
                            isWaitingForAdmin -> VolcanoGold
                            else -> WhatsAppGreen
                        },
                        contentColor = when {
                            hasCode && codeCopied && !isAuthorized -> TextWhite
                            isWaitingForAdmin -> Color(0xFF1A1200)
                            else -> Color(0xFF041D0C)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quick_whatsapp_action_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = Color(0xFF041D0C),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sending…", fontWeight = FontWeight.Bold)
                    } else {
                        if (hasCode && !isAuthorized && !codeCopied) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = when {
                                isAuthorized -> "Authorized • Reward Paid"
                                hasCode && !codeCopied -> "Copy Code ($pairingCode)"
                                hasCode -> "Waiting for WhatsApp…"
                                isWaitingForAdmin -> "Waiting for Admin code…"
                                else -> "Start task"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenFullScreen()
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "Open Full WhatsApp & Live SMS Counter",
                        color = VolcanoPurpleBright,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
