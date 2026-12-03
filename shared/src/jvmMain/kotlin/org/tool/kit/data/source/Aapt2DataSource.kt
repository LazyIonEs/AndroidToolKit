package org.tool.kit.data.source

import java.io.File
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.tool.kit.core.process.*
import org.tool.kit.domain.apk.ApkCommandFailed
import org.tool.kit.utils.resourcesDirWithOs
import org.tool.kit.utils.isWindows

private val logger = KotlinLogging.logger("Aapt2DataSource")

class Aapt2Locator(
    private val resourceDirectory: () -> String = { resourcesDirWithOs },
    private val windows: Boolean = isWindows,
) {
    /** 定位随应用打包的当前系统 aapt2，并尝试补齐执行权限。 */
    fun locate(): File = File(resourceDirectory(), if (windows) "aapt2.exe" else "aapt2").apply {
        if (!exists()) {
            logger.warn { "未找到 aapt2 可执行文件: path=$absolutePath" }
        } else if (!canExecute() && !setExecutable(true)) {
            logger.warn { "无法为 aapt2 设置可执行权限: path=$absolutePath" }
        }
    }
}

class Aapt2DataSource(
    private val locator: Aapt2Locator,
    private val runner: ProcessRunner,
    private val io: CoroutineDispatcher,
) {
    /** 执行 dump badging；非零退出视为读取失败，不能把错误输出用于信息解析。 */
    suspend fun badging(path: String): String = withContext(io) {
        val result = runner.run(ProcessRequest(locator.locate().absolutePath, listOf("dump", "badging", path)))
        if (result.exitCode != 0) {
            logger.warn { "aapt2 dump badging 执行失败: path=$path, exitCode=${result.exitCode}, timedOut=${result.timedOut}" }
            throw ApkCommandFailed()
        }
        result.stdout
    }

    /** 提取 AndroidManifest.xml 的文本树；清单提取失败不阻断其余 APK 信息读取。 */
    suspend fun manifest(path: String): String? = withContext(io) {
        try {
            val result = runner.run(ProcessRequest(locator.locate().absolutePath, listOf("dump", "xmltree", path, "--file", "AndroidManifest.xml")))
            if (result.exitCode == 0) {
                result.stdout.trimIndent()
            } else {
                logger.warn { "aapt2 dump xmltree 执行失败: path=$path, exitCode=${result.exitCode}, timedOut=${result.timedOut}" }
                null
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            logger.error(error) { "提取 AndroidManifest xmltree 异常: path=$path" }
            null
        }
    }
}
