package edu.ap.tobadtoostay.data.qr

import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeTest {

    @Test
    fun pickupCodeGivesSmallestQrCode() {
        // version 1 (21 x 21) is enough for 6 characters, so the squares stay big on screen
        assertEquals(21, QrCode.encode("AB23CD").size)
    }

    @Test
    fun scannerReadsTheSameCode() {
        assertEquals("AB23CD", decode(QrCode.encode("AB23CD")))
        assertEquals("ZZ9XY8", decode(QrCode.encode("ZZ9XY8")))
    }

    @Test
    fun cornerSquaresAreDark() {
        val qr = QrCode.encode("AB23CD")
        assertTrue(qr.isDark(0, 0))
        assertTrue(qr.isDark(qr.size - 1, 0))
        assertTrue(qr.isDark(0, qr.size - 1))
    }

    /** Draws the QR code like the screen does (with a white border) and reads it back. */
    private fun decode(qr: QrCode): String {
        val scale = 4
        val border = 4 * scale
        val side = qr.size * scale + 2 * border
        val pixels = IntArray(side * side) { i ->
            val x = (i % side - border) / scale
            val y = (i / side - border) / scale
            val inside = i % side >= border && i / side >= border && x < qr.size && y < qr.size
            if (inside && qr.isDark(x, y)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }
        val bitmap = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(side, side, pixels)))
        return QRCodeReader().decode(bitmap).text
    }
}
