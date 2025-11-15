package com.znu.wookclient.model.product

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-properties
 */
@Serializable
enum class ProductStatus {
    @SerialName("publish")
    PUBLISH,
    @SerialName("draft")
    DRAFT,
    @SerialName("pending")
    PENDING,
    @SerialName("private")
    PRIVATE
}
