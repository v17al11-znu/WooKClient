package com.znu.wookclient.repository

import com.znu.wookclient.model.order.OrderNote
import com.znu.wookclient.util.Result

/**
 * Repository contract for order note operations backed by WooCommerce.
 *
 * Extend this interface if you need to enrich the basic network behavior with queuing,
 * optimistic UI updates, or cross-cutting concerns such as logging.
 */
interface OrderNoteRepository {

    /**
     * Retrieves a single order note for a given order.
     *
     * @param orderId WooCommerce order identifier.
     * @param id Note identifier scoped to the order.
     * @return [Result.Success] with the note or [Result.Error] when retrieval fails.
     */
    suspend fun getOrderNote(orderId: Long, id: Long): Result<OrderNote>

    /**
     * Lists notes for an order optionally filtered by WooCommerce note type.
     *
     * @param orderId WooCommerce order identifier.
     * @param type Optional WooCommerce note type filter.
     * @return [Result.Success] with all matching notes or [Result.Error] when the network call fails.
     */
    suspend fun listOrderNotes(orderId: Long, type: String? = null): Result<List<OrderNote>>

    /**
     * Creates an order note and returns the remote response.
     *
     * @param orderId WooCommerce order identifier.
     * @param note Payload describing the note to create.
     * @return [Result.Success] with the created note or [Result.Error] if creation fails.
     */
    suspend fun createOrderNote(orderId: Long, note: OrderNote): Result<OrderNote>

    /**
     * Deletes an order note optionally forcing permanent removal.
     *
     * @param orderId WooCommerce order identifier.
     * @param id Note identifier scoped to the order.
     * @param force When true, permanently deletes the note.
     * @return [Result.Success] with the removed note or [Result.Error] when deletion fails.
     */
    suspend fun deleteOrderNote(orderId: Long, id: Long, force: Boolean? = null): Result<OrderNote>
}
