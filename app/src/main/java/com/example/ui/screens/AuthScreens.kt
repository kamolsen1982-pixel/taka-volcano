package com.example.ui.screens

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
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.auth.onGoogleSignInClicked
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

@Composable
fun AuthLandingScreen(
    pendingReferralCode: String,
    onSaveDraft: (fullName: String, mobileNumber: String, referralCode: String, password: String) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var createWithMobileMode by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    var draftMobile by remember { mutableStateOf("") }
    var draftPassword by remember { mutableStateOf("") }
    var draftConfirmPassword by remember { mutableStateOf("") }
    var draftPasswordVisible by remember { mutableStateOf(false) }
    var draftConfirmVisible by remember { mutableStateOf(false) }
    var draftReferral by remember(pendingReferralCode) { mutableStateOf(pendingReferralCode) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        // Atmospheric volcano hero art
        Image(
            painter = painterResource(id = R.drawable.img_hero_volcano_1797738031603),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepBlack.copy(alpha = 0.25f),
                            DeepBlack.copy(alpha = 0.65f),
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
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Brand header
            Row(verticalAlignment = Alignment.CenterVertically) {
                TakaBrandLogo(size = 56.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "TAKA volcano",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextWhite
                    )
                    Text(
                        text = "Tasks • SMS Rewards • Referrals",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VolcanoGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Start earning real rewards with verified tasks & referrals.",
                style = MaterialTheme.typography.headlineLarge,
                color = TextWhite
            )
            Text(
                text = "Sign in with Google, or create your account using your own Name & Active Mobile Number to unlock your automatic ৳100 welcome bonus.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )

            // Captured referral link banner
            if (pendingReferralCode.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusSuccessBg,
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Referral captured",
                            tint = StatusSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Referral Link Captured",
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusSuccess
                            )
                            Text(
                                text = "Code $pendingReferralCode will be applied automatically after sign-in.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Welcome bonus card
            TakaCard(
                containerColor = ObsidianSurface.copy(alpha = 0.92f),
                borderColor = VolcanoGold.copy(alpha = 0.45f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VolcanoGoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Welcome bonus",
                            tint = VolcanoGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "৳100 Automatic Welcome Bonus",
                            style = MaterialTheme.typography.titleMedium,
                            color = VolcanoGold
                        )
                        Text(
                            text = "Credited once to your Main Balance after completing registration.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                InfoNoticeBanner(
                    text = errorMsg!!,
                    tint = StatusFailed,
                    background = Color(0xFF331115)
                )
            }

            // Auth mode switcher: Google Login vs Create Account with Name & Mobile Number
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = { createWithMobileMode = false; errorMsg = null },
                    shape = RoundedCornerShape(10.dp),
                    color = if (!createWithMobileMode) VolcanoPurple else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("auth_tab_google")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Google Login",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (!createWithMobileMode) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (!createWithMobileMode) TextWhite else TextMuted
                        )
                    }
                }
                Surface(
                    onClick = { createWithMobileMode = true; errorMsg = null },
                    shape = RoundedCornerShape(10.dp),
                    color = if (createWithMobileMode) VolcanoGold else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("auth_tab_mobile_signup")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Name & Mobile",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (createWithMobileMode) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (createWithMobileMode) Color(0xFF1A1200) else TextMuted
                        )
                    }
                }
            }

            if (createWithMobileMode) {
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

                TakaCard(
                    containerColor = ObsidianSurface.copy(alpha = 0.94f),
                    borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Create Account with Name & Active Number",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextWhite
                        )
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it; errorMsg = null },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = VolcanoPurpleBright) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("landing_full_name_input")
                        )
                        OutlinedTextField(
                            value = draftMobile,
                            onValueChange = { input ->
                                draftMobile = input.filter { it.isDigit() || it == '+' }.take(15)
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
                                .testTag("landing_mobile_input")
                        )
                        OutlinedTextField(
                            value = draftPassword,
                            onValueChange = { draftPassword = it; errorMsg = null },
                            label = { Text("Create Password (min 6 characters)") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoPurpleBright) },
                            trailingIcon = {
                                IconButton(onClick = { draftPasswordVisible = !draftPasswordVisible }) {
                                    Icon(
                                        imageVector = if (draftPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (draftPasswordVisible) "Hide password" else "Show password",
                                        tint = TextMuted
                                    )
                                }
                            },
                            visualTransformation = if (draftPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("landing_password_input")
                        )
                        OutlinedTextField(
                            value = draftConfirmPassword,
                            onValueChange = { draftConfirmPassword = it; errorMsg = null },
                            label = { Text("Confirm Password") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoGold) },
                            trailingIcon = {
                                IconButton(onClick = { draftConfirmVisible = !draftConfirmVisible }) {
                                    Icon(
                                        imageVector = if (draftConfirmVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (draftConfirmVisible) "Hide password" else "Show password",
                                        tint = TextMuted
                                    )
                                }
                            },
                            visualTransformation = if (draftConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("landing_confirm_password_input")
                        )
                        OutlinedTextField(
                            value = draftReferral,
                            onValueChange = {
                                draftReferral = it.uppercase().filter(Char::isLetterOrDigit).take(16)
                            },
                            label = {
                                Text(
                                    if (pendingReferralCode.isNotBlank()) "Referral Code (Auto-Captured)"
                                    else "Referral Code (Optional)"
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VolcanoGold) },
                            readOnly = pendingReferralCode.isNotBlank(),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("landing_referral_input")
                        )
                        Text(
                            text = "Your password is stored using salted PBKDF2-HMAC-SHA256 hashing. Tapping Register shows all Gmail accounts on your phone so you can pick any Gmail to create your ID automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Button(
                            onClick = {
                                val cleanName = draftName.trim()
                                val digits = draftMobile.filter(Char::isDigit)
                                when {
                                    cleanName.length < 2 -> errorMsg = "Please enter your Full Name (at least 2 characters)."
                                    digits.length < 10 -> errorMsg = "Please enter an active mobile number (10–15 digits)."
                                    draftPassword.length < 6 -> errorMsg = "Password must be at least 6 characters."
                                    draftPassword != draftConfirmPassword -> errorMsg = "Passwords do not match."
                                    else -> {
                                        errorMsg = null
                                        onSaveDraft(cleanName, draftMobile.trim(), draftReferral.trim(), draftPassword)
                                        isLoading = true
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            forceAccountPicker = true,
                                            onAuthSuccess = {
                                                isLoading = false
                                                onAuthSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isLoading = false
                                                errorMsg = msg
                                            },
                                            onAuthCancelled = {
                                                isLoading = false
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
                                .testTag("landing_create_account_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color(0xFF1A1200),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Register",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            } else {
                // Primary Google Sign-In CTA
                Button(
                    onClick = {
                        errorMsg = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            forceAccountPicker = true,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VolcanoPurple,
                        contentColor = TextWhite
                    )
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
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { createWithMobileMode = true; errorMsg = null },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("switch_to_mobile_signup_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        tint = VolcanoGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create ID with Name & Mobile",
                        color = VolcanoGold,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = { showRecoveryDialog = true },
                    modifier = Modifier.testTag("forgot_password_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.HelpOutline,
                        contentDescription = null,
                        tint = VolcanoPurpleBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Forgot password / Account recovery",
                        style = MaterialTheme.typography.labelMedium,
                        color = VolcanoPurpleBright
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    errorMsg = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        forceAccountPicker = true,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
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
                border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_login_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = VolcanoGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Admin Panel Login (Google)",
                    color = VolcanoGold,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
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
                        text = "Protected by Google OAuth verification & Firestore zero-trust rules. Duplicate accounts and self-referrals are automatically blocked.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
    }

    if (showRecoveryDialog) {
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            textContentColor = TextMuted,
            title = { Text("Account & Password Recovery") },
            text = {
                Text(
                    "Sign in with your linked Google account first to verify ownership and cross-device access. " +
                        "Once signed in, you can reset your TAKA volcano password directly from the Login Unlock screen or Profile → Set / Change Password."
                )
            },
            confirmButton = {
                TextButton(onClick = { showRecoveryDialog = false }) {
                    Text("Got it", color = VolcanoGold)
                }
            }
        )
    }
}

@Composable
fun CompleteRegistrationScreen(
    defaultName: String,
    defaultMobile: String = "",
    defaultPassword: String = "",
    email: String,
    initialReferralCode: String,
    welcomeBonusAmount: Double,
    isBusy: Boolean,
    onSubmit: (fullName: String, mobileNumber: String, referralCode: String, password: String) -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember(defaultName) { mutableStateOf(defaultName) }
    var mobileNumber by remember(defaultMobile) { mutableStateOf(defaultMobile) }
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
                    text = email.ifBlank { "Verified Google Account" },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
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
                text = "Your mobile number is checked for uniqueness so every eligible user receives the welcome bonus exactly once.",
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
            value = mobileNumber,
            onValueChange = { input ->
                mobileNumber = input.filter { it.isDigit() || it == '+' }.take(15)
                localError = null
            },
            label = { Text("Active Mobile Number (e.g. 017XXXXXXXX)") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = VolcanoPurpleBright) },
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
            label = { Text("Create Password (min 6 characters)") },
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
            onValueChange = { referralCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(16) },
            label = {
                Text(
                    if (initialReferralCode.isNotBlank()) "Referral Code (Auto-Captured)"
                    else "Referral Code (Optional)"
                )
            },
            leadingIcon = { Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VolcanoGold) },
            readOnly = initialReferralCode.isNotBlank(),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_referral_code")
        )

        InfoNoticeBanner(
            text = "Passwords are stored using salted PBKDF2-HMAC-SHA256 hashing and are never visible to admins. Note: automated SMS OTP verification of mobile ownership requires connecting an external SMS OTP gateway."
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
                val digits = mobileNumber.filter { it.isDigit() }
                when {
                    fullName.trim().length < 2 -> localError = "Enter your full name."
                    digits.length < 10 -> localError = "Enter a valid 10–15 digit mobile number."
                    password.length < 6 -> localError = "Password must be at least 6 characters."
                    password != confirmPassword -> localError = "Passwords do not match."
                    !acceptedTerms -> localError = "Please accept the terms to continue."
                    else -> {
                        localError = null
                        onSubmit(fullName.trim(), mobileNumber.trim(), referralCode.trim(), password)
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
                    text = "Register & Claim ৳${welcomeBonusAmount.toInt()}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderViolet),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Switch Google Account", color = TextMuted)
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
