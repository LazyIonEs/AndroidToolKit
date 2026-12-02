package org.tool.kit.data.repository

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.tool.kit.domain.repository.KeyStoreRepository
import java.io.FileInputStream
import java.security.KeyStore

private val logger = KotlinLogging.logger("KeyStoreRepository")

class JvmKeyStoreRepository(
    private val io: CoroutineDispatcher,
    private val source: org.tool.kit.data.source.JvmKeyStoreDataSource = org.tool.kit.data.source.JvmKeyStoreDataSource(io),
) : KeyStoreRepository {
    override suspend fun generate(request: org.tool.kit.domain.keystore.GenerateKeyStoreRequest) = source.generate(request)

    /** 在 IO 线程打开密钥库并枚举别名，读取失败返回 null；日志只记录异常类型。 */
    override suspend fun loadAliases(path: String, password: String): List<String>? = withContext(io) {
        try {
            val store = KeyStore.getInstance(KeyStore.getDefaultType())
            FileInputStream(path).use { store.load(it, password.toCharArray()) }
            val aliases = store.aliases()
            buildList { while (aliases.hasMoreElements()) add(aliases.nextElement()) }.also { list ->
                logger.debug { "加载密钥库别名成功: path=$path, aliasCount=${list.size}" }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            // Do not log credentials or exception messages from password providers.
            logger.warn { "加载密钥库别名失败 (${e.javaClass.simpleName}): path=$path" }
            null
        }
    }

    /** 同时检查别名存在且私钥可读取，区分密钥库密码与别名密码。 */
    override suspend fun validateAliasPassword(
        path: String, storePassword: String, alias: String?, password: String
    ): Boolean = withContext(io) {
        try {
            val store = KeyStore.getInstance(KeyStore.getDefaultType())
            FileInputStream(path).use { store.load(it, storePassword.toCharArray()) }
            store.containsAlias(alias) && store.getKey(alias, password.toCharArray()) != null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            logger.warn { "校验密钥别名密码失败 (${e.javaClass.simpleName}): path=$path, alias=$alias" }
            false
        }
    }
}
