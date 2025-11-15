package com.znu.wookclient.model.product

import com.znu.wookclient.util.BooleanSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-attribute-properties
 */
@Serializable
data class ProductAttribute(
    val id: Long? = null,
    val name: String? = null,
    val slug: String? = null,
    val type: String? = null,
    @SerialName("order_by") val orderBy: AttributesOrder? = null,
    @Serializable(with = BooleanSerializer::class)
    @SerialName("has_archives") val hasArchives: Boolean = false,
    val position: Int? = null,
    @Serializable(with = BooleanSerializer::class)
    val visible: Boolean = false,
    @Serializable(with = BooleanSerializer::class)
    val variation: Boolean = false,
    val options: List<String>? = null
)
