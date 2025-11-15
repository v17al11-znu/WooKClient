package com.znu.wookclient.model.product

import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-tag-properties
 */
@Serializable
data class ProductTag(
    val id: Long? = null,
    val name: String? = null,
    val slug: String? = null,
    val description: String? = null,
    val count: Long? = null
)

