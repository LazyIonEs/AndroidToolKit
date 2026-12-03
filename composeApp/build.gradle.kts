import org.jetbrains.compose.desktop.application.dsl.AotMode
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractProguardTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.koin.compiler)
}

// Build properties
val kitVersion = providers.gradleProperty("kitVersion").get()
val kitPackageName = providers.gradleProperty("kitPackageName").get()
val kitDescription = providers.gradleProperty("kitDescription").get()
val kitCopyright = providers.gradleProperty("kitCopyright").get()
val kitVendor = providers.gradleProperty("kitVendor").get()
val kitLicenseFile = providers.gradleProperty("kitLicenseFile").get()

val javaLanguageVersion = JavaLanguageVersion.of(25)
val javaVendor = JvmVendorSpec.JETBRAINS

// Group and version
group = "org.tool.kit"
version = kitVersion

// Exclude conflicting dependencies
configurations.commonMainApi {
    // Exclude BouncyCastle modules (using custom versions in shared/libs)
    exclude(group = "org.bouncycastle", module = "bcpkix-jdk18on")
    exclude(group = "org.bouncycastle", module = "bcprov-jdk18on")
    exclude(group = "org.bouncycastle", module = "bcutil-jdk18on")
    exclude(group = "net.sf.kxml", module = "kxml2")
}

kotlin {
    // Java toolchain configuration
    jvmToolchain {
        languageVersion.set(javaLanguageVersion)
        vendor.set(javaVendor)
    }

    // Target configuration
    jvm()

    // Source sets
    sourceSets {
        // Common dependencies
        commonMain.dependencies {
            implementation(projects.shared)
        }

        // JVM-specific dependencies
        jvmMain.dependencies {
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

// Kotlin compiler options
tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_25)
        freeCompilerArgs.add("-opt-in=kotlin.RequiresOptIn")
    }
}

// Java execution configuration
tasks.withType<JavaExec>().configureEach {
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(javaLanguageVersion)
        vendor.set(javaVendor)
    })
}

// ========================================
// Compose Desktop Application Configuration
// ========================================

compose.desktop {
    application {
        mainClass = "org.tool.kit.MainKt"
        javaHome = javaToolchains.launcherFor {
            languageVersion.set(javaLanguageVersion)
            vendor.set(javaVendor)
        }.get().metadata.installationPath.asFile.absolutePath

        // Determine build environment
        val env = if (project.gradle.startParameter.taskNames.any {
                it.contains("Release", ignoreCase = true)
            }) "release" else "debug"

        // JVM arguments for desktop application
        jvmArgs += listOf(
            "-Djava.net.useSystemProxies=true",           // Use system proxies
            "-Dorg.slf4j.simpleLogger.defaultLogLevel=INFO",  // Logging level
            "-Dkotlin-logging-to-logback=true",           // Logback integration
            "-Dapp.log.dir=${'$'}APPDIR",                 // Log directory
            "-Dapp.log.env=$env",                         // Build environment
        )

        // Depend on Rust build tasks
        this@application.dependsOn(":shared:rustTasks")

        // Native distributions configuration
        nativeDistributions {
            // Supported target formats
            targetFormats(
                TargetFormat.Dmg,   // macOS
                TargetFormat.Msi,   // Windows installer
                TargetFormat.Exe,   // Windows executable
                TargetFormat.Deb,   // Debian/Ubuntu
                TargetFormat.Rpm    // RedHat/Fedora
            )

            // Application metadata
            packageName = kitPackageName
            packageVersion = kitVersion
            description = kitDescription
            copyright = kitCopyright
            vendor = kitVendor

            // Required JVM modules
            modules(
                "java.compiler",
                "java.instrument",
                "java.naming",
                "java.prefs",
                "java.rmi",
                "java.scripting",
                "java.security.jgss",
                "java.sql",
                "jdk.management",
                "jdk.net",
                "jdk.security.auth",
                "jdk.unsupported"
            )

            // Output directories
            outputBaseDir.set(project.layout.projectDirectory.dir("output"))
            appResourcesRootDir.set(project.layout.projectDirectory.dir("resources"))

            // Linux-specific configuration
            linux {
                debPackageVersion = packageVersion
                rpmPackageVersion = packageVersion
                debMaintainer = "lazyiones@gmail.com"
                iconFile.set(project.file("launcher/icon.png"))
            }

            // macOS-specific configuration
            macOS {
                dmgPackageVersion = packageVersion
                pkgPackageVersion = packageVersion
                packageBuildVersion = packageVersion
                dmgPackageBuildVersion = packageVersion
                pkgPackageBuildVersion = packageVersion
                bundleID = "org.tool.kit"
                dockName = kitPackageName
                iconFile.set(project.file("launcher/icon.icns"))

                jvmArgs("-Dapple.awt.application.appearance=system") // System appearance on macOS

                infoPlist {
                    this.extraKeysRawXml = macExtraPlistKeys
                }
            }

            // Windows-specific configuration
            windows {
                msiPackageVersion = packageVersion
                exePackageVersion = packageVersion
                menuGroup = packageName
                dirChooser = false
                perUserInstall = true
                shortcut = true
                menu = true
                // UUID for Windows installer upgrade
                upgradeUuid = "2B0C6D0B-BEB7-4E64-807E-BEE0F91C7B04"
                iconFile.set(project.file("launcher/icon.ico"))
            }
        }

        // ProGuard configuration for release builds
        buildTypes.release.proguard {
            version.set("7.10.0")
            obfuscate.set(true)
            optimize.set(true)
            joinOutputJars.set(true)
            configurationFiles.from(project.file("compose-desktop.pro"))
        }

        // AOT startup optimization configuration for release builds
        val aotModeProperty = providers.gradleProperty("aotMode").orNull
        val aotLoggingProperty = providers.gradleProperty("aotLogging").orNull?.toBooleanStrictOrNull() ?: false
        buildTypes.release.aot {
            mode = when (aotModeProperty?.lowercase()) {
                "none" -> AotMode.None
                "appcds-auto" -> AotMode.AppCdsAuto
                "appcds-prebuild" -> AotMode.AppCdsPrebuild
                null, "", "aot-prebuild" -> AotMode.AotPrebuild
                else -> error("Unsupported aotMode: $aotModeProperty")
            }
            logging = aotLoggingProperty
        }
    }
}

val macExtraPlistKeys: String
    get() = """
      <key>CFBundleLocalizations</key>
      <array>
        <string>en_US</string>
        <string>en_GB</string>
        <string>zh_CN</string>
      </array>
    """

val currentJnaNativePrefix: String = run {
    val osName = System.getProperty("os.name").lowercase()
    val osArch = System.getProperty("os.arch").lowercase()
    val jnaOs = when {
        osName.contains("mac") || osName.contains("darwin") -> "darwin"
        osName.contains("win") -> "win32"
        osName.contains("linux") -> "linux"
        else -> ""
    }
    val jnaArch = when (osArch) {
        "aarch64", "arm64" -> "aarch64"
        "amd64", "x86_64", "x64" -> "x86-64"
        "x86", "i386", "i686" -> "x86"
        else -> ""
    }
    if (jnaOs.isNotEmpty() && jnaArch.isNotEmpty()) "com/sun/jna/$jnaOs-$jnaArch/" else ""
}

val currentApktoolPrebuiltPrefix: String = run {
    val osName = System.getProperty("os.name").lowercase()
    when {
        osName.contains("mac") || osName.contains("darwin") -> "prebuilt/macosx/"
        osName.contains("win") -> "prebuilt/windows/"
        osName.contains("linux") -> "prebuilt/linux/"
        else -> ""
    }
}

fun shouldStripReleaseJarEntry(
    entryName: String,
    targetJnaPrefix: String,
    targetApktoolPrefix: String,
): Boolean {
    if (targetApktoolPrefix.isNotEmpty() &&
        (entryName.startsWith("prebuilt/macosx/") ||
            entryName.startsWith("prebuilt/linux/") ||
            entryName.startsWith("prebuilt/windows/")) &&
        !entryName.startsWith(targetApktoolPrefix)
    ) {
        return true
    }
    if (entryName.startsWith("org/bouncycastle/pqc/") && entryName.endsWith(".properties")) {
        return true
    }
    if (targetJnaPrefix.isNotEmpty() &&
        entryName.startsWith("com/sun/jna/") &&
        !entryName.startsWith("com/sun/jna/platform/") &&
        (entryName.endsWith("jnidispatch.dll") ||
            entryName.endsWith("libjnidispatch.so") ||
            entryName.endsWith("libjnidispatch.jnilib") ||
            entryName.endsWith("libjnidispatch.a")) &&
        !entryName.startsWith(targetJnaPrefix)
    ) {
        return true
    }
    return false
}

tasks.withType<AbstractProguardTask>().configureEach {
    val targetJnaPrefix = currentJnaNativePrefix
    val targetApktoolPrefix = currentApktoolPrebuiltPrefix
    val outputDirectory = destinationDir
    inputs.property("targetJnaNativePrefix", targetJnaPrefix)
    inputs.property("targetApktoolPrebuiltPrefix", targetApktoolPrefix)
    inputs.property("stripRedundantReleaseResources", true)

    doLast {
        val jars = outputDirectory.get().asFile.listFiles { file ->
            file.isFile && file.extension.equals("jar", ignoreCase = true)
        } ?: return@doLast

        for (jarFile in jars) {
            val tempJar = File(jarFile.parentFile, "${jarFile.name}.stripped.tmp")
            ZipFile(jarFile).use { zip ->
                ZipOutputStream(tempJar.outputStream().buffered()).use { zos ->
                    val entries = zip.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        if (shouldStripReleaseJarEntry(entry.name, targetJnaPrefix, targetApktoolPrefix)) {
                            continue
                        }
                        val outEntry = ZipEntry(entry.name).apply {
                            time = entry.time
                            if (entry.method == ZipEntry.STORED) {
                                method = ZipEntry.STORED
                                size = entry.size
                                compressedSize = entry.compressedSize
                                crc = entry.crc
                            } else {
                                method = ZipEntry.DEFLATED
                            }
                        }
                        zos.putNextEntry(outEntry)
                        if (!entry.isDirectory) {
                            zip.getInputStream(entry).use { it.copyTo(zos) }
                        }
                        zos.closeEntry()
                    }
                }
            }
            Files.move(tempJar.toPath(), jarFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
