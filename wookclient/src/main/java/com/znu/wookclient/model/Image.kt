package com.znu.wookclient.model

import com.znu.wookclient.util.LenientLongSerializer
import com.znu.wookclient.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Image entity for products and categories.
 * See: https://woocommerce.github.io/woocommerce-rest-api-docs/#product-images-properties
 */
@Serializable
data class Image(
    @Serializable(with = LenientLongSerializer::class)
    val id: Long? = null,
    @SerialName("date_created")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateCreated: LocalDateTime? = null,
    @SerialName("date_modified")
    @Serializable(with = LocalDateTimeSerializer::class)
    val dateModified: LocalDateTime? = null,
    val src: String? = null,
    val name: String? = null,
    val alt: String? = null
)
