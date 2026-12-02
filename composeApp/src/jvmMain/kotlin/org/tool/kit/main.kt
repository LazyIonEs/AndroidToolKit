package org.tool.kit

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.context.startKoin
import org.tool.kit.app.shutdownAppSession
import org.tool.kit.di.desktopModules
import org.tool.kit.platform.installUncaughtExceptionLogger
import org.tool.kit.platform.shutdownLogging
import kotlin.time.Duration.Companion.milliseconds

private val logger = KotlinLogging.logger("org.tool.kit.main")

/** 创建应用容器并完成首屏初始化，再进入桌面事件循环；任何退出路径都幂等释放会话。 */
fun main() {
    installUncaughtExceptionLogger()
    val isAotTrainingRun = System.getProperty("compose.aot.training-run").toBoolean()
    logger.info { "应用进程启动: aotTraining=$isAotTrainingRun" }
    try {
        val container = startKoin { modules(desktopModules()) }
        // main() is outside the EDT/composition; physical initialization runs on IO before Window creation.
        kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
            container.koin.get<org.tool.kit.app.AppBootstrap>().prepare()
        }
        application {
            Window(
                onCloseRequest = {
                    logger.info { "onCloseRequest 退出应用" }
                    shutdownAppSession()
                    exitApplication()
                },
                title = "AndroidToolKit",
                icon = WindowIcon()
            ) {
                App(isAotTrainingRun = isAotTrainingRun)
                if (isAotTrainingRun) {
                    LaunchedEffect(Unit) {
                        withTimeoutOrNull(10_000.milliseconds) {
                            withFrameNanos {}
                            withFrameNanos {}
                        }
                        delay(3000.milliseconds)
                        logger.info { "AOT training run 完成，准备退出应用" }
                        shutdownAppSession()
                        exitApplication()
                    }
                }
            }
        }
    } catch (throwable: Throwable) {
        logger.error(throwable) { "应用主流程启动或运行失败" }
        throw throwable
    } finally {
        shutdownAppSession()
        shutdownLogging()
    }
}
