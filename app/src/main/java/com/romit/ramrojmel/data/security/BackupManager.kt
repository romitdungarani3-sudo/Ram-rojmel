package com.romit.ramrojmel.data.security

import android.content.Context
import android.os.Environment
import java.io.File
import java.net.ServerSocket
import java.net.Socket
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object BackupManager {
    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, 65536, 256)
        return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
    }

    fun exportEncryptedBackup(context: Context, password: String): Result<File> = runCatching {
        val dbFile = context.getDatabasePath("ram_rojmel_encrypted.db")
        val rawBytes = dbFile.readBytes()
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(rawBytes)

        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val outFile = File(downloadsDir, "RAM_ROJMEL_${System.currentTimeMillis()}.rojmel")
        outFile.outputStream().use { out ->
            out.write(salt); out.write(iv); out.write(encrypted)
        }
        outFile
    }

    fun importEncryptedBackup(context: Context, backupFile: File, password: String): Result<Unit> = runCatching {
        val allBytes = backupFile.readBytes()
        val salt = allBytes.copyOfRange(0, 16)
        val iv = allBytes.copyOfRange(16, 28)
        val ciphertext = allBytes.copyOfRange(28, allBytes.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(128, iv))
        context.getDatabasePath("ram_rojmel_encrypted.db").writeBytes(cipher.doFinal(ciphertext))
    }

    fun startLocalWifiReceiver(context: Context, password: String, onComplete: (Boolean) -> Unit) {
        Thread {
            try {
                ServerSocket(8988).use { server ->
                    val client = server.accept()
                    val tempFile = File(context.cacheDir, "p2p_sync.rojmel")
                    tempFile.writeBytes(client.getInputStream().readBytes())
                    onComplete(importEncryptedBackup(context, tempFile, password).isSuccess)
                }
            } catch (e: Exception) { onComplete(false) }
        }.start()
    }

    fun sendLocalWifiBackup(context: Context, targetIp: String, password: String, onComplete: (Boolean) -> Unit) {
        Thread {
            try {
                val exported = exportEncryptedBackup(context, password).getOrThrow()
                Socket(targetIp, 8988).use { socket -> socket.getOutputStream().write(exported.readBytes()) }
                onComplete(true)
            } catch (e: Exception) { onComplete(false) }
        }.start()
    }
}
