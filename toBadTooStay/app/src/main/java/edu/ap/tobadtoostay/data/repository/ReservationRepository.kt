package edu.ap.tobadtoostay.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import edu.ap.tobadtoostay.data.model.NearbyBag
import com.google.firebase.firestore.snapshots
import edu.ap.tobadtoostay.data.model.ReservationStatus
import edu.ap.tobadtoostay.data.model.StoreReservation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class ReservationRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    // a transaction, so two customers can't take the last bag at the same time
    suspend fun reserve(nearbyBag: NearbyBag, quantity: Int): String {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Not logged in")
        val bag = nearbyBag.bag
        val bagRef = db.collection("bags").document(bag.id)
        val reservationRef = db.collection("reservations").document()
        val pickupCode = makePickupCode()

        db.runTransaction { transaction ->
            val snapshot = transaction.get(bagRef)
            val quantityLeft = snapshot.getLong("quantityLeft")?.toInt() ?: 0
            val pickupEnd = snapshot.getTimestamp("pickupEnd")?.toDate()?.time

            if (pickupEnd != null && pickupEnd <= System.currentTimeMillis()) {
                throw FirebaseFirestoreException("Pickup over", FirebaseFirestoreException.Code.OUT_OF_RANGE)
            }
            if (quantity < 1 || quantity > quantityLeft) {
                throw FirebaseFirestoreException("Sold out", FirebaseFirestoreException.Code.FAILED_PRECONDITION)
            }

            transaction.update(bagRef, "quantityLeft", quantityLeft - quantity)
            transaction.set(
                reservationRef,
                hashMapOf(
                    "bagId" to bag.id,
                    "storeId" to bag.storeId,
                    "customerId" to uid,
                    "quantity" to quantity,
                    "pickupCode" to pickupCode,
                    "status" to ReservationStatus.RESERVED,
                    "createdAt" to Timestamp.now(),
                    "bagTitle" to bag.title,
                    "storeName" to nearbyBag.store.name,
                    "pickupStart" to bag.pickupStart?.let { Timestamp(Date(it)) },
                    "pickupEnd" to bag.pickupEnd?.let { Timestamp(Date(it)) }
                )
            )
        }.await()

        return pickupCode
    }

    fun observeReservationsOfStore(storeId: String): Flow<List<StoreReservation>> {
        return db.collection("reservations").whereEqualTo("storeId", storeId).snapshots().map { snapshot ->
            snapshot.documents.map { doc ->
                StoreReservation(
                    id = doc.id,
                    bagId = doc.getString("bagId").orEmpty(),
                    quantity = doc.getLong("quantity")?.toInt() ?: 0,
                    pickupCode = doc.getString("pickupCode").orEmpty(),
                    status = doc.getString("status").orEmpty()
                )
            }
        }
    }

    // a transaction only works with internet, a plain update would wait until we are online again
    suspend fun markCollected(reservationId: String) {
        val reservationRef = db.collection("reservations").document(reservationId)
        db.runTransaction { transaction ->
            transaction.update(reservationRef, "status", ReservationStatus.COLLECTED)
            null
        }.await()
    }

    private fun makePickupCode(): String {
        // no 0/O and 1/I, they look the same
        val characters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..CODE_LENGTH).map { characters.random() }.joinToString("")
    }

    private companion object {
        const val CODE_LENGTH = 6
    }
}
