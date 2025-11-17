package com.znu.wookclient.services

import com.znu.wookclient.model.coupon.Coupon
import com.znu.wookclient.util.Result
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service exposing WooCommerce coupon endpoints.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#coupons
 */
internal interface CouponService {

    /** Retrieves a single coupon by its identifier. */
    @GET("coupons/{id}")
    suspend fun getCoupon(@Path("id") id: Long): Result<Coupon>

    /**
     * Lists coupons using optional filters such as pagination, search, and code matching.
     */
    @GET("coupons")
    suspend fun listCoupons(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("search") search: String? = null,
        @Query("after") after: String? = null,
        @Query("before") before: String? = null,
        @Query("code") code: String? = null
    ): Result<List<Coupon>>

    /** Creates a new coupon resource. */
    @POST("coupons")
    suspend fun createCoupon(@Body coupon: Coupon): Result<Coupon>

    /** Updates the fields of an existing coupon. */
    @PUT("coupons/{id}")
    suspend fun updateCoupon(@Path("id") id: Long, @Body coupon: Coupon): Result<Coupon>

    /** Deletes a coupon optionally forcing permanent removal. */
    @DELETE("coupons/{id}")
    suspend fun deleteCoupon(
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null
    ): Result<Coupon>
}
