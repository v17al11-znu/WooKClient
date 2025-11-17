package com.znu.wookclient.services

import com.znu.wookclient.model.customer.Customer
import com.znu.wookclient.util.Result
import retrofit2.http.*

/**
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#customers
 * Retrofit service interface for WooCommerce Customer endpoints.
 */
internal interface CustomerService {
    
    /**
     * Get a single customer by ID.
     */
    @GET("customers/{id}")
    suspend fun getCustomer(@Path("id") id: Long): Result<Customer>
    
    /**
     * List all customers with filtering options.
     */
    @GET("customers")
    suspend fun listCustomers(
        // Pagination
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("offset") offset: Int? = null,
        
        // Search
        @Query("search") search: String? = null,
        @Query("email") email: String? = null,
        
        // ID filters
        @Query("include") include: String? = null,
        @Query("exclude") exclude: String? = null,
        
        // Role filter
        @Query("role") role: String? = null,
        
        // Sorting
        @Query("order") order: String? = null,
        @Query("orderby") orderby: String? = null
    ): Result<List<Customer>>
    
    /**
     * Create a new customer.
     */
    @POST("customers")
    suspend fun createCustomer(@Body customer: Customer): Result<Customer>
    
    /**
     * Update a customer.
     */
    @PUT("customers/{id}")
    suspend fun updateCustomer(
        @Path("id") id: Long,
        @Body customer: Customer
    ): Result<Customer>
    
    /**
     * Delete a customer.
     */
    @DELETE("customers/{id}")
    suspend fun deleteCustomer(
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null,
        @Query("reassign") reassign: Long? = null
    ): Result<Customer>
}
