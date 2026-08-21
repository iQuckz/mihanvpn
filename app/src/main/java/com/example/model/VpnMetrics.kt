package com.example.model

import java.util.Locale

data class VpnMetrics(
    val downloadSpeedBytesPerSec: Long = 0L,
    val uploadSpeedBytesPerSec: Long = 0L,
    val totalDownloadedBytes: Long = 0L,
    val totalUploadedBytes: Long = 0L,
    val sessionDurationSeconds: Long = 0L,
    val currentPingMs: Int = 24,
    val packetLossPercentage: Float = 0.0f,
    val virtualIp: String = "10.8.0.2",
    val publicIp: String = "192.0.2.1",
    val encryptionCipher: String = "ChaCha20-Poly1305 / 256-bit",
    val dnsAddress: String = "1.1.1.1 (Cloudflare Private)"
) {
    val totalDataUsedBytes: Long
        get() = totalDownloadedBytes + totalUploadedBytes

    val formattedDownloadSpeed: String
        get() = formatSpeed(downloadSpeedBytesPerSec)

    val formattedUploadSpeed: String
        get() = formatSpeed(uploadSpeedBytesPerSec)

    val formattedTotalData: String
        get() = formatData(totalDataUsedBytes)

    val formattedDuration: String
        get() {
            val hours = sessionDurationSeconds / 3600
            val minutes = (sessionDurationSeconds % 3600) / 60
            val seconds = sessionDurationSeconds % 60
            return if (hours > 0) {
                String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format(Locale.US, "%02d:%02d", minutes, seconds)
            }
        }

    companion object {
        fun formatSpeed(bytesPerSec: Long): String {
            val kb = bytesPerSec / 1024.0
            val mb = kb / 1024.0
            return when {
                mb >= 1.0 -> String.format(Locale.US, "%.1f MB/s", mb)
                kb >= 1.0 -> String.format(Locale.US, "%.1f KB/s", kb)
                else -> String.format(Locale.US, "%d B/s", bytesPerSec)
            }
        }

        fun formatData(bytes: Long): String {
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            val gb = mb / 1024.0
            return when {
                gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
                mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
                kb >= 1.0 -> String.format(Locale.US, "%.1f KB", kb)
                else -> String.format(Locale.US, "%d B", bytes)
            }
        }
    }
}
