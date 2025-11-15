package com.znu.wookclient.util

import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Callback
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit

/**
 * Retrofit [CallAdapter.Factory] that converts every HTTP invocation into a [Result].
 *
 * Service interfaces can return `Result<T>` (or `Result<List<T>>`, etc.) directly,
 * and this adapter will take care of mapping both transport failures and HTTP errors into
 * [Result.Error] instances while preserving successful bodies inside [Result.Success].
 */
internal class ResultCallAdapterFactory : CallAdapter.Factory() {

    /**
     * Supplies a [CallAdapter] when Retrofit encounters a `Call<Result<*>>` return type.
     */
    override fun get(
        returnType: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        val rawType = getRawType(returnType)
        if (rawType != Call::class.java) return null
        if (returnType !is ParameterizedType) return null

        val responseType = getParameterUpperBound(0, returnType)
        val rawResponseType = getRawType(responseType)
        if (rawResponseType != Result::class.java) return null
        if (responseType !is ParameterizedType) {
            throw IllegalStateException("Result must be parameterized as Result<Foo>")
        }

        val successBodyType = getParameterUpperBound(0, responseType)
        return ResultCallAdapter<Any>(successBodyType)
    }

    /**
     * Adapter bridging Retrofit's typed body into our [Result] wrapper.
     */
    private class ResultCallAdapter<S : Any>(
        private val successType: Type
    ) : CallAdapter<S, Call<Result<S>>> {
        /** Declares the actual success payload type (needed by Retrofit converters). */
        override fun responseType(): Type = successType
        /** Wraps the original [Call] so callbacks receive [Result] instead of raw bodies. */
        override fun adapt(call: Call<S>): Call<Result<S>> = ResultCall(call)
    }

    private class ResultCall<S : Any>(
        private val delegate: Call<S>
    ) : Call<Result<S>> {

        /**
         * For asynchronous work we proxy Retrofit's callback, translate the response once, and then
         * pass a `Response.success(Result)` downstream so coroutine adapters keep working.
         */
        override fun enqueue(callback: Callback<Result<S>>) {
            delegate.enqueue(object : Callback<S> {
                override fun onResponse(call: Call<S>, response: Response<S>) {
                    val result = response.toResult()
                    callback.onResponse(this@ResultCall, Response.success(result))
                }

                override fun onFailure(call: Call<S>, t: Throwable) {
                    val error = t.toResultError<S>()
                    callback.onResponse(this@ResultCall, Response.success(error))
                }
            })
        }

        /**
         * Executes the call synchronously while still swallowing transport failures into
         * [Result.Error] to keep API parity with the async path.
         */
        override fun execute(): Response<Result<S>> = try {
            Response.success(delegate.execute().toResult())
        } catch (throwable: Throwable) {
            Response.success(throwable.toResultError())
        }

        override fun clone(): Call<Result<S>> = ResultCall(delegate.clone())
        override fun isExecuted(): Boolean = delegate.isExecuted
        override fun cancel() {
            delegate.cancel()
        }
        override fun isCanceled(): Boolean = delegate.isCanceled
        override fun request(): Request = delegate.request()
        override fun timeout(): Timeout = delegate.timeout()
    }
}

/**
 * Converts a Retrofit [Response] into a domain-level [Result].
 *
 * @return [Result.Success] when payload is non-null, otherwise [Result.Error].
 */
private fun <S : Any> Response<S>.toResult(): Result<S> {
    return if (isSuccessful) {
        val body = body()
        if (body != null) {
            Result.Success(body)
        } else {
            val description = runCatching { raw().request.url.toString() }
                .getOrElse { "unknown url" }
            val message = "HTTP ${code()}"
            val details = "Returned an empty body for $description"
            WooCommerceLoggerHolder.log(LogLevel.WARN, "$message: $details")
            Result.Error(message = message, details = details)
        }
    } else {
        val bodySnippet = runCatching { errorBody()?.string() }.getOrNull()?.takeIf { it.isNotBlank() }
        val userMessage = "HTTP ${code()} ${message()}"
        val detailText = bodySnippet ?: message()
        val exception = HttpException(this)
        WooCommerceLoggerHolder.log(LogLevel.ERROR, "$userMessage: $detailText", exception)
        Result.Error(message = userMessage, details = detailText, throwable = exception)
    }
}

/**
 * Converts unexpected transport errors into [Result.Error].
 *
 * @return An error payload suitable for the domain layer.
 */
private fun <S : Any> Throwable.toResultError(): Result<S> {
    val msg = message ?: "Network call failed"
    WooCommerceLoggerHolder.log(LogLevel.ERROR, msg, this)
    return Result.Error(message = msg, details = msg, throwable = this)
}
