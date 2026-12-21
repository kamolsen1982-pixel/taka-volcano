package com.example.auth

/**
 * Pure-Kotlin mobile number normalization helpers (no external auth dependency).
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

    if (digits.length == 11 && digits.startsWith("01")) {
        return "$defaultCountryCode${digits.drop(1)}"
    }
    if (digits.length == 10 && digits.startsWith("1")) {
        return "$defaultCountryCode$digits"
    }
    if (digits.length == 13 && digits.startsWith("880")) {
        return "+$digits"
    }
    return if (digits.length in 10..15) "+$digits" else null
}

fun phoneRegistryKey(raw: String): String {
    val e164 = normalizePhoneToE164(raw)
    return (e164 ?: raw).filter(Char::isDigit)
}

fun phonesMatch(first: String, second: String): Boolean {
    val d1 = phoneRegistryKey(first)
    val d2 = phoneRegistryKey(second)
    if (d1.length < 10 || d2.length < 10) return false
    return d1 == d2 || d1.takeLast(10) == d2.takeLast(10)
}
