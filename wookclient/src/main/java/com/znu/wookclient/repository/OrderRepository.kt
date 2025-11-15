package com.znu.wookclient.repository

import com.znu.wookclient.model.order.Order
import com.znu.wookclient.util.Result

/**
 * Repository contract for WooCommerce order operations.
 *
 * Serves as the primary extension point for consumers who wish to add batching, caching,
 * or domain-specific policies on top of the REST API while keeping a clean [Result] API.
 */
interface OrderRepository {

    /**
     * Retrieves a single order by identifier.
     *
     * @param id WooCommerce order identifier.
     * @return [Result.Success] with the order payload or [Result.Error] on failure.
     */
    suspend fun getOrder(id: Long): Result<Order>

    /**
     * Lists orders with optional pagination, search, and filter parameters.
     *
     * @param page Result page to load.
     * @param perPage Number of orders per page.
     * @param offset Record offset from the first result.
     * @param search Free-text search applied to order data.
     * @param after ISO-8601 timestamp to filter orders created after the value.
     * @param before ISO-8601 timestamp to filter orders created before the value.
     * @param modifiedAfter ISO-8601 timestamp filtering by modified date (lower bound).
     * @param modifiedBefore ISO-8601 timestamp filtering by modified date (upper bound).
     * @param include Comma-separated IDs to include.
     * @param exclude Comma-separated IDs to exclude.
     * @param parent Parent order IDs to include.
     * @param parentExclude Parent order IDs to exclude.
     * @param status WooCommerce status slug to filter by.
     * @param customer Customer identifier filter.
     * @param product Product identifier filter.
     * @param order Sort direction ("asc" or "desc").
     * @param orderby Field to sort by.
     * @param dp Decimal precision for totals.
     * @return [Result.Success] with matching orders or [Result.Error] when the request fails.
     */
    suspend fun listOrders(
        page: Int? = null,
        perPage: Int? = null,
        offset: Int? = null,
        search: String? = null,
        after: String? = null,
        before: String? = null,
        modifiedAfter: String? = null,
        modifiedBefore: String? = null,
        include: String? = null,
        exclude: String? = null,
        parent: String? = null,
        parentExclude: String? = null,
        status: String? = null,
        customer: Long? = null,
        product: Long? = null,
        order: String? = null,
        orderby: String? = null,
        dp: Int? = null
    ): Result<List<Order>>

    /**
     * Creates an order and returns the remote result.
     *
     * @param order Order payload to create remotely.
     * @return [Result.Success] with the created order or [Result.Error] on failure.
     */
    suspend fun createOrder(order: Order): Result<Order>

    /**
     * Updates an order in WooCommerce.
     *
     * @param id WooCommerce order identifier.
     * @param order Payload describing the desired updates.
     * @return [Result.Success] with the updated order or [Result.Error] on failure.
     */
    suspend fun updateOrder(id: Long, order: Order): Result<Order>

    /**
     * Deletes an order optionally forcing removal.
     *
     * @param id WooCommerce order identifier.
     * @param force When true, permanently deletes the order.
     * @return [Result.Success] with the removed order or [Result.Error] when deletion fails.
     */
    suspend fun deleteOrder(id: Long, force: Boolean? = null): Result<Order>
}
