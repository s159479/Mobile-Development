package edu.ap.tobadtoostay.data.photo

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Turns a photo from the gallery into Base64 text for the field photoBase64 of a bag (H4),
 * and back into a bitmap to show it. All heavy work runs on Dispatchers.Default.
 */
object PhotoCodec {

    const val MAX_SIDE = 800
    const val JPEG_QUALITY = 70

    // A Firestore document may be at most 1 MiB, the other fields of a bag also need some room
    const val MAX_BASE64_LENGTH = 900_000

    // Decoded photos, so scrolling or a new snapshot does not decode the same photo again
    private val cache = object : LruCache<String, Bitmap>(CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    /** Reads the photo at [uri], makes it at most [MAX_SIDE] px, compresses it as JPEG and encodes it. */
    suspend fun encode(contentResolver: ContentResolver, uri: Uri): String = withContext(Dispatchers.Default) {
        // first only read the size, then load a smaller version so a big photo does not fill the memory
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IllegalArgumentException("Not an image")

        val options = BitmapFactory.Options().apply {
            inSampleSize = PhotoSize.sampleSize(bounds.outWidth, bounds.outHeight, MAX_SIDE)
        }
        val loaded = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalArgumentException("Not an image")

        val (width, height) = PhotoSize.scaledSize(loaded.width, loaded.height, MAX_SIDE)
        val scaled = Bitmap.createScaledBitmap(loaded, width, height, true)

        val bytes = ByteArrayOutputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            out.toByteArray()
        }
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    /** Decodes Base64 text back to a bitmap, or null when the text is empty or broken. */
    suspend fun decode(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        val key = cacheKey(base64)
        cache.get(key)?.let { return it }

        return withContext(Dispatchers.Default) {
            try {
                val bytes = Base64.decode(base64, Base64.NO_WRAP)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { cache.put(key, it) }
            } catch (e: IllegalArgumentException) {
                null
            }
        }
    }

    // the text itself is too big to keep as key, length + hash is unique enough
    private fun cacheKey(base64: String) = "${base64.length}_${base64.hashCode()}"

    private const val CACHE_BYTES = 16 * 1024 * 1024
}
