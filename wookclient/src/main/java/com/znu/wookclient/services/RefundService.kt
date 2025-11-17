package com.znu.wookclient.services

import com.znu.wookclient.model.order.Refund
import com.znu.wookclient.util.Result
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service exposing order refund endpoints.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#refunds
 */
internal interface RefundService {

    /** Retrieves a specific refund for an order. */
    @GET("orders/{order_id}/refunds/{id}")
    suspend fun getRefund(
        @Path("order_id") orderId: Long,
        @Path("id") id: Long
    ): Result<Refund>

    /** Lists refunds for an order with optional pagination parameters. */
    @GET("orders/{order_id}/refunds")
    suspend fun listRefunds(
        @Path("order_id") orderId: Long,
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): Result<List<Refund>>

    /** Creates a new refund entry for an order. */
    @POST("orders/{order_id}/refunds")
    suspend fun createRefund(
        @Path("order_id") orderId: Long,
        @Body refund: Refund
    ): Result<Refund>

    /** Deletes a refund optionally forcing permanent removal. */
    @DELETE("orders/{order_id}/refunds/{id}")
    suspend fun deleteRefund(
        @Path("order_id") orderId: Long,
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null
    ): Result<Refund>
}
