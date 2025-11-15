package com.znu.wookclient.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Shipping address for WooCommerce orders and customers.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#customer-shipping-properties
 */
@Serializable
data class Shipping(
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
    val company: String? = null,
    @SerialName("address_1") val address1: String? = null,
    @SerialName("address_2") val address2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postcode: String? = null,
    val country: String? = null
)
