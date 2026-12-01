package edu.ap.tobadtoostay.data.model

/** A reservation as the merchant sees it (reservations/{id} with storeId = own uid). */
data class StoreReservation(
    val id: String,
    val bagId: String,
    val quantity: Int,
    val pickupCode: String,
    val status: String
)

/** A bag of the merchant with the number of reserved and collected bags. */
data class MyBagItem(
    val bag: Bag,
    val reservedCount: Int,
    val collectedCount: Int,
    val isPast: Boolean
)

object MyBags {

    // Cancelled reservations are not counted. Bags that are still open come first, past bags last.
    fun build(bags: List<Bag>, reservations: List<StoreReservation>, now: Long): List<MyBagItem> {
        val items = bags.map { bag ->
            val ofBag = reservations.filter { it.bagId == bag.id }
            val collected = ofBag.filter { it.status == ReservationStatus.COLLECTED }.sumOf { it.quantity }
            val reserved = ofBag.filter { it.status == ReservationStatus.RESERVED }.sumOf { it.quantity }
            val pickupEnd = bag.pickupEnd
            MyBagItem(bag, reserved + collected, collected, pickupEnd != null && pickupEnd <= now)
        }
        val (past, open) = items.partition { it.isPast }
        return open.sortedBy { it.bag.pickupStart } + past.sortedByDescending { it.bag.pickupStart }
    }
}
