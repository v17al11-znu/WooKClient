package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.ProductReviewService
import com.znu.wookclient.model.product.ProductReview
import com.znu.wookclient.repository.impl.ProductReviewRemoteRepository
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
 * Ensures [ProductReviewRepository] forwards calls to Retrofit endpoints correctly.
 */
class ProductReviewRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: ProductReviewRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = ProductReviewRemoteRepository(retrofit.create(ProductReviewService::class.java))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getReviewReturnsSuccess() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":7,"product_id":10}"""))

        val result = repository.getReview(7)

        val recorded = server.takeRequest()
        assertEquals("/products/reviews/7", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals(7L, (result as Result.Success).data.id)
    }

    @Test
    fun listReviewsAppliesFilters() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":1,"status":"approved"}
        ]"""))

        val result = repository.listReviews(
            page = 2,
            perPage = 50,
            product = 10,
            status = "approved"
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("2", url.queryParameter("page"))
        assertEquals("50", url.queryParameter("per_page"))
        assertEquals("10", url.queryParameter("product"))
        assertEquals("approved", url.queryParameter("status"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<ProductReview>>).data.size)
    }

    @Test
    fun createReviewPostsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":8,"reviewer":"Jane"}"""))

        val result = repository.createReview(ProductReview(review = "Great"))

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/products/reviews", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Great"))
        assertTrue(result is Result.Success)
        assertEquals(8L, (result as Result.Success).data.id)
    }

    @Test
    fun updateReviewSendsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":9,"review":"Updated"}"""))

        val result = repository.updateReview(9, ProductReview(review = "Updated"))

        val recorded = server.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/products/reviews/9", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Updated"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun deleteReviewIncludesForceFlag() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":12}"""))

        val result = repository.deleteReview(12, force = true)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/products/reviews/12", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun listReviewsReturnsErrorOnFailure() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))

        val result = repository.listReviews()

        assertTrue(result is Result.Error)
    }
}
