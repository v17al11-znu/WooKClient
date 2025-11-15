package com.znu.wookclient.repository

import com.znu.wookclient.model.product.ProductReview
import com.znu.wookclient.util.Result

/**
 * Repository contract for WooCommerce product review operations.
 *
 * Override the default implementation to plug in moderation flows, offline queues,
 * or analytics while keeping a stable [Result]-driven API surface for UI layers.
 */
interface ProductReviewRepository {

    /**
     * Retrieves a review by identifier.
     *
     * @param id WooCommerce review identifier.
     * @return [Result.Success] with the review or [Result.Error] on failure.
     */
    suspend fun getReview(id: Long): Result<ProductReview>

    /**
     * Lists reviews with optional pagination and product filters.
     *
     * @param page Result page to request.
     * @param perPage Number of reviews per page.
     * @param product Product identifier to filter by.
     * @param status Review status filter (e.g., "approved").
     * @return [Result.Success] with the reviews or [Result.Error] when the call fails.
     */
    suspend fun listReviews(
        page: Int? = null,
        perPage: Int? = null,
        product: Long? = null,
        status: String? = null
    ): Result<List<ProductReview>>

    /**
     * Creates a review and returns the remote representation.
     *
     * @param review Payload describing the review to create.
     * @return [Result.Success] with the created review or [Result.Error] if creation fails.
     */
    suspend fun createReview(review: ProductReview): Result<ProductReview>

    /**
     * Updates a review by id.
     *
     * @param id WooCommerce review identifier.
     * @param review Payload containing the updated fields.
     * @return [Result.Success] with the updated review or [Result.Error] on failure.
     */
    suspend fun updateReview(id: Long, review: ProductReview): Result<ProductReview>

    /**
     * Deletes a review optionally forcing removal.
     *
     * @param id WooCommerce review identifier.
     * @param force When true, permanently deletes the review.
     * @return [Result.Success] with the removed review or [Result.Error] when deletion fails.
     */
    suspend fun deleteReview(id: Long, force: Boolean? = null): Result<ProductReview>
}
