package org.tool.kit.data.generator

import java.io.File
import kotlin.random.Random

/** Counts resource entries, rather than treating a values XML file as one resource. */
internal data class JunkResourceStats(
    val generated: Map<String, Int>,
    val requests: Map<String, Int>,
    val reused: Map<String, Int>,
)

internal enum class JunkDrawableUse { SURFACE, CONTROL, ICON }

/** An AAR-local pool. Each entry is written or buffered before its name is returned. */
internal class JunkResourcePool(
    private val workspace: File,
    private val prefix: String,
    private val budget: JunkResourceBudget,
    reuseIdenticalContent: Boolean = false,
    groupStringValues: Boolean = false,
    private val useDrawablePalettes: Boolean = false,
    private val shareVectorIcons: Boolean = false,
    private val shareResourcePresets: Boolean = false,
    private val theme: JunkLayoutTheme? = null,
    private val resourceTypeProfile: JunkGenerationProfile? = null,
) {
    private val limits = linkedMapOf(
        "drawable" to budget.drawable, "mipmap" to budget.mipmap,
        "anim" to budget.anim, "string" to budget.string, "assets" to budget.assets,
    )
    private val names = limits.keys.associateWith { mutableListOf<String>() }
    private val requests = limits.keys.associateWith { 0 }.toMutableMap()
    private val reused = limits.keys.associateWith { 0 }.toMutableMap()
    private val namesByContent = if (reuseIdenticalContent || useDrawablePalettes || shareResourcePresets) {
        limits.keys.associateWith { mutableMapOf<String, String>() }
    } else emptyMap()
    private val namesByUse = mutableMapOf<Pair<String, JunkDrawableUse>, MutableList<String>>()
    private val groupedStrings = if (groupStringValues) mutableListOf<String>() else null
    private val extraValueEntries = linkedMapOf<String, MutableList<String>>()
    private val extraValueXml = mutableListOf<String>()
    private var total = 0

    init {
        require(budget.total >= 0 && limits.values.all { it >= 0 }) { "Resource budgets must be nonnegative" }
        require(budget.newResourceProbability in 0.0..1.0) { "Resource creation probability must be between 0 and 1" }
        require(prefix.matches(Regex("[a-z][a-z0-9_]*"))) { "Invalid resource prefix: $prefix" }
    }

    @Synchronized
    fun request(type: String, random: Random, drawableUse: JunkDrawableUse? = null): String? {
        val pool = requireNotNull(names[type]) { "Unsupported pooled resource type: $type" }
        val use = if (useDrawablePalettes) when (type) {
            "drawable" -> drawableUse ?: JunkDrawableUse.SURFACE
            "mipmap" -> JunkDrawableUse.ICON
            else -> null
        } else null
        val compatible = use?.let { namesByUse.getOrPut(type to it) { mutableListOf() } } ?: pool
        requests[type] = requests.getValue(type) + 1
        if (total < budget.total && pool.size < limits.getValue(type) && random.nextDouble() < budget.newResourceProbability) {
            val name = if (resourceTypeProfile?.usesObfuscationFriendlyPackaging == true) {
                JunkV34Naming.resourcePoolEntryName(prefix, type, pool.size, random)
            } else {
                "${prefix}pool_${type}_${pool.size}"
            }
            val content = render(type, name, random, use)
            val known = namesByContent[type]
            known?.get(content)?.let { existing -> return reuse(type, existing) }
            write(type, name, content)
            // Complete the write or buffer append before reserving the entry.
            known?.put(content, name)
            pool += name
            if (use != null) compatible += name
            total++
            return name
        }
        if (compatible.isEmpty()) return null
        return reuse(type, compatible[random.nextInt(compatible.size)])
    }

    private fun reuse(type: String, name: String): String {
        reused[type] = reused.getValue(type) + 1
        return name
    }

    @Synchronized
    fun symbols(): Map<String, List<String>> = buildMap {
        names.filterKeys { it != "assets" }.forEach { (type, list) -> put(type, list.toList()) }
        extraValueEntries.forEach { (type, list) -> put(type, list.toList()) }
    }

    @Synchronized
    fun snapshot(): JunkResourceStats = JunkResourceStats(
        names.mapValues { it.value.size }, requests.toMap(), reused.toMap(),
    )

    /** Populate profile-specific typed non-text value declarations without adding new XML files. */
    @Synchronized
    fun populateProfiledValues(unitCount: Int, random: Random) {
        val profile = resourceTypeProfile?.takeIf { it.usesProfiledResourceTypes } ?: return
        if (budget.total <= 0 || groupedStrings == null || groupedStrings.isEmpty()) return
        fun record(type: String, name: String, xml: String) {
            extraValueEntries.getOrPut(type) { mutableListOf() } += name
            extraValueXml += xml
        }
        fun emitTypedEntries(typeIdx: Int, count: Int, tag: String, disjointDimens: Boolean) {
            val kind = if (profile.usesObfuscationFriendlyPackaging) "val" else "cfg"
            when (typeIdx) {
                0 -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}int_$idx"
                    record("integer", name, "<integer name=\"$name\">${random.nextInt(1, 10000)}</integer>")
                }
                1 -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}bool_$idx"
                    record("bool", name, "<bool name=\"$name\">${random.nextBoolean()}</bool>")
                }
                2 -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}frac_$idx"
                    record("fraction", name, "<fraction name=\"$name\">${random.nextInt(1, 100)}%</fraction>")
                }
                3 -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}dim_$idx"
                    val dp = if (disjointDimens) 100 + profile.id * 4 + (idx and 3) else random.nextInt(4, 96)
                    record("dimen", name, "<dimen name=\"$name\">${dp}dp</dimen>")
                }
                4 -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}arr_$idx"
                    val a = random.nextInt(1, 50)
                    val b = random.nextInt(51, 100)
                    record("array", name, "<integer-array name=\"$name\"><item>$a</item><item>$b</item></integer-array>")
                }
                5 -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}clr_$idx"
                    record("color", name, "<color name=\"$name\">#${"%06X".format(random.nextInt(0x1000000))}</color>")
                }
                6 -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}plu_$idx"
                    record("plurals", name, "<plurals name=\"$name\"><item quantity=\"one\">1</item><item quantity=\"other\">${random.nextInt(2, 9999)}</item></plurals>")
                }
                else -> repeat(count) { idx ->
                    val name = "${prefix}${kind}_${tag}sty_$idx"
                    record("style", name, "<style name=\"$name\" />")
                }
            }
        }
        if (profile.usesProfiledResourceMix) {
            val primaryType = (profile.calls.ordinal * 2 + profile.program.ordinal + profile.roles.ordinal * 3) % 8
            val scaleTier = (profile.program.ordinal + profile.input.ordinal) % 4
            val rawCount = when (scaleTier) {
                0 -> unitCount * 3 / 4
                1 -> unitCount * 2
                2 -> unitCount * 7 / 2
                else -> unitCount * 5
            }.coerceIn(8, 14000)
            if (((profile.roles.ordinal + profile.input.ordinal) and 1) == 1) {
                val primaryCount = (rawCount * 65 / 100).coerceAtLeast(4)
                val secondaryCount = (rawCount - primaryCount).coerceAtLeast(4)
                val secondaryType = (primaryType + 1 + (profile.state.ordinal % 3)) % 8
                emitTypedEntries(primaryType, primaryCount, "p_", disjointDimens = true)
                emitTypedEntries(secondaryType, secondaryCount, "s_", disjointDimens = true)
            } else {
                emitTypedEntries(primaryType, rawCount, "", disjointDimens = true)
            }
            return
        }
        val typeIdx = (profile.calls.ordinal * 4 + profile.program.ordinal) % 6
        val scaleTier = (profile.program.ordinal + profile.roles.ordinal) % 4
        val rawCount = when (scaleTier) {
            0 -> (unitCount / 4).coerceAtLeast(4)
            1 -> (unitCount * 4 / 5).coerceAtLeast(8)
            2 -> (unitCount * 2).coerceAtLeast(16)
            else -> (unitCount * 4).coerceAtLeast(24)
        }
        emitTypedEntries(typeIdx, rawCount.coerceAtMost(6000), "", disjointDimens = false)
    }

    /** Flush buffered string and typed value declarations before the workspace is archived. */
    @Synchronized
    fun finish() {
        val strings = groupedStrings?.takeIf { it.isNotEmpty() } ?: return
        val fileName = if (resourceTypeProfile?.usesObfuscationFriendlyPackaging == true) {
            "${prefix}strings_bundle.xml"
        } else {
            "${prefix}pool_strings.xml"
        }
        writeFile(File(workspace, "res/values/$fileName"), buildString {
            append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n")
            strings.forEach { append("    ").append(it).append('\n') }
            extraValueXml.forEach { append("    ").append(it).append('\n') }
            append("</resources>\n")
        })
    }

    private fun write(type: String, name: String, content: String) {
        if (type == "string" && groupedStrings != null) {
            groupedStrings += content
            return
        }
        val file = when (type) {
            "string" -> File(workspace, "res/values/$name.xml")
            "assets" -> File(workspace, "assets/$name.json")
            else -> File(workspace, "res/$type/$name.xml")
        }
        writeFile(file, content)
    }

    private fun writeFile(file: File, content: String) {
        check(file.parentFile.isDirectory || file.parentFile.mkdirs()) { "Cannot create resource directory: ${file.parent}" }
        file.writeText(content, Charsets.UTF_8)
    }

    private fun render(type: String, name: String, random: Random, use: JunkDrawableUse?): String = when (type) {
        "drawable", "mipmap" -> when (use) {
            null -> legacyDrawable(random)
            JunkDrawableUse.ICON -> {
                // Shared vectors describe only the geometry. Each ImageView supplies its own tint.
                val color = if (shareVectorIcons) (theme?.iconFillColor ?: "#36556F") else (theme?.foregrounds ?: colors).random(random)
                vector(color, random)
            }
            JunkDrawableUse.SURFACE, JunkDrawableUse.CONTROL -> background(use, random)
        }
        "anim" -> animation(random)
        "string" -> {
            val stringPool = theme?.stringLabels ?: labels
            val entry = "<string name=\"$name\" translatable=\"false\">${stringPool.random(random)} ${random.nextInt(1, 100)}</string>"
            if (groupedStrings != null) entry else "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>$entry</resources>\n"
        }
        else -> "{\"version\":1,\"mode\":${random.nextInt(4)},\"limit\":${random.nextInt(8, 65)}}\n"
    }

    private fun legacyDrawable(random: Random): String {
        val color = colors.random(random)
        return if (random.nextBoolean()) {
            """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="$color" />
    <corners android:radius="${random.nextInt(2, 17)}dp" />
    <stroke android:width="1dp" android:color="${colors.random(random)}" />
    <padding android:left="8dp" android:top="6dp" android:right="8dp" android:bottom="6dp" />
</shape>
"""
        } else vector(color, random)
    }

    private fun vector(color: String, random: Random): String {
        val path = iconPaths.random(random)
        return """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="$color" android:pathData="$path" />
</vector>
"""
    }

    /** Use a shared fill for each background style in versions with resource presets. */
    private fun background(use: JunkDrawableUse, random: Random): String = buildString {
        val control = use == JunkDrawableUse.CONTROL
        val color = when {
            theme != null -> if (control) theme.controlDrawableColor else theme.surfaceDrawableColor
            !shareResourcePresets -> surfaceColors.random(random)
            control -> surfaceColors[1]
            else -> surfaceColors[0]
        }
        val strokeColor = theme?.controlStrokeColor ?: "#36556F"
        val radius = if (control) 12 else 6
        appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        appendLine("""<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">""")
        appendLine("""    <solid android:color="$color" />""")
        appendLine("""    <corners android:radius="${radius}dp" />""")
        if (control) {
            appendLine("""    <stroke android:width="1dp" android:color="$strokeColor" />""")
        }
        appendLine("</shape>")
    }

    private fun animation(random: Random): String {
        val duration = if (shareResourcePresets) null else random.nextInt(80, 241)
        val namespace = " xmlns:android=\"http://schemas.android.com/apk/res/android\""
        val rootNamespace = if (shareResourcePresets) namespace else ""
        val body = when (random.nextInt(3)) {
            0 -> "<alpha$rootNamespace android:fromAlpha=\"0.6\" android:toAlpha=\"1.0\" android:duration=\"${duration ?: 180}\" />"
            1 -> "<translate$rootNamespace android:fromYDelta=\"4%\" android:toYDelta=\"0%\" android:duration=\"${duration ?: 220}\" />"
            else -> "<scale$rootNamespace android:fromXScale=\"0.96\" android:toXScale=\"1.0\" android:fromYScale=\"0.96\" android:toYScale=\"1.0\" android:pivotX=\"50%\" android:pivotY=\"50%\" android:duration=\"${duration ?: 160}\" />"
        }
        val root = if (shareResourcePresets) body else "<set$namespace>$body</set>"
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n$root\n"
    }

    private companion object {
        val labels = listOf("Overview", "Recent entries", "Details", "Options", "Continue", "Summary", "Review", "Available items")
        val colors = listOf("#E6EEF4", "#C7D8E8", "#DAE7DB", "#D9D1E3", "#F0E3D3", "#CEDFDF", "#36556F", "#526948")
        val surfaceColors = colors.take(6)
        val iconPaths = listOf("M4,4 L20,4 L20,20 L4,20 Z", "M12,2 L22,20 L2,20 Z",
            "M3,10 L10,10 L10,3 L14,3 L14,10 L21,10 L21,14 L14,14 L14,21 L10,21 L10,14 L3,14 Z")
    }
}
