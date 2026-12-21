package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.data.Wallet
import com.example.ui.components.CompactActionRow
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.formatTaka
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright
import com.example.ui.theme.VolcanoPurpleContainer
import com.example.ui.theme.WhatsAppGreen

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    wallet: Wallet?,
    isAdmin: Boolean,
    hasAppPassword: Boolean,
    unreadCount: Int,
    onMessage: (String) -> Unit,
    onUpdateName: (String) -> Unit,
    onSavePassword: (String, String, () -> Unit) -> Unit,
    onLockSession: () -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenRewardDetails: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onOpenSmsEarning: () -> Unit,
    onOpenAppDownload: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var showEditName by remember { mutableStateOf(false) }
    var editedName by remember(profile?.fullName) { mutableStateOf(profile?.fullName.orEmpty()) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    val shortUserId = profile?.userId?.take(12).orEmpty().ifBlank { "PENDING" }
    val invitationCode = profile?.referralCode.orEmpty().ifBlank { "PENDING" }
    val accountBalance = wallet?.mainBalance ?: 0.0
    val currentIncome = wallet?.totalEarnings ?: 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "My Account",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
        }

        // Profile Header Card: Avatar, Full Name, User ID + Copy
        item {
            TakaCard(borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(VolcanoPurple, VolcanoPurpleContainer))
                            )
                            .border(2.dp, VolcanoGold.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (profile?.fullName ?: "T").take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = VolcanoGold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.fullName.orEmpty().ifBlank { "TAKA Member" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ID: $shortUserId",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = VolcanoGold
                            )
                            IconButton(
                                onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("TAKA User ID", profile?.userId.orEmpty()))
                                    onMessage("User ID copied!")
                                },
                                modifier = Modifier.testTag("copy_user_id_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy User ID",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (!profile?.mobileNumber.isNullOrBlank()) {
                            Text(
                                text = profile?.mobileNumber.orEmpty(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = TextMuted
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusPill(if (isAdmin) "active" else (profile?.status ?: "active"))
                        IconButton(onClick = { editedName = profile?.fullName.orEmpty(); showEditName = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Name", tint = VolcanoPurpleBright, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Account Balance & Current Income
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    label = "Account Balance",
                    value = formatTaka(accountBalance),
                    accent = VolcanoGold,
                    modifier = Modifier.weight(1f).testTag("account_balance_tile")
                )
                StatTile(
                    label = "Current Income",
                    value = formatTaka(currentIncome),
                    accent = StatusSuccess,
                    modifier = Modifier.weight(1f).testTag("account_income_tile")
                )
            }
        }

        // Admin Panel is strictly visible only to verified admin accounts
        if (isAdmin) {
            item {
                CompactActionRow(
                    icon = Icons.Filled.AdminPanelSettings,
                    title = "Admin Panel",
                    subtitle = "Task Box, WhatsApp numbers, Notifications, Users & Withdrawals",
                    iconTint = VolcanoGold,
                    badge = "ADMIN",
                    onClick = onOpenAdminPanel
                )
            }
        }

        // Primary Account Actions requested in My Account spec
        item {
            CompactActionRow(
                icon = Icons.Filled.Lock,
                title = "Set Up Login",
                subtitle = if (hasAppPassword) "Password configured — tap to change or update" else "Create a PBKDF2-protected password for login",
                iconTint = VolcanoGold,
                onClick = { showPasswordDialog = true }
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.CreditCard,
                title = "My Card (Nagad Payout)",
                subtitle = "Manage your Nagad-only withdrawal account (Min ৳250)",
                iconTint = NagadOrange,
                onClick = onOpenWithdraw
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.ContentCopy,
                title = "Invitation Code",
                subtitle = "Code: $invitationCode — tap to copy & share with friends",
                iconTint = VolcanoPurpleBright,
                badge = "COPY",
                onClick = {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("TAKA volcano Invitation Code", invitationCode))
                    onMessage("Invitation code $invitationCode copied!")
                }
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.HelpOutline,
                title = "Help & Support Center",
                subtitle = "Welcome bonus, Nagad withdrawals, referrals & WhatsApp rules",
                iconTint = StatusSuccess,
                onClick = { showSupportDialog = true }
            )
        }

        // Additional Feature Links
        item {
            Text(
                text = "Tools & Activity",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextMuted
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.BarChart,
                title = "Task Dashboard & Statistics",
                subtitle = "Total, successful, pending, rejected & failed earnings",
                iconTint = VolcanoPurpleBright,
                onClick = onOpenTasks
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.Chat,
                title = "WhatsApp Connect",
                subtitle = "Status: ${(profile?.whatsappStatus ?: "disconnected").replace('_', ' ')}",
                iconTint = WhatsAppGreen,
                onClick = onOpenWhatsApp
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.Sms,
                title = "SMS Earning",
                subtitle = "Submit consent-based delivery reports (৳2/SMS)",
                iconTint = VolcanoPurpleBright,
                onClick = onOpenSmsEarning
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.CardGiftcard,
                title = "Reward Details",
                subtitle = "Welcome bonus, task rates & referral rules",
                iconTint = VolcanoGold,
                onClick = onOpenRewardDetails
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.Notifications,
                title = "Notifications",
                subtitle = "Bonuses, approvals, withdrawals & announcements",
                iconTint = VolcanoPurpleBright,
                badge = if (unreadCount > 0) "$unreadCount" else null,
                onClick = onOpenNotifications
            )
        }
        item {
            CompactActionRow(
                icon = Icons.Filled.Download,
                title = "Official App Download",
                subtitle = "DOWNLOAD APP — latest APK version & install guide",
                iconTint = VolcanoGold,
                onClick = onOpenAppDownload
            )
        }

        if (hasAppPassword) {
            item {
                CompactActionRow(
                    icon = Icons.Filled.Lock,
                    title = "Lock & Login with Password",
                    subtitle = "Verify using Mobile Number + Password",
                    iconTint = VolcanoPurpleBright,
                    onClick = onLockSession
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StatusFailed.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = StatusFailed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", color = StatusFailed, fontWeight = FontWeight.Bold)
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    if (showEditName) {
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Update Full Name") },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("Full Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateName(editedName)
                        showEditName = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VolcanoPurple)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) { Text("Cancel", color = TextMuted) }
            }
        )
    }

    if (showPasswordDialog) {
        var currentPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var passError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Update Login Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it; passError = null },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it; passError = null },
                        label = { Text("New Password (6+ chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it; passError = null },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                    if (!passError.isNullOrBlank()) {
                        Text(passError!!, style = MaterialTheme.typography.bodySmall, color = StatusFailed)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            currentPass.isEmpty() -> passError = "Enter your current password."
                            newPass.length < 6 -> passError = "Password must be at least 6 characters."
                            newPass != confirmPass -> passError = "Passwords do not match."
                            else -> onSavePassword(currentPass, newPass) { showPasswordDialog = false }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VolcanoPurple)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) { Text("Cancel", color = TextMuted) }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = SurfaceElevated,
            titleContentColor = VolcanoGold,
            textContentColor = TextWhite,
            title = { Text("Help & Support Center") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Welcome Bonus: ৳100 credited once after completing registration.\n" +
                            "• Withdrawals: Nagad Only (minimum ৳250). Every request is verified by Admin.\n" +
                            "• Referral Reward: Earn ৳50 once your referred friend completes eligible tasks and receives their first paid withdrawal.\n" +
                            "• WhatsApp Task: Official linking verification is required before status becomes Active; we never ask for OTPs or passwords.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite.copy(alpha = 0.9f)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text("Close", color = VolcanoGold)
                }
            }
        )
    }
}
