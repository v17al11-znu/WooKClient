package com.znu.wookclient

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.znu.wookclient.repository.CouponRepository
import com.znu.wookclient.repository.CustomerRepository
import com.znu.wookclient.repository.OrderNoteRepository
import com.znu.wookclient.repository.OrderRepository
import com.znu.wookclient.repository.ProductRepository
import com.znu.wookclient.repository.ProductReviewRepository
import com.znu.wookclient.repository.ProductTagRepository
import com.znu.wookclient.repository.RefundRepository
import com.znu.wookclient.repository.impl.CouponRemoteRepository
import com.znu.wookclient.repository.impl.CustomerRemoteRepository
import com.znu.wookclient.repository.impl.OrderNoteRemoteRepository
import com.znu.wookclient.repository.impl.OrderRemoteRepository
import com.znu.wookclient.repository.impl.ProductRemoteRepository
import com.znu.wookclient.repository.impl.ProductReviewRemoteRepository
import com.znu.wookclient.repository.impl.ProductTagRemoteRepository
import com.znu.wookclient.repository.impl.RefundRemoteRepository
import com.znu.wookclient.services.CouponService
import com.znu.wookclient.services.CustomerService
import com.znu.wookclient.services.OrderNoteService
import com.znu.wookclient.services.OrderService
import com.znu.wookclient.services.ProductReviewService
import com.znu.wookclient.services.ProductService
import com.znu.wookclient.services.ProductTagService
import com.znu.wookclient.services.RefundService
import com.znu.wookclient.util.AuthInterceptor
import com.znu.wookclient.util.HttpLogging
import com.znu.wookclient.util.LogLevel
import com.znu.wookclient.util.ResultCallAdapterFactory
import com.znu.wookclient.util.WooCommerceLoggerHolder
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Main entry point for WooCommerce REST API access.
 * Wraps repositories around a configured Retrofit + OkHttp stack.
 *
 * Example usage:
 * ```kotlin
 * val client = WooCommerceClient(
 *     baseUrl = "https://yourdomain.com/wp-json/wc/v3/",
 *     consumerKey = "ck_...",
 *     consumerSecret = "cs_..."
 * )
 * val products = client.products.listProducts()
 * ```
 */
class WooCommerceClient(
    private val config: WooCommerceConfig
) {
    init {
        WooCommerceLoggerHolder.logger = config.logger
        WooCommerceLoggerHolder.minLevel = config.logLevel
    }

    private val okHttpClient = OkHttpClient.Builder()
        // Respect caller-provided connection timeout.
        .connectTimeout(config.connectTimeoutSeconds, TimeUnit.SECONDS)
        // Respect caller-provided read timeout.
        .readTimeout(config.readTimeoutSeconds, TimeUnit.SECONDS)
        // Attach WooCommerce auth for every request.
        .addInterceptor(AuthInterceptor(config.consumerKey, config.consumerSecret))
        .apply {
            if (config.httpLogging != HttpLogging.NONE) {
                val logging = HttpLoggingInterceptor { message ->
                    // Route raw HTTP logs through the shared WooCommerce logger so apps
                    // can centralize output or forward to crash reporting.
                    WooCommerceLoggerHolder.log(LogLevel.DEBUG, message)
                }
                // Honor requested verbosity for HTTP inspector.
                logging.level = config.httpLogging.level
                // Finally wire the logging interceptor into the OkHttp chain.
                addInterceptor(logging)
            }
        }
        .build()
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(config.baseUrl)
        .client(okHttpClient)
        .addCallAdapterFactory(ResultCallAdapterFactory())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
    
    /**
     * Access to product operations.
     */
    val products: ProductRepository = ProductRemoteRepository(
        retrofit.create(ProductService::class.java)
    )
    
    /**
     * Access to customer operations.
     */
    val customers: CustomerRepository = CustomerRemoteRepository(
        retrofit.create(CustomerService::class.java)
    )
    
    /**
     * Access to order operations.
     */
    val orders: OrderRepository = OrderRemoteRepository(
        retrofit.create(OrderService::class.java)
    )
    
    /**
     * Access to coupon operations.
     */
    val coupons: CouponRepository = CouponRemoteRepository(
        retrofit.create(CouponService::class.java)
    )
    
    /**
     * Access to product tag operations.
     */
    val productTags: ProductTagRepository = ProductTagRemoteRepository(
        retrofit.create(ProductTagService::class.java)
    )
    
    /**
     * Access to product review operations.
     */
    val productReviews: ProductReviewRepository = ProductReviewRemoteRepository(
        retrofit.create(ProductReviewService::class.java)
    )
    
    /**
     * Access to order note operations.
     */
    val orderNotes: OrderNoteRepository = OrderNoteRemoteRepository(
        retrofit.create(OrderNoteService::class.java)
    )
    
    /**
     * Access to refund operations.
     */
    val refunds: RefundRepository = RefundRemoteRepository(
        retrofit.create(RefundService::class.java)
    )
}
