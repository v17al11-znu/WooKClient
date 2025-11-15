package com.znu.wookclient.util

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Custom serializer for price fields.
 * WooCommerce returns prices as strings, this handles conversion to/from Double.
 */
object PriceSerializer : KSerializer<Double?> {
    
    override val descriptor: SerialDescriptor = 
        PrimitiveSerialDescriptor("Price", PrimitiveKind.STRING)
    
    override fun serialize(encoder: Encoder, value: Double?) {
        encoder.encodeString(value?.toString() ?: "")
    }
    
    override fun deserialize(decoder: Decoder): Double? {
        val str = decoder.decodeString()
        return if (str.isBlank()) null else str.toDoubleOrNull()
    }
}