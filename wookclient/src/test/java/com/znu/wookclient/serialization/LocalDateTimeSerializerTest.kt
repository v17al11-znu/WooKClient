package com.znu.wookclient.serialization

import com.znu.wookclient.util.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

/**
 * Verifies serialization behaviour of [LocalDateTimeSerializer].
 */
class LocalDateTimeSerializerTest {

    private val json = Json

    @Serializable
    private data class Wrapper(
        @Serializable(with = LocalDateTimeSerializer::class)
        val value: LocalDateTime?
    )

    /** Ensures LocalDateTime values serialize as ISO-8601 strings. */
    @Test
    fun serializeLocalDateTimeToIsoString() {
        val instance = Wrapper(LocalDateTime.of(2024, 5, 23, 14, 30, 45))
        val encoded = json.encodeToString(instance)
        assertEquals("{\"value\":\"2024-05-23T14:30:45\"}", encoded)
    }

    /** Ensures ISO-8601 strings deserialize back to LocalDateTime values. */
    @Test
    fun deserializeIsoStringToLocalDateTime() {
        val decoded = json.decodeFromString(Wrapper.serializer(), "{\"value\":\"2023-11-01T08:15:30\"}")
        assertEquals(LocalDateTime.of(2023, 11, 1, 8, 15, 30), decoded.value)
    }

    /** Confirms null JSON values produce null LocalDateTime fields. */
    @Test
    fun deserializeNullStringToNull() {
        val decoded = json.decodeFromString(Wrapper.serializer(), "{\"value\":null}")
        assertNull(decoded.value)
    }
}
