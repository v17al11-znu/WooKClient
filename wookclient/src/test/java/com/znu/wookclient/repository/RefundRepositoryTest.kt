package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.RefundService
import com.znu.wookclient.model.order.Refund
import com.znu.wookclient.repository.impl.RefundRemoteRepository
import com.znu.wookclient.util.Result
import com.znu.wookclient.util.ResultCallAdapterFactory
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit

/**
 * Exercises every [RefundRepository] method.
 */
class RefundRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: RefundRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = RefundRemoteRepository(retrofit.create(RefundService::class.java))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getRefundReturnsSuccess() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":3,"amount":"10.00"}"""))

        val result = repository.getRefund(orderId = 2, id = 3)

        val recorded = server.takeRequest()
        assertEquals("/orders/2/refunds/3", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals(3L, (result as Result.Success).data.id)
    }

    @Test
    fun listRefundsAppliesPagination() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":1,"amount":"5.00"}
        ]"""))

        val result = repository.listRefunds(orderId = 7, page = 2, perPage = 40)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/orders/7/refunds", url.encodedPath)
        assertEquals("2", url.queryParameter("page"))
        assertEquals("40", url.queryParameter("per_page"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<Refund>>).data.size)
    }

    @Test
    fun createRefundPostsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":4,"reason":"Damaged"}"""))

        val result = repository.createRefund(8, Refund(reason = "Damaged"))

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/orders/8/refunds", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Damaged"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun deleteRefundIncludesForceFlag() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":6}"""))

        val result = repository.deleteRefund(orderId = 3, id = 6, force = true)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/orders/3/refunds/6", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun listRefundsReturnsErrorOnFailure() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = repository.listRefunds(orderId = 1)

        assertTrue(result is Result.Error)
    }
}
