package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Wallet
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.VolcanoGoldContainer
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright
import com.example.ui.theme.VolcanoPurpleContainer
import com.example.ui.theme.WhatsAppGreen

@Composable
fun HomeScreen(
    userName: String,
    referralCode: String,
    wallet: Wallet?,
    todayEarnings: Double,
    completedTodayCount: Long,
    creditedDailyTiers: Set<Int> = emptySet(),
    smsRewardRate: Double,
    whatsappTaskReward: Double,
    whatsappStatus: String,
    isAdmin: Boolean,
    unreadNotificationCount: Int,
    onProfileClick: () -> Unit,
    onAdminPanelClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onMyTeamClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onQuickWhatsAppClick: () -> Unit,
    onTasksClick: () -> Unit,
    onSmsEarningClick: () -> Unit,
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
            .background(DeepBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: User Profile Icon + Good Morning + User Name + Notification Bell
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(VolcanoPurple, VolcanoPurpleContainer))
                        )
                        .border(1.5.dp, VolcanoGold.copy(alpha = 0.65f), CircleShape)
                        .clickable(onClick = onProfileClick)
                        .testTag("home_profile_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    if (displayName.isNotEmpty() && displayName != "Member") {
                        Text(
                            text = displayName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = VolcanoGold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "My Account",
                            tint = VolcanoGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Good Morning",
                        style = MaterialTheme.typography.labelMedium,
                        color = VolcanoPurpleBright
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("home_user_name")
                    )
                }
                // Live Balance Pill in top bar (matches reference video)
                Surface(
                    onClick = onWithdrawClick,
                    shape = RoundedCornerShape(999.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("home_top_balance_pill")
                ) {
                    Text(
                        text = formatTaka(mainBalance),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = VolcanoGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                if (isAdmin) {
                    Surface(
                        onClick = onAdminPanelClick,
                        shape = RoundedCornerShape(999.dp),
                        color = VolcanoGold,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("home_admin_panel_icon")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin Panel",
                                tint = Color(0xFF1A1200),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Box {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier.testTag("home_notifications_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = VolcanoGold
                        )
                    }
                    if (unreadNotificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(VolcanoPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unreadNotificationCount.coerceAtMost(9).toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Surface(
                    onClick = onAdminPanelClick,
                    shape = RoundedCornerShape(16.dp),
                    color = VolcanoGoldContainer,
                    border = BorderStroke(1.5.dp, VolcanoGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_admin_panel_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Open Admin Panel",
                            tint = VolcanoGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Open Admin Panel",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VolcanoGold
                            )
                            Text(
                                text = "Task Box, WhatsApp numbers, Notifications, Users & Withdrawals",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Hero Card: Today's Earnings + Account Balance + Withdrawal & Share Buttons
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, VolcanoGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_volcano_1797738031603),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    DeepBlack.copy(alpha = 0.90f),
                                    VolcanoPurpleContainer.copy(alpha = 0.80f),
                                    DeepBlack.copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Today's Earnings",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatTaka(todayEarnings),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = StatusSuccess,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("home_today_earnings")
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(48.dp)
                                .background(BorderViolet.copy(alpha = 0.7f))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Account Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatTaka(mainBalance),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VolcanoGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("home_main_balance")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Buttons: Withdrawal & Share
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onWithdrawClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_withdraw_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VolcanoGold,
                                contentColor = Color(0xFF1A1200)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Withdrawal", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                        OutlinedButton(
                            onClick = launchShare,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_share_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VolcanoPurpleBright.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = DeepBlack.copy(alpha = 0.45f),
                                contentColor = TextWhite
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = VolcanoPurpleBright
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Bold Share & Commission Banner (inspired by reference video)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(VolcanoPurple, Color(0xFF7B2CBF), VolcanoGold.copy(alpha = 0.72f))
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Share with friends & earn more commission",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextWhite
                    )
                    Text(
                        text = "Invite your team using your referral link and unlock extra rewards on every payout.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite.copy(alpha = 0.9f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = launchShare,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TextWhite,
                                contentColor = Color(0xFF1A1025)
                            ),
                            modifier = Modifier.height(48.dp).testTag("home_banner_share_button")
                        ) {
                            Text("Share", fontWeight = FontWeight.Bold)
                        }
                        if (referralCode.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("TAKA volcano Referral Code", referralCode))
                                    onMessage("Referral code copied: $referralCode")
                                },
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, VolcanoGold),
                                modifier = Modifier.height(48.dp).testTag("home_banner_copy_code_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy referral code", tint = VolcanoGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy Code", color = VolcanoGold, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = onMyTeamClick,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, TextWhite.copy(alpha = 0.85f)),
                            modifier = Modifier.height(48.dp).testTag("home_banner_team_button")
                        ) {
                            Text("Team", color = TextWhite, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Daily WhatsApp Bonus Milestone Card (live Supabase progress & auto-credit)
        item {
            DailyWhatsAppBonusCard(
                completedToday = completedTodayCount,
                creditedTodayTiers = creditedDailyTiers,
                onStartTaskClick = onQuickWhatsAppClick,
                modifier = Modifier.testTag("home_daily_bonus_card")
            )
        }

        // Quick Task Rows: WhatsApp Task & SMS Earning (mirrors reference video)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WhatsAppGreen.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WhatsApp Popular Task",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "Reward: ${formatTaka(whatsappTaskReward)} / approved link",
                                style = MaterialTheme.typography.bodySmall,
                                color = VolcanoGold
                            )
                        }
                        Button(
                            onClick = onQuickWhatsAppClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color(0xFF041D0C)),
                            modifier = Modifier.height(48.dp).testTag("home_quick_whatsapp_start")
                        ) {
                            Text("Start task", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, BorderViolet.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VolcanoPurple.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Sms, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SMS Delivery Earning",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "Earn ${formatTaka(smsRewardRate)} / verified SMS",
                                style = MaterialTheme.typography.bodySmall,
                                color = VolcanoPurpleBright
                            )
                        }
                        OutlinedButton(
                            onClick = onSmsEarningClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.7f)),
                            modifier = Modifier.height(48.dp).testTag("home_quick_sms_start")
                        ) {
                            Text("Start task", color = VolcanoGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Trust Strip: Rating / Fast Arrival / Safe & Reliable
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, BorderViolet.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TrustBadgeItem(
                    icon = Icons.Filled.Star,
                    label = "Rating",
                    subtitle = "Top Rated",
                    accent = VolcanoGold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .align(Alignment.CenterVertically)
                        .background(BorderViolet.copy(alpha = 0.55f))
                )
                TrustBadgeItem(
                    icon = Icons.Filled.Bolt,
                    label = "Fast Arrival",
                    subtitle = "Nagad Payout",
                    accent = VolcanoPurpleBright,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .align(Alignment.CenterVertically)
                        .background(BorderViolet.copy(alpha = 0.55f))
                )
                TrustBadgeItem(
                    icon = Icons.Filled.VerifiedUser,
                    label = "Safe & Reliable",
                    subtitle = "Verified",
                    accent = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section Heading: TAKA volcano Tasks
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TAKA volcano Tasks",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VolcanoGoldContainer,
                    border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VolcanoGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Featured WhatsApp Task Card — ৳200 per approved task + Get Started
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(SurfaceElevated, VolcanoPurpleContainer.copy(alpha = 0.72f))
                        )
                    )
                    .border(1.dp, WhatsAppGreen.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WhatsAppGreen.copy(alpha = 0.16f))
                                .border(1.dp, WhatsAppGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Chat,
                                contentDescription = "WhatsApp Task",
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WhatsApp Task",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Task Reward: ${formatTaka(whatsappTaskReward)} per approved task",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = VolcanoGold
                            )
                        }
                        StatusPill(whatsappStatus)
                    }

                    Text(
                        text = "Submit your authorized WhatsApp connection request for admin review. Track your official linking status privately inside your account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Button(
                        onClick = onWhatsAppClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VolcanoPurple,
                            contentColor = TextWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_whatsapp_get_started")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Get Started", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Compact secondary links keeping Task Statistics & SMS Earning accessible without clutter
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickHomeCard(
                    title = "Task Stats",
                    subtitle = "All tasks & history",
                    icon = Icons.Filled.BarChart,
                    accent = VolcanoPurpleBright,
                    onClick = onTasksClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_tile_tasks")
                )
                QuickHomeCard(
                    title = "SMS Earning",
                    subtitle = "Verified delivery logs",
                    icon = Icons.Filled.Sms,
                    accent = VolcanoGold,
                    onClick = onSmsEarningClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_tile_sms")
                )
            }
        }

        item { Spacer(modifier = Modifier.height(6.dp)) }
    }
}

@Composable
private fun TrustBadgeItem(
    icon: ImageVector,
    label: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = TextWhite,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun QuickHomeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, BorderViolet.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
