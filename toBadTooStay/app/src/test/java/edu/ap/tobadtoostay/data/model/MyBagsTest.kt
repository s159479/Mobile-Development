package edu.ap.tobadtoostay.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MyBagsTest {

    private val now = 1_000L

    private fun bag(id: String, start: Long, end: Long) =
        Bag(id = id, pickupStart = start, pickupEnd = end)

    private fun reservation(bagId: String, quantity: Int, status: String) =
        StoreReservation("r$bagId$quantity$status", bagId, quantity, "ABC234", status)

    @Test
    fun countsReservedAndCollectedButNotCancelled() {
        val reservations = listOf(
            reservation("a", 2, ReservationStatus.RESERVED),
            reservation("a", 1, ReservationStatus.COLLECTED),
            reservation("a", 5, ReservationStatus.CANCELLED),
            reservation("b", 4, ReservationStatus.RESERVED)
        )

        val item = MyBags.build(listOf(bag("a", 0, 2_000)), reservations, now).single()

        assertEquals(3, item.reservedCount)
        assertEquals(1, item.collectedCount)
    }

    @Test
    fun pastBagsComeLast() {
        val items = MyBags.build(
            listOf(bag("old", 100, 500), bag("open", 800, 2_000)),
            emptyList(),
            now
        )

        assertEquals(listOf("open", "old"), items.map { it.bag.id })
        assertFalse(items[0].isPast)
        assertTrue(items[1].isPast)
    }
}
