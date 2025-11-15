package com.znu.wookclient.model.order

import com.znu.wookclient.model.Billing
import com.znu.wookclient.model.Shipping
import com.znu.wookclient.util.LocalDateTimeSerializer
import com.znu.wookclient.util.PriceSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#order-properties
 */
@Serializable
data class Order(
    val id: Long? = null,
    val number: String? = null,
    val status: OrderStatus? = null,
    val currency: Currency? = null,
    @SerialName("date_created")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateCreated: LocalDateTime? = null,
    @SerialName("date_modified")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateModified: LocalDateTime? = null,
    @Serializable(with = PriceSerializer::class)
    val subtotal: Double? = null,
    @Serializable(with = PriceSerializer::class)
    @SerialName("discount_total") val discountTotal: Double? = null,
    @Serializable(with = PriceSerializer::class)
    val total: Double? = null,
    @SerialName("customer_id") val customerId: Long? = null,
    @SerialName("payment_method") val paymentMethod: String? = null,
    @SerialName("payment_method_title") val paymentMethodTitle: String? = null,
    @SerialName("date_paid")
    @Serializable(with = LocalDateTimeSerializer::class)
    val datePaid: LocalDateTime? = null,
    val billing: Billing? = null,
    val shipping: Shipping? = null,
    @SerialName("line_items") val lineItems: List<ProductItem> = emptyList()
)
