package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

tailrec fun Context?.findActivityForAuth(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivityForAuth()
    else -> null
}

/**
 * Converts a user-entered mobile number into E.164 format.
 * Supports Bangladesh local format (01XXXXXXXXX -> +8801XXXXXXXXX)
 * as well as international numbers starting with '+'.
 */
fun normalizePhoneToE164(raw: String, defaultCountryCode: String = "+880"): String? {
    val trimmed = raw.trim().replace(" ", "").replace("-", "")
    if (trimmed.isEmpty()) return null

    if (trimmed.startsWith("+")) {
        val digits = trimmed.drop(1).filter(Char::isDigit)
        return if (digits.length in 10..15) "+$digits" else null
    }

    val digits = trimmed.filter(Char::isDigit)
    if (digits.isEmpty()) return null

    // Bangladesh standard local 11-digit format starting with 01
    if (digits.length == 11 && digits.startsWith("01")) {
        return "$defaultCountryCode${digits.drop(1)}"
    }
    // Bangladesh 10-digit format without leading 0
    if (digits.length == 10 && digits.startsWith("1")) {
        return "$defaultCountryCode$digits"
    }
    // Already includes BD country code 880
    if (digits.length == 13 && digits.startsWith("880")) {
        return "+$digits"
    }
    // Fallback generic international digits
    return if (digits.length in 10..15) "+$digits" else null
}

/**
 * Normalized digits-only key used in phone_registry.
 */
fun phoneRegistryKey(raw: String): String {
    val e164 = normalizePhoneToE164(raw)
    return (e164 ?: raw).filter(Char::isDigit)
}

/**
 * Candidate keys checked for duplicate mobile detection, including
 * legacy local Bangladesh format (01XXXXXXXXX) to protect existing records.
 */
fun candidatePhoneRegistryKeys(raw: String): List<String> {
    val keys = linkedSetOf<String>()
    val e164Digits = phoneRegistryKey(raw)
    if (e164Digits.length in 7..20) keys.add(e164Digits)

    val rawDigits = raw.filter(Char::isDigit)
    if (rawDigits.length in 7..20) keys.add(rawDigits)

    if (e164Digits.startsWith("880") && e164Digits.length == 13) {
        keys.add("0" + e164Digits.drop(3))
    }
    return keys.toList()
}

fun phonesMatch(first: String, second: String): Boolean {
    val d1 = phoneRegistryKey(first)
    val d2 = phoneRegistryKey(second)
    if (d1.length < 10 || d2.length < 10) return false
    return d1 == d2 || d1.takeLast(10) == d2.takeLast(10)
}

fun sendSmsOtp(
    context: Context,
    rawPhone: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken, e164Phone: String) -> Unit,
    onAutoVerified: (credential: PhoneAuthCredential, e164Phone: String) -> Unit,
    onError: (String) -> Unit
) {
    val e164 = normalizePhoneToE164(rawPhone)
    if (e164 == null) {
        onError("Enter a valid active mobile number (e.g. 017XXXXXXXX or +88017XXXXXXXX).")
        return
    }
    val activity = context.findActivityForAuth()
    if (activity == null) {
        onError("Unable to start SMS OTP verification without an active screen.")
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            onAutoVerified(credential, e164)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e("PhoneAuth", "SMS OTP verification failed", e)
            onError(friendlyPhoneAuthError(e))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId, token, e164)
        }
    }

    val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
        .setPhoneNumber(e164)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)

    if (resendToken != null) {
        builder.setForceResendingToken(resendToken)
    }

    try {
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    } catch (e: Exception) {
        Log.e("PhoneAuth", "Failed to start verifyPhoneNumber", e)
        onError(friendlyPhoneAuthError(e))
    }
}

fun verifyOtpAndSignIn(
    scope: CoroutineScope,
    verificationId: String,
    otpCode: String,
    onSuccess: (uid: String, phoneNumber: String) -> Unit,
    onError: (String) -> Unit
) {
    val cleanCode = otpCode.filter(Char::isDigit)
    if (cleanCode.length != 6) {
        onError("Enter the 6-digit SMS OTP code sent to your mobile number.")
        return
    }
    val credential = PhoneAuthProvider.getCredential(verificationId, cleanCode)
    signInWithPhoneCredential(scope, credential, onSuccess, onError)
}

fun signInWithPhoneCredential(
    scope: CoroutineScope,
    credential: PhoneAuthCredential,
    onSuccess: (uid: String, phoneNumber: String) -> Unit,
    onError: (String) -> Unit
) {
    scope.launch {
        try {
            val result = Firebase.auth.signInWithCredential(credential).await()
            val user = result.user
            if (user != null) {
                onSuccess(user.uid, user.phoneNumber.orEmpty())
            } else {
                onError("SMS verification completed, but no session was created. Please try again.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("PhoneAuth", "OTP credential sign-in failed", e)
            onError(friendlyPhoneAuthError(e))
        }
    }
}

fun performPhoneSignOut(
    scope: CoroutineScope,
    onComplete: () -> Unit
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                Firebase.auth.signOut()
            } finally {
                onComplete()
            }
        }
    }
}

private fun friendlyPhoneAuthError(e: Exception): String {
    if (e is FirebaseAuthInvalidCredentialsException) {
        return "Invalid mobile number or incorrect OTP code. Please check and try again."
    }
    if (e is FirebaseTooManyRequestsException) {
        return "Too many SMS OTP requests from this device/number. Please wait a while and try again."
    }
    if (e is FirebaseAuthException) {
        return when (e.errorCode) {
            "ERROR_OPERATION_NOT_ALLOWED" ->
                "SMS OTP login is not enabled yet in Firebase Console. Enable Authentication -> Sign-in method -> Phone for project gen-lang-client-0829585878 (or use Google Sign-In instead)."
            "ERROR_INVALID_PHONE_NUMBER" ->
                "Invalid phone number format. Use 017XXXXXXXX or +88017XXXXXXXX."
            "ERROR_INVALID_VERIFICATION_CODE" ->
                "Incorrect 6-digit OTP code. Please check the SMS and try again."
            "ERROR_SESSION_EXPIRED" ->
                "OTP code has expired. Tap Resend OTP to get a new code."
            "ERROR_APP_NOT_AUTHORIZED", "ERROR_MISSING_CLIENT_IDENTIFIER" ->
                "App signature (SHA-1/SHA-256) is not authorized in Firebase Console for SMS OTP."
            "ERROR_BILLING_NOT_ENABLED" ->
                "Firebase SMS OTP requires enabling billing (Blaze plan) or adding test phone numbers in Firebase Console. You can also register with Google (Gmail)."
            else -> e.localizedMessage ?: "SMS OTP verification failed. Please try again."
        }
    }
    val msg = e.localizedMessage.orEmpty()
    return when {
        msg.contains("BILLING_NOT_ENABLED", ignoreCase = true) ->
            "Firebase SMS OTP requires enabling billing (Blaze plan) or adding test phone numbers in Firebase Console. You can also register with Google (Gmail)."
        msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ->
            "SMS OTP login is not enabled yet in Firebase Console (Authentication -> Sign-in method -> Phone). You can also register with Google (Gmail)."
        else -> msg.ifBlank { "SMS OTP verification failed. Please try again." }
    }
}
