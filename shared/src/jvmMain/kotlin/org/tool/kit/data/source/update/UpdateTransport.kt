package org.tool.kit.data.source.update

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.onDownload
import io.ktor.client.plugins.retry
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.headers
import io.ktor.util.cio.writeChannel
import io.ktor.utils.io.copyAndClose
import kotlinx.coroutines.withContext
import org.apache.hc.core5.http.ConnectionClosedException
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.check_update_remaining_tips
import org.tool.kit.shared.generated.resources.network_connection_error
import org.tool.kit.shared.generated.resources.network_error
import java.io.File
import kotlin.time.Clock
import kotlin.time.ExperimentalTime



private val logger = KotlinLogging.logger("UpdateTransport")

private const val TIME_TO_TRIGGER_PROGRESS = 50

/**
 * Downloads the update package to [destFile] using the shared [client], throttling progress callbacks
 * to at least 50 ms intervals. Deletes [destFile] on ordinary failures and rethrows cancellations.
 * Total length falls back to 0 when unknown so the UI displays indeterminate progress.
 */
@OptIn(ExperimentalTime::class)
internal suspend fun downloadUpdateFile(
    io: kotlinx.coroutines.CoroutineDispatcher,
    client: HttpClient,
    url: String,
    destFile: File,
    onProgress: suspend (downloaded: Long, total: Long) -> Unit
) = withContext(io) {
    logger.info { "开始下载更新包: url=$url, destFile=$destFile" }
    destFile.parentFile?.let { parent ->
        if (!parent.exists()) parent.mkdirs()
    }
    if (destFile.exists()) destFile.delete()

    val startNanos = System.nanoTime()
    var lastProgressTime = 0L
    try {
        client.prepareGet(url) {
            retry { noRetry() }
            onDownload { bytesSentTotal: Long, contentLength: Long? ->
                val currentTime = Clock.System.now().toEpochMilliseconds()
                if (currentTime - lastProgressTime >= TIME_TO_TRIGGER_PROGRESS) {
                    onProgress(minOf(bytesSentTotal, contentLength ?: 0L), contentLength ?: 0)
                    lastProgressTime = currentTime
                }
            }
        }.execute { response ->
            response.bodyAsChannel().copyAndClose(destFile.writeChannel())
        }
        val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
        logger.info { "更新包下载完成: destFile=$destFile, bytes=${destFile.length()}, elapsedMs=$elapsedMs" }
        DownloadResult(true, null, null)
    } catch (cancelled: kotlinx.coroutines.CancellationException) {
        logger.info { "更新包下载已取消: url=$url, destFile=$destFile" }
        throw cancelled
    } catch (e: ConnectionClosedException) {
        logger.error(e) { "更新包下载连接中断: url=$url, destFile=$destFile" }
        destFile.delete()
        DownloadResult(false, Res.string.network_connection_error, destFile)
    } catch (e: Exception) {
        logger.error(e) { "更新包下载异常: url=$url, destFile=$destFile" }
        destFile.delete()
        DownloadResult(false, Res.string.network_error, null)
    }
}

/**
 * Requests the latest GitHub release using the shared [client], detects rate-limit exhaustion,
 * and distinguishes closed connections from other network errors.
 */
internal suspend fun checkUpdateTransport(
    io: kotlinx.coroutines.CoroutineDispatcher,
    client: HttpClient,
    url: String = "https://api.github.com/repos/LazyIonEs/AndroidToolKit/releases/latest"
) = withContext(io) {
    logger.info { "开始检查应用更新: url=$url" }
    try {
        val response: HttpResponse = client.get(url) {
            contentType(ContentType.Application.Json)
            headers {
                append(HttpHeaders.Accept, "application/vnd.github+json")
                append("X-GitHub-Api-Version", "2022-11-28")
            }
        }
        val remaining = response.headers["x-ratelimit-remaining"]
        if (remaining == "0") {
            logger.warn { "检查应用更新触发 GitHub API 限流: remaining=$remaining" }
            GithubRestResult(false, Res.string.check_update_remaining_tips, null)
        } else {
            val result: GithubRestLatestResult = response.body()
            logger.info { "检查应用更新响应成功: tagName=${result.tagName}, assetCount=${result.assets.size}" }
            GithubRestResult(true, null, result)
        }
    } catch (cancelled: kotlinx.coroutines.CancellationException) {
        throw cancelled
    } catch (e: ConnectionClosedException) {
        logger.error(e) { "检查应用更新连接中断" }
        GithubRestResult(false, Res.string.network_connection_error, null)
    } catch (e: Exception) {
        logger.error(e) { "检查应用更新异常" }
        GithubRestResult(false, Res.string.network_error, null)
    }
}

/**
 * 按点分隔的数字段比较版本，忽略开头的 v/V，缺失或非数字段按 0 处理。
 * 这是项目使用的数字版本比较规则，不解析预发布标签的优先级。
 */
internal fun String.isNewVersion(other: String): Boolean {
    fun normalize(version: String) = version.trim().removePrefix("v").removePrefix("V")
    val parts1 = normalize(this).split(".").map { it.toIntOrNull() ?: 0 }
    val parts2 = normalize(other).split(".").map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(parts1.size, parts2.size)) {
        val diff = parts1.getOrElse(i) { 0 } - parts2.getOrElse(i) { 0 }
        if (diff != 0) return diff > 0
    }
    return false
}

/** 根据安装包文件名中的系统和架构标记筛选资源；不支持的系统返回 null。 */
internal fun List<Asset>.filterByOS(osName: String = System.getProperty("os.name"), arch: String = System.getProperty("os.arch")): List<Asset>? {
    val isArm = arch.contains("aarch64", true) || arch.contains("arm64", true)
    val targetArchKeywords = if (isArm) {
        listOf("arm64", "aarch64")
    } else {
        listOf("x64", "x86_64", "amd64")
    }
    val targetOsKeyword = when {
        osName.startsWith("Mac") -> "macos"
        osName.startsWith("Linux") -> "linux"
        osName.startsWith("Win") -> "windows"
        else -> return null
    }
    return this.filter { asset ->
        val osMatches = asset.name.contains(targetOsKeyword, true)
        val archMatches = targetArchKeywords.any { keyword ->
            asset.name.contains(keyword)
        }
        osMatches && archMatches
    }
}

