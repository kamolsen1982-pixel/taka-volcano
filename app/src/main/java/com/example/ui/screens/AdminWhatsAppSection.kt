package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.WhatsAppConnectionRequest
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.TakaCard
import com.example.ui.components.formatTaka
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianSurface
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

private val whatsappFilters = listOf("All", "Pending", "Active", "Failed", "Rejected")

@Composable
fun AdminWhatsAppSection(
    requests: List<WhatsAppConnectionRequest>,
    whatsappTaskReward: Double,
    isBusy: Boolean,
    onUpdateRequest: (WhatsAppConnectionRequest, status: String, note: String) -> Unit,
    onSendPairingCode: (WhatsAppConnectionRequest, pairingCode: String, note: String) -> Unit,
    onSendUserNotice: (userId: String, userName: String, title: String, message: String) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("All") }
    var targetRequest by remember { mutableStateOf<WhatsAppConnectionRequest?>(null) }
    var sendCodeTarget by remember { mutableStateOf<WhatsAppConnectionRequest?>(null) }
    var notifyTarget by remember { mutableStateOf<WhatsAppConnectionRequest?>(null) }

    val filtered = remember(requests, selectedFilter) {
        when (selectedFilter) {
            "Pending" -> requests.filter {
                it.request_status in listOf("request_submitted", "pending_approval", "code_available", "waiting_for_connection")
            }
            "Active" -> requests.filter { it.request_status == "active" && it.verified_connection_status == "active" }
            "Failed" -> requests.filter { it.request_status == "failed" || it.request_status == "disabled" }
            "Rejected" -> requests.filter { it.request_status == "rejected" }
            else -> requests
        }
    }

    val pendingCount = requests.count {
        it.request_status in listOf("request_submitted", "pending_approval", "waiting_for_connection", "code_available")
    }
    val activeCount = requests.count { it.request_status == "active" }
    val failedCount = requests.count { it.request_status == "failed" || it.request_status == "disabled" }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            InfoNoticeBanner(
                text = "Admin Task Box: Every WhatsApp number submitted by users lands here in real time. Tap Copy to grab the number, tap Send Code to submit the pairing code (it appears live inside the user's WhatsApp screen!), or tap Notify to send a scrolling message."
            )
        }

        item {
            Text(
                text = "Submitted Numbers: ${requests.size} • $pendingCount Pending • $activeCount Active • $failedCount Failed",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextWhite
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                whatsappFilters.forEach { label ->
                    FilterChip(
                        selected = selectedFilter == label,
                        onClick = { selectedFilter = label },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VolcanoPurple,
                            selectedLabelColor = TextWhite,
                            containerColor = ObsidianSurface,
                            labelColor = TextMuted
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Chat,
                    title = "Task Box is empty",
                    subtitle = "When a user enters a WhatsApp number and clicks Get Code, it appears here immediately."
                )
            }
        } else {
            items(filtered, key = { it.id.ifBlank { it.request_id } }) { req ->
                val isPending = req.request_status in listOf("request_submitted", "pending_approval")
                val (sentCode, cleanNote) = remember(req.admin_note) {
                    com.example.util.WhatsAppCodeCodec.decode(req.admin_note)
                }
                TakaCard(
                    borderColor = if (isPending) VolcanoGold.copy(alpha = 0.65f) else BorderViolet.copy(alpha = 0.6f),
                    onClick = { targetRequest = req },
                    modifier = Modifier.testTag("admin_wa_request_card_${req.request_id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = req.user_name.ifBlank { "Member" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = req.whatsapp_number,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = WhatsAppGreen
                            )
                        }
                        StatusPill(req.request_status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "User ID: ${req.user_id.take(16)} • Mobile: ${req.registered_mobile}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = TextMuted
                    )
                    Text(
                        text = "Request ID: ${req.request_id.take(16)} • ${formatTimestamp(req.created_at)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VolcanoGold
                    )
                    if (sentCode.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "Sent Code: $sentCode",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VolcanoGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (cleanNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Note: $cleanNote",
                            style = MaterialTheme.typography.bodySmall,
                            color = VolcanoPurpleBright
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (req.request_status != "active") {
                        Button(
                            onClick = { onUpdateRequest(req, "active", cleanNote) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusSuccess,
                                contentColor = Color(0xFF041D0C)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_wa_accept_pay_${req.request_id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Accept & Pay ${formatTaka(whatsappTaskReward)}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    } else {
                        Surface(
                            color = StatusSuccess.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Accepted • Reward Paid",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = StatusSuccess
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Button(
                        onClick = { sendCodeTarget = req },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VolcanoPurple,
                            contentColor = TextWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_wa_send_code_${req.request_id}")
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (sentCode.isNotBlank()) "Update Code" else "Send Code",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("WhatsApp Number", req.whatsapp_number))
                                onMessage("Copied ${req.whatsapp_number}")
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_wa_copy_${req.request_id}")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy", color = WhatsAppGreen)
                        }
                        Button(
                            onClick = { notifyTarget = req },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VolcanoGold,
                                contentColor = Color(0xFF1A1200)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_wa_notify_${req.request_id}")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Notify", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    targetRequest?.let { req ->
        val decoded = remember(req.admin_note) { com.example.util.WhatsAppCodeCodec.decode(req.admin_note) }
        var adminNote by remember(req.id) { mutableStateOf(decoded.second) }
        AlertDialog(
            onDismissRequest = { targetRequest = null },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Manage Task Box Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${req.user_name} • ${req.whatsapp_number}",
                        style = MaterialTheme.typography.titleSmall,
                        color = WhatsAppGreen
                    )
                    Text(
                        text = "Request ID: ${req.request_id}\nCurrent Status: ${req.request_status}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Text(
                        text = "Use Send Code to deliver your real pairing code straight to this user's WhatsApp screen. Pairing codes are never randomly fabricated.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VolcanoGold
                    )
                    OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Admin Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = {
                                onUpdateRequest(req, "failed", adminNote)
                                targetRequest = null
                            },
                            enabled = !isBusy
                        ) { Text("Mark Failed", color = StatusPending) }
                        TextButton(
                            onClick = {
                                onUpdateRequest(req, "disabled", adminNote)
                                targetRequest = null
                            },
                            enabled = !isBusy
                        ) { Text("Disable", color = TextMuted) }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateRequest(req, "active", adminNote)
                        targetRequest = null
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess, contentColor = Color(0xFF041D0C))
                ) { Text("Accept & Pay ${formatTaka(whatsappTaskReward)}", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            onUpdateRequest(req, "rejected", adminNote)
                            targetRequest = null
                        },
                        enabled = !isBusy
                    ) { Text("Reject", color = StatusFailed) }
                    TextButton(onClick = { targetRequest = null }) {
                        Text("Close", color = TextMuted)
                    }
                }
            }
        )
    }

    sendCodeTarget?.let { req ->
        SendPairingCodeDialog(
            req = req,
            isBusy = isBusy,
            onCopyNumber = {
                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cb.setPrimaryClip(ClipData.newPlainText("WhatsApp Number", req.whatsapp_number))
                onMessage("Copied ${req.whatsapp_number}")
            },
            onDismiss = { sendCodeTarget = null },
            onSubmit = { code, note ->
                onSendPairingCode(req, code, note)
                sendCodeTarget = null
            }
        )
    }

    notifyTarget?.let { req ->
        SendDirectNoticeDialog(
            recipientName = req.user_name.ifBlank { "User" },
            recipientSub = req.whatsapp_number,
            isBusy = isBusy,
            onDismiss = { notifyTarget = null },
            onSend = { title, message ->
                onSendUserNotice(req.user_id, req.user_name, title, message)
                notifyTarget = null
            }
        )
    }
}

@Composable
fun SendPairingCodeDialog(
    req: WhatsAppConnectionRequest,
    isBusy: Boolean,
    onCopyNumber: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (code: String, note: String) -> Unit
) {
    val existing = remember(req.admin_note) { com.example.util.WhatsAppCodeCodec.decode(req.admin_note) }
    var codeInput by remember(req.request_id) { mutableStateOf(existing.first) }
    var noteInput by remember(req.request_id) { mutableStateOf(existing.second) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        titleContentColor = VolcanoGold,
        title = { Text("Send Pairing Code") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "User: ${req.user_name.ifBlank { "Member" }}\nNumber: ${req.whatsapp_number}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = WhatsAppGreen
                )
                OutlinedButton(
                    onClick = onCopyNumber,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Number", color = WhatsAppGreen)
                }
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { raw ->
                        codeInput = raw.uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(20)
                    },
                    label = { Text("Pairing Code (e.g. MRZ1-EZAA)") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("admin_pairing_code_input")
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Optional Note for User") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "When you submit, this exact code appears instantly on the user's WhatsApp Connect screen (tap-to-copy) and triggers a top-bar notification.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleaned = com.example.util.WhatsAppCodeCodec.normalizeCode(codeInput)
                    if (cleaned.length >= 3) {
                        onSubmit(cleaned, noteInput.trim())
                    }
                },
                enabled = !isBusy && com.example.util.WhatsAppCodeCodec.normalizeCode(codeInput).length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
                modifier = Modifier.testTag("admin_submit_pairing_code_button")
            ) {
                Text("Submit Code", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

@Composable
fun SendDirectNoticeDialog(
    recipientName: String,
    recipientSub: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSend: (title: String, message: String) -> Unit
) {
    var title by remember { mutableStateOf("Admin Notice") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        titleContentColor = VolcanoGold,
        title = { Text("Notify $recipientName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Recipient: $recipientSub\nThis message will scroll repeatedly across the top of this user's app until they open Notifications.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message (shown scrolling on top)") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (message.trim().length >= 2) {
                        onSend(title.trim().ifBlank { "Admin Notice" }, message.trim())
                    }
                },
                enabled = !isBusy && message.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200))
            ) {
                Text("Send Notice", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}
