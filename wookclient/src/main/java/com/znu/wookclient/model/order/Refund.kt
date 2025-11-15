package com.znu.wookclient.model.order

import com.znu.wookclient.util.BooleanSerializer
import com.znu.wookclient.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#refund-properties
 */
@Serializable
data class Refund(
    val id: Long? = null,
    @SerialName("date_created")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateCreated: LocalDateTime? = null,
    val amount: String? = null,
    val reason: String? = null,
    @SerialName("refunded_by") val refundedBy: Long? = null,
    @Serializable(with = BooleanSerializer::class)
    @SerialName("refunded_payment") val refundedPayment: Boolean = false,
    @SerialName("line_items") val lineItems: List<ProductItem> = emptyList()
)
