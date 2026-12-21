package com.example.util

/**
 * Shared referral link & invite message builders.
 * Uses the real custom-scheme deep link handled by MainActivity (auto-opens Register with code pre-filled)
 * alongside the live GitHub Release APK download URL so friends without the app can install it immediately.
 */
object ReferralLinks {
    const val APK_DOWNLOAD_URL =
        "https://github.com/kamolsen1982-pixel/taka-volcano/releases/download/latest-apk/TAKA-volcano.apk"

    fun appDeepLink(referralCode: String): String {
        val clean = referralCode.trim().uppercase().filter { it.isLetterOrDigit() }.ifBlank { "TAKA" }
        return "takavolcano://register?ref=$clean"
    }

    fun shareMessage(referralCode: String): String {
        val clean = referralCode.trim().uppercase().filter { it.isLetterOrDigit() }.ifBlank { "TAKA" }
        return buildString {
            appendLine("Join TAKA volcano and get a ৳100 welcome bonus!")
            appendLine("Referral Code: $clean")
            appendLine("Open Registration (if app installed): ${appDeepLink(clean)}")
            append("Download App (APK): $APK_DOWNLOAD_URL")
        }
    }
}
