package org.tool.kit.tests.platform

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.joran.JoranConfigurator
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import ch.qos.logback.core.rolling.RollingFileAppender
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy
import ch.qos.logback.core.status.Status
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.coroutines.toFlowSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.slf4j.LoggerFactory
import org.tool.kit.core.coroutine.AppDispatchers
import org.tool.kit.core.process.ProcessRequest
import org.tool.kit.data.process.JvmProcessRunner
import org.tool.kit.data.repository.DefaultCleanerRulesRepository
import org.tool.kit.data.repository.DefaultPreferencesRepository
import org.tool.kit.data.repository.JvmKeyStoreRepository
import org.tool.kit.data.repository.JvmSigningProfileRepository
import org.tool.kit.data.source.JvmBuildCachesDataSource
import org.tool.kit.data.source.JvmKeyStoreDataSource
import org.tool.kit.data.source.PreferencesStorage
import org.tool.kit.domain.cleaner.BuildDirectory
import org.tool.kit.domain.cleaner.CleanerCondition
import org.tool.kit.domain.cleaner.CleanerRuleConfig
import org.tool.kit.domain.cleaner.CleanerRuleGroup
import org.tool.kit.domain.cleaner.CleanerScanRequest
import org.tool.kit.domain.keystore.GenerateKeyStoreOutcome
import org.tool.kit.domain.keystore.GenerateKeyStoreRequest
import org.tool.kit.domain.keystore.KeyStoreFormat
import org.tool.kit.domain.preferences.PreferenceChange
import org.tool.kit.domain.preferences.PreferencesSnapshot
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.domain.signing.SigningCredentials
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalSettingsApi::class, ExperimentalCoroutinesApi::class)
class LoggingSystemTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test
    fun logbackXmlLoadsWithoutErrorsOrWarningsAcrossAllModes() {
        val releaseDir = temporary.newFolder("release-logs")
        withConfiguredContext(env = "debug", aotTraining = "false", logDir = null) { context ->
            val root = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME)
            assertEquals(Level.DEBUG, root.level)
            assertNotNull(root.getAppender("STDOUT"))
        }
        withConfiguredContext(env = "release", aotTraining = "false", logDir = releaseDir.absolutePath) { context ->
            val root = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME)
            assertEquals(Level.INFO, root.level)
            val appender = assertIs<RollingFileAppender<ILoggingEvent>>(root.getAppender("FILE"))
            assertEquals(File(releaseDir, "logs/app.log").path, File(appender.file).path)
            assertIs<SizeAndTimeBasedRollingPolicy<ILoggingEvent>>(appender.rollingPolicy)
        }
        withConfiguredContext(env = "debug", aotTraining = "true", logDir = null) { context ->
            val root = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME)
            assertEquals(Level.INFO, root.level)
            assertNotNull(root.getAppender("STDOUT"))
        }
    }

    @Test
    fun keystoreAndSigningProfileFailuresNeverLogPasswords() = runBlocking {
        val storeSecret = "secret-store-pass-987"
        val aliasSecret = "secret-alias-pass-654"
        withCapturedLogs("KeyStoreGeneration", "KeyStoreRepository", "SigningProfileRepository") { events ->
            val missingStore = temporary.root.resolve("missing.jks")
            val repo = JvmKeyStoreRepository(Dispatchers.IO)
            assertNull(repo.loadAliases(missingStore.path, storeSecret))
            assertFalse(repo.validateAliasPassword(missingStore.path, storeSecret, "myAlias", aliasSecret))

            val blockerFile = temporary.newFile("not-a-directory")
            val dataSource = JvmKeyStoreDataSource(Dispatchers.IO)
            val outcome = dataSource.generate(
                GenerateKeyStoreRequest(
                    outputDirectory = blockerFile.path,
                    fileName = "test.jks",
                    storePassword = storeSecret,
                    aliasPassword = aliasSecret,
                    alias = "myAlias",
                    validityYears = "25",
                    authorName = "Author",
                    organizationalUnit = "OU",
                    organization = "Org",
                    city = "City",
                    province = "Province",
                    countryCode = "CN",
                    format = KeyStoreFormat.JKS,
                    keySize = 2048,
                )
            )
            assertIs<GenerateKeyStoreOutcome.Failure>(outcome)

            val profileFile = temporary.root.toPath().resolve("profiles.json")
            val failingProfiles = JvmSigningProfileRepository(
                io = Dispatchers.IO,
                file = profileFile,
                keyProvider = { error("keychain locked: $storeSecret") },
            )
            runCatching {
                failingProfiles.save(SigningCredentials(missingStore.path, storeSecret, "myAlias", aliasSecret))
            }
            runCatching {
                failingProfiles.replace(
                    SavedSigningProfile(missingStore.path, "oldAlias"),
                    SigningCredentials(missingStore.path, storeSecret, "myAlias", aliasSecret),
                )
            }
            Files.writeString(profileFile, "[{\"path\":\"${missingStore.path.replace("\\", "\\\\")}\",\"alias\":\"myAlias\",\"encryptedPasswords\":\"AAAAAAAAAAAAAAAAAAAA\"}]")
            runCatching {
                failingProfiles.load(SavedSigningProfile(missingStore.path, "myAlias"))
            }

            assertTrue(events.isNotEmpty(), "Expected security-related failure logs")
            for (event in events) {
                assertFalse(event.formattedMessage.contains(storeSecret), "Log leaked store password: ${event.formattedMessage}")
                assertFalse(event.formattedMessage.contains(aliasSecret), "Log leaked alias password: ${event.formattedMessage}")
                val throwableMsg = event.throwableProxy?.message.orEmpty()
                assertFalse(throwableMsg.contains(storeSecret), "Throwable leaked store password: $throwableMsg")
                assertFalse(throwableMsg.contains(aliasSecret), "Throwable leaked alias password: $throwableMsg")
            }
        }
    }

    @Test
    fun buildCacheCleanerLogsScanDeletionAndSafetyFailures() = runBlocking {
        val rootDir = temporary.newFolder("cleaner-root")
        val targetDir = File(rootDir, "build").apply { mkdirs() }
        File(targetDir, "temp.txt").writeText("12345")
        val rules = listOf(
            CleanerRuleGroup(
                id = "rule-build",
                name = "build",
                defaultSelected = true,
                conditions = listOf(CleanerCondition.Text(value = "build")),
            )
        )
        val config = CleanerRuleConfig(rules = rules, maxDepth = 5)
        withCapturedLogs("BuildCacheCleaner") { events ->
            val source = JvmBuildCachesDataSource(Dispatchers.IO)
            val discovered = source.scan(CleanerScanRequest.from(rootDir.path, config)).toList()
            assertEquals(1, discovered.size)

            val deleted = source.delete(discovered.single())
            assertTrue(deleted.deleted)

            val missingResult = source.delete(
                BuildDirectory(
                    scanRoot = rootDir.path,
                    path = File(rootDir, "nonexistent").path,
                    displayPath = "nonexistent",
                    bytes = 0,
                    modifiedAt = 0,
                    isDirectory = true,
                    exists = true,
                    matchedRuleIds = setOf("rule-build"),
                    matchedRuleNames = listOf("build"),
                    defaultSelected = true,
                    request = CleanerScanRequest.from(rootDir.path, config),
                )
            )
            assertFalse(missingResult.deleted)
            assertTrue(missingResult.safetyFailure)

            assertTrue(events.any { it.level == Level.INFO && it.formattedMessage.contains("开始扫描构建缓存") })
            assertTrue(events.any { it.level == Level.INFO && it.formattedMessage.contains("缓存扫描完成") })
            assertTrue(events.any { it.level == Level.INFO && it.formattedMessage.contains("已删除构建缓存") })
            assertTrue(events.any { it.level == Level.WARN && it.formattedMessage.contains("删除构建缓存失败") })
        }
    }

    @Test
    fun processRunnerLogsWarnOnNonZeroExit() = runBlocking {
        val javaBin = File(System.getProperty("java.home"), "bin/java").let { candidate ->
            if (candidate.exists()) candidate else File(System.getProperty("java.home"), "bin/java.exe")
        }
        withCapturedLogs("ProcessRunner") { events ->
            val runner = JvmProcessRunner(Dispatchers.IO)
            val result = runner.run(ProcessRequest(javaBin.absolutePath, listOf("-invalidFlagForLoggingTest")))
            assertTrue(result.exitCode != 0)
            assertTrue(events.any { it.level == Level.WARN && it.formattedMessage.contains("外部进程异常结束") })
        }
    }

    @Test
    fun preferencesAndCleanerRulesLogWriteFailuresRecoveryAndSaves() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = AppDispatchers(dispatcher, dispatcher, dispatcher)
        withCapturedLogs("Preferences", "CleanerRules") { events ->
            val failingStorage = object : PreferencesStorage {
                override suspend fun read(): PreferencesSnapshot = PreferencesSnapshot(ready = true)
                override suspend fun write(change: PreferenceChange, snapshot: PreferencesSnapshot) {
                    error("disk full")
                }
            }
            val prefs = DefaultPreferencesRepository(failingStorage, dispatchers)
            prefs.awaitReady()
            prefs.change(PreferenceChange.DeveloperMode(true))
            advanceUntilIdle()
            prefs.close()

            val settings = MapSettings()
            settings.putString(DefaultCleanerRulesRepository.KEY, "{broken-json")
            val rulesRepo = DefaultCleanerRulesRepository(settings.toFlowSettings(dispatcher))
            val recovered = rulesRepo.awaitReady()
            assertTrue(recovered.recovered)
            rulesRepo.save(recovered.config.copy(maxDepth = 8))

            assertTrue(events.any { it.loggerName == "Preferences" && it.level == Level.ERROR && it.formattedMessage.contains("偏好设置写入失败") })
            assertTrue(events.any { it.loggerName == "CleanerRules" && it.level == Level.WARN && it.formattedMessage.contains("清理规则配置加载异常") })
            assertTrue(events.any { it.loggerName == "CleanerRules" && it.level == Level.INFO && it.formattedMessage.contains("保存清理规则成功") })
        }
    }

    private fun withConfiguredContext(
        env: String,
        aotTraining: String,
        logDir: String?,
        block: (LoggerContext) -> Unit,
    ) {
        val context = LoggerContext()
        context.putProperty("app.log.env", env)
        context.putProperty("compose.aot.training-run", aotTraining)
        if (logDir != null) {
            context.putProperty("app.log.dir", logDir)
        }
        try {
            val configurator = JoranConfigurator().apply { this.context = context }
            val url = requireNotNull(LoggingSystemTest::class.java.classLoader.getResource("logback.xml"))
            configurator.doConfigure(url)
            val problems = context.statusManager.copyOfStatusList.filter { it.level >= Status.WARN }
            assertTrue(
                problems.isEmpty(),
                "Expected no Logback WARN/ERROR statuses for env=$env aotTraining=$aotTraining, got: $problems",
            )
            block(context)
        } finally {
            context.stop()
        }
    }

    private inline fun withCapturedLogs(vararg names: String, block: (List<ILoggingEvent>) -> Unit) {
        val appender = ListAppender<ILoggingEvent>().apply { start() }
        val loggers = names.map { name ->
            (LoggerFactory.getLogger(name) as Logger).also { logger ->
                logger.addAppender(appender)
            }
        }
        try {
            block(appender.list)
        } finally {
            loggers.forEach { it.detachAppender(appender) }
            appender.stop()
        }
    }
}
