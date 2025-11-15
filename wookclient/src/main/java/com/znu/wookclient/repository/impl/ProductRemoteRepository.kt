package com.znu.wookclient.repository.impl

import com.znu.wookclient.api.ProductService
import com.znu.wookclient.model.product.Product
import com.znu.wookclient.model.product.ProductAttributeTerm
import com.znu.wookclient.model.product.ProductCategory
import com.znu.wookclient.repository.ProductRepository
import com.znu.wookclient.util.Result

/**
 * Network-backed [ProductRepository] that simply delegates to the Retrofit [ProductService].
 * Replace or decorate this class if you want to add caching, pagination policies, or merges with
 * local storage layers.
 */
internal class ProductRemoteRepository(
    private val service: ProductService
) : ProductRepository {

    override suspend fun getProduct(id: Long): Result<Product> = service.getProduct(id)

    override suspend fun listProducts(
        page: Int?,
        perPage: Int?,
        offset: Int?,
        search: String?,
        after: String?,
        before: String?,
        modifiedAfter: String?,
        modifiedBefore: String?,
        include: String?,
        exclude: String?,
        parent: String?,
        parentExclude: String?,
        slug: String?,
        status: String?,
        type: String?,
        sku: String?,
        featured: Boolean?,
        category: String?,
        tag: String?,
        brand: String?,
        shippingClass: String?,
        attribute: List<String>?,
        attributeTerm: List<String>?,
        onSale: Boolean?,
        minPrice: String?,
        maxPrice: String?,
        stockStatus: String?,
        order: String?,
        orderby: String?
    ): Result<List<Product>> =
        service.listProducts(
            page,
            perPage,
            offset,
            search,
            after,
            before,
            modifiedAfter,
            modifiedBefore,
            include,
            exclude,
            parent,
            parentExclude,
            slug,
            status,
            type,
            sku,
            featured,
            category,
            tag,
            brand,
            shippingClass,
            attribute,
            attributeTerm,
            onSale,
            minPrice,
            maxPrice,
            stockStatus,
            order,
            orderby
        )

    override suspend fun updateProduct(id: Long, product: Product): Result<Product> =
        service.updateProduct(id, product)

    override suspend fun deleteProduct(id: Long, force: Boolean?): Result<Product> =
        service.deleteProduct(id, force)

    override suspend fun listCategories(
        page: Int?,
        perPage: Int?,
        search: String?,
        parent: Long?,
        order: String?,
        orderby: String?
    ): Result<List<ProductCategory>> =
        service.listCategories(page, perPage, search, parent, order, orderby)

    override suspend fun getCategory(id: Long): Result<ProductCategory> = service.getCategory(id)

    override suspend fun listAttributeTerms(
        attributeId: Long,
        page: Int?,
        perPage: Int?,
        search: String?,
        hideEmpty: Boolean?,
        order: String?,
        orderby: String?
    ) = service.listAttributeTerms(
        attributeId = attributeId,
        page = page,
        perPage = perPage,
        search = search,
        hideEmpty = hideEmpty,
        order = order,
        orderby = orderby
    )
}
