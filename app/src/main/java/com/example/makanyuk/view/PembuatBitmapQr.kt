package com.example.makanyuk.view

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun buatBitmapQr(
    isi: String,
    ukuranPx: Int
): ImageBitmap? = withContext(Dispatchers.Default) {
    if (isi.isBlank() || ukuranPx <= 0) return@withContext null
    try {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(
            isi,
            BarcodeFormat.QR_CODE,
            ukuranPx,
            ukuranPx,
            hints
        )
        val lebar = matrix.width
        val tinggi = matrix.height
        val piksel = IntArray(lebar * tinggi)
        for (y in 0 until tinggi) {
            val baris = y * lebar
            for (x in 0 until lebar) {
                piksel[baris + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
            }
        }
        val bitmap = Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(piksel, 0, lebar, 0, 0, lebar, tinggi)
        bitmap.asImageBitmap()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
