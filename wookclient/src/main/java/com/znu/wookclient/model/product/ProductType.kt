package com.znu.wookclient.model.product

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-properties
 */
@Serializable
enum class ProductType {
    @SerialName("simple")
    SIMPLE,
    @SerialName("grouped")
    GROUPED,
    @SerialName("external")
    EXTERNAL,
    @SerialName("variable")
    VARIABLE
}
