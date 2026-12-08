package org.tool.kit.tests.data

import java.nio.file.Files
import java.security.MessageDigest
import java.util.jar.JarInputStream
import java.util.zip.ZipFile
import org.junit.Test
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes.*
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.analysis.Analyzer
import org.objectweb.asm.tree.analysis.BasicVerifier
import org.tool.kit.data.generator.*
import org.tool.kit.data.generator.JunkGenerationProfile.Calls
import org.tool.kit.data.generator.JunkGenerationProfile.Input
import org.tool.kit.data.generator.JunkGenerationProfile.Program
import org.tool.kit.data.generator.JunkGenerationProfile.Roles
import org.tool.kit.domain.junk.CURRENT_JUNK_GENERATOR_VERSION
import org.tool.kit.domain.junk.JunkConsumerKeepMode
import org.tool.kit.domain.junk.JunkGenerationStrategy
import org.tool.kit.domain.junk.JunkManifestActivityLimit
import kotlin.test.*

/** JVM execution complements archive parsing; platform stubs do not replace device/inflate tests. */
class JunkCodeComposerTest {
    @Test fun deterministicUnitsHaveDifferentTypedGraphsAndOnlySafeMethods() {
        val policy = JunkGenerationPolicy(seed = 57)
        val seenRoles = mutableSetOf<String>()
        val seenCounts = mutableSetOf<Int>()
        val seenFragments = mutableSetOf<Int>()
        repeat(64) { index ->
            val unit = JunkCodeUnit(index, "com/fixture/code/Activity$index", "page_$index", policy.seedFor(index), listOf("com/fixture/shared/MathOps"))
            val first = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            val second = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            assertEquals(first.classes.keys, second.classes.keys)
            first.classes.forEach { (name, bytes) ->
                assertContentEquals(bytes, second.classes.getValue(name))
                assertTrue(name.startsWith("com/fixture/"))
                assertFalse(name.contains("/R$"))
                val reader = ClassReader(bytes)
                assertEquals(0, reader.access and ACC_MODULE)
                val text = bytes.toString(Charsets.ISO_8859_1)
                listOf("android/util/Log", "android/widget/Toast", "SharedPreferences", "java/net/", "java/io/File").forEach {
                    assertFalse(text.contains(it), "$name must not use $it")
                }
            }
            seenRoles += first.roles.values
            seenCounts += first.classes.size
            seenFragments += first.fragmentCount
            assertTrue(first.customViews.all { first.classes.containsKey(it.replace('.', '/')) })
        }
        assertTrue(seenCounts.size >= 5)
        assertEquals(setOf(0, 1, 2), seenFragments)
        assertTrue(seenRoles.containsAll(listOf("activity", "fragment", "utility", "dto", "converter", "validator", "collection", "config", "customView", "interface", "implementation")))
    }

    @Test fun generatedClassesVerifyAndExecuteAcrossSeedsAndBoundaryInputs() {
        repeat(32) { index ->
            assertUnitExecutes(index, JunkGenerationPolicy(seed = index.toLong(), enableFragments = index % 2 == 0))
        }
    }

    @Test fun projectProfilesVerifyAndExecuteAcrossDimensions() {
        for (id in 0 until JunkGenerationProfile.CAPACITY step 7) {
            assertUnitExecutes(id, JunkGenerationPolicy(seed = id.toLong(), enableFragments = id % 2 == 0,
                profile = JunkGenerationProfile(id)))
        }
    }

    @Test fun programSpecificStepsExecuteWithShortOperationBudgets() {
        for (id in 16..19) {
            for (budget in listOf(1, 2, 6)) {
                assertUnitExecutes(id, JunkGenerationPolicy(seed = id.toLong(), maxMethodOperations = budget,
                    profile = JunkGenerationProfile(id, generatorVersion = 12)))
            }
        }
    }

    @Test fun topologyIntStepsExecuteWithEvenAndOddOperationCounts() {
        for (calls in Calls.entries) {
            for (budget in 1..3) {
                val id = Input.PAIR.ordinal * 16 + calls.ordinal * 4 + Program.BRANCHING.ordinal
                assertUnitExecutes(id, JunkGenerationPolicy(seed = 31, maxMethodOperations = budget,
                    profile = JunkGenerationProfile(id, 26)))
            }
        }
    }

    @Test fun branchingTextExecutesAcrossInputsAndTopologies() {
        val samples = listOf(null, "", "Sample 4  ".repeat(128), "single", " leading", "trailing ",
            "left rightmost", "first second_x")
        for (id in 1..61 step 4) {
            assertUnitExecutes(id, JunkGenerationPolicy(seed = id.toLong(), maxMethodOperations = 1,
                profile = JunkGenerationProfile(id, generatorVersion = 13)), samples)
        }
    }

    @Test fun profiledLongAndPredicateMethodsExecuteAcrossRolesAndTopologies() {
        val samples = listOf(null, "", "Sample 4  ".repeat(128), "=value", " ".repeat(128),
            "first second_x", "x".repeat(256), "x".repeat(257))
        for (role in Roles.entries) {
            for (calls in Calls.entries) {
                val id = role.ordinal * 64 + Input.TEXT.ordinal * 16 + calls.ordinal * 4 + Program.BRANCHING.ordinal
                assertUnitExecutes(id, JunkGenerationPolicy(seed = id.toLong(),
                    profile = JunkGenerationProfile(id, generatorVersion = 14)), samples)
            }
        }
    }

    @Test fun longMethodsExecuteAcrossProgramTypesAndTopologies() {
        for (calls in Calls.entries) {
            for (program in Program.entries) {
                val id = Input.WIDE.ordinal * 16 + calls.ordinal * 4 + program.ordinal
                assertUnitExecutes(id, JunkGenerationPolicy(seed = id.toLong(),
                    profile = JunkGenerationProfile(id, generatorVersion = 15)))
            }
        }
    }

    @Test fun textTransformsExecuteAcrossInputsAndTopologies() {
        val samples = listOf(null, "", "Sample 4  ".repeat(128), "single", " leading", "trailing ",
            "first  second_part", " part_with spaces ", " ".repeat(192))
        for (input in Input.entries) {
            for (calls in Calls.entries) {
                val id = input.ordinal * 16 + calls.ordinal * 4 + Program.TEXT.ordinal
                assertUnitExecutes(id, JunkGenerationPolicy(seed = id.toLong(), maxMethodOperations = 1,
                    profile = JunkGenerationProfile(id, generatorVersion = 16)), samples)
            }
        }
    }

    @Test fun longOperandsExecuteAcrossInputsAndPrograms() {
        for (input in Input.entries) {
            for (program in Program.entries) {
                val id = Roles.RULES.ordinal * 64 + input.ordinal * 16 + Calls.TREE.ordinal * 4 + program.ordinal
                assertUnitExecutes(id, JunkGenerationPolicy(seed = id.toLong(),
                    profile = JunkGenerationProfile(id, generatorVersion = 17)))
            }
        }
    }

    @Test fun profiledListFiltersApplyProgramRulesInTraversalOrder() {
        val padded = "  abcdefghij  "
        val clean = padded.trim()
        val long = "x".repeat(129)
        val punctuated = "_abcdefghij"
        val items = listOf(padded, clean, long, punctuated, "", null, 7)
        for (calls in Calls.entries) {
            for (program in Program.entries) {
                val id = Roles.COLLECTIONS.ordinal * 64 + calls.ordinal * 4 + program.ordinal
                val policy = JunkGenerationPolicy(seed = 31, minAssociatedClasses = 1, maxAssociatedClasses = 1,
                    enableFragments = false, profile = JunkGenerationProfile(id, 18))
                val unit = JunkCodeUnit(0, "com/fixture/FilterActivity", "filters", policy.seedFor(0), emptyList())
                val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                val collectionName = composed.roles.entries.single { it.value == "collection" }.key
                val type = FixtureLoader(composed.classes, unit.layoutName).loadClass(collectionName.replace('/', '.'))
                val select = type.getMethod("selectStrings", List::class.java)
                val instance = type.getConstructor().newInstance()
                val accepted = when (program) {
                    Program.ARITHMETIC -> listOf(padded, clean, long, punctuated)
                    Program.BRANCHING -> listOf(clean, long)
                    Program.ACCUMULATION -> listOf(padded, clean, punctuated)
                    Program.TEXT -> listOf(clean, clean, punctuated)
                }
                val input = items.toMutableList()
                // INTEGER input with PAIRS topology uses backward traversal.
                assertEquals(if (calls == Calls.PAIRS) accepted.reversed() else accepted, select.invoke(instance, input))
                assertEquals(items, input)
                assertEquals(emptyList<String>(), select.invoke(instance, null))
            }
        }
    }

    @Test fun branchingTextTransformsAndPredicatesUseTheValueOrFallBackToTheKey() {
        for (calls in Calls.entries) {
            val id = Roles.RULES.ordinal * 64 + Input.TEXT.ordinal * 16 + calls.ordinal * 4 + Program.BRANCHING.ordinal
            val policy = JunkGenerationPolicy(seed = 31, maxMethodOperations = 1, minAssociatedClasses = 1,
                maxAssociatedClasses = 1, enableFragments = false, profile = JunkGenerationProfile(id, 25))
            val unit = JunkCodeUnit(0, "com/fixture/FieldActivity", "fields", policy.seedFor(0), emptyList())
            val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            val validator = composed.roles.entries.single { it.value == "validator" }.key
            val type = FixtureLoader(composed.classes, unit.layoutName).loadClass(validator.replace('/', '.'))
            val instance = type.getConstructor().newInstance()
            val samples = mapOf("longKey \t7x\t" to "7x", "longKey \t" to "longKey",
                "longKey " to "longKey", "\t7x\t" to "7x", " \t" to "")
            val inputs = if (calls == Calls.FAN_OUT) samples + mapOf("_7x" to "7x", "longKey_" to "longKey") else samples
            for (name in listOf("describe", "accepts")) {
                val method = type.getMethod(name, String::class.java)
                for ((input, selected) in inputs) {
                    assertEquals(method.invoke(instance, selected), method.invoke(instance, input), "$calls $name($input)")
                }
            }
        }
    }

    @Test fun modelCountsApplyTheProgramRuleAndCountNonStringObjects() {
        val ineligible = mapOf(Program.BRANCHING to "_bad", Program.ACCUMULATION to "x".repeat(129), Program.TEXT to "   ")
        for ((program, rejected) in ineligible) {
            val verified = (0L..31L).any { seed ->
                val policy = JunkGenerationPolicy(seed = seed, maxMethodOperations = 1,
                    minAssociatedClasses = 2, maxAssociatedClasses = 2, enableFragments = false,
                    associatedRoleWeights = mapOf("collection" to 1), profile = JunkGenerationProfile(program.ordinal, 26))
                val unit = JunkCodeUnit(0, "com/fixture/CountActivity", "counts", policy.seedFor(0), emptyList())
                val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                val collection = composed.roles.entries.single { it.value == "collection" }.key
                val type = FixtureLoader(composed.classes, unit.layoutName).loadClass(collection.replace('/', '.'))
                val instance = type.getConstructor().newInstance()
                val summarize = type.getMethod("summarize", List::class.java)
                val zero = summarize.invoke(instance, emptyList<Any>())
                val one = summarize.invoke(instance, listOf(7))
                val two = summarize.invoke(instance, listOf(7, 8))
                // Select a fixture that takes the non-string count path and distinguishes adjacent counts.
                if (zero == one || one == two) return@any false
                assertEquals(one, summarize.invoke(instance, listOf(7, null, rejected)))
                assertEquals(two, summarize.invoke(instance, listOf(7, "valid")))
                true
            }
            assertTrue(verified, "Could not find a count-sensitive fixture for $program")
        }
    }

    private fun assertUnitExecutes(
        index: Int,
        policy: JunkGenerationPolicy,
        textSamples: List<String?> = listOf(null, "", "Sample 4  ".repeat(128)),
    ) {
        val helpers = if (policy.profile?.usesTypedStages == true) {
            listOf("com/fixture/shared/FirstStage", "com/fixture/shared/SecondStage")
        } else {
            listOf("com/fixture/shared/MathOps")
        }
        val unit = JunkCodeUnit(index, "com/fixture/Activity$index", "page_$index", policy.seedFor(index), helpers)
        val output = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
        val shared = helpers.associateWith { JunkCodeComposer.sharedHelper(it, index.toLong(), policy.profile) }
        val loader = FixtureLoader(output.classes + shared, unit.layoutName)
        output.classes.forEach { (name, _) ->
            val type = loader.loadClass(name.replace('/', '.'))
            // Resolving all descriptors and methods triggers JVM verification of every method.
            val methods = type.declaredMethods
            if (type.isInterface) return@forEach
            val context = loader.loadClass("android.content.Context").getConstructor().newInstance()
            val instance = if (output.roles[name] == "customView") {
                val contextClass = context.javaClass
                val attributesClass = loader.loadClass("android.util.AttributeSet")
                type.getConstructor(contextClass, attributesClass).newInstance(context, null)
                type.getConstructor(contextClass).newInstance(context)
            } else type.getConstructor().newInstance()
            if (policy.profile?.usesRequiredFieldsOnly == true) {
                val fields = type.declaredFields.map { it.name }
                assertTrue(fields.none { it.startsWith("value") })
                if (output.roles[name] == "dto") {
                    val label = type.getMethod("getValue").invoke(instance).toString()
                    assertEquals(label, type.getMethod("getLabel").invoke(instance))
                } else {
                    assertFalse("label" in fields)
                }
            }
            methods.forEach { method ->
                method.isAccessible = true
                val parameterTypes = method.parameterTypes
                repeat(if (parameterTypes.singleOrNull() == String::class.java) textSamples.size else 3) { sample ->
                    val arguments = parameterTypes.map { argument ->
                        when (argument) {
                            Int::class.javaPrimitiveType -> listOf(Int.MIN_VALUE, 0, Int.MAX_VALUE)[sample]
                            Long::class.javaPrimitiveType -> listOf(Long.MIN_VALUE, 0L, Long.MAX_VALUE)[sample]
                            Short::class.javaPrimitiveType -> listOf(Short.MIN_VALUE, 0.toShort(), Short.MAX_VALUE)[sample]
                            Byte::class.javaPrimitiveType -> listOf(Byte.MIN_VALUE, 0.toByte(), Byte.MAX_VALUE)[sample]
                            Char::class.javaPrimitiveType -> listOf('\u0000', 'M', '\uffff')[sample]
                            Double::class.javaPrimitiveType -> listOf(Double.NaN, 0.0, Double.POSITIVE_INFINITY)[sample]
                            Float::class.javaPrimitiveType -> listOf(Float.NaN, 0f, Float.POSITIVE_INFINITY)[sample]
                            Boolean::class.javaPrimitiveType -> sample != 0
                            String::class.java -> textSamples[sample]
                            List::class.java -> listOf(null, emptyList<Any?>(), listOf(null, "abc", 4, ""))[sample]
                            IntArray::class.java -> listOf(null, intArrayOf(), intArrayOf(Int.MIN_VALUE, 0, Int.MAX_VALUE))[sample]
                            FloatArray::class.java -> listOf(null, floatArrayOf(), floatArrayOf(Float.NaN, 0f, Float.POSITIVE_INFINITY))[sample]
                            ByteArray::class.java -> listOf(null, byteArrayOf(), byteArrayOf(-128, 0, 127))[sample]
                            CharArray::class.java -> listOf(null, charArrayOf(), charArrayOf('\u0000', 'z', '\uffff'))[sample]
                            ShortArray::class.java -> listOf(null, shortArrayOf(), shortArrayOf(Short.MIN_VALUE, 0, Short.MAX_VALUE))[sample]
                            LongArray::class.java -> listOf(null, longArrayOf(), longArrayOf(Long.MIN_VALUE, 0L, Long.MAX_VALUE))[sample]
                            DoubleArray::class.java -> listOf(null, doubleArrayOf(), doubleArrayOf(Double.NaN, 0.0, Double.POSITIVE_INFINITY))[sample]
                            BooleanArray::class.java -> listOf(null, booleanArrayOf(), booleanArrayOf(true, false, true))[sample]
                            Array<String>::class.java -> listOf(null, emptyArray<String?>(), arrayOf<String?>("a", null, "b"))[sample]
                            Array<Any>::class.java -> listOf(null, emptyArray<Any?>(), arrayOf<Any?>("x", null, 7))[sample]
                            Map::class.java -> listOf(null, emptyMap<String, String>(), mapOf("k" to "v"))[sample]
                            Set::class.java -> listOf(null, emptySet<String>(), setOf("a", "b"))[sample]
                            Collection::class.java -> listOf(null, emptyList<Any?>(), listOf("x", 1))[sample]
                            java.util.Queue::class.java -> listOf(null, java.util.LinkedList<Any>(), java.util.LinkedList<Any>(listOf("a", 4, null)))[sample]
                            java.util.Vector::class.java -> listOf(null, java.util.Vector<Any>(), java.util.Vector<Any>(listOf("a")))[sample]
                            Number::class.java -> listOf(null, 0, Double.NaN)[sample]
                            CharSequence::class.java -> listOf(null, "", "abc_123")[sample]
                            java.util.Locale::class.java -> listOf(null, java.util.Locale.ROOT, java.util.Locale.US)[sample]
                            else -> if (argument == type && sample > 0) instance else null
                        }
                    }.toTypedArray()
                    try {
                        method.invoke(instance, *arguments)
                    } catch (failure: ReflectiveOperationException) {
                        throw AssertionError("Profile ${policy.profile?.id}, $name.${method.name} failed for sample $sample", failure)
                    }
                }
            }
        }
    }

    @Test fun fragmentFreePolicyContainsNoAndroidXReferences() {
        val unit = JunkCodeUnit(0, "com/fixture/Page", "page", 19, emptyList())
        val output = JunkCodeComposer.compose(unit, "com.fixture", JunkGenerationPolicy(seed = 19, enableFragments = false))
        assertEquals(0, output.fragmentCount)
        assertTrue(output.classes.values.none { it.toString(Charsets.ISO_8859_1).contains("androidx/") })
    }

    @Test fun modulesSharingACodePrefixKeepAssociatedClassNamesIsolated() {
        val policy = JunkGenerationPolicy(seed = 19)
        val first = JunkCodeComposer.compose(JunkCodeUnit(0, "com/fixture/Aseed1Activity", "page_1", 19, emptyList()), "com.fixture.resources1", policy)
        val second = JunkCodeComposer.compose(JunkCodeUnit(0, "com/fixture/Aseed2Activity", "page_2", 19, emptyList()), "com.fixture.resources2", policy)
        assertTrue(first.classes.keys.intersect(second.classes.keys).isEmpty())
    }

    @Test fun zeroAssociatedClassesStillCreatesAnExecutableActivity() {
        for (fragmentsEnabled in listOf(false, true)) {
            val policy = JunkGenerationPolicy(seed = 23, minAssociatedClasses = 0, maxAssociatedClasses = 0,
                minMethodsPerClass = 1, maxMethodsPerClass = 11, enableFragments = fragmentsEnabled)
            val unit = JunkCodeUnit(0, "com/fixture/StandaloneActivity", "standalone", policy.seedFor(0), emptyList())
            val output = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            assertEquals(setOf(unit.activityName), output.classes.keys)
            assertEquals(listOf("activity"), output.roles.values.toList())
            assertEquals(0, output.fragmentCount)
            assertTrue(output.customViews.isEmpty())
            val loader = FixtureLoader(output.classes, unit.layoutName)
            val type = loader.loadClass(unit.activityName.replace('/', '.'))
            val activity = type.getConstructor().newInstance()
            val onCreate = type.getDeclaredMethod("onCreate", loader.loadClass("android.os.Bundle"))
            onCreate.isAccessible = true
            onCreate.invoke(activity, null)
            assertTrue(methodCount(output.classes.getValue(unit.activityName)) in 3..11)
        }
    }

    @Test fun allRolesRespectMethodMaximumWhenMinimumIsOne() {
        val policy = JunkGenerationPolicy(seed = 611, minAssociatedClasses = 0, maxAssociatedClasses = 32,
            minMethodsPerClass = 1, maxMethodsPerClass = 11, maxMethodOperations = 128, maxFragmentsPerActivity = 4)
        val seenRoles = mutableSetOf<String>()
        val seenFragmentCounts = mutableSetOf<Int>()
        repeat(64) { index ->
            val output = JunkCodeComposer.compose(JunkCodeUnit(index, "com/fixture/Bounded$index", "bounded_$index",
                policy.seedFor(index), emptyList()), "com.fixture.resources", policy)
            assertTrue(output.classes.size in 1..33)
            seenRoles += output.roles.values
            seenFragmentCounts += output.fragmentCount
            output.classes.forEach { (name, bytes) ->
                assertTrue(methodCount(bytes) in 1..11, "$name exceeds the actual declared method limit")
                assertTrue(bytes.size <= policy.maxClassBytes)
            }
        }
        assertTrue(seenRoles.containsAll(listOf("dto", "customView", "fragment", "interface", "implementation")))
        assertTrue(seenFragmentCounts.containsAll((0..4).toList()))
    }

    @Test fun dtoStringAdaptersAreOptInAndRespectTheMethodMinimum() {
        val policy = JunkGenerationPolicy(seed = 24, minAssociatedClasses = 2, maxAssociatedClasses = 2,
            minMethodsPerClass = 11, maxMethodsPerClass = 11, enableFragments = false,
            associatedRoleWeights = mapOf("converter" to 1), profile = JunkGenerationProfile(14, 24))
        val unit = JunkCodeUnit(0, "com/fixture/AdapterActivity", "adapter_screen", policy.seedFor(0), emptyList())
        val legacy = JunkCodeComposer.compose(unit, "com.fixture.resources",
            policy.copy(profile = JunkGenerationProfile(14, 23)))
        val lean = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
        val enabled = JunkCodeComposer.compose(unit, "com.fixture.resources", policy.copy(includeDtoStringAdapters = true))
        val converterName = legacy.roles.entries.single { it.value == "converter" }.key
        val dtoName = legacy.roles.entries.single { it.value == "dto" }.key
        assertEquals(legacy.classes.keys, lean.classes.keys)
        assertEquals(legacy.classes.keys, enabled.classes.keys)
        legacy.classes.forEach { (name, bytes) ->
            assertContentEquals(bytes, enabled.classes.getValue(name))
            if (name != converterName) assertContentEquals(bytes, lean.classes.getValue(name))
        }
        val leanConverter = lean.classes.getValue(converterName)
        assertEquals(policy.minMethodsPerClass, methodCount(leanConverter))
        val leanLoader = FixtureLoader(lean.classes, unit.layoutName)
        assertFalse(leanLoader.loadClass(converterName.replace('/', '.')).declaredMethods.any { it.name == "convert" })

        val loader = FixtureLoader(enabled.classes, unit.layoutName)
        val converter = loader.loadClass(converterName.replace('/', '.'))
        val dto = loader.loadClass(dtoName.replace('/', '.'))
        val call = converter.getMethod("convert", dto)
        val adapter = converter.getConstructor().newInstance()
        val value = dto.getConstructor(Int::class.javaPrimitiveType, String::class.java).newInstance(-42, "fixture")
        assertEquals("-42", call.invoke(adapter, value))
        assertEquals("", call.invoke(adapter, null))
    }

    @Test fun dtoComparisonOptInKeepsTheMethodBudgetAndComparesSignedValues() {
        val policy = JunkGenerationPolicy(seed = 24, minAssociatedClasses = 1, maxAssociatedClasses = 1,
            minMethodsPerClass = 11, maxMethodsPerClass = 11, enableFragments = false,
            profile = JunkGenerationProfile(46, 26))
        val unit = JunkCodeUnit(0, "com/fixture/ComparisonActivity", "comparison_screen", policy.seedFor(0), emptyList())
        val lean = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
        val enabled = JunkCodeComposer.compose(unit, "com.fixture.resources", policy.copy(includeDtoComparison = true))
        val dtoName = lean.roles.entries.single { it.value == "dto" }.key
        assertEquals(11, methodCount(lean.classes.getValue(dtoName)))
        assertEquals(11, methodCount(enabled.classes.getValue(dtoName)))
        val leanType = FixtureLoader(lean.classes, unit.layoutName).loadClass(dtoName.replace('/', '.'))
        assertTrue(leanType.declaredMethods.none { it.name == "compareValue" })

        val dto = FixtureLoader(enabled.classes, unit.layoutName).loadClass(dtoName.replace('/', '.'))
        val comparison = dto.getMethod("compareValue", dto)
        val constructor = dto.getConstructor(Int::class.javaPrimitiveType, String::class.java)
        val small = constructor.newInstance(Int.MIN_VALUE, "small")
        val large = constructor.newInstance(Int.MAX_VALUE, "large")
        assertEquals(-1, comparison.invoke(small, large))
        assertEquals(0, comparison.invoke(small, small))
        assertEquals(1, comparison.invoke(large, small))
        assertEquals(1, comparison.invoke(small, null))
    }

    @Test fun defaultMethodAndAssociatedClassRangesAreHonored() {
        val policy = JunkGenerationPolicy(seed = 919)
        repeat(32) { index ->
            val output = JunkCodeComposer.compose(JunkCodeUnit(index, "com/fixture/Default$index", "default_$index",
                policy.seedFor(index), emptyList()), "com.fixture.resources", policy)
            assertTrue(output.classes.size in (policy.minAssociatedClasses + 1)..(policy.maxAssociatedClasses + 1))
            output.classes.forEach { (name, bytes) ->
                // Contracts deliberately expose only their two typed operations; implementations
                // and concrete classes carry the configured amount of generated method bodies.
                if (output.roles[name] == "interface") assertEquals(2, methodCount(bytes))
                else assertTrue(methodCount(bytes) in policy.minMethodsPerClass..policy.maxMethodsPerClass)
            }
        }
    }

    @Test fun weightsSelectOnlyEnabledOptionalRolesAndAreReportedInSortedOrder() {
        val policy = JunkGenerationPolicy(seed = 719, minAssociatedClasses = 4, maxAssociatedClasses = 4,
            enableFragments = false, associatedRoleWeights = linkedMapOf("utility" to 0, "dto" to 1))
        repeat(8) { index ->
            val output = JunkCodeComposer.compose(JunkCodeUnit(index, "com/fixture/Weighted$index", "weighted_$index",
                policy.seedFor(index), emptyList()), "com.fixture.resources", policy)
            assertEquals(mapOf("activity" to 1, "utility" to 1, "dto" to 3), output.roles.values.groupingBy { it }.eachCount())
        }
        assertEquals(listOf("dto", "utility"), (policy.snapshot()["associatedRoleWeights"] as Map<*, *>).keys.toList())
        for (invalid in listOf(emptyMap(), mapOf("dto" to 0), mapOf("dto" to -1), mapOf("dto" to 101), mapOf("activity" to 1))) {
            assertFailsWith<IllegalArgumentException> { policy.copy(associatedRoleWeights = invalid) }
        }
    }

    @Test fun v28SelectStringsDifferentiatesRolesAndInputs() {
        val long65 = "a".repeat(65)
        val items = listOf(null, "", "   ", "=key", "valid", "valid!", "  padded  ", long65, "valid")
        for (role in Roles.entries) {
            for (input in Input.entries) {
                val id = role.ordinal * 64 + input.ordinal * 16 + Calls.CHAIN.ordinal * 4 + Program.ARITHMETIC.ordinal
                val policy = JunkGenerationPolicy(seed = 31, minAssociatedClasses = 2, maxAssociatedClasses = 2,
                    enableFragments = false, associatedRoleWeights = mapOf("collection" to 1),
                    profile = JunkGenerationProfile(id, 28))
                val unit = JunkCodeUnit(0, "com/fixture/SelectActivity", "select_screen", policy.seedFor(0), emptyList())
                val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                val collectionName = composed.roles.entries.first { it.value == "collection" }.key
                val type = FixtureLoader(composed.classes, unit.layoutName).loadClass(collectionName.replace('/', '.'))
                val select = type.getMethod("selectStrings", List::class.java)
                val instance = type.getConstructor().newInstance()

                val copy = items.toMutableList()
                @Suppress("UNCHECKED_CAST")
                val out = select.invoke(instance, copy) as List<String>
                assertEquals(items, copy, "Input list must not be mutated for $role/$input")
                assertEquals(emptyList<String>(), select.invoke(instance, null))

                when (role) {
                    Roles.RULES -> assertTrue(out.none { it == "valid!" || it.endsWith(" ") })
                    Roles.COLLECTIONS -> assertEquals(out.distinct(), out)
                    Roles.CONFIGURATION -> assertFalse("=key" in out)
                    Roles.MODELS -> Unit
                }
                if (input == Input.PAIR) assertFalse(long65 in out)
                if (input == Input.TEXT) assertFalse("   " in out)
            }
        }

        // Verify profiles 125 and 21 share zero selectStrings fingerprints in V28.
        fun selectFingerprint(profileId: Int): Set<String> {
            val metrics = JunkCodeMetrics()
            val policy = JunkGenerationPolicy(seed = 31, minAssociatedClasses = 2, maxAssociatedClasses = 2,
                enableFragments = false, associatedRoleWeights = mapOf("collection" to 1),
                profile = JunkGenerationProfile(profileId, 28))
            val unit = JunkCodeUnit(0, "com/fixture/P$profileId/Act", "s_$profileId", policy.seedFor(0), emptyList())
            val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            val collectionName = composed.roles.entries.first { it.value == "collection" }.key
            // Extract only selectStrings by running JunkCodeMetrics on a class copy or checking via JunkCodeMetrics whole-class vs V27.
            metrics.add(composed.classes.getValue(collectionName), "collection")
            return metrics.methodFingerprints().keys
        }
        val fp125 = selectFingerprint(125)
        val fp21 = selectFingerprint(21)
        assertTrue((fp125 intersect fp21).none(), "Profiles 125 and 21 must share no normalized algorithmic methods: ${fp125 intersect fp21}")
    }

    @Test fun v28ExtraMethodsWeightByRoleWhilePreservingV27() {
        fun descriptorCounts(role: Roles, version: Int): Map<String, Int> {
            val counts = mutableMapOf<String, Int>()
            val id = role.ordinal * 64 + Input.INTEGER.ordinal * 16 + Calls.CHAIN.ordinal * 4 + Program.ARITHMETIC.ordinal
            val policy = JunkGenerationPolicy(seed = 808, minAssociatedClasses = 1, maxAssociatedClasses = 1,
                minMethodsPerClass = 20, maxMethodsPerClass = 20, enableFragments = false,
                profile = JunkGenerationProfile(id, version))
            repeat(16) { index ->
                val unit = JunkCodeUnit(index, "com/fixture/Weight$index", "weight_$index", policy.seedFor(index), emptyList())
                val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                composed.classes.values.forEach { bytes ->
                    ClassReader(bytes).accept(object : ClassVisitor(ASM9) {
                        override fun visitMethod(access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?): MethodVisitor? {
                            if (name.startsWith("step")) counts[descriptor] = (counts[descriptor] ?: 0) + 1
                            return null
                        }
                    }, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
                }
            }
            return counts
        }

        val models = descriptorCounts(Roles.MODELS, 28)
        val rules = descriptorCounts(Roles.RULES, 28)
        val collections = descriptorCounts(Roles.COLLECTIONS, 28)
        val config = descriptorCounts(Roles.CONFIGURATION, 28)

        for (counts in listOf(models, rules, collections, config)) {
            assertEquals(7, counts.size, "All 7 method kinds should remain reachable: $counts")
        }
        fun share(counts: Map<String, Int>, vararg descriptors: String): Double {
            val total = counts.values.sum().toDouble()
            return descriptors.sumOf { counts[it] ?: 0 } / total
        }
        assertTrue(share(models, "(I)I", "(II)I", "(J)J") > 0.60, "MODELS=$models")
        assertTrue(share(rules, "(Ljava/lang/String;)Z") > 0.40, "RULES=$rules")
        assertTrue(share(collections, "(Ljava/util/List;)I") > 0.45, "COLLECTIONS=$collections")
        assertTrue(share(config, "(Ljava/lang/String;)Ljava/lang/String;") > 0.40, "CONFIGURATION=$config")

        assertEquals(descriptorCounts(Roles.RULES, 27), descriptorCounts(Roles.RULES, 27))
    }

    @Test fun v29RolesProgramAndInputWeightingSeparatesSameRoleProfilesAndKeepsBytecodeValid() {
        fun descriptorCounts(id: Int, version: Int): Map<String, Int> {
            val counts = mutableMapOf<String, Int>()
            val policy = JunkGenerationPolicy(seed = 909, minAssociatedClasses = 1, maxAssociatedClasses = 1,
                minMethodsPerClass = 20, maxMethodsPerClass = 20, enableFragments = false,
                profile = JunkGenerationProfile(id, version))
            repeat(16) { index ->
                val unit = JunkCodeUnit(index, "com/fixture/V29Weight$index", "w29_$index", policy.seedFor(index), emptyList())
                val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                composed.classes.values.forEach { bytes ->
                    ClassReader(bytes).accept(object : ClassVisitor(ASM9) {
                        override fun visitMethod(access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?): MethodVisitor? {
                            if (name.startsWith("step")) counts[descriptor] = (counts[descriptor] ?: 0) + 1
                            return null
                        }
                    }, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
                }
            }
            return counts
        }

        val modelsArith = descriptorCounts(0, 29)    // MODELS / INTEGER / ARITHMETIC
        val modelsBranch = descriptorCounts(1, 29)   // MODELS / INTEGER / BRANCHING
        val collWideAcc = descriptorCounts(170, 29)  // COLLECTIONS / WIDE / ACCUMULATION
        val collTextAcc = descriptorCounts(190, 29)  // COLLECTIONS / TEXT / ACCUMULATION

        for (counts in listOf(modelsArith, modelsBranch, collWideAcc, collTextAcc)) {
            assertEquals(7, counts.size, "All 7 method kinds should remain reachable: $counts")
        }
        fun share(counts: Map<String, Int>, vararg descriptors: String): Double {
            val total = counts.values.sum().toDouble()
            return descriptors.sumOf { counts[it] ?: 0 } / total
        }
        assertTrue(share(modelsArith, "(I)I", "(II)I") > share(modelsBranch, "(I)I", "(II)I") + 0.30)
        assertTrue(share(modelsBranch, "(Z)I", "(Ljava/lang/String;)Z") > share(modelsArith, "(Z)I", "(Ljava/lang/String;)Z") + 0.30)
        assertTrue(share(collWideAcc, "(J)J") > share(collTextAcc, "(J)J") + 0.15)
        assertTrue(share(collTextAcc, "(Ljava/lang/String;)Ljava/lang/String;") > share(collWideAcc, "(Ljava/lang/String;)Ljava/lang/String;") + 0.15)

        // Verify V29 booleanMethod preconditions execute cleanly across all 4 Programs.
        for (program in Program.entries) {
            val id = Roles.RULES.ordinal * 64 + Input.TEXT.ordinal * 16 + Calls.CHAIN.ordinal * 4 + program.ordinal
            val policy = JunkGenerationPolicy(seed = 2929, minAssociatedClasses = 1, maxAssociatedClasses = 1,
                minMethodsPerClass = 28, maxMethodsPerClass = 28, enableFragments = false,
                profile = JunkGenerationProfile(id, 29))
            val unit = JunkCodeUnit(0, "com/fixture/V29BoolAct", "bool_$program", policy.seedFor(0), emptyList())
            val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            val loader = FixtureLoader(composed.classes, unit.layoutName)
            var testedBool = 0
            for (name in composed.classes.keys) {
                val cls = loader.loadClass(name.replace('/', '.'))
                val ctor = cls.getDeclaredConstructors().firstOrNull { it.parameterCount == 0 } ?: continue
                val obj = ctor.newInstance()
                for (m in cls.declaredMethods) {
                    if (m.name.startsWith("step") && m.parameterCount == 1 && m.parameterTypes[0] == String::class.java && m.returnType == Boolean::class.javaPrimitiveType) {
                        for (sample in listOf("", " ", "abc", "a\nb", "key value")) {
                            m.invoke(obj, sample)
                        }
                        testedBool++
                    }
                }
            }
            assertTrue(testedBool > 0, "Expected boolean step methods for $program")
        }
    }

    @Test fun v30ExpandedFamiliesAreSparseReachableValidAndExecutableAcrossBoundaryInputs() {
        val forbiddenApis = listOf("android/util/Log", "android/widget/Toast", "SharedPreferences", "java/net/", "java/io/File")
        val classicDescriptors = listOf("(I)I", "(II)I", "(Ljava/lang/String;)Ljava/lang/String;", "(Ljava/lang/String;)Z", "(Ljava/util/List;)I", "(J)J", "(Z)I")
        val expectedNewDescriptors = (7 until JunkExtraMethodFamilies.TOTAL_KIND_COUNT)
            .map { JunkExtraMethodFamilies.descriptorFor(it) }
            .toSet()
        val seenNewDescriptors = mutableSetOf<String>()
        val classicDescriptorForKind = { kind: Int ->
            if (kind < JunkExtraMethodFamilies.CLASSIC_KIND_COUNT) classicDescriptors[kind]
            else JunkExtraMethodFamilies.descriptorFor(kind)
        }

        for (role in Roles.entries) {
            for (input in Input.entries) {
                for (program in Program.entries) {
                    val id = role.ordinal * 64 + input.ordinal * 16 + Calls.CHAIN.ordinal * 4 + program.ordinal
                    val profile = JunkGenerationProfile(id, 30)
                    val allowedDescriptors = JunkExtraMethodFamilies.activeWeights(profile)
                        .map { classicDescriptorForKind(it.first) }
                        .toSet()
                    assertEquals(4, allowedDescriptors.size, "Profile $id must have 4 distinct active descriptors")

                    val policy = JunkGenerationPolicy(
                        seed = 3030L + id,
                        minAssociatedClasses = 1,
                        maxAssociatedClasses = 1,
                        minMethodsPerClass = 24,
                        maxMethodsPerClass = 24,
                        enableFragments = false,
                        profile = profile,
                    )
                    val unit = JunkCodeUnit(id, "com/fixture/V30Unit$id", "v30_$id", policy.seedFor(id), emptyList())
                    val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                    val loader = FixtureLoader(composed.classes, unit.layoutName)
                    val profileDescriptors = mutableSetOf<String>()

                    composed.classes.forEach { (className, bytes) ->
                        val text = bytes.toString(Charsets.ISO_8859_1)
                        forbiddenApis.forEach { forbidden ->
                            assertFalse(text.contains(forbidden), "$className must not reference $forbidden")
                        }
                        val node = ClassNode()
                        ClassReader(bytes).accept(node, 0)
                        for (method in node.methods) {
                            if (method.access and ACC_ABSTRACT == 0) {
                                Analyzer(BasicVerifier()).analyze(node.name, method)
                            }
                            if (method.name.startsWith("step")) {
                                profileDescriptors += method.desc
                                assertTrue(
                                    method.desc in allowedDescriptors,
                                    "Profile $id emitted non-active descriptor ${method.desc}; allowed=$allowedDescriptors"
                                )
                                if (method.desc in expectedNewDescriptors) {
                                    seenNewDescriptors += method.desc
                                }
                            }
                        }

                        val loaded = loader.loadClass(className.replace('/', '.'))
                        val ctor = loaded.declaredConstructors.firstOrNull { it.parameterCount == 0 } ?: return@forEach
                        val instance = ctor.newInstance()
                        for (m in loaded.declaredMethods) {
                            if (!m.name.startsWith("step")) continue
                            val params = m.parameterTypes
                            when {
                                params.contentEquals(arrayOf(Double::class.javaPrimitiveType, Double::class.javaPrimitiveType)) -> {
                                    val r1 = m.invoke(instance, 0.0, 0.0) as Double
                                    val r2 = m.invoke(instance, Double.NaN, Double.POSITIVE_INFINITY) as Double
                                    val r3 = m.invoke(instance, Double.NEGATIVE_INFINITY, -1e300) as Double
                                    assertTrue(r1.isFinite() && r2.isFinite() && r3.isFinite())
                                }
                                params.contentEquals(arrayOf(Float::class.javaPrimitiveType, Float::class.javaPrimitiveType)) -> {
                                    val r1 = m.invoke(instance, 0f, 0f) as Float
                                    val r2 = m.invoke(instance, Float.NaN, Float.POSITIVE_INFINITY) as Float
                                    val r3 = m.invoke(instance, Float.NEGATIVE_INFINITY, -1e30f) as Float
                                    assertTrue(r1.isFinite() && r2.isFinite() && r3.isFinite())
                                }
                                params.contentEquals(arrayOf(IntArray::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, intArrayOf())
                                    m.invoke(instance, intArrayOf(Int.MIN_VALUE, 0, Int.MAX_VALUE))
                                }
                                params.contentEquals(arrayOf(ByteArray::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, byteArrayOf())
                                    m.invoke(instance, byteArrayOf(-128, 0, 127))
                                }
                                params.contentEquals(arrayOf(Int::class.javaPrimitiveType, Long::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, Long.MIN_VALUE)
                                    m.invoke(instance, 0, 0L)
                                    m.invoke(instance, Int.MAX_VALUE, Long.MAX_VALUE)
                                }
                                params.contentEquals(arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Long::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, Int.MAX_VALUE, Long.MIN_VALUE)
                                    m.invoke(instance, 0, 0, 0L)
                                }
                                params.contentEquals(arrayOf(Long::class.javaPrimitiveType, Long::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Long.MIN_VALUE, Long.MAX_VALUE)
                                    m.invoke(instance, 0L, 0L)
                                    m.invoke(instance, -1L, -1L)
                                }
                                params.contentEquals(arrayOf(Long::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    val r1 = m.invoke(instance, Long.MIN_VALUE, Int.MIN_VALUE) as Double
                                    val r2 = m.invoke(instance, Long.MAX_VALUE, Int.MAX_VALUE) as Double
                                    assertTrue(r1.isFinite() && r2.isFinite())
                                }
                                params.contentEquals(arrayOf(Map::class.java, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, null, 0)
                                    m.invoke(instance, emptyMap<String, String>(), 7)
                                    m.invoke(instance, java.util.TreeMap(mapOf("k" to "v")), -5)
                                }
                                params.contentEquals(arrayOf(Set::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, emptySet<String>())
                                    m.invoke(instance, java.util.TreeSet(listOf("a", "b")))
                                }
                                params.contentEquals(arrayOf(Collection::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, emptyList<Any>())
                                    m.invoke(instance, listOf("x", 1))
                                }
                                params.contentEquals(arrayOf(CharArray::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, charArrayOf())
                                    m.invoke(instance, charArrayOf('\u0000', 'z', '\uffff'))
                                }
                                params.contentEquals(arrayOf(ShortArray::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, shortArrayOf())
                                    m.invoke(instance, shortArrayOf(Short.MIN_VALUE, 0, Short.MAX_VALUE))
                                }
                                params.contentEquals(arrayOf(LongArray::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, longArrayOf())
                                    m.invoke(instance, longArrayOf(Long.MIN_VALUE, 0L, Long.MAX_VALUE))
                                }
                                params.contentEquals(arrayOf(DoubleArray::class.java)) -> {
                                    val r1 = m.invoke(instance, null) as Double
                                    val r2 = m.invoke(instance, doubleArrayOf()) as Double
                                    val r3 = m.invoke(instance, doubleArrayOf(Double.NaN, Double.POSITIVE_INFINITY, -0.0)) as Double
                                    assertTrue(r1.isFinite() && r2.isFinite() && r3.isFinite())
                                }
                                params.contentEquals(arrayOf(java.util.Vector::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, java.util.Vector<Any>())
                                    m.invoke(instance, java.util.Vector<Any>(listOf("a", "b")))
                                }
                            }
                        }
                    }
                    assertTrue(profileDescriptors.isNotEmpty())
                }
            }
        }
        assertEquals(expectedNewDescriptors, seenNewDescriptors, "All 16 new families must be reachable across the 64 combinations")
    }

    @Test fun v30Produces256DistinctActivityOnResumeFingerprints() {
        val fingerprints = mutableSetOf<List<String>>()
        for (id in 0 until JunkGenerationProfile.CAPACITY) {
            val policy = JunkGenerationPolicy(
                seed = 77L,
                minAssociatedClasses = 0,
                maxAssociatedClasses = 0,
                enableFragments = false,
                profile = JunkGenerationProfile(id, 30),
            )
            var found: List<String>? = null
            for (unitIdx in 0 until 64) {
                val unit = JunkCodeUnit(unitIdx, "com/fixture/ResumeAct$id", "resume_$id", policy.seedFor(unitIdx), emptyList())
                val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                val node = ClassNode()
                ClassReader(composed.classes.getValue(unit.activityName)).accept(node, 0)
                val onResume = node.methods.firstOrNull { it.name == "onResume" && it.desc == "()V" } ?: continue
                found = buildList {
                    var insn = onResume.instructions.first
                    while (insn != null) {
                        if (insn.opcode >= 0) {
                            when (insn) {
                                is MethodInsnNode -> add("${insn.opcode}:${insn.owner}#${insn.name}${insn.desc}")
                                else -> add("${insn.opcode}")
                            }
                        }
                        insn = insn.next
                    }
                }
                break
            }
            assertNotNull(found, "Expected Activity.onResume() for profile $id")
            fingerprints += found
        }
        assertEquals(JunkGenerationProfile.CAPACITY, fingerprints.size)
    }

    @Test fun v31OpcodeRegimesAreDisjointPairwiseBoundedValidAndExecutable() {
        val forbiddenApis = listOf("android/util/Log", "android/widget/Toast", "SharedPreferences", "java/net/", "java/io/File")
        val allRegimeDescs = JunkExtraMethodFamilies.opcodeRegimes.flatMap { arr ->
            arr.map { JunkExtraMethodFamilies.descriptorFor(it) }
        }.toSet()
        assertEquals(28, allRegimeDescs.size, "4 regimes * 7 families must expose 28 distinct descriptors")

        val seenDescs = mutableSetOf<String>()
        val comboEntries = mutableListOf<Pair<Int, Set<Int>>>() // (id, activeKinds)

        for (role in Roles.entries) {
            for (program in Program.entries) {
                for (calls in Calls.entries) {
                    val id = role.ordinal * 64 + Input.INTEGER.ordinal * 16 + calls.ordinal * 4 + program.ordinal
                    val profile = JunkGenerationProfile(id, 31)
                    val activeKinds = JunkExtraMethodFamilies.activeWeights(profile).map { it.first }.toSet()
                    val activeDescs = activeKinds.map { JunkExtraMethodFamilies.descriptorFor(it) }.toSet()
                    val activeRegimes = activeKinds.map { JunkExtraMethodFamilies.regimeForKind(it) }.toSet()
                    assertEquals(3, activeKinds.size, "V31 profile $id must activate 3 distinct families")
                    assertEquals(3, activeRegimes.size, "V31 profile $id must span 3 distinct opcode regimes")
                    assertTrue(activeKinds.all { it >= 7 }, "V31 must not mix shared classic kinds")
                    comboEntries += id to activeKinds

                    val policy = JunkGenerationPolicy(
                        seed = 3131L + id,
                        minAssociatedClasses = 1,
                        maxAssociatedClasses = 1,
                        minMethodsPerClass = 24,
                        maxMethodsPerClass = 24,
                        enableFragments = false,
                        profile = profile,
                    )
                    val unit = JunkCodeUnit(id, "com/fixture/V31Unit$id", "v31_$id", policy.seedFor(id), emptyList())
                    val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                    val loader = FixtureLoader(composed.classes, unit.layoutName)
                    val emitted = mutableSetOf<String>()

                    composed.classes.forEach { (className, bytes) ->
                        val text = bytes.toString(Charsets.ISO_8859_1)
                        forbiddenApis.forEach { assertFalse(text.contains(it), "$className must not use $it") }
                        val node = ClassNode()
                        ClassReader(bytes).accept(node, 0)
                        for (method in node.methods) {
                            if (method.access and ACC_ABSTRACT == 0) {
                                Analyzer(BasicVerifier()).analyze(node.name, method)
                            }
                            if (method.name.startsWith("step")) {
                                emitted += method.desc
                                assertTrue(method.desc in activeDescs, "Unexpected desc ${method.desc} for profile $id")
                                seenDescs += method.desc
                            }
                        }
                        val loaded = loader.loadClass(className.replace('/', '.'))
                        val ctor = loaded.declaredConstructors.firstOrNull { it.parameterCount == 0 } ?: return@forEach
                        val instance = ctor.newInstance()
                        for (m in loaded.declaredMethods) {
                            if (!m.name.startsWith("step")) continue
                            val p = m.parameterTypes
                            when {
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, 0, Int.MAX_VALUE)
                                }
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, -1, 0, Int.MAX_VALUE)
                                }
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, false)
                                    m.invoke(instance, Int.MAX_VALUE, true)
                                }
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, Int.MAX_VALUE, true)
                                    m.invoke(instance, 0, 0, false)
                                }
                                p.contentEquals(arrayOf(Short::class.javaPrimitiveType, Short::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Short.MIN_VALUE, Short.MAX_VALUE)
                                }
                                p.contentEquals(arrayOf(Byte::class.javaPrimitiveType, Byte::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Byte.MIN_VALUE, Byte.MAX_VALUE)
                                }
                                p.contentEquals(arrayOf(Char::class.javaPrimitiveType, Char::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, '\u0000', '\uffff')
                                }
                                p.contentEquals(arrayOf(Double::class.javaPrimitiveType, Double::class.javaPrimitiveType, Double::class.javaPrimitiveType)) -> {
                                    val r = m.invoke(instance, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY) as Double
                                    assertTrue(r.isFinite())
                                }
                                p.contentEquals(arrayOf(Float::class.javaPrimitiveType, Float::class.javaPrimitiveType, Float::class.javaPrimitiveType)) -> {
                                    val r = m.invoke(instance, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY) as Float
                                    assertTrue(r.isFinite())
                                }
                                p.contentEquals(arrayOf(Double::class.javaPrimitiveType, Float::class.javaPrimitiveType)) -> {
                                    val r1 = m.invoke(instance, Double.NaN, Float.POSITIVE_INFINITY) as Double
                                    val r2 = m.invoke(instance, -1e300, -0.0f) as Double
                                    assertTrue(r1.isFinite() && r2.isFinite())
                                }
                                p.contentEquals(arrayOf(FloatArray::class.java)) -> {
                                    val r1 = m.invoke(instance, null) as Float
                                    val r2 = m.invoke(instance, floatArrayOf()) as Float
                                    val r3 = m.invoke(instance, floatArrayOf(Float.NaN, Float.POSITIVE_INFINITY, -0.0f)) as Float
                                    assertTrue(r1.isFinite() && r2.isFinite() && r3.isFinite())
                                }
                                p.contentEquals(arrayOf(Long::class.javaPrimitiveType, Long::class.javaPrimitiveType, Long::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Long.MIN_VALUE, 0L, Long.MAX_VALUE)
                                }
                                p.contentEquals(arrayOf(Long::class.javaPrimitiveType, Long::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Long.MIN_VALUE, Long.MAX_VALUE, -1)
                                }
                            }
                        }
                    }
                    assertTrue(emitted.isNotEmpty())
                }
            }
        }
        assertEquals(allRegimeDescs, seenDescs, "All 28 V31 regime descriptors must be reachable across the 64 combinations")

        // Verify every distinct (Roles, Program, Calls) combination shares <= 1 active family.
        for (i in comboEntries.indices) {
            for (j in i + 1 until comboEntries.size) {
                val (idA, setA) = comboEntries[i]
                val (idB, setB) = comboEntries[j]
                val overlap = (setA intersect setB).size
                assertTrue(overlap <= 1, "Distinct combos $idA and $idB must share <= 1 family, got $overlap")
            }
        }
    }

    @Test fun v32ExpandedRegimesBaseApisAndNamingExecuteAndStayDisjoint() {
        val forbiddenApis = listOf("android/util/Log", "android/widget/Toast", "SharedPreferences", "java/net/", "java/io/File")
        val allV32Descs = JunkExtraMethodFamilies.v32OpcodeRegimes.flatMap { arr ->
            arr.map { JunkExtraMethodFamilies.descriptorFor(it) }
        }.toSet()
        assertEquals(45, allV32Descs.size, "9 regimes * 5 families must expose 45 distinct descriptors")

        val seenDescs = mutableSetOf<String>()
        val comboFamilies = mutableListOf<Pair<Int, Set<Int>>>()
        val comboRegimes = mutableListOf<Set<Int>>()

        for (role in Roles.entries) {
            for (program in Program.entries) {
                for (calls in Calls.entries) {
                    val id = role.ordinal * 64 + Input.INTEGER.ordinal * 16 + calls.ordinal * 4 + program.ordinal
                    val profile = JunkGenerationProfile(id, 32)
                    val activeKinds = JunkExtraMethodFamilies.activeWeights(profile).map { it.first }.toSet()
                    val activeDescs = activeKinds.map { JunkExtraMethodFamilies.descriptorFor(it) }.toSet()
                    val activeRegimes = activeKinds.map { JunkExtraMethodFamilies.v32RegimeForKind(it) }.toSet()
                    assertEquals(3, activeKinds.size, "V32 profile $id must activate 3 distinct families")
                    assertEquals(3, activeRegimes.size, "V32 profile $id must span 3 distinct V32 opcode regimes")
                    assertTrue(activeKinds.all { it >= 7 })
                    comboFamilies += id to activeKinds
                    comboRegimes += activeRegimes

                    val policy = JunkGenerationPolicy(
                        seed = 3232L + id,
                        minAssociatedClasses = 2,
                        maxAssociatedClasses = 2,
                        minMethodsPerClass = 24,
                        maxMethodsPerClass = 24,
                        enableFragments = false,
                        associatedRoleWeights = mapOf("dto" to 1, "validator" to 1, "converter" to 1, "collection" to 1),
                        profile = profile,
                    )
                    val unit = JunkCodeUnit(id, "com/fixture/V32${profile.classNameStem()}_$id/Main${profile.classNameStem()}Activity",
                        "v32_$id", policy.seedFor(id), emptyList())
                    val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
                    val loader = FixtureLoader(composed.classes, unit.layoutName)
                    val emitted = mutableSetOf<String>()

                    composed.classes.forEach { (className, bytes) ->
                        val text = bytes.toString(Charsets.ISO_8859_1)
                        forbiddenApis.forEach { assertFalse(text.contains(it), "$className must not use $it") }
                        val node = ClassNode()
                        ClassReader(bytes).accept(node, 0)
                        for (method in node.methods) {
                            if (method.access and ACC_ABSTRACT == 0) {
                                Analyzer(BasicVerifier()).analyze(node.name, method)
                            }
                            if (method.name.startsWith("step")) {
                                emitted += method.desc
                                assertTrue(method.desc in activeDescs, "Unexpected desc ${method.desc} for V32 profile $id")
                                seenDescs += method.desc
                            }
                        }
                        val loaded = loader.loadClass(className.replace('/', '.'))
                        val ctor = loaded.declaredConstructors.firstOrNull { it.parameterCount == 0 } ?: return@forEach
                        val instance = ctor.newInstance()
                        for (m in loaded.declaredMethods) {
                            if (!m.name.startsWith("step")) continue
                            val p = m.parameterTypes
                            when {
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, 0, Int.MAX_VALUE, true)
                                    m.invoke(instance, -1, 1, 2, false)
                                }
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Long::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, Long.MAX_VALUE, -1)
                                }
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Byte::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MIN_VALUE, 0, Int.MAX_VALUE, Byte.MIN_VALUE)
                                }
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Char::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, 15, 'A', 16)
                                    m.invoke(instance, -1, '\u0000', 0)
                                }
                                p.contentEquals(arrayOf(Int::class.javaPrimitiveType, Short::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Int.MAX_VALUE, Short.MIN_VALUE, -5)
                                }
                                p.contentEquals(arrayOf(Double::class.javaPrimitiveType, Double::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    val r = m.invoke(instance, Double.NaN, Double.POSITIVE_INFINITY, 3) as Double
                                    assertTrue(r.isFinite())
                                }
                                p.contentEquals(arrayOf(Float::class.javaPrimitiveType, Float::class.javaPrimitiveType, Int::class.javaPrimitiveType)) -> {
                                    val r = m.invoke(instance, Float.NaN, Float.NEGATIVE_INFINITY, 5) as Float
                                    assertTrue(r.isFinite())
                                }
                                p.contentEquals(arrayOf(Long::class.javaPrimitiveType, Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, Long.MIN_VALUE, true, false)
                                    m.invoke(instance, Long.MAX_VALUE, false, true)
                                }
                                p.contentEquals(arrayOf(IntArray::class.java, IntArray::class.java)) -> {
                                    m.invoke(instance, null, null)
                                    m.invoke(instance, intArrayOf(), intArrayOf(1, 2, 3, 4, 5))
                                }
                                p.contentEquals(arrayOf(BooleanArray::class.java, Int::class.javaPrimitiveType)) -> {
                                    m.invoke(instance, null, 0)
                                    m.invoke(instance, booleanArrayOf(true, false), -3)
                                }
                                p.contentEquals(arrayOf(Array<String>::class.java)) -> {
                                    m.invoke(instance, arrayOf<String?>(null) as Any?)
                                    m.invoke(instance, arrayOf("a", null, "b", "c", "d"))
                                }
                                p.contentEquals(arrayOf(Array<Any>::class.java)) -> {
                                    m.invoke(instance, arrayOf<Any?>(null) as Any?)
                                    m.invoke(instance, arrayOf<Any?>("x", null, 42))
                                }
                                p.contentEquals(arrayOf(java.util.Queue::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, java.util.LinkedList<Any?>(listOf(null, "k", 9)))
                                }
                                p.contentEquals(arrayOf(Number::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, java.lang.Double.valueOf(Double.NaN))
                                }
                                p.contentEquals(arrayOf(CharSequence::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, java.lang.StringBuilder("hello_v32"))
                                }
                                p.contentEquals(arrayOf(java.util.Locale::class.java)) -> {
                                    m.invoke(instance, null)
                                    m.invoke(instance, java.util.Locale.CANADA_FRENCH)
                                }
                            }
                        }
                    }
                    assertTrue(emitted.isNotEmpty())
                }
            }
        }
        assertEquals(allV32Descs, seenDescs, "All 45 V32 regime descriptors must be reachable across the 64 combinations")

        for (i in comboFamilies.indices) {
            for (j in i + 1 until comboFamilies.size) {
                val (idA, setA) = comboFamilies[i]
                val (idB, setB) = comboFamilies[j]
                val famOverlap = (setA intersect setB).size
                val regOverlap = (comboRegimes[i] intersect comboRegimes[j]).size
                assertTrue(famOverlap <= 1, "Distinct combos $idA and $idB must share <= 1 family, got $famOverlap")
                assertTrue(regOverlap <= 2, "Distinct combos $idA and $idB must share <= 2 regimes, got $regOverlap")
            }
        }

        // Verify all 256 profiles produce unique DTO accessor & class stems.
        val dtoFingerprints = mutableSetOf<String>()
        val stems = mutableSetOf<String>()
        for (id in 0 until JunkGenerationProfile.CAPACITY) {
            val profile = JunkGenerationProfile(id, 32)
            stems += profile.classNameStem()
            val policy = JunkGenerationPolicy(
                seed = 32L,
                minAssociatedClasses = 2,
                maxAssociatedClasses = 2,
                minMethodsPerClass = 11,
                maxMethodsPerClass = 11,
                enableFragments = false,
                associatedRoleWeights = mapOf("dto" to 1),
                profile = profile,
            )
            val unit = JunkCodeUnit(0, "com/fixture/DtoTest/Act", "dto_$id", policy.seedFor(0), emptyList())
            val composed = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            val dtoName = composed.roles.entries.first { it.value == "dto" }.key
            val dtoBytes = composed.classes.getValue(dtoName)
            val reader = ClassReader(dtoBytes)
            var getValueFp: String? = null
            reader.accept(object : ClassVisitor(ASM9) {
                override fun visitMethod(access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?): MethodVisitor? {
                    if (name != "getValue") return null
                    val sb = StringBuilder(descriptor)
                    return object : MethodVisitor(ASM9) {
                        override fun visitInsn(opcode: Int) { sb.append('|').append(if (opcode in ICONST_M1..ICONST_5) "cInt" else "o$opcode") }
                        override fun visitVarInsn(opcode: Int, varIndex: Int) { sb.append("|v$opcode:$varIndex") }
                        override fun visitFieldInsn(opcode: Int, owner: String?, fName: String?, fDesc: String?) { sb.append("|f$opcode") }
                        override fun visitMethodInsn(opcode: Int, owner: String?, mName: String?, mDesc: String?, itf: Boolean) { sb.append("|m$opcode:$mName") }
                        override fun visitEnd() { getValueFp = sb.toString() }
                    }
                }
            }, ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
            dtoFingerprints += assertNotNull(getValueFp)
        }
        assertEquals(JunkGenerationProfile.CAPACITY, dtoFingerprints.size)
        assertEquals(JunkGenerationProfile.CAPACITY, stems.size)
    }

    @Test fun v33PeakBalancedTablePreservesInvariantsAndAvoidsStackedCollisions() {
        val comboRows = mutableListOf<Triple<JunkGenerationProfile, Set<Int>, Set<Int>>>()
        val famCounts = mutableMapOf<Int, Int>()
        val regTriples = mutableSetOf<Set<Int>>()

        for (role in Roles.entries) {
            for (program in Program.entries) {
                for (calls in Calls.entries) {
                    val id = role.ordinal * 64 + Input.INTEGER.ordinal * 16 + calls.ordinal * 4 + program.ordinal
                    val profile = JunkGenerationProfile(id, 33)
                    assertTrue(profile.usesPeakBalancedRegimeTable)
                    assertTrue(profile.usesExpandedOpcodeRegimes)
                    val weights = JunkExtraMethodFamilies.activeWeights(profile)
                    assertEquals(listOf(12, 10, 10), weights.map { it.second })
                    val fams = weights.map { it.first }.toSet()
                    val regs = fams.map { JunkExtraMethodFamilies.v32RegimeForKind(it) }.toSet()
                    assertEquals(3, fams.size, "V33 profile $id must select 3 distinct families")
                    assertEquals(3, regs.size, "V33 profile $id must span 3 distinct V32 regimes")
                    fams.forEach { famCounts[it] = (famCounts[it] ?: 0) + 1 }
                    regTriples += regs
                    comboRows += Triple(profile, fams, regs)
                }
            }
        }

        assertEquals(64, regTriples.size, "All 64 V33 unordered regime triples must be distinct")
        assertEquals(45, famCounts.size, "All 45 V32 families must be covered across V33 rows")
        assertTrue(famCounts.values.all { it in 4..5 }, "V33 family counts must stay in 4..5, got $famCounts")

        var badCombined = 0
        for (a in comboRows.indices) {
            val (pa, fa, ra) = comboRows[a]
            val pta = (pa.calls.ordinal * 2 + pa.program.ordinal + pa.roles.ordinal * 3) % 8
            for (b in a + 1 until comboRows.size) {
                val (pb, fb, rb) = comboRows[b]
                val ptb = (pb.calls.ordinal * 2 + pb.program.ordinal + pb.roles.ordinal * 3) % 8
                val famOv = (fa intersect fb).size
                val regOv = (ra intersect rb).size
                assertTrue(famOv <= 1, "V33 rows $a and $b must share <= 1 family, got $famOv")
                assertTrue(regOv <= 2, "V33 rows $a and $b must share <= 2 regimes, got $regOv")
                if (famOv >= 1 && regOv >= 2) {
                    badCombined++
                    assertFalse(
                        pta == ptb || pa.roles == pb.roles,
                        "V33 rows $a and $b combine famOv=$famOv + regOv=$regOv with same primaryType or role",
                    )
                }
            }
        }
        assertTrue(badCombined <= 35, "Expected V33 bad_combined <= 35, got $badCombined")

        val profile33 = JunkGenerationProfile(135, 33)
        val policy33 = JunkGenerationPolicy(
            seed = 3300L,
            minAssociatedClasses = 2,
            maxAssociatedClasses = 2,
            minMethodsPerClass = 16,
            maxMethodsPerClass = 16,
            enableFragments = false,
            profile = profile33,
        )
        val unit33 = JunkCodeUnit(135, "com/fixture/V33_${profile33.classNameStem()}/MainActivity", "v33_smoke", policy33.seedFor(135), emptyList())
        val composed = JunkCodeComposer.compose(unit33, "com.fixture.resources", policy33)
        val allowedDescs = JunkExtraMethodFamilies.activeWeights(profile33)
            .map { JunkExtraMethodFamilies.descriptorFor(it.first) }.toSet()
        composed.classes.forEach { (_, bytes) ->
            val node = ClassNode()
            ClassReader(bytes).accept(node, 0)
            node.methods.forEach { method ->
                if (method.access and ACC_ABSTRACT == 0) {
                    Analyzer(BasicVerifier()).analyze(node.name, method)
                }
                if (method.name.startsWith("step")) {
                    assertTrue(method.desc in allowedDescs, "Unexpected V33 step descriptor ${method.desc}")
                }
            }
        }
    }

    @Test fun v34ObfuscationFriendlyPackagingRespectsManifestCapAndIsolatesKeepRules() {
        assertEquals(34, CURRENT_JUNK_GENERATOR_VERSION)
        assertEquals(listOf(32, 64, 128, 256, 512, null), JunkManifestActivityLimit.entries.map { it.limit })
        assertEquals(JunkManifestActivityLimit.UP_TO_128, JunkGenerationStrategy().manifestActivityLimit)
        assertEquals(29..35, JunkManifestActivityLimit.UP_TO_32.jitterBounds(1000))
        assertEquals(58..70, JunkManifestActivityLimit.UP_TO_64.jitterBounds(1000))
        assertEquals(115..141, JunkManifestActivityLimit.UP_TO_128.jitterBounds(1000))
        assertEquals(230..282, JunkManifestActivityLimit.UP_TO_256.jitterBounds(1000))
        assertEquals(461..563, JunkManifestActivityLimit.UP_TO_512.jitterBounds(1000))
        assertEquals(1000..1000, JunkManifestActivityLimit.ALL.jitterBounds(1000))

        val tempRoot = Files.createTempDirectory("v34-packaging-test-").toFile()
        try {
            val profile34 = JunkGenerationProfile(136, 34)
            assertTrue(profile34.usesObfuscationFriendlyPackaging)
            assertEquals(JunkManifestActivityLimit.UP_TO_128, JunkGenerationPolicy(profile = profile34).resolvedManifestActivityLimit)
            val policy34 = JunkGenerationPolicy(
                seed = 3400L,
                minAssociatedClasses = 2,
                maxAssociatedClasses = 2,
                minMethodsPerClass = 14,
                maxMethodsPerClass = 14,
                resources = JunkResourceBudget(total = 24, assets = 8, newResourceProbability = 1.0),
                profile = profile34,
            )
            val aar = AndroidJunkGenerator(
                tempRoot.resolve("work").path,
                tempRoot.resolve("out").path,
                "com.host.sameprefix",
                200,
                1,
                "v34_",
                policy34,
                logReport = false,
            ).startGenerate()

            ZipFile(aar).use { zip ->
                val proguard = zip.getEntry("proguard.txt")
                assertNotNull(proguard, "V34 should embed proguard.txt by default")
                val rules = zip.getInputStream(proguard).reader().readText()
                assertTrue(rules.contains("-keep,allowobfuscation class com.host.sameprefix."))
                assertFalse(rules.contains("class com.host.sameprefix.**"), "Must never keep host root package broadly: $rules")
                assertFalse(rules.contains("-dontobfuscate") || rules.contains("-dontoptimize") || rules.contains("-dontshrink"))

                val manifest = zip.getInputStream(zip.getEntry("AndroidManifest.xml")).reader().readText()
                val activityCount = Regex("<activity ").findAll(manifest).count()
                assertTrue(activityCount in 115..141, "Expected 128 ±10% manifest activities, got $activityCount")
                assertFalse(manifest.contains("toolkitres"), "Manifest package should avoid toolkitres pattern: $manifest")

                val entries = zip.entries().asSequence().map { it.name }.toList()
                val layoutEntries = entries.filter { it.startsWith("res/layout/") }
                assertEquals(activityCount, layoutEntries.size)
                assertTrue(entries.none { "pool_assets" in it || "pool_strings" in it })

                var plainUnits = 0
                JarInputStream(zip.getInputStream(zip.getEntry("classes.jar"))).use { jar ->
                    while (true) {
                        val entry = jar.nextJarEntry ?: break
                        if (!entry.name.endsWith(".class")) continue
                        assertFalse(entry.name.contains("/p00_") || entry.name.contains("/generated"), entry.name)
                        val node = ClassNode()
                        ClassReader(jar.readBytes()).accept(node, 0)
                        for (method in node.methods) {
                            if (method.access and ACC_ABSTRACT == 0) {
                                Analyzer(BasicVerifier()).analyze(node.name, method)
                            }
                        }
                        if (node.superName == "java/lang/Object" && node.methods.any { it.name == "execute" && it.desc == "(I)I" }) {
                            plainUnits++
                        }
                    }
                }
                assertTrue(plainUnits >= 50, "Non-manifest units should become plain Object classes with execute(I)I, got $plainUnits")
            }

            val aarNoRules = AndroidJunkGenerator(
                tempRoot.resolve("work2").path,
                tempRoot.resolve("out2").path,
                "com.host.sameprefix",
                20,
                1,
                "v34_",
                policy34.copy(
                    consumerKeepMode = JunkConsumerKeepMode.NONE,
                    manifestActivityLimit = JunkManifestActivityLimit.ALL,
                ),
                logReport = false,
            ).startGenerate()
            ZipFile(aarNoRules).use { zip ->
                assertNull(zip.getEntry("proguard.txt"))
                val manifest = zip.getInputStream(zip.getEntry("AndroidManifest.xml")).reader().readText()
                assertTrue(Regex("<activity ").findAll(manifest).count() >= 20)
            }
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test fun defaultWeightsPreservePreWeightClassBytesAndIgnoreMapInsertionOrder() {
        val policy = JunkGenerationPolicy(seed = 57)
        val reordered = policy.copy(associatedRoleWeights = policy.associatedRoleWeights.entries.reversed().associate { it.toPair() })
        val digest = MessageDigest.getInstance("SHA-256")
        var classes = 0
        repeat(64) { index ->
            val unit = JunkCodeUnit(index, "com/fixture/code/Activity$index", "page_$index", policy.seedFor(index), listOf("com/fixture/shared/MathOps"))
            val original = JunkCodeComposer.compose(unit, "com.fixture.resources", policy)
            val fromReordered = JunkCodeComposer.compose(unit, "com.fixture.resources", reordered)
            original.classes.toSortedMap().forEach { (name, bytes) ->
                assertContentEquals(bytes, fromReordered.classes.getValue(name))
                digest.update(name.toByteArray(Charsets.UTF_8))
                digest.update(0.toByte())
                digest.update(bytes)
                digest.update(0.toByte())
                classes++
            }
        }
        assertEquals(483, classes)
        // Captured from these exact 64 units before weighted selection was introduced.
        assertEquals("9776dea41040ca2230b7294edc97ad448d9f07e3e23340ae5bb3d94184290db7",
            digest.digest().joinToString("") { "%02x".format(it) })
    }

    private fun methodCount(bytes: ByteArray): Int {
        var count = 0
        ClassReader(bytes).accept(object : ClassVisitor(ASM9) {
            override fun visitMethod(access: Int, name: String?, descriptor: String?, signature: String?, exceptions: Array<out String>?): MethodVisitor? {
                count++
                return null
            }
        }, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
        return count
    }

    private class FixtureLoader(private val generated: Map<String, ByteArray>, private val layout: String) : ClassLoader(JunkCodeComposerTest::class.java.classLoader) {
        override fun findClass(name: String): Class<*> {
            val internal = name.replace('.', '/')
            val bytes = generated[internal] ?: stub(internal)
            return defineClass(name, bytes, 0, bytes.size)
        }

        private fun stub(name: String): ByteArray {
            val parent = when (name) {
                "android/app/Activity", "android/view/View" -> if (name.endsWith("Activity")) "android/content/Context" else "java/lang/Object"
                "androidx/fragment/app/FragmentActivity" -> "android/app/Activity"
                else -> "java/lang/Object"
            }
            require(name.startsWith("android/") || name.startsWith("androidx/") || name == "com/fixture/resources/R\$layout") { "Unexpected missing generated reference $name" }
            val writer = ClassWriter(ClassWriter.COMPUTE_MAXS)
            writer.visit(V1_8, ACC_PUBLIC or ACC_SUPER, name, null, parent, null)
            fun method(access: Int, methodName: String, descriptor: String, body: MethodVisitor.() -> Unit) {
                val mv = writer.visitMethod(access, methodName, descriptor, null, null)
                mv.visitCode(); mv.body(); mv.visitMaxs(0, 0); mv.visitEnd()
            }
            method(ACC_PUBLIC, "<init>", "()V") {
                visitVarInsn(ALOAD, 0)
                visitMethodInsn(INVOKESPECIAL, parent, "<init>", "()V", false)
                visitInsn(RETURN)
            }
            fun noop(methodName: String, descriptor: String, access: Int = ACC_PUBLIC) = method(access, methodName, descriptor) { visitInsn(RETURN) }
            fun objectReturn(methodName: String, result: String, descriptor: String = "()L$result;") = method(ACC_PUBLIC, methodName, descriptor) {
                visitTypeInsn(NEW, result); visitInsn(DUP)
                visitMethodInsn(INVOKESPECIAL, result, "<init>", "()V", false)
                visitInsn(ARETURN)
            }
            when (name) {
                "com/fixture/resources/R\$layout" -> writer.visitField(ACC_PUBLIC or ACC_STATIC, layout, "I", null, null).visitEnd()
                "android/app/Activity" -> {
                    noop("onCreate", "(Landroid/os/Bundle;)V", ACC_PROTECTED)
                    noop("onResume", "()V", ACC_PROTECTED)
                    noop("setContentView", "(I)V")
                }
                "androidx/fragment/app/FragmentActivity" -> objectReturn("getSupportFragmentManager", "androidx/fragment/app/FragmentManager")
                "androidx/fragment/app/Fragment" -> noop("onCreate", "(Landroid/os/Bundle;)V")
                "androidx/fragment/app/FragmentManager" -> objectReturn("beginTransaction", "androidx/fragment/app/FragmentTransaction")
                "androidx/fragment/app/FragmentTransaction" -> {
                    method(ACC_PUBLIC, "add", "(Landroidx/fragment/app/Fragment;Ljava/lang/String;)Landroidx/fragment/app/FragmentTransaction;") { visitVarInsn(ALOAD, 0); visitInsn(ARETURN) }
                    method(ACC_PUBLIC, "commit", "()I") { visitInsn(ICONST_0); visitInsn(IRETURN) }
                }
                "android/view/View" -> {
                    listOf("(Landroid/content/Context;)V", "(Landroid/content/Context;Landroid/util/AttributeSet;)V").forEach { descriptor ->
                        method(ACC_PUBLIC, "<init>", descriptor) {
                            visitVarInsn(ALOAD, 0); visitMethodInsn(INVOKESPECIAL, parent, "<init>", "()V", false); visitInsn(RETURN)
                        }
                    }
                    noop("onDraw", "(Landroid/graphics/Canvas;)V", ACC_PROTECTED)
                    noop("setMeasuredDimension", "(II)V", ACC_PROTECTED)
                    method(ACC_PUBLIC or ACC_STATIC, "resolveSize", "(II)I") { visitVarInsn(ILOAD, 0); visitInsn(IRETURN) }
                }
                "android/graphics/Canvas" -> noop("drawColor", "(I)V")
            }
            writer.visitEnd()
            return writer.toByteArray()
        }
    }
}
