package com.znu.wookclient.util

import okhttp3.logging.HttpLoggingInterceptor

/** Declarative options for OkHttp network logging. */
enum class HttpLogging(val level: HttpLoggingInterceptor.Level) {
    /** Disable OkHttp logging completely. */
    NONE(HttpLoggingInterceptor.Level.NONE),
    /** Log request/response lines only. */
    BASIC(HttpLoggingInterceptor.Level.BASIC),
    /** Log request/response lines plus headers. */
    HEADERS(HttpLoggingInterceptor.Level.HEADERS),
    /** Log headers and bodies (useful for debugging, noisy for production). */
    BODY(HttpLoggingInterceptor.Level.BODY);
}
