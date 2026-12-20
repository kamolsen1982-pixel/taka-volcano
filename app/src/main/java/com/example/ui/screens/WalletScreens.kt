package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurpleBright
import com.example.ui.theme.VolcanoPurpleContainer
import kotlinx.coroutines.launch

@Composable
fun WalletScreen(
    wallet: Wallet?,
    transactions: List<TransactionRecord>,
    onWithdrawClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("My Wallet", style = MaterialTheme.typography.headlineMedium, color = TextWhite)
        }
        item {
            TakaCard(borderColor = VolcanoGold.copy(alpha = 0.45f)) {
                Text("Available Balance", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Text(
                    text = formatTaka(wallet?.mainBalance ?: 0.0),
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = VolcanoGold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onWithdrawClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NagadOrange, contentColor = Color(0xFF1A0D00)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("wallet_withdraw_button")
                ) {
                    Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Withdraw via Nagad Only", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Welcome Bonus", formatTaka(wallet?.welcomeBonus ?: 0.0), VolcanoGold, Modifier.weight(1f))
                    StatTile("SMS Earnings", formatTaka(wallet?.smsEarnings ?: 0.0), StatusSuccess, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Task Earnings", formatTaka(wallet?.taskEarnings ?: 0.0), VolcanoPurpleBright, Modifier.weight(1f))
                    StatTile("Referral Earnings", formatTaka(wallet?.referralEarnings ?: 0.0), StatusSuccess, Modifier.weight(1f))
                }
                StatTile("Total Withdrawn", formatTaka(wallet?.totalWithdrawn ?: 0.0), TextWhite, Modifier.fillMaxWidth())
            }
        }
        item {
            Text("Transaction Records", style = MaterialTheme.typography.titleLarge, color = TextWhite)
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
        item { Spacer(modifier = Modifier.height(12.dp)) }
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
    val shareLink = "https://takavolcano.app/register?ref=${referralCode.ifBlank { "TAKA" }}"

    val body: @Composable (PaddingValues) -> Unit = { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (onBack == null) {
                item {
                    Text(
                        text = "My Wallet",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextWhite
                    )
                }
            }

            // Hero Card: Available Balance, Today's Income, Withdrawal & Share buttons
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(listOf(VolcanoPurpleContainer, ObsidianSurface))
                        )
                        .border(1.dp, VolcanoGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Available Balance", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                                Text(
                                    text = formatTaka(available),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = VolcanoGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("withdraw_available_balance")
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Today's Income", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                                Text(
                                    text = formatTaka(todayEarnings),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = StatusSuccess,
                                    modifier = Modifier.testTag("withdraw_today_income")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { scope.launch { listState.animateScrollToItem(if (onBack == null) 2 else 1) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoGold,
                                    contentColor = Color(0xFF1A1200)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("withdraw_hero_action")
                            ) {
                                Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Withdrawal", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join TAKA volcano and get a ৳100 welcome bonus! $shareLink"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share TAKA volcano"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, VolcanoPurpleBright),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("withdraw_share_button")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = VolcanoPurpleBright)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share", color = TextWhite)
                            }
                        }
                    }
                }
            }

            // Nagad-Only Withdrawal Form
            item {
                TakaCard(containerColor = ObsidianSurface, borderColor = NagadOrange.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Nagad Withdrawal",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NagadOrange.copy(alpha = 0.2f),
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
                        focusedBorderColor = NagadOrange,
                        unfocusedBorderColor = BorderViolet,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = DeepBlack,
                        unfocusedContainerColor = DeepBlack
                    )
                    OutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it.filter(Char::isDigit).take(14); localErr = null },
                        label = { Text("Withdraw Account (Nagad Number)") },
                        placeholder = { Text("017XXXXXXXX") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = fieldColors,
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdraw_amount_input")
                    )

                    if (!localErr.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoNoticeBanner(localErr!!, tint = StatusFailed, background = Color(0xFF331115))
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
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NagadOrange,
                            contentColor = Color(0xFF1A0D00)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_withdraw_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF1A0D00), strokeWidth = 2.dp)
                        } else {
                            Text("Submit Nagad Withdrawal", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                InfoNoticeBanner(
                    text = "All withdrawals are reviewed and processed manually by Admin before marked Paid. Once your first withdrawal is paid, your referrer automatically receives ৳50."
                )
            }

            // Recent Withdrawals
            item {
                Text(
                    text = "Recent Withdrawals (${withdrawals.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite
                )
            }

            if (withdrawals.isEmpty()) {
                item {
                    TakaCard {
                        EmptyStateView(
                            icon = Icons.Filled.AccountBalanceWallet,
                            title = "No withdrawals yet",
                            subtitle = "Submit a Nagad payout request once your balance reaches ${formatTaka(minWithdrawal)}."
                        )
                    }
                }
            } else {
                items(withdrawals, key = { it.id }) { wd ->
                    TakaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NAGAD • ${wd.accountNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextWhite
                                )
                                Text(
                                    text = formatTimestamp(wd.createdAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                                if (wd.paymentReference.isNotBlank()) {
                                    Text(
                                        text = "Ref: ${wd.paymentReference}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = StatusSuccess
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatTaka(wd.amount),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = VolcanoGold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusPill(wd.status)
                            }
                        }
                    }
                }
            }

            // Transaction Records (shows ৳100 welcome bonus, task rewards, referral bonuses, paid withdrawals)
            item {
                Text(
                    text = "Transaction Records (${transactions.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite
                )
            }

            if (transactions.isEmpty()) {
                item {
                    TakaCard {
                        EmptyStateView(
                            icon = Icons.Filled.ReceiptLong,
                            title = "No transactions recorded",
                            subtitle = "Your ৳100 welcome bonus, task rewards, and Nagad payouts appear here permanently."
                        )
                    }
                }
            } else {
                items(transactions, key = { "tx_${it.id}" }) { tx ->
                    TransactionRowCard(tx)
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (onBack != null) {
        Scaffold(
            containerColor = DeepBlack,
            topBar = { TakaTopBar(title = "Withdraw (Nagad)", onBack = onBack) },
            content = body
        )
    } else {
        body(PaddingValues(0.dp))
    }
}

@Composable
private fun TransactionRowCard(tx: TransactionRecord) {
    val isOutflow = tx.type == "withdrawal"
    TakaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                Text(
                    text = "TX: ${tx.id.take(12)} • ${tx.type.replace('_', ' ').uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = TextMuted
                )
                Text(
                    text = formatTimestamp(tx.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isOutflow) "-" else "+"}${formatTaka(tx.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isOutflow) StatusFailed else StatusSuccess
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusPill(tx.status)
            }
        }
    }
}
