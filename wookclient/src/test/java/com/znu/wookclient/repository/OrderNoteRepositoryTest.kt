package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.OrderNoteService
import com.znu.wookclient.model.order.OrderNote
import com.znu.wookclient.repository.impl.OrderNoteRemoteRepository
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
 * Tests verifying [OrderNoteRepository] delegates to the correct endpoints.
 */
class OrderNoteRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: OrderNoteRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = OrderNoteRemoteRepository(retrofit.create(OrderNoteService::class.java))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getOrderNoteReturnsSuccess() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":6,"note":"Packed"}"""))

        val result = repository.getOrderNote(orderId = 10, id = 6)

        val recorded = server.takeRequest()
        assertEquals("/orders/10/notes/6", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals("Packed", (result as Result.Success).data.note)
    }

    @Test
    fun listOrderNotesAppliesTypeFilter() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":1,"note":"Ready"}
        ]"""))

        val result = repository.listOrderNotes(orderId = 5, type = "customer")

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/orders/5/notes", url.encodedPath)
        assertEquals("customer", url.queryParameter("type"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<OrderNote>>).data.size)
    }

    @Test
    fun createOrderNotePostsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":8,"note":"Shipped"}"""))

        val result = repository.createOrderNote(3, OrderNote(note = "Shipped"))

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/orders/3/notes", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Shipped"))
        assertTrue(result is Result.Success)
        assertEquals("Shipped", (result as Result.Success).data.note)
    }

    @Test
    fun deleteOrderNoteIncludesForceFlag() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":9}"""))

        val result = repository.deleteOrderNote(orderId = 4, id = 9, force = true)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/orders/4/notes/9", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertTrue(result is Result.Success)
    }
}
