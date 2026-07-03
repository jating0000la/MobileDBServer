package com.muxrotechnologies.muxrodatabase.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QRCodeGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun generateQRCode(
        content: String,
        size: Int = 512,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap? {
        return try {
            val hints = hashMapOf<EncodeHintType, Any>().apply {
                put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
                put(EncodeHintType.MARGIN, 1)
            }

            val writer = QRCodeWriter()
            val bitMatrix: BitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) foregroundColor else backgroundColor)
                }
            }

            bitmap
        } catch (e: WriterException) {
            e.printStackTrace()
            null
        }
    }

    fun generateQRCodeBytes(content: String, size: Int = 512): ByteArray? {
        val bitmap = generateQRCode(content, size) ?: return null
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        return outputStream.toByteArray()
    }

    fun getConnectionStringQRCode(
        type: DatabaseQRType,
        host: String,
        port: Int,
        database: String,
        username: String,
        password: String,
        apiKey: String? = null
    ): Bitmap? {
        val connectionString = when (type) {
            DatabaseQRType.POSTGRESQL -> "postgresql://$username:$password@$host:$port/$database"
            DatabaseQRType.MONGODB -> "mongodb://$username:$password@$host:$port/$database"
            DatabaseQRType.QDRANT -> "http://$host:$port"
        }
        return generateQRCode(connectionString)
    }
}

enum class DatabaseQRType {
    POSTGRESQL,
    MONGODB,
    QDRANT
}
