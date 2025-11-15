package com.znu.wookclient.repository

import com.znu.wookclient.model.customer.Customer
import com.znu.wookclient.util.Result

/**
 * Repository contract for WooCommerce customer operations.
 *
 * Clients of the library can implement this interface to inject domain-specific requirements
 * (for example, local persistence or auditing) without touching underlying Retrofit services.
 */
interface CustomerRepository {

    /**
     * Retrieves a customer by identifier.
     *
     * @param id WooCommerce customer identifier.
     * @return [Result.Success] with the customer payload or [Result.Error] on failure.
     */
    suspend fun getCustomer(id: Long): Result<Customer>

    /**
     * Lists customers with optional pagination, email, and role filters.
     *
     * @param page Result page to request.
     * @param perPage Number of customers per page.
     * @param offset Offset from the first record.
     * @param search Search term applied to name/email.
     * @param email Exact email filter.
     * @param include Comma-separated customer IDs to include.
     * @param exclude Comma-separated customer IDs to exclude.
     * @param role WooCommerce role slug to filter by.
     * @param order Sorting direction ("asc" or "desc").
     * @param orderby Field to sort by.
     * @return [Result.Success] with the matching customers or [Result.Error] when loading fails.
     */
    suspend fun listCustomers(
        page: Int? = null,
        perPage: Int? = null,
        offset: Int? = null,
        search: String? = null,
        email: String? = null,
        include: String? = null,
        exclude: String? = null,
        role: String? = null,
        order: String? = null,
        orderby: String? = null
    ): Result<List<Customer>>

    /**
     * Creates a customer in WooCommerce.
     *
     * @param customer Customer payload to create.
     * @return [Result.Success] with the created record or [Result.Error] on failure.
     */
    suspend fun createCustomer(customer: Customer): Result<Customer>

    /**
     * Updates a customer record.
     *
     * @param id WooCommerce customer identifier.
     * @param customer Payload containing updated fields.
     * @return [Result.Success] with the updated customer or [Result.Error] on failure.
     */
    suspend fun updateCustomer(id: Long, customer: Customer): Result<Customer>

    /**
     * Deletes a customer optionally reassigning resources.
     *
     * @param id WooCommerce customer identifier.
     * @param force When true, permanently removes the customer.
     * @param reassign New owner for orphaned resources such as orders.
     * @return [Result.Success] with the removed customer or [Result.Error] when deletion fails.
     */
    suspend fun deleteCustomer(id: Long, force: Boolean? = null, reassign: Long? = null): Result<Customer>
}
