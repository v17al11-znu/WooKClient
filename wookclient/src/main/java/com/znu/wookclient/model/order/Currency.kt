package com.znu.wookclient.model.order

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#order-currency
 */
@Serializable
enum class Currency {
    @SerialName("USD")
    USD,
    @SerialName("EUR")
    EUR,
    @SerialName("UAH")
    UAH
}
