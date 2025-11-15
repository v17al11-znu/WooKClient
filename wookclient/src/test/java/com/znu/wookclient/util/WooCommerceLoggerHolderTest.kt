package com.znu.wookclient.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Tests for [WooCommerceLoggerHolder] dispatch behavior.
 */
class WooCommerceLoggerHolderTest {

    @After
    fun tearDown() {
        WooCommerceLoggerHolder.logger = null
        WooCommerceLoggerHolder.minLevel = LogLevel.ERROR
    }

    /** Events at or above the threshold should be dispatched to the logger. */
    @Test
    fun logDispatchesWhenLevelMatchesThreshold() {
        val entries = mutableListOf<Pair<LogLevel, String>>()
        WooCommerceLoggerHolder.minLevel = LogLevel.INFO
        WooCommerceLoggerHolder.logger = WooCommerceLogger { level, message, _ ->
            entries += level to message
        }

        WooCommerceLoggerHolder.log(LogLevel.ERROR, "boom")

        assertEquals(listOf(LogLevel.ERROR to "boom"), entries)
    }

    /** Lower severity events should be ignored. */
    @Test
    fun logSkipsEventsBelowThreshold() {
        val entries = mutableListOf<Pair<LogLevel, String>>()
        WooCommerceLoggerHolder.minLevel = LogLevel.ERROR
        WooCommerceLoggerHolder.logger = WooCommerceLogger { level, message, _ ->
            entries += level to message
        }

        WooCommerceLoggerHolder.log(LogLevel.INFO, "ignored")

        assertTrue(entries.isEmpty())
    }

    /** Null loggers should be tolerated without throwing. */
    @Test
    fun logIsNoOpWhenLoggerMissing() {
        WooCommerceLoggerHolder.logger = null
        WooCommerceLoggerHolder.minLevel = LogLevel.DEBUG

        try {
            WooCommerceLoggerHolder.log(LogLevel.ERROR, "noop")
        } catch (throwable: Throwable) {
            fail("Expected log invocation to be ignored, but threw $throwable")
        }
    }
}
