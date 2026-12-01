package edu.ap.tobadtoostay.data.repository

import com.google.gson.JsonParseException
import edu.ap.tobadtoostay.data.local.dao.CachedAddressDao
import edu.ap.tobadtoostay.data.local.entity.CachedAddress
import edu.ap.tobadtoostay.data.remote.NominatimApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException

/** Result of an address lookup for a pin on the map (H2). */
sealed interface AddressLookup {
    /** Nominatim answered; fields can be empty when there is no building on that spot. */
    data class Found(val address: CachedAddress) : AddressLookup

    /** The phone has no internet connection. */
    data object NoInternet : AddressLookup

    /** Nominatim did not answer correctly (busy, down, timeout or a strange answer). */
    data object ServiceUnavailable : AddressLookup
}

/**
 * Reverse geocoding with Nominatim.
 * First looks in the Room cache, and never sends more than 1 request per second.
 */
class GeocodingRepository(
    private val api: NominatimApi,
    private val cache: CachedAddressDao
) {

    suspend fun reverse(lat: Double, lon: Double): CachedAddress {
        val key = CachedAddress.keyFor(lat, lon)
        cache.getByKey(key)?.let { return it }

        val response = rateLimited { api.reverse(lat, lon, zoom = 18) }
        val address = response.address
        val result = CachedAddress(
            key = key,
            displayName = response.displayName.orEmpty(),
            city = address?.cityName.orEmpty(),
            road = address?.road.orEmpty(),
            houseNumber = address?.houseNumber.orEmpty(),
            postcode = address?.postcode.orEmpty()
        )
        cache.upsert(result)
        return result
    }

    /** Like [reverse], but turns network errors into a result the screen can show. */
    suspend fun lookupAddress(lat: Double, lon: Double): AddressLookup = try {
        AddressLookup.Found(reverse(lat, lon))
    } catch (e: UnknownHostException) {
        // Without internet the DNS lookup of nominatim.openstreetmap.org fails first
        AddressLookup.NoInternet
    } catch (e: ConnectException) {
        AddressLookup.NoInternet
    } catch (e: IOException) {
        AddressLookup.ServiceUnavailable
    } catch (e: HttpException) {
        // For example 429 (too many requests) or 503
        AddressLookup.ServiceUnavailable
    } catch (e: JsonParseException) {
        AddressLookup.ServiceUnavailable
    }

    private suspend fun <T> rateLimited(block: suspend () -> T): T = mutex.withLock {
        val wait = lastRequestAt + MIN_INTERVAL_MS - System.currentTimeMillis()
        if (wait > 0) delay(wait)
        try {
            block()
        } finally {
            lastRequestAt = System.currentTimeMillis()
        }
    }

    companion object {
        const val MIN_INTERVAL_MS = 1_000L

        // Shared by every instance, so two screens together still stay under 1 request per second
        private val mutex = Mutex()
        private var lastRequestAt = 0L
    }
}
