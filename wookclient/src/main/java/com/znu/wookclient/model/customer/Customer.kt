package com.znu.wookclient.model.customer

import com.znu.wookclient.model.Billing
import com.znu.wookclient.model.Shipping
import com.znu.wookclient.util.BooleanSerializer
import com.znu.wookclient.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Represents a WooCommerce customer record.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#customer-properties
 */
@Serializable
data class Customer(
    val id: Long? = null,
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
    val email: String? = null,
    val username: String? = null,
    val password: String? = null,
    val role: CustomerRole? = null,
    @SerialName("date_created")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateCreated: LocalDateTime? = null,
    @SerialName("date_modified")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateModified: LocalDateTime? = null,
    val billing: Billing? = null,
    val shipping: Shipping? = null,
    @Serializable(with = BooleanSerializer::class)
    @SerialName("is_paying_customer") val isPayingCustomer: Boolean = false,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("meta_data") val metaData: List<CustomerMetaData> = emptyList()
)
