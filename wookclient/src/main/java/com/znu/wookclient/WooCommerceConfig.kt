package com.znu.wookclient

import com.znu.wookclient.util.HttpLogging
import com.znu.wookclient.util.LogLevel
import com.znu.wookclient.util.WooCommerceLogger

/**
 * Configuration payload for [WooCommerceClient].
 *
 * @param baseUrl WooCommerce REST API base url (must end with `/wp-json/wc/v3/`).
 * @param consumerKey API consumer key.
 * @param consumerSecret API consumer secret.
 * @param connectTimeoutSeconds OkHttp connect timeout in seconds.
 * @param readTimeoutSeconds OkHttp read timeout in seconds.
 * @param logger Optional callback for logging REST events.
 * @param logLevel Minimum [LogLevel] that will be dispatched to [logger].
 * @param httpLogging OkHttp network logging policy.
 */
data class WooCommerceConfig(
    val baseUrl: String,
    val consumerKey: String,
    val consumerSecret: String,
    val connectTimeoutSeconds: Long = 30,
    val readTimeoutSeconds: Long = 30,
    val logger: WooCommerceLogger? = null,
    val logLevel: LogLevel = LogLevel.ERROR,
    val httpLogging: HttpLogging = HttpLogging.NONE
)
