package com.znu.wookclient.repository

import com.znu.wookclient.model.order.Refund
import com.znu.wookclient.util.Result

/**
 * Repository contract exposing refund operations powered by WooCommerce.
 *
 * Consumers may provide alternative implementations to add auditing, compliance steps,
 * or reconciliation logic while keeping the same [Result]-centric API signature.
 */
interface RefundRepository {

    /**
     * Retrieves a refund for a particular order.
     *
     * @param orderId WooCommerce order identifier.
     * @param id Refund identifier scoped to the order.
     * @return [Result.Success] with the refund or [Result.Error] when retrieval fails.
     */
    suspend fun getRefund(orderId: Long, id: Long): Result<Refund>

    /**
     * Lists refunds for an order with pagination support.
     *
     * @param orderId WooCommerce order identifier.
     * @param page Result page to request.
     * @param perPage Number of refunds per page.
     * @return [Result.Success] with the refund list or [Result.Error] if the request fails.
     */
    suspend fun listRefunds(
        orderId: Long,
        page: Int? = null,
        perPage: Int? = null
    ): Result<List<Refund>>

    /**
     * Creates a refund entry for an order.
     *
     * @param orderId WooCommerce order identifier.
     * @param refund Payload describing the refund to create.
     * @return [Result.Success] with the created refund or [Result.Error] on failure.
     */
    suspend fun createRefund(orderId: Long, refund: Refund): Result<Refund>

    /**
     * Deletes a refund optionally forcing removal.
     *
     * @param orderId WooCommerce order identifier.
     * @param id Refund identifier scoped to the order.
     * @param force When true, permanently deletes the refund.
     * @return [Result.Success] with the removed refund or [Result.Error] when deletion fails.
     */
    suspend fun deleteRefund(orderId: Long, id: Long, force: Boolean? = null): Result<Refund>
}
