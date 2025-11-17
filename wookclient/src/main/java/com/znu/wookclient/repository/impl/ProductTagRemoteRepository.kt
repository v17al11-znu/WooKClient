package com.znu.wookclient.repository.impl

import com.znu.wookclient.services.ProductTagService
import com.znu.wookclient.model.product.ProductTag
import com.znu.wookclient.repository.ProductTagRepository
import com.znu.wookclient.util.Result

/**
 * Default [ProductTagRepository] implementation that simply proxies to [ProductTagService].
 * Swap this out to introduce advanced tagging workflows or persistence requirements.
 */
internal class ProductTagRemoteRepository(
    private val service: ProductTagService
) : ProductTagRepository {

    override suspend fun getTag(id: Long): Result<ProductTag> = service.getTag(id)

    override suspend fun listTags(
        page: Int?,
        perPage: Int?,
        search: String?,
        order: String?,
        orderby: String?
    ): Result<List<ProductTag>> = service.listTags(page, perPage, search, order, orderby)

    override suspend fun createTag(tag: ProductTag): Result<ProductTag> = service.createTag(tag)

    override suspend fun updateTag(id: Long, tag: ProductTag): Result<ProductTag> =
        service.updateTag(id, tag)

    override suspend fun deleteTag(id: Long, force: Boolean?): Result<ProductTag> =
        service.deleteTag(id, force)
}
