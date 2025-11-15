package com.znu.wookclient.api

import com.znu.wookclient.util.AuthInterceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Base64

/**
 * Validates that [AuthInterceptor] adds expected HTTP headers.
 */
class AuthInterceptorTest {

    private lateinit var server: MockWebServer

    @Before
    fun setup() {
        server = MockWebServer().apply { enqueue(MockResponse().setBody("{}")) }
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    /** Interceptor should add Basic auth and Accept headers to outgoing requests. */
    @Test
    fun addsBasicAuthHeaderWithProvidedCredentials() {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor("ck_key", "cs_secret"))
            .build()

        val request = Request.Builder()
            .url(server.url("/products"))
            .build()

        client.newCall(request).execute().use {}

        val recorded = server.takeRequest()
        val expected = "Basic " + Base64.getEncoder().encodeToString("ck_key:cs_secret".toByteArray())
        assertEquals(expected, recorded.getHeader("Authorization"))
        assertEquals("application/json", recorded.getHeader("Accept"))
    }
}
