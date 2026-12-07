package org.tool.kit.tests.data

import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.random.Random
import kotlin.test.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.tool.kit.data.generator.AndroidJunkGenerator
import org.tool.kit.data.generator.JunkDrawableUse
import org.tool.kit.data.generator.JunkGenerationPolicy
import org.tool.kit.data.generator.JunkGenerationProfile
import org.tool.kit.data.generator.JunkLayoutComposer
import org.tool.kit.data.generator.JunkLayoutTheme
import org.tool.kit.data.generator.JunkResourceBudget
import org.tool.kit.data.generator.JunkResourcePool
import org.w3c.dom.Element

class JunkLayoutResourceTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test fun concurrentRequestsRespectBothBudgetsAndPublishOnlyCompleteCompatibleResources() {
        val work = temporary.newFolder()
        val pool = JunkResourcePool(work, "parallel_", JunkResourceBudget(total = 11, drawable = 4, mipmap = 3, anim = 2, string = 3, assets = 2, newResourceProbability = 1.0))
        val types = listOf("drawable", "mipmap", "anim", "string", "assets")
        val executor = Executors.newFixedThreadPool(8)
        try {
            val jobs = (0 until 100).map { index -> Callable {
                val random = Random(index)
                repeat(20) {
                    val type = types.random(random)
                    pool.request(type, random)?.let { name ->
                        val file = resourceFile(work, type, name)
                        assertTrue(file.isFile && file.length() > 0)
                        if (type != "assets") parse(file.readText())
                    }
                }
            } }
            executor.invokeAll(jobs).forEach { it.get(20, TimeUnit.SECONDS) }
        } finally { executor.shutdownNow() }
        val stats = pool.snapshot()
        assertEquals(11, stats.generated.values.sum())
        assertTrue(stats.generated.getValue("drawable") <= 4)
        assertTrue(stats.generated.getValue("mipmap") <= 3)
        assertTrue(stats.generated.getValue("anim") <= 2)
        assertTrue(stats.generated.getValue("string") <= 3)
        assertTrue(stats.generated.getValue("assets") <= 2)
        assertEquals(2000, stats.requests.values.sum())
        assertTrue(stats.reused.values.sum() > 100)
        assertFalse("assets" in pool.symbols())
        assertEquals(11, work.walkTopDown().count { it.isFile })
        pool.symbols().forEach { (type, names) -> assertEquals(names.size, names.toSet().size); names.forEach { assertTrue(resourceFile(work, type, it).isFile) } }
    }

    @Test fun exhaustedPoolReusesMultipleExistingNamesAndEmptyPoolOmitsOptionalReferences() {
        val work = temporary.newFolder()
        val pool = JunkResourcePool(work, "reuse_", JunkResourceBudget(total = 3, drawable = 3, newResourceProbability = 1.0))
        val random = Random(42)
        val created = List(3) { assertNotNull(pool.request("drawable", random)) }.toSet()
        val reused = List(100) { assertNotNull(pool.request("drawable", random)) }.toSet()
        assertEquals(created, reused)
        assertNull(pool.request("mipmap", random))
        assertEquals(3, pool.snapshot().generated.values.sum())
        val empty = JunkResourcePool(temporary.newFolder(), "empty_", JunkResourceBudget(total = 0))
        val result = JunkLayoutComposer.compose("empty_screen", Random(2), empty, emptyList(), JunkGenerationPolicy(seed = 2))
        assertFalse(Regex("@(drawable|mipmap|string|anim)/").containsMatchIn(result.xml))
        assertTrue(result.nodes > 1)
        assertEquals(0, empty.snapshot().generated.values.sum())
    }

    @Test fun writeFailuresPropagateWithoutPublishingOrConsumingBudget() {
        val work = temporary.newFolder()
        val blocked = work.resolve("res").apply { writeText("not a directory") }
        val pool = JunkResourcePool(work, "failed_", JunkResourceBudget(total = 1, newResourceProbability = 1.0),
            reuseIdenticalContent = true)
        assertFails { pool.request("drawable", Random(1)) }
        assertEquals(0, pool.snapshot().generated.values.sum())
        assertTrue(pool.symbols().getValue("drawable").isEmpty())
        assertTrue(blocked.delete())
        assertNotNull(pool.request("drawable", Random(1)))
        assertEquals(1, pool.snapshot().generated.values.sum())
    }

    @Test fun identicalResourcesReuseThePublishedNameWithinTheirType() {
        val work = temporary.newFolder()
        val pool = JunkResourcePool(work, "content_", JunkResourceBudget(total = 3, newResourceProbability = 1.0),
            reuseIdenticalContent = true)
        val drawable = assertNotNull(pool.request("drawable", Random(42)))
        assertEquals(drawable, pool.request("drawable", Random(42)))
        val mipmap = assertNotNull(pool.request("mipmap", Random(42)))
        assertNotEquals(drawable, mipmap)
        assertEquals(resourceFile(work, "drawable", drawable).readText(), resourceFile(work, "mipmap", mipmap).readText())
        assertEquals(listOf(drawable), pool.symbols().getValue("drawable"))
        assertEquals(1, pool.snapshot().reused.getValue("drawable"))
        assertEquals(2, pool.snapshot().generated.values.sum())
    }

    @Test fun drawablePalettesLimitBackgroundsAndKeepImageReferencesCompatible() {
        val work = temporary.newFolder()
        val budget = JunkResourceBudget(total = 100, string = 0, newResourceProbability = 1.0)
        val policy = JunkGenerationPolicy(seed = 19, resources = budget)
        val pool = JunkResourcePool(work, "palette_", budget, useDrawablePalettes = true)
        val referencedTypes = mutableSetOf<Pair<String, String>>()
        val roots = mutableMapOf<String, String>()
        repeat(120) { index ->
            val layout = JunkLayoutComposer.compose("palette_$index", Random(policy.seedFor(index)), pool, emptyList(), policy)
            for (node in elements(parse(layout.xml))) {
                for ((attribute, expectedTag) in listOf("background" to "shape", "src" to "vector")) {
                    val resource = node.getAttributeNS(ANDROID, attribute)
                    if (!resource.startsWith("@drawable/") && !resource.startsWith("@mipmap/")) continue
                    val type = resource.substringAfter('@').substringBefore('/')
                    val tag = roots.getOrPut(resource) {
                        parse(resourceFile(work, type, resource.substringAfter('/')).readText()).tagName
                    }
                    assertEquals(expectedTag, tag, "$attribute: $resource")
                    referencedTypes += attribute to type
                }
            }
        }
        assertEquals(setOf("background" to "drawable", "src" to "drawable", "src" to "mipmap"), referencedTypes)
        val shapes = pool.symbols().getValue("drawable").map { name ->
            parse(resourceFile(work, "drawable", name).readText())
        }.filter { it.tagName == "shape" }
        assertTrue(shapes.size in 2..12)
        assertEquals(setOf(listOf("solid", "corners"), listOf("solid", "corners", "stroke")),
            shapes.map { element -> elements(element).drop(1).map { it.tagName } }.toSet())
        val stats = pool.snapshot()
        assertTrue(stats.reused.getValue("drawable") > stats.generated.getValue("drawable"))
    }

    @Test fun sharedVectorIconsReuseGeometryAndTintOnlyResolvedImages() {
        val tintColor = Regex("#[0-9A-F]{6}")
        val cap = 64
        for ((drawable, mipmap) in listOf(cap to cap, 0 to cap, 0 to 0)) {
            val work = temporary.newFolder()
            val budget = JunkResourceBudget(total = 100, drawable = drawable, mipmap = mipmap, string = 0,
                newResourceProbability = 1.0)
            val policy = JunkGenerationPolicy(seed = 20, resources = budget, profile = JunkGenerationProfile(0, 20))
            val pool = JunkResourcePool(work, "icons_", budget, useDrawablePalettes = true, shareVectorIcons = true)
            val images = (0 until 64).flatMap { index ->
                val result = JunkLayoutComposer.compose("icons_$index", Random(policy.seedFor(index)), pool, emptyList(), policy)
                elements(parse(result.xml)).filter { it.tagName == "ImageView" }
            }
            assertTrue(images.isNotEmpty())
            val tintedImages = images.mapNotNull { image ->
                val source = image.getAttributeNS(ANDROID, "src")
                val tint = image.getAttributeNS(ANDROID, "tint")
                if (source.isEmpty()) {
                    assertTrue(tint.isEmpty())
                    null
                } else {
                    assertTrue(tintColor.matches(tint))
                    source to tint
                }
            }.groupBy({ it.first }, { it.second })
            if (drawable == 0 && mipmap == 0) {
                assertTrue(tintedImages.isEmpty())
                assertEquals(0, pool.snapshot().generated.values.sum())
                continue
            }
            val type = if (drawable > 0) "drawable" else "mipmap"
            assertEquals(3, tintedImages.size)
            assertTrue(tintedImages.values.any { it.distinct().size > 1 })
            val paths = tintedImages.keys.map { source ->
                assertTrue(source.startsWith("@$type/"))
                val vector = parse(resourceFile(work, type, source.substringAfter('/')).readText())
                assertEquals("vector", vector.tagName)
                val path = elements(vector).last()
                assertEquals("path", path.tagName)
                path.getAttributeNS(ANDROID, "pathData")
            }
            assertEquals(3, paths.distinct().size)
            assertTrue(pool.symbols().getValue(if (type == "drawable") "mipmap" else "drawable").isEmpty())
        }
    }

    @Test fun sharedResourcePresetsReuseTwoBackgroundsAndThreeStandaloneAnimations() {
        val work = temporary.newFolder()
        val pool = JunkResourcePool(work, "preset_", JunkResourceBudget(newResourceProbability = 1.0),
            useDrawablePalettes = true, shareResourcePresets = true)
        val random = Random(21)
        fun backgrounds(use: JunkDrawableUse): Set<String> = List(64) {
            assertNotNull(pool.request("drawable", random, use))
        }.toSet()
        val surface = parse(resourceFile(work, "drawable", backgrounds(JunkDrawableUse.SURFACE).single()).readText())
        val control = parse(resourceFile(work, "drawable", backgrounds(JunkDrawableUse.CONTROL).single()).readText())
        assertEquals(listOf("shape", "solid", "corners"), elements(surface).map { it.tagName })
        assertEquals(listOf("shape", "solid", "corners", "stroke"), elements(control).map { it.tagName })

        val animations = List(64) { assertNotNull(pool.request("anim", random)) }.distinct().map {
            val root = parse(resourceFile(work, "anim", it).readText())
            assertEquals(listOf(root), elements(root))
            root.tagName to root.getAttributeNS(ANDROID, "duration")
        }
        assertEquals(3, animations.size)
        assertEquals(mapOf("alpha" to "180", "translate" to "220", "scale" to "160"), animations.toMap())
        val generated = pool.snapshot().generated
        assertEquals(2, generated.getValue("drawable"))
        assertEquals(3, generated.getValue("anim"))
    }

    @Test fun purposeSpecificLayoutsUseProfileContainersAndControlsWithinBudgets() {
        val budget = JunkResourceBudget(total = 0)
        val pool = JunkResourcePool(temporary.newFolder(), "purpose_", budget)
        val examples = listOf(
            Triple(14, "GridLayout", "ProgressBar"), Triple(62, "RelativeLayout", "TextView"),
            Triple(81, "RelativeLayout", "EditText"), Triple(88, "RelativeLayout", "SeekBar"),
            Triple(187, "ScrollView", "ImageView"), Triple(142, "ScrollView", "CheckBox"),
            Triple(241, "ScrollView", "Switch"), Triple(231, "ScrollView", "EditText"),
        )
        for ((id, rootType, requiredControl) in examples) {
            val policy = JunkGenerationPolicy(seed = 22, resources = budget, profile = JunkGenerationProfile(id, 22))
            val layouts = (0 until 48).map { index ->
                val layout = JunkLayoutComposer.compose("purpose_$index", Random(policy.seedFor(index)), pool, emptyList(), policy)
                val root = parse(layout.xml)
                val views = elements(root)
                assertEquals(rootType, root.tagName)
                assertTrue(views.any { it.tagName == requiredControl })
                assertEquals(layout.nodes, views.size)
                assertTrue(layout.nodes <= policy.maxLayoutNodes && layout.depth <= policy.maxLayoutDepth)
                if (rootType == "ScrollView") {
                    val body = (0 until root.childNodes.length).mapNotNull { root.childNodes.item(it) as? Element }.single()
                    assertEquals("LinearLayout", body.tagName)
                    assertEquals("vertical", body.getAttributeNS(ANDROID, "orientation"))
                }
                val editors = views.filter { it.tagName == "EditText" }
                if (id == 81 || id == 88) {
                    assertTrue(views.any { it.tagName == "Button" && it.getAttributeNS(ANDROID, "text") == "Apply" })
                    assertTrue(editors.all { it.getAttributeNS(ANDROID, "inputType").startsWith("number") })
                }
                if (id == 231) assertTrue(editors.all { it.getAttributeNS(ANDROID, "inputType").startsWith("text") })
                layout
            }
            assertEquals(layouts.size, layouts.map { it.fingerprint }.distinct().size)
        }
    }

    @Test fun arithmeticLayoutsSeparatePairedBoundsFromLabeledSliderSettings() {
        val budget = JunkResourceBudget(total = 0)
        val pool = JunkResourcePool(temporary.newFolder(), "adjustment_", budget)
        for (maxDepth in listOf(2, 5)) {
            val formPolicy = JunkGenerationPolicy(seed = 23, resources = budget, maxLayoutDepth = maxDepth,
                profile = JunkGenerationProfile(88, 23))
            val settingsPolicy = formPolicy.copy(profile = JunkGenerationProfile(228, 23))
            var modeGroups = 0
            repeat(40) { index ->
                val form = JunkLayoutComposer.compose("bounds_$index", Random(formPolicy.seedFor(index)), pool, emptyList(), formPolicy)
                val formViews = elements(parse(form.xml))
                val fields = formViews.filter { it.tagName == "EditText" }
                assertTrue(fields.size >= 2 && fields.size % 2 == 0)
                assertEquals(listOf("Lower bound", "Upper bound"), fields.take(2).map { it.getAttributeNS(ANDROID, "hint") })
                assertTrue(fields.all { it.getAttributeNS(ANDROID, "inputType").startsWith("number") })
                assertTrue(formViews.any { it.tagName == "Button" && it.getAttributeNS(ANDROID, "text") == "Apply" })
                assertTrue(formViews.none { it.tagName == "SeekBar" })
                assertTrue(form.depth <= maxDepth && form.nodes <= formPolicy.maxLayoutNodes)
                assertEquals(form.nodes, formViews.size)
                val groups = formViews.filter { it.tagName == "RadioGroup" }
                modeGroups += groups.size
                groups.forEach { group ->
                    assertTrue(elements(group).drop(1).map { it.tagName }.let { it.size in 2..3 && it.all { tag -> tag == "RadioButton" } })
                }

                val settings = JunkLayoutComposer.compose("setting_$index", Random(settingsPolicy.seedFor(index)), pool, emptyList(), settingsPolicy)
                val settingViews = elements(parse(settings.xml))
                val sliders = settingViews.filter { it.tagName == "SeekBar" }
                assertTrue(sliders.isNotEmpty())
                assertTrue(settingViews.any { it.tagName == "Switch" && it.getAttributeNS(ANDROID, "text") == "Enable adjustments" })
                for (slider in sliders) {
                    val label = slider.getAttributeNS(ANDROID, "contentDescription")
                    assertTrue(label.isNotEmpty())
                    assertTrue(settingViews.any {
                        it.tagName == "TextView" && it.parentNode == slider.parentNode && it.getAttributeNS(ANDROID, "text") == label
                    })
                }
                assertTrue(settings.depth <= maxDepth && settings.nodes <= settingsPolicy.maxLayoutNodes)
                assertEquals(settings.nodes, settingViews.size)
            }
            if (maxDepth == 2) assertEquals(0, modeGroups) else assertTrue(modeGroups > 0)
        }
    }

    @Test fun profiledListFitsShallowLayoutLimits() {
        val budget = JunkResourceBudget(total = 0)
        val policy = JunkGenerationPolicy(seed = 22, resources = budget, maxLayoutDepth = 2, maxLayoutNodes = 8,
            maxLayoutBytes = 4096, profile = JunkGenerationProfile(187, 22))
        val pool = JunkResourcePool(temporary.newFolder(), "shallow_", budget)
        repeat(48) { index ->
            val layout = JunkLayoutComposer.compose("shallow_$index", Random(policy.seedFor(index)), pool, emptyList(), policy)
            val root = parse(layout.xml)
            assertEquals("LinearLayout", root.tagName)
            assertTrue(elements(root).any { it.tagName == "ImageView" })
            assertTrue(layout.depth <= 2 && layout.nodes <= 8 && layout.xml.toByteArray().size <= 4096)
        }
    }

    @Test fun exhaustedDrawablePaletteOmitsAnImageWhenOnlyABackgroundExists() {
        val work = temporary.newFolder()
        val pool = JunkResourcePool(work, "palette_", JunkResourceBudget(total = 1, newResourceProbability = 1.0),
            useDrawablePalettes = true)
        val random = Random(19)
        val background = assertNotNull(pool.request("drawable", random, JunkDrawableUse.SURFACE))
        assertNull(pool.request("drawable", random, JunkDrawableUse.ICON))
        assertEquals(background, pool.request("drawable", random, JunkDrawableUse.SURFACE))
        assertEquals(listOf(background), pool.symbols().getValue("drawable"))
    }

    @Test fun composedTreesHaveBoundedDiverseStructureAndResolvableTypedReferences() {
        val work = temporary.newFolder()
        val policy = JunkGenerationPolicy(seed = 31, resources = JunkResourceBudget(total = 9, newResourceProbability = 0.4))
        val pool = JunkResourcePool(work, "tree_", policy.resources)
        val results = (0 until 120).map { index ->
            val result = JunkLayoutComposer.compose("tree_screen_$index", Random(policy.seedFor(index)), pool, listOf("com.fixture.views.PreviewView"), policy)
            val document = parse(result.xml)
            val all = elements(document)
            assertEquals(result.nodes, all.size)
            assertTrue(result.nodes <= policy.maxLayoutNodes)
            assertTrue(result.depth <= policy.maxLayoutDepth)
            assertTrue(result.xml.toByteArray().size <= policy.maxLayoutBytes)
            val ids = all.mapNotNull { it.getAttributeNS(ANDROID, "id").takeIf(String::isNotEmpty)?.substringAfter('/') }
            assertEquals(ids.size, ids.distinct().size)
            assertEquals(ids, result.ids)
            all.forEach { node ->
                if (node.tagName == "ScrollView") assertEquals(1, (0 until node.childNodes.length).count { node.childNodes.item(it) is Element })
                for (i in 0 until node.attributes.length) {
                    val attribute = node.attributes.item(i)
                    val value = attribute.nodeValue
                    when {
                        value.startsWith("@id/") -> {
                            assertTrue(value.substringAfter('/') in ids)
                            assertEquals("RelativeLayout", (node.parentNode as Element).tagName)
                            val siblings = elements(node.parentNode as Element).drop(1).map { it.getAttributeNS(ANDROID, "id").substringAfter('/') }
                            assertTrue(value.substringAfter('/') in siblings)
                        }
                        Regex("@(drawable|mipmap|string|anim)/.*").matches(value) -> {
                            val type = value.substringAfter('@').substringBefore('/')
                            assertTrue(value.substringAfter('/') in pool.symbols().getValue(type))
                            assertTrue(resourceFile(work, type, value.substringAfter('/')).isFile)
                        }
                    }
                    if (attribute.localName == "layout_weight") assertEquals("LinearLayout", (node.parentNode as Element).tagName)
                    if (attribute.localName == "layout_columnWeight") assertEquals("GridLayout", (node.parentNode as Element).tagName)
                }
            }
            result
        }
        assertEquals(setOf("simple", "medium", "complex"), results.map { it.complexity }.toSet())
        assertTrue(results.map { it.fingerprint }.distinct().size >= 115)
        assertTrue(results.map { it.nodes }.distinct().size >= 20)
        assertTrue(results.map { it.depth }.distinct().size >= 3)
        assertTrue(results.flatMap { it.types }.toSet().containsAll(listOf("LinearLayout", "RelativeLayout", "GridLayout", "FrameLayout", "ScrollView", "EditText", "com.fixture.views.PreviewView")))
        assertTrue(pool.snapshot().generated.values.sum() <= 9)
    }

    @Test fun sameSeedsReproduceBytesWhileLowByteLimitsStillProduceValidRelations() {
        val policy = JunkGenerationPolicy(seed = 100, maxLayoutBytes = 4096)
        val workOne = temporary.newFolder(); val workTwo = temporary.newFolder()
        val poolOne = JunkResourcePool(workOne, "same_", policy.resources)
        val poolTwo = JunkResourcePool(workTwo, "same_", policy.resources)
        repeat(40) { index ->
            val one = JunkLayoutComposer.compose("same_$index", Random(policy.seedFor(index)), poolOne, emptyList(), policy)
            val two = JunkLayoutComposer.compose("same_$index", Random(policy.seedFor(index)), poolTwo, emptyList(), policy)
            assertEquals(one, two)
            assertTrue(one.xml.toByteArray().size <= 4096)
            parse(one.xml)
            Regex("@id/([a-z0-9_]+)").findAll(one.xml).forEach { assertTrue(it.groupValues[1] in one.ids) }
        }
        val paths = workOne.walkTopDown().filter { it.isFile }.map { it.relativeTo(workOne).path }.toList()
        paths.forEach { assertContentEquals(workOne.resolve(it).readBytes(), workTwo.resolve(it).readBytes()) }
    }

    @Test fun allSixteenLayoutThemesHaveDisjointPalettesWordsAndSameRoleMetricsWithAccessibleContrast() {
        val hexPattern = Regex("#[0-9A-F]{6}")
        val themes = JunkLayoutTheme.allThemes()
        assertEquals(16, themes.size)
        val seenColors = mutableSetOf<String>()
        val wordSets = mutableListOf<Set<String>>()

        fun relLum(hex: String): Double {
            fun chan(offset: Int): Double {
                val s = hex.substring(offset, offset + 2).toInt(16) / 255.0
                return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * chan(1) + 0.7152 * chan(3) + 0.0722 * chan(5)
        }
        fun contrast(a: String, b: String): Double {
            val l1 = relLum(a); val l2 = relLum(b)
            return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
        }

        for (theme in themes) {
            val bgs = theme.backgrounds + listOf(theme.surfaceDrawableColor, theme.controlDrawableColor)
            val fgs = theme.foregrounds + listOf(theme.controlStrokeColor, theme.iconFillColor)
            val allColors = bgs + fgs
            assertEquals(allColors.size, allColors.distinct().size)
            for (c in allColors) {
                assertTrue(hexPattern.matches(c), "Invalid hex: $c")
                assertTrue(seenColors.add(c), "Color collision: $c")
            }
            for (bg in bgs) {
                for (fg in fgs) {
                    assertTrue(contrast(bg, fg) >= 4.5, "Low contrast $bg vs $fg in ${theme.roles}/${theme.input}")
                }
            }
            val rangeWords = theme.rangeTheme?.let {
                it.modes + listOf(it.lowLabel, it.highLabel, it.prefix, it.modeDescription, it.previewLabel)
            }.orEmpty()
            val settingsWords = theme.settingsTheme?.let {
                it.sliderLabels + it.switchLabels + listOf(it.enableAdjustmentsLabel)
            }.orEmpty()
            val words = (theme.labels + theme.qualifiers + theme.stringLabels + rangeWords + settingsWords +
                listOf(theme.actionLabel, theme.toggleOnLabel, theme.toggleOffLabel, theme.imageDescription))
                .flatMap { Regex("[A-Za-z]+").findAll(it).map { m -> m.value.lowercase() } }
                .toSet()
            for ((idx, prev) in wordSets.withIndex()) {
                assertTrue((words intersect prev).isEmpty(), "Word collision with theme $idx: ${words intersect prev}")
            }
            wordSets += words
        }

        for (group in themes.groupBy { it.roles }.values) {
            assertEquals(4, group.size)
            val dimSets = group.map { setOf("${it.widgetPaddingDp}dp", "${it.containerPaddingDp}dp", "${it.rootPaddingDp}dp", "${it.bodyTextSizeSp}sp", "${it.titleTextSizeSp}sp") }
            for (i in dimSets.indices) {
                for (j in i + 1 until dimSets.size) {
                    assertTrue((dimSets[i] intersect dimSets[j]).isEmpty(), "Dim collision in ${group.first().roles}")
                }
            }
        }
    }

    @Test fun v27RulesThemesSeparateTextAndNumericRulePagesAndPreserveV26() {
        data class Collected(
            val colors: Set<String>,
            val dims: Set<String>,
            val directTexts: Set<String>,
            val stringValues: Set<String>,
            val words: Set<String>,
        )

        var folderCounter = 0
        fun generateThemed(profileId: Int, version: Int): Collected {
            val work = temporary.newFolder("theme-${folderCounter++}-$profileId-$version")
            val budget = JunkResourceBudget(total = 32, drawable = 8, mipmap = 0, anim = 4, string = 16, assets = 0, newResourceProbability = 1.0)
            val profile = JunkGenerationProfile(profileId, version)
            val policy = JunkGenerationPolicy(seed = 2701L, resources = budget, profile = profile)
            val theme = if (version >= 27) JunkLayoutTheme.forProfile(profile) else null
            val pool = JunkResourcePool(work, "v${version}_", budget, reuseIdenticalContent = true,
                groupStringValues = true, useDrawablePalettes = true, shareVectorIcons = true,
                shareResourcePresets = true, theme = theme)
            val colors = mutableSetOf<String>()
            val dims = mutableSetOf<String>()
            val directTexts = mutableSetOf<String>()
            val words = mutableSetOf<String>()
            val dimKeys = setOf("padding", "layout_marginTop", "layout_marginStart", "layout_marginEnd", "textSize")
            val dimValue = Regex("\\d+(dp|sp)")

            repeat(32) { idx ->
                val result = JunkLayoutComposer.compose("screen_$idx", Random(policy.seedFor(idx, 4)), pool, emptyList(), policy)
                assertTrue(result.xml.toByteArray().size <= policy.maxLayoutBytes)
                assertTrue(result.nodes <= policy.maxLayoutNodes && result.depth <= policy.maxLayoutDepth)
                val doc = parse(result.xml)
                for (el in elements(doc)) {
                    if (el.tagName == "Button" || el.tagName == "EditText") {
                        assertEquals("48dp", el.getAttributeNS(ANDROID, "minHeight"))
                    }
                    for (a in 0 until el.attributes.length) {
                        val attr = el.attributes.item(a)
                        val v = attr.nodeValue
                        if ((attr.localName == "textColor" || attr.localName == "background") && v.startsWith("#")) colors += v.uppercase()
                        if (attr.localName in dimKeys && dimValue.matches(v)) dims += v
                        if (attr.localName == "text" && !v.startsWith("@")) {
                            directTexts += v
                            Regex("[A-Za-z]+").findAll(v).forEach { words += it.value.lowercase() }
                        }
                    }
                }
            }
            pool.finish()
            val stringValues = mutableSetOf<String>()
            val valuesFile = work.resolve("res/values/v${version}_pool_strings.xml")
            assertTrue(valuesFile.isFile)
            val strDoc = parse(valuesFile.readText())
            val nodes = strDoc.getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                val text = nodes.item(i).textContent
                stringValues += text
                Regex("[A-Za-z]+").findAll(text).forEach { words += it.value.lowercase() }
            }
            assertTrue(pool.snapshot().generated.values.sum() <= budget.total)
            return Collected(colors, dims, directTexts, stringValues, words)
        }

        val textRules = generateThemed(125, 27)   // RULES / TEXT
        val numericRules = generateThemed(109, 27) // RULES / WIDE
        assertTrue((textRules.colors intersect numericRules.colors).isEmpty())
        assertTrue((textRules.dims intersect numericRules.dims).isEmpty())
        assertTrue((textRules.directTexts intersect numericRules.directTexts).isEmpty())
        assertTrue((textRules.words intersect numericRules.words).isEmpty())
        assertTrue(textRules.words.containsAll(listOf("character", "length", "pattern", "match")))
        assertTrue(numericRules.words.containsAll(listOf("lower", "upper", "limit", "step", "unit")))

        // V26 layouts and strings continue to share the legacy palette and copy across profiles.
        val v26One = generateThemed(125, 26)
        val v26Two = generateThemed(109, 26)
        assertTrue(v26One.colors.isNotEmpty() && v26One.colors == v26Two.colors)
        assertTrue((v26One.words intersect v26Two.words).size >= 6)
        assertEquals(v26One, generateThemed(125, 26))
    }

    @Test fun allSixtyFourV29LayoutThemesHaveDisjointPalettesWordsAndMetricsWithAccessibleContrast() {
        val hexPattern = Regex("#[0-9A-F]{6}")
        val themes = JunkLayoutTheme.allExpandedThemes()
        assertEquals(64, themes.size)
        val seenColors = mutableSetOf<String>()
        val wordSets = mutableListOf<Set<String>>()

        fun relLum(hex: String): Double {
            fun chan(offset: Int): Double {
                val s = hex.substring(offset, offset + 2).toInt(16) / 255.0
                return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * chan(1) + 0.7152 * chan(3) + 0.0722 * chan(5)
        }
        fun contrast(a: String, b: String): Double {
            val l1 = relLum(a); val l2 = relLum(b)
            return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
        }

        for (theme in themes) {
            val bgs = theme.backgrounds + listOf(theme.surfaceDrawableColor, theme.controlDrawableColor)
            val fgs = theme.foregrounds + listOf(theme.controlStrokeColor, theme.iconFillColor)
            val allColors = bgs + fgs
            assertEquals(allColors.size, allColors.distinct().size)
            for (c in allColors) {
                assertTrue(hexPattern.matches(c), "Invalid hex: $c")
                assertTrue(seenColors.add(c), "Color collision: $c")
            }
            for (bg in bgs) {
                for (fg in fgs) {
                    assertTrue(contrast(bg, fg) >= 4.5, "Low contrast $bg vs $fg in ${theme.roles}/${theme.input}")
                }
            }
            val rangeWords = theme.rangeTheme?.let {
                it.modes + listOf(it.lowLabel, it.highLabel, it.prefix, it.modeDescription, it.previewLabel)
            }.orEmpty()
            val settingsWords = theme.settingsTheme?.let {
                it.sliderLabels + it.switchLabels + listOf(it.enableAdjustmentsLabel)
            }.orEmpty()
            val words = (theme.labels + theme.qualifiers + theme.stringLabels + rangeWords + settingsWords +
                listOf(theme.actionLabel, theme.toggleOnLabel, theme.toggleOffLabel, theme.imageDescription))
                .flatMap { Regex("[A-Za-z]+").findAll(it).map { m -> m.value.lowercase() } }
                .toSet()
            assertEquals(13, words.size, "Unexpected word count in ${theme.roles}/${theme.input}: $words")
            assertTrue(words.all { it.length >= 3 })
            for ((idx, prev) in wordSets.withIndex()) {
                assertTrue((words intersect prev).isEmpty(), "Word collision with expanded theme $idx: ${words intersect prev}")
            }
            wordSets += words
        }
        assertEquals(640, seenColors.size)

        // Check dimension disjointness within both (Roles, Input, *) and (Roles, *, Program) across all 64 keys.
        fun dimsOf(role: JunkGenerationProfile.Roles, input: JunkGenerationProfile.Input, program: JunkGenerationProfile.Program): Set<String> {
            val t = JunkLayoutTheme.forProfile(JunkGenerationProfile((role.ordinal * 4 + input.ordinal) * 16 + program.ordinal, 29))
            return setOf("${t.widgetPaddingDp}dp", "${t.containerPaddingDp}dp", "${t.rootPaddingDp}dp", "${t.bodyTextSizeSp}sp", "${t.titleTextSizeSp}sp")
        }
        for (role in JunkGenerationProfile.Roles.entries) {
            for (input in JunkGenerationProfile.Input.entries) {
                val group = JunkGenerationProfile.Program.entries.map { dimsOf(role, input, it) }
                for (i in group.indices) for (j in i + 1 until group.size) {
                    assertTrue((group[i] intersect group[j]).isEmpty(), "Dim collision in ($role, $input, *)")
                }
            }
            for (program in JunkGenerationProfile.Program.entries) {
                val group = JunkGenerationProfile.Input.entries.map { dimsOf(role, it, program) }
                for (i in group.indices) for (j in i + 1 until group.size) {
                    assertTrue((group[i] intersect group[j]).isEmpty(), "Dim collision in ($role, *, $program)")
                }
            }
        }

        // Profiles 120 and 121 share (RULES, TEXT) in V28, and are fully disjoint in V29.
        val v28A = JunkLayoutTheme.forProfile(JunkGenerationProfile(120, 28))
        val v28B = JunkLayoutTheme.forProfile(JunkGenerationProfile(121, 28))
        assertEquals(v28A, v28B)
        val v29A = JunkLayoutTheme.forProfile(JunkGenerationProfile(120, 29))
        val v29B = JunkLayoutTheme.forProfile(JunkGenerationProfile(121, 29))
        assertNotEquals(v29A.backgrounds, v29B.backgrounds)
        assertTrue((v29A.labels intersect v29B.labels).isEmpty())
    }

    @Test fun v31DifferentiatesResourceTypesAndPreservesXmlValidity() {
        val observedTypes = mutableMapOf<Pair<JunkGenerationProfile.Calls, JunkGenerationProfile.Program>, Set<String>>()
        for (calls in JunkGenerationProfile.Calls.entries) {
            for (program in JunkGenerationProfile.Program.entries.take(2)) {
                val id = calls.ordinal * 4 + program.ordinal
                val profile = JunkGenerationProfile(id, 31)
                val work = temporary.newFolder("v31-res-${calls.name}-${program.name}")
                val out = temporary.newFolder("v31-out-${calls.name}-${program.name}")
                val policy = JunkGenerationPolicy(
                    seed = 3100L + id,
                    resources = JunkResourceBudget(newResourceProbability = 1.0),
                    minAssociatedClasses = 1,
                    maxAssociatedClasses = 1,
                    minMethodsPerClass = 8,
                    maxMethodsPerClass = 12,
                    enableFragments = false,
                    profile = profile,
                )
                val aar = AndroidJunkGenerator(work.path, out.path, "com.fixture.res$id", 6, 1, "r31_", policy).startGenerate()
                java.util.zip.ZipFile(aar).use { zip ->
                    val valuesEntries = zip.entries().asSequence().filter { it.name.startsWith("res/values/") }.toList()
                    assertEquals(1, valuesEntries.size, "Expected single grouped values XML for $calls/$program")
                    val xmlText = zip.getInputStream(valuesEntries.single()).bufferedReader().use { it.readText() }
                    parse(xmlText)
                    val rTypes = zip.getInputStream(zip.getEntry("R.txt")).bufferedReader().useLines { lines ->
                        lines.mapNotNull { it.split(' ').getOrNull(1) }.toSet()
                    }
                    observedTypes[calls to program] = rTypes
                }
            }
        }
        val extraObserved = observedTypes.values.flatten().toSet()
        assertTrue(setOf("integer", "bool", "fraction", "dimen", "array", "color").all { it in extraObserved }, "Missing types: $extraObserved")

        // Zero resource budget still emits zero values XML files.
        val zeroWork = temporary.newFolder("v31-zero-work")
        val zeroOut = temporary.newFolder("v31-zero-out")
        val zeroPolicy = JunkGenerationPolicy(
            seed = 3199L,
            resources = JunkResourceBudget(total = 0),
            enableFragments = false,
            profile = JunkGenerationProfile(JunkGenerationProfile.Calls.TREE.ordinal * 4, 31),
        )
        val zeroAar = AndroidJunkGenerator(zeroWork.path, zeroOut.path, "com.fixture.zero31", 4, 1, "z31_", zeroPolicy).startGenerate()
        java.util.zip.ZipFile(zeroAar).use { zip ->
            assertTrue(zip.entries().asSequence().none { it.name.startsWith("res/values/") })
        }
    }

    @Test fun v32DifferentiatesResourceMixAndPreservesXmlValidity() {
        val observedTypes = mutableSetOf<String>()
        for (role in JunkGenerationProfile.Roles.entries.take(2)) {
            for (calls in JunkGenerationProfile.Calls.entries) {
                for (program in JunkGenerationProfile.Program.entries.take(2)) {
                    val id = role.ordinal * 64 + calls.ordinal * 4 + program.ordinal
                    val profile = JunkGenerationProfile(id, 32)
                    val work = temporary.newFolder("v32-res-$id")
                    val out = temporary.newFolder("v32-out-$id")
                    val policy = JunkGenerationPolicy(
                        seed = 3200L + id,
                        resources = JunkResourceBudget(newResourceProbability = 1.0),
                        minAssociatedClasses = 1,
                        maxAssociatedClasses = 1,
                        minMethodsPerClass = 8,
                        maxMethodsPerClass = 12,
                        enableFragments = false,
                        profile = profile,
                    )
                    val aar = AndroidJunkGenerator(work.path, out.path, "com.fixture.res32_$id", 6, 1, "r32_", policy).startGenerate()
                    java.util.zip.ZipFile(aar).use { zip ->
                        val valuesEntries = zip.entries().asSequence().filter { it.name.startsWith("res/values/") }.toList()
                        assertEquals(1, valuesEntries.size, "Expected single grouped values XML for V32 profile $id")
                        val xmlText = zip.getInputStream(valuesEntries.single()).bufferedReader().use { it.readText() }
                        parse(xmlText)
                        zip.getInputStream(zip.getEntry("R.txt")).bufferedReader().useLines { lines ->
                            lines.mapNotNull { it.split(' ').getOrNull(1) }.forEach { observedTypes += it }
                        }
                    }
                }
            }
        }
        val expectedMix = setOf("integer", "bool", "fraction", "dimen", "array", "color", "plurals", "style")
        assertTrue(expectedMix.all { it in observedTypes }, "Missing V32 R.txt types: ${expectedMix - observedTypes} (got $observedTypes)")

        val zeroWork = temporary.newFolder("v32-zero-work")
        val zeroOut = temporary.newFolder("v32-zero-out")
        val zeroPolicy = JunkGenerationPolicy(
            seed = 3299L,
            resources = JunkResourceBudget(total = 0),
            enableFragments = false,
            profile = JunkGenerationProfile(JunkGenerationProfile.Calls.TREE.ordinal * 4, 32),
        )
        val zeroAar = AndroidJunkGenerator(zeroWork.path, zeroOut.path, "com.fixture.zero32", 4, 1, "z32_", zeroPolicy).startGenerate()
        java.util.zip.ZipFile(zeroAar).use { zip ->
            assertTrue(zip.entries().asSequence().none { it.name.startsWith("res/values/") })
        }
    }

    private fun parse(xml: String): Element = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(xml.byteInputStream()).documentElement

    private fun elements(root: Element): List<Element> = buildList {
        add(root)
        for (i in 0 until root.childNodes.length) (root.childNodes.item(i) as? Element)?.let { addAll(elements(it)) }
    }

    private fun resourceFile(work: File, type: String, name: String): File = when (type) {
        "string" -> work.resolve("res/values/$name.xml")
        "assets" -> work.resolve("assets/$name.json")
        else -> work.resolve("res/$type/$name.xml")
    }

    companion object { private const val ANDROID = "http://schemas.android.com/apk/res/android" }
}
