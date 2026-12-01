package edu.ap.tobadtoostay.data.photo

import kotlin.math.roundToInt

/** Size math for shrinking photos, without Android classes so it can be unit tested. */
object PhotoSize {

    /** Width and height so the longest side is at most [maxSide], keeping the shape. */
    fun scaledSize(width: Int, height: Int, maxSide: Int): Pair<Int, Int> {
        val longest = maxOf(width, height)
        if (longest <= maxSide) return width to height
        val factor = maxSide.toDouble() / longest
        return maxOf(1, (width * factor).roundToInt()) to maxOf(1, (height * factor).roundToInt())
    }

    /**
     * Biggest power of 2 to load a smaller version of the photo, while the longest side
     * stays at least [maxSide] (Android only shrinks by powers of 2 while loading).
     */
    fun sampleSize(width: Int, height: Int, maxSide: Int): Int {
        var sample = 1
        while (maxOf(width, height) / (sample * 2) >= maxSide) sample *= 2
        return sample
    }
}
