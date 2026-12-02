package org.tool.kit.data.source

import com.android.ide.common.signing.KeystoreHelper
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.tool.kit.domain.keystore.GenerateKeyStoreOutcome
import org.tool.kit.domain.keystore.GenerateKeyStoreRequest
import java.io.File

/** Blocking key generation owns its output until the helper actually returns. */
class JvmKeyStoreDataSource(private val io: CoroutineDispatcher) {
    private val generationLock = Mutex()
    private val logger = KotlinLogging.logger("KeyStoreGeneration")

    /** 串行调用同步密钥生成器；锁保持到阻塞调用返回，避免同实例的生成请求交叠。 */
    suspend fun generate(request: GenerateKeyStoreRequest): GenerateKeyStoreOutcome = generationLock.withLock {
        withContext(io) {
            val outputFile = File(request.outputDirectory, request.fileName)
            val startNanos = System.nanoTime()
            logger.info {
                "开始生成密钥库: output=${outputFile.path}, format=${request.format.name}, keySize=${request.keySize}, alias=${request.alias}, validityYears=${request.validityYears}"
            }
            try {
                val result = KeystoreHelper.createNewStore(
                    request.format.name,
                    outputFile,
                    request.storePassword,
                    request.aliasPassword,
                    request.alias,
                    "CN=${request.authorName},OU=${request.organizationalUnit},O=${request.organization},L=${request.city},S=${request.province}, C=${request.countryCode}",
                    request.validityYears.toInt(),
                    request.keySize
                )
                val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
                if (result) {
                    logger.info { "生成密钥库成功: output=${outputFile.path}, elapsedMs=$elapsedMs" }
                    GenerateKeyStoreOutcome.Success(outputFile.path)
                } else {
                    logger.warn { "生成密钥库未生成文件: output=${outputFile.path}, elapsedMs=$elapsedMs" }
                    GenerateKeyStoreOutcome.Failure()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
                // Do not log credentials or exception messages from key generation.
                logger.error { "生成密钥库失败 (${e.javaClass.simpleName}): output=${outputFile.path}, elapsedMs=$elapsedMs" }
                GenerateKeyStoreOutcome.Failure(e.message)
            }
        }
    }
}
