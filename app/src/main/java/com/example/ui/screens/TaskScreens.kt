package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.EarningTask
import com.example.data.SmsRecord
import com.example.data.TaskSubmission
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
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusFailedBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright

@Composable
fun TasksDashboardScreen(
    tasks: List<EarningTask>,
    submissions: List<TaskSubmission>,
    onOpenTask: (String) -> Unit,
    onOpenSubmission: (String) -> Unit,
    onOpenSmsEarning: () -> Unit
) {
    val totalTasks = submissions.size
    val successfulTasks = submissions.count { it.status == "approved" }
    val pendingTasks = submissions.count { it.status == "pending" }
    val failedTasks = submissions.count { it.status == "failed" }
    val rejectedTasks = submissions.count { it.status == "rejected" }
    val totalEarnings = submissions.filter { it.status == "approved" }.sumOf { it.rewardAmount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Task Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextWhite,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onOpenSmsEarning,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Sms, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SMS Earning", color = VolcanoGold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Required Dashboard Metrics
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Total Tasks", "$totalTasks", TextWhite, Modifier.weight(1f))
                    StatTile("Successful", "$successfulTasks", StatusSuccess, Modifier.weight(1f))
                    StatTile("Pending", "$pendingTasks", StatusPending, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Failed", "$failedTasks", StatusFailed, Modifier.weight(1f))
                    StatTile("Rejected", "$rejectedTasks", StatusFailed, Modifier.weight(1f))
                    StatTile("Task Earnings", formatTaka(totalEarnings), VolcanoGold, Modifier.weight(1f))
                }
            }
        }

        item {
            Text("Available Tasks", style = MaterialTheme.typography.titleLarge, color = TextWhite)
        }

        if (tasks.isEmpty()) {
            item {
                TakaCard {
                    EmptyStateView(
                        icon = Icons.Filled.Assignment,
                        title = "No active tasks yet",
                        subtitle = "Tasks created and published by the Admin Panel will appear here in real time."
                    )
                }
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                TakaCard(
                    onClick = { onOpenTask(task.id) },
                    modifier = Modifier.testTag("task_item_${task.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, BorderViolet)
                            ) {
                                Text(
                                    text = task.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VolcanoPurpleBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(task.title, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                            Text(
                                task.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 2
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatTaka(task.rewardAmount),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VolcanoGold
                            )
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Open task", tint = TextMuted)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("My Task Submissions", style = MaterialTheme.typography.titleLarge, color = TextWhite)
        }

        if (submissions.isEmpty()) {
            item {
                TakaCard {
                    EmptyStateView(
                        icon = Icons.Filled.CheckCircle,
                        title = "No submissions yet",
                        subtitle = "Submit an active task above to track delivery verification and admin approval."
                    )
                }
            }
        } else {
            items(submissions, key = { it.id }) { sub ->
                TakaCard(onClick = { onOpenSubmission(sub.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub.taskTitle, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                            Text(
                                text = "ID: ${sub.id.take(10)} • ${formatTimestamp(sub.createdAt)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = TextMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusPill(sub.status)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (sub.status == "approved") formatTaka(sub.rewardAmount) else "৳0",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (sub.status == "approved") StatusSuccess else TextMuted
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
fun TaskDetailScreen(
    task: EarningTask?,
    userName: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmit: (EarningTask, String, String) -> Unit
) {
    var details by remember { mutableStateOf("") }
    var localErr by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "Task Details", onBack = onBack) }
    ) { padding ->
        if (task == null) {
            EmptyStateView(
                title = "Task unavailable",
                subtitle = "This task may have been deactivated or deleted.",
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TakaCard(borderColor = VolcanoGold.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = VolcanoPurpleBright)
                        Text(task.title, style = MaterialTheme.typography.headlineMedium, color = TextWhite)
                    }
                    Text(
                        text = formatTaka(task.rewardAmount),
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = VolcanoGold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(task.description, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }

            TakaCard {
                Text("Instructions", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                Spacer(modifier = Modifier.height(6.dp))
                Text(task.instructions, style = MaterialTheme.typography.bodyMedium, color = TextWhite.copy(alpha = 0.88f))
            }

            InfoNoticeBanner(
                text = "Only verified successful completions approved by Admin receive rewards. Failed or rejected submissions receive ৳0."
            )

            OutlinedTextField(
                value = details,
                onValueChange = { details = it; localErr = null },
                label = { Text("Submission Details / Proof Reference") },
                placeholder = { Text("Enter completion ID, provider delivery report ID, or verification details...") },
                minLines = 3,
                maxLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VolcanoPurpleBright,
                    unfocusedBorderColor = BorderViolet,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = ObsidianSurface,
                    unfocusedContainerColor = ObsidianSurface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_submission_details_input")
            )

            if (!localErr.isNullOrBlank()) {
                InfoNoticeBanner(localErr!!, tint = StatusFailed, background = StatusFailedBg)
            }

            Button(
                onClick = {
                    if (details.trim().length < 3) {
                        localErr = "Please enter at least 3 characters of submission details."
                    } else {
                        onSubmit(task, userName, details.trim())
                    }
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoPurple, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_task_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextWhite, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit for Verification")
                }
            }
        }
    }
}

@Composable
fun SubmissionDetailScreen(
    submission: TaskSubmission?,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "Task Record Details", onBack = onBack) }
    ) { padding ->
        if (submission == null) {
            EmptyStateView(
                title = "Record not found",
                subtitle = "This submission could not be located.",
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TakaCard(borderColor = BorderViolet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(submission.taskTitle, style = MaterialTheme.typography.titleLarge, color = TextWhite, modifier = Modifier.weight(1f))
                    StatusPill(submission.status)
                }
                Spacer(modifier = Modifier.height(12.dp))
                DetailKeyRow("Submission / Task ID", submission.id)
                DetailKeyRow("Catalog Task ID", submission.taskId)
                DetailKeyRow("User ID", submission.userId)
                DetailKeyRow("Date & Time", formatTimestamp(submission.createdAt))
                DetailKeyRow("Delivery Verified", if (submission.deliveryVerified) "Yes" else "Pending / No")
                DetailKeyRow("Admin Approval", submission.status.replaceFirstChar { it.uppercase() })
                DetailKeyRow("Reward Amount", formatTaka(submission.rewardAmount))
                if (submission.adminNote.isNotBlank()) {
                    DetailKeyRow("Admin Note", submission.adminNote)
                }
            }

            TakaCard {
                Text("Submission Details", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                Spacer(modifier = Modifier.height(6.dp))
                Text(submission.submissionDetails, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }
    }
}

@Composable
private fun DetailKeyRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = TextWhite
        )
    }
}

@Composable
fun SmsEarningScreen(
    userName: String,
    ratePerSms: Double,
    smsRecords: List<SmsRecord>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitSms: (campaign: String, recipientCount: Int, deliveredCount: Int, providerMsgId: String, consent: Boolean, onDone: () -> Unit) -> Unit
) {
    var campaign by remember { mutableStateOf("") }
    var recipients by remember { mutableStateOf("10") }
    var delivered by remember { mutableStateOf("10") }
    var msgId by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }
    var localErr by remember { mutableStateOf<String?>(null) }

    val estimatedDelivered = delivered.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val estimatedReward = estimatedDelivered * ratePerSms

    Scaffold(
        containerColor = DeepBlack,
        topBar = { TakaTopBar(title = "SMS Earning", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rate table
            item {
                TakaCard(borderColor = VolcanoGold.copy(alpha = 0.45f)) {
                    Text("Verified Delivery Rate", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Text(
                        text = "${formatTaka(ratePerSms)} / eligible SMS",
                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = VolcanoGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 10, 50, 100).forEach { count ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, BorderViolet),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("$count SMS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(
                                        text = formatTaka(count * ratePerSms),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = StatusSuccess
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                InfoNoticeBanner(
                    text = "Requires an authorized, consent-based messaging provider. Failed messages earn ৳0. Duplicate provider message IDs are rejected by admin review."
                )
            }

            // Submission Form
            item {
                TakaCard {
                    Text("Log Authorized SMS Batch", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                    Spacer(modifier = Modifier.height(10.dp))

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VolcanoPurpleBright,
                        unfocusedBorderColor = BorderViolet,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = DeepBlack,
                        unfocusedContainerColor = DeepBlack
                    )

                    OutlinedTextField(
                        value = campaign,
                        onValueChange = { campaign = it; localErr = null },
                        label = { Text("Campaign / Task Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("sms_campaign_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = recipients,
                            onValueChange = { recipients = it.filter(Char::isDigit).take(5); localErr = null },
                            label = { Text("Sent Count") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = delivered,
                            onValueChange = { delivered = it.filter(Char::isDigit).take(5); localErr = null },
                            label = { Text("Delivered") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = msgId,
                        onValueChange = { msgId = it; localErr = null },
                        label = { Text("Authorized Provider Message / Batch ID") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("sms_provider_id_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Potential reward if verified: ${formatTaka(estimatedReward)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = VolcanoGold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = consent,
                            onCheckedChange = { consent = it; localErr = null },
                            colors = CheckboxDefaults.colors(checkedColor = VolcanoPurple)
                        )
                        Text(
                            text = "I confirm all recipients opted in to receive consent-based messages.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    if (!localErr.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        InfoNoticeBanner(localErr!!, tint = StatusFailed, background = StatusFailedBg)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val rCount = recipients.toIntOrNull() ?: 0
                            val dCount = delivered.toIntOrNull() ?: 0
                            when {
                                campaign.trim().length < 2 -> localErr = "Enter a valid campaign name."
                                rCount < 1 -> localErr = "Sent count must be at least 1."
                                dCount > rCount -> localErr = "Delivered count cannot exceed sent count."
                                msgId.trim().length < 2 -> localErr = "Enter the provider message/batch ID."
                                !consent -> localErr = "Confirm recipient consent before submitting."
                                else -> onSubmitSms(campaign.trim(), rCount, dCount, msgId.trim(), true) {
                                    campaign = ""
                                    msgId = ""
                                    consent = false
                                }
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_sms_button")
                    ) {
                        Text("Submit SMS Log for Approval", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Text("My SMS Delivery Records", style = MaterialTheme.typography.titleLarge, color = TextWhite)
            }

            if (smsRecords.isEmpty()) {
                item {
                    TakaCard {
                        EmptyStateView(
                            icon = Icons.Filled.Sms,
                            title = "No SMS logs yet",
                            subtitle = "Submit an authorized delivery report above to track verification status."
                        )
                    }
                }
            } else {
                items(smsRecords, key = { it.id }) { rec ->
                    TakaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.campaignName, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                Text(
                                    text = "Batch: ${rec.providerMessageId} • ${rec.deliveredCount}/${rec.recipientCount} delivered",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextMuted
                                )
                                Text(
                                    text = formatTimestamp(rec.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                StatusPill(rec.status)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatTaka(rec.rewardAmount),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (rec.status == "approved") StatusSuccess else TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
