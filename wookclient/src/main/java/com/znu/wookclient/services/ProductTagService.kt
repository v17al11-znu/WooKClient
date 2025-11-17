package com.znu.wookclient.services

import com.znu.wookclient.model.product.ProductTag
import com.znu.wookclient.util.Result
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service for product tag endpoints.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-tags
 */
internal interface ProductTagService {

    /** Retrieves a single product tag by identifier. */
    @GET("products/tags/{id}")
    suspend fun getTag(@Path("id") id: Long): Result<ProductTag>

    /** Lists product tags with optional pagination and search parameters. */
    @GET("products/tags")
    suspend fun listTags(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("search") search: String? = null,
        @Query("order") order: String? = null,
        @Query("orderby") orderby: String? = null
    ): Result<List<ProductTag>>

    /** Creates a new product tag. */
    @POST("products/tags")
    suspend fun createTag(@Body tag: ProductTag): Result<ProductTag>

    /** Updates an existing product tag. */
    @PUT("products/tags/{id}")
    suspend fun updateTag(@Path("id") id: Long, @Body tag: ProductTag): Result<ProductTag>

    /** Deletes a product tag optionally forcing permanent removal. */
    @DELETE("products/tags/{id}")
    suspend fun deleteTag(
        @Path("id") id: Long,
        @Query("force") force: Boolean? = null
    ): Result<ProductTag>
}
