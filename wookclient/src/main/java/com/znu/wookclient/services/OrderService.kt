package com.znu.wookclient.services

import com.znu.wookclient.model.order.Order
import com.znu.wookclient.util.Result
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service interface for WooCommerce Order endpoints.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#orders
 */
internal interface OrderService {

    /** Retrieves a single order by its identifier. */
    @GET("orders/{id}")
    suspend fun getOrder(@Path("id") id: Long): Result<Order>

    /**
     * Lists orders applying optional pagination, search, and filter arguments.
     */
    @GET("orders")
    suspend fun listOrders(
        // Pagination
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("offset") offset: Int? = null,

        // Search
        @Query("search") search: String? = null,

        // Date filters
        @Query("after") after: String? = null,
        @Query("before") before: String? = null,
        @Query("modified_after") modifiedAfter: String? = null,
        @Query("modified_before") modifiedBefore: String? = null,

        // ID filters
        @Query("include") include: String? = null,
        @Query("exclude") exclude: String? = null,
        @Query("parent") parent: String? = null,
        @Query("parent_exclude") parentExclude: String? = null,

        // Status & customer filters
        @Query("status") status: String? = null,
        @Query("customer") customer: Long? = null,
        @Query("product") product: Long? = null,

        // Sorting
        @Query("order") order: String? = null,
        @Query("orderby") orderby: String? = null,

        // Decimal points
        @Query("dp") dp: Int? = null
    ): Result<List<Order>>

    /** Creates a new order and returns the remote representation. */
    @POST("orders")
    suspend fun createOrder(@Body order: Order): Result<Order>

    /** Updates an order with new field values. */
    @PUT("orders/{id}")
    suspend fun updateOrder(
        @Path("id") id: Long,
        @Body order: Order
    ): Result<Order>

    /** Deletes an order, optionally forcing permanent removal. */
    @DELETE("orders/{id}")
    suspend fun deleteOrder(
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null
    ): Result<Order>
}
