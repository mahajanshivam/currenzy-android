package com.shivam.core.networking.cache

import com.shivam.core.networking.model.LatestRatesResponse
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
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class NetworkCacheTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun createClient(maxAge: Duration = 30.minutes): OkHttpClient {
        val config = NetworkCacheConfig(
            cacheSizeBytes = 2L * 1024L * 1024L,
            maxAge = maxAge,
        )
        return OkHttpClient.Builder()
            .cache(Cache(tempFolder.newFolder("http_cache"), config.cacheSizeBytes))
            .addNetworkInterceptor(CacheControlInterceptor(config))
            .build()
    }

    @Test
    fun cachesGetResponseEvenWhenServerSendsNoCache() {
        val client = createClient(maxAge = 60.seconds)
        server.enqueue(
            MockResponse.Builder()
                .body("""{"base":"USD","rate":83.5}""")
                .addHeader("Cache-Control", "no-cache")
                .addHeader("Pragma", "no-cache")
                .build(),
        )

        val request = Request.Builder().url(server.url("/latest.json")).build()
        val firstBody = client.newCall(request).execute().use { it.body.string() }

        client.newCall(request).execute().use { secondResponse ->
            assertEquals(1, server.requestCount)
            assertEquals(firstBody, secondResponse.body.string())
            assertNotNull(secondResponse.cacheResponse)
            assertNull(secondResponse.networkResponse)
        }
    }

    @Test
    fun refetchesFromNetworkAfterMaxAgeExpires() {
        val client = createClient(maxAge = 1.seconds)
        server.enqueue(MockResponse.Builder().body("""{"version":1}""").build())
        server.enqueue(MockResponse.Builder().body("""{"version":2}""").build())

        val request = Request.Builder().url(server.url("/rates")).build()
        client.newCall(request).execute().use { assertEquals("""{"version":1}""", it.body.string()) }

        Thread.sleep(1_500L)

        client.newCall(request).execute().use { response ->
            assertEquals("""{"version":2}""", response.body.string())
            assertNotNull(response.networkResponse)
        }
        assertEquals(2, server.requestCount)
    }

    @Test
    fun doesNotCacheErrorResponses() {
        val client = createClient(maxAge = 60.seconds)
        server.enqueue(MockResponse.Builder().code(500).body("Server error").build())
        server.enqueue(MockResponse.Builder().code(200).body("""{"ok":true}""").build())

        val request = Request.Builder().url(server.url("/latest.json")).build()
        client.newCall(request).execute().use { assertEquals(500, it.code) }
        client.newCall(request).execute().use { response ->
            assertEquals(200, response.code)
            assertEquals("""{"ok":true}""", response.body.string())
        }
        assertEquals(2, server.requestCount)
    }

    @Test
    fun retrofitWithKotlinxSerialization_deserializesLatestRates() {
        val client = createClient(maxAge = 60.seconds)
        val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .callFactory(client)
            .addConverterFactory(json.asConverterFactory("application/json; charset=UTF8".toMediaType()))
            .build()

        server.enqueue(
            MockResponse.Builder()
                .body("""{"disclaimer":"test","timestamp":1700000000,"base":"USD","rates":{"EUR":0.92}}""")
                .build(),
        )

        val api = retrofit.create(TestRatesApi::class.java)
        val first = api.getLatest().execute().body()
        val second = api.getLatest().execute().body()

        assertEquals(
            LatestRatesResponse(timestamp = 1700000000L, base = "USD", rates = mapOf("EUR" to 0.92)),
            first,
        )
        assertEquals(first, second)
        assertEquals(1, server.requestCount)
    }

    private interface TestRatesApi {
        @GET("latest.json")
        fun getLatest(): Call<LatestRatesResponse>
    }
}
