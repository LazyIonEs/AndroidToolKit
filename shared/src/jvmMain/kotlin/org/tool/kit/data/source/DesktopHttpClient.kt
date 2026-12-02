package org.tool.kit.data.source

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.client.HttpClient
import io.ktor.client.engine.apache5.Apache5
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.net.ProxySelector
import java.nio.channels.ClosedSelectorException

private val logger = KotlinLogging.logger("DesktopHttpClient")

/**
 * Creates the shared Ktor [HttpClient] backed by Apache5 for desktop HTTP transports.
 * Uses [LogLevel.INFO] so streaming binary downloads are not buffered in memory, and suppresses
 * [ClosedSelectorException] logged during Apache5 IOReactor immediate shutdown races.
 */
internal fun createDesktopHttpClient(): HttpClient = HttpClient(Apache5) {
    install(HttpRequestRetry) {
        retryOnServerErrors(maxRetries = 1)
        exponentialDelay()
    }
    install(Logging) {
        level = LogLevel.INFO
    }
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                isLenient = true
                allowSpecialFloatingPointValues = true
                allowStructuredMapKeys = true
                prettyPrint = false
                useArrayPolymorphism = false
            }
        )
    }
    engine {
        customizeClient {
            setProxySelector(ProxySelector.getDefault())
            setIoReactorExceptionCallback { ex ->
                if (ex !is ClosedSelectorException) {
                    logger.error(ex) { ex.message ?: "Apache5 IOReactor error" }
                }
            }
        }
    }
}
