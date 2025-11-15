package com.znu.wookclient.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for [Result] helper APIs.
 */
class ResultTest {

    /** map should transform the encapsulated payload when successful. */
    @Test
    fun mapTransformsSuccessPayload() {
        val mapped = Result.Success(3).map { it * 2 }
        assertTrue(mapped is Result.Success)
        assertEquals(6, (mapped as Result.Success).data)
    }

    /** map should leave an error untouched. */
    @Test
    fun mapPropagatesErrorsWithoutTransformation() {
        val error = Result.Error("boom", "details")
        val mapped = error.map { 42 }
        assertEquals(error, mapped)
    }

    /** onSuccess should execute the provided block exactly once. */
    @Test
    fun onSuccessInvokesCallbackAndReturnsOriginalResult() {
        val result = Result.Success("value")
        var invoked = false

        val returned = result.onSuccess {
            invoked = true
        }

        assertTrue(invoked)
        assertSame(result, returned)
    }

    /** onError should expose message/details/throwable to the callback. */
    @Test
    fun onErrorInvokesCallbackWithAllFields() {
        val throwable = IllegalStateException("failure")
        val error = Result.Error("boom", "details", throwable)
        var received: Triple<String, String?, Throwable?>? = null

        val returned = error.onError { message, details, cause ->
            received = Triple(message, details, cause)
        }

        assertSame(error, returned)
        assertEquals("boom", received?.first)
        assertEquals("details", received?.second)
        assertEquals("failure", received?.third?.message)
    }
}
