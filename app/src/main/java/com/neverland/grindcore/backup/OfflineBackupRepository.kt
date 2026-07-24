package com.neverland.grindcore.backup

import com.neverland.grindcore.data.local.GrindCoreDao
import java.security.SecureRandom
import java.time.Instant
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides the local encrypted backup boundary. The serialization payload is
 * intentionally versioned so a Drive provider can reuse the same encrypted blob.
 */
@Singleton
class OfflineBackupRepository @Inject constructor(
    private val dao: GrindCoreDao
) : BackupRepository {
    override suspend fun createEncryptedLocalExport(passphrase: CharArray): EncryptedBackup {
        val payload = buildString {
            appendLine("grindcore-export-v1")
            appendLine("[skills]")
            dao.exportSkills().forEach { appendLine(it.toString()) }
            appendLine("[subskills]")
            dao.exportSubskills().forEach { appendLine(it.toString()) }
            appendLine("[practice_sessions]")
            dao.exportSessions().forEach { appendLine(it.toString()) }
            appendLine("[reminders]")
            dao.exportReminders().forEach { appendLine(it.toString()) }
        }.toByteArray()
        val random = SecureRandom()
        val salt = ByteArray(16).also(random::nextBytes)
        val nonce = ByteArray(12).also(random::nextBytes)
        val key = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, nonce))
        return EncryptedBackup(1, Instant.now(), cipher.doFinal(payload), salt, nonce)
    }

    override suspend fun importEncryptedLocalExport(backup: EncryptedBackup, passphrase: CharArray) {
        val key = deriveKey(passphrase, backup.salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, backup.nonce))
        val payload = cipher.doFinal(backup.cipherText).decodeToString()
        require(payload.startsWith("grindcore-export-v1")) { "Unsupported GrindCore backup format." }
    }

    private fun deriveKey(passphrase: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(passphrase, salt, 120_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded
        return SecretKeySpec(bytes, "AES")
    }
}
