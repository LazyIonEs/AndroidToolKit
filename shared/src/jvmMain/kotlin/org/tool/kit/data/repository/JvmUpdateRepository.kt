package org.tool.kit.data.repository

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.client.HttpClient
import org.jetbrains.compose.resources.StringResource
import org.tool.kit.BuildConfig
import org.tool.kit.core.coroutine.AppDispatchers
import org.tool.kit.data.source.update.*
import org.tool.kit.domain.repository.*
import org.tool.kit.shared.generated.resources.*
import java.io.File

private val logger = KotlinLogging.logger("UpdateRepository")

class JvmUpdateRepository(
    private val dispatchers: AppDispatchers,
    private val httpClient: HttpClient,
) : UpdateRepository {
    /** 把传输结果转换为业务结果，仅展示版本更新且包含当前系统、架构安装包的发布。 */
    override suspend fun check(): UpdateCheckResult {
        val result = checkUpdateTransport(dispatchers.io, httpClient)
        if (!result.isSuccess) return UpdateCheckResult.Failed(error(result.msg))
        val latest = checkNotNull(result.data)
        if (!latest.tagName.isNewVersion(BuildConfig.APP_VERSION)) {
            logger.info { "当前已是最新版本: current=${BuildConfig.APP_VERSION}, latest=${latest.tagName}" }
            return UpdateCheckResult.Latest
        }
        val assets = latest.assets.filterByOS().orEmpty().map { UpdateAsset(it.name, it.browserDownloadUrl) }
        if (assets.isEmpty()) {
            logger.info { "发现新版本但无匹配当前平台的安装包: latest=${latest.tagName}" }
            return UpdateCheckResult.Latest
        }
        logger.info { "发现可用更新: current=${BuildConfig.APP_VERSION}, latest=${latest.tagName}, matchedAssets=${assets.size}" }
        return UpdateCheckResult.Available(UpdateRelease(latest.tagName, latest.htmlUrl, latest.createdAt, latest.body, assets))
    }

    /** 以资源名确定目标文件，把下载错误和成功路径转换为业务类型。 */
    override suspend fun download(asset: UpdateAsset, outputDirectory: String, progress: suspend (Long, Long) -> Unit): UpdateDownloadResult {
        val file = File(outputDirectory, asset.name)
        val result = downloadUpdateFile(dispatchers.io, httpClient, asset.downloadUrl, file, progress)
        return if (result.isSuccess) UpdateDownloadResult.Downloaded(file.path) else UpdateDownloadResult.Failed(error(result.msg))
    }

    private fun error(resource: StringResource?): UpdateError = when (resource) {
        Res.string.network_connection_error -> UpdateError.CONNECTION
        Res.string.check_update_remaining_tips -> UpdateError.RATE_LIMIT
        else -> UpdateError.NETWORK
    }
}
