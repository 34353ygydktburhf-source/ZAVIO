package com.example.util

import android.util.Base64
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedAccountPacket(
    val provider: String,
    val ciphertextBase64: String,
    val saltBase64: String,
    val ivBase64: String,
    val hint: String
)

data class DecryptedAccountPacket(
    val provider: String,
    val identifier: String,
    val password: String,
    val notes: String
)

object AccountVaultCrypto {
    private const val PBKDF2_ITERATIONS = 15_000
    private const val KEY_BITS = 256
    private const val GCM_TAG_BITS = 128

    fun generateUnlockCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = SecureRandom()
        return buildString {
            append("GP-")
            repeat(6) {
                append(chars[rnd.nextInt(chars.length)])
            }
        }
    }

    fun encrypt(
        provider: String,
        identifier: String,
        password: String,
        notes: String,
        unlockCode: String
    ): Result<EncryptedAccountPacket> {
        return try {
            val cleanCode = unlockCode.trim()
            require(cleanCode.isNotEmpty()) { "Unlock code cannot be empty" }
            val cleanId = identifier.trim()
            val cleanPass = password
            require(cleanId.isNotEmpty() && cleanPass.isNotEmpty()) { "Account login and password are required" }

            val rnd = SecureRandom()
            val salt = ByteArray(16).also { rnd.nextBytes(it) }
            val iv = ByteArray(12).also { rnd.nextBytes(it) }
            val key = deriveKey(cleanCode, salt)

            val payload = JSONObject().apply {
                put("provider", provider)
                put("identifier", cleanId)
                put("password", cleanPass)
                put("notes", notes.trim())
            }.toString().toByteArray(Charsets.UTF_8)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            val encrypted = cipher.doFinal(payload)

            val maskedHint = if (cleanId.length > 4) {
                "${cleanId.take(2)}***${cleanId.takeLast(2)}"
            } else {
                "***"
            }

            Result.success(
                EncryptedAccountPacket(
                    provider = provider,
                    ciphertextBase64 = Base64.encodeToString(encrypted, Base64.NO_WRAP),
                    saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
                    ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP),
                    hint = maskedHint
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun decrypt(
        provider: String,
        ciphertextBase64: String,
        saltBase64: String,
        ivBase64: String,
        unlockCode: String
    ): Result<DecryptedAccountPacket> {
        return try {
            val cleanCode = unlockCode.trim()
            require(cleanCode.isNotEmpty()) { "Enter unlock code" }
            val ciphertext = Base64.decode(ciphertextBase64, Base64.DEFAULT)
            val salt = Base64.decode(saltBase64, Base64.DEFAULT)
            val iv = Base64.decode(ivBase64, Base64.DEFAULT)

            val key = deriveKey(cleanCode, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            val plaintext = cipher.doFinal(ciphertext)
            val json = JSONObject(String(plaintext, Charsets.UTF_8))

            Result.success(
                DecryptedAccountPacket(
                    provider = json.optString("provider", provider),
                    identifier = json.optString("identifier", ""),
                    password = json.optString("password", ""),
                    notes = json.optString("notes", "")
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun deriveKey(code: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(code.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS)
        val secret = factory.generateSecret(spec).encoded
        return SecretKeySpec(secret, "AES")
    }
}
