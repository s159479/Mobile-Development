package edu.ap.tobadtoostay.data.photo

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoSizeTest {

    @Test
    fun smallPhotoKeepsItsSize() {
        assertEquals(640 to 480, PhotoSize.scaledSize(640, 480, 800))
        assertEquals(800 to 600, PhotoSize.scaledSize(800, 600, 800))
    }

    @Test
    fun landscapePhotoShrinksToMaxWidth() {
        assertEquals(800 to 600, PhotoSize.scaledSize(4000, 3000, 800))
    }

    @Test
    fun portraitPhotoShrinksToMaxHeight() {
        assertEquals(450 to 800, PhotoSize.scaledSize(1080, 1920, 800))
    }

    @Test
    fun veryThinPhotoKeepsAtLeastOnePixel() {
        assertEquals(800 to 1, PhotoSize.scaledSize(10000, 2, 800))
    }

    @Test
    fun sampleSizeStaysAboveMaxSide() {
        assertEquals(1, PhotoSize.sampleSize(800, 600, 800))
        assertEquals(1, PhotoSize.sampleSize(1500, 1000, 800))
        assertEquals(2, PhotoSize.sampleSize(1600, 1200, 800))
        assertEquals(4, PhotoSize.sampleSize(4000, 3000, 800))
    }
}
