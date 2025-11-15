package com.znu.wookclient.model.order

import com.znu.wookclient.model.Image
import com.znu.wookclient.model.product.Product
import com.znu.wookclient.util.PriceSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#line-item-properties
 */
@Serializable
data class ProductItem(
    val id: Long? = null,
    val name: String? = null,
    @SerialName("product_id") val productId: Long? = null,
    val quantity: Int? = null,
    @Serializable(with = PriceSerializer::class)
    val subtotal: Double? = null,
    @Serializable(with = PriceSerializer::class)
    val total: Double? = null,
    val sku: String? = null,
    @Serializable(with = PriceSerializer::class)
    val price: Double? = null,
    val image: Image? = null
) {
    constructor(product: Product, quantity: Int) : this(
        productId = product.id,
        name = product.name,
        sku = product.sku,
        quantity = quantity,
        price = product.salePrice ?: product.regularPrice ?: product.price,
        total = (product.salePrice ?: product.regularPrice ?: product.price)?.times(quantity),
        image = product.images?.firstOrNull()
    )
}
