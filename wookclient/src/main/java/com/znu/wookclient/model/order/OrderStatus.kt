package com.znu.wookclient.model.order

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#order-statuses
 */
@Serializable
enum class OrderStatus {
    @SerialName("pending")
    PENDING,
    @SerialName("processing")
    PROCESSING,
    @SerialName("on-hold")
    ON_HOLD,
    @SerialName("completed")
    COMPLETED,
    @SerialName("cancelled")
    CANCELLED,
    @SerialName("refunded")
    REFUNDED,
    @SerialName("failed")
    FAILED,
    @SerialName("trash")
    TRASH
}
