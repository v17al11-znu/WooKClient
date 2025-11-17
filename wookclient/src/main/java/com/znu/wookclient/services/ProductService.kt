package com.znu.wookclient.services

import com.znu.wookclient.model.product.Product
import com.znu.wookclient.model.product.ProductCategory
import com.znu.wookclient.model.product.ProductAttributeTerm
import com.znu.wookclient.util.Result
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#products
 * Retrofit service interface for WooCommerce Product endpoints.
 */
internal interface ProductService {
    
    /**
     * Get a single product by ID.
     */
    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Long): Result<Product>
    
    /**
     * List all products with extensive filtering options.
     */
    @GET("products")
    suspend fun listProducts(
        // Pagination
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("offset") offset: Int? = null,
        
        // Search
        @Query("search") search: String? = null,
        
        // Date filters
        @Query("after") after: String? = null,
        @Query("before") before: String? = null,
        @Query("modified_after") modifiedAfter: String? = null,
        @Query("modified_before") modifiedBefore: String? = null,
        
        // ID filters
        @Query("include") include: String? = null,
        @Query("exclude") exclude: String? = null,
        @Query("parent") parent: String? = null,
        @Query("parent_exclude") parentExclude: String? = null,
        
        // Attribute filters
        @Query("slug") slug: String? = null,
        @Query("status") status: String? = null,
        @Query("type") type: String? = null,
        @Query("sku") sku: String? = null,
        @Query("featured") featured: Boolean? = null,
        @Query("category") category: String? = null,
        @Query("tag") tag: String? = null,
        @Query("brand") brand: String? = null,
        @Query("shipping_class") shippingClass: String? = null,
        @Query("attribute") attribute: List<String>? = null,
        @Query("attribute_term") attributeTerm: List<String>? = null,
        
        // Price & stock filters
        @Query("on_sale") onSale: Boolean? = null,
        @Query("min_price") minPrice: String? = null,
        @Query("max_price") maxPrice: String? = null,
        @Query("stock_status") stockStatus: String? = null,
        
        // Sorting
        @Query("order") order: String? = null,
        @Query("orderby") orderby: String? = null
    ): Result<List<Product>>
    
    /**
     * Update a product.
     */
    @PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Body product: Product
    ): Result<Product>
    
    /**
     * Delete a product.
     */
    @DELETE("products/{id}")
    suspend fun deleteProduct(
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null
    ): Result<Product>
    
    /**
     * List all product categories.
     */
    @GET("products/categories")
    suspend fun listCategories(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("search") search: String? = null,
        @Query("parent") parent: Long? = null,
        @Query("order") order: String? = null,
        @Query("orderby") orderby: String? = null
    ): Result<List<ProductCategory>>

    /**
     * Get a single category by ID.
     */
    @GET("products/categories/{id}")
    suspend fun getCategory(@Path("id") id: Long): Result<ProductCategory>

    /**
     * List terms for a specific attribute.
     */
    @GET("products/attributes/{attribute_id}/terms")
    suspend fun listAttributeTerms(
        @Path("attribute_id") attributeId: Long,
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("search") search: String? = null,
        @Query("hide_empty") hideEmpty: Boolean? = null,
        @Query("order") order: String? = null,
        @Query("orderby") orderby: String? = null
    ): Result<List<ProductAttributeTerm>>
}
