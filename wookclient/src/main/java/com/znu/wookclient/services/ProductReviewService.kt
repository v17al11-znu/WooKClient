package com.znu.wookclient.services

import com.znu.wookclient.model.product.ProductReview
import com.znu.wookclient.util.Result
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service for product review endpoints.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-reviews
 */
internal interface ProductReviewService {

    /** Fetches a particular review by identifier. */
    @GET("products/reviews/{id}")
    suspend fun getReview(@Path("id") id: Long): Result<ProductReview>

    /** Lists reviews filtering by product, pagination, or status. */
    @GET("products/reviews")
    suspend fun listReviews(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("product") product: Long? = null,
        @Query("status") status: String? = null
    ): Result<List<ProductReview>>

    /** Creates a new product review. */
    @POST("products/reviews")
    suspend fun createReview(@Body review: ProductReview): Result<ProductReview>

    /** Updates an existing review. */
    @PUT("products/reviews/{id}")
    suspend fun updateReview(@Path("id") id: Long, @Body review: ProductReview): Result<ProductReview>

    /** Deletes a review optionally forcing permanent removal. */
    @DELETE("products/reviews/{id}")
    suspend fun deleteReview(
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null
    ): Result<ProductReview>
}
