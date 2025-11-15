package com.znu.wookclient.model.product

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-attribute-properties
 */
@Serializable
enum class AttributesOrder {
    @SerialName("id")
    ID,
    @SerialName("name")
    NAME,
    @SerialName("name_num")
    NAME_NUM,
    @SerialName("menu_order")
    MENU_ORDER
}
