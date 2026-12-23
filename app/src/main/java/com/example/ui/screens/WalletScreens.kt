package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransactionRecord
import com.example.data.Wallet
import com.example.data.WithdrawalRequest
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.TakaTopBar
import com.example.ui.components.formatTaka
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BabyPink
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.HeaderPinkGradient
import com.example.ui.theme.HotPink
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LightPink
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseText
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusFailedBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextMuted
import com.example.ui.theme.VolcanoPurpleBright
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale

private fun formatWalletBdt(amount: Double): String {
    val fmt = if (amount % 1.0 == 0.0) DecimalFormat("#,##0") else DecimalFormat("#,##0.##")
    return "${fmt.format(amount)} BDT"
}

@Composable
fun WalletScreen(
    wallet: Wallet?,
    transactions: List<TransactionRecord>,
    onWithdrawClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BabyPink),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("My Wallet", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = RoseText)
        }
        item {
            TakaCard(borderColor = BorderViolet) {
                Text("Available Balance", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Text(
                    text = formatWalletBdt(wallet?.mainBalance ?: 0.0),
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = HotPink
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onWithdrawClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HotPink, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("wallet_withdraw_button")
                ) {
                    Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Withdraw via Nagad Only", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Welcome Bonus", formatTaka(wallet?.welcomeBonus ?: 0.0), HotPink, Modifier.weight(1f))
                    StatTile("SMS Earnings", formatTaka(wallet?.smsEarnings ?: 0.0), StatusSuccess, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Task Earnings", formatTaka(wallet?.taskEarnings ?: 0.0), VolcanoPurpleBright, Modifier.weight(1f))
                    StatTile("Referral Earnings", formatTaka(wallet?.referralEarnings ?: 0.0), StatusSuccess, Modifier.weight(1f))
                }
            }
        }
        item {
            Text("Transaction Records", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = RoseText)
        }
        if (transactions.isEmpty()) {
            item {
                TakaCard {
                    EmptyStateView(
                        icon = Icons.Filled.ReceiptLong,
                        title = "No transactions recorded",
                        subtitle = "Your welcome bonus, rewards, and payouts appear here permanently."
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                TransactionRowCard(tx)
            }
        }
    }
}

@Composable
fun WithdrawScreen(
    userName: String,
    referralCode: String,
    wallet: Wallet?,
    todayEarnings: Double,
    minWithdrawal: Double,
    withdrawals: List<WithdrawalRequest>,
    transactions: List<TransactionRecord>,
    isBusy: Boolean,
    onBack: (() -> Unit)? = null,
    onSubmitWithdrawal: (method: String, accountNumber: String, amount: Double, onDone: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var accountNumber by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var localErr by remember { mutableStateOf<String?>(null) }

    val available = wallet?.mainBalance ?: 0.0
    val launchShare = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, com.example.util.ReferralLinks.shareMessage(referralCode))
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share TAKA volcano"))
    }

    val body: @Composable (PaddingValues) -> Unit = { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(BabyPink)
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Curved Hot-Pink Header + Floating 3-Icon Quick Action Bar (matches Screenshot 2 middle)
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                            .background(Brush.horizontalGradient(HeaderPinkGradient))
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 30.dp, y = (-26).dp)
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.14f))
                        )
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, start = 16.dp, end = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "My Wallet",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = formatWalletBdt(available),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("withdraw_available_balance")
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Today's Income ${formatWalletBdt(todayEarnings)}",
                                color = PureWhite.copy(alpha = 0.92f),
                                fontSize = 14.sp,
                                modifier = Modifier.testTag("withdraw_today_income")
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    onClick = { scope.launch { listState.animateScrollToItem(3) } },
                                    shape = RoundedCornerShape(14.dp),
                                    color = PureWhite.copy(alpha = 0.24f),
                                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("withdraw_hero_action")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Filled.Savings, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Withdrawal", color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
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
                                        .testTag("withdraw_share_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share", color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 3-Icon Quick Action Card (Withdrawal | Withdraw account | Transaction Records)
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
                                    .padding(vertical = 16.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Top
                            ) {
                                WalletQuickIcon(
                                    icon = Icons.Filled.Payments,
                                    label = "Withdrawal",
                                    bg = Color(0xFFDCFCE7),
                                    tint = Color(0xFF16A34A),
                                    badge = null,
                                    onClick = { scope.launch { listState.animateScrollToItem(3) } },
                                    modifier = Modifier.weight(1f)
                                )
                                WalletQuickIcon(
                                    icon = Icons.Filled.CreditCard,
                                    label = "Withdraw\naccount",
                                    bg = Color(0xFFEDE9FE),
                                    tint = Color(0xFF7C3AED),
                                    badge = withdrawals.size.toString(),
                                    onClick = { scope.launch { listState.animateScrollToItem(3) } },
                                    modifier = Modifier.weight(1f)
                                )
                                WalletQuickIcon(
                                    icon = Icons.Filled.BarChart,
                                    label = "Transaction\nRecords",
                                    bg = Color(0xFFE0F2FE),
                                    tint = Color(0xFF0284C7),
                                    badge = null,
                                    onClick = { scope.launch { listState.animateScrollToItem(1) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Recent Data (matches Screenshot 2 middle)
            item {
                Text(
                    text = "Recent Data",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
                    color = RoseText,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (transactions.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        TakaCard(borderColor = LightPink) {
                            EmptyStateView(
                                icon = Icons.Filled.ReceiptLong,
                                title = "No transactions yet",
                                subtitle = "Your ৳80 welcome bonus, rewards, and payouts appear here."
                            )
                        }
                    }
                }
            } else {
                items(transactions, key = { "tx_${it.id}" }) { tx ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        TransactionRowCard(tx)
                    }
                }
            }

            // Nagad-Only Withdrawal Form
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TakaCard(containerColor = PureWhite, borderColor = BorderViolet) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Nagad Withdrawal",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoseText
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NagadOrange.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, NagadOrange)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NagadOrange, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "NAGAD ONLY",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NagadOrange
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Minimum withdrawal: ${formatTaka(minWithdrawal)}. Enter your active 11-digit Nagad personal account number.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HotPink,
                            unfocusedBorderColor = BorderViolet,
                            focusedTextColor = RoseText,
                            unfocusedTextColor = RoseText,
                            focusedContainerColor = Color(0xFFFAF6F8),
                            unfocusedContainerColor = Color(0xFFFAF6F8)
                        )
                        OutlinedTextField(
                            value = accountNumber,
                            onValueChange = { accountNumber = it.filter(Char::isDigit).take(14); localErr = null },
                            label = { Text("Withdraw Account (Nagad Number)") },
                            placeholder = { Text("017XXXXXXXX") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_account_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8); localErr = null },
                            label = { Text("Amount (Min ${formatTaka(minWithdrawal)})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_amount_input")
                        )

                        if (!localErr.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoNoticeBanner(localErr!!, tint = StatusFailed, background = StatusFailedBg)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val amount = amountText.toDoubleOrNull() ?: 0.0
                                when {
                                    accountNumber.length < 11 -> localErr = "Enter a valid 11-digit Nagad account number."
                                    amount < minWithdrawal -> localErr = "Minimum withdrawal is ${formatTaka(minWithdrawal)}."
                                    amount > available -> localErr = "Insufficient available balance (${formatTaka(available)})."
                                    else -> onSubmitWithdrawal("nagad", accountNumber, amount) {
                                        accountNumber = ""
                                        amountText = ""
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HotPink, contentColor = PureWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("submit_withdraw_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                            } else {
                                Text("Submit Nagad Withdrawal", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (withdrawals.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Withdrawals (${withdrawals.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoseText,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(withdrawals, key = { it.id }) { wd ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        TakaCard(borderColor = LightPink) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("NAGAD • ${wd.accountNumber}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RoseText)
                                    Text(formatTimestamp(wd.createdAt), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    if (wd.paymentReference.isNotBlank()) {
                                        Text(
                                            text = "Ref: ${wd.paymentReference}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = StatusSuccess
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatWalletBdt(wd.amount), fontWeight = FontWeight.Bold, color = HotPink)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    StatusPill(wd.status)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (onBack != null) {
        Scaffold(
            containerColor = BabyPink,
            topBar = { TakaTopBar(title = "My Wallet", onBack = onBack) },
            content = body
        )
    } else {
        body(PaddingValues(0.dp))
    }
}

@Composable
private fun WalletQuickIcon(
    icon: ImageVector,
    label: String,
    bg: Color,
    tint: Color,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 4.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badge, color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = RoseText,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TransactionRowCard(tx: TransactionRecord) {
    val isOutflow = tx.type == "withdrawal"
    val timeOnly = remember(tx.createdAt) {
        tx.createdAt?.toDate()?.let { SimpleDateFormat("HH:mm:ss", Locale.US).format(it) } ?: "Just now"
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isOutflow) StatusFailedBg else Color(0xFFF3EFF4)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isOutflow) Icons.Filled.AccountBalanceWallet else Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = if (isOutflow) StatusFailed else HotPink,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = RoseText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text(timeOnly, fontSize = 12.sp, color = TextMuted)
            }
            Text(
                text = "${if (isOutflow) "- " else "+ "}${formatWalletBdt(tx.amount)}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isOutflow) StatusFailed else HotPink
            )
        }
    }
}
