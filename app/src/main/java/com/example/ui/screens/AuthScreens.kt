package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.normalizePhoneToE164
import com.example.auth.onGoogleSignInClicked
import com.example.auth.sendSmsOtp
import com.example.auth.signInWithPhoneCredential
import com.example.auth.verifyOtpAndSignIn
import com.example.data.TakaRepository
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.TakaBrandLogo
import com.example.ui.components.TakaCard
import com.example.ui.theme.BorderViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.VolcanoGold
import com.example.ui.theme.VolcanoGoldContainer
import com.example.ui.theme.VolcanoPurple
import com.example.ui.theme.VolcanoPurpleBright
import com.example.ui.theme.VolcanoPurpleContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AuthScreenMode {
    CHOICE,
    GOOGLE_AUTH,
    MOBILE_REGISTER,
    MOBILE_LOGIN,
    FORGOT_PASSWORD,
    OTP_VERIFY
}

private enum class OtpPurpose {
    LOGIN,
    REGISTER,
    RESET_PASSWORD
}

@Composable
fun AuthLandingScreen(
    repository: TakaRepository,
    pendingReferralCode: String,
    onSaveRegistrationDraft: (fullName: String, mobileNumber: String, referralCode: String, password: String) -> Unit,
    onAuthCompleted: (unlockImmediately: Boolean, message: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mode by remember { mutableStateOf(AuthScreenMode.CHOICE) }
    var otpPurpose by remember { mutableStateOf(OtpPurpose.LOGIN) }

    // Login state
    var loginMobile by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }

    // Register state (strictly 5 fields requested)
    var regFullName by remember { mutableStateOf("") }
    var regMobile by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regReferral by remember(pendingReferralCode) { mutableStateOf(pendingReferralCode) }
    var regPassVisible by remember { mutableStateOf(false) }
    var regConfirmVisible by remember { mutableStateOf(false) }

    // Forgot password state
    var resetMobile by remember { mutableStateOf("") }
    var resetNewPassword by remember { mutableStateOf("") }
    var resetConfirmPassword by remember { mutableStateOf("") }
    var resetPassVisible by remember { mutableStateOf(false) }

    // SMS OTP state
    var targetE164Phone by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf("") }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var otpCode by remember { mutableStateOf("") }
    var resendSecondsLeft by remember { mutableIntStateOf(0) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var infoMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingReferralCode) {
        if (pendingReferralCode.isNotBlank()) {
            regReferral = pendingReferralCode
            mode = AuthScreenMode.MOBILE_REGISTER
        }
    }

    LaunchedEffect(resendSecondsLeft) {
        if (resendSecondsLeft > 0) {
            delay(1000L)
            resendSecondsLeft -= 1
        }
    }

    BackHandler(enabled = mode != AuthScreenMode.CHOICE) {
        errorMsg = null
        infoMsg = null
        mode = when (mode) {
            AuthScreenMode.OTP_VERIFY -> when (otpPurpose) {
                OtpPurpose.REGISTER -> AuthScreenMode.MOBILE_REGISTER
                OtpPurpose.RESET_PASSWORD -> AuthScreenMode.FORGOT_PASSWORD
                OtpPurpose.LOGIN -> AuthScreenMode.MOBILE_LOGIN
            }
            AuthScreenMode.FORGOT_PASSWORD -> AuthScreenMode.MOBILE_LOGIN
            else -> AuthScreenMode.CHOICE
        }
    }

    fun finishAfterOtpSignIn(purpose: OtpPurpose) {
        scope.launch {
            when (purpose) {
                OtpPurpose.REGISTER -> {
                    val result = repository.registerUser(
                        fullName = regFullName.trim(),
                        rawMobile = targetE164Phone.ifBlank { regMobile.trim() },
                        rawReferralCode = regReferral.trim(),
                        password = regPassword
                    )
                    isLoading = false
                    result.onSuccess {
                        onAuthCompleted(true, "Registration complete! ৳100 Welcome Bonus credited.")
                    }.onFailure { err ->
                        val msg = err.message ?: "Registration failed."
                        errorMsg = msg
                        if (msg.contains("already registered", ignoreCase = true)) {
                            Firebase.auth.signOut()
                            mode = AuthScreenMode.MOBILE_LOGIN
                            loginMobile = regMobile.trim()
                        }
                    }
                }

                OtpPurpose.LOGIN -> {
                    val hasProfile = repository.hasRegisteredProfileForCurrentUser()
                    if (!hasProfile) {
                        isLoading = false
                        Firebase.auth.signOut()
                        errorMsg = "No account found for this mobile number. Register a new account first."
                        mode = AuthScreenMode.MOBILE_LOGIN
                        return@launch
                    }
                    val verifyRes = repository.verifyPasswordForCurrentUser(loginPassword)
                    isLoading = false
                    verifyRes.onSuccess {
                        onAuthCompleted(true, "Login successful! Welcome back.")
                    }.onFailure { err ->
                        Firebase.auth.signOut()
                        errorMsg = err.message ?: "Incorrect password. Try again or tap Forgot Password."
                        mode = AuthScreenMode.MOBILE_LOGIN
                    }
                }

                OtpPurpose.RESET_PASSWORD -> {
                    val hasProfile = repository.hasRegisteredProfileForCurrentUser()
                    if (!hasProfile) {
                        isLoading = false
                        Firebase.auth.signOut()
                        errorMsg = "No registered account found for this mobile number."
                        mode = AuthScreenMode.FORGOT_PASSWORD
                        return@launch
                    }
                    val resetRes = repository.setOrResetAppPassword(resetNewPassword)
                    isLoading = false
                    resetRes.onSuccess {
                        onAuthCompleted(true, "Password reset successfully! You are now logged in.")
                    }.onFailure { err ->
                        Firebase.auth.signOut()
                        errorMsg = err.message ?: "Could not reset password. Please try again."
                    }
                }
            }
        }
    }

    fun startOtpVerification(purpose: OtpPurpose, rawPhone: String, useResendToken: Boolean = false) {
        errorMsg = null
        infoMsg = null
        val normalized = normalizePhoneToE164(rawPhone)
        if (normalized == null) {
            errorMsg = "Enter a valid active mobile number (e.g. 017XXXXXXXX)."
            return
        }
        isLoading = true
        sendSmsOtp(
            context = context,
            rawPhone = normalized,
            resendToken = if (useResendToken) resendToken else null,
            onCodeSent = { vId, token, e164 ->
                isLoading = false
                otpPurpose = purpose
                targetE164Phone = e164
                verificationId = vId
                resendToken = token
                otpCode = ""
                resendSecondsLeft = 60
                infoMsg = "6-digit SMS OTP sent to $e164."
                mode = AuthScreenMode.OTP_VERIFY
            },
            onAutoVerified = { credential: PhoneAuthCredential, e164 ->
                otpPurpose = purpose
                targetE164Phone = e164
                infoMsg = "Mobile number $e164 verified automatically."
                signInWithPhoneCredential(
                    scope = scope,
                    credential = credential,
                    onSuccess = { _, _ -> finishAfterOtpSignIn(purpose) },
                    onError = { err ->
                        isLoading = false
                        errorMsg = err
                    }
                )
            },
            onError = { err ->
                isLoading = false
                errorMsg = err
            }
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VolcanoGold,
        unfocusedBorderColor = BorderViolet,
        focusedTextColor = TextWhite,
        unfocusedTextColor = TextWhite,
        focusedLabelColor = VolcanoGold,
        unfocusedLabelColor = TextMuted,
        cursorColor = VolcanoGold,
        focusedContainerColor = ObsidianSurface,
        unfocusedContainerColor = ObsidianSurface
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_volcano_1797738031603),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepBlack.copy(alpha = 0.25f),
                            DeepBlack.copy(alpha = 0.72f),
                            DeepBlack
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                TakaBrandLogo(size = 54.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "TAKA volcano",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextWhite
                    )
                    Text(
                        text = "Mobile Number or Google Account",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VolcanoGold
                    )
                }
            }

            if (pendingReferralCode.isNotBlank() && mode == AuthScreenMode.MOBILE_REGISTER) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusSuccessBg,
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Referral captured",
                            tint = StatusSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Referral code $pendingReferralCode applied automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextWhite
                        )
                    }
                }
            }

            // Choice screen displays two completely separate registration buttons without mixing forms

            if (!infoMsg.isNullOrBlank()) {
                InfoNoticeBanner(
                    text = infoMsg!!,
                    tint = StatusSuccess,
                    background = StatusSuccessBg
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                InfoNoticeBanner(
                    text = errorMsg!!,
                    tint = StatusFailed,
                    background = Color(0xFF331115)
                )
            }

            when (mode) {
                AuthScreenMode.CHOICE -> {
                    TakaCard(
                        containerColor = ObsidianSurface.copy(alpha = 0.95f),
                        borderColor = VolcanoPurpleBright.copy(alpha = 0.5f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Choose Registration Method",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "Select how you want to create your TAKA volcano account. Each option opens its own separate page.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            Button(
                                onClick = {
                                    errorMsg = null
                                    infoMsg = null
                                    mode = AuthScreenMode.GOOGLE_AUTH
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoPurple,
                                    contentColor = TextWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("choice_google_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = VolcanoGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Register with Google",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            Button(
                                onClick = {
                                    errorMsg = null
                                    infoMsg = null
                                    mode = AuthScreenMode.MOBILE_REGISTER
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoGold,
                                    contentColor = Color(0xFF1A1200)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("choice_mobile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Phone,
                                    contentDescription = null,
                                    tint = Color(0xFF1A1200),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Register with Mobile Number",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                TextButton(
                                    onClick = {
                                        errorMsg = null
                                        infoMsg = null
                                        mode = AuthScreenMode.MOBILE_LOGIN
                                    },
                                    modifier = Modifier.testTag("choice_login_link")
                                ) {
                                    Text(
                                        text = "Already have an account? Login",
                                        color = VolcanoPurpleBright,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    TakaCard(
                        containerColor = ObsidianSurface.copy(alpha = 0.88f),
                        borderColor = VolcanoGold.copy(alpha = 0.35f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VolcanoGoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = "Welcome bonus",
                                    tint = VolcanoGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "৳100 Automatic Welcome Bonus",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = VolcanoGold
                                )
                                Text(
                                    text = "One-time bonus credited after completing registration.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                AuthScreenMode.GOOGLE_AUTH -> {
                    TakaCard(
                        containerColor = ObsidianSurface.copy(alpha = 0.95f),
                        borderColor = VolcanoPurpleBright.copy(alpha = 0.55f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Google Registration & Login",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "Use your Google (Gmail) account to register or sign in immediately. No SMS OTP is required for Google accounts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            Button(
                                onClick = {
                                    errorMsg = null
                                    infoMsg = null
                                    isLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        forceAccountPicker = true,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthCompleted(true, "Signed in with Google!")
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMsg = msg
                                        },
                                        onAuthCancelled = {
                                            isLoading = false
                                        }
                                    )
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoPurple,
                                    contentColor = TextWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = TextWhite,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Security,
                                        contentDescription = null,
                                        tint = VolcanoGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Continue with Google", fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    errorMsg = null
                                    infoMsg = null
                                    mode = AuthScreenMode.CHOICE
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderViolet),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("google_back_to_choice_button")
                            ) {
                                Text("Back to Options", color = TextMuted)
                            }
                        }
                    }
                }

                AuthScreenMode.MOBILE_REGISTER -> {
                    TakaCard(
                        containerColor = ObsidianSurface.copy(alpha = 0.95f),
                        borderColor = VolcanoGold.copy(alpha = 0.55f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Mobile Number Registration",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "No Gmail required. Connects securely to your Firebase account via SMS verification.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            OutlinedTextField(
                                value = regFullName,
                                onValueChange = { regFullName = it; errorMsg = null },
                                label = { Text("Full Name") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = VolcanoPurpleBright) },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_full_name_input")
                            )

                            OutlinedTextField(
                                value = regMobile,
                                onValueChange = { input ->
                                    regMobile = input.filter { it.isDigit() || it == '+' }.take(15)
                                    errorMsg = null
                                },
                                label = { Text("Active Mobile Number (e.g. 017XXXXXXXX)") },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = VolcanoGold) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_mobile_input")
                            )

                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it; errorMsg = null },
                                label = { Text("Create Your Own Password") },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoPurpleBright) },
                                trailingIcon = {
                                    IconButton(onClick = { regPassVisible = !regPassVisible }) {
                                        Icon(
                                            imageVector = if (regPassVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (regPassVisible) "Hide password" else "Show password",
                                            tint = TextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (regPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_password_input")
                            )

                            OutlinedTextField(
                                value = regConfirmPassword,
                                onValueChange = { regConfirmPassword = it; errorMsg = null },
                                label = { Text("Confirm Password") },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoGold) },
                                trailingIcon = {
                                    IconButton(onClick = { regConfirmVisible = !regConfirmVisible }) {
                                        Icon(
                                            imageVector = if (regConfirmVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (regConfirmVisible) "Hide password" else "Show password",
                                            tint = TextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (regConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_confirm_password_input")
                            )

                            if (pendingReferralCode.isNotBlank()) {
                                OutlinedTextField(
                                    value = regReferral,
                                    onValueChange = { },
                                    label = { Text("Referral Code (Auto-Captured)") },
                                    leadingIcon = { Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VolcanoGold) },
                                    readOnly = true,
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_referral_input")
                                )
                            }

                            Button(
                                onClick = {
                                    val cleanName = regFullName.trim()
                                    when {
                                        cleanName.length < 2 ->
                                            errorMsg = "Please enter your Full Name (at least 2 characters)."
                                        normalizePhoneToE164(regMobile) == null ->
                                            errorMsg = "Enter a valid active mobile number (e.g. 017XXXXXXXX)."
                                        regPassword.length < 6 ->
                                            errorMsg = "Password must be at least 6 characters."
                                        regPassword != regConfirmPassword ->
                                            errorMsg = "Passwords do not match."
                                        else -> {
                                            onSaveRegistrationDraft(
                                                cleanName,
                                                regMobile.trim(),
                                                regReferral.trim(),
                                                regPassword
                                            )
                                            startOtpVerification(OtpPurpose.REGISTER, regMobile)
                                        }
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoGold,
                                    contentColor = Color(0xFF1A1200)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("register_submit_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color(0xFF1A1200),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "REGISTER",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { mode = AuthScreenMode.CHOICE; errorMsg = null; infoMsg = null }) {
                                    Text("Back to Options", color = TextMuted)
                                }
                                TextButton(onClick = { mode = AuthScreenMode.MOBILE_LOGIN; errorMsg = null; infoMsg = null }) {
                                    Text("Login", color = VolcanoPurpleBright, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                AuthScreenMode.MOBILE_LOGIN -> {
                    TakaCard(
                        containerColor = ObsidianSurface.copy(alpha = 0.95f),
                        borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Login with Mobile Number",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "Enter your registered mobile number and your TAKA volcano password.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            OutlinedTextField(
                                value = loginMobile,
                                onValueChange = { input ->
                                    loginMobile = input.filter { it.isDigit() || it == '+' }.take(15)
                                    errorMsg = null
                                },
                                label = { Text("Mobile Number (e.g. 017XXXXXXXX)") },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = VolcanoGold) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_mobile_input")
                            )

                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it; errorMsg = null },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoPurpleBright) },
                                trailingIcon = {
                                    IconButton(onClick = { loginPasswordVisible = !loginPasswordVisible }) {
                                        Icon(
                                            imageVector = if (loginPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (loginPasswordVisible) "Hide password" else "Show password",
                                            tint = TextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input")
                            )

                            Button(
                                onClick = {
                                    when {
                                        normalizePhoneToE164(loginMobile) == null ->
                                            errorMsg = "Enter a valid mobile number (e.g. 017XXXXXXXX)."
                                        loginPassword.isEmpty() ->
                                            errorMsg = "Enter your app password."
                                        else -> startOtpVerification(OtpPurpose.LOGIN, loginMobile)
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoPurple,
                                    contentColor = TextWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("login_submit_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = TextWhite,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "LOGIN",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        errorMsg = null
                                        infoMsg = null
                                        mode = AuthScreenMode.CHOICE
                                    }
                                ) {
                                    Text("Back to Options", color = TextMuted)
                                }
                                TextButton(
                                    onClick = {
                                        resetMobile = loginMobile
                                        errorMsg = null
                                        infoMsg = null
                                        mode = AuthScreenMode.FORGOT_PASSWORD
                                    },
                                    modifier = Modifier.testTag("forgot_password_button")
                                ) {
                                    Text("Forgot Password?", color = VolcanoGold, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                AuthScreenMode.FORGOT_PASSWORD -> {
                    TakaCard(
                        containerColor = ObsidianSurface.copy(alpha = 0.95f),
                        borderColor = VolcanoPurpleBright.copy(alpha = 0.5f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Reset Password via SMS OTP",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "Verify your registered mobile number with a real SMS OTP to create a new password.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            OutlinedTextField(
                                value = resetMobile,
                                onValueChange = { input ->
                                    resetMobile = input.filter { it.isDigit() || it == '+' }.take(15)
                                    errorMsg = null
                                },
                                label = { Text("Registered Mobile Number") },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = VolcanoGold) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reset_mobile_input")
                            )

                            Button(
                                onClick = {
                                    if (normalizePhoneToE164(resetMobile) == null) {
                                        errorMsg = "Enter a valid registered mobile number."
                                    } else {
                                        startOtpVerification(OtpPurpose.RESET_PASSWORD, resetMobile)
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoGold,
                                    contentColor = Color(0xFF1A1200)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("send_reset_otp_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color(0xFF1A1200),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("SEND SMS OTP", fontWeight = FontWeight.Bold)
                                }
                            }

                            TextButton(
                                onClick = { mode = AuthScreenMode.MOBILE_LOGIN; errorMsg = null; infoMsg = null },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Back to Login", color = TextMuted)
                            }
                        }
                    }
                }

                AuthScreenMode.OTP_VERIFY -> {
                    TakaCard(
                        containerColor = ObsidianSurface.copy(alpha = 0.95f),
                        borderColor = VolcanoGold.copy(alpha = 0.55f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Sms, contentDescription = null, tint = VolcanoGold, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Verify SMS OTP",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextWhite
                                )
                            }

                            Text(
                                text = "Enter the 6-digit verification code sent by SMS to $targetE164Phone",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { input ->
                                    otpCode = input.filter(Char::isDigit).take(6)
                                    errorMsg = null
                                },
                                label = { Text("6-Digit OTP Code") },
                                leadingIcon = { Icon(Icons.Filled.Sms, contentDescription = null, tint = VolcanoGold) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_code_input")
                            )

                            if (otpPurpose == OtpPurpose.RESET_PASSWORD) {
                                OutlinedTextField(
                                    value = resetNewPassword,
                                    onValueChange = { resetNewPassword = it; errorMsg = null },
                                    label = { Text("New Password (min 6 characters)") },
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoPurpleBright) },
                                    trailingIcon = {
                                        IconButton(onClick = { resetPassVisible = !resetPassVisible }) {
                                            Icon(
                                                imageVector = if (resetPassVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (resetPassVisible) "Hide password" else "Show password",
                                                tint = TextMuted
                                            )
                                        }
                                    },
                                    visualTransformation = if (resetPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reset_new_password_input")
                                )

                                OutlinedTextField(
                                    value = resetConfirmPassword,
                                    onValueChange = { resetConfirmPassword = it; errorMsg = null },
                                    label = { Text("Confirm New Password") },
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoGold) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reset_confirm_password_input")
                                )
                            }

                            val buttonLabel = when (otpPurpose) {
                                OtpPurpose.REGISTER -> "VERIFY & REGISTER"
                                OtpPurpose.LOGIN -> "VERIFY & LOGIN"
                                OtpPurpose.RESET_PASSWORD -> "VERIFY & RESET PASSWORD"
                            }

                            Button(
                                onClick = {
                                    when {
                                        otpCode.length != 6 ->
                                            errorMsg = "Enter the 6-digit SMS OTP code."
                                        otpPurpose == OtpPurpose.RESET_PASSWORD && resetNewPassword.length < 6 ->
                                            errorMsg = "New password must be at least 6 characters."
                                        otpPurpose == OtpPurpose.RESET_PASSWORD && resetNewPassword != resetConfirmPassword ->
                                            errorMsg = "Passwords do not match."
                                        else -> {
                                            errorMsg = null
                                            isLoading = true
                                            verifyOtpAndSignIn(
                                                scope = scope,
                                                verificationId = verificationId,
                                                otpCode = otpCode,
                                                onSuccess = { _, _ -> finishAfterOtpSignIn(otpPurpose) },
                                                onError = { err ->
                                                    isLoading = false
                                                    errorMsg = err
                                                }
                                            )
                                        }
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VolcanoGold,
                                    contentColor = Color(0xFF1A1200)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("verify_otp_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color(0xFF1A1200),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(buttonLabel, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        errorMsg = null
                                        infoMsg = null
                                        mode = when (otpPurpose) {
                                            OtpPurpose.REGISTER -> AuthScreenMode.MOBILE_REGISTER
                                            OtpPurpose.RESET_PASSWORD -> AuthScreenMode.FORGOT_PASSWORD
                                            OtpPurpose.LOGIN -> AuthScreenMode.MOBILE_LOGIN
                                        }
                                    }
                                ) {
                                    Text("Change Number", color = TextMuted)
                                }

                                TextButton(
                                    onClick = {
                                        startOtpVerification(otpPurpose, targetE164Phone, useResendToken = true)
                                    },
                                    enabled = !isLoading && resendSecondsLeft == 0,
                                    modifier = Modifier.testTag("resend_otp_button")
                                ) {
                                    Text(
                                        text = if (resendSecondsLeft > 0) "Resend in ${resendSecondsLeft}s" else "Resend OTP",
                                        color = if (resendSecondsLeft == 0) VolcanoGold else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderViolet.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Passwords are protected with salted PBKDF2-HMAC-SHA256 hashing and are never visible to admins.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun CompleteRegistrationScreen(
    defaultName: String,
    verifiedPhone: String,
    verifiedEmail: String = "",
    defaultPassword: String = "",
    initialReferralCode: String,
    welcomeBonusAmount: Double,
    isBusy: Boolean,
    onSubmit: (fullName: String, mobileNumber: String, referralCode: String, password: String) -> Unit,
    onChangeNumber: () -> Unit
) {
    val isPhoneVerified = verifiedPhone.isNotBlank()
    var fullName by remember(defaultName) { mutableStateOf(defaultName) }
    var mobileInput by remember(verifiedPhone) { mutableStateOf(verifiedPhone) }
    var password by remember(defaultPassword) { mutableStateOf(defaultPassword) }
    var confirmPassword by remember(defaultPassword) { mutableStateOf(defaultPassword) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var referralCode by remember(initialReferralCode) { mutableStateOf(initialReferralCode) }
    var acceptedTerms by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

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
        Row(verticalAlignment = Alignment.CenterVertically) {
            TakaBrandLogo(size = 44.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Complete Registration",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextWhite
                )
                Text(
                    text = when {
                        isPhoneVerified -> "Verified mobile: $verifiedPhone"
                        verifiedEmail.isNotBlank() -> "Google account: $verifiedEmail"
                        else -> "Account verified"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusSuccess
                )
            }
        }

        TakaCard(
            containerColor = VolcanoPurpleContainer.copy(alpha = 0.55f),
            borderColor = VolcanoGold.copy(alpha = 0.4f)
        ) {
            Text(
                text = "Welcome Bonus Ready: ৳${welcomeBonusAmount.toInt()}",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = VolcanoGold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Finish creating your profile to claim your one-time welcome bonus.",
                style = MaterialTheme.typography.bodySmall,
                color = TextWhite.copy(alpha = 0.85f)
            )
        }

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it; localError = null },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = VolcanoPurpleBright) },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_full_name")
        )

        OutlinedTextField(
            value = if (isPhoneVerified) verifiedPhone else mobileInput,
            onValueChange = { input ->
                if (!isPhoneVerified) {
                    mobileInput = input.filter { it.isDigit() || it == '+' }.take(15)
                    localError = null
                }
            },
            readOnly = isPhoneVerified,
            label = { Text(if (isPhoneVerified) "Verified Active Mobile Number" else "Active Mobile Number (e.g. 017XXXXXXXX)") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = if (isPhoneVerified) StatusSuccess else VolcanoGold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_mobile_number")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; localError = null },
            label = { Text("Create Your Own Password (min 6 characters)") },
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
                .testTag("reg_password_input")
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; localError = null },
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoGold) },
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password",
                        tint = TextMuted
                    )
                }
            },
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_confirm_password_input")
        )

        OutlinedTextField(
            value = referralCode,
            onValueChange = { referralCode = it.uppercase().filter(Char::isLetterOrDigit).take(16) },
            label = { Text("Optional Referral Code") },
            leadingIcon = { Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VolcanoGold) },
            readOnly = initialReferralCode.isNotBlank(),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_referral_code")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = acceptedTerms,
                onCheckedChange = { acceptedTerms = it },
                colors = CheckboxDefaults.colors(checkedColor = VolcanoPurple)
            )
            Text(
                text = "I agree to consent-based tasks, fair referral rules, and single-account verification.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }

        if (!localError.isNullOrBlank()) {
            InfoNoticeBanner(
                text = localError!!,
                tint = StatusFailed,
                background = Color(0xFF331115)
            )
        }

        Button(
            onClick = {
                val targetPhone = if (isPhoneVerified) verifiedPhone else mobileInput.trim()
                when {
                    fullName.trim().length < 2 -> localError = "Enter your full name."
                    normalizePhoneToE164(targetPhone) == null -> localError = "Enter a valid active mobile number (e.g. 017XXXXXXXX)."
                    password.length < 6 -> localError = "Password must be at least 6 characters."
                    password != confirmPassword -> localError = "Passwords do not match."
                    !acceptedTerms -> localError = "Please accept the terms to continue."
                    else -> {
                        localError = null
                        onSubmit(fullName.trim(), targetPhone, referralCode.trim(), password)
                    }
                }
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200)),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("complete_registration_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF1A1200), strokeWidth = 2.dp)
            } else {
                Text(
                    text = "REGISTER",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        OutlinedButton(
            onClick = onChangeNumber,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderViolet),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (isPhoneVerified) "Use Different Mobile Number" else "Switch Account", color = TextMuted)
        }
    }
}

@Composable
fun WelcomeInstallPromptDialog(
    bonusAmount: Double,
    onInstallApp: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        titleContentColor = VolcanoGold,
        textContentColor = TextWhite,
        title = { Text("Welcome Bonus Credited!") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("৳${bonusAmount.toInt()} has been added to your Main Balance.")
                Text(
                    "Download the official TAKA volcano Android APK below. Installation instructions will appear right after the download starts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onInstallApp,
                colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200))
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("DOWNLOAD APP", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Start Earning", color = VolcanoPurpleBright)
            }
        }
    )
}
