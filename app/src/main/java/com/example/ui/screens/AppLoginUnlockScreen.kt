package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.TakaBrandLogo
import com.example.ui.components.TakaCard
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright

@Composable
fun AppLoginUnlockScreen(
    profile: UserProfile,
    isBusy: Boolean,
    onLogin: (identifier: String, password: String) -> Unit,
    onResetPassword: (newPassword: String, onDone: () -> Unit) -> Unit,
    onSwitchGoogleAccount: () -> Unit
) {
    var identifier by remember(profile.mobileNumber) { mutableStateOf(profile.mobileNumber) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VolcanoPurpleBright,
        unfocusedBorderColor = BorderViolet,
        focusedTextColor = TextWhite,
        unfocusedTextColor = TextWhite,
        focusedLabelColor = VolcanoPurpleBright,
        unfocusedLabelColor = TextMuted,
        cursorColor = VolcanoGold,
        focusedContainerColor = ObsidianSurface,
        unfocusedContainerColor = ObsidianSurface
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TakaBrandLogo(size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "TAKA volcano Login",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextWhite
                )
                Text(
                    text = "Verified account: ${profile.email.ifBlank { profile.fullName }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        TakaCard(borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)) {
            Text(
                text = "Enter your registered Full Name or Mobile Number and Password to unlock your account.",
                style = MaterialTheme.typography.bodySmall,
                color = TextWhite.copy(alpha = 0.88f)
            )
        }

        OutlinedTextField(
            value = identifier,
            onValueChange = { identifier = it; localError = null },
            label = { Text("Full Name or Registered Mobile Number") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = VolcanoPurpleBright) },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_identifier_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; localError = null },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoGold) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = TextMuted
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )

        if (!localError.isNullOrBlank()) {
            InfoNoticeBanner(
                text = localError!!,
                tint = StatusFailed,
                background = Color(0xFF331115)
            )
        }

        Button(
            onClick = {
                when {
                    identifier.trim().isBlank() -> localError = "Enter your full name or mobile number."
                    password.isEmpty() -> localError = "Enter your password."
                    else -> {
                        localError = null
                        onLogin(identifier.trim(), password)
                    }
                }
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("app_login_submit_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF1A1200), strokeWidth = 2.dp)
            } else {
                Text("Login", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(
                onClick = { showForgotDialog = true },
                modifier = Modifier.testTag("unlock_forgot_password_button")
            ) {
                Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = VolcanoPurpleBright, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Forgot Password?", color = VolcanoPurpleBright)
            }
        }

        OutlinedButton(
            onClick = onSwitchGoogleAccount,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderViolet),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Switch Google Account", color = TextMuted)
        }
    }

    if (showForgotDialog) {
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Reset Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your Google session (${profile.email.ifBlank { "verified" }}) confirms your ownership. Set a new password below (stored securely using salted PBKDF2 hashing).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it; dialogError = null },
                        label = { Text("New Password (6+ chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it; dialogError = null },
                        label = { Text("Confirm New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                    if (!dialogError.isNullOrBlank()) {
                        Text(dialogError!!, style = MaterialTheme.typography.bodySmall, color = StatusFailed)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            newPass.length < 6 -> dialogError = "Password must be at least 6 characters."
                            newPass != confirmPass -> dialogError = "Passwords do not match."
                            else -> onResetPassword(newPass) { showForgotDialog = false }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = VolcanoPurple)
                ) { Text("Reset Password") }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}
