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
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sms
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.auth.sendSmsOtp
import com.example.auth.signInWithPhoneCredential
import com.example.auth.verifyOtpAndSignIn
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
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay

@Composable
fun AppLoginUnlockScreen(
    profile: UserProfile,
    isBusy: Boolean,
    onLogin: (mobileNumber: String, password: String) -> Unit,
    onResetPassword: (newPassword: String, onDone: () -> Unit) -> Unit,
    onSwitchAccount: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mobileNumber by remember(profile.mobileNumber) { mutableStateOf(profile.mobileNumber) }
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
                    text = "Registered mobile: ${profile.mobileNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = VolcanoGold
                )
            }
        }

        TakaCard(borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)) {
            Text(
                text = "Enter your registered Mobile Number and Password to log in to your account.",
                style = MaterialTheme.typography.bodySmall,
                color = TextWhite.copy(alpha = 0.88f)
            )
        }

        OutlinedTextField(
            value = mobileNumber,
            onValueChange = { input ->
                mobileNumber = input.filter { it.isDigit() || it == '+' }.take(15)
                localError = null
            },
            label = { Text("Mobile Number") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = VolcanoGold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_mobile_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; localError = null },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoPurpleBright) },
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
                    mobileNumber.filter(Char::isDigit).length < 10 ->
                        localError = "Enter your valid registered mobile number."
                    password.isEmpty() ->
                        localError = "Enter your password."
                    else -> {
                        localError = null
                        onLogin(mobileNumber.trim(), password)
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
            onClick = onSwitchAccount,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderViolet),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("create_or_switch_account_button")
        ) {
            Text("Create New Account / Different Number", color = TextMuted)
        }
    }

    if (showForgotDialog) {
        var otpSent by remember { mutableStateOf(false) }
        var otpLoading by remember { mutableStateOf(false) }
        var verificationId by remember { mutableStateOf("") }
        var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
        var otpCode by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var dialogError by remember { mutableStateOf<String?>(null) }
        var secondsLeft by remember { mutableIntStateOf(0) }

        LaunchedEffect(secondsLeft) {
            if (secondsLeft > 0) {
                delay(1000L)
                secondsLeft -= 1
            }
        }

        fun requestOtp(useToken: Boolean) {
            otpLoading = true
            dialogError = null
            sendSmsOtp(
                context = context,
                rawPhone = profile.mobileNumber,
                resendToken = if (useToken) resendToken else null,
                onCodeSent = { vId, token, _ ->
                    otpLoading = false
                    verificationId = vId
                    resendToken = token
                    otpSent = true
                    secondsLeft = 60
                },
                onAutoVerified = { cred, _ ->
                    signInWithPhoneCredential(
                        scope = scope,
                        credential = cred,
                        onSuccess = { _, _ ->
                            otpLoading = false
                            otpSent = true
                        },
                        onError = { err ->
                            otpLoading = false
                            dialogError = err
                        }
                    )
                },
                onError = { err ->
                    otpLoading = false
                    dialogError = err
                }
            )
        }

        AlertDialog(
            onDismissRequest = { if (!otpLoading) showForgotDialog = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Reset Password (SMS OTP)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Verify ${profile.mobileNumber} via real SMS OTP before setting a new app password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    if (!otpSent) {
                        Button(
                            onClick = { requestOtp(useToken = false) },
                            enabled = !otpLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            if (otpLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFF1A1200), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Send SMS OTP", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { otpCode = it.filter(Char::isDigit).take(6); dialogError = null },
                            label = { Text("6-Digit OTP Code") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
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
                        TextButton(
                            onClick = { requestOtp(useToken = true) },
                            enabled = !otpLoading && secondsLeft == 0
                        ) {
                            Text(
                                if (secondsLeft > 0) "Resend OTP in ${secondsLeft}s" else "Resend OTP",
                                color = if (secondsLeft == 0) VolcanoGold else TextMuted
                            )
                        }
                    }
                    if (!dialogError.isNullOrBlank()) {
                        Text(dialogError!!, style = MaterialTheme.typography.bodySmall, color = StatusFailed)
                    }
                }
            },
            confirmButton = {
                if (otpSent) {
                    Button(
                        onClick = {
                            when {
                                otpCode.length != 6 -> dialogError = "Enter the 6-digit SMS OTP code."
                                newPass.length < 6 -> dialogError = "Password must be at least 6 characters."
                                newPass != confirmPass -> dialogError = "Passwords do not match."
                                else -> {
                                    otpLoading = true
                                    verifyOtpAndSignIn(
                                        scope = scope,
                                        verificationId = verificationId,
                                        otpCode = otpCode,
                                        onSuccess = { _, _ ->
                                            otpLoading = false
                                            onResetPassword(newPass) { showForgotDialog = false }
                                        },
                                        onError = { err ->
                                            otpLoading = false
                                            dialogError = err
                                        }
                                    )
                                }
                            }
                        },
                        enabled = !isBusy && !otpLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = VolcanoPurple)
                    ) { Text("Verify & Reset") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }, enabled = !otpLoading) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}
