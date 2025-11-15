package com.znu.wookclient.util

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.http.GET

/**
 * Tests for [ResultCallAdapterFactory].
 */
class ResultCallAdapterFactoryTest {

    @Serializable
    private data class FakeProduct(val id: Long, val name: String)

    private interface FakeService {
        @GET("/products/1")
        fun fetchProduct(): Call<Result<FakeProduct>>
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private lateinit var server: MockWebServer
    private lateinit var service: FakeService

    @Before
    fun setup() {
        server = MockWebServer().apply { start() }
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        service = retrofit.create(FakeService::class.java)
        WooCommerceLoggerHolder.logger = null
        WooCommerceLoggerHolder.minLevel = LogLevel.ERROR
    }

    @After
    fun tearDown() {
        server.shutdown()
        WooCommerceLoggerHolder.logger = null
        WooCommerceLoggerHolder.minLevel = LogLevel.ERROR
    }

    /** Successful HTTP responses should turn into Result.Success payloads. */
    @Test
    fun successfulResponseEmitsResultSuccess() {
        server.enqueue(MockResponse().setBody("""{"id": 1, "name": "Sample"}"""))

        val result = service.fetchProduct().execute().body()

        assertTrue(result is Result.Success)
        assertEquals("Sample", (result as Result.Success).data.name)
    }

    /** HTTP errors should map to Result.Error and log the failure. */
    @Test
    fun httpErrorResponseEmitsResultErrorAndLogs() {
        val entries = mutableListOf<Pair<LogLevel, String>>()
        WooCommerceLoggerHolder.minLevel = LogLevel.DEBUG
        WooCommerceLoggerHolder.logger = WooCommerceLogger { level, message, _ ->
            entries += level to message
        }
        server.enqueue(
            MockResponse()
                .setStatus("HTTP/1.1 404 Not Found")
                .setBody("""{"code":"not_found"}""")
        )

        val result = service.fetchProduct().execute().body()

        assertTrue(result is Result.Error)
        result as Result.Error
        assertTrue(result.message.contains("HTTP 404"))
        assertEquals("""{"code":"not_found"}""", result.details)
        assertTrue(entries.any { (level, message) ->
            level == LogLevel.ERROR && message.contains("HTTP 404")
        })
    }

    /** Success responses without a body should emit Result.Error and warn via logger. */
    @Test
    fun emptyBodyResponseEmitsErrorAndWarns() {
        val entries = mutableListOf<Pair<LogLevel, String>>()
        WooCommerceLoggerHolder.minLevel = LogLevel.DEBUG
        WooCommerceLoggerHolder.logger = WooCommerceLogger { level, message, _ ->
            entries += level to message
        }
        server.enqueue(MockResponse().setResponseCode(204))

        val result = service.fetchProduct().execute().body()

        assertTrue(result is Result.Error)
        result as Result.Error
        assertEquals("HTTP 204", result.message)
        assertTrue(result.details?.contains("/products/1") == true)
        assertTrue(entries.any { (level, message) ->
            level == LogLevel.WARN && message.contains("HTTP 204")
        })
    }
}
