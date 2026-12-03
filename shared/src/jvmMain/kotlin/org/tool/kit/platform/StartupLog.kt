package org.tool.kit.platform

import ch.qos.logback.classic.LoggerContext
import io.github.oshai.kotlinlogging.KotlinLogging
import org.slf4j.LoggerFactory
import org.tool.kit.utils.getLogFile
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

private val logger = KotlinLogging.logger("App")
private val uncaughtLogger = KotlinLogging.logger("UncaughtException")
private val uncaughtInstalled = AtomicBoolean(false)

internal actual fun logAppStartup(version: String) {
    val osName = System.getProperty("os.name").orEmpty()
    val osVersion = System.getProperty("os.version").orEmpty()
    val osArch = System.getProperty("os.arch").orEmpty()
    val javaVersion = System.getProperty("java.version").orEmpty()
    val javaVendor = System.getProperty("java.vendor").orEmpty()
    val logEnv = System.getProperty("app.log.env") ?: "debug"
    val logFile = getLogFile()?.absolutePath ?: "console"
    logger.info {
        "启动App: version=$version, os=$osName $osVersion ($osArch), java=$javaVersion ($javaVendor), locale=${Locale.getDefault()}, logEnv=$logEnv, logFile=$logFile"
    }
}

/** Installs a global uncaught exception handler that logs failures before delegating to the prior handler. */
fun installUncaughtExceptionLogger() {
    if (!uncaughtInstalled.compareAndSet(false, true)) return
    val previous = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
        runCatching {
            uncaughtLogger.error(throwable) { "未捕获异常: thread=${thread.name}" }
        }
        previous?.uncaughtException(thread, throwable)
    }
}

/** Stops the active Logback context so buffered log events are flushed before process exit. */
fun shutdownLogging() {
    runCatching {
        (LoggerFactory.getILoggerFactory() as? LoggerContext)?.stop()
    }
}
