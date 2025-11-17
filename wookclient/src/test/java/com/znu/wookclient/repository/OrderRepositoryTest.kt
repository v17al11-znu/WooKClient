package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.OrderService
import com.znu.wookclient.model.order.Order
import com.znu.wookclient.model.order.ProductItem
import com.znu.wookclient.repository.impl.OrderRemoteRepository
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
 * Unit tests for [OrderRepository] covering success and failure scenarios.
 */
class OrderRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: OrderRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = OrderRemoteRepository(retrofit.create(OrderService::class.java))
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    /** createOrder should post the payload and decode the returned order. */
    @Test
    fun createOrderPostsPayloadAndReturnsSuccess() = runTest {
        server.enqueue(MockResponse().setBody("""{
            "id": 42,
            "line_items": [{"product_id": 7, "quantity": 2}]
        }"""))

        val order = Order(lineItems = listOf(ProductItem(productId = 7, quantity = 2)))
        val result = repository.createOrder(order)

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        val body = recorded.body.readUtf8()
        assertTrue(body.contains("\"product_id\":7"))
        assertTrue(result is Result.Success)
        assertEquals(42L, (result as Result.Success).data.id)
    }

    /** createOrder should surface an error when the server fails. */
    @Test
    fun createOrderReturnsErrorOnFailure() = runTest {
        server.enqueue(MockResponse().setResponseCode(400))
        val order = Order(lineItems = listOf(ProductItem(productId = 1, quantity = 1)))

        val result = repository.createOrder(order)

        assertTrue(result is Result.Error)
    }

    /** getOrder should fetch and decode the order. */
    @Test
    fun getOrderReturnsSuccess() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":55,"number":"10055"}"""))

        val result = repository.getOrder(55)

        val recorded = server.takeRequest()
        assertEquals("/orders/55", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals(55L, (result as Result.Success).data.id)
    }

    /** listOrders should pass through filters. */
    @Test
    fun listOrdersAppliesFilters() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":1,"status":"processing"}
        ]"""))

        val result = repository.listOrders(
            page = 1,
            perPage = 5,
            offset = 2,
            search = "abc",
            after = "2024-01-01",
            before = "2024-02-01",
            modifiedAfter = "2024-01-02",
            modifiedBefore = "2024-01-31",
            include = "1,2",
            exclude = "3",
            parent = "0",
            parentExclude = "9",
            status = "processing",
            customer = 77,
            product = 33,
            order = "asc",
            orderby = "date",
            dp = 2
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("1", url.queryParameter("page"))
        assertEquals("5", url.queryParameter("per_page"))
        assertEquals("2", url.queryParameter("offset"))
        assertEquals("abc", url.queryParameter("search"))
        assertEquals("2024-01-01", url.queryParameter("after"))
        assertEquals("2024-02-01", url.queryParameter("before"))
        assertEquals("2024-01-02", url.queryParameter("modified_after"))
        assertEquals("2024-01-31", url.queryParameter("modified_before"))
        assertEquals("1,2", url.queryParameter("include"))
        assertEquals("3", url.queryParameter("exclude"))
        assertEquals("0", url.queryParameter("parent"))
        assertEquals("9", url.queryParameter("parent_exclude"))
        assertEquals("processing", url.queryParameter("status"))
        assertEquals("77", url.queryParameter("customer"))
        assertEquals("33", url.queryParameter("product"))
        assertEquals("asc", url.queryParameter("order"))
        assertEquals("date", url.queryParameter("orderby"))
        assertEquals("2", url.queryParameter("dp"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<Order>>).data.size)
    }

    /** updateOrder should PUT payload and return the updated resource. */
    @Test
    fun updateOrderSendsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":77,"number":"101"}"""))

        val result = repository.updateOrder(77, Order(number = "101"))

        val recorded = server.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/orders/77", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("101"))
        assertTrue(result is Result.Success)
        assertEquals("101", (result as Result.Success).data.number)
    }

    /** deleteOrder should include the force flag when supplied. */
    @Test
    fun deleteOrderIncludesForceFlag() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":90}"""))

        val result = repository.deleteOrder(90, force = true)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/orders/90", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertTrue(result is Result.Success)
        assertEquals(90L, (result as Result.Success).data.id)
    }
}
