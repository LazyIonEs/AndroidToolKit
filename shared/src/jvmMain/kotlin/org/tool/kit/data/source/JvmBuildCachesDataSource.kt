package org.tool.kit.data.source

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.tool.kit.domain.cleaner.*
import org.tool.kit.domain.repository.BuildCachesRepository
import java.io.IOException
import java.nio.file.*
import java.nio.file.attribute.BasicFileAttributes
import kotlin.coroutines.CoroutineContext

private val logger = KotlinLogging.logger("BuildCacheCleaner")

/** NIO traversal never follows links, including while measuring and deleting matched directories. */
class JvmBuildCachesDataSource(private val io: CoroutineDispatcher) : BuildCachesRepository {
    override fun scan(root: String) = scan(CleanerScanRequest.from(root, CleanerRuleConfig()))

    override fun scan(request: CleanerScanRequest, onIssue: (String) -> Unit) = flow {
        val context = currentCoroutineContext()
        val root = Paths.get(request.root).toAbsolutePath().normalize()
        require(!Files.isSymbolicLink(root) && Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS))
        val realRoot = root.toRealPath()
        val snapshot = request.copy(
            root = realRoot.toString(),
            rules = request.rules.map { it.copy(conditions = it.conditions.toList()) },
            whitelist = request.whitelist.toList(),
        )
        require(snapshot.maxDepth in 1..50 && snapshot.rules.isNotEmpty() && snapshot.rules.all { validateRule(it).isEmpty() })
        val startNanos = System.nanoTime()
        logger.info {
            "开始扫描构建缓存: root=$realRoot, maxDepth=${snapshot.maxDepth}, ruleCount=${snapshot.rules.size}, whitelistCount=${snapshot.whitelist.size}, includeHidden=${snapshot.includeHidden}"
        }
        val whitelistMatcher = buildWhitelistMatcher(snapshot.whitelist)
        if (whitelistMatcher.isProtected(realRoot)) {
            logger.warn { "缓存扫描跳过，根目录命中白名单: root=$realRoot" }
            return@flow
        }
        var matchedCount = 0
        var totalBytes = 0L
        var issueCount = 0
        fun reportIssue(path: String, reason: Throwable? = null) {
            issueCount++
            if (reason != null) logger.debug(reason) { "扫描缓存遇到受限或异常路径: path=$path" }
            else logger.debug { "扫描缓存跳过不安全路径: path=$path" }
            onIssue(path)
        }
        // A suspendable traversal keeps backpressure and cancellation at every directory entry.
        suspend fun visit(directory: Path, depth: Int) {
            context.ensureActive()
            try {
                Files.newDirectoryStream(directory).use { entries ->
                    for (path in entries) {
                        context.ensureActive()
                        try {
                            val attrs = Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                            if (attrs.isSymbolicLink || (!attrs.isDirectory && !attrs.isRegularFile)) continue
                            if (!snapshot.includeHidden && Files.isHidden(path)) continue
                            if (!safePath(realRoot, path)) { reportIssue(path.toString()); continue }
                            if (whitelistMatcher.isProtected(path)) continue
                            val relative = normalizeRelativePath(realRoot.relativize(path).toString())
                            val target = if (attrs.isDirectory) CleanerTarget.DIRECTORY else CleanerTarget.FILE
                            val containsProtected = attrs.isDirectory && whitelistMatcher.containsProtected(path)
                            val matched = if (containsProtected) {
                                emptyList()
                            } else {
                                matchingCleanerRules(snapshot.rules, target, path.fileName.toString(), relative, if (attrs.isRegularFile) attrs.size() else null)
                            }
                            if (matched.isNotEmpty()) {
                                val size = if (attrs.isDirectory) directorySize(path, context) { issue -> reportIssue(issue) } else attrs.size()
                                context.ensureActive()
                                matchedCount++
                                totalBytes = if (Long.MAX_VALUE - totalBytes < size) Long.MAX_VALUE else totalBytes + size
                                emit(BuildDirectory(realRoot.toString(), path.toString(), relative, size,
                                    attrs.lastModifiedTime().toMillis(), attrs.isDirectory, true,
                                    matched.map { it.id }.toSet(), matched.map { it.name }, matched.any { it.defaultSelected }, snapshot,
                                    attrs.fileKey()?.toString()))
                            } else if (attrs.isDirectory && depth < snapshot.maxDepth) visit(path, depth + 1)
                        } catch (cancelled: CancellationException) { throw cancelled }
                        catch (error: IOException) { reportIssue(path.toString(), error) }
                        catch (error: SecurityException) { reportIssue(path.toString(), error) }
                    }
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: IOException) {
                if (directory == realRoot) {
                    logger.error(failure) { "扫描缓存根目录失败: root=$realRoot" }
                    throw failure
                } else {
                    reportIssue(directory.toString(), failure)
                }
            }
            catch (failure: DirectoryIteratorException) {
                if (directory == realRoot) {
                    logger.error(failure) { "遍历缓存根目录失败: root=$realRoot" }
                    throw failure
                } else {
                    reportIssue(directory.toString(), failure)
                }
            }
            catch (failure: SecurityException) {
                if (directory == realRoot) {
                    logger.error(failure) { "无权限访问缓存根目录: root=$realRoot" }
                    throw failure
                } else {
                    reportIssue(directory.toString(), failure)
                }
            }
        }
        visit(realRoot, 1)
        val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
        logger.info {
            "缓存扫描完成: root=$realRoot, matchedCount=$matchedCount, totalBytes=$totalBytes, issueCount=$issueCount, elapsedMs=$elapsedMs"
        }
    }.flowOn(io).buffer(0)

    private fun directorySize(path: Path, context: CoroutineContext, onIssue: (String) -> Unit): Long {
        var bytes = 0L
        Files.walkFileTree(path, object : SimpleFileVisitor<Path>() {
            private fun count(attrs: BasicFileAttributes) {
                context.ensureActive()
                bytes = if (Long.MAX_VALUE - bytes < attrs.size()) Long.MAX_VALUE else bytes + attrs.size()
            }
            override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult { count(attrs); return FileVisitResult.CONTINUE }
            override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                context.ensureActive(); if (!attrs.isSymbolicLink) count(attrs); return FileVisitResult.CONTINUE
            }
            override fun visitFileFailed(file: Path, exc: IOException): FileVisitResult { context.ensureActive(); onIssue(file.toString()); return FileVisitResult.CONTINUE }
            override fun postVisitDirectory(dir: Path, exc: IOException?): FileVisitResult { context.ensureActive(); if (exc != null) onIssue(dir.toString()); return FileVisitResult.CONTINUE }
        })
        return bytes
    }

    private fun safePath(root: Path, path: Path): Boolean {
        if (path == root || path.parent == null || !path.startsWith(root)) return false
        var current = root
        if (Files.isSymbolicLink(current) || current.toRealPath() != root) return false
        for (part in root.relativize(path)) {
            current = current.resolve(part)
            if (Files.isSymbolicLink(current)) return false
        }
        val realPath = path.toRealPath()
        // Retain containment and also reject aliases such as directory junctions.
        return realPath.startsWith(root) && realPath == path
    }

    override suspend fun delete(directory: BuildDirectory): DeleteBuildCacheResult = withContext(io) {
        val context = currentCoroutineContext()
        context.ensureActive()
        val path = Paths.get(directory.path).toAbsolutePath().normalize()
        var safetyFailure = false
        var revalidated = false
        var failureReason: String? = null
        val deleted = try {
            val request = directory.request
            val root = Paths.get(directory.scanRoot).toAbsolutePath().normalize()
            val attrs = Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
            val target = if (attrs.isDirectory) CleanerTarget.DIRECTORY else CleanerTarget.FILE
            val whitelistMatcher = request?.let { buildWhitelistMatcher(it.whitelist) }
            val protectedByWhitelist = whitelistMatcher != null && (
                whitelistMatcher.isProtected(path) ||
                    (attrs.isDirectory && whitelistMatcher.containsProtected(path))
                )
            val valid = request != null && request.root == root.toString() && safePath(root, path) &&
                !protectedByWhitelist &&
                !attrs.isSymbolicLink && (attrs.isDirectory || attrs.isRegularFile) && attrs.isDirectory == directory.isDirectory &&
                (directory.fileKey == null || directory.fileKey == attrs.fileKey()?.toString()) &&
                matchingCleanerRules(request.rules, target, path.fileName.toString(), root.relativize(path).toString(),
                    if (attrs.isRegularFile) attrs.size() else null).map { it.id }.toSet() == directory.matchedRuleIds && directory.matchedRuleIds.isNotEmpty()
            if (!valid) {
                safetyFailure = true
                failureReason = if (protectedByWhitelist) "protected by whitelist" else "pre-delete validation failed"
                false
            } else {
                revalidated = true
                Files.walkFileTree(path, object : SimpleFileVisitor<Path>() {
                    override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult {
                        context.ensureActive()
                        if (!safePath(root, dir)) { safetyFailure = true; throw IOException("Path changed") }
                        if (whitelistMatcher != null && (whitelistMatcher.isProtected(dir) || whitelistMatcher.containsProtected(dir))) {
                            safetyFailure = true
                            throw IOException("Path protected")
                        }
                        return FileVisitResult.CONTINUE
                    }
                    override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                        context.ensureActive()
                        // Links inside a selected directory may be unlinked, but their target is never visited.
                        if (!safePath(root, file.parent) && file.parent != root) { safetyFailure = true; throw IOException("Path changed") }
                        if (whitelistMatcher != null && whitelistMatcher.isProtected(file)) {
                            safetyFailure = true
                            throw IOException("Path protected")
                        }
                        Files.delete(file); return FileVisitResult.CONTINUE
                    }
                    override fun postVisitDirectory(dir: Path, exc: IOException?): FileVisitResult {
                        context.ensureActive(); if (exc != null) throw exc
                        if (!safePath(root, dir)) { safetyFailure = true; throw IOException("Path changed") }
                        if (whitelistMatcher != null && whitelistMatcher.isProtected(dir)) {
                            safetyFailure = true
                            throw IOException("Path protected")
                        }
                        Files.delete(dir); return FileVisitResult.CONTINUE
                    }
                })
                true
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: NoSuchFileException) {
            safetyFailure = true
            failureReason = "NoSuchFileException: ${error.file}"
            false
        } catch (error: Exception) {
            if (!revalidated) safetyFailure = true
            failureReason = "${error.javaClass.simpleName}: ${error.message}"
            false
        }
        context.ensureActive()
        val isDirAfter = Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)
        val existsAfter = Files.exists(path, LinkOption.NOFOLLOW_LINKS)
        if (deleted) {
            logger.info {
                "已删除构建缓存: path=${directory.path}, isDirectory=${directory.isDirectory}, bytes=${directory.bytes}, rules=${directory.matchedRuleNames.joinToString(",")}"
            }
        } else {
            logger.warn {
                "删除构建缓存失败: path=${directory.path}, safetyFailure=$safetyFailure, exists=$existsAfter, reason=$failureReason"
            }
        }
        DeleteBuildCacheResult(directory, deleted, isDirAfter, existsAfter, safetyFailure)
    }

    private class WhitelistMatcher(private val protectedPaths: Set<Path>) {
        fun isProtected(path: Path): Boolean = protectedPaths.any { path.startsWith(it) }
        fun containsProtected(directory: Path): Boolean = protectedPaths.any { it != directory && it.startsWith(directory) }
    }

    private fun buildWhitelistMatcher(items: List<CleanerWhitelistItem>): WhitelistMatcher {
        val resolved = linkedSetOf<Path>()
        for (item in items) {
            val normalized = normalizeWhitelistPath(item.path)
            if (normalized.isEmpty() || !isAbsoluteWhitelistPath(normalized)) continue
            val parsed = try {
                Paths.get(normalized).toAbsolutePath().normalize()
            } catch (_: InvalidPathException) {
                continue
            }
            resolved.add(parsed)
            resolveRealNoFollow(parsed)?.let { resolved.add(it) }
            if (Files.exists(parsed)) {
                try {
                    resolved.add(parsed.toRealPath())
                } catch (_: IOException) {
                } catch (_: SecurityException) {
                }
            }
        }
        return WhitelistMatcher(resolved)
    }

    private fun resolveRealNoFollow(path: Path): Path? {
        var probe: Path? = path
        while (probe != null && !Files.exists(probe, LinkOption.NOFOLLOW_LINKS)) {
            probe = probe.parent
        }
        if (probe == null) return null
        return try {
            val resolvedBase = probe.toRealPath(LinkOption.NOFOLLOW_LINKS)
            if (probe == path) resolvedBase
            else resolvedBase.resolve(probe.relativize(path)).normalize()
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }
}
