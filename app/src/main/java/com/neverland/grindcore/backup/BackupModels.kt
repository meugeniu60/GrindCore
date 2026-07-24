package com.neverland.grindcore.backup

import java.time.Instant

data class EncryptedBackup(
    val version: Int,
    val createdAt: Instant,
    val cipherText: ByteArray,
    val salt: ByteArray,
    val nonce: ByteArray
)

interface BackupRepository {
    suspend fun createEncryptedLocalExport(passphrase: CharArray): EncryptedBackup
    suspend fun importEncryptedLocalExport(backup: EncryptedBackup, passphrase: CharArray)
}

interface CloudBackupProvider {
    suspend fun isConfigured(): Boolean
    suspend fun upload(backup: EncryptedBackup)
    suspend fun latestBackup(): EncryptedBackup?
}

