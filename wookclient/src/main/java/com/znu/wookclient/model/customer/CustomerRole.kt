package com.znu.wookclient.model.customer

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#customer-properties
 */
@Serializable
enum class CustomerRole {
    @SerialName("customer")
    CUSTOMER,
    @SerialName("shop_manager")
    SHOP_MANAGER
}
