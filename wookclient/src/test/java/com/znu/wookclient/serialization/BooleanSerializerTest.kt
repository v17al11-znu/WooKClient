package com.znu.wookclient.serialization

import com.znu.wookclient.util.BooleanSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Exercises the mapping logic inside [BooleanSerializer].
 */
class BooleanSerializerTest {

    private val json = Json

    @Serializable
    private data class Wrapper(
        @Serializable(with = BooleanSerializer::class)
        val value: Boolean
    )

    /** True values should serialize to "yes" per WooCommerce conventions. */
    @Test
    fun serializesTrueToYes() {
        val encoded = json.encodeToString(Wrapper(true))
        assertEquals("{\"value\":\"yes\"}", encoded)
    }

    /** False values should serialize to "no". */
    @Test
    fun serializesFalseToNo() {
        val encoded = json.encodeToString(Wrapper(false))
        assertEquals("{\"value\":\"no\"}", encoded)
    }

    /** Valid truthy strings must deserialize to true. */
    @Test
    fun deserializesYesTrueVariants() {
        listOf("yes", "true", "1").forEach { input ->
            val decoded = json.decodeFromString(Wrapper.serializer(), "{\"value\":\"$input\"}")
            assertEquals(true, decoded.value)
        }
    }

    /** All other strings should produce false. */
    @Test
    fun deserializesOtherValuesToFalse() {
        listOf("no", "false", "0", "anything").forEach { input ->
            val decoded = json.decodeFromString(Wrapper.serializer(), "{\"value\":\"$input\"}")
            assertEquals(false, decoded.value)
        }
    }
}
