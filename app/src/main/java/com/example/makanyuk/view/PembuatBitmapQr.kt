package com.example.makanyuk.view

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private fun buatAndroidBitmapQr(
    isi: String,
    ukuranPx: Int,
    margin: Int = 1
): Bitmap? {
    if (isi.isBlank() || ukuranPx <= 0) return null
    val hints = mapOf(
        EncodeHintType.MARGIN to margin,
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
    return Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888).apply {
        setPixels(piksel, 0, lebar, 0, 0, lebar, tinggi)
    }
}

suspend fun buatBitmapQr(
    isi: String,
    ukuranPx: Int
): ImageBitmap? = withContext(Dispatchers.Default) {
    try {
        buatAndroidBitmapQr(isi, ukuranPx, margin = 1)?.asImageBitmap()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}

suspend fun buatPngQrHarian(
    isiQr: String,
    judul: String,
    subjudul: String,
    infoTanggal: String,
    infoBerlaku: String
): ByteArray? = withContext(Dispatchers.Default) {
    try {
        val qrBitmap = buatAndroidBitmapQr(isiQr, ukuranPx = 820, margin = 2)
            ?: return@withContext null
        val kartuBitmap = Bitmap.createBitmap(1080, 1360, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(kartuBitmap)
            canvas.drawColor(AndroidColor.WHITE)

            val paintJudul = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.BLACK
                textSize = 64f
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            val paintSubjudul = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.DKGRAY
                textSize = 36f
                typeface = Typeface.DEFAULT
                textAlign = Paint.Align.CENTER
            }
            val paintQr = Paint().apply {
                isFilterBitmap = false
                isAntiAlias = false
            }

            canvas.drawText(judul, 540f, 128f, paintJudul)
            canvas.drawText(subjudul, 540f, 186f, paintSubjudul)
            canvas.drawBitmap(qrBitmap, 130f, 246f, paintQr)

            if (infoTanggal.isNotBlank()) {
                val paintTanggal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.BLACK
                    textSize = 44f
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(infoTanggal, 540f, 1168f, paintTanggal)
            }
            if (infoBerlaku.isNotBlank()) {
                val paintBerlaku = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.DKGRAY
                    textSize = 32f
                    typeface = Typeface.DEFAULT
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(infoBerlaku, 540f, 1236f, paintBerlaku)
            }

            ByteArrayOutputStream().use { output ->
                if (!kartuBitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    return@withContext null
                }
                output.toByteArray()
            }
        } finally {
            qrBitmap.recycle()
            kartuBitmap.recycle()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
