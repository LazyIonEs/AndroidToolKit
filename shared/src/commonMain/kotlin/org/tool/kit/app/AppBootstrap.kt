package org.tool.kit.app

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import org.tool.kit.domain.preferences.PreferencesRepository
import org.tool.kit.domain.repository.StorageCapacity
import org.tool.kit.domain.repository.StorageRepository

private val logger = KotlinLogging.logger("AppBootstrap")

/** Prepared before the first visible composition. Holds only the one-time capacity seed. */
class AppBootstrap(private val preferences: PreferencesRepository, private val storage: StorageRepository) {
    var storageCapacity = StorageCapacity(0, 0)
        private set

    /** 首屏显示前等待设置加载并读取容量种子，避免界面先展示未初始化配置。 */
    suspend fun prepare() {
        try {
            preferences.awaitReady()
            storageCapacity = storage.readCapacity()
            logger.info {
                "应用初始化完成: usableBytes=${storageCapacity.usableBytes}, totalBytes=${storageCapacity.totalBytes}"
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            logger.error(failure) { "应用初始化失败" }
            throw failure
        }
    }
}
