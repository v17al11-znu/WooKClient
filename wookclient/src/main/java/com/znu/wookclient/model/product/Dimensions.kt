package com.znu.wookclient.model.product

import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-properties
 */
@Serializable
data class Dimensions(
    val length: String? = null,
    val width: String? = null,
    val height: String? = null
)
