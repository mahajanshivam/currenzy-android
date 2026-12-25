package com.shivam.core.networking.cache

import com.shivam.core.networking.connectivity.NetworkMonitor
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class NetworkCacheTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var server: MockWebServer
    private var online: Boolean = true
    private val fakeNetworkMonitor = object : NetworkMonitor {
        override fun isOnline(): Boolean = online
    }

    @Before
    fun setUp() {
        online = true
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun createClient(
        defaultMaxAge: Duration = 5.minutes,
        defaultMaxStale: Duration = 7.days,
    ): OkHttpClient {
        val config = NetworkCacheConfig(
            cacheSizeBytes = 2L * 1024L * 1024L,
            defaultMaxAge = defaultMaxAge,
            defaultMaxStale = defaultMaxStale,
        )
        return OkHttpClient.Builder()
            .cache(Cache(tempFolder.newFolder("http_cache"), config.cacheSizeBytes))
            .addInterceptor(OfflineCacheInterceptor(fakeNetworkMonitor, config))
            .addNetworkInterceptor(CacheControlInterceptor(config))
            .build()
    }

//    @Test
//    fun globalTtl_cachesResponseEvenWhenServerSendsNoCache() {
//        val client = createClient(defaultMaxAge = 60.seconds)
//        server.enqueue(
//            MockResponse.Builder()
//                .body("""{"base":"USD","rate":83.5}""")
//                .addHeader("Cache-Control", "no-cache")
//                .addHeader("Pragma", "no-cache")
//                .build(),
//        )
//
//        val request = Request.Builder().url(server.url("/latest")).build()
//        val firstResponse = client.newCall(request).execute()
//        val firstBody = firstResponse.body.string()
//        firstResponse.close()
//
//        val secondResponse = client.newCall(request).execute()
//        val secondBody = secondResponse.body.string()
//
//        assertEquals(1, server.requestCount)
//        assertEquals(firstBody, secondBody)
//        assertNotNull("Second response should come from disk cache", secondResponse.cacheResponse)
//        assertNull("Second response should not hit network", secondResponse.networkResponse)
//        secondResponse.close()
//    }
//
//    @Test
//    fun globalTtl_refetchesFromNetworkAfterExpiry() {
//        val client = createClient(defaultMaxAge = 1.seconds)
//        server.enqueue(MockResponse.Builder().body("""{"version":1}""").build())
//        server.enqueue(MockResponse.Builder().body("""{"version":2}""").build())
//
//        val request = Request.Builder().url(server.url("/rates")).build()
//        client.newCall(request).execute().use { assertEquals("""{"version":1}""", it.body.string()) }
//
//        Thread.sleep(1_500L)
//
//        client.newCall(request).execute().use { response ->
//            assertEquals("""{"version":2}""", response.body.string())
//            assertNotNull(response.networkResponse)
//        }
//        assertEquals(2, server.requestCount)
//    }
//
//    @Test
//    fun perRequestMaxAgeOverride_appliesCustomTtlAndStripsInternalHeader() {
//        val client = createClient(defaultMaxAge = 60.seconds)
//        server.enqueue(MockResponse.Builder().body("""{"tick":1}""").build())
//        server.enqueue(MockResponse.Builder().body("""{"tick":2}""").build())
//
//        val request = Request.Builder()
//            .url(server.url("/ticker"))
//            .header(CacheHeaders.CACHE_MAX_AGE_SECONDS, "1")
//            .build()
//
//        client.newCall(request).execute().use { assertEquals("""{"tick":1}""", it.body.string()) }
//        val firstRecorded = server.takeRequest()
//        assertNull(
//            "Internal cache header must be stripped before reaching server",
//            firstRecorded.headers[CacheHeaders.CACHE_MAX_AGE_SECONDS],
//        )
//
//        Thread.sleep(1_500L)
//
//        client.newCall(request).execute().use { assertEquals("""{"tick":2}""", it.body.string()) }
//        assertEquals(2, server.requestCount)
//    }
//
//    @Test
//    fun noCacheHeader_bypassesCacheAndStripsInternalHeader() {
//        val client = createClient(defaultMaxAge = 60.seconds)
//        server.enqueue(MockResponse.Builder().body("""{"quote":1}""").build())
//        server.enqueue(MockResponse.Builder().body("""{"quote":2}""").build())
//
//        val cachedRequest = Request.Builder().url(server.url("/quote")).build()
//        client.newCall(cachedRequest).execute().use { assertEquals("""{"quote":1}""", it.body.string()) }
//
//        val freshRequest = Request.Builder()
//            .url(server.url("/quote"))
//            .header(CacheHeaders.NO_CACHE, "true")
//            .build()
//        client.newCall(freshRequest).execute().use { assertEquals("""{"quote":2}""", it.body.string()) }
//
//        assertEquals(2, server.requestCount)
//        server.takeRequest()
//        val secondRecorded = server.takeRequest()
//        assertNull(
//            "Internal no-cache header must be stripped before reaching server",
//            secondRecorded.headers[CacheHeaders.NO_CACHE],
//        )
//    }
//
//    @Test
//    fun offlineFallback_servesStaleCacheWithinMaxStaleAndRejectsWhenExceeded() {
//        val client = createClient(defaultMaxAge = 1.seconds, defaultMaxStale = 7.days)
//        server.enqueue(MockResponse.Builder().body("""{"offline":"ok"}""").build())
//
//        val request = Request.Builder().url(server.url("/currencies")).build()
//        client.newCall(request).execute().use { assertEquals("""{"offline":"ok"}""", it.body.string()) }
//
//        // Let the 1-second online TTL expire, then simulate going offline
//        Thread.sleep(1_500L)
//        online = false
//
//        client.newCall(request).execute().use { response ->
//            assertEquals(200, response.code)
//            assertEquals("""{"offline":"ok"}""", response.body.string())
//            assertNotNull(response.cacheResponse)
//        }
//        assertEquals(1, server.requestCount)
//
//        // With per-request max-stale=0 while offline, stale entry must not be served (HTTP 504)
//        val strictOfflineRequest = Request.Builder()
//            .url(server.url("/currencies"))
//            .header(CacheHeaders.CACHE_MAX_STALE_SECONDS, "0")
//            .build()
//        client.newCall(strictOfflineRequest).execute().use { response ->
//            assertEquals(504, response.code)
//        }
//    }
//
//    @Test
//    fun retrofitWithKotlinxSerialization_deserializesAndUsesCacheHeaders() {
//        val client = createClient(defaultMaxAge = 60.seconds)
//        val json = Json {
//            ignoreUnknownKeys = true
//            explicitNulls = false
//        }
//        val retrofit = Retrofit.Builder()
//            .baseUrl(server.url("/"))
//            .callFactory(client)
//            .addConverterFactory(json.asConverterFactory("application/json; charset=UTF8".toMediaType()))
//            .build()
//
//        server.enqueue(
//            MockResponse.Builder()
//                .body("""{"base":"USD","rate":0.92,"extraIgnoredField":true}""")
//                .build(),
//        )
//
//        val api = retrofit.create(TestRatesApi::class.java)
//        val first = api.getLatestRates().execute().body()
//        val second = api.getLatestRates().execute().body()
//
//        assertEquals(TestRatesDto(base = "USD", rate = 0.92), first)
//        assertEquals(first, second)
//        assertEquals(1, server.requestCount)
//    }
//
//    @Serializable
//    private data class TestRatesDto(
//        val base: String,
//        val rate: Double,
//    )
//
//    private interface TestRatesApi {
//        @Headers("${CacheHeaders.CACHE_MAX_AGE_SECONDS}: 120")
//        @GET("latest")
//        fun getLatestRates(): Call<TestRatesDto>
//    }
}
