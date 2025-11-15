package com.znu.wookclient.model.product

import com.znu.wookclient.util.BooleanSerializer
import com.znu.wookclient.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-review-properties
 */
@Serializable
data class ProductReview(
    val id: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String? = null,
    val status: String? = null,
    val reviewer: String? = null,
    @SerialName("reviewer_email") val reviewerEmail: String? = null,
    val review: String? = null,
    val rating: Int? = null,
    @Serializable(with = BooleanSerializer::class)
    val verified: Boolean = false,
    @SerialName("date_created")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateCreated: LocalDateTime? = null
)
