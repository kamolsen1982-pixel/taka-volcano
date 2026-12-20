package com.example.auth

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val SALT_BYTES = 16
    private const val HASH_BITS = 256
    const val DEFAULT_ITERATIONS = 120_000

    data class HashedPassword(
        val hashBase64: String,
        val saltBase64: String,
        val iterations: Int
    )

    fun hash(password: String, iterations: Int = DEFAULT_ITERATIONS): HashedPassword {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val derived = derive(password.toCharArray(), salt, iterations)
        return HashedPassword(
            hashBase64 = Base64.encodeToString(derived, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
            iterations = iterations
        )
    }

    fun verify(
        password: String,
        expectedHashBase64: String,
        saltBase64: String,
        iterations: Int
    ): Boolean {
        if (password.isEmpty() || expectedHashBase64.isBlank() || saltBase64.isBlank() || iterations < 10_000) {
            return false
        }
        return try {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            val actual = derive(password.toCharArray(), salt, iterations)
            MessageDigest.isEqual(expected, actual)
        } catch (_: Exception) {
            false
        }
    }

    private fun derive(passwordChars: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(passwordChars, salt, iterations, HASH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            passwordChars.fill('\u0000')
        }
    }
}
