package com.znu.wookclient.repository

import com.znu.wookclient.model.product.Product
import com.znu.wookclient.model.product.ProductAttributeTerm
import com.znu.wookclient.model.product.ProductCategory
import com.znu.wookclient.util.Result

/**
 * Repository contract that exposes WooCommerce product operations.
 *
 * Consumers can replace the default implementation to add smarter pagination, caching, or
 * to merge remote data with local stores while preserving the same [Result]-based contract.
 */
interface ProductRepository {
    /**
     * Returns a single product by identifier handling exceptions as [Result.Error].
     *
     * @param id WooCommerce product identifier.
     * @return [Result.Success] with the product payload or [Result.Error] on failure.
     */
    suspend fun getProduct(id: Long): Result<Product>

    /**
     * Lists products using optional filters such as pagination, category, and sale flags.
     *
     * @param page Result page to request.
     * @param perPage Number of products per page.
     * @param offset Offset from the first record.
     * @param search Search term applied to product name/description.
     * @param after Lower bound for creation date (ISO-8601).
     * @param before Upper bound for creation date (ISO-8601).
     * @param modifiedAfter Lower bound for modified date (ISO-8601).
     * @param modifiedBefore Upper bound for modified date (ISO-8601).
     * @param include Comma-separated IDs to include.
     * @param exclude Comma-separated IDs to exclude.
     * @param parent Parent IDs to include.
     * @param parentExclude Parent IDs to exclude.
     * @param slug Product slug filter.
     * @param status WooCommerce status filter.
     * @param type Product type filter.
     * @param sku Product SKU filter.
     * @param featured Flag to only show featured products.
     * @param category Category term filter.
     * @param tag Tag term filter.
     * @param brand Brand term filter.
     * @param shippingClass Shipping class filter.
     * @param attribute Attribute slug used for term filtering.
     * @param attributeTerm Attribute term identifier filter.
     * @param onSale Flag limiting results to discounted products.
     * @param minPrice Minimum price filter (string because WooCommerce expects that type).
     * @param maxPrice Maximum price filter.
     * @param stockStatus Stock status filter (e.g., "instock").
     * @param order Sort direction ("asc" or "desc").
     * @param orderby Field to sort by.
     * @return [Result.Success] with the product list or [Result.Error] when the request fails.
     */
    suspend fun listProducts(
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
        slug: String? = null,
        status: String? = null,
        type: String? = null,
        sku: String? = null,
        featured: Boolean? = null,
        category: String? = null,
        tag: String? = null,
        brand: String? = null,
        shippingClass: String? = null,
        attribute: List<String>? = null,
        attributeTerm: List<String>? = null,
        onSale: Boolean? = null,
        minPrice: String? = null,
        maxPrice: String? = null,
        stockStatus: String? = null,
        order: String? = null,
        orderby: String? = null
    ): Result<List<Product>>

    /**
     * Updates a product and wraps the response in [Result].
     *
     * @param id WooCommerce product identifier.
     * @param product Payload describing the desired updates.
     * @return [Result.Success] with the updated product or [Result.Error] on failure.
     */
    suspend fun updateProduct(id: Long, product: Product): Result<Product>

    /**
     * Deletes a product optionally forcing removal and returns a [Result].
     *
     * @param id WooCommerce product identifier.
     * @param force When true, performs a permanent delete rather than trashing.
     * @return [Result.Success] with the removed product or [Result.Error] when deletion fails.
     */
    suspend fun deleteProduct(id: Long, force: Boolean? = null): Result<Product>

    /**
     * Lists product categories with optional pagination arguments.
     *
     * @param page Result page to request.
     * @param perPage Number of categories per page.
     * @param search Search term applied to name/slug.
     * @param parent Parent category filter.
     * @param order Sort direction.
     * @param orderby Field used for ordering results.
     * @return [Result.Success] with the categories or [Result.Error] on failure.
     */
    suspend fun listCategories(
        page: Int? = null,
        perPage: Int? = null,
        search: String? = null,
        parent: Long? = null,
        order: String? = null,
        orderby: String? = null
    ): Result<List<ProductCategory>>

    /**
     * Returns a product category by identifier.
     *
     * @param id WooCommerce category identifier.
     * @return [Result.Success] with the category or [Result.Error] when retrieval fails.
     */
    suspend fun getCategory(id: Long): Result<ProductCategory>

    /**
     * Lists terms for a specific attribute taxonomy.
     *
     * @param attributeId WooCommerce attribute identifier.
     * @param page Result page to request.
     * @param perPage Number of terms per page.
     * @param search Search term applied to term names.
     * @param hideEmpty When true, omits terms that are not assigned to products.
     * @param order Sort direction.
     * @param orderby Field used for ordering results.
     * @return [Result.Success] with the attribute terms or [Result.Error] when the request fails.
     */
    suspend fun listAttributeTerms(
        attributeId: Long,
        page: Int? = null,
        perPage: Int? = null,
        search: String? = null,
        hideEmpty: Boolean? = null,
        order: String? = null,
        orderby: String? = null
    ): Result<List<ProductAttributeTerm>>
}
