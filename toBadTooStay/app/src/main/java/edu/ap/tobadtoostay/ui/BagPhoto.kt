package edu.ap.tobadtoostay.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.data.photo.PhotoCodec

/**
 * Photo of a bag from its Base64 text. Decoding happens once per photo on a background
 * thread (PhotoCodec keeps the result), not on every recomposition.
 * Without a photo, or while decoding, a bag icon is shown.
 */
@Composable
fun BagPhoto(photoBase64: String, modifier: Modifier = Modifier) {
    val bitmap by produceState<Bitmap?>(initialValue = null, photoBase64) {
        value = PhotoCodec.decode(photoBase64)
    }
    val description = stringResource(R.string.bag_photo_description)

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val photo = bitmap
        if (photo != null) {
            Image(
                bitmap = photo.asImageBitmap(),
                contentDescription = description,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Icon(
                imageVector = Icons.Filled.ShoppingCart,
                contentDescription = stringResource(R.string.detail_no_photo),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
