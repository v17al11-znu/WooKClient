package com.znu.wookclient.repository.impl

import com.znu.wookclient.services.OrderNoteService
import com.znu.wookclient.model.order.OrderNote
import com.znu.wookclient.repository.OrderNoteRepository
import com.znu.wookclient.util.Result

/**
 * Minimal [OrderNoteRepository] implementation that forwards network calls to [OrderNoteService].
 * Swap this class out if you need richer behaviors like optimistic updates or offline queueing.
 */
internal class OrderNoteRemoteRepository(
    private val service: OrderNoteService
) : OrderNoteRepository {

    override suspend fun getOrderNote(orderId: Long, id: Long): Result<OrderNote> =
        service.getOrderNote(orderId, id)

    override suspend fun listOrderNotes(orderId: Long, type: String?): Result<List<OrderNote>> =
        service.listOrderNotes(orderId, type)

    override suspend fun createOrderNote(orderId: Long, note: OrderNote): Result<OrderNote> =
        service.createOrderNote(orderId, note)

    override suspend fun deleteOrderNote(
        orderId: Long,
        id: Long,
        force: Boolean?
    ): Result<OrderNote> = service.deleteOrderNote(orderId, id, force)
}
