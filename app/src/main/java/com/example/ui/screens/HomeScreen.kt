package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Wallet
import com.example.ui.theme.BabyPink
import com.example.ui.theme.HeaderPinkGradient
import com.example.ui.theme.HotPink
import com.example.ui.theme.HotPinkSoft
import com.example.ui.theme.NavyText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseText
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WhatsAppGreen
import java.text.DecimalFormat

private fun formatBdtAmount(amount: Double): String {
    val fmt = if (amount % 1.0 == 0.0) DecimalFormat("#,##0") else DecimalFormat("#,##0.##")
    return "${fmt.format(amount)} BDT"
}

private fun formatTakaShort(amount: Double): String {
    val fmt = if (amount % 1.0 == 0.0) DecimalFormat("#,##0") else DecimalFormat("#,##0.##")
    return "৳${fmt.format(amount)}"
}

@Composable
fun HomeScreen(
    userName: String,
    referralCode: String,
    wallet: Wallet?,
    todayEarnings: Double,
    completedTodayCount: Long = 0L,
    creditedDailyTiers: Set<Int> = emptySet(),
    smsRewardRate: Double = 2.0,
    whatsappTaskReward: Double,
    whatsappStatus: String,
    isAdmin: Boolean,
    unreadNotificationCount: Int,
    onProfileClick: () -> Unit,
    onAdminPanelClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onMyTeamClick: () -> Unit = {},
    onWhatsAppClick: () -> Unit,
    onQuickWhatsAppClick: () -> Unit = onWhatsAppClick,
    onTasksClick: () -> Unit = {},
    onSmsEarningClick: () -> Unit = {},
    onNotificationClick: () -> Unit,
    onMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val mainBalance = wallet?.mainBalance ?: 0.0
    val displayName = userName.trim().ifBlank { "Member" }
    val launchShare = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                com.example.util.ReferralLinks.shareMessage(referralCode)
            )
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share TAKA volcano"))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BabyPink),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Curved Hot-Pink Header + Floating Account Balance Card (matches Screenshot 1)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Curved pink top backdrop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(Brush.horizontalGradient(HeaderPinkGradient))
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header row: Avatar | Good Morning, Name / Today's Earnings | Chat/Notification Icon
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.85f))
                                .border(1.5.dp, PureWhite, CircleShape)
                                .clickable(onClick = onProfileClick)
                                .testTag("home_profile_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Mine",
                                tint = Color(0xFF7B3FA0),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Good Morning, $displayName",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("home_user_name")
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Today's Earnings ${formatBdtAmount(todayEarnings)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = PureWhite.copy(alpha = 0.92f),
                                modifier = Modifier.testTag("home_today_earnings")
                            )
                        }
                        if (isAdmin) {
                            Surface(
                                onClick = onAdminPanelClick,
                                shape = CircleShape,
                                color = PureWhite,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("home_admin_panel_icon")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Admin Panel",
                                        tint = HotPink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Box {
                            Surface(
                                onClick = onNotificationClick,
                                shape = CircleShape,
                                color = PureWhite.copy(alpha = 0.92f),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("home_notifications_icon")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.ChatBubbleOutline,
                                        contentDescription = "Notifications",
                                        tint = RoseText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (unreadNotificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFDC2626))
                                        .border(1.dp, PureWhite, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unreadNotificationCount.coerceAtMost(9).toString(),
                                        color = PureWhite,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Floating Account Balance Card (matches Screenshot 1)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFF66B2), HotPink)
                                    )
                                )
                        ) {
                            // Decorative translucent circles like Screenshot 1
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 34.dp, y = (-26).dp)
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.16f))
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = (-30).dp, y = 34.dp)
                                    .size(88.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.14f))
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 18.dp)
                            ) {
                                Text(
                                    text = "Account Balance",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.92f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = formatBdtAmount(mainBalance),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 35.sp,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("home_main_balance")
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        onClick = onWithdrawClick,
                                        shape = RoundedCornerShape(14.dp),
                                        color = PureWhite.copy(alpha = 0.24f),
                                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_withdraw_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Savings,
                                                contentDescription = null,
                                                tint = Color(0xFFFFD54F),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Withdrawal",
                                                color = PureWhite,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = launchShare,
                                        shape = RoundedCornerShape(14.dp),
                                        color = PureWhite.copy(alpha = 0.24f),
                                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_share_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = null,
                                                tint = Color(0xFFFFD54F),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Share",
                                                color = PureWhite,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // White Trust Strip: Rating 4.8 | Fast Arrival | Safe & Reliable
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(16.dp))
                        Text("Rating 4.8", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NavyText)
                    }
                    Box(modifier = Modifier.width(1.dp).height(14.dp).background(Color(0xFFE5DDE8)))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(16.dp))
                        Text("Fast Arrival", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NavyText)
                    }
                    Box(modifier = Modifier.width(1.dp).height(14.dp).background(Color(0xFFE5DDE8)))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(15.dp))
                        Text("Safe & Reliable", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NavyText)
                    }
                }
            }
        }

        // Section Title: TAKA volcano Task
        item {
            Text(
                text = "TAKA volcano Task",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 21.sp
                ),
                color = RoseText,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Clean WhatsApp Task Card (matches Screenshot 1: green icon | ৳X/কাজ | hot-pink Get Started)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF062612)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color(0xFF22F068), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Chat,
                                contentDescription = "WhatsApp Task",
                                tint = Color(0xFF22F068),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${formatTakaShort(whatsappTaskReward)}/কাজ",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            ),
                            color = HotPink
                        )
                        if (whatsappStatus != "disconnected") {
                            Text(
                                text = whatsappStatus.replace('_', ' ').replaceFirstChar { it.uppercase() },
                                color = if (whatsappStatus == "active") WhatsAppGreen else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = onWhatsAppClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HotPink,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_whatsapp_get_started")
                    ) {
                        Text("Get Started", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                    }
                }
            }
        }

        // Admin quick shortcut card (visible ONLY to admin accounts)
        if (isAdmin) {
            item {
                Surface(
                    onClick = onAdminPanelClick,
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HotPinkSoft),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_admin_panel_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(HotPink.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin Panel",
                                tint = HotPink,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Open Admin Panel",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = HotPink
                            )
                            Text(
                                text = "Send WhatsApp pairing codes, Accept & Pay, Users & Payouts",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
