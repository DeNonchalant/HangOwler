package com.hangowler.nativebeta

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Renders [content] as a QR code. It is always drawn black on white, in every theme, because
 * authenticator apps need that contrast to scan it.
 */
fun qrCodeBitmap(content: String, sizePx: Int = 512): ImageBitmap {
    require(content.isNotBlank()) { "QR content is empty." }
    val hints = mapOf(EncodeHintType.MARGIN to 1, EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M)
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val pixels = IntArray(sizePx * sizePx) { index ->
        if (matrix[index % sizePx, index / sizePx]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
    }
    return Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Canonical form of a typed recovery code: upper case, letters and digits only (10 characters). */
fun normalizeRecoveryCodeInput(raw: String): String = raw.uppercase().filter { it.isLetterOrDigit() }.take(10)
