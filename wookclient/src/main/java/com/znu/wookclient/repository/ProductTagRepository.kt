package com.znu.wookclient.repository

import com.znu.wookclient.model.product.ProductTag
import com.znu.wookclient.util.Result

/**
 * Repository contract for WooCommerce product tag operations.
 *
 * Gives consumers a single place to extend tag management behavior (caching, validation, etc.)
 * without talking to Retrofit services directly.
 */
interface ProductTagRepository {

    /**
     * Retrieves a product tag by id with error handling.
     *
     * @param id WooCommerce tag identifier.
     * @return [Result.Success] with the tag payload or [Result.Error] on failure.
     */
    suspend fun getTag(id: Long): Result<ProductTag>

    /**
     * Lists tags applying optional pagination and search filters.
     *
     * @param page Result page to request.
     * @param perPage Number of tags per page.
     * @param search Search term applied to name/slug.
     * @param order Sort direction.
     * @param orderby Field used for ordering results.
     * @return [Result.Success] with the tag list or [Result.Error] when loading fails.
     */
    suspend fun listTags(
        page: Int? = null,
        perPage: Int? = null,
        search: String? = null,
        order: String? = null,
        orderby: String? = null
    ): Result<List<ProductTag>>

    /**
     * Creates a product tag returning the remote representation.
     *
     * @param tag Payload describing the tag to create.
     * @return [Result.Success] with the created tag or [Result.Error] on failure.
     */
    suspend fun createTag(tag: ProductTag): Result<ProductTag>

    /**
     * Updates a product tag in WooCommerce.
     *
     * @param id WooCommerce tag identifier.
     * @param tag Payload containing the updated values.
     * @return [Result.Success] with the updated tag or [Result.Error] when update fails.
     */
    suspend fun updateTag(id: Long, tag: ProductTag): Result<ProductTag>

    /**
     * Deletes a tag optionally forcing permanent removal.
     *
     * @param id WooCommerce tag identifier.
     * @param force When true, permanently deletes the tag.
     * @return [Result.Success] with the removed tag or [Result.Error] on failure.
     */
    suspend fun deleteTag(id: Long, force: Boolean? = null): Result<ProductTag>
}
