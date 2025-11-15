package com.znu.wookclient.util

/**
 * Sum type representing success or failure responses across repository calls.
 *
 * Consumers should surface [Success] payloads to the UI/domain and convert [Error] into user
 * messages or retry logic as appropriate.
 */
sealed class Result<out T> {
    /** Wraps a successfully decoded payload. */
    data class Success<out T>(val data: T) : Result<T>()

    /**
     * Wraps an error response.
     *
     * @param message Short, user-friendly summary.
     * @param details Optional verbose diagnostics (raw response body, stack trace, etc.).
     * @param throwable Optional root cause exception for logging/analytics.
     */
    data class Error(
        val message: String,
        val details: String? = null,
        val throwable: Throwable? = null
    ) : Result<Nothing>()
    
    /**
     * Transforms the successful payload while keeping errors intact.
     *
     * @param transform Lambda applied to [Success.data].
     */
    inline fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> Error(message, details, throwable)
    }
    
    /**
     * Executes [action] when the result is [Success].
     *
     * @param action Callback invoked with [Success.data].
     */
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }
    
    /**
     * Executes [action] when the result is [Error].
     *
     * @param action Callback invoked with [Error.message], [Error.details], and [Error.throwable].
     */
    inline fun onError(action: (String, String?, Throwable?) -> Unit): Result<T> {
        if (this is Error) action(message, details, throwable)
        return this
    }
}
