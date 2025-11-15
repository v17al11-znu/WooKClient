package com.znu.wookclient.serialization

import com.znu.wookclient.util.PriceSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Covers the conversion behaviour of [PriceSerializer].
 */
class PriceSerializerTest {

    private val json = Json

    @Serializable
    private data class Wrapper(
        @Serializable(with = PriceSerializer::class)
        val value: Double?
    )

    /** Ensures double prices are encoded as strings matching WooCommerce format. */
    @Test
    fun serializesDoublePriceToString() {
        val wrapper = Wrapper(199.99)
        val encoded = json.encodeToString(wrapper)
        assertEquals("{\"value\":\"199.99\"}", encoded)
    }

    /** Confirms numeric strings decode into double values. */
    @Test
    fun deserializesStringPriceToDouble() {
        val decoded = json.decodeFromString(Wrapper.serializer(), "{\"value\":\"249.50\"}")
        assertEquals(249.50, decoded.value!!, 0.0)
    }

    /** Blank strings should become null values for optional prices. */
    @Test
    fun deserializesBlankStringToNull() {
        val decoded = json.decodeFromString(Wrapper.serializer(), "{\"value\":\"\"}")
        assertNull(decoded.value)
    }

    /** Explicit JSON null should map to Kotlin null. */
    @Test
    fun deserializesNullToNull() {
        val decoded = json.decodeFromString(Wrapper.serializer(), "{\"value\":null}")
        assertNull(decoded.value)
    }
}
