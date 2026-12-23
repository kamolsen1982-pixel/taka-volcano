package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ReferralRecord
import com.example.data.ReferralReward
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.formatTaka
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BabyPink
import com.example.ui.theme.HeaderPinkGradient
import com.example.ui.theme.HotPink
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LightPink
import com.example.ui.theme.NavyText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseText
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextMuted
import java.text.DecimalFormat

private fun formatTeamBdt(amount: Double): String = "${DecimalFormat("#,##0.0").format(amount)} BDT"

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
    val totalPromotionIncome = if (referralRewards.isNotEmpty()) {
        referralRewards.filter { it.status == "credited" }.sumOf { it.bonusAmount }
    } else {
        referrals.filter { it.bonusCredited }.sumOf { it.bonusAmount }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BabyPink),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Curved Hot-Pink Header: Total promotion income (matches Screenshot 2 left)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.horizontalGradient(HeaderPinkGradient))
                    .padding(vertical = 26.dp, horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-30).dp)
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.16f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-30).dp, y = 30.dp)
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.14f))
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Total promotion income",
                        color = PureWhite.copy(alpha = 0.92f),
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = formatTeamBdt(totalPromotionIncome),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = PureWhite,
                        modifier = Modifier.testTag("team_total_promotion_income")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PureWhite.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                            Text(
                                text = "Max per friend ${formatTeamBdt(referralBonusAmount)}",
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Reward Milestones Card (vertical numbered steps matching Screenshot 2 left)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Reward Milestones",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                            color = RoseText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Max per friend ${formatTeamBdt(referralBonusAmount)}",
                            fontSize = 12.sp,
                            color = HotPink,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    MilestoneStepRow(
                        badgeText = "1",
                        badgeColor = StatusSuccess,
                        title = "Friend Send Reward",
                        subtitle = "Friend registers with your link & receives ৳80 welcome bonus",
                        amount = formatTeamBdt(0.0),
                        current = totalReferrals,
                        total = totalReferrals.coerceAtLeast(1),
                        countLabel = "$totalReferrals/$totalReferrals",
                        showConnector = true
                    )

                    MilestoneStepRow(
                        badgeText = "2",
                        badgeColor = Color(0xFF7C3AED),
                        title = "Friend Withdrawal Reward",
                        subtitle = "Friend's first approved Nagad withdrawal completed",
                        amount = formatTeamBdt(referralBonusAmount),
                        current = eligibleReferrals,
                        total = totalReferrals.coerceAtLeast(1),
                        countLabel = "$eligibleReferrals/$totalReferrals",
                        showConnector = lifetimeShareEnabled
                    )

                    if (lifetimeShareEnabled) {
                        MilestoneStepRow(
                            badgeText = "∞",
                            badgeColor = Color(0xFF14B8A6),
                            title = "Lifetime Share",
                            subtitle = "Enabled by Admin — earn ongoing promotional share rewards",
                            amount = "ACTIVE",
                            current = 1,
                            total = 1,
                            countLabel = "ON",
                            showConnector = false
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Max earn per friend", fontSize = 13.sp, color = TextMuted)
                        Text(
                            text = formatTeamBdt(referralBonusAmount),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = HotPink
                        )
                    }
                }
            }
        }

        // Invite friends and earn money Card (matching Screenshot 2 left bottom)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Invite friends and earn money",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                        color = RoseText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Code: $myCode",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = HotPink
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Link Box + Bright Hot-Pink Copy Icon Button
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF6F1F5),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = referralLink,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = RoseText,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("TAKA volcano Referral Link", referralLink))
                                    onMessage("Referral link copied!")
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = HotPink,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("copy_referral_link_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Link", tint = PureWhite, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("TAKA volcano Referral Code", myCode))
                                onMessage("Referral code copied: $myCode")
                            },
                            enabled = myCode != "PENDING",
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HotPink),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_referral_code_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = HotPink, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Code", color = HotPink, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, com.example.util.ReferralLinks.shareMessage(myCode))
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Referral Link"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HotPink, contentColor = PureWhite),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_referral_link_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Link", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Real Referral Team List
        item {
            Text(
                text = "My Team (${referrals.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = RoseText,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (referrals.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TakaCard(borderColor = LightPink) {
                        EmptyStateView(
                            icon = Icons.Filled.Group,
                            title = "No team members yet",
                            subtitle = "Share your referral link or code above to grow your team."
                        )
                    }
                }
            }
        } else {
            items(referrals, key = { it.referredUid }) { ref ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TakaCard(borderColor = LightPink) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ref.referredName.ifBlank { "Member" },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoseText
                                )
                                Text(
                                    text = formatTimestamp(ref.createdAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (ref.bonusCredited) formatTaka(ref.bonusAmount) else "Pending",
                                    fontWeight = FontWeight.Bold,
                                    color = if (ref.bonusCredited) StatusSuccess else HotPink
                                )
                                StatusPill(ref.status)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneStepRow(
    badgeText: String,
    badgeColor: Color,
    title: String,
    subtitle: String,
    amount: String,
    current: Int,
    total: Int,
    countLabel: String,
    showConnector: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                if (badgeText == "∞") {
                    Icon(Icons.Filled.AllInclusive, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                } else {
                    Text(badgeText, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp)
                        .background(Color(0xFFE5DDE8))
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = NavyText)
                Text(amount, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HotPink)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (current.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                color = badgeColor,
                trackColor = Color(0xFFEEE8EE),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            Text(
                text = countLabel,
                fontSize = 11.sp,
                color = TextMuted,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 2.dp)
            )
        }
    }
}
