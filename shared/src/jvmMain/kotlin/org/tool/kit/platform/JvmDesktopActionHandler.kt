package org.tool.kit.platform

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import org.tool.kit.app.shutdownAppSession
import org.tool.kit.core.coroutine.AppDispatchers
import org.tool.kit.feature.app.DesktopActionHandler
import org.tool.kit.utils.browseFileDirectory
import org.tool.kit.utils.getLogFile
import java.awt.Desktop
import java.io.File
import java.net.URI
import kotlin.system.exitProcess

private val logger = KotlinLogging.logger("DesktopActionHandler")

class JvmDesktopActionHandler(private val dispatchers: AppDispatchers) : DesktopActionHandler {
    override suspend fun openDirectory(path: String?) = withContext(dispatchers.io) {
        logger.debug { "打开目录: path=$path" }
        try {
            browseFileDirectory(path?.let(::File))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            logger.warn(failure) { "打开目录异常: path=$path" }
        }
    }

    override suspend fun logFilePath(): String? = withContext(dispatchers.io) { getLogFile()?.takeIf { it.exists() }?.path }

    override fun browse(url: String) {
        logger.debug { "打开外部链接: url=$url" }
        try {
            Desktop.getDesktop().browse(URI(url))
        } catch (failure: Exception) {
            logger.warn(failure) { "打开外部链接异常: url=$url" }
            throw failure
        }
    }

    /** 先确认文件存在，再在主线程交给系统打开；失败时返回 false，应用继续运行。 */
    override suspend fun openInstaller(path: String): Boolean {
        val exists = withContext(dispatchers.io) { File(path).exists() }
        if (!exists) {
            logger.warn { "打开安装包跳过，文件不存在: path=$path" }
            return false
        }
        logger.info { "开始打开安装包: path=$path" }
        return withContext(dispatchers.main) {
            try {
                Desktop.getDesktop().open(File(path))
                logger.info { "打开安装包成功: path=$path" }
                true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                logger.error(failure) { "打开安装包异常: path=$path" }
                false
            }
        }
    }

    /** 释放应用会话后退出进程，由安装包打开成功的路径调用。 */
    override fun exitAfterInstall() {
        logger.info { "安装包已启动，准备退出应用" }
        shutdownAppSession()
        shutdownLogging()
        exitProcess(0)
    }
}
