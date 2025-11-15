package com.znu.wookclient.model.order

import com.znu.wookclient.util.BooleanSerializer
import com.znu.wookclient.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#order-note-properties
 */
@Serializable
data class OrderNote(
    val id: Long? = null,
    val author: String? = null,
    @SerialName("date_created")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateCreated: LocalDateTime? = null,
    val note: String? = null,
    @Serializable(with = BooleanSerializer::class)
    @SerialName("customer_note") val customerNote: Boolean = false
)
