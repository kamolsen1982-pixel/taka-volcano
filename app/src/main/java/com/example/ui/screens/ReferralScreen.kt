package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ReferralRecord
import com.example.data.ReferralReward
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.formatTaka
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright
import com.example.ui.theme.VolcanoPurpleContainer

@Composable
fun ReferralScreen(
    profile: UserProfile?,
    referrals: List<ReferralRecord>,
    referralRewards: List<ReferralReward>,
    referralBonusAmount: Double,
    lifetimeShareEnabled: Boolean,
    onMessage: (String) -> Unit,
    onInstallAppClick: () -> Unit
) {
    val context = LocalContext.current
    val myCode = profile?.referralCode.orEmpty().ifBlank { "PENDING" }
    val referralLink = com.example.util.ReferralLinks.appDeepLink(myCode)

    val totalReferrals = referrals.size
    val eligibleReferrals = referrals.count { it.bonusCredited || it.status == "eligible" }
    val pendingReferrals = referrals.count { it.status == "pending" && !it.bonusCredited }
    val totalPromotionIncome = if (referralRewards.isNotEmpty()) {
        referralRewards.filter { it.status == "credited" }.sumOf { it.bonusAmount }
    } else {
        referrals.filter { it.bonusCredited }.sumOf { it.bonusAmount }
    }

    val nextMilestoneTarget = when {
        eligibleReferrals < 5 -> 5
        eligibleReferrals < 10 -> 10
        eligibleReferrals < 25 -> 25
        else -> 50
    }
    val progressFraction = (eligibleReferrals.toFloat() / nextMilestoneTarget.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Team",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
        }

        // Hero Banner: Total Promotion Income & Max Referral Reward
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, VolcanoGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_referral_network_1797738032837),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(DeepBlack.copy(alpha = 0.78f), VolcanoPurpleContainer.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VolcanoGold
                    ) {
                        Text(
                            text = "MAXIMUM REFERRAL REWARD: ${formatTaka(referralBonusAmount)} / FRIEND",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1A1200),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Total Promotion Income",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Text(
                        text = formatTaka(totalPromotionIncome),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = VolcanoGold,
                        modifier = Modifier.testTag("team_total_promotion_income")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "When a referred friend registers, completes eligible activities, and successfully receives their first approved withdrawal, you automatically earn ${formatTaka(referralBonusAmount)}. Duplicate rewards are prevented.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Referral Progress Bar
        item {
            TakaCard(containerColor = ObsidianSurface, borderColor = BorderViolet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Referral Progress",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextWhite
                    )
                    Text(
                        text = "$eligibleReferrals / $nextMilestoneTarget eligible",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = VolcanoGold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = VolcanoGold,
                    trackColor = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("team_referral_progress")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Total Team", "$totalReferrals", VolcanoPurpleBright, Modifier.weight(1f))
                    StatTile("Qualified", "$eligibleReferrals", StatusSuccess, Modifier.weight(1f))
                    StatTile("Pending", "$pendingReferrals", StatusPending, Modifier.weight(1f))
                }
            }
        }

        // Reward Milestones Section
        item {
            Text(
                text = "Reward Milestones",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MilestoneRowCard(
                    icon = Icons.Filled.CardGiftcard,
                    title = "Friend Send Reward",
                    subtitle = "Friend registers using your link & receives their ৳100 welcome bonus",
                    badge = "STEP 1",
                    accent = VolcanoPurpleBright
                )
                MilestoneRowCard(
                    icon = Icons.Filled.Payments,
                    title = "Friend Withdrawal Reward",
                    subtitle = "Friend completes eligible tasks & receives first paid Nagad withdrawal",
                    badge = formatTaka(referralBonusAmount),
                    accent = VolcanoGold
                )
                if (lifetimeShareEnabled) {
                    MilestoneRowCard(
                        icon = Icons.Filled.AllInclusive,
                        title = "Lifetime Share",
                        subtitle = "Enabled by Admin — earn ongoing promotional share rewards from eligible team activity",
                        badge = "ACTIVE",
                        accent = StatusSuccess
                    )
                }
            }
        }

        // Invite Friends and Earn Money
        item {
            TakaCard(containerColor = ObsidianSurface, borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)) {
                Text(
                    text = "Invite Friends and Earn Money",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your Unique Referral ID", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = myCode,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = VolcanoGold,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("TAKA volcano Referral Code", myCode))
                            onMessage("Referral code copied: $myCode")
                        },
                        enabled = myCode != "PENDING",
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VolcanoGold,
                            contentColor = Color(0xFF1A1200)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("copy_referral_code_button")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy referral code", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Code", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Unique Referral Link", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderViolet),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = referralLink,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = TextWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("TAKA volcano Referral Link", referralLink))
                            onMessage("Referral link copied!")
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VolcanoPurpleBright),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("copy_referral_link_button")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp), tint = VolcanoPurpleBright)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Link", color = TextWhite)
                    }
                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    com.example.util.ReferralLinks.shareMessage(myCode)
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Referral Link"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VolcanoPurple, contentColor = TextWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_referral_link_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Link")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onInstallAppClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("DOWNLOAD APP (Official APK)", color = VolcanoGold)
                }
            }
        }

        // Team History
        item {
            Text(
                text = "My Team (${referrals.size})",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
        }

        if (referrals.isEmpty()) {
            item {
                TakaCard {
                    EmptyStateView(
                        icon = Icons.Filled.Group,
                        title = "No team members yet",
                        subtitle = "Share your unique link above. Self-referrals and duplicate accounts are blocked automatically."
                    )
                }
            }
        } else {
            items(referrals, key = { it.id.ifBlank { it.referredUid } }) { ref ->
                TakaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ref.referredName.ifBlank { "Referred User" },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextWhite
                            )
                            Text(
                                text = "Code: ${ref.referralCode} • ${formatTimestamp(ref.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusPill(if (ref.bonusCredited) "eligible" else ref.status)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (ref.bonusCredited) formatTaka(ref.bonusAmount) else "৳0 (pending 1st wd)",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (ref.bonusCredited) StatusSuccess else TextMuted
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun MilestoneRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    accent: Color
) {
    TakaCard(containerColor = ObsidianSurface, borderColor = accent.copy(alpha = 0.4f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = TextWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
