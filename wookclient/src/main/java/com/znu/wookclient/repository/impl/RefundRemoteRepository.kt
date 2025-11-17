package com.znu.wookclient.repository.impl

import com.znu.wookclient.services.RefundService
import com.znu.wookclient.model.order.Refund
import com.znu.wookclient.repository.RefundRepository
import com.znu.wookclient.util.Result

/**
 * Default [RefundRepository] implementation that mirrors the WooCommerce REST API surface.
 * Clients can extend this to add memoization, validation, or auditing of refund operations.
 */
internal class RefundRemoteRepository(
    private val service: RefundService
) : RefundRepository {

    override suspend fun getRefund(orderId: Long, id: Long): Result<Refund> =
        service.getRefund(orderId, id)

    override suspend fun listRefunds(
        orderId: Long,
        page: Int?,
        perPage: Int?
    ): Result<List<Refund>> = service.listRefunds(orderId, page, perPage)

    override suspend fun createRefund(orderId: Long, refund: Refund): Result<Refund> =
        service.createRefund(orderId, refund)

    override suspend fun deleteRefund(orderId: Long, id: Long, force: Boolean?): Result<Refund> =
        service.deleteRefund(orderId, id, force)
}
