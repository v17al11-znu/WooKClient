package com.znu.wookclient.repository.impl

import com.znu.wookclient.services.CustomerService
import com.znu.wookclient.model.customer.Customer
import com.znu.wookclient.repository.CustomerRepository
import com.znu.wookclient.util.Result

/**
 * Default [CustomerRepository] that defers work to the WooCommerce HTTP API.
 * Extend or replace this implementation to inject additional validation, caching, or logging.
 */
internal class CustomerRemoteRepository(
    private val service: CustomerService
) : CustomerRepository {

    override suspend fun getCustomer(id: Long): Result<Customer> = service.getCustomer(id)

    override suspend fun listCustomers(
        page: Int?,
        perPage: Int?,
        offset: Int?,
        search: String?,
        email: String?,
        include: String?,
        exclude: String?,
        role: String?,
        order: String?,
        orderby: String?
    ): Result<List<Customer>> =
        service.listCustomers(
            page,
            perPage,
            offset,
            search,
            email,
            include,
            exclude,
            role,
            order,
            orderby
        )

    override suspend fun createCustomer(customer: Customer): Result<Customer> =
        service.createCustomer(customer)

    override suspend fun updateCustomer(id: Long, customer: Customer): Result<Customer> =
        service.updateCustomer(id, customer)

    override suspend fun deleteCustomer(
        id: Long,
        force: Boolean?,
        reassign: Long?
    ): Result<Customer> = service.deleteCustomer(id, force, reassign)
}
