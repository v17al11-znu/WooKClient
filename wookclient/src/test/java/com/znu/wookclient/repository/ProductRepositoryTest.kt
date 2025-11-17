package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.ProductService
import com.znu.wookclient.model.product.Product
import com.znu.wookclient.model.product.ProductAttributeTerm
import com.znu.wookclient.model.product.ProductCategory
import com.znu.wookclient.repository.impl.ProductRemoteRepository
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
 * Unit tests for [ProductRepository] ensuring request orchestration and error handling.
 */
class ProductRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: ProductRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = ProductRemoteRepository(retrofit.create(ProductService::class.java))
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    /** listProducts should pass query parameters and parse the response payload. */
    @Test
    fun listProductsReturnsSuccessAndPreservesQueryParams() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id": 1, "name": "Coffee", "price": "12.5"}
        ]"""))

        val result = repository.listProducts(
            page = 2,
            perPage = 5,
            category = "10",
            brand = "24",
            attribute = listOf("pa_memory", "pa_bus_speed"),
            attributeTerm = listOf("8", "3200")
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/products", url.encodedPath)
        assertEquals("2", url.queryParameter("page"))
        assertEquals("5", url.queryParameter("per_page"))
        assertEquals("10", url.queryParameter("category"))
        assertEquals("24", url.queryParameter("brand"))
        assertEquals(listOf("pa_memory", "pa_bus_speed"), url.queryParameterValues("attribute"))
        assertEquals(listOf("8", "3200"), url.queryParameterValues("attribute_term"))
        assertTrue(result is Result.Success)
        val products = (result as Result.Success<List<Product>>).data
        assertEquals(1, products.size)
        assertEquals("Coffee", products.first().name)
        assertEquals(12.5, products.first().price ?: 0.0, 0.0)
    }

    /** getProduct should fetch a single record. */
    @Test
    fun getProductReturnsSingleProduct() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":5,"name":"Tea"}"""))

        val result = repository.getProduct(5)

        val recorded = server.takeRequest()
        assertEquals("GET", recorded.method)
        assertEquals("/products/5", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals(5L, (result as Result.Success).data.id)
    }

    /** updateProduct should PUT payload and return the updated resource. */
    @Test
    fun updateProductSendsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":9,"name":"Updated"}"""))

        val result = repository.updateProduct(9, Product(name = "Updated"))

        val recorded = server.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/products/9", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Updated"))
        assertTrue(result is Result.Success)
        assertEquals("Updated", (result as Result.Success).data.name)
    }

    /** deleteProduct should include force flag when provided. */
    @Test
    fun deleteProductIncludesForceQuery() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":11}"""))

        val result = repository.deleteProduct(11, force = true)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/products/11", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertTrue(result is Result.Success)
        assertEquals(11L, (result as Result.Success).data.id)
    }

    /** listCategories should return payload and pass filters. */
    @Test
    fun listCategoriesReturnsResults() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":2,"name":"Beverages"}
        ]"""))

        val result = repository.listCategories(
            page = 1,
            perPage = 15,
            search = "bev",
            parent = 0,
            order = "asc",
            orderby = "name"
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("1", url.queryParameter("page"))
        assertEquals("15", url.queryParameter("per_page"))
        assertEquals("bev", url.queryParameter("search"))
        assertEquals("0", url.queryParameter("parent"))
        assertEquals("asc", url.queryParameter("order"))
        assertEquals("name", url.queryParameter("orderby"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<ProductCategory>>).data.size)
    }

    /** getCategory should hit the correct endpoint and decode the body. */
    @Test
    fun getCategoryReturnsSingleEntry() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":4,"name":"Snacks"}"""))

        val result = repository.getCategory(4)

        val recorded = server.takeRequest()
        assertEquals("/products/categories/4", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals("Snacks", (result as Result.Success).data.name)
    }

    /** listAttributeTerms should include all optional filters. */
    @Test
    fun listAttributeTermsAppliesFilters() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":6,"name":"Large"}
        ]"""))

        val result = repository.listAttributeTerms(
            attributeId = 4,
            page = 1,
            perPage = 10,
            search = "L",
            hideEmpty = true,
            order = "asc",
            orderby = "name"
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/products/attributes/4/terms", url.encodedPath)
        assertEquals("1", url.queryParameter("page"))
        assertEquals("10", url.queryParameter("per_page"))
        assertEquals("L", url.queryParameter("search"))
        assertEquals("true", url.queryParameter("hide_empty"))
        assertEquals("asc", url.queryParameter("order"))
        assertEquals("name", url.queryParameter("orderby"))
        assertTrue(result is Result.Success)
        assertEquals(6L, (result as Result.Success<List<ProductAttributeTerm>>).data.first().id)
    }

    /** listProducts should surface errors when the backend fails. */
    @Test
    fun listProductsReturnsErrorOnHttpFailure() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = repository.listProducts()

        assertTrue(result is Result.Error)
    }
}
