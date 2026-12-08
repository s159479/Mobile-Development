package edu.ap.tobadtoostay.data.qr

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * The squares of a QR code: [isDark] tells if the square at (x, y) is black.
 * Has no quiet zone (white border), the screen draws that itself.
 */
class QrCode(val size: Int, private val dark: BooleanArray) {

    fun isDark(x: Int, y: Int): Boolean = dark[y * size + x]

    companion object {
        /** Makes the QR code for a pickup code. The QR holds only the code itself. */
        fun encode(text: String): QrCode {
            val hints = mapOf(
                EncodeHintType.MARGIN to 0,
                // medium error correction: still readable with a scratch or reflection on the screen
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
            )
            // size 0 gives one pixel per square, the screen scales it up
            val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, hints)
            val size = matrix.width
            val dark = BooleanArray(size * size) { i -> matrix.get(i % size, i / size) }
            return QrCode(size, dark)
        }
    }
}
