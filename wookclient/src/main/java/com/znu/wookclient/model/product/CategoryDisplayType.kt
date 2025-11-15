package com.znu.wookclient.model.product

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-category-properties
 */
@Serializable
enum class CategoryDisplayType {
    @SerialName("default")
    DEFAULT,
    @SerialName("products")
    PRODUCTS,
    @SerialName("subcategories")
    SUBCATEGORIES,
    @SerialName("both")
    BOTH
}
