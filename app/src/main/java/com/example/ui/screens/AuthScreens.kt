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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.normalizePhoneToE164
import com.example.data.TakaRepository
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
import com.example.ui.theme.VolcanoPurpleContainer
import kotlinx.coroutines.launch

private enum class AuthTab {
    LOGIN,
    REGISTER
}

@Composable
fun AuthLandingScreen(
    repository: TakaRepository,
    pendingReferralCode: String,
    onAuthCompleted: (justRegistered: Boolean, message: String?) -> Unit
) {
    val scope = rememberCoroutineScope()
    val hasAdmin by repository.observeHasAdmin().collectAsStateWithLifecycle(initialValue = true)
    val canSetupFirstAdmin = !hasAdmin

    androidx.compose.runtime.LaunchedEffect(Unit) {
        repository.refreshHasAdmin()
    }

    var selectedTab by remember { mutableStateOf(AuthTab.REGISTER) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Login fields
    var loginMobile by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }

    // Register fields (Name, Mobile Number, Password — zero OTP, zero Gmail)
    var regFullName by remember { mutableStateOf("") }
    var regMobile by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regReferralCode by remember { mutableStateOf(pendingReferralCode) }
    var claimFirstAdmin by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(pendingReferralCode) {
        if (pendingReferralCode.isNotBlank()) {
            regReferralCode = pendingReferralCode
            selectedTab = AuthTab.REGISTER
            errorMessage = null
        }
    }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_volcano_1797738031603),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.25f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepBlack.copy(alpha = 0.55f),
                            DeepBlack.copy(alpha = 0.88f),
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Brand header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TakaBrandLogo(size = 52.dp)
                    Column {
                        Text(
                            text = "TAKA volcano",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Text(
                            text = "Instant Name, Number & Password Access",
                            style = MaterialTheme.typography.bodySmall,
                            color = VolcanoGold
                        )
                    }
                }

                // Segmented Login / Register switcher
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderViolet),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AuthTabButton(
                            label = "REGISTER",
                            selected = selectedTab == AuthTab.REGISTER,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_register"),
                            onClick = {
                                selectedTab = AuthTab.REGISTER
                                errorMessage = null
                            }
                        )
                        AuthTabButton(
                            label = "LOGIN",
                            selected = selectedTab == AuthTab.LOGIN,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_login"),
                            onClick = {
                                selectedTab = AuthTab.LOGIN
                                errorMessage = null
                            }
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    InfoNoticeBanner(
                        text = errorMessage!!,
                        tint = StatusFailed,
                        background = Color(0xFF331115)
                    )
                }

                if (selectedTab == AuthTab.REGISTER) {
                    TakaCard(borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)) {
                        Text(
                            text = "Create Account",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Text(
                            text = "No Gmail or OTP required. Enter your name, mobile number, and password to enter immediately.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = regFullName,
                            onValueChange = { regFullName = it; errorMessage = null },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = VolcanoPurpleBright) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_full_name_input")
                        )

                        OutlinedTextField(
                            value = regMobile,
                            onValueChange = { input ->
                                regMobile = input.filter { it.isDigit() || it == '+' }.take(15)
                                errorMessage = null
                            },
                            label = { Text("Mobile Number (e.g. 017XXXXXXXX)") },
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = VolcanoGold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_mobile_input")
                        )

                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it; errorMessage = null },
                            label = { Text("Password (min 6 characters)") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = VolcanoPurpleBright) },
                            trailingIcon = {
                                IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                                    Icon(
                                        imageVector = if (regPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (regPasswordVisible) "Hide password" else "Show password",
                                        tint = TextMuted
                                    )
                                }
                            },
                            visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_password_input")
                        )

                        OutlinedTextField(
                            value = regReferralCode,
                            onValueChange = { regReferralCode = it.uppercase().filter(Char::isLetterOrDigit).take(16) },
                            label = { Text("Referral Code (Optional)") },
                            leadingIcon = { Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VolcanoGold) },
                            supportingText = if (pendingReferralCode.isNotBlank() && regReferralCode == pendingReferralCode) {
                                { Text("Referral code applied automatically from invite link!", color = VolcanoGold) }
                            } else null,
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_referral_input")
                        )

                        if (canSetupFirstAdmin) {
                            Surface(
                                color = VolcanoPurpleContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, VolcanoGold.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = VolcanoGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "First-time Admin Setup",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = VolcanoGold
                                        )
                                        Text(
                                            text = "Shown only once before an admin exists.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                    Switch(
                                        checked = claimFirstAdmin,
                                        onCheckedChange = { claimFirstAdmin = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color(0xFF1A1200),
                                            checkedTrackColor = VolcanoGold
                                        ),
                                        modifier = Modifier.testTag("first_admin_setup_switch")
                                    )
                                }
                            }
                        } else {
                            TextButton(
                                onClick = {
                                    selectedTab = AuthTab.LOGIN
                                    errorMessage = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("existing_admin_login_hint")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = VolcanoGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Admin / existing member? Tap LOGIN here",
                                    color = VolcanoGold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                when {
                                    regFullName.trim().length < 2 ->
                                        errorMessage = "Enter your full name (at least 2 characters)."
                                    normalizePhoneToE164(regMobile.trim()) == null ->
                                        errorMessage = "Enter a valid mobile number (e.g. 017XXXXXXXX)."
                                    regPassword.length < 6 ->
                                        errorMessage = "Password must be at least 6 characters."
                                    else -> {
                                        errorMessage = null
                                        isBusy = true
                                        scope.launch {
                                            val result = repository.registerUser(
                                                fullName = regFullName.trim(),
                                                rawMobile = regMobile.trim(),
                                                rawReferralCode = regReferralCode.trim(),
                                                password = regPassword,
                                                claimInitialAdmin = claimFirstAdmin && canSetupFirstAdmin
                                            )
                                            isBusy = false
                                            result.onSuccess {
                                                onAuthCompleted(true, "Welcome to TAKA volcano! ৳100 Welcome Bonus credited.")
                                            }.onFailure { err ->
                                                errorMessage = err.message ?: "Registration failed."
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy,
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
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color(0xFF1A1200),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "REGISTER & ENTER APP",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Already registered?", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = {
                                selectedTab = AuthTab.LOGIN
                                errorMessage = null
                            }) {
                                Text("Login here", color = VolcanoGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    TakaCard(borderColor = VolcanoPurpleBright.copy(alpha = 0.45f)) {
                        Text(
                            text = "Welcome Back",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Text(
                            text = "Log in with your registered mobile number and password.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = loginMobile,
                            onValueChange = { input ->
                                loginMobile = input.filter { it.isDigit() || it == '+' }.take(15)
                                errorMessage = null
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
                            value = loginPassword,
                            onValueChange = { loginPassword = it; errorMessage = null },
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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                when {
                                    normalizePhoneToE164(loginMobile.trim()) == null ->
                                        errorMessage = "Enter a valid mobile number."
                                    loginPassword.isEmpty() ->
                                        errorMessage = "Enter your password."
                                    else -> {
                                        errorMessage = null
                                        isBusy = true
                                        scope.launch {
                                            val result = repository.loginUser(loginMobile.trim(), loginPassword)
                                            isBusy = false
                                            result.onSuccess { user ->
                                                onAuthCompleted(false, "Welcome back, ${user.fullName}!")
                                            }.onFailure { err ->
                                                errorMessage = err.message ?: "Login failed."
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VolcanoGold,
                                contentColor = Color(0xFF1A1200)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("login_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color(0xFF1A1200),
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
                                onClick = { showForgotDialog = true },
                                modifier = Modifier.testTag("forgot_password_button")
                            ) {
                                Text("Forgot Password?", color = VolcanoPurpleBright)
                            }
                            TextButton(onClick = {
                                selectedTab = AuthTab.REGISTER
                                errorMessage = null
                            }) {
                                Text("Create Account", color = VolcanoGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextWhite,
            title = { Text("Forgot Password?") },
            text = {
                Text(
                    text = "For account security (no OTP/Gmail), please contact the TAKA volcano Admin with your registered mobile number to reset your password.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = { showForgotDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = VolcanoGold, contentColor = Color(0xFF1A1200))
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun AuthTabButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) VolcanoPurple else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) TextWhite else TextMuted
            )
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
