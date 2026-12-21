package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright
import com.example.ui.theme.WhatsAppGreen

/**
 * 3-step Authorization Code Modal inspired by the user's reference video.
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
    // Individual character tiles (strip hyphens so MRZ1-EZAA renders as 8 bold tiles: M R Z 1 E Z A A)
    val chars = pairingCode.uppercase().filter { it.isLetterOrDigit() }.toList()

    val step1Done = codeCopied || isAuthorized
    val step2Done = isAuthorized
    val activeStep = when {
        isAuthorized -> 3
        codeCopied -> 2
        else -> 1
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = SurfaceElevated,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, if (isAuthorized) StatusSuccess else VolcanoPurpleBright.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("whatsapp_auth_code_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Close button row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = whatsappNumber.ifBlank { "WhatsApp Link" },
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = WhatsAppGreen
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                // 3-Step progress header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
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
                            .width(18.dp)
                            .height(2.dp)
                            .background(if (step1Done) WhatsAppGreen else BorderViolet)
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
                            .width(18.dp)
                            .height(2.dp)
                            .background(if (step2Done) StatusSuccess else BorderViolet)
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

                // Lock / Verified Icon badge
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (isAuthorized) StatusSuccess.copy(alpha = 0.16f) else WhatsAppGreen.copy(alpha = 0.14f))
                        .border(1.5.dp, if (isAuthorized) StatusSuccess else WhatsAppGreen.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAuthorized) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (isAuthorized) StatusSuccess else WhatsAppGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isAuthorized) "WhatsApp Authorized!" else "Your Authorization Code",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isAuthorized) StatusSuccess else TextWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAuthorized) {
                        "Linked successfully! Your reward has been credited to your balance."
                    } else {
                        "Copy the auth code below to WhatsApp 'Linked Devices' to complete authorization"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Individual Character Tiles: [M][4][Y][X][6][H][H][W]
                if (chars.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onCopyCode)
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
                                    .background(VolcanoPurple.copy(alpha = 0.85f))
                                    .border(1.dp, VolcanoPurpleBright, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch.toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = TextWhite
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pairingCode,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = VolcanoGold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Full-width Copy Auth Code pill button
                Button(
                    onClick = onCopyCode,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAuthorized) StatusSuccess else WhatsAppGreen,
                        contentColor = Color(0xFF041D0C)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("whatsapp_modal_copy_auth_code")
                ) {
                    Icon(
                        imageVector = if (codeCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (codeCopied) "Copied! Paste in WhatsApp" else "Copy Auth Code",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Numbered 1-2-3 Steps Card
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderViolet.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Steps:",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        TutorialStepRow("1", "Open WhatsApp → Settings → Linked Devices")
                        TutorialStepRow("2", "Select 'Link Device with Phone Number'")
                        TutorialStepRow("3", "Enter the auth code above to complete binding")
                    }
                }

                if (adminNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Admin Note: $adminNote",
                        style = MaterialTheme.typography.bodySmall,
                        color = VolcanoPurpleBright,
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
                        tint = VolcanoGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Stay online until Admin taps Accept & Pay — reward credits instantly to your balance.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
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
                        done -> StatusSuccess
                        active -> VolcanoPurple
                        else -> ObsidianSurface
                    }
                )
                .border(
                    width = 1.5.dp,
                    color = when {
                        done -> StatusSuccess
                        active -> VolcanoGold
                        else -> BorderViolet
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                done -> Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color(0xFF041D0C),
                    modifier = Modifier.size(18.dp)
                )
                active -> CircularProgressIndicator(
                    color = VolcanoGold,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                else -> Text(
                    text = number,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (done || active) TextWhite else TextMuted,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun TutorialStepRow(stepNumber: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(WhatsAppGreen.copy(alpha = 0.2f))
                .border(1.dp, WhatsAppGreen.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = WhatsAppGreen
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextWhite.copy(alpha = 0.9f)
        )
    }
}

@Composable
fun WhatsAppWaitingCard(
    whatsappNumber: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "wa_wait")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "wa_spin"
    )
    Surface(
        color = DeepBlack,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(26.dp))
            Icon(
                Icons.Filled.Sync,
                contentDescription = null,
                tint = VolcanoGold,
                modifier = Modifier.size(22.dp).rotate(angle)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Waiting for Admin Authorization Code…",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = VolcanoGold
                )
                Text(
                    text = "Sent $whatsappNumber to Admin Task Box. Code modal opens automatically within 4 seconds!",
                    style = MaterialTheme.typography.labelSmall,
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
        containerColor = SurfaceElevated,
        titleContentColor = TextWhite,
        title = { Text("How to Link WhatsApp") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TutorialStepRow("1", "Enter your active WhatsApp mobile number and tap Start Task.")
                TutorialStepRow("2", "Wait a few seconds — Admin sends your real pairing code straight to this screen.")
                TutorialStepRow("3", "Tap Copy Auth Code on the pop-up window.")
                TutorialStepRow("4", "Open WhatsApp → Settings → Linked Devices → Link a Device.")
                TutorialStepRow("5", "Choose 'Link with phone number', enter your number, and paste the auth code.")
                TutorialStepRow("6", "Once Admin verifies and taps Accept & Pay, your reward is credited to your balance immediately!")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = VolcanoGold, fontWeight = FontWeight.Bold)
            }
        }
    )
}
