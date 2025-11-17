package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.ProductTagService
import com.znu.wookclient.model.product.ProductTag
import com.znu.wookclient.repository.impl.ProductTagRemoteRepository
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
 * Tests for [ProductTagRepository].
 */
class ProductTagRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: ProductTagRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = ProductTagRemoteRepository(retrofit.create(ProductTagService::class.java))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getTagReturnsSuccess() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":15,"name":"Hot"}"""))

        val result = repository.getTag(15)

        val recorded = server.takeRequest()
        assertEquals("/products/tags/15", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals("Hot", (result as Result.Success).data.name)
    }

    @Test
    fun listTagsAppliesFilters() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":1,"name":"New"}
        ]"""))

        val result = repository.listTags(
            page = 3,
            perPage = 30,
            search = "new",
            order = "asc",
            orderby = "name"
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("3", url.queryParameter("page"))
        assertEquals("30", url.queryParameter("per_page"))
        assertEquals("new", url.queryParameter("search"))
        assertEquals("asc", url.queryParameter("order"))
        assertEquals("name", url.queryParameter("orderby"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<ProductTag>>).data.size)
    }

    @Test
    fun createTagPostsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":2,"name":"Sale"}"""))

        val result = repository.createTag(ProductTag(name = "Sale"))

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/products/tags", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Sale"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun updateTagSendsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":5,"name":"Updated"}"""))

        val result = repository.updateTag(5, ProductTag(name = "Updated"))

        val recorded = server.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/products/tags/5", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("Updated"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun deleteTagIncludesForceFlag() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":6}"""))

        val result = repository.deleteTag(6, force = true)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/products/tags/6", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun listTagsReturnsErrorOnFailure() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = repository.listTags()

        assertTrue(result is Result.Error)
    }
}
