package edu.ap.tobadtoostay.data.repository

import com.google.gson.JsonSyntaxException
import edu.ap.tobadtoostay.data.local.dao.CachedAddressDao
import edu.ap.tobadtoostay.data.local.entity.CachedAddress
import edu.ap.tobadtoostay.data.remote.NominatimAddress
import edu.ap.tobadtoostay.data.remote.NominatimApi
import edu.ap.tobadtoostay.data.remote.NominatimResponse
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Tests the cache, the rate limit and the error handling with a fake Nominatim and a fake DAO. */
class GeocodingRepositoryTest {

    private class FakeCachedAddressDao : CachedAddressDao {
        val rows = mutableMapOf<String, CachedAddress>()

        override suspend fun getByKey(key: String): CachedAddress? = rows[key]

        override suspend fun upsert(address: CachedAddress) {
            rows[address.key] = address
        }
    }

    private class FakeNominatimApi(
        private val answer: () -> NominatimResponse = { kerkstraat }
    ) : NominatimApi {
        val calls = mutableListOf<Long>()
        val zooms = mutableListOf<Int>()

        override suspend fun reverse(
            lat: Double,
            lon: Double,
            zoom: Int,
            format: String,
            addressDetails: Int
        ): NominatimResponse {
            calls += System.currentTimeMillis()
            zooms += zoom
            return answer()
        }
    }

    private val dao = FakeCachedAddressDao()

    @Test
    fun reverse_fillsStreetPostcodeAndCity_andAsksForBuildingZoom() = runBlocking {
        val api = FakeNominatimApi()
        val address = GeocodingRepository(api, dao).reverse(51.21943, 4.40248)

        assertEquals("Kerkstraat 12", address.streetLine)
        assertEquals("2000", address.postcode)
        assertEquals("Antwerpen", address.city)
        assertEquals(listOf(18), api.zooms)
    }

    @Test
    fun reverse_savesInCacheWithRoundedKey() = runBlocking {
        GeocodingRepository(FakeNominatimApi(), dao).reverse(51.21943, 4.40248)

        assertEquals(setOf("51.2194,4.4025"), dao.rows.keys)
    }

    @Test
    fun reverse_samePlaceTwice_asksNominatimOnlyOnce() = runBlocking {
        val api = FakeNominatimApi()
        val repository = GeocodingRepository(api, dao)

        repository.reverse(51.21943, 4.40248)
        // Less than 10 m further: same rounded key, so it comes from the cache
        val second = repository.reverse(51.21944, 4.40249)

        assertEquals(1, api.calls.size)
        assertEquals("Kerkstraat 12", second.streetLine)
    }

    @Test
    fun reverse_twoPlaces_waitsAtLeastOneSecondBetweenRequests() = runBlocking {
        val api = FakeNominatimApi()
        val repository = GeocodingRepository(api, dao)

        repository.reverse(51.2194, 4.4025)
        repository.reverse(51.2300, 4.4100)

        assertEquals(2, api.calls.size)
        assertTrue(api.calls[1] - api.calls[0] >= GeocodingRepository.MIN_INTERVAL_MS)
    }

    @Test
    fun reverse_townOrVillage_isUsedAsCity() = runBlocking {
        val api = FakeNominatimApi {
            NominatimResponse(
                displayName = "Dorpsstraat 3, 2820 Bonheiden",
                address = NominatimAddress(
                    road = "Dorpsstraat",
                    houseNumber = "3",
                    postcode = "2820",
                    city = null,
                    town = null,
                    village = "Bonheiden",
                    municipality = null
                )
            )
        }

        val address = GeocodingRepository(api, dao).reverse(51.03, 4.54)

        assertEquals("Bonheiden", address.city)
    }

    @Test
    fun lookupAddress_noBuilding_isFoundWithEmptyStreet() = runBlocking {
        // Nominatim answers {"error": "Unable to geocode"} for the sea, without address
        val api = FakeNominatimApi { NominatimResponse(displayName = null, address = null) }

        val result = GeocodingRepository(api, dao).lookupAddress(51.5, 2.5)

        assertTrue(result is AddressLookup.Found)
        assertEquals("", (result as AddressLookup.Found).address.streetLine)
    }

    @Test
    fun lookupAddress_noInternet_givesNoInternet() = runBlocking {
        val api = FakeNominatimApi { throw UnknownHostException("nominatim.openstreetmap.org") }

        val result = GeocodingRepository(api, dao).lookupAddress(51.2194, 4.4025)

        assertEquals(AddressLookup.NoInternet, result)
        assertTrue(dao.rows.isEmpty())
    }

    @Test
    fun lookupAddress_timeout_givesServiceUnavailable() = runBlocking {
        val api = FakeNominatimApi { throw SocketTimeoutException() }

        assertEquals(
            AddressLookup.ServiceUnavailable,
            GeocodingRepository(api, dao).lookupAddress(51.2194, 4.4025)
        )
    }

    @Test
    fun lookupAddress_tooManyRequests_givesServiceUnavailable() = runBlocking {
        val api = FakeNominatimApi {
            throw HttpException(Response.error<Any>(429, "".toResponseBody()))
        }

        assertEquals(
            AddressLookup.ServiceUnavailable,
            GeocodingRepository(api, dao).lookupAddress(51.2194, 4.4025)
        )
    }

    @Test
    fun lookupAddress_strangeAnswer_givesServiceUnavailable() = runBlocking {
        val api = FakeNominatimApi { throw JsonSyntaxException("not json") }

        assertEquals(
            AddressLookup.ServiceUnavailable,
            GeocodingRepository(api, dao).lookupAddress(51.2194, 4.4025)
        )
    }

    @Test
    fun streetLine_withoutHouseNumber_isOnlyTheStreet() {
        val address = CachedAddress(key = "k", displayName = "", city = "Antwerpen", road = "Meir")

        assertEquals("Meir", address.streetLine)
    }

    private companion object {
        val kerkstraat = NominatimResponse(
            displayName = "12, Kerkstraat, Antwerpen, 2000, België",
            address = NominatimAddress(
                road = "Kerkstraat",
                houseNumber = "12",
                postcode = "2000",
                city = "Antwerpen",
                town = null,
                village = null,
                municipality = null
            )
        )
    }
}
