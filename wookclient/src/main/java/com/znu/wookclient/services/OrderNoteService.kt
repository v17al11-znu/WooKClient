package com.znu.wookclient.services

import com.znu.wookclient.model.order.OrderNote
import com.znu.wookclient.util.Result
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#order-notes
 * Retrofit service for order note operations.
 */
internal interface OrderNoteService {

    /** Retrieves a specific order note tied to an order. */
    @GET("orders/{order_id}/notes/{id}")
    suspend fun getOrderNote(
        @Path("order_id") orderId: Long,
        @Path("id") id: Long
    ): Result<OrderNote>

    /** Lists order notes for an order with optional type filtering. */
    @GET("orders/{order_id}/notes")
    suspend fun listOrderNotes(
        @Path("order_id") orderId: Long,
        @Query("type") type: String? = null
    ): Result<List<OrderNote>>

    /** Creates a new note associated with an order. */
    @POST("orders/{order_id}/notes")
    suspend fun createOrderNote(
        @Path("order_id") orderId: Long,
        @Body note: OrderNote
    ): Result<OrderNote>

    /** Deletes an order note optionally forcing permanent removal. */
    @DELETE("orders/{order_id}/notes/{id}")
    suspend fun deleteOrderNote(
        @Path("order_id") orderId: Long,
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null
    ): Result<OrderNote>
}
