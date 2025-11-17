package com.znu.wookclient.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.services.CouponService
import com.znu.wookclient.model.coupon.Coupon
import com.znu.wookclient.repository.impl.CouponRemoteRepository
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
 * Coverage for [CouponRepository] ensuring every method delegates to the network layer correctly.
 */
class CouponRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private lateinit var server: MockWebServer
    private lateinit var repository: CouponRepository

    @Before
    fun setup() {
        server = MockWebServer()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = CouponRemoteRepository(retrofit.create(CouponService::class.java))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getCouponReturnsSuccess() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":5,"code":"SAVE10"}"""))

        val result = repository.getCoupon(5)

        val recorded = server.takeRequest()
        assertEquals("/coupons/5", recorded.path)
        assertTrue(result is Result.Success)
        assertEquals("SAVE10", (result as Result.Success).data.code)
    }

    @Test
    fun listCouponsAppliesFilters() = runTest {
        server.enqueue(MockResponse().setBody("""[
            {"id":1,"code":"SAVE10"}
        ]"""))

        val result = repository.listCoupons(
            page = 1,
            perPage = 25,
            search = "save",
            after = "2024-01-01",
            before = "2024-02-01",
            code = "SAVE10"
        )

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("1", url.queryParameter("page"))
        assertEquals("25", url.queryParameter("per_page"))
        assertEquals("save", url.queryParameter("search"))
        assertEquals("2024-01-01", url.queryParameter("after"))
        assertEquals("2024-02-01", url.queryParameter("before"))
        assertEquals("SAVE10", url.queryParameter("code"))
        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success<List<Coupon>>).data.size)
    }

    @Test
    fun createCouponPostsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":2,"code":"NEW"}"""))

        val result = repository.createCoupon(Coupon(code = "NEW"))

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/coupons", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("NEW"))
        assertTrue(result is Result.Success)
        assertEquals("NEW", (result as Result.Success).data.code)
    }

    @Test
    fun updateCouponSendsPayload() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":3,"code":"UPDATED"}"""))

        val result = repository.updateCoupon(3, Coupon(code = "UPDATED"))

        val recorded = server.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/coupons/3", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("UPDATED"))
        assertTrue(result is Result.Success)
        assertEquals("UPDATED", (result as Result.Success).data.code)
    }

    @Test
    fun deleteCouponIncludesForceFlag() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":4}"""))

        val result = repository.deleteCoupon(4, force = true)

        val recorded = server.takeRequest()
        val url = recorded.requestUrl!!
        assertEquals("/coupons/4", url.encodedPath)
        assertEquals("true", url.queryParameter("force"))
        assertTrue(result is Result.Success)
    }

    @Test
    fun listCouponsReturnsErrorOnFailure() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = repository.listCoupons()

        assertTrue(result is Result.Error)
    }
}
