package com.znu.wookclient.util

import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp interceptor for WooCommerce Basic Authentication.
 */
class AuthInterceptor(
    private val consumerKey: String,
    private val consumerSecret: String
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val credentials = Credentials.basic(consumerKey, consumerSecret)
        
        val request = original.newBuilder()
            .header("Authorization", credentials)
            .header("Accept", "application/json")
            .build()
        
        return chain.proceed(request)
    }
}