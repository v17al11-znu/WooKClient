package com.znu.wookclient.repository.impl

import com.znu.wookclient.services.ProductReviewService
import com.znu.wookclient.model.product.ProductReview
import com.znu.wookclient.repository.ProductReviewRepository
import com.znu.wookclient.util.Result

/**
 * Straightforward [ProductReviewRepository] that relays calls to [ProductReviewService].
 * Override it in client code to plug in moderation flows, analytics, or custom storage layers.
 */
internal class ProductReviewRemoteRepository(
    private val service: ProductReviewService
) : ProductReviewRepository {

    override suspend fun getReview(id: Long): Result<ProductReview> = service.getReview(id)

    override suspend fun listReviews(
        page: Int?,
        perPage: Int?,
        product: Long?,
        status: String?
    ): Result<List<ProductReview>> = service.listReviews(page, perPage, product, status)

    override suspend fun createReview(review: ProductReview): Result<ProductReview> =
        service.createReview(review)

    override suspend fun updateReview(id: Long, review: ProductReview): Result<ProductReview> =
        service.updateReview(id, review)

    override suspend fun deleteReview(id: Long, force: Boolean?): Result<ProductReview> =
        service.deleteReview(id, force)
}
