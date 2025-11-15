package com.znu.wookclient.model.customer

import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#customer-properties
 */
@Serializable
data class CustomerMetaData(
    val id: Long? = null,
    val key: String? = null,
    val value: String? = null
)
