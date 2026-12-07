package org.tool.kit.data.generator

import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes.AALOAD
import org.objectweb.asm.Opcodes.AASTORE
import org.objectweb.asm.Opcodes.BALOAD
import org.objectweb.asm.Opcodes.BASTORE
import org.objectweb.asm.Opcodes.FALOAD
import org.objectweb.asm.Opcodes.IALOAD
import org.objectweb.asm.Opcodes.IASTORE
import org.objectweb.asm.Opcodes.TABLESWITCH
import kotlin.random.Random

/**
 * Sixteen minSdk-21 compatible, API-disjoint, signature-disjoint `step#` method families
 * paired with Latin-orthogonal sparse routing so each V30 profile activates only four
 * method families (three new families plus one classic kind).
 */
internal object JunkExtraMethodFamilies {
    internal const val CLASSIC_KIND_COUNT = 7
    internal const val NEW_FAMILY_COUNT = 16
    internal const val TOTAL_KIND_COUNT = CLASSIC_KIND_COUNT + NEW_FAMILY_COUNT
    internal const val V31_TOTAL_KIND_COUNT = 36
    internal const val V32_TOTAL_KIND_COUNT = 52

    private val descriptors = arrayOf(
        "(DD)D",                       // 7: F0 StrictMath / Double
        "(FF)F",                       // 8: F1 Float / Math(float)
        "([I)I",                       // 9: F2 int[] / Arrays / Integer bits
        "([B)J",                       // 10: F3 byte[] / CRC32 / Adler32
        "(IJ)I",                       // 11: F4 BitSet
        "(IIJ)I",                      // 12: F5 ByteBuffer (indexed ops only)
        "(JJ)J",                       // 13: F6 BigInteger
        "(JI)D",                       // 14: F7 BigDecimal
        "(Ljava/util/Map;I)I",         // 15: F8 LinkedHashMap / Map
        "(Ljava/util/Set;)I",          // 16: F9 TreeSet / Set
        "(Ljava/util/Collection;)I",   // 17: F10 ArrayDeque / PriorityQueue / Collection
        "([C)I",                       // 18: F11 char[] / StringBuffer / StringTokenizer
        "([S)I",                       // 19: F12 short[] / Short
        "([J)J",                       // 20: F13 long[] / Long bits
        "([D)D",                       // 21: F14 double[] / Math(double)
        "(Ljava/util/Vector;)I",       // 22: F15 Vector / Stack / Collections
        "(III)I",                      // 23: R0 AtomicInteger + tableswitch/iinc
        "(IIII)I",                     // 24: R1 IntBuffer + lookupswitch/bitwise
        "(IZ)I",                       // 25: R2 AtomicBoolean + branch loop
        "(IIZ)I",                      // 26: R3 ShortBuffer + idiv/irem loop
        "(SS)I",                       // 27: R4 Byte / boolean[] + i2s/i2b/switch
        "(BB)I",                       // 28: R5 Properties + bitwise shift loop
        "(CC)I",                       // 29: R6 CharBuffer + i2c/narrow loop
        "(DDD)D",                      // 30: R7 DoubleBuffer + pure D* arithmetic
        "(FFF)F",                      // 31: R8 FloatBuffer + pure F* arithmetic
        "(DF)D",                       // 32: R9 StrictMath(sinh/cosh/expm1/log1p/atan2) + D/F
        "([F)F",                       // 33: R10 float[] + StrictMath(float) + FALOAD
        "(JJJ)J",                      // 34: R11 AtomicLong + LongBuffer + pure L* arithmetic
        "(JJI)J",                      // 35: R12 UUID + Random + pure long bit/shift
        "(IIIZ)I",                     // 36: AtomicIntegerArray + TABLESWITCH/IINC
        "(IJI)I",                      // 37: AtomicLongArray + bit-shift loop
        "(IIIB)I",                     // 38: ByteOrder + Integer bits + bit-shift loop
        "(ICI)I",                      // 39: Character + bit-shift loop
        "(ISI)I",                      // 40: Short + bit-shift loop
        "(DDI)D",                      // 41: StrictMath double + pure D* loop
        "(FFI)F",                      // 42: Math float + pure F* loop
        "(JZZ)J",                      // 43: Long + pure L* loop
        "([I[I)I",                     // 44: int[] + Arrays + IALOAD/IASTORE
        "([ZI)I",                      // 45: boolean[] + Arrays + BALOAD/BASTORE
        "([Ljava/lang/String;)I",      // 46: String[] + Arrays + AALOAD/AASTORE
        "([Ljava/lang/Object;)I",      // 47: Object[] + System.arraycopy + Collections
        "(Ljava/util/Queue;)I",        // 48: Queue + LinkedList + Iterator
        "(Ljava/lang/Number;)I",       // 49: Number + AtomicReference
        "(Ljava/lang/CharSequence;)I", // 50: CharSequence + StringWriter
        "(Ljava/util/Locale;)I",       // 51: Locale + TimeZone
    )

    // Four opcode-distinct 7-family regimes for V31 (28 unique families total).
    internal val opcodeRegimes: Array<IntArray> = arrayOf(
        intArrayOf(23, 24, 25, 26, 27, 28, 29), // Regime 0: int / switch / iinc / branches
        intArrayOf(7, 8, 21, 30, 31, 32, 33),   // Regime 1: double / float arithmetic
        intArrayOf(9, 10, 18, 19, 20, 34, 35),  // Regime 2: long / primitive arrays
        intArrayOf(11, 12, 13, 14, 15, 16, 17), // Regime 3: object / collection / zip APIs
    )

    // Nine orthogonal 5-family opcode regimes for V32 (45 unique families total).
    internal val v32OpcodeRegimes: Array<IntArray> = arrayOf(
        intArrayOf(23, 24, 25, 26, 36), // R0: INT_SWITCH_IINC
        intArrayOf(28, 37, 38, 39, 40), // R1: INT_BIT_SHIFT
        intArrayOf(7, 14, 21, 30, 41),  // R2: DOUBLE_ARITH
        intArrayOf(8, 31, 32, 33, 42),  // R3: FLOAT_ARITH
        intArrayOf(13, 20, 34, 35, 43), // R4: LONG_ARITH
        intArrayOf(10, 18, 19, 27, 29), // R5: NARROW_CONV_ARRAY
        intArrayOf(9, 44, 45, 46, 47),  // R6: INT_OBJ_ARRAY
        intArrayOf(15, 16, 17, 22, 48), // R7: COLLECTION_ITER
        intArrayOf(11, 12, 49, 50, 51), // R8: BUFFER_UTIL
    )

    // Sixty-four peak-balanced triples (role*16 + program*4 + calls) across 9 distinct regimes:
    // Every pair shares <= 1 family and <= 2 regimes (all 64 unordered regime triples are distinct),
    // and no pair combines a shared family + 2-regime overlap with matching primaryType or role.
    private val v33RegimeTriples: Array<IntArray> = arrayOf(
        // role = 0 (MODELS)
        intArrayOf(41, 33, 47), intArrayOf(37, 34, 32), intArrayOf(36, 8, 15), intArrayOf(17, 14, 27),
        intArrayOf(51, 29, 30), intArrayOf(48, 29, 24), intArrayOf(16, 19, 46), intArrayOf(44, 42, 11),
        intArrayOf(22, 13, 23), intArrayOf(9, 31, 25), intArrayOf(11, 22, 28), intArrayOf(20, 19, 49),
        intArrayOf(43, 12, 39), intArrayOf(49, 21, 37), intArrayOf(26, 45, 17), intArrayOf(38, 26, 50),
        // role = 1 (RULES)
        intArrayOf(14, 31, 38), intArrayOf(7, 39, 18), intArrayOf(23, 28, 30), intArrayOf(12, 16, 33),
        intArrayOf(30, 13, 46), intArrayOf(23, 32, 49), intArrayOf(31, 48, 43), intArrayOf(21, 44, 26),
        intArrayOf(32, 27, 47), intArrayOf(25, 51, 35), intArrayOf(40, 8, 46), intArrayOf(34, 17, 9),
        intArrayOf(15, 20, 18), intArrayOf(45, 37, 29), intArrayOf(7, 36, 43), intArrayOf(11, 34, 41),
        // role = 2 (COLLECTIONS)
        intArrayOf(19, 8, 21), intArrayOf(40, 35, 21), intArrayOf(47, 48, 49), intArrayOf(20, 16, 14),
        intArrayOf(18, 31, 50), intArrayOf(27, 36, 11), intArrayOf(19, 26, 40), intArrayOf(29, 42, 35),
        intArrayOf(44, 15, 38), intArrayOf(46, 24, 51), intArrayOf(50, 45, 7), intArrayOf(42, 39, 17),
        intArrayOf(10, 41, 25), intArrayOf(28, 33, 10), intArrayOf(14, 23, 12), intArrayOf(32, 22, 7),
        // role = 3 (CONFIGURATION)
        intArrayOf(16, 25, 37), intArrayOf(15, 51, 21), intArrayOf(33, 26, 34), intArrayOf(13, 38, 27),
        intArrayOf(9, 19, 12), intArrayOf(24, 20, 28), intArrayOf(41, 40, 48), intArrayOf(35, 17, 50),
        intArrayOf(18, 45, 23), intArrayOf(45, 31, 20), intArrayOf(39, 36, 47), intArrayOf(28, 14, 9),
        intArrayOf(39, 22, 10), intArrayOf(10, 44, 43), intArrayOf(8, 13, 51), intArrayOf(42, 24, 30),
    )

    // Sixty-four balanced triples (role*16 + program*4 + calls) across 9 distinct regimes:
    // Every pair shares <= 1 family and <= 2 regimes (all 64 unordered regime triples are distinct).
    private val v32RegimeTriples: Array<IntArray> = arrayOf(
        // role = 0 (MODELS)
        intArrayOf(21, 10, 16), intArrayOf(36, 14, 27), intArrayOf(26, 8, 19), intArrayOf(25, 47, 50),
        intArrayOf(13, 18, 12), intArrayOf(30, 17, 49), intArrayOf(24, 37, 20), intArrayOf(41, 13, 9),
        intArrayOf(39, 43, 22), intArrayOf(23, 15, 51), intArrayOf(42, 46, 11), intArrayOf(34, 42, 48),
        intArrayOf(31, 35, 29), intArrayOf(33, 28, 45), intArrayOf(7, 38, 12), intArrayOf(32, 17, 40),
        // role = 1 (RULES)
        intArrayOf(26, 40, 46), intArrayOf(21, 36, 33), intArrayOf(35, 10, 48), intArrayOf(24, 31, 49),
        intArrayOf(37, 30, 44), intArrayOf(29, 13, 45), intArrayOf(40, 51, 19), intArrayOf(23, 39, 41),
        intArrayOf(44, 22, 12), intArrayOf(15, 20, 47), intArrayOf(32, 16, 50), intArrayOf(38, 14, 34),
        intArrayOf(25, 18, 11), intArrayOf(28, 7, 8), intArrayOf(42, 43, 47), intArrayOf(9, 27, 17),
        // role = 2 (COLLECTIONS)
        intArrayOf(25, 38, 42), intArrayOf(43, 36, 12), intArrayOf(35, 30, 11), intArrayOf(28, 9, 49),
        intArrayOf(14, 18, 46), intArrayOf(14, 31, 15), intArrayOf(34, 27, 24), intArrayOf(41, 33, 50),
        intArrayOf(8, 44, 16), intArrayOf(21, 24, 47), intArrayOf(23, 45, 17), intArrayOf(37, 13, 10),
        intArrayOf(50, 19, 22), intArrayOf(8, 20, 51), intArrayOf(39, 29, 32), intArrayOf(26, 7, 48),
        // role = 3 (CONFIGURATION)
        intArrayOf(7, 29, 11), intArrayOf(8, 37, 12), intArrayOf(17, 18, 33), intArrayOf(25, 28, 15),
        intArrayOf(21, 37, 22), intArrayOf(24, 29, 44), intArrayOf(26, 20, 16), intArrayOf(48, 38, 46),
        intArrayOf(39, 34, 50), intArrayOf(40, 44, 35), intArrayOf(36, 32, 9), intArrayOf(23, 31, 13),
        intArrayOf(41, 43, 19), intArrayOf(14, 45, 51), intArrayOf(30, 42, 27), intArrayOf(10, 47, 49),
    )

    // Sixty-four balanced triples (role*16 + program*4 + calls) across 3 distinct regimes:
    // Regime 0 is never placed in slot 0..1, and any two distinct rows share <= 1 family.
    private val v31SteinerTriples: Array<IntArray> = arrayOf(
        // role = 0 (MODELS)
        intArrayOf(11, 19, 25), intArrayOf(30, 20, 28), intArrayOf(35, 31, 27), intArrayOf(18, 13, 23),
        intArrayOf(8, 12, 26), intArrayOf(14, 21, 34), intArrayOf(9, 16, 33), intArrayOf(32, 15, 29),
        intArrayOf(17, 10, 7), intArrayOf(15, 8, 24), intArrayOf(32, 17, 34), intArrayOf(33, 11, 35),
        intArrayOf(7, 14, 20), intArrayOf(16, 31, 28), intArrayOf(10, 12, 21), intArrayOf(30, 9, 25),
        // role = 1 (RULES)
        intArrayOf(19, 12, 23), intArrayOf(13, 35, 24), intArrayOf(15, 18, 27), intArrayOf(31, 14, 29),
        intArrayOf(32, 16, 26), intArrayOf(9, 11, 28), intArrayOf(20, 17, 33), intArrayOf(34, 7, 25),
        intArrayOf(10, 30, 24), intArrayOf(13, 8, 29), intArrayOf(19, 21, 27), intArrayOf(33, 18, 26),
        intArrayOf(30, 14, 23), intArrayOf(15, 21, 28), intArrayOf(34, 12, 31), intArrayOf(35, 8, 25),
        // role = 2 (COLLECTIONS)
        intArrayOf(32, 20, 24), intArrayOf(11, 7, 27), intArrayOf(16, 19, 29), intArrayOf(9, 13, 26),
        intArrayOf(31, 17, 18), intArrayOf(14, 10, 8), intArrayOf(35, 21, 23), intArrayOf(33, 34, 15),
        intArrayOf(12, 18, 28), intArrayOf(30, 11, 26), intArrayOf(13, 32, 25), intArrayOf(16, 7, 24),
        intArrayOf(9, 17, 23), intArrayOf(20, 12, 27), intArrayOf(10, 33, 29), intArrayOf(15, 19, 31),
        // role = 3 (CONFIGURATION)
        intArrayOf(18, 21, 29), intArrayOf(17, 8, 19), intArrayOf(10, 32, 28), intArrayOf(13, 30, 27),
        intArrayOf(16, 20, 23), intArrayOf(14, 9, 24), intArrayOf(35, 7, 26), intArrayOf(11, 34, 8),
        intArrayOf(10, 15, 25), intArrayOf(12, 33, 25), intArrayOf(11, 20, 31), intArrayOf(19, 7, 28),
        intArrayOf(17, 30, 29), intArrayOf(32, 14, 18), intArrayOf(16, 34, 27), intArrayOf(21, 11, 24),
    )

    internal fun descriptorFor(kind: Int): String {
        require(kind in CLASSIC_KIND_COUNT until V32_TOTAL_KIND_COUNT) { "Invalid expanded kind: $kind" }
        return descriptors[kind - CLASSIC_KIND_COUNT]
    }

    internal fun regimeForKind(kind: Int): Int = opcodeRegimes.indexOfFirst { kind in it }

    internal fun v32RegimeForKind(kind: Int): Int = v32OpcodeRegimes.indexOfFirst { kind in it }

    internal fun activeWeights(profile: JunkGenerationProfile): List<Pair<Int, Int>> {
        val r = profile.roles.ordinal
        val i = profile.input.ordinal
        val p = profile.program.ordinal
        if (profile.usesPeakBalancedRegimeTable) {
            val row = v33RegimeTriples[r * 16 + p * 4 + profile.calls.ordinal]
            return listOf(row[0] to 12, row[1] to 10, row[2] to 10)
        }
        if (profile.usesExpandedOpcodeRegimes) {
            val row = v32RegimeTriples[r * 16 + p * 4 + profile.calls.ordinal]
            return listOf(row[0] to 12, row[1] to 10, row[2] to 10)
        }
        if (profile.usesOpcodeRegimeExtraMethods) {
            val row = v31SteinerTriples[r * 16 + p * 4 + profile.calls.ordinal]
            return listOf(row[0] to 12, row[1] to 10, row[2] to 10)
        }
        val f1 = r * 4 + p
        val f2 = ((r + i + 1) % 4) * 4 + ((p + 1 + (i % 2)) % 4)
        val f3 = ((r + i + 2) % 4) * 4 + ((p + 3 - (i % 2)) % 4)
        val classic = (r * 2 + p + i) % CLASSIC_KIND_COUNT
        return listOf(
            (CLASSIC_KIND_COUNT + f1) to 12,
            (CLASSIC_KIND_COUNT + f2) to 9,
            (CLASSIC_KIND_COUNT + f3) to 7,
            classic to 4,
        )
    }

    internal fun selectKind(random: Random, profile: JunkGenerationProfile): Int {
        val weights = activeWeights(profile)
        var remaining = random.nextInt(weights.sumOf { it.second })
        for ((kind, weight) in weights) {
            remaining -= weight
            if (remaining < 0) return kind
        }
        return weights.last().first
    }

    internal fun emit(
        writer: ClassWriter,
        name: String,
        kind: Int,
        random: Random,
        policy: JunkGenerationPolicy,
    ) {
        when (kind) {
            7 -> doubleStrictMathMethod(writer, name, random, policy)
            8 -> floatMathMethod(writer, name, random, policy)
            9 -> intArrayMethod(writer, name, random, policy)
            10 -> byteChecksumMethod(writer, name, random, policy)
            11 -> bitSetMethod(writer, name, random, policy)
            12 -> byteBufferMethod(writer, name, random, policy)
            13 -> bigIntegerMethod(writer, name, random, policy)
            14 -> bigDecimalMethod(writer, name, random, policy)
            15 -> linkedHashMapMethod(writer, name, random, policy)
            16 -> treeSetMethod(writer, name, random, policy)
            17 -> queueCollectionMethod(writer, name, random, policy)
            18 -> charBufferMethod(writer, name, random, policy)
            19 -> shortArrayMethod(writer, name, random, policy)
            20 -> longArrayMethod(writer, name, random, policy)
            21 -> doubleArrayMathMethod(writer, name, random, policy)
            22 -> vectorStackMethod(writer, name, random, policy)
            23 -> atomicIntSwitchMethod(writer, name, random, policy)
            24 -> intBufferSwitchMethod(writer, name, random, policy)
            25 -> atomicBoolBranchMethod(writer, name, random, policy)
            26 -> shortBufferDivMethod(writer, name, random, policy)
            27 -> byteFlagArraySwitchMethod(writer, name, random, policy)
            28 -> propertiesBitwiseMethod(writer, name, random, policy)
            29 -> charBufferLookupMethod(writer, name, random, policy)
            30 -> doubleBufferArithmeticMethod(writer, name, random, policy)
            31 -> floatBufferArithmeticMethod(writer, name, random, policy)
            32 -> strictMathHyperbolicMethod(writer, name, random, policy)
            33 -> floatArrayStrictMathMethod(writer, name, random, policy)
            34 -> atomicLongBufferMethod(writer, name, random, policy)
            35 -> uuidRandomLongMethod(writer, name, random, policy)
            36 -> atomicIntArraySwitchMethod(writer, name, random, policy)
            37 -> atomicLongArrayShiftMethod(writer, name, random, policy)
            38 -> byteOrderBitShiftMethod(writer, name, random, policy)
            39 -> charDigitBitShiftMethod(writer, name, random, policy)
            40 -> shortReverseBitShiftMethod(writer, name, random, policy)
            41 -> strictMathRootsDoubleMethod(writer, name, random, policy)
            42 -> mathCopySignFloatMethod(writer, name, random, policy)
            43 -> longBitOrderArithmeticMethod(writer, name, random, policy)
            44 -> twoIntArraysMethod(writer, name, random, policy)
            45 -> booleanArrayMethod(writer, name, random, policy)
            46 -> stringArrayMethod(writer, name, random, policy)
            47 -> objectArrayCopyMethod(writer, name, random, policy)
            48 -> queueLinkedListMethod(writer, name, random, policy)
            49 -> numberAtomicRefMethod(writer, name, random, policy)
            50 -> charSeqStringWriterMethod(writer, name, random, policy)
            51 -> localeTimeZoneMethod(writer, name, random, policy)
            else -> error("Unsupported expanded method family kind: $kind")
        }
    }

}
