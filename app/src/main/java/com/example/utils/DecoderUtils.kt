package com.example.utils

import android.util.Base64
import java.nio.charset.StandardCharsets

object DecoderUtils {
    
    /**
     * Decodes a Base64 QR Payload safely, trying multiple decoding flags.
     */
    fun decodeBase64(qrPayload: String): ByteArray {
        val cleaned = qrPayload.trim().replace("\\s".toRegex(), "")
        return try {
            Base64.decode(cleaned, Base64.DEFAULT)
        } catch (e: Exception) {
            try {
                Base64.decode(cleaned, Base64.NO_WRAP)
            } catch (e2: Exception) {
                try {
                    Base64.decode(cleaned, Base64.URL_SAFE)
                } catch (e3: Exception) {
                    cleaned.toByteArray(StandardCharsets.UTF_8)
                }
            }
        }
    }

    /**
     * Converts raw bytes into readable UTF-8 text safely, discarding/replacing any invalid bytes.
     */
    fun bytesToSafeUtf8String(bytes: ByteArray): String {
        return try {
            String(bytes, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            String(bytes) // Fallback to platform default
        }
    }
}
