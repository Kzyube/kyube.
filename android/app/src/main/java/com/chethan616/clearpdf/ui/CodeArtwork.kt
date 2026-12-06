package com.chethan616.clearpdf.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlin.math.roundToInt

internal enum class CodeKind(val format: BarcodeFormat, val label: String) {
    QR(BarcodeFormat.QR_CODE, "QR"), Code128(BarcodeFormat.CODE_128, "Code 128"), Ean13(BarcodeFormat.EAN_13, "EAN-13")
}

/** Only return artwork that the decoder recognizes as the original format and content. */
internal fun codeArtwork(value: String, kind: CodeKind, ink: Int, paper: Int, width: Int, logo: Bitmap?): Bitmap {
    require(value.isNotBlank())
    val qr = kind == CodeKind.QR
    if (kind == CodeKind.Ean13) require(value.matches(Regex("[0-9]{13}")))
    if (kind == CodeKind.Code128) require(value.all { it.code in 32..126 })
    val hints = mutableMapOf<EncodeHintType, Any>(EncodeHintType.MARGIN to if (qr) 4 else 24)
    if (qr) {
        hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
        hints[EncodeHintType.ERROR_CORRECTION] = if (logo == null) ErrorCorrectionLevel.M else ErrorCorrectionLevel.H
    }
    val height = if (qr) width else width / 3
    val matrix = MultiFormatWriter().encode(value, kind.format, width, height, hints)
    require(matrix.width == width && matrix.height == height)
    val band = if (!qr && logo != null) width / 8 else 0
    require(androidx.core.graphics.ColorUtils.calculateLuminance(paper) > androidx.core.graphics.ColorUtils.calculateLuminance(ink))
    require(androidx.core.graphics.ColorUtils.calculateContrast(ink, paper) >= 7.0)
    val pixels = IntArray(width * (height + band)) { paper }
    for (y in 0 until height) for (x in 0 until width) {
        if (matrix[x, y]) pixels[(y + band) * width + x] = ink
    }
    val bitmap = Bitmap.createBitmap(width, height + band, Bitmap.Config.ARGB_8888)
    bitmap.setPixels(pixels, 0, width, 0, 0, width, bitmap.height)
    if (logo != null) {
        val canvas = Canvas(bitmap)
        val side = if (qr) width / 7 else band * 4 / 5
        val cy = if (qr) height / 2 else band / 2
        val scale = side.toFloat() / maxOf(logo.width, logo.height)
        val w = (logo.width * scale).roundToInt().coerceAtLeast(1)
        val h = (logo.height * scale).roundToInt().coerceAtLeast(1)
        val rect = Rect((width-w)/2, cy-h/2, (width-w)/2+w, cy-h/2+h)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply { color = paper }
        val pad = width / 128
        canvas.drawRect(Rect(rect).apply { inset(-pad, -pad) }, paint)
        canvas.drawBitmap(logo, null, rect, paint)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, bitmap.height)
    }
    val frame = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(width, bitmap.height, pixels)))
    val decoded = MultiFormatReader().decode(frame, mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(kind.format)))
    require(decoded.text == value && decoded.barcodeFormat == kind.format)
    return bitmap
}
