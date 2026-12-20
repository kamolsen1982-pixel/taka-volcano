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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
    isBusy: Boolean,
    onUpdateRequest: (WhatsAppConnectionRequest, status: String, note: String) -> Unit,
    onSendUserNotice: (userId: String, userName: String, title: String, message: String) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("All") }
    var targetRequest by remember { mutableStateOf<WhatsAppConnectionRequest?>(null) }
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
                text = "Admin Task Box: Every WhatsApp number submitted by users lands directly here in real time. Tap Copy to grab the number, Notify to send a repeating top-bar message to that user, or tap a card to Approve/Reject. Pairing codes are never fabricated."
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
                    if (req.admin_note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Note: ${req.admin_note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VolcanoPurpleBright
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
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
        var adminNote by remember(req.id) { mutableStateOf(req.admin_note) }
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
                        text = "Approving moves status to 'Waiting for Connection'. Genuine pairing codes are delivered privately by your official WhatsApp linking backend — never by admin.",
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
                        onUpdateRequest(req, "waiting_for_connection", adminNote)
                        targetRequest = null
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                ) { Text("Approve (Waiting)") }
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
