package com.znu.wookclient.repository.impl

import com.znu.wookclient.services.OrderService
import com.znu.wookclient.model.order.Order
import com.znu.wookclient.repository.OrderRepository
import com.znu.wookclient.util.Result

/**
 * Thin [OrderRepository] that leaves all networking responsibilities to [OrderService].
 * Ideal for quick integration; replace with a richer implementation to add batching, persistence,
 * or observability hooks.
 */
internal class OrderRemoteRepository(
    private val service: OrderService
) : OrderRepository {

    override suspend fun getOrder(id: Long): Result<Order> = service.getOrder(id)

    override suspend fun listOrders(
        page: Int?,
        perPage: Int?,
        offset: Int?,
        search: String?,
        after: String?,
        before: String?,
        modifiedAfter: String?,
        modifiedBefore: String?,
        include: String?,
        exclude: String?,
        parent: String?,
        parentExclude: String?,
        status: String?,
        customer: Long?,
        product: Long?,
        order: String?,
        orderby: String?,
        dp: Int?
    ): Result<List<Order>> =
        service.listOrders(
            page,
            perPage,
            offset,
            search,
            after,
            before,
            modifiedAfter,
            modifiedBefore,
            include,
            exclude,
            parent,
            parentExclude,
            status,
            customer,
            product,
            order,
            orderby,
            dp
        )

    override suspend fun createOrder(order: Order): Result<Order> = service.createOrder(order)

    override suspend fun updateOrder(id: Long, order: Order): Result<Order> =
        service.updateOrder(id, order)

    override suspend fun deleteOrder(id: Long, force: Boolean?): Result<Order> =
        service.deleteOrder(id, force)
}
