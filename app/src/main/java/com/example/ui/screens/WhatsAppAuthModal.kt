package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.HotPink
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextMuted
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay

private val AuthTeal = Color(0xFF149E9C)
private val AuthTilePurple = Color(0xFF6B4BFF)
private val AuthCardGrey = Color(0xFFF3F6F8)
private val AuthStepBorder = Color(0xFFDDE3EA)

/**
 * Opens Android's WhatsApp / WhatsApp Business picker safely (matching the reference video)
 * without crashing if neither app is installed.
 */
fun launchWhatsAppChooser(context: Context, pairingCode: String) {
    val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
    val pm = context.packageManager
    val installedIntents = packages.mapNotNull { pkg ->
        pm.getLaunchIntentForPackage(pkg)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    if (installedIntents.isNotEmpty()) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, pairingCode)
        }
        val targets = packages.mapNotNull { pkg ->
            val candidate = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, pairingCode)
                setPackage(pkg)
            }
            if (candidate.resolveActivity(pm) != null) candidate else null
        }
        try {
            when {
                targets.size == 1 -> context.startActivity(targets.first().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                targets.size > 1 -> {
                    val chooser = Intent.createChooser(targets.first(), "Open with").apply {
                        putExtra(Intent.EXTRA_INITIAL_INTENTS, targets.drop(1).toTypedArray())
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(chooser)
                }
                else -> context.startActivity(installedIntents.first())
            }
        } catch (_: Exception) {
            runCatching { context.startActivity(shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }
}

/**
 * 3-step Authorization Code Modal modeled directly on the user's reference video.
 * Step 1: Copy Auth Code -> Step 2: Detecting Auth -> Step 3: Authorized (auto-credited on Accept & Pay).
 * Displays ONLY real admin-submitted pairing codes (never fabricated).
 */
@Composable
fun WhatsAppAuthCodeModal(
    pairingCode: String,
    whatsappNumber: String,
    codeCopied: Boolean,
    isAuthorized: Boolean,
    adminNote: String,
    onCopyCode: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val chars = pairingCode.uppercase().filter { it.isLetterOrDigit() }.toList()
    var showCopiedToast by remember { mutableStateOf(false) }

    val step1Done = codeCopied || isAuthorized
    val step2Done = isAuthorized
    val activeStep = when {
        isAuthorized -> 3
        codeCopied -> 2
        else -> 1
    }

    LaunchedEffect(showCopiedToast) {
        if (showCopiedToast) {
            delay(1350L)
            showCopiedToast = false
        }
    }

    val handleCopyAndOpen = {
        onCopyCode()
        showCopiedToast = true
        launchWhatsAppChooser(context, pairingCode)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_auth_code_modal")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Close row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = whatsappNumber.ifBlank { "WhatsApp Link" },
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = AuthTeal
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }

                    // 3-Step progress header (matching reference video frames 00:09 -> 00:11)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        AuthStepNode(
                            number = "1",
                            label = "Copy Auth Code",
                            active = activeStep == 1,
                            done = step1Done,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 15.dp)
                                .width(22.dp)
                                .height(2.dp)
                                .background(if (step1Done) AuthTeal else AuthStepBorder)
                        )
                        AuthStepNode(
                            number = "2",
                            label = "Detecting Auth",
                            active = activeStep == 2,
                            done = step2Done,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 15.dp)
                                .width(22.dp)
                                .height(2.dp)
                                .background(if (step2Done) StatusSuccess else AuthStepBorder)
                        )
                        AuthStepNode(
                            number = "3",
                            label = "Authorized",
                            active = false,
                            done = isAuthorized,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Rounded soft-green Lock / Check Badge (matching frame 00:09)
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE7F7EC)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAuthorized) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = Color(0xFF1E7E34),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isAuthorized) "WhatsApp Authorized!" else "Your Authorization Code",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        color = if (isAuthorized) StatusSuccess else NavyText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAuthorized) {
                            "Connected successfully! Your reward has been credited to your balance."
                        } else {
                            "Copy the 8-digit auth code below to WhatsApp 'Linked Devices' to complete authorization"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Vibrant Purple Character Tiles [5][K][P][N][D][1][6][9]
                    if (chars.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = handleCopyAndOpen)
                                .testTag("whatsapp_auth_code_tiles"),
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            chars.forEach { ch ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f, fill = chars.size >= 6)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AuthTilePurple),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Teal Copy Auth Code Button (or green Done button once Authorized)
                    Button(
                        onClick = { if (isAuthorized) onDismiss() else handleCopyAndOpen() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAuthorized) StatusSuccess else AuthTeal,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("whatsapp_modal_copy_auth_code")
                    ) {
                        Icon(
                            imageVector = when {
                                isAuthorized -> Icons.Filled.CheckCircle
                                codeCopied -> Icons.Filled.Check
                                else -> Icons.Filled.ContentCopy
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isAuthorized -> "Authorized • Reward Credited"
                                codeCopied -> "Copy Again & Open WhatsApp"
                                else -> "Copy Auth Code"
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Light grey Steps card with teal numbered badges (matching frame 00:09)
                    Surface(
                        color = AuthCardGrey,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Steps:",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyText
                            )
                            TutorialStepRow("1", "Open WhatsApp → Settings → Linked Devices")
                            TutorialStepRow("2", "Select 'Link Device with Phone Number'")
                            TutorialStepRow("3", "Enter the 8-digit auth code above to complete binding")
                        }
                    }

                    if (adminNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Admin Note: $adminNote",
                            style = MaterialTheme.typography.bodySmall,
                            color = HotPink,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "System auto-updates every 4 seconds. Once verified & connected, your reward is credited automatically.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Crisp dark centered "✓ Copied" toast pill (matching video frame 00:11)
            AnimatedVisibility(
                visible = showCopiedToast,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xD92B2B2B)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Copied",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/**
 * Centered clean "Waiting" modal card modeled on frames 00:05-00:08 of the reference video.
 */
@Composable
fun WhatsAppWaitingModal(
    whatsappNumber: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .testTag("whatsapp_waiting_modal")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WaitingConnectionIndicator()
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Waiting",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = NavyText
                )
                if (whatsappNumber.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = whatsappNumber,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(onClick = onDismiss) {
                    Text("Hide", color = AuthTeal, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WaitingConnectionIndicator() {
    val transition = rememberInfiniteTransition(label = "wa_dots")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "wa_dot_phase"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.PhoneAndroid,
            contentDescription = null,
            tint = WhatsAppGreen,
            modifier = Modifier.size(28.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { idx ->
                val active = ((pulse * 3f).toInt() % 3) == idx
                Box(
                    modifier = Modifier
                        .size(if (active) 7.dp else 5.dp)
                        .clip(CircleShape)
                        .background(if (active) Color(0xFF1F2937) else Color(0xFFD1D5DB))
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.Cloud,
            contentDescription = null,
            tint = WhatsAppGreen,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun AuthStepNode(
    number: String,
    label: String,
    active: Boolean,
    done: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    when {
                        done -> AuthTeal
                        else -> Color(0xFFF3F4F6)
                    }
                )
                .border(
                    width = if (active) 0.dp else 1.dp,
                    color = if (done) AuthTeal else AuthStepBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                done -> Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                active -> CircularProgressIndicator(
                    color = AuthTeal,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(28.dp)
                )
                else -> Text(
                    text = number,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = if (done || active) NavyText else TextMuted,
            fontWeight = if (done || active) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun TutorialStepRow(stepNumber: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(AuthTeal),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = NavyText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun WhatsAppWaitingCard(
    whatsappNumber: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AuthStepBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WaitingConnectionIndicator()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Waiting for Admin code…",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = NavyText
                )
                Text(
                    text = whatsappNumber,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun WhatsAppTutorialDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        titleContentColor = NavyText,
        title = { Text("How to Link WhatsApp", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TutorialStepRow("1", "Enter your active WhatsApp mobile number and tap Start task.")
                TutorialStepRow("2", "Wait a moment — your real pairing code appears automatically.")
                TutorialStepRow("3", "Tap Copy Auth Code on the pop-up window (opens WhatsApp).")
                TutorialStepRow("4", "Open WhatsApp → Settings → Linked Devices → Link a Device.")
                TutorialStepRow("5", "Choose 'Link with phone number', enter your number, and paste the 8-digit code.")
                TutorialStepRow("6", "Once verified & connected, your reward is credited automatically!")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = AuthTeal, fontWeight = FontWeight.Bold)
            }
        }
    )
}
