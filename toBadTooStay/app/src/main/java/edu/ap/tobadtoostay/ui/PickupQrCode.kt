package edu.ap.tobadtoostay.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.data.qr.QrCode

/**
 * The pickup code as a QR code, so the merchant can scan it instead of typing it.
 *
 * Always black on white, also in dark mode: most scanners can't read a light QR code
 * on a dark background, so the theme colours are not used here on purpose.
 */
@Composable
fun PickupQrCode(code: String, modifier: Modifier = Modifier, size: Dp = 180.dp) {
    // encoding is cheap, but there is no need to redo it on every recomposition
    val qr = remember(code) { QrCode.encode(code) }
    val description = stringResource(R.string.qr_description, code.toList().joinToString(" "))

    Canvas(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(8.dp))
            // white border (quiet zone) of a few squares, needed by scanners
            .padding(size / (qr.size + 8) * 4)
            .size(size / (qr.size + 8) * qr.size)
            .semantics { contentDescription = description }
    ) {
        val square = this.size.width / qr.size
        for (y in 0 until qr.size) {
            for (x in 0 until qr.size) {
                if (qr.isDark(x, y)) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(x * square, y * square),
                        // a bit bigger than one square, so no thin lines show between squares
                        size = Size(square + 0.5f, square + 0.5f)
                    )
                }
            }
        }
    }
}
