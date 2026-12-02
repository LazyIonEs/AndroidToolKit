package org.tool.kit.data.source

import com.android.apksig.ApkSigner
import com.android.apksig.KeyConfig
import com.android.ide.common.signing.CertificateInfo
import com.android.ide.common.signing.KeystoreHelper
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.tool.kit.domain.repository.ApkSigningRepository
import org.tool.kit.domain.signing.*
import java.io.File

private val logger = KotlinLogging.logger("ApkSigning")

class JvmApkSignerDataSource(private val io: CoroutineDispatcher) : ApkSigningRepository {
    /** 在 IO 线程完成输出冲突处理、密钥加载和 APK 签名；保留覆盖策略与签名方案设置。 */
    override suspend fun sign(request: SignApkRequest): SignApkOutcome = withContext(io) {
        val startNanos = System.nanoTime()
        val input = File(request.inputPath)
        val output = File(request.outputDirectory, request.outputFileName(input.nameWithoutExtension))
        val schemes = request.policy.schemes
        val credentials = request.credentials
        logger.info {
            "开始 APK 签名: input=${input.path}, output=${output.path}, policy=${request.policy.name}, schemes=[v1=${schemes.v1},v2=${schemes.v2},v3=${schemes.v3},v4=${schemes.v4}], align=${request.align}, overwrite=${request.overwrite}, keyPath=${credentials.path}, alias=${credentials.alias}"
        }
        try {
            ensureActive()
            if (output.exists()) {
                if (request.overwrite) {
                    logger.debug { "目标文件已存在，准备覆盖: output=${output.path}" }
                    output.delete()
                } else {
                    logger.warn { "APK 签名跳过，目标文件已存在: output=${output.path}" }
                    return@withContext SignApkOutcome.OutputAlreadyExists(output.name)
                }
            }
            val certificate: CertificateInfo = try {
                KeystoreHelper.getCertificateInfo(
                    "JKS",
                    File(credentials.path),
                    credentials.storePassword,
                    credentials.aliasPassword,
                    credentials.alias,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                // Do not log credentials or exception messages that might leak key/password details.
                logger.error { "加载签名证书失败 (${e.javaClass.simpleName}): keyPath=${credentials.path}, alias=${credentials.alias}" }
                return@withContext SignApkOutcome.Failure(e.message)
            }
            // 签名引擎需要私钥和对应证书链；凭据只用于加载，不进入结果对象。
            val config = ApkSigner.SignerConfig.Builder(
                "CERT",
                KeyConfig.Jca(certificate.key),
                listOf(certificate.certificate),
            ).build()
            ensureActive()
            ApkSigner.Builder(listOf(config)).setInputApk(input).setOutputApk(output)
                .setAlignFileSize(request.align).setAlignmentPreserved(!request.align)
                .setV1SigningEnabled(schemes.v1).setV2SigningEnabled(schemes.v2)
                .setV3SigningEnabled(schemes.v3).setV4SigningEnabled(schemes.v4)
                .setV4SignatureOutputFile(File(request.outputDirectory, request.v4FileName))
                .setV4ErrorReportingEnabled(true).build().sign()
            // The synchronous library may finish writing after cancellation; never publish that result.
            ensureActive()
            val exists = output.exists()
            val size = if (exists) output.length() else 0L
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            logger.info { "APK 签名完成: output=${output.path}, exists=$exists, size=$size, elapsedMs=$elapsedMs" }
            SignApkOutcome.Success(output.path, exists)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            logger.error(error) { "APK 签名失败: input=${input.path}, output=${output.path}, elapsedMs=$elapsedMs" }
            SignApkOutcome.Failure(error.message)
        }
    }
}
