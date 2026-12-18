package ru.bemz.waybill.util

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Хеширование паролей по той же схеме, что и в десктопном приложении:
 * PBKDF2 (HMAC-SHA1), 120 000 итераций, соль 16 байт, ключ 32 байта.
 */
object PasswordHasher {
    const val ITERATIONS = 120_000
    const val MIN_LENGTH = 10
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16

    private fun encoder(bytes: ByteArray): String = java.util.Base64.getEncoder().encodeToString(bytes)
    private fun decoder(text: String): ByteArray = java.util.Base64.getDecoder().decode(text)

    fun newSalt(): String = encoder(ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) })

    fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), decoder(salt), ITERATIONS, KEY_BITS)
        try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
            return encoder(bytes)
        } finally {
            spec.clearPassword()
        }
    }

    /** Сравнение за постоянное время, как Equal() в десктопной версии. */
    fun verify(password: String, salt: String, expected: String): Boolean {
        if (password.isEmpty()) return false
        return MessageDigest.isEqual(decoder(hash(password, salt)), decoder(expected))
    }
}
