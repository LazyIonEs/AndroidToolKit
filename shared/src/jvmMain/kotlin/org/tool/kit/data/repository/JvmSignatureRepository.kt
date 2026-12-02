package org.tool.kit.data.repository

import com.android.apksig.ApkVerifier
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.tool.kit.data.source.mapApkVerification
import org.tool.kit.data.source.toCertificateInformation
import org.tool.kit.domain.repository.SignatureRepository
import org.tool.kit.domain.signature.SignatureVerification
import java.io.File
import java.security.KeyStore
import java.security.cert.X509Certificate

private val logger = KotlinLogging.logger("SignatureRepository")

/**
 * @author      : LazyIonEs
 * @description : 在 IO 线程读取 APK 签名及密钥库证书，并映射为业务结果
 * @createDate  : 2026/1/29 10:29
 */
class JvmSignatureRepository(private val io: CoroutineDispatcher) : SignatureRepository {
    /**
     * APK签名信息
     * @param path 输入APK的路径
     */
    override suspend fun verifyApk(path: String): Result<SignatureVerification> = withContext(io) {
        val inputFile = File(path)
        val startNanos = System.nanoTime()
        logger.info { "开始读取 APK 签名信息: path=$path" }
        try {
            val result = ApkVerifier.Builder(inputFile).build().verify()
            val mapped = mapApkVerification(result, inputFile)
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            mapped.fold(
                onSuccess = { verification ->
                    logger.info {
                        "APK 签名信息读取完成: path=$path, verified=${verification.isSuccess}, signerCount=${verification.data.size}, elapsedMs=$elapsedMs"
                    }
                },
                onFailure = { failure ->
                    logger.warn {
                        "APK 签名信息校验失败: path=$path, reason=${failure.message ?: "unknown"}, elapsedMs=$elapsedMs"
                    }
                },
            )
            mapped
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            logger.error(e) { "APK 签名信息读取异常: path=$path, elapsedMs=$elapsedMs" }
            Result.failure(e)
        }
    }

    /** 读取指定别名的 X.509 证书并映射显示字段；普通读取错误转为 Result.failure。 */
    override suspend fun verifyCertificate(path: String, password: String, alias: String): Result<SignatureVerification> = withContext(io) {
        val startNanos = System.nanoTime()
        logger.info { "开始读取密钥库证书: path=$path, alias=$alias" }
        try {
            val file = File(path)
            val store = KeyStore.getInstance(KeyStore.getDefaultType())
            file.inputStream().use { store.load(it, password.toCharArray()) }
            val cert = store.getCertificate(alias)
            if (cert.type != "X.509") throw Exception("Key Certificate Type Is Not X509Certificate")
            cert as X509Certificate
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            logger.info { "读取密钥库证书成功: path=$path, alias=$alias, elapsedMs=$elapsedMs" }
            Result.success(
                SignatureVerification(
                    true,
                    false,
                    path,
                    file.name,
                    listOf(cert.toCertificateInformation(cert.version.toString())),
                )
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            // Do not log credentials or provider exception messages.
            logger.warn { "读取密钥库证书失败 (${error.javaClass.simpleName}): path=$path, alias=$alias, elapsedMs=$elapsedMs" }
            Result.failure(error)
        }
    }
}
