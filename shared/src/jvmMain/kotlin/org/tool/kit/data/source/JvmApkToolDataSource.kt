package org.tool.kit.data.source

import brut.androlib.ApkBuilder
import brut.androlib.ApkDecoder
import brut.androlib.Config
import brut.androlib.res.xml.ResXmlUtils
import brut.directory.ExtFile
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.tool.kit.domain.apk.*
import org.tool.kit.domain.repository.*
import org.tool.kit.utils.renameManifestPackage
import org.tool.kit.utils.renameValueAppName
import java.io.File

private val logger = KotlinLogging.logger("ApkTool")

class JvmApkToolDataSource(private val template: File, private val io: CoroutineDispatcher) : ApkToolRepository {
    /** 解码模板并创建绑定本次目录、构建配置和请求参数的会话。 */
    override suspend fun decode(workspace: ApkBuildWorkspace, request: BuildApkRequest): ApkBuildSession = withContext(io) {
        ensureActive()
        val decodeStartNanos = System.nanoTime()
        val directory = File(workspace.directory)
        logger.info {
            "开始解码 APK 模板: template=${template.path}, packageName=${request.packageName}, appName=${request.appName}, versionName=${request.versionName}, minSdk=${request.minSdkVersion}, targetSdk=${request.targetSdkVersion}, outputPath=${workspace.outputPath}"
        }
        val config = Config(request.versionName).apply {
            isAnalysisMode = true
            isForced = true
            isDebuggable = true
            workspace.frameworkDirectory?.let { frameworkDirectory = it }
        }
        val decoder = ApkDecoder(ExtFile(template), config)
        decoder.decode(directory)
        val info = decoder.apkInfo
        val decodeElapsedMs = (System.nanoTime() - decodeStartNanos) / 1_000_000
        logger.info { "APK 模板解码完成: workspace=${directory.path}, elapsedMs=$decodeElapsedMs" }
        object : ApkBuildSession {
            override suspend fun updateManifest() = withContext(io) {
                ensureActive()
                val manifest = File(directory, "AndroidManifest.xml")
                logger.debug { "修改构建清单: manifest=${manifest.path}, packageName=${request.packageName}" }
                // 版本值统一由构建元数据写回，先移除清单旧值以免两处信息冲突。
                ResXmlUtils.removeManifestVersions(manifest)
                renameManifestPackage(manifest, request.packageName, request.minSdkVersion, request.targetSdkVersion)
            }

            override suspend fun updateAppName() = withContext(io) {
                ensureActive()
                logger.debug { "修改应用名称: appName=${request.appName}" }
                renameValueAppName(File(directory, "res/values/strings.xml"), request.appName)
            }

            override suspend fun copyIcon() = withContext(io) {
                ensureActive()
                val source = File(request.iconPath)
                logger.debug { "替换应用图标: iconPath=${source.path}" }
                for (density in listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")) {
                    ensureActive()
                    val folder = File(directory, "res/mipmap-$density")
                    // 移除原密度资源后再复制新图标，避免同名资源保留不同扩展名。
                    folder.deleteRecursively()
                    source.copyTo(File(folder, "ic_launcher.${source.extension}"), overwrite = true)
                }
            }

            override suspend fun saveMetadata(versionCode: Int) = withContext(io) {
                ensureActive()
                logger.debug {
                    "保存 apktool 元数据: versionCode=$versionCode, versionName=${request.versionName}, minSdk=${request.minSdkVersion}, targetSdk=${request.targetSdkVersion}"
                }
                info.versionInfo.versionCode = versionCode
                info.versionInfo.versionName = request.versionName
                info.sdkInfo.minSdkVersion = request.minSdkVersion
                info.sdkInfo.targetSdkVersion = request.targetSdkVersion
                info.save(directory)
            }

            override suspend fun build() = withContext(io) {
                ensureActive()
                val buildStartNanos = System.nanoTime()
                logger.info { "开始构建 APK: outputPath=${workspace.outputPath}" }
                ExtFile(directory).use { ApkBuilder(it, config).build(File(workspace.outputPath)) }
                ensureActive()
                val size = File(workspace.outputPath).length()
                val buildElapsedMs = (System.nanoTime() - buildStartNanos) / 1_000_000
                logger.info { "构建 APK 完成: outputPath=${workspace.outputPath}, size=$size, elapsedMs=$buildElapsedMs" }
            }

            override suspend fun outputSize() = withContext(io) { File(workspace.outputPath).length() }
        }
    }
}
