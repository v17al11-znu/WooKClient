package com.znu.wookclient.model.product

import kotlinx.serialization.Serializable

/**
 * Represents a WooCommerce product attribute term.
 */
@Serializable
data class ProductAttributeTerm(
    val id: Long? = null,
    val name: String? = null,
    val slug: String? = null,
    val description: String? = null,
    val count: Int? = null
)
