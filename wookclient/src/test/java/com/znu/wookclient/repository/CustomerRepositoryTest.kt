package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.CustomerService
import com.znu.wookclient.model.customer.Customer
import com.znu.wookclient.repository.impl.CustomerRemoteRepository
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
 * Unit tests for [CustomerRepository] interactions.
 */
class CustomerRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: CustomerRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = CustomerRemoteRepository(retrofit.create(CustomerService::class.java))
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    /** createCustomer should POST payload and return the created customer. */
    @Test
    fun createCustomerPostsPayloadAndReturnsCustomer() = runTest {
        server.enqueue(MockResponse().setBody("""{
            "id": 12,
            "email": "test@example.com"
        }"""))

        val result = repository.createCustomer(
            Customer(email = "test@example.com", firstName = "Test", lastName = "User")
        )

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/customers", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals(12L, (result as Result.Success).data.id)
    }

    /** getCustomer should fetch and decode the requested customer. */
    @Test
    fun getCustomerReturnsRequestedRecord() = runTest {
        server.enqueue(MockResponse().setBody("""{
            "id": 7,
            "email": "person@example.com"
        }"""))

        val result = repository.getCustomer(7)

        val recorded = server.takeRequest()
        assertEquals("GET", recorded.method)
        assertEquals("/customers/7", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals(7L, (result as Result.Success).data.id)
    }

    /** listCustomers should include query parameters when provided. */
    @Test
    fun listCustomersAppliesAllFilters() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id": 3, "email": "jane@example.com"}
        ]"""))

        val result = repository.listCustomers(
            page = 1,
            perPage = 20,
            offset = 5,
            search = "jane",
            email = "jane@example.com",
            include = "1,2",
            exclude = "4",
            role = "customer",
            order = "asc",
            orderby = "id"
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("1", url.queryParameter("page"))
        assertEquals("20", url.queryParameter("per_page"))
        assertEquals("5", url.queryParameter("offset"))
        assertEquals("jane", url.queryParameter("search"))
        assertEquals("jane@example.com", url.queryParameter("email"))
        assertEquals("1,2", url.queryParameter("include"))
        assertEquals("4", url.queryParameter("exclude"))
        assertEquals("customer", url.queryParameter("role"))
        assertEquals("asc", url.queryParameter("order"))
        assertEquals("id", url.queryParameter("orderby"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<Customer>>).data.size)
    }

    /** updateCustomer should PUT the payload and return the updated record. */
    @Test
    fun updateCustomerSendsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{
            "id": 8,
            "first_name": "Updated"
        }"""))

        val payload = Customer(firstName = "Updated")
        val result = repository.updateCustomer(8, payload)

        val recorded = server.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/customers/8", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Updated"))
        assertTrue(result is Result.Success)
        assertEquals("Updated", (result as Result.Success).data.firstName)
    }

    /** deleteCustomer should pass through force and reassign flags. */
    @Test
    fun deleteCustomerIncludesForceAndReassign() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":9}"""))

        val result = repository.deleteCustomer(9, force = true, reassign = 10)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/customers/9", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertEquals("10", url.queryParameter("reassign"))
        assertTrue(result is Result.Success)
        assertEquals(9L, (result as Result.Success).data.id)
    }

    /** listCustomers should emit an error when the server responds with failure. */
    @Test
    fun listCustomersReturnsErrorOnException() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        val result = repository.listCustomers()
        assertTrue(result is Result.Error)
    }
}
