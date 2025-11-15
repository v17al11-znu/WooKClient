package com.znu.wookclient.util

/** Represents severity of WooCommerce library events. */
enum class LogLevel { DEBUG, INFO, WARN, ERROR }

/**
 * Callback interface for clients that want to observe REST/log events.
 *
 * @param level Severity of the log entry.
 * @param message Human-readable summary.
 * @param throwable Optional cause for stack-trace aware sinks.
 */
fun interface WooCommerceLogger {
    fun log(level: LogLevel, message: String, throwable: Throwable?)
}

/** Internal holder used by networking stack to invoke registered logger safely. */
internal object WooCommerceLoggerHolder {
    @Volatile
    var logger: WooCommerceLogger? = null
    @Volatile
    var minLevel: LogLevel = LogLevel.ERROR

    /**
     * Dispatches log events when the configured minimum level allows it.
     *
     * @param level Severity of the event.
     * @param message Short summary to print/forward.
     * @param throwable Optional cause for debugging/analytics.
     */
    fun log(level: LogLevel, message: String, throwable: Throwable? = null) {
        val target = logger
        if (target != null && level.ordinal >= minLevel.ordinal) {
            target.log(level, message, throwable)
        }
    }
}
