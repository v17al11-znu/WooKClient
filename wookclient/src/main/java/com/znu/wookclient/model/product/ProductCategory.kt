package com.znu.wookclient.model.product

import com.znu.wookclient.model.Image
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-category-properties
 */
@Serializable
data class ProductCategory(
    val id: Long? = null,
    val name: String? = null,
    val slug: String? = null,
    val parent: Long? = null,
    val description: String? = null,
    val display: CategoryDisplayType? = null,
    val image: Image? = null,
    @SerialName("menu_order") val menuOrder: Int? = null,
    val count: Long? = null
)
