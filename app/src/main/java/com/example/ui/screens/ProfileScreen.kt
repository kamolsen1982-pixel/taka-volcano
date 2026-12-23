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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.data.Wallet
import com.example.ui.theme.BabyPink
import com.example.ui.theme.HeaderPinkGradient
import com.example.ui.theme.HotPink
import com.example.ui.theme.HotPinkSoft
import com.example.ui.theme.NavyText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseText
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WhatsAppGreen
import java.text.DecimalFormat

private fun formatMineBdt(amount: Double): String {
    val fmt = if (amount % 1.0 == 0.0) DecimalFormat("#,##0") else DecimalFormat("#,##0.##")
    return "${fmt.format(amount)} BDT"
}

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
            .background(BabyPink),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Curved Hot-Pink Header: Avatar, Name, ID, Mobile (matches Screenshot 2 right)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.horizontalGradient(HeaderPinkGradient))
                    .padding(top = 24.dp, bottom = 26.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.9f))
                        .border(3.dp, PureWhite, CircleShape)
                        .clickable {
                            editedName = profile?.fullName.orEmpty()
                            showEditName = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Profile",
                        tint = HotPinkSoft,
                        modifier = Modifier.size(46.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = profile?.fullName.orEmpty().ifBlank { "TAKA Member" },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ID:$shortUserId",
                    color = PureWhite.copy(alpha = 0.95f),
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("TAKA User ID", profile?.userId.orEmpty()))
                            onMessage("User ID copied!")
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .testTag("copy_user_id_button")
                )
                if (!profile?.mobileNumber.isNullOrBlank()) {
                    Text(
                        text = profile?.mobileNumber.orEmpty(),
                        color = PureWhite.copy(alpha = 0.88f),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // 2-Column Stats Card: Account Balance | Current income (matches Screenshot 2 right)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("account_balance_tile"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatMineBdt(accountBalance),
                            color = HotPink,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Account Balance", color = TextMuted, fontSize = 12.sp)
                    }
                    Box(modifier = Modifier.width(1.dp).height(38.dp).background(Color(0xFFEBE4EC)))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("account_income_tile"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatMineBdt(currentIncome),
                            color = HotPink,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Current income", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        // Grouped White Menu Card (matches Screenshot 2 right)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MineMenuRow(
                        icon = Icons.Filled.Lock,
                        iconBg = Color(0xFF1E3A2F),
                        iconTint = Color(0xFF4ADE80),
                        title = "Set up login",
                        onClick = { showPasswordDialog = true }
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.CreditCard,
                        iconBg = Color(0xFF7C3AED),
                        iconTint = Color(0xFFFDE047),
                        title = "My Card",
                        onClick = onOpenWithdraw
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.Group,
                        iconBg = Color(0xFF3B82F6),
                        iconTint = PureWhite,
                        title = "Invitation code",
                        trailingBadge = invitationCode,
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("TAKA volcano Invitation Code", invitationCode))
                            onMessage("Invitation code $invitationCode copied!")
                        }
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.Chat,
                        iconBg = Color(0xFF16A34A),
                        iconTint = PureWhite,
                        title = "Help & Support Center",
                        onClick = { showSupportDialog = true }
                    )
                }
            }
        }

        // Secondary Tools Card (keeps WhatsApp Pairing Code, SMS Earning, Admin Panel, Download easily accessible!)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isAdmin) {
                        MineMenuRow(
                            icon = Icons.Filled.AdminPanelSettings,
                            iconBg = HotPink,
                            iconTint = PureWhite,
                            title = "Admin Panel",
                            trailingBadge = "ADMIN",
                            onClick = onOpenAdminPanel
                        )
                        MenuDivider()
                    }
                    MineMenuRow(
                        icon = Icons.Filled.Chat,
                        iconBg = WhatsAppGreen.copy(alpha = 0.16f),
                        iconTint = WhatsAppGreen,
                        title = "WhatsApp Connect & Live SMS",
                        onClick = onOpenWhatsApp
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.Sms,
                        iconBg = Color(0xFFF3E8FF),
                        iconTint = Color(0xFF7C3AED),
                        title = "SMS Earning",
                        onClick = onOpenSmsEarning
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.BarChart,
                        iconBg = Color(0xFFE0F2FE),
                        iconTint = Color(0xFF0284C7),
                        title = "Task Stats",
                        onClick = onOpenTasks
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.CardGiftcard,
                        iconBg = Color(0xFFFFF4E0),
                        iconTint = Color(0xFFD97706),
                        title = "Reward Details",
                        onClick = onOpenRewardDetails
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.Notifications,
                        iconBg = Color(0xFFFFE5F1),
                        iconTint = HotPink,
                        title = "Notifications",
                        trailingBadge = if (unreadCount > 0) "$unreadCount" else null,
                        onClick = onOpenNotifications
                    )
                    MenuDivider()
                    MineMenuRow(
                        icon = Icons.Filled.Download,
                        iconBg = Color(0xFFE6F9ED),
                        iconTint = Color(0xFF16A34A),
                        title = "Official App Download",
                        onClick = onOpenAppDownload
                    )
                }
            }
        }

        // Outlined Hot-Pink Log Out Button (matches Screenshot 2 right)
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, HotPinkSoft),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("logout_button")
                ) {
                    Text("Log Out", color = HotPink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            }
        }
    }

    if (showEditName) {
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = PureWhite,
            titleContentColor = RoseText,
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
                    colors = ButtonDefaults.buttonColors(containerColor = HotPink, contentColor = PureWhite)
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
            containerColor = PureWhite,
            titleContentColor = RoseText,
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
                    colors = ButtonDefaults.buttonColors(containerColor = HotPink, contentColor = PureWhite)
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
            titleContentColor = HotPink,
            textContentColor = RoseText,
            title = { Text("Help & Support Center") },
            text = {
                Text(
                    "• Welcome Bonus: ৳80 credited once after completing registration.\n" +
                        "• Withdrawals: Nagad Only (minimum ৳250). Every request is verified by Admin.\n" +
                        "• Referral Reward: Earn ৳50 once your referred friend completes eligible tasks and receives their first paid withdrawal.\n" +
                        "• WhatsApp Task: Admin sends your pairing code directly in the app. Reward credits immediately after Accept & Pay.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoseText
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text("Close", color = HotPink, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun MineMenuRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            ),
            color = NavyText,
            modifier = Modifier.weight(1f)
        )
        if (!trailingBadge.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = HotPink.copy(alpha = 0.12f)
            ) {
                Text(
                    text = trailingBadge,
                    color = HotPink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        color = Color(0xFFF3EDF3),
        thickness = 1.dp,
        modifier = Modifier.padding(start = 62.dp, end = 16.dp)
    )
}
