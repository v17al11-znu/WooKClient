package com.znu.wookclient.util

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Custom serializer for boolean fields that may be represented as "yes"/"no" or "true"/"false" strings.
 */
object BooleanSerializer : KSerializer<Boolean> {
    
    override val descriptor: SerialDescriptor = 
        PrimitiveSerialDescriptor("YesNoBoolean", PrimitiveKind.STRING)
    
    override fun serialize(encoder: Encoder, value: Boolean) {
        encoder.encodeString(if (value) "yes" else "no")
    }
    
    override fun deserialize(decoder: Decoder): Boolean {
        return when (decoder.decodeString().lowercase()) {
            "yes", "true", "1" -> true
            else -> false
        }
    }
}