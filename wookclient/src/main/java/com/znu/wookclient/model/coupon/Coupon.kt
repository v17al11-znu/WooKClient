package com.znu.wookclient.model.coupon

import com.znu.wookclient.util.BooleanSerializer
import com.znu.wookclient.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Represents a WooCommerce coupon resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#coupon-properties
 */
@Serializable
data class Coupon(
    val id: Long? = null,
    val code: String? = null,
    val amount: String? = null,
    @SerialName("discount_type") val discountType: String? = null,
    val description: String? = null,
    @SerialName("date_expires")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateExpires: LocalDateTime? = null,
    @SerialName("usage_count") val usageCount: Int? = null,
    @Serializable(with = BooleanSerializer::class)
    @SerialName("individual_use") val individualUse: Boolean = false,
    @SerialName("product_ids") val productIds: List<Long> = emptyList(),
    @SerialName("excluded_product_ids") val excludedProductIds: List<Long> = emptyList(),
    @SerialName("usage_limit") val usageLimit: Int? = null,
    @SerialName("usage_limit_per_user") val usageLimitPerUser: Int? = null,
    @SerialName("limit_usage_to_x_items") val limitUsageToXItems: Int? = null,
    @Serializable(with = BooleanSerializer::class)
    @SerialName("free_shipping") val freeShipping: Boolean = false,
    @SerialName("product_categories") val productCategories: List<Long> = emptyList(),
    @SerialName("excluded_product_categories") val excludedProductCategories: List<Long> = emptyList(),
    @Serializable(with = BooleanSerializer::class)
    @SerialName("exclude_sale_items") val excludeSaleItems: Boolean = false,
    @SerialName("minimum_amount") val minimumAmount: String? = null,
    @SerialName("maximum_amount") val maximumAmount: String? = null,
    @SerialName("email_restrictions") val emailRestrictions: List<String> = emptyList()
)
