package com.znu.wookclient.model.product

import com.znu.wookclient.model.Image
import com.znu.wookclient.util.BooleanSerializer
import com.znu.wookclient.util.LocalDateTimeSerializer
import com.znu.wookclient.util.PriceSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Data model mirror of WooCommerce resource.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-properties
 */
@Serializable
data class Product(
    val id: Long? = null,
    val name: String? = null,
    val slug: String? = null,
    val permalink: String? = null,
    @SerialName("date_created")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateCreated: LocalDateTime? = null,
    @SerialName("date_modified")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateModified: LocalDateTime? = null,
    val type: ProductType? = null,
    val status: ProductStatus? = null,
    val description: String? = null,
    @SerialName("short_description") val shortDescription: String? = null,
    val sku: String? = null,
    @Serializable(with = PriceSerializer::class)
    val price: Double? = null,
    @Serializable(with = PriceSerializer::class)
    @SerialName("regular_price") val regularPrice: Double? = null,
    @Serializable(with = PriceSerializer::class)
    @SerialName("sale_price") val salePrice: Double? = null,
    @Serializable(with = BooleanSerializer::class)
    @SerialName("on_sale") val onSale: Boolean = false,
    val weight: String? = null,
    val dimensions: Dimensions? = null,
    val categories: List<ProductCategory>? = null,
    val brands: List<ProductBrand>? = null,
    val images: List<Image>? = null,
    @SerialName("attributes") val productAttributes: List<ProductAttribute>? = null,
    @SerialName("average_rating") val averageRating: String? = null,
    @SerialName("rating_count") val ratingCount: Int? = null,
    @SerialName("review_count") val reviewCount: Int? = null,
    @SerialName("stock_status") val stockStatus: String? = null
)

@Serializable
data class ProductBrand(
    val id: Long? = null,
    val name: String? = null,
    val slug: String? = null
)
