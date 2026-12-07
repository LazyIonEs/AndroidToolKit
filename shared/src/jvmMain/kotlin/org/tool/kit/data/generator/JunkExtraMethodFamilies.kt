package org.tool.kit.data.generator

import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes.AALOAD
import org.objectweb.asm.Opcodes.AASTORE
import org.objectweb.asm.Opcodes.ACC_PUBLIC
import org.objectweb.asm.Opcodes.ACONST_NULL
import org.objectweb.asm.Opcodes.ALOAD
import org.objectweb.asm.Opcodes.ANEWARRAY
import org.objectweb.asm.Opcodes.ARRAYLENGTH
import org.objectweb.asm.Opcodes.ASTORE
import org.objectweb.asm.Opcodes.BALOAD
import org.objectweb.asm.Opcodes.BASTORE
import org.objectweb.asm.Opcodes.BIPUSH
import org.objectweb.asm.Opcodes.CALOAD
import org.objectweb.asm.Opcodes.CASTORE
import org.objectweb.asm.Opcodes.CHECKCAST
import org.objectweb.asm.Opcodes.D2F
import org.objectweb.asm.Opcodes.D2I
import org.objectweb.asm.Opcodes.DADD
import org.objectweb.asm.Opcodes.DALOAD
import org.objectweb.asm.Opcodes.DASTORE
import org.objectweb.asm.Opcodes.DCMPG
import org.objectweb.asm.Opcodes.DCMPL
import org.objectweb.asm.Opcodes.DCONST_0
import org.objectweb.asm.Opcodes.DCONST_1
import org.objectweb.asm.Opcodes.DDIV
import org.objectweb.asm.Opcodes.DMUL
import org.objectweb.asm.Opcodes.DNEG
import org.objectweb.asm.Opcodes.DREM
import org.objectweb.asm.Opcodes.DRETURN
import org.objectweb.asm.Opcodes.DSTORE
import org.objectweb.asm.Opcodes.DSUB
import org.objectweb.asm.Opcodes.DLOAD
import org.objectweb.asm.Opcodes.DUP
import org.objectweb.asm.Opcodes.DUP2
import org.objectweb.asm.Opcodes.F2D
import org.objectweb.asm.Opcodes.F2I
import org.objectweb.asm.Opcodes.FADD
import org.objectweb.asm.Opcodes.FALOAD
import org.objectweb.asm.Opcodes.FASTORE
import org.objectweb.asm.Opcodes.FCMPG
import org.objectweb.asm.Opcodes.FCMPL
import org.objectweb.asm.Opcodes.FCONST_0
import org.objectweb.asm.Opcodes.FCONST_1
import org.objectweb.asm.Opcodes.FDIV
import org.objectweb.asm.Opcodes.FLOAD
import org.objectweb.asm.Opcodes.FMUL
import org.objectweb.asm.Opcodes.FNEG
import org.objectweb.asm.Opcodes.FREM
import org.objectweb.asm.Opcodes.FRETURN
import org.objectweb.asm.Opcodes.FSTORE
import org.objectweb.asm.Opcodes.FSUB
import org.objectweb.asm.Opcodes.GETSTATIC
import org.objectweb.asm.Opcodes.GOTO
import org.objectweb.asm.Opcodes.I2B
import org.objectweb.asm.Opcodes.I2C
import org.objectweb.asm.Opcodes.I2D
import org.objectweb.asm.Opcodes.I2F
import org.objectweb.asm.Opcodes.I2L
import org.objectweb.asm.Opcodes.I2S
import org.objectweb.asm.Opcodes.IADD
import org.objectweb.asm.Opcodes.IALOAD
import org.objectweb.asm.Opcodes.IAND
import org.objectweb.asm.Opcodes.IASTORE
import org.objectweb.asm.Opcodes.ICONST_0
import org.objectweb.asm.Opcodes.ICONST_1
import org.objectweb.asm.Opcodes.ICONST_2
import org.objectweb.asm.Opcodes.ICONST_3
import org.objectweb.asm.Opcodes.ICONST_4
import org.objectweb.asm.Opcodes.ICONST_5
import org.objectweb.asm.Opcodes.ICONST_M1
import org.objectweb.asm.Opcodes.IDIV
import org.objectweb.asm.Opcodes.IFEQ
import org.objectweb.asm.Opcodes.IFGE
import org.objectweb.asm.Opcodes.IFGT
import org.objectweb.asm.Opcodes.IFLE
import org.objectweb.asm.Opcodes.IFLT
import org.objectweb.asm.Opcodes.IFNE
import org.objectweb.asm.Opcodes.IFNONNULL
import org.objectweb.asm.Opcodes.IFNULL
import org.objectweb.asm.Opcodes.IF_ICMPEQ
import org.objectweb.asm.Opcodes.IF_ICMPGE
import org.objectweb.asm.Opcodes.IF_ICMPGT
import org.objectweb.asm.Opcodes.IF_ICMPLE
import org.objectweb.asm.Opcodes.IF_ICMPLT
import org.objectweb.asm.Opcodes.IF_ICMPNE
import org.objectweb.asm.Opcodes.ILOAD
import org.objectweb.asm.Opcodes.IMUL
import org.objectweb.asm.Opcodes.INEG
import org.objectweb.asm.Opcodes.INSTANCEOF
import org.objectweb.asm.Opcodes.INVOKEINTERFACE
import org.objectweb.asm.Opcodes.INVOKESPECIAL
import org.objectweb.asm.Opcodes.INVOKESTATIC
import org.objectweb.asm.Opcodes.INVOKEVIRTUAL
import org.objectweb.asm.Opcodes.IOR
import org.objectweb.asm.Opcodes.IREM
import org.objectweb.asm.Opcodes.IRETURN
import org.objectweb.asm.Opcodes.ISHL
import org.objectweb.asm.Opcodes.ISHR
import org.objectweb.asm.Opcodes.ISTORE
import org.objectweb.asm.Opcodes.ISUB
import org.objectweb.asm.Opcodes.IUSHR
import org.objectweb.asm.Opcodes.IXOR
import org.objectweb.asm.Opcodes.L2I
import org.objectweb.asm.Opcodes.LADD
import org.objectweb.asm.Opcodes.LALOAD
import org.objectweb.asm.Opcodes.LAND
import org.objectweb.asm.Opcodes.LASTORE
import org.objectweb.asm.Opcodes.LCMP
import org.objectweb.asm.Opcodes.LCONST_0
import org.objectweb.asm.Opcodes.LCONST_1
import org.objectweb.asm.Opcodes.LDIV
import org.objectweb.asm.Opcodes.LLOAD
import org.objectweb.asm.Opcodes.LMUL
import org.objectweb.asm.Opcodes.LNEG
import org.objectweb.asm.Opcodes.LOOKUPSWITCH
import org.objectweb.asm.Opcodes.LOR
import org.objectweb.asm.Opcodes.LREM
import org.objectweb.asm.Opcodes.LRETURN
import org.objectweb.asm.Opcodes.LSHL
import org.objectweb.asm.Opcodes.LSHR
import org.objectweb.asm.Opcodes.LSTORE
import org.objectweb.asm.Opcodes.LSUB
import org.objectweb.asm.Opcodes.LUSHR
import org.objectweb.asm.Opcodes.LXOR
import org.objectweb.asm.Opcodes.NEW
import org.objectweb.asm.Opcodes.NEWARRAY
import org.objectweb.asm.Opcodes.POP
import org.objectweb.asm.Opcodes.POP2
import org.objectweb.asm.Opcodes.SALOAD
import org.objectweb.asm.Opcodes.SASTORE
import org.objectweb.asm.Opcodes.SIPUSH
import org.objectweb.asm.Opcodes.SWAP
import org.objectweb.asm.Opcodes.TABLESWITCH
import org.objectweb.asm.Opcodes.T_BOOLEAN
import org.objectweb.asm.Opcodes.T_BYTE
import org.objectweb.asm.Opcodes.T_CHAR
import org.objectweb.asm.Opcodes.T_DOUBLE
import org.objectweb.asm.Opcodes.T_FLOAT
import org.objectweb.asm.Opcodes.T_INT
import org.objectweb.asm.Opcodes.T_LONG
import org.objectweb.asm.Opcodes.T_SHORT
import org.tool.kit.data.generator.JunkGenerationProfile.Input
import org.tool.kit.data.generator.JunkGenerationProfile.Program
import org.tool.kit.data.generator.JunkGenerationProfile.Roles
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

    private fun stepCount(random: Random, policy: JunkGenerationPolicy): Int {
        val budget = minOf(policy.maxMethodOperations, 9).coerceAtLeast(1)
        val minSteps = minOf(4, budget)
        return random.nextInt(minSteps, budget + 1)
    }

    private fun MethodVisitor.boxInt() {
        visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;", false)
    }

    private fun MethodVisitor.unboxNullableInt(fallback: Int) {
        val present = Label()
        val done = Label()
        visitInsn(DUP)
        visitJumpInsn(IFNONNULL, present)
        visitInsn(POP)
        visitLdcInsn(fallback)
        visitJumpInsn(GOTO, done)
        visitLabel(present)
        visitTypeInsn(CHECKCAST, "java/lang/Integer")
        visitMethodInsn(INVOKEVIRTUAL, "java/lang/Integer", "intValue", "()I", false)
        visitLabel(done)
    }

    /** Allocates a bounded working primitive copy in `4..maxLen` elements without mutating `sourceSlot`. */
    private fun MethodVisitor.copyBoundedArray(
        sourceSlot: Int,
        destSlot: Int,
        arrayDesc: String,
        newArrayType: Int,
        maxLen: Int,
        emitDefaultElement: MethodVisitor.(index: Int) -> Unit,
    ) {
        val hasSource = Label()
        val lenBounded = Label()
        val lenReady = Label()
        val copyReady = Label()

        visitVarInsn(ALOAD, sourceSlot)
        visitJumpInsn(IFNONNULL, hasSource)
        visitLdcInsn(8)
        visitIntInsn(NEWARRAY, newArrayType)
        visitVarInsn(ASTORE, destSlot)
        for (idx in 0 until 4) {
            visitVarInsn(ALOAD, destSlot)
            visitLdcInsn(idx)
            emitDefaultElement(idx)
        }
        visitJumpInsn(GOTO, copyReady)

        visitLabel(hasSource)
        visitVarInsn(ALOAD, sourceSlot)
        visitInsn(org.objectweb.asm.Opcodes.ARRAYLENGTH)
        visitInsn(DUP)
        visitLdcInsn(maxLen)
        visitJumpInsn(IF_ICMPLE, lenBounded)
        visitInsn(POP)
        visitLdcInsn(maxLen)
        visitLabel(lenBounded)
        visitInsn(DUP)
        visitLdcInsn(4)
        visitJumpInsn(IF_ICMPGE, lenReady)
        visitInsn(POP)
        visitLdcInsn(4)
        visitLabel(lenReady)
        visitVarInsn(ALOAD, sourceSlot)
        // Stack: [len, source] -> swap needed for Arrays.copyOf(source, len)
        visitInsn(org.objectweb.asm.Opcodes.SWAP)
        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "copyOf", "($arrayDesc" + "I)$arrayDesc", false)
        visitVarInsn(ASTORE, destSlot)
        visitLabel(copyReady)
    }

    // -------------------------------------------------------------------------
    // 4-axis opcode-unique profile stamps (distinct opcodes per level)
    // -------------------------------------------------------------------------

    private fun MethodVisitor.emitProfileIntStamp(profile: JunkGenerationProfile) {
        when (profile.roles) {
            Roles.MODELS -> { visitInsn(ICONST_1); visitInsn(IADD) }
            Roles.RULES -> { visitInsn(ICONST_1); visitInsn(ISUB) }
            Roles.COLLECTIONS -> { visitInsn(ICONST_1); visitInsn(IOR) }
            Roles.CONFIGURATION -> { visitInsn(ICONST_1); visitInsn(IXOR) }
        }
        when (profile.input) {
            Input.INTEGER -> { visitInsn(ICONST_1); visitInsn(ISHL) }
            Input.PAIR -> { visitInsn(ICONST_1); visitInsn(ISHR) }
            Input.WIDE -> { visitInsn(ICONST_1); visitInsn(IUSHR) }
            Input.TEXT -> { visitInsn(ICONST_1); visitInsn(IAND) }
        }
        when (profile.calls) {
            JunkGenerationProfile.Calls.FAN_OUT -> visitInsn(I2S)
            JunkGenerationProfile.Calls.CHAIN -> visitInsn(I2C)
            JunkGenerationProfile.Calls.PAIRS -> visitInsn(I2B)
            JunkGenerationProfile.Calls.TREE -> visitInsn(INEG)
        }
        when (profile.program) {
            Program.ARITHMETIC -> { visitInsn(I2B); visitInsn(I2S) }
            Program.BRANCHING -> { visitInsn(DUP); visitInsn(IADD) }
            Program.ACCUMULATION -> { visitInsn(ICONST_2); visitInsn(IMUL) }
            Program.TEXT -> { visitInsn(DUP); visitInsn(ICONST_1); visitInsn(IUSHR); visitInsn(IXOR) }
        }
    }

    private fun MethodVisitor.emitProfileLongStamp(profile: JunkGenerationProfile) {
        when (profile.roles) {
            Roles.MODELS -> { visitInsn(LCONST_1); visitInsn(LADD) }
            Roles.RULES -> { visitInsn(LCONST_1); visitInsn(LSUB) }
            Roles.COLLECTIONS -> { visitInsn(LCONST_1); visitInsn(LOR) }
            Roles.CONFIGURATION -> { visitInsn(LCONST_1); visitInsn(LXOR) }
        }
        when (profile.input) {
            Input.INTEGER -> { visitInsn(ICONST_1); visitInsn(LSHL) }
            Input.PAIR -> { visitInsn(ICONST_1); visitInsn(LSHR) }
            Input.WIDE -> { visitInsn(ICONST_1); visitInsn(LUSHR) }
            Input.TEXT -> { visitInsn(LCONST_1); visitInsn(LAND) }
        }
        when (profile.calls) {
            JunkGenerationProfile.Calls.FAN_OUT -> visitInsn(LNEG)
            JunkGenerationProfile.Calls.CHAIN -> { visitInsn(DUP2); visitInsn(LADD) }
            JunkGenerationProfile.Calls.PAIRS -> { visitInsn(L2I); visitInsn(I2L) }
            JunkGenerationProfile.Calls.TREE -> { visitInsn(DUP2); visitInsn(LCONST_1); visitInsn(LADD); visitInsn(LXOR) }
        }
        when (profile.program) {
            Program.ARITHMETIC -> { visitInsn(LCONST_1); visitInsn(LSUB); visitInsn(LNEG) }
            Program.BRANCHING -> { visitInsn(ICONST_2); visitInsn(LSHL) }
            Program.ACCUMULATION -> { visitInsn(ICONST_2); visitInsn(LUSHR) }
            Program.TEXT -> { visitInsn(LCONST_1); visitInsn(LOR); visitInsn(LCONST_1); visitInsn(LADD) }
        }
    }

    private fun MethodVisitor.emitProfileDoubleStamp(profile: JunkGenerationProfile) {
        when (profile.roles) {
            Roles.MODELS -> { visitInsn(DCONST_1); visitInsn(DADD) }
            Roles.RULES -> { visitInsn(DCONST_1); visitInsn(DSUB) }
            Roles.COLLECTIONS -> visitInsn(DNEG)
            Roles.CONFIGURATION -> { visitInsn(DUP2); visitInsn(DADD) }
        }
        when (profile.input) {
            Input.INTEGER -> { visitInsn(DCONST_0); visitInsn(DADD) }
            Input.PAIR -> { visitInsn(DCONST_1); visitInsn(DADD); visitInsn(DNEG) }
            Input.WIDE -> { visitInsn(DCONST_1); visitInsn(DSUB); visitInsn(DNEG) }
            Input.TEXT -> { visitInsn(DCONST_1); visitInsn(DMUL) }
        }
        when (profile.calls) {
            JunkGenerationProfile.Calls.FAN_OUT -> { visitInsn(DNEG); visitInsn(DCONST_1); visitInsn(DADD) }
            JunkGenerationProfile.Calls.CHAIN -> { visitInsn(DCONST_1); visitInsn(DSUB); visitInsn(DCONST_1); visitInsn(DADD) }
            JunkGenerationProfile.Calls.PAIRS -> { visitInsn(DUP2); visitInsn(DCONST_0); visitInsn(DADD); visitInsn(DSUB); visitInsn(DCONST_1); visitInsn(DADD) }
            JunkGenerationProfile.Calls.TREE -> { visitInsn(DCONST_1); visitInsn(DADD); visitInsn(DCONST_1); visitInsn(DSUB) }
        }
        when (profile.program) {
            Program.ARITHMETIC -> { visitInsn(DCONST_1); visitInsn(DADD); visitInsn(DCONST_1); visitInsn(DADD) }
            Program.BRANCHING -> { visitInsn(DNEG); visitInsn(DNEG) }
            Program.ACCUMULATION -> { visitInsn(DCONST_0); visitInsn(DSUB) }
            Program.TEXT -> if (profile.usesOpcodeRegimeExtraMethods) {
                visitInsn(DCONST_1); visitInsn(DMUL); visitInsn(DNEG)
            } else {
                visitInsn(DCONST_1); visitInsn(DSUB)
            }
        }
    }

    private fun MethodVisitor.emitProfileFloatStamp(profile: JunkGenerationProfile) {
        when (profile.roles) {
            Roles.MODELS -> { visitInsn(FCONST_1); visitInsn(FADD) }
            Roles.RULES -> { visitInsn(FCONST_1); visitInsn(FSUB) }
            Roles.COLLECTIONS -> visitInsn(FNEG)
            Roles.CONFIGURATION -> { visitInsn(DUP); visitInsn(FADD) }
        }
        when (profile.input) {
            Input.INTEGER -> { visitInsn(FCONST_0); visitInsn(FADD) }
            Input.PAIR -> { visitInsn(FCONST_1); visitInsn(FADD); visitInsn(FNEG) }
            Input.WIDE -> { visitInsn(FCONST_1); visitInsn(FSUB); visitInsn(FNEG) }
            Input.TEXT -> { visitInsn(FCONST_1); visitInsn(FMUL) }
        }
        when (profile.calls) {
            JunkGenerationProfile.Calls.FAN_OUT -> { visitInsn(FNEG); visitInsn(FCONST_1); visitInsn(FADD) }
            JunkGenerationProfile.Calls.CHAIN -> { visitInsn(FCONST_1); visitInsn(FSUB); visitInsn(FCONST_1); visitInsn(FADD) }
            JunkGenerationProfile.Calls.PAIRS -> { visitInsn(DUP); visitInsn(FCONST_0); visitInsn(FADD); visitInsn(FSUB); visitInsn(FCONST_1); visitInsn(FADD) }
            JunkGenerationProfile.Calls.TREE -> { visitInsn(FCONST_1); visitInsn(FADD); visitInsn(FCONST_1); visitInsn(FSUB) }
        }
        when (profile.program) {
            Program.ARITHMETIC -> { visitInsn(FCONST_1); visitInsn(FADD); visitInsn(FCONST_1); visitInsn(FADD) }
            Program.BRANCHING -> { visitInsn(FNEG); visitInsn(FNEG) }
            Program.ACCUMULATION -> { visitInsn(FCONST_0); visitInsn(FSUB) }
            Program.TEXT -> if (profile.usesOpcodeRegimeExtraMethods) {
                visitInsn(FCONST_1); visitInsn(FMUL); visitInsn(FNEG)
            } else {
                visitInsn(FCONST_1); visitInsn(FSUB)
            }
        }
    }

    // -------------------------------------------------------------------------
    // F0 (kind = 7): (DD)D — Double + StrictMath
    // Slots: 0=this, 1-2=a, 3-4=b, 5-6=acc
    // -------------------------------------------------------------------------
    private fun doubleStrictMathMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(7)) {
            fun MethodVisitor.sanitizeDouble(slot: Int) {
                val replace = Label()
                val ok = Label()
                visitVarInsn(DLOAD, slot)
                visitMethodInsn(INVOKESTATIC, "java/lang/Double", "isNaN", "(D)Z", false)
                visitJumpInsn(IFNE, replace)
                visitVarInsn(DLOAD, slot)
                visitMethodInsn(INVOKESTATIC, "java/lang/Double", "isInfinite", "(D)Z", false)
                visitJumpInsn(IFNE, replace)
                visitJumpInsn(GOTO, ok)
                visitLabel(replace)
                visitInsn(DCONST_1)
                visitVarInsn(DSTORE, slot)
                visitLabel(ok)
            }
            sanitizeDouble(1)
            sanitizeDouble(3)
            visitVarInsn(DLOAD, 1)
            visitVarInsn(DLOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "hypot", "(DD)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "atan", "(D)D", false)
            visitVarInsn(DSTORE, 5)

            repeat(stepCount(random, policy)) {
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(DLOAD, 5)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "sin", "(D)D", false)
                        visitVarInsn(DLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "cos", "(D)D", false)
                        visitInsn(DADD)
                        visitVarInsn(DSTORE, 5)
                    }
                    1 -> {
                        visitVarInsn(DLOAD, 5)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "abs", "(D)D", false)
                        visitInsn(DCONST_1)
                        visitInsn(DADD)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "sqrt", "(D)D", false)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "tanh", "(D)D", false)
                        visitVarInsn(DSTORE, 5)
                    }
                    2 -> {
                        visitVarInsn(DLOAD, 5)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Double", "doubleToLongBits", "(D)J", false)
                        visitLdcInsn(0x000FFFFFFFFFFFFFL)
                        visitInsn(LAND)
                        visitLdcInsn(0x3FF0000000000000L)
                        visitInsn(LOR)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Double", "longBitsToDouble", "(J)D", false)
                        visitVarInsn(DSTORE, 5)
                    }
                    3 -> {
                        visitVarInsn(DLOAD, 5)
                        visitVarInsn(DLOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Double", "compare", "(DD)I", false)
                        visitInsn(I2D)
                        visitVarInsn(DLOAD, 5)
                        visitInsn(DADD)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "atan", "(D)D", false)
                        visitVarInsn(DSTORE, 5)
                    }
                    4 -> {
                        visitVarInsn(DLOAD, 5)
                        visitLdcInsn(random.nextDouble(0.25, 2.5))
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "hypot", "(DD)D", false)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "tanh", "(D)D", false)
                        visitVarInsn(DSTORE, 5)
                    }
                    5 -> {
                        val keep = Label()
                        visitVarInsn(DLOAD, 5)
                        visitVarInsn(DLOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "atan", "(D)D", false)
                        visitInsn(DCMPG)
                        visitJumpInsn(IFGE, keep)
                        visitVarInsn(DLOAD, 5)
                        visitInsn(DNEG)
                        visitVarInsn(DSTORE, 5)
                        visitLabel(keep)
                    }
                    6 -> {
                        visitVarInsn(DLOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "tanh", "(D)D", false)
                        visitVarInsn(DLOAD, 5)
                        visitInsn(DSUB)
                        visitVarInsn(DSTORE, 5)
                    }
                    else -> {
                        visitVarInsn(DLOAD, 5)
                        visitLdcInsn(0.5)
                        visitInsn(DMUL)
                        visitVarInsn(DLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "sin", "(D)D", false)
                        visitInsn(DADD)
                        visitVarInsn(DSTORE, 5)
                    }
                }
            }
            visitVarInsn(DLOAD, 5)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "tanh", "(D)D", false)
            if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                visitVarInsn(DSTORE, 5)
                pureDoubleRegimeLoop(5, random, policy, 8)
                clampDoubleSlot(5)
                visitVarInsn(DLOAD, 5)
            }
            policy.profile?.let { emitProfileDoubleStamp(it) }
            visitInsn(DRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F1 (kind = 8): (FF)F — Float + Math float overloads
    // Slots: 0=this, 1=a, 2=b, 3=acc
    // -------------------------------------------------------------------------
    private fun floatMathMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(8)) {
            fun MethodVisitor.sanitizeFloat(slot: Int) {
                val replace = Label()
                val ok = Label()
                visitVarInsn(FLOAD, slot)
                visitMethodInsn(INVOKESTATIC, "java/lang/Float", "isNaN", "(F)Z", false)
                visitJumpInsn(IFNE, replace)
                visitVarInsn(FLOAD, slot)
                visitMethodInsn(INVOKESTATIC, "java/lang/Float", "isInfinite", "(F)Z", false)
                visitJumpInsn(IFNE, replace)
                visitJumpInsn(GOTO, ok)
                visitLabel(replace)
                visitInsn(FCONST_1)
                visitVarInsn(FSTORE, slot)
                visitLabel(ok)
            }
            sanitizeFloat(1)
            sanitizeFloat(2)
            visitVarInsn(FLOAD, 1)
            visitVarInsn(FLOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "min", "(FF)F", false)
            visitLdcInsn(128.0f)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "min", "(FF)F", false)
            visitLdcInsn(-128.0f)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "max", "(FF)F", false)
            visitVarInsn(FSTORE, 3)

            repeat(stepCount(random, policy)) {
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(FLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "abs", "(F)F", false)
                        visitLdcInsn(1.5f)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "max", "(FF)F", false)
                        visitVarInsn(FSTORE, 3)
                    }
                    1 -> {
                        visitVarInsn(FLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Float", "floatToIntBits", "(F)I", false)
                        visitLdcInsn(0x007FFFFF)
                        visitInsn(IAND)
                        visitLdcInsn(0x3F800000)
                        visitInsn(IOR)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Float", "intBitsToFloat", "(I)F", false)
                        visitVarInsn(FSTORE, 3)
                    }
                    2 -> {
                        visitVarInsn(FLOAD, 3)
                        visitVarInsn(FLOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "signum", "(F)F", false)
                        visitInsn(FADD)
                        visitVarInsn(FSTORE, 3)
                    }
                    3 -> {
                        visitVarInsn(FLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "ulp", "(F)F", false)
                        visitLdcInsn(64.0f)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "min", "(FF)F", false)
                        visitVarInsn(FLOAD, 3)
                        visitInsn(FADD)
                        visitVarInsn(FSTORE, 3)
                    }
                    4 -> {
                        visitVarInsn(FLOAD, 3)
                        visitVarInsn(FLOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "copySign", "(FF)F", false)
                        visitLdcInsn(0.25f)
                        visitInsn(FMUL)
                        visitVarInsn(FSTORE, 3)
                    }
                    5 -> {
                        visitVarInsn(FLOAD, 3)
                        visitVarInsn(FLOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Float", "compare", "(FF)I", false)
                        visitInsn(I2F)
                        visitVarInsn(FLOAD, 3)
                        visitInsn(FSUB)
                        visitVarInsn(FSTORE, 3)
                    }
                    6 -> {
                        visitVarInsn(FLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "round", "(F)I", false)
                        visitLdcInsn(255)
                        visitInsn(IAND)
                        visitInsn(I2F)
                        visitVarInsn(FSTORE, 3)
                    }
                    else -> {
                        val stay = Label()
                        visitVarInsn(FLOAD, 3)
                        visitInsn(FCONST_0)
                        visitInsn(FCMPG)
                        visitJumpInsn(IFGE, stay)
                        visitVarInsn(FLOAD, 3)
                        visitInsn(FNEG)
                        visitVarInsn(FSTORE, 3)
                        visitLabel(stay)
                    }
                }
            }
            visitVarInsn(FLOAD, 3)
            visitLdcInsn(1024.0f)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "min", "(FF)F", false)
            visitLdcInsn(-1024.0f)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "max", "(FF)F", false)
            if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                visitVarInsn(FSTORE, 3)
                pureFloatRegimeLoop(3, random, policy, 8)
                clampFloatSlot(3)
                visitVarInsn(FLOAD, 3)
            }
            policy.profile?.let { emitProfileFloatStamp(it) }
            visitInsn(FRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F2 (kind = 9): ([I)I — Arrays(int[]) + Integer bit ops
    // Slots: 0=this, 1=arr, 2=copy, 3=acc, 4=tmp
    // -------------------------------------------------------------------------
    private fun intArrayMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(9)) {
            copyBoundedArray(1, 2, "[I", T_INT, 16) { idx ->
                visitLdcInsn(idx * 17 + 3)
                visitInsn(IASTORE)
            }
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([I)I", false)
            visitVarInsn(ISTORE, 3)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "sort", "([I)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0)
                        visitInsn(IALOAD)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ILOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "binarySearch", "([II)I", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    2 -> {
                        visitVarInsn(ILOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "reverse", "(I)I", false)
                        visitVarInsn(ISTORE, 3)
                    }
                    3 -> {
                        visitVarInsn(ILOAD, 3)
                        visitLdcInsn(step % 15 + 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "rotateLeft", "(II)I", false)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "reverseBytes", "(I)I", false)
                        visitVarInsn(ISTORE, 3)
                    }
                    4 -> {
                        visitVarInsn(ILOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "numberOfTrailingZeros", "(I)I", false)
                        visitVarInsn(ILOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "lowestOneBit", "(I)I", false)
                        visitInsn(IOR)
                        visitVarInsn(ISTORE, 3)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_1)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IASTORE)
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ALOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "equals", "([I[I)Z", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    6 -> {
                        visitLdcInsn(4)
                        visitIntInsn(NEWARRAY, T_INT)
                        visitVarInsn(ASTORE, 4)
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ILOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([II)V", false)
                        visitVarInsn(ALOAD, 4)
                        visitInsn(ICONST_2)
                        visitInsn(IALOAD)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_2)
                        visitInsn(IALOAD)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_3)
                        visitInsn(IALOAD)
                        visitInsn(ISUB)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                }
            }
            if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                pureArrayReadLoop(copySlot = 2, accSlot = 3, loadOpcode = IALOAD, storeOpcode = IASTORE, isLongAcc = false, rounds = 8, random = random)
            }
            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F3 (kind = 10): ([B)J — byte[] + CRC32 + Adler32
    // Slots: 0=this, 1=arr, 2=buf, 3=crc, 4=adler, 5-6=acc
    // -------------------------------------------------------------------------
    private fun byteChecksumMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(10)) {
            copyBoundedArray(1, 2, "[B", T_BYTE, 32) { idx ->
                visitLdcInsn((idx * 29 + 5) and 0x7F)
                visitInsn(BASTORE)
            }
            newObject("java/util/zip/CRC32")
            visitVarInsn(ASTORE, 3)
            newObject("java/util/zip/Adler32")
            visitVarInsn(ASTORE, 4)
            visitVarInsn(ALOAD, 3)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/CRC32", "update", "([B)V", false)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/CRC32", "getValue", "()J", false)
            visitVarInsn(LSTORE, 5)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/Adler32", "update", "([B)V", false)
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/Adler32", "getValue", "()J", false)
                        visitVarInsn(LLOAD, 5)
                        visitInsn(LXOR)
                        visitVarInsn(LSTORE, 5)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 3)
                        visitVarInsn(LLOAD, 5)
                        visitInsn(L2I)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/CRC32", "update", "(I)V", false)
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/CRC32", "getValue", "()J", false)
                        visitVarInsn(LLOAD, 5)
                        visitInsn(LADD)
                        visitVarInsn(LSTORE, 5)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "sort", "([B)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0)
                        visitInsn(BALOAD)
                        visitInsn(I2L)
                        visitVarInsn(LLOAD, 5)
                        visitInsn(LADD)
                        visitVarInsn(LSTORE, 5)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([B)I", false)
                        visitInsn(I2L)
                        visitVarInsn(LLOAD, 5)
                        visitInsn(LXOR)
                        visitVarInsn(LSTORE, 5)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/CRC32", "reset", "()V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_1)
                        visitVarInsn(LLOAD, 5)
                        visitInsn(L2I)
                        visitInsn(I2B)
                        visitInsn(BASTORE)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 3)
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/CRC32", "update", "([B)V", false)
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/CRC32", "getValue", "()J", false)
                        visitVarInsn(LSTORE, 5)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 2)
                        visitIntInsn(BIPUSH, (step * 11 + 7) and 0x7F)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([BB)V", false)
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/Adler32", "update", "([B)V", false)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_2)
                        visitInsn(BALOAD)
                        visitInsn(I2L)
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/zip/Adler32", "getValue", "()J", false)
                        visitInsn(LOR)
                        visitVarInsn(LLOAD, 5)
                        visitInsn(LXOR)
                        visitVarInsn(LSTORE, 5)
                    }
                }
            }
            if (policy.profile?.usesExpandedOpcodeRegimes == true) {
                pureArrayReadLoop(copySlot = 2, accSlot = 5, loadOpcode = BALOAD, storeOpcode = BASTORE, isLongAcc = true, rounds = 10, random = random)
            } else if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                pureArrayReadLoop(copySlot = 2, accSlot = 5, loadOpcode = BALOAD, storeOpcode = BASTORE, isLongAcc = true, rounds = 6, random = random)
                pureLongRegimeLoop(5, random, policy, 6)
            }
            visitVarInsn(LLOAD, 5)
            policy.profile?.let { emitProfileLongStamp(it) }
            visitInsn(LRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F4 (kind = 11): (IJ)I — BitSet
    // Slots: 0=this, 1=a, 2-3=b, 4=bs, 5=other, 6=acc
    // -------------------------------------------------------------------------
    private fun bitSetMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(11)) {
            visitTypeInsn(NEW, "java/util/BitSet")
            visitInsn(DUP)
            visitIntInsn(BIPUSH, 64)
            visitMethodInsn(INVOKESPECIAL, "java/util/BitSet", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 4)

            visitTypeInsn(NEW, "java/util/BitSet")
            visitInsn(DUP)
            visitIntInsn(BIPUSH, 64)
            visitMethodInsn(INVOKESPECIAL, "java/util/BitSet", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 5)

            visitVarInsn(ALOAD, 4)
            visitVarInsn(ILOAD, 1)
            visitIntInsn(BIPUSH, 63)
            visitInsn(IAND)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "set", "(I)V", false)

            visitVarInsn(ALOAD, 5)
            visitVarInsn(LLOAD, 2)
            visitInsn(L2I)
            visitIntInsn(BIPUSH, 63)
            visitInsn(IAND)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "set", "(I)V", false)

            visitVarInsn(ILOAD, 1)
            visitVarInsn(ISTORE, 6)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ILOAD, 6)
                        visitIntInsn(BIPUSH, step * 5 + 3)
                        visitInsn(IXOR)
                        visitIntInsn(BIPUSH, 63)
                        visitInsn(IAND)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "flip", "(I)V", false)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "xor", "(Ljava/util/BitSet;)V", false)
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "cardinality", "()I", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 6)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(ILOAD, 6)
                        visitIntInsn(BIPUSH, 63)
                        visitInsn(IAND)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "set", "(I)V", false)
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "or", "(Ljava/util/BitSet;)V", false)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ILOAD, 6)
                        visitIntInsn(BIPUSH, 31)
                        visitInsn(IAND)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "nextSetBit", "(I)I", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 6)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ILOAD, 1)
                        visitIntInsn(BIPUSH, 31)
                        visitInsn(IAND)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "nextClearBit", "(I)I", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 6)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ILOAD, 6)
                        visitIntInsn(BIPUSH, 63)
                        visitInsn(IAND)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "get", "(I)Z", false)
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "length", "()I", false)
                        visitInsn(IADD)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 6)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "and", "(Ljava/util/BitSet;)V", false)
                        visitVarInsn(ALOAD, 4)
                        visitIntInsn(BIPUSH, (step * 7 + 1) and 63)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "clear", "(I)V", false)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, (step * 9 + 2) and 63)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "flip", "(I)V", false)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/BitSet", "cardinality", "()I", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(ISUB)
                        visitVarInsn(ISTORE, 6)
                    }
                }
            }
            visitVarInsn(ILOAD, 6)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F5 (kind = 12): (IIJ)I — ByteBuffer (strictly indexed ops; never flip/clear/rewind)
    // Slots: 0=this, 1=a, 2=b, 3-4=c, 5=bb, 6=acc
    // -------------------------------------------------------------------------
    private fun byteBufferMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(12)) {
            visitIntInsn(BIPUSH, 32)
            visitMethodInsn(INVOKESTATIC, "java/nio/ByteBuffer", "allocate", "(I)Ljava/nio/ByteBuffer;", false)
            visitVarInsn(ASTORE, 5)
            visitVarInsn(ALOAD, 5)
            visitFieldInsn(GETSTATIC, "java/nio/ByteOrder", "LITTLE_ENDIAN", "Ljava/nio/ByteOrder;")
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "order", "(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_0)
            visitVarInsn(ILOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "putInt", "(II)Ljava/nio/ByteBuffer;", false)
            visitInsn(POP)
            visitVarInsn(ILOAD, 2)
            visitVarInsn(ISTORE, 6)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 8)
                        visitVarInsn(LLOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "putLong", "(IJ)Ljava/nio/ByteBuffer;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 8)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "getLong", "(I)J", false)
                        visitInsn(L2I)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 6)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 5)
                        visitInsn(ICONST_4)
                        visitVarInsn(ILOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "putInt", "(II)Ljava/nio/ByteBuffer;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 5)
                        visitInsn(ICONST_0)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "getInt", "(I)I", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 6)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 16)
                        visitVarInsn(ILOAD, 1)
                        visitInsn(I2S)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "putShort", "(IS)Ljava/nio/ByteBuffer;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 16)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "getShort", "(I)S", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(ISUB)
                        visitVarInsn(ISTORE, 6)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 20)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(I2B)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "put", "(IB)Ljava/nio/ByteBuffer;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 20)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "get", "(I)B", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 6)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 24)
                        visitVarInsn(ILOAD, 2)
                        visitInsn(I2C)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "putChar", "(IC)Ljava/nio/ByteBuffer;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 24)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "getChar", "(I)C", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 6)
                    }
                    5 -> {
                        val order = if (step % 2 == 0) "BIG_ENDIAN" else "LITTLE_ENDIAN"
                        visitVarInsn(ALOAD, 5)
                        visitFieldInsn(GETSTATIC, "java/nio/ByteOrder", order, "Ljava/nio/ByteOrder;")
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "order", "(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;", false)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "capacity", "()I", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 6)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 12)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "getInt", "(I)I", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IOR)
                        visitVarInsn(ISTORE, 6)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 28)
                        visitVarInsn(ILOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "putInt", "(II)Ljava/nio/ByteBuffer;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 5)
                        visitIntInsn(BIPUSH, 28)
                        visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "getShort", "(I)S", false)
                        visitVarInsn(ILOAD, 6)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 6)
                    }
                }
            }
            visitVarInsn(ILOAD, 6)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F6 (kind = 13): (JJ)J — BigInteger (masked operands to prevent unbounded growth)
    // Slots: 0=this, 1-2=a, 3-4=b, 5=x, 6=y, 7=mask
    // -------------------------------------------------------------------------
    private fun bigIntegerMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(13)) {
            visitVarInsn(LLOAD, 1)
            visitLdcInsn(0xFFFFL)
            visitInsn(LAND)
            visitMethodInsn(INVOKESTATIC, "java/math/BigInteger", "valueOf", "(J)Ljava/math/BigInteger;", false)
            visitVarInsn(ASTORE, 5)

            visitVarInsn(LLOAD, 3)
            visitLdcInsn(0xFFFFL)
            visitInsn(LAND)
            visitInsn(LCONST_1)
            visitInsn(LOR)
            visitMethodInsn(INVOKESTATIC, "java/math/BigInteger", "valueOf", "(J)Ljava/math/BigInteger;", false)
            visitVarInsn(ASTORE, 6)

            visitLdcInsn(0xFFFFFFFL)
            visitMethodInsn(INVOKESTATIC, "java/math/BigInteger", "valueOf", "(J)Ljava/math/BigInteger;", false)
            visitVarInsn(ASTORE, 7)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(ALOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "add", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(ALOAD, 7)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "and", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ALOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "multiply", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(ALOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "subtract", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(ALOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "xor", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(ALOAD, 7)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "and", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitLdcInsn(step % 3 + 1)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "shiftLeft", "(I)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 5)
                        visitLdcInsn(step % 3 + 1)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "shiftRight", "(I)Ljava/math/BigInteger;", false)
                        visitVarInsn(ALOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "or", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(ALOAD, 6)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "gcd", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ALOAD, 7)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "xor", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "bitLength", "()I", false)
                        visitInsn(I2L)
                        visitMethodInsn(INVOKESTATIC, "java/math/BigInteger", "valueOf", "(J)Ljava/math/BigInteger;", false)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "or", "(Ljava/math/BigInteger;)Ljava/math/BigInteger;", false)
                        visitVarInsn(ASTORE, 5)
                    }
                }
            }
            visitVarInsn(ALOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/math/BigInteger", "longValue", "()J", false)
            if (policy.profile?.usesExpandedOpcodeRegimes == true) {
                visitVarInsn(LSTORE, 8)
                pureLongRegimeLoop(8, random, policy, 8)
                visitVarInsn(LLOAD, 8)
            }
            policy.profile?.let { emitProfileLongStamp(it) }
            visitInsn(LRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F7 (kind = 14): (JI)D — BigDecimal (never unrounded divide; keep scale <= 3)
    // Slots: 0=this, 1-2=a, 3=scale, 4=x, 5=y
    // -------------------------------------------------------------------------
    private fun bigDecimalMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(14)) {
            visitVarInsn(LLOAD, 1)
            visitLdcInsn(0xFFFFL)
            visitInsn(LAND)
            visitVarInsn(ILOAD, 3)
            visitInsn(ICONST_3)
            visitInsn(IAND)
            visitMethodInsn(INVOKESTATIC, "java/math/BigDecimal", "valueOf", "(JI)Ljava/math/BigDecimal;", false)
            visitVarInsn(ASTORE, 4)

            visitVarInsn(LLOAD, 1)
            visitLdcInsn(0xFFFL)
            visitInsn(LAND)
            visitInsn(LCONST_1)
            visitInsn(LADD)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKESTATIC, "java/math/BigDecimal", "valueOf", "(JI)Ljava/math/BigDecimal;", false)
            visitVarInsn(ASTORE, 5)

            repeat(stepCount(random, policy)) {
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "add", "(Ljava/math/BigDecimal;)Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "subtract", "(Ljava/math/BigDecimal;)Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 4)
                        visitLdcInsn(3L)
                        visitInsn(ICONST_1)
                        visitMethodInsn(INVOKESTATIC, "java/math/BigDecimal", "valueOf", "(JI)Ljava/math/BigDecimal;", false)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "multiply", "(Ljava/math/BigDecimal;)Ljava/math/BigDecimal;", false)
                        visitInsn(ICONST_3)
                        visitFieldInsn(GETSTATIC, "java/math/RoundingMode", "HALF_UP", "Ljava/math/RoundingMode;")
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "setScale", "(ILjava/math/RoundingMode;)Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "abs", "()Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "negate", "()Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "max", "(Ljava/math/BigDecimal;)Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "min", "(Ljava/math/BigDecimal;)Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "signum", "()I", false)
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "precision", "()I", false)
                        visitInsn(IADD)
                        visitInsn(I2L)
                        visitInsn(ICONST_2)
                        visitMethodInsn(INVOKESTATIC, "java/math/BigDecimal", "valueOf", "(JI)Ljava/math/BigDecimal;", false)
                        visitVarInsn(ALOAD, 4)
                        visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "add", "(Ljava/math/BigDecimal;)Ljava/math/BigDecimal;", false)
                        visitVarInsn(ASTORE, 4)
                    }
                }
            }
            visitVarInsn(ALOAD, 4)
            visitInsn(ICONST_3)
            visitFieldInsn(GETSTATIC, "java/math/RoundingMode", "HALF_UP", "Ljava/math/RoundingMode;")
            visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "setScale", "(ILjava/math/RoundingMode;)Ljava/math/BigDecimal;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/math/BigDecimal", "doubleValue", "()D", false)
            if (policy.profile?.usesExpandedOpcodeRegimes == true) {
                visitVarInsn(DSTORE, 6)
                pureDoubleRegimeLoop(6, random, policy, 8)
                clampDoubleSlot(6)
                visitVarInsn(DLOAD, 6)
            }
            policy.profile?.let { emitProfileDoubleStamp(it) }
            visitInsn(DRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F8 (kind = 15): (Ljava/util/Map;I)I — Map + LinkedHashMap
    // Slots: 0=this, 1=input, 2=seed, 3=local, 4=acc
    // -------------------------------------------------------------------------
    private fun linkedHashMapMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(15)) {
            visitVarInsn(ILOAD, 2)
            visitVarInsn(ISTORE, 4)
            val nullInput = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, nullInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Map", "isEmpty", "()Z", true)
            visitJumpInsn(IFNE, nullInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Map", "size", "()I", true)
            visitVarInsn(ILOAD, 4)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 4)
            visitLabel(nullInput)

            visitTypeInsn(NEW, "java/util/LinkedHashMap")
            visitInsn(DUP)
            visitIntInsn(BIPUSH, 16)
            visitMethodInsn(INVOKESPECIAL, "java/util/LinkedHashMap", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 3)

            for (k in 0..3) {
                visitVarInsn(ALOAD, 3)
                visitLdcInsn(k)
                boxInt()
                visitVarInsn(ILOAD, 4)
                visitLdcInsn(k * 13 + 1)
                visitInsn(IADD)
                boxInt()
                visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "put", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", false)
                visitInsn(POP)
            }

            repeat(stepCount(random, policy)) { step ->
                val key = step % 6
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 3)
                        visitLdcInsn(key)
                        boxInt()
                        visitVarInsn(ILOAD, 4)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "put", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", false)
                        unboxNullableInt(step)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 3)
                        visitLdcInsn(key and 3)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "get", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                        unboxNullableInt(11)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 3)
                        visitLdcInsn(key)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "containsKey", "(Ljava/lang/Object;)Z", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 3)
                        visitVarInsn(ILOAD, 4)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "containsValue", "(Ljava/lang/Object;)Z", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(ISUB)
                        visitVarInsn(ISTORE, 4)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 3)
                        visitLdcInsn(key)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "remove", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                        unboxNullableInt(3)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "size", "()I", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "isEmpty", "()Z", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "clear", "()V", false)
                        visitVarInsn(ALOAD, 3)
                        visitLdcInsn(key)
                        boxInt()
                        visitVarInsn(ILOAD, 4)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/LinkedHashMap", "put", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", false)
                        visitInsn(POP)
                    }
                }
            }
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F9 (kind = 16): (Ljava/util/Set;)I — Set + TreeSet (null-safe navigable ops)
    // Slots: 0=this, 1=input, 2=tree, 3=acc
    // -------------------------------------------------------------------------
    private fun treeSetMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(16)) {
            visitInsn(ICONST_1)
            visitVarInsn(ISTORE, 3)
            val nullInput = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, nullInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Set", "isEmpty", "()Z", true)
            visitJumpInsn(IFNE, nullInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Set", "size", "()I", true)
            visitVarInsn(ISTORE, 3)
            visitLabel(nullInput)

            newObject("java/util/TreeSet")
            visitVarInsn(ASTORE, 2)
            for (v in intArrayOf(3, 11, 23, 47)) {
                visitVarInsn(ALOAD, 2)
                visitLdcInsn(v)
                boxInt()
                visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "add", "(Ljava/lang/Object;)Z", false)
                visitInsn(POP)
            }

            repeat(stepCount(random, policy)) { step ->
                val probe = (step * 9 + 5) and 63
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ILOAD, 3)
                        visitIntInsn(BIPUSH, 63)
                        visitInsn(IAND)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "add", "(Ljava/lang/Object;)Z", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(probe)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "contains", "(Ljava/lang/Object;)Z", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(probe)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "ceiling", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                        unboxNullableInt(probe)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(probe)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "floor", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                        unboxNullableInt(probe)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(ISUB)
                        visitVarInsn(ISTORE, 3)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(probe)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "higher", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                        unboxNullableInt(1)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(probe)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "lower", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                        unboxNullableInt(2)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "pollFirst", "()Ljava/lang/Object;", false)
                        unboxNullableInt(0)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "pollLast", "()Ljava/lang/Object;", false)
                        unboxNullableInt(0)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(probe)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/TreeSet", "remove", "(Ljava/lang/Object;)Z", false)
                        visitInsn(POP)
                    }
                }
            }
            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F10 (kind = 17): (Ljava/util/Collection;)I — Collection + ArrayDeque + PriorityQueue
    // Slots: 0=this, 1=input, 2=dq, 3=pq, 4=acc
    // -------------------------------------------------------------------------
    private fun queueCollectionMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(17)) {
            visitInsn(ICONST_3)
            visitVarInsn(ISTORE, 4)
            val nullInput = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, nullInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Collection", "isEmpty", "()Z", true)
            visitJumpInsn(IFNE, nullInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Collection", "size", "()I", true)
            visitVarInsn(ISTORE, 4)
            visitLabel(nullInput)

            newObject("java/util/ArrayDeque")
            visitVarInsn(ASTORE, 2)
            newObject("java/util/PriorityQueue")
            visitVarInsn(ASTORE, 3)

            for (v in intArrayOf(4, 15, 29)) {
                visitVarInsn(ALOAD, 2)
                visitLdcInsn(v)
                boxInt()
                visitMethodInsn(INVOKEVIRTUAL, "java/util/ArrayDeque", "offerLast", "(Ljava/lang/Object;)Z", false)
                visitInsn(POP)
                visitVarInsn(ALOAD, 3)
                visitLdcInsn(v)
                boxInt()
                visitMethodInsn(INVOKEVIRTUAL, "java/util/PriorityQueue", "offer", "(Ljava/lang/Object;)Z", false)
                visitInsn(POP)
            }

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ILOAD, 4)
                        visitLdcInsn(step * 3)
                        visitInsn(IADD)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/ArrayDeque", "offerFirst", "(Ljava/lang/Object;)Z", false)
                        visitInsn(POP)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/ArrayDeque", "peekFirst", "()Ljava/lang/Object;", false)
                        unboxNullableInt(5)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/ArrayDeque", "peekLast", "()Ljava/lang/Object;", false)
                        unboxNullableInt(7)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/ArrayDeque", "pollFirst", "()Ljava/lang/Object;", false)
                        unboxNullableInt(1)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/ArrayDeque", "pollLast", "()Ljava/lang/Object;", false)
                        unboxNullableInt(2)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(ISUB)
                        visitVarInsn(ISTORE, 4)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 3)
                        visitVarInsn(ILOAD, 4)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/PriorityQueue", "offer", "(Ljava/lang/Object;)Z", false)
                        visitInsn(POP)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/PriorityQueue", "poll", "()Ljava/lang/Object;", false)
                        unboxNullableInt(9)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/PriorityQueue", "peek", "()Ljava/lang/Object;", false)
                        unboxNullableInt(13)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                }
            }
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F11 (kind = 18): ([C)I — char[] + StringBuffer + StringTokenizer
    // Slots: 0=this, 1=arr, 2=copy, 3=sb, 4=acc
    // -------------------------------------------------------------------------
    private fun charBufferMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(18)) {
            copyBoundedArray(1, 2, "[C", T_CHAR, 24) { idx ->
                visitIntInsn(BIPUSH, 'a'.code + idx)
                visitInsn(CASTORE)
            }
            visitTypeInsn(NEW, "java/lang/StringBuffer")
            visitInsn(DUP)
            visitIntInsn(BIPUSH, 48)
            visitMethodInsn(INVOKESPECIAL, "java/lang/StringBuffer", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 3)

            visitVarInsn(ALOAD, 3)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuffer", "append", "([C)Ljava/lang/StringBuffer;", false)
            visitInsn(POP)

            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([C)I", false)
            visitVarInsn(ISTORE, 4)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 3)
                        visitIntInsn(BIPUSH, 'k'.code + (step % 7))
                        visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuffer", "append", "(C)Ljava/lang/StringBuffer;", false)
                        visitInsn(POP)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuffer", "reverse", "()Ljava/lang/StringBuffer;", false)
                        visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuffer", "length", "()I", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuffer", "capacity", "()I", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                    3 -> {
                        visitTypeInsn(NEW, "java/util/StringTokenizer")
                        visitInsn(DUP)
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuffer", "toString", "()Ljava/lang/String;", false)
                        visitMethodInsn(INVOKESPECIAL, "java/util/StringTokenizer", "<init>", "(Ljava/lang/String;)V", false)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/StringTokenizer", "countTokens", "()I", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "sort", "([C)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0)
                        visitInsn(CALOAD)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_1)
                        visitIntInsn(BIPUSH, ' '.code)
                        visitInsn(CASTORE)
                        visitVarInsn(ALOAD, 3)
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuffer", "append", "([C)Ljava/lang/StringBuffer;", false)
                        visitInsn(POP)
                    }
                    6 -> {
                        visitVarInsn(ALOAD, 2)
                        visitIntInsn(BIPUSH, 'm'.code)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([CC)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([C)I", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_2)
                        visitInsn(CALOAD)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(ISUB)
                        visitVarInsn(ISTORE, 4)
                    }
                }
            }
            if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                pureArrayReadLoop(copySlot = 2, accSlot = 4, loadOpcode = CALOAD, storeOpcode = CASTORE, isLongAcc = false, rounds = 8, random = random)
            }
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F12 (kind = 19): ([S)I — short[] + Short
    // Slots: 0=this, 1=arr, 2=copy, 3=acc, 4=tmp
    // -------------------------------------------------------------------------
    private fun shortArrayMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(19)) {
            copyBoundedArray(1, 2, "[S", T_SHORT, 16) { idx ->
                visitIntInsn(SIPUSH, idx * 31 + 7)
                visitInsn(SASTORE)
            }
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([S)I", false)
            visitVarInsn(ISTORE, 3)

            repeat(stepCount(random, policy)) {
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "sort", "([S)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0)
                        visitInsn(SALOAD)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(I2S)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "binarySearch", "([SS)I", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                    }
                    2 -> {
                        visitVarInsn(ILOAD, 3)
                        visitInsn(I2S)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Short", "reverseBytes", "(S)S", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    3 -> {
                        visitVarInsn(ILOAD, 3)
                        visitInsn(I2S)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Short", "valueOf", "(S)Ljava/lang/Short;", false)
                        visitMethodInsn(INVOKEVIRTUAL, "java/lang/Short", "shortValue", "()S", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_1)
                        visitInsn(SALOAD)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(I2S)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Short", "compare", "(SS)I", false)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    5 -> {
                        visitVarInsn(ILOAD, 3)
                        visitInsn(I2S)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Short", "toString", "(S)Ljava/lang/String;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_2)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(I2S)
                        visitInsn(SASTORE)
                    }
                    6 -> {
                        visitLdcInsn(4)
                        visitIntInsn(NEWARRAY, T_SHORT)
                        visitVarInsn(ASTORE, 4)
                        visitVarInsn(ALOAD, 4)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(I2S)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([SS)V", false)
                        visitVarInsn(ALOAD, 4)
                        visitInsn(ICONST_3)
                        visitInsn(SALOAD)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 3)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ALOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "equals", "([S[S)Z", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_3)
                        visitInsn(SALOAD)
                        visitInsn(IADD)
                        visitVarInsn(ILOAD, 3)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 3)
                    }
                }
            }
            if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                pureArrayReadLoop(copySlot = 2, accSlot = 3, loadOpcode = SALOAD, storeOpcode = SASTORE, isLongAcc = false, rounds = 8, random = random)
            }
            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F13 (kind = 20): ([J)J — long[] + Long bit ops
    // Slots: 0=this, 1=arr, 2=copy, 3-4=acc, 5=tmp
    // -------------------------------------------------------------------------
    private fun longArrayMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(20)) {
            copyBoundedArray(1, 2, "[J", T_LONG, 16) { idx ->
                visitLdcInsn(idx * 41L + 9L)
                visitInsn(LASTORE)
            }
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([J)I", false)
            visitInsn(I2L)
            visitVarInsn(LSTORE, 3)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "sort", "([J)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0)
                        visitInsn(LALOAD)
                        visitVarInsn(LLOAD, 3)
                        visitInsn(LXOR)
                        visitVarInsn(LSTORE, 3)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(LLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "binarySearch", "([JJ)I", false)
                        visitInsn(I2L)
                        visitVarInsn(LLOAD, 3)
                        visitInsn(LADD)
                        visitVarInsn(LSTORE, 3)
                    }
                    2 -> {
                        visitVarInsn(LLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Long", "reverse", "(J)J", false)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Long", "reverseBytes", "(J)J", false)
                        visitVarInsn(LSTORE, 3)
                    }
                    3 -> {
                        visitVarInsn(LLOAD, 3)
                        visitLdcInsn(step % 17 + 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Long", "rotateLeft", "(JI)J", false)
                        visitVarInsn(LSTORE, 3)
                    }
                    4 -> {
                        visitVarInsn(LLOAD, 3)
                        visitLdcInsn(step % 19 + 1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Long", "rotateRight", "(JI)J", false)
                        visitVarInsn(LSTORE, 3)
                    }
                    5 -> {
                        visitVarInsn(LLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Long", "numberOfTrailingZeros", "(J)I", false)
                        visitInsn(I2L)
                        visitVarInsn(LLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Long", "lowestOneBit", "(J)J", false)
                        visitInsn(LOR)
                        visitVarInsn(LSTORE, 3)
                    }
                    6 -> {
                        visitLdcInsn(4)
                        visitIntInsn(NEWARRAY, T_LONG)
                        visitVarInsn(ASTORE, 5)
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(LLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([JJ)V", false)
                        visitVarInsn(ALOAD, 5)
                        visitInsn(ICONST_1)
                        visitInsn(LALOAD)
                        visitVarInsn(LLOAD, 3)
                        visitInsn(LADD)
                        visitVarInsn(LSTORE, 3)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_2)
                        visitVarInsn(LLOAD, 3)
                        visitInsn(LASTORE)
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ALOAD, 1)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "equals", "([J[J)Z", false)
                        visitInsn(I2L)
                        visitVarInsn(LLOAD, 3)
                        visitInsn(LXOR)
                        visitVarInsn(LSTORE, 3)
                    }
                }
            }
            if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                pureArrayReadLoop(copySlot = 2, accSlot = 3, loadOpcode = LALOAD, storeOpcode = LASTORE, isLongAcc = true, rounds = 6, random = random)
                pureLongRegimeLoop(3, random, policy, 6)
            }
            visitVarInsn(LLOAD, 3)
            policy.profile?.let { emitProfileLongStamp(it) }
            visitInsn(LRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F14 (kind = 21): ([D)D — double[] + Math double ops (without Double.* methods)
    // Slots: 0=this, 1=arr, 2=copy, 3-4=acc, 5=tmp
    // -------------------------------------------------------------------------
    private fun doubleArrayMathMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(21)) {
            copyBoundedArray(1, 2, "[D", T_DOUBLE, 16) { idx ->
                visitLdcInsn(idx * 1.25 + 0.5)
                visitInsn(DASTORE)
            }

            fun MethodVisitor.sanitizeTopDouble() {
                // For finite x: x * 0.0 == 0.0 (DCMPL returns 0). For NaN or +-Infinity: x * 0.0 is NaN (DCMPL != 0).
                val finite = Label()
                visitInsn(DUP2)
                visitInsn(DCONST_0)
                visitInsn(DMUL)
                visitInsn(DCONST_0)
                visitInsn(DCMPL)
                visitJumpInsn(IFEQ, finite)
                visitInsn(POP2)
                visitInsn(DCONST_1)
                visitLabel(finite)
            }

            visitVarInsn(ALOAD, 2)
            visitInsn(ICONST_0)
            visitInsn(DALOAD)
            sanitizeTopDouble()
            visitVarInsn(DSTORE, 3)

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "sort", "([D)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0)
                        visitInsn(DALOAD)
                        sanitizeTopDouble()
                        visitInsn(DCONST_1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "atan2", "(DD)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                    1 -> {
                        visitVarInsn(DLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "cbrt", "(D)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                    2 -> {
                        visitVarInsn(DLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "abs", "(D)D", false)
                        visitInsn(DCONST_1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "atan2", "(DD)D", false)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "log1p", "(D)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                    3 -> {
                        visitVarInsn(DLOAD, 3)
                        visitInsn(DCONST_1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "atan2", "(DD)D", false)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "expm1", "(D)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                    4 -> {
                        visitVarInsn(DLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "rint", "(D)D", false)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "floor", "(D)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                    5 -> {
                        visitVarInsn(DLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "ceil", "(D)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                    6 -> {
                        visitLdcInsn(4)
                        visitIntInsn(NEWARRAY, T_DOUBLE)
                        visitVarInsn(ASTORE, 5)
                        visitVarInsn(ALOAD, 5)
                        visitVarInsn(DLOAD, 3)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([DD)V", false)
                        visitVarInsn(ALOAD, 5)
                        visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([D)I", false)
                        visitInsn(I2D)
                        visitInsn(DCONST_1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "atan2", "(DD)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_1)
                        visitVarInsn(DLOAD, 3)
                        visitInsn(DASTORE)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_2)
                        visitInsn(DALOAD)
                        sanitizeTopDouble()
                        visitInsn(DCONST_1)
                        visitMethodInsn(INVOKESTATIC, "java/lang/Math", "atan2", "(DD)D", false)
                        visitVarInsn(DSTORE, 3)
                    }
                }
            }
            visitVarInsn(DLOAD, 3)
            visitInsn(DCONST_1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "atan2", "(DD)D", false)
            if (policy.profile?.usesOpcodeRegimeExtraMethods == true) {
                visitVarInsn(DSTORE, 3)
                pureDoubleRegimeLoop(3, random, policy, 8)
                clampDoubleSlot(3)
                visitVarInsn(DLOAD, 3)
            }
            policy.profile?.let { emitProfileDoubleStamp(it) }
            visitInsn(DRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // F15 (kind = 22): (Ljava/util/Vector;)I — Vector + Stack + Collections
    // Slots: 0=this, 1=input, 2=vec, 3=stk, 4=acc
    // -------------------------------------------------------------------------
    private fun vectorStackMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(22)) {
            visitInsn(ICONST_5)
            visitVarInsn(ISTORE, 4)
            val nullInput = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, nullInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Vector", "size", "()I", false)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Vector", "capacity", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 4)
            visitLabel(nullInput)

            visitTypeInsn(NEW, "java/util/Vector")
            visitInsn(DUP)
            visitIntInsn(BIPUSH, 8)
            visitMethodInsn(INVOKESPECIAL, "java/util/Vector", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 2)

            newObject("java/util/Stack")
            visitVarInsn(ASTORE, 3)

            for (v in intArrayOf(7, 13, 21, 34)) {
                visitVarInsn(ALOAD, 2)
                visitLdcInsn(v)
                boxInt()
                visitMethodInsn(INVOKEVIRTUAL, "java/util/Vector", "addElement", "(Ljava/lang/Object;)V", false)
                visitVarInsn(ALOAD, 3)
                visitLdcInsn(v)
                boxInt()
                visitMethodInsn(INVOKEVIRTUAL, "java/util/Stack", "push", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                visitInsn(POP)
            }

            repeat(stepCount(random, policy)) { step ->
                when (random.nextInt(8)) {
                    0 -> {
                        visitVarInsn(ALOAD, 2)
                        visitVarInsn(ILOAD, 4)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Vector", "addElement", "(Ljava/lang/Object;)V", false)
                    }
                    1 -> {
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0 + (step % 4))
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Vector", "elementAt", "(I)Ljava/lang/Object;", false)
                        unboxNullableInt(1)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    2 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Vector", "size", "()I", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                    }
                    3 -> {
                        visitVarInsn(ALOAD, 2)
                        visitMethodInsn(INVOKESTATIC, "java/util/Collections", "reverse", "(Ljava/util/List;)V", false)
                        visitVarInsn(ALOAD, 2)
                        visitInsn(ICONST_0)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Vector", "elementAt", "(I)Ljava/lang/Object;", false)
                        unboxNullableInt(2)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    4 -> {
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(step % 3 + 1)
                        visitMethodInsn(INVOKESTATIC, "java/util/Collections", "rotate", "(Ljava/util/List;I)V", false)
                    }
                    5 -> {
                        visitVarInsn(ALOAD, 2)
                        visitLdcInsn(13)
                        boxInt()
                        visitMethodInsn(INVOKESTATIC, "java/util/Collections", "frequency", "(Ljava/util/Collection;Ljava/lang/Object;)I", false)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                    6 -> {
                        val empty = Label()
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Stack", "empty", "()Z", false)
                        visitJumpInsn(IFNE, empty)
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Stack", "pop", "()Ljava/lang/Object;", false)
                        unboxNullableInt(3)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IXOR)
                        visitVarInsn(ISTORE, 4)
                        visitLabel(empty)
                    }
                    else -> {
                        visitVarInsn(ALOAD, 3)
                        visitVarInsn(ILOAD, 4)
                        boxInt()
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Stack", "push", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
                        visitInsn(POP)
                        visitVarInsn(ALOAD, 3)
                        visitMethodInsn(INVOKEVIRTUAL, "java/util/Stack", "peek", "()Ljava/lang/Object;", false)
                        unboxNullableInt(4)
                        visitVarInsn(ILOAD, 4)
                        visitInsn(IADD)
                        visitVarInsn(ISTORE, 4)
                    }
                }
            }
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // V31 Regime Helpers + 13 Pure-Regime Families (kinds 23..35)
    // -------------------------------------------------------------------------

    private fun regimeStepCount(random: Random, policy: JunkGenerationPolicy, defaultMax: Int): Int {
        val budget = minOf(policy.maxMethodOperations, defaultMax).coerceAtLeast(1)
        val minSteps = minOf(6, budget)
        return random.nextInt(minSteps, budget + 1)
    }

    private fun MethodVisitor.sanitizeDoubleSlot(slot: Int) {
        val finite = Label()
        visitVarInsn(DLOAD, slot)
        visitInsn(DCONST_0)
        visitInsn(DMUL)
        visitInsn(DCONST_0)
        visitInsn(DCMPL)
        visitJumpInsn(IFEQ, finite)
        visitInsn(DCONST_1)
        visitVarInsn(DSTORE, slot)
        visitLabel(finite)
    }

    private fun MethodVisitor.sanitizeFloatSlot(slot: Int) {
        val finite = Label()
        visitVarInsn(FLOAD, slot)
        visitInsn(FCONST_0)
        visitInsn(FMUL)
        visitInsn(FCONST_0)
        visitInsn(FCMPL)
        visitJumpInsn(IFEQ, finite)
        visitInsn(FCONST_1)
        visitVarInsn(FSTORE, slot)
        visitLabel(finite)
    }

    private fun MethodVisitor.clampDoubleSlot(slot: Int) {
        sanitizeDoubleSlot(slot)
        val reset = Label()
        val done = Label()
        visitVarInsn(DLOAD, slot)
        visitLdcInsn(64.0)
        visitInsn(DCMPG)
        visitJumpInsn(IFGT, reset)
        visitVarInsn(DLOAD, slot)
        visitLdcInsn(-64.0)
        visitInsn(DCMPL)
        visitJumpInsn(IFLT, reset)
        visitJumpInsn(GOTO, done)
        visitLabel(reset)
        visitLdcInsn(1.5)
        visitVarInsn(DSTORE, slot)
        visitLabel(done)
    }

    private fun MethodVisitor.clampFloatSlot(slot: Int) {
        sanitizeFloatSlot(slot)
        val reset = Label()
        val done = Label()
        visitVarInsn(FLOAD, slot)
        visitLdcInsn(64.0f)
        visitInsn(FCMPG)
        visitJumpInsn(IFGT, reset)
        visitVarInsn(FLOAD, slot)
        visitLdcInsn(-64.0f)
        visitInsn(FCMPL)
        visitJumpInsn(IFLT, reset)
        visitJumpInsn(GOTO, done)
        visitLabel(reset)
        visitLdcInsn(1.5f)
        visitVarInsn(FSTORE, slot)
        visitLabel(done)
    }

    private fun MethodVisitor.pushSmallInt(value: Int) {
        when (value) {
            in -1..5 -> visitInsn(ICONST_0 + value)
            in Byte.MIN_VALUE..Byte.MAX_VALUE -> visitIntInsn(BIPUSH, value)
            in Short.MIN_VALUE..Short.MAX_VALUE -> visitIntInsn(SIPUSH, value)
            else -> visitLdcInsn(value)
        }
    }

    private fun MethodVisitor.pureIntRegimeLoop(
        accSlot: Int,
        tmpSlot: Int,
        random: Random,
        policy: JunkGenerationPolicy,
        maxSteps: Int = 12,
        includeDivision: Boolean = false,
        includeSwitch: Boolean = true,
    ) {
        val noLdc = policy.profile?.usesExpandedOpcodeRegimes == true
        fun pushInt(v: Int) = if (noLdc) pushSmallInt(v) else visitLdcInsn(v)
        visitVarInsn(ILOAD, accSlot)
        visitIntInsn(BIPUSH, 31)
        visitInsn(IAND)
        visitVarInsn(ISTORE, tmpSlot)
        repeat(regimeStepCount(random, policy, maxSteps)) { step ->
            when (random.nextInt(if (includeDivision) 8 else 6)) {
                0 -> {
                    visitIincInsn(accSlot, (step % 7) + 1)
                    visitIincInsn(tmpSlot, 3)
                }
                1 -> {
                    visitVarInsn(ILOAD, accSlot)
                    pushInt(step % 5 + 1)
                    visitInsn(if (step % 2 == 0) ISHL else IUSHR)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(IXOR)
                    visitVarInsn(ISTORE, accSlot)
                }
                2 -> {
                    visitVarInsn(ILOAD, accSlot)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(IMUL)
                    visitIincInsn(accSlot, 5)
                    visitVarInsn(ISTORE, tmpSlot)
                }
                3 -> if (includeSwitch) {
                    val l0 = Label(); val l1 = Label(); val l2 = Label(); val def = Label(); val end = Label()
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(ICONST_3)
                    visitInsn(IAND)
                    if (step % 2 == 0) {
                        visitTableSwitchInsn(0, 2, def, l0, l1, l2)
                    } else {
                        visitLookupSwitchInsn(def, intArrayOf(0, 1, 2), arrayOf(l0, l1, l2))
                    }
                    visitLabel(l0); visitIincInsn(accSlot, 11); visitJumpInsn(GOTO, end)
                    visitLabel(l1); visitVarInsn(ILOAD, accSlot); visitInsn(INEG); visitVarInsn(ISTORE, accSlot); visitJumpInsn(GOTO, end)
                    visitLabel(l2); visitVarInsn(ILOAD, accSlot); visitIntInsn(BIPUSH, 13); visitInsn(IXOR); visitVarInsn(ISTORE, accSlot); visitJumpInsn(GOTO, end)
                    visitLabel(def); visitIincInsn(accSlot, -3)
                    visitLabel(end)
                } else {
                    val branch = Label()
                    visitVarInsn(ILOAD, accSlot)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitJumpInsn(IF_ICMPLT, branch)
                    visitIincInsn(accSlot, -7)
                    visitLabel(branch)
                    visitIincInsn(tmpSlot, 2)
                }
                4 -> {
                    val skip = Label()
                    visitVarInsn(ILOAD, tmpSlot)
                    visitVarInsn(ILOAD, accSlot)
                    visitJumpInsn(IF_ICMPNE, skip)
                    visitIincInsn(accSlot, 17)
                    visitLabel(skip)
                    visitVarInsn(ILOAD, accSlot)
                    visitIntInsn(BIPUSH, 7)
                    visitInsn(IOR)
                    visitVarInsn(ISTORE, accSlot)
                }
                5 -> {
                    visitVarInsn(ILOAD, accSlot)
                    visitInsn(if (step % 2 == 0) I2S else I2B)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(ISUB)
                    visitVarInsn(ISTORE, accSlot)
                }
                6 -> {
                    visitVarInsn(ILOAD, accSlot)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitIntInsn(BIPUSH, 15)
                    visitInsn(IAND)
                    visitInsn(ICONST_1)
                    visitInsn(IOR)
                    visitInsn(IDIV)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(IADD)
                    visitVarInsn(ISTORE, accSlot)
                }
                else -> {
                    visitVarInsn(ILOAD, accSlot)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitIntInsn(BIPUSH, 15)
                    visitInsn(IAND)
                    visitInsn(ICONST_1)
                    visitInsn(IOR)
                    visitInsn(IREM)
                    visitIincInsn(tmpSlot, 1)
                    visitVarInsn(ISTORE, accSlot)
                }
            }
        }
    }

    private fun MethodVisitor.pureBitShiftRegimeLoop(
        accSlot: Int,
        tmpSlot: Int,
        random: Random,
        policy: JunkGenerationPolicy,
        maxSteps: Int = 12,
    ) {
        visitVarInsn(ILOAD, accSlot)
        pushSmallInt(31)
        visitInsn(IAND)
        visitVarInsn(ISTORE, tmpSlot)
        repeat(regimeStepCount(random, policy, maxSteps)) { step ->
            when (random.nextInt(6)) {
                0 -> {
                    visitVarInsn(ILOAD, accSlot)
                    pushSmallInt(step % 5 + 1)
                    visitInsn(ISHL)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(IXOR)
                    visitVarInsn(ISTORE, accSlot)
                }
                1 -> {
                    visitVarInsn(ILOAD, accSlot)
                    pushSmallInt(step % 7 + 1)
                    visitInsn(IUSHR)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(IOR)
                    visitVarInsn(ISTORE, accSlot)
                }
                2 -> {
                    visitVarInsn(ILOAD, accSlot)
                    pushSmallInt(step % 3 + 1)
                    visitInsn(ISHR)
                    visitVarInsn(ILOAD, tmpSlot)
                    visitInsn(IAND)
                    visitVarInsn(ILOAD, accSlot)
                    visitInsn(IXOR)
                    visitVarInsn(ISTORE, accSlot)
                }
                3 -> {
                    visitVarInsn(ILOAD, tmpSlot)
                    pushSmallInt(0x1F)
                    visitInsn(IAND)
                    visitInsn(ICONST_1)
                    visitInsn(IOR)
                    visitVarInsn(ILOAD, accSlot)
                    visitInsn(SWAP)
                    visitInsn(IREM)
                    visitVarInsn(ISTORE, tmpSlot)
                }
                4 -> {
                    visitVarInsn(ILOAD, accSlot)
                    visitInsn(INEG)
                    pushSmallInt((step * 3 + 5) and 63)
                    visitInsn(IXOR)
                    visitVarInsn(ISTORE, accSlot)
                }
                else -> {
                    visitVarInsn(ILOAD, tmpSlot)
                    pushSmallInt(3)
                    visitInsn(ISHL)
                    pushSmallInt(7)
                    visitInsn(IOR)
                    visitVarInsn(ISTORE, tmpSlot)
                }
            }
        }
    }

    private fun MethodVisitor.pureDoubleRegimeLoop(
        accSlot: Int,
        random: Random,
        policy: JunkGenerationPolicy,
        rounds: Int = 10,
    ) {
        if (policy.profile?.usesExpandedOpcodeRegimes == true) {
            repeat(regimeStepCount(random, policy, rounds)) { step ->
                when (step % 6) {
                    0 -> {
                        visitVarInsn(DLOAD, accSlot)
                        visitInsn(DCONST_1); visitInsn(DCONST_1); visitInsn(DADD); visitInsn(DCONST_1); visitInsn(DADD)
                        visitInsn(DDIV)
                        visitInsn(DCONST_1)
                        visitInsn(DADD)
                        visitVarInsn(DSTORE, accSlot)
                    }
                    1 -> {
                        visitVarInsn(DLOAD, accSlot)
                        visitInsn(DCONST_1); visitInsn(DCONST_1); visitInsn(DADD)
                        visitInsn(DDIV)
                        visitInsn(DCONST_1)
                        visitInsn(DCONST_1); visitInsn(DCONST_1); visitInsn(DADD)
                        visitInsn(DDIV)
                        visitInsn(DSUB)
                        visitVarInsn(DSTORE, accSlot)
                    }
                    2 -> {
                        visitVarInsn(DLOAD, accSlot)
                        visitInsn(DCONST_1); visitInsn(DCONST_1); visitInsn(DADD); visitInsn(DCONST_1); visitInsn(DADD)
                        visitInsn(DREM)
                        visitVarInsn(DSTORE, accSlot)
                    }
                    3 -> {
                        val keep = Label()
                        visitVarInsn(DLOAD, accSlot)
                        visitInsn(DCONST_0)
                        visitInsn(DCMPL)
                        visitJumpInsn(IFGE, keep)
                        visitVarInsn(DLOAD, accSlot)
                        visitInsn(DNEG)
                        visitVarInsn(DSTORE, accSlot)
                        visitLabel(keep)
                    }
                    4 -> {
                        visitVarInsn(DLOAD, accSlot)
                        visitInsn(DCONST_1); visitInsn(DCONST_1); visitInsn(DADD)
                        visitInsn(DMUL)
                        visitInsn(DCONST_1)
                        visitInsn(DSUB)
                        visitVarInsn(DSTORE, accSlot)
                    }
                    else -> {
                        val branch = Label()
                        visitVarInsn(DLOAD, accSlot)
                        pushSmallInt(16)
                        visitInsn(I2D)
                        visitInsn(DCMPG)
                        visitJumpInsn(IFLE, branch)
                        visitVarInsn(DLOAD, accSlot)
                        visitInsn(DCONST_1); visitInsn(DCONST_1); visitInsn(DADD); visitInsn(DCONST_1); visitInsn(DADD)
                        visitInsn(DDIV)
                        visitVarInsn(DSTORE, accSlot)
                        visitLabel(branch)
                    }
                }
            }
            return
        }
        repeat(regimeStepCount(random, policy, rounds)) { step ->
            when (step % 6) {
                0 -> {
                    visitVarInsn(DLOAD, accSlot)
                    visitLdcInsn(0.75)
                    visitInsn(DMUL)
                    visitLdcInsn(1.25)
                    visitInsn(DADD)
                    visitVarInsn(DSTORE, accSlot)
                }
                1 -> {
                    visitVarInsn(DLOAD, accSlot)
                    visitLdcInsn(2.5)
                    visitInsn(DDIV)
                    visitLdcInsn(0.5)
                    visitInsn(DSUB)
                    visitVarInsn(DSTORE, accSlot)
                }
                2 -> {
                    visitVarInsn(DLOAD, accSlot)
                    visitLdcInsn(3.25)
                    visitInsn(DREM)
                    visitVarInsn(DSTORE, accSlot)
                }
                3 -> {
                    val keep = Label()
                    visitVarInsn(DLOAD, accSlot)
                    visitInsn(DCONST_0)
                    visitInsn(DCMPL)
                    visitJumpInsn(IFGE, keep)
                    visitVarInsn(DLOAD, accSlot)
                    visitInsn(DNEG)
                    visitVarInsn(DSTORE, accSlot)
                    visitLabel(keep)
                }
                4 -> {
                    visitVarInsn(DLOAD, accSlot)
                    visitLdcInsn(1.125)
                    visitInsn(DMUL)
                    visitInsn(DCONST_1)
                    visitInsn(DSUB)
                    visitVarInsn(DSTORE, accSlot)
                }
                else -> {
                    val branch = Label()
                    visitVarInsn(DLOAD, accSlot)
                    visitLdcInsn(16.0)
                    visitInsn(DCMPG)
                    visitJumpInsn(IFLE, branch)
                    visitVarInsn(DLOAD, accSlot)
                    visitLdcInsn(0.25)
                    visitInsn(DMUL)
                    visitVarInsn(DSTORE, accSlot)
                    visitLabel(branch)
                }
            }
        }
    }

    private fun MethodVisitor.pureFloatRegimeLoop(
        accSlot: Int,
        random: Random,
        policy: JunkGenerationPolicy,
        rounds: Int = 10,
    ) {
        if (policy.profile?.usesExpandedOpcodeRegimes == true) {
            repeat(regimeStepCount(random, policy, rounds)) { step ->
                when (step % 6) {
                    0 -> {
                        visitVarInsn(FLOAD, accSlot)
                        visitInsn(FCONST_1); visitInsn(FCONST_1); visitInsn(FADD); visitInsn(FCONST_1); visitInsn(FADD)
                        visitInsn(FDIV)
                        visitInsn(FCONST_1)
                        visitInsn(FADD)
                        visitVarInsn(FSTORE, accSlot)
                    }
                    1 -> {
                        visitVarInsn(FLOAD, accSlot)
                        visitInsn(FCONST_1); visitInsn(FCONST_1); visitInsn(FADD)
                        visitInsn(FDIV)
                        visitInsn(FCONST_1)
                        visitInsn(FCONST_1); visitInsn(FCONST_1); visitInsn(FADD)
                        visitInsn(FDIV)
                        visitInsn(FSUB)
                        visitVarInsn(FSTORE, accSlot)
                    }
                    2 -> {
                        visitVarInsn(FLOAD, accSlot)
                        visitInsn(FCONST_1); visitInsn(FCONST_1); visitInsn(FADD); visitInsn(FCONST_1); visitInsn(FADD)
                        visitInsn(FREM)
                        visitVarInsn(FSTORE, accSlot)
                    }
                    3 -> {
                        val keep = Label()
                        visitVarInsn(FLOAD, accSlot)
                        visitInsn(FCONST_0)
                        visitInsn(FCMPL)
                        visitJumpInsn(IFGE, keep)
                        visitVarInsn(FLOAD, accSlot)
                        visitInsn(FNEG)
                        visitVarInsn(FSTORE, accSlot)
                        visitLabel(keep)
                    }
                    4 -> {
                        visitVarInsn(FLOAD, accSlot)
                        visitInsn(FCONST_1); visitInsn(FCONST_1); visitInsn(FADD)
                        visitInsn(FMUL)
                        visitInsn(FCONST_1)
                        visitInsn(FSUB)
                        visitVarInsn(FSTORE, accSlot)
                    }
                    else -> {
                        val branch = Label()
                        visitVarInsn(FLOAD, accSlot)
                        pushSmallInt(16)
                        visitInsn(I2F)
                        visitInsn(FCMPG)
                        visitJumpInsn(IFLE, branch)
                        visitVarInsn(FLOAD, accSlot)
                        visitInsn(FCONST_1); visitInsn(FCONST_1); visitInsn(FADD); visitInsn(FCONST_1); visitInsn(FADD)
                        visitInsn(FDIV)
                        visitVarInsn(FSTORE, accSlot)
                        visitLabel(branch)
                    }
                }
            }
            return
        }
        repeat(regimeStepCount(random, policy, rounds)) { step ->
            when (step % 6) {
                0 -> {
                    visitVarInsn(FLOAD, accSlot)
                    visitLdcInsn(0.75f)
                    visitInsn(FMUL)
                    visitLdcInsn(1.25f)
                    visitInsn(FADD)
                    visitVarInsn(FSTORE, accSlot)
                }
                1 -> {
                    visitVarInsn(FLOAD, accSlot)
                    visitLdcInsn(2.5f)
                    visitInsn(FDIV)
                    visitLdcInsn(0.5f)
                    visitInsn(FSUB)
                    visitVarInsn(FSTORE, accSlot)
                }
                2 -> {
                    visitVarInsn(FLOAD, accSlot)
                    visitLdcInsn(3.25f)
                    visitInsn(FREM)
                    visitVarInsn(FSTORE, accSlot)
                }
                3 -> {
                    val keep = Label()
                    visitVarInsn(FLOAD, accSlot)
                    visitInsn(FCONST_0)
                    visitInsn(FCMPL)
                    visitJumpInsn(IFGE, keep)
                    visitVarInsn(FLOAD, accSlot)
                    visitInsn(FNEG)
                    visitVarInsn(FSTORE, accSlot)
                    visitLabel(keep)
                }
                4 -> {
                    visitVarInsn(FLOAD, accSlot)
                    visitLdcInsn(1.125f)
                    visitInsn(FMUL)
                    visitInsn(FCONST_1)
                    visitInsn(FSUB)
                    visitVarInsn(FSTORE, accSlot)
                }
                else -> {
                    val branch = Label()
                    visitVarInsn(FLOAD, accSlot)
                    visitLdcInsn(16.0f)
                    visitInsn(FCMPG)
                    visitJumpInsn(IFLE, branch)
                    visitVarInsn(FLOAD, accSlot)
                    visitLdcInsn(0.25f)
                    visitInsn(FMUL)
                    visitVarInsn(FSTORE, accSlot)
                    visitLabel(branch)
                }
            }
        }
    }

    private fun MethodVisitor.pureLongRegimeLoop(
        accSlot: Int,
        random: Random,
        policy: JunkGenerationPolicy,
        rounds: Int = 10,
    ) {
        if (policy.profile?.usesExpandedOpcodeRegimes == true) {
            repeat(regimeStepCount(random, policy, rounds)) { step ->
                when (random.nextInt(6)) {
                    0 -> {
                        visitVarInsn(LLOAD, accSlot)
                        pushSmallInt(step * 17 + 5)
                        visitInsn(I2L)
                        visitInsn(LADD)
                        visitVarInsn(LSTORE, accSlot)
                    }
                    1 -> {
                        visitVarInsn(LLOAD, accSlot)
                        pushSmallInt(0xFF)
                        visitInsn(I2L)
                        visitInsn(LAND)
                        pushSmallInt(13)
                        visitInsn(I2L)
                        visitInsn(LMUL)
                        visitVarInsn(LLOAD, accSlot)
                        visitInsn(LXOR)
                        visitVarInsn(LSTORE, accSlot)
                    }
                    2 -> {
                        visitVarInsn(LLOAD, accSlot)
                        visitInsn(ICONST_2)
                        visitInsn(LSHL)
                        visitVarInsn(LLOAD, accSlot)
                        visitInsn(ICONST_3)
                        visitInsn(LUSHR)
                        visitInsn(LOR)
                        visitVarInsn(LSTORE, accSlot)
                    }
                    3 -> {
                        visitVarInsn(LLOAD, accSlot)
                        visitVarInsn(LLOAD, accSlot)
                        pushSmallInt(15)
                        visitInsn(I2L)
                        visitInsn(LAND)
                        visitInsn(LCONST_1)
                        visitInsn(LOR)
                        visitInsn(LDIV)
                        visitVarInsn(LSTORE, accSlot)
                    }
                    4 -> {
                        visitVarInsn(LLOAD, accSlot)
                        pushSmallInt(7)
                        visitInsn(I2L)
                        visitInsn(LREM)
                        visitVarInsn(LLOAD, accSlot)
                        visitInsn(LSUB)
                        visitVarInsn(LSTORE, accSlot)
                    }
                    else -> {
                        val keep = Label()
                        visitVarInsn(LLOAD, accSlot)
                        visitInsn(LCONST_0)
                        visitInsn(LCMP)
                        visitJumpInsn(IFGE, keep)
                        visitVarInsn(LLOAD, accSlot)
                        visitInsn(LNEG)
                        visitVarInsn(LSTORE, accSlot)
                        visitLabel(keep)
                    }
                }
            }
            return
        }
        repeat(regimeStepCount(random, policy, rounds)) { step ->
            when (random.nextInt(6)) {
                0 -> {
                    visitVarInsn(LLOAD, accSlot)
                    visitLdcInsn((step * 17L + 5L))
                    visitInsn(LADD)
                    visitVarInsn(LSTORE, accSlot)
                }
                1 -> {
                    visitVarInsn(LLOAD, accSlot)
                    visitLdcInsn(0xFFL)
                    visitInsn(LAND)
                    visitLdcInsn(13L)
                    visitInsn(LMUL)
                    visitVarInsn(LLOAD, accSlot)
                    visitInsn(LXOR)
                    visitVarInsn(LSTORE, accSlot)
                }
                2 -> {
                    visitVarInsn(LLOAD, accSlot)
                    visitInsn(ICONST_2)
                    visitInsn(LSHL)
                    visitVarInsn(LLOAD, accSlot)
                    visitInsn(ICONST_3)
                    visitInsn(LUSHR)
                    visitInsn(LOR)
                    visitVarInsn(LSTORE, accSlot)
                }
                3 -> {
                    visitVarInsn(LLOAD, accSlot)
                    visitVarInsn(LLOAD, accSlot)
                    visitLdcInsn(15L)
                    visitInsn(LAND)
                    visitInsn(LCONST_1)
                    visitInsn(LOR)
                    visitInsn(LDIV)
                    visitVarInsn(LSTORE, accSlot)
                }
                4 -> {
                    visitVarInsn(LLOAD, accSlot)
                    visitLdcInsn(7L)
                    visitInsn(LREM)
                    visitVarInsn(LLOAD, accSlot)
                    visitInsn(LSUB)
                    visitVarInsn(LSTORE, accSlot)
                }
                else -> {
                    val keep = Label()
                    visitVarInsn(LLOAD, accSlot)
                    visitInsn(LCONST_0)
                    visitInsn(LCMP)
                    visitJumpInsn(IFGE, keep)
                    visitVarInsn(LLOAD, accSlot)
                    visitInsn(LNEG)
                    visitVarInsn(LSTORE, accSlot)
                    visitLabel(keep)
                }
            }
        }
    }

    private fun MethodVisitor.pureArrayReadLoop(
        copySlot: Int,
        accSlot: Int,
        loadOpcode: Int,
        storeOpcode: Int,
        isLongAcc: Boolean,
        rounds: Int,
        random: Random,
    ) {
        repeat(rounds) { step ->
            val idx = step % 4
            if (step % 2 == 0) {
                visitVarInsn(ALOAD, copySlot)
                visitInsn(ICONST_0 + idx)
                visitInsn(loadOpcode)
                if (isLongAcc) {
                    if (loadOpcode != LALOAD) visitInsn(I2L)
                    visitVarInsn(LLOAD, accSlot)
                    visitInsn(LXOR)
                    visitVarInsn(LSTORE, accSlot)
                } else {
                    visitVarInsn(ILOAD, accSlot)
                    visitInsn(if (random.nextBoolean()) IADD else IXOR)
                    visitVarInsn(ISTORE, accSlot)
                }
            } else {
                visitVarInsn(ALOAD, copySlot)
                visitInsn(ICONST_0 + idx)
                if (isLongAcc) {
                    visitVarInsn(LLOAD, accSlot)
                    if (storeOpcode != LASTORE) {
                        visitInsn(L2I)
                        if (storeOpcode == BASTORE) visitInsn(I2B)
                    }
                } else {
                    visitVarInsn(ILOAD, accSlot)
                    when (storeOpcode) {
                        CASTORE -> visitInsn(I2C)
                        SASTORE -> visitInsn(I2S)
                    }
                }
                visitInsn(storeOpcode)
            }
        }
    }

    // R0 (kind = 23): (III)I — AtomicInteger + TABLESWITCH / IINC
    // Slots: 0=this, 1=a, 2=b, 3=c, 4=ai, 5=acc, 6=tmp
    private fun atomicIntSwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(23)) {
            visitTypeInsn(NEW, "java/util/concurrent/atomic/AtomicInteger")
            visitInsn(DUP)
            visitVarInsn(ILOAD, 1)
            visitMethodInsn(INVOKESPECIAL, "java/util/concurrent/atomic/AtomicInteger", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 4)

            visitVarInsn(ALOAD, 4)
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicInteger", "addAndGet", "(I)I", false)
            visitVarInsn(ISTORE, 5)
            visitVarInsn(ALOAD, 4)
            visitVarInsn(ILOAD, 2)
            visitVarInsn(ILOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicInteger", "compareAndSet", "(II)Z", false)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicInteger", "incrementAndGet", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicInteger", "decrementAndGet", "()I", false)
            visitInsn(IXOR)
            visitVarInsn(ALOAD, 4)
            visitVarInsn(ILOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicInteger", "getAndSet", "(I)I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicInteger", "get", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 5)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 5)

            pureIntRegimeLoop(5, 6, random, policy, maxSteps = 12, includeDivision = false, includeSwitch = true)
            visitVarInsn(ILOAD, 5)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R1 (kind = 24): (IIII)I — IntBuffer (indexed) + LOOKUPSWITCH / bitwise
    // Slots: 0=this, 1=a, 2=b, 3=c, 4=d, 5=ib, 6=acc, 7=tmp
    private fun intBufferSwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(24)) {
            visitInsn(ICONST_4)
            visitMethodInsn(INVOKESTATIC, "java/nio/IntBuffer", "allocate", "(I)Ljava/nio/IntBuffer;", false)
            visitVarInsn(ASTORE, 5)
            for (idx in 0..3) {
                visitVarInsn(ALOAD, 5)
                visitInsn(ICONST_0 + idx)
                visitVarInsn(ILOAD, idx + 1)
                visitMethodInsn(INVOKEVIRTUAL, "java/nio/IntBuffer", "put", "(II)Ljava/nio/IntBuffer;", false)
                visitInsn(POP)
            }
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/IntBuffer", "get", "(I)I", false)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/IntBuffer", "get", "(I)I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/IntBuffer", "capacity", "()I", false)
            visitInsn(IXOR)
            visitVarInsn(ALOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/IntBuffer", "remaining", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 6)

            pureIntRegimeLoop(6, 7, random, policy, maxSteps = 12, includeDivision = false, includeSwitch = true)
            visitVarInsn(ILOAD, 6)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R2 (kind = 25): (IZ)I — AtomicBoolean + conditional branches
    // Slots: 0=this, 1=a, 2=flag, 3=ab, 4=acc, 5=tmp
    private fun atomicBoolBranchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(25)) {
            visitTypeInsn(NEW, "java/util/concurrent/atomic/AtomicBoolean")
            visitInsn(DUP)
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKESPECIAL, "java/util/concurrent/atomic/AtomicBoolean", "<init>", "(Z)V", false)
            visitVarInsn(ASTORE, 3)

            visitVarInsn(ALOAD, 3)
            visitVarInsn(ILOAD, 2)
            visitInsn(ICONST_1)
            visitInsn(IXOR)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicBoolean", "getAndSet", "(Z)Z", false)
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_0)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicBoolean", "compareAndSet", "(ZZ)Z", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicBoolean", "set", "(Z)V", false)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicBoolean", "get", "()Z", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 1)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 4)

            pureIntRegimeLoop(4, 5, random, policy, maxSteps = 12, includeDivision = false, includeSwitch = false)
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R3 (kind = 26): (IIZ)I — ShortBuffer (indexed) + safe IDIV/IREM
    // Slots: 0=this, 1=a, 2=b, 3=flag, 4=sb, 5=acc, 6=tmp
    private fun shortBufferDivMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(26)) {
            visitInsn(ICONST_4)
            visitMethodInsn(INVOKESTATIC, "java/nio/ShortBuffer", "allocate", "(I)Ljava/nio/ShortBuffer;", false)
            visitVarInsn(ASTORE, 4)
            for (idx in 0..3) {
                visitVarInsn(ALOAD, 4)
                visitInsn(ICONST_0 + idx)
                visitVarInsn(ILOAD, if (idx % 2 == 0) 1 else 2)
                visitInsn(I2S)
                visitMethodInsn(INVOKEVIRTUAL, "java/nio/ShortBuffer", "put", "(IS)Ljava/nio/ShortBuffer;", false)
                visitInsn(POP)
            }
            visitVarInsn(ALOAD, 4)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/ShortBuffer", "get", "(I)S", false)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/ShortBuffer", "capacity", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 3)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 5)

            pureIntRegimeLoop(5, 6, random, policy, maxSteps = 12, includeDivision = true, includeSwitch = true)
            visitVarInsn(ILOAD, 5)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R4 (kind = 27): (SS)I — Byte + Arrays([Z) + I2S/I2B/switch
    // Slots: 0=this, 1=a, 2=b, 3=flags, 4=acc, 5=tmp
    private fun byteFlagArraySwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(27)) {
            visitInsn(ICONST_4)
            visitIntInsn(NEWARRAY, T_BOOLEAN)
            visitVarInsn(ASTORE, 3)
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([ZZ)V", false)
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_0)
            visitVarInsn(ILOAD, 1)
            visitInsn(ICONST_1)
            visitInsn(IAND)
            visitInsn(BASTORE)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "toString", "([Z)Ljava/lang/String;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([Z)I", false)

            visitVarInsn(ILOAD, 1)
            visitInsn(I2B)
            visitMethodInsn(INVOKESTATIC, "java/lang/Byte", "valueOf", "(B)Ljava/lang/Byte;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Byte", "byteValue", "()B", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 1)
            visitInsn(I2B)
            visitVarInsn(ILOAD, 2)
            visitInsn(I2B)
            visitMethodInsn(INVOKESTATIC, "java/lang/Byte", "compare", "(BB)I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_0)
            visitInsn(BALOAD)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 4)

            if (policy.profile?.usesExpandedOpcodeRegimes == true) {
                pureArrayReadLoop(copySlot = 3, accSlot = 4, loadOpcode = BALOAD, storeOpcode = BASTORE, isLongAcc = false, rounds = 10, random = random)
            } else {
                pureIntRegimeLoop(4, 5, random, policy, maxSteps = 12, includeDivision = false, includeSwitch = true)
            }
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R5 (kind = 28): (BB)I — Properties + pure bitwise shift loop
    // Slots: 0=this, 1=a, 2=b, 3=props, 4=acc, 5=tmp
    private fun propertiesBitwiseMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(28)) {
            newObject("java/util/Properties")
            visitVarInsn(ASTORE, 3)
            for (k in 0..2) {
                visitVarInsn(ALOAD, 3)
                visitLdcInsn("k$k")
                visitLdcInsn("v$k")
                visitMethodInsn(INVOKEVIRTUAL, "java/util/Properties", "setProperty", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;", false)
                visitInsn(POP)
            }
            visitVarInsn(ALOAD, 3)
            visitLdcInsn("k1")
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Properties", "containsKey", "(Ljava/lang/Object;)Z", false)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Properties", "size", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Properties", "stringPropertyNames", "()Ljava/util/Set;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 3)
            visitLdcInsn("k2")
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Properties", "remove", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Properties", "isEmpty", "()Z", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 1)
            visitVarInsn(ILOAD, 2)
            visitInsn(IXOR)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 4)

            if (policy.profile?.usesExpandedOpcodeRegimes == true) {
                pureBitShiftRegimeLoop(4, 5, random, policy, maxSteps = 12)
            } else {
                pureIntRegimeLoop(4, 5, random, policy, maxSteps = 12, includeDivision = true, includeSwitch = false)
            }
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R5/R6 (kind = 29): (CC)I — CharBuffer (indexed) + I2C / LOOKUPSWITCH
    // Slots: 0=this, 1=a, 2=b, 3=cb, 4=acc, 5=tmp
    private fun charBufferLookupMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(29)) {
            visitInsn(ICONST_4)
            visitMethodInsn(INVOKESTATIC, "java/nio/CharBuffer", "allocate", "(I)Ljava/nio/CharBuffer;", false)
            visitVarInsn(ASTORE, 3)
            for (idx in 0..3) {
                visitVarInsn(ALOAD, 3)
                visitInsn(ICONST_0 + idx)
                visitVarInsn(ILOAD, if (idx % 2 == 0) 1 else 2)
                visitInsn(I2C)
                visitMethodInsn(INVOKEVIRTUAL, "java/nio/CharBuffer", "put", "(IC)Ljava/nio/CharBuffer;", false)
                visitInsn(POP)
            }
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/CharBuffer", "get", "(I)C", false)
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/CharBuffer", "charAt", "(I)C", false)
            visitInsn(ISUB)
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/CharBuffer", "length", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 3)
            visitInsn(ICONST_0)
            visitInsn(ICONST_2)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/CharBuffer", "subSequence", "(II)Ljava/lang/CharSequence;", false)
            visitInsn(POP)
            visitVarInsn(ISTORE, 4)

            if (policy.profile?.usesExpandedOpcodeRegimes == true) {
                repeat(regimeStepCount(random, policy, 10)) { step ->
                    val idx = step and 3
                    visitVarInsn(ALOAD, 3)
                    pushSmallInt(idx)
                    visitMethodInsn(INVOKEVIRTUAL, "java/nio/CharBuffer", "get", "(I)C", false)
                    visitVarInsn(ILOAD, 4)
                    visitInsn(IXOR)
                    visitInsn(if (step % 2 == 0) I2C else I2S)
                    visitVarInsn(ISTORE, 4)
                    visitVarInsn(ALOAD, 3)
                    pushSmallInt((idx + 1) and 3)
                    visitVarInsn(ILOAD, 4)
                    visitInsn(I2C)
                    visitMethodInsn(INVOKEVIRTUAL, "java/nio/CharBuffer", "put", "(IC)Ljava/nio/CharBuffer;", false)
                    visitInsn(POP)
                }
            } else {
                pureIntRegimeLoop(4, 5, random, policy, maxSteps = 12, includeDivision = false, includeSwitch = true)
            }
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R7 (kind = 30): (DDD)D — DoubleBuffer (indexed) + pure double arithmetic regime
    // Slots: 0=this, 1-2=a, 3-4=b, 5-6=c, 7=db, 8-9=acc
    private fun doubleBufferArithmeticMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(30)) {
            clampDoubleSlot(1)
            clampDoubleSlot(3)
            clampDoubleSlot(5)
            visitInsn(ICONST_4)
            visitMethodInsn(INVOKESTATIC, "java/nio/DoubleBuffer", "allocate", "(I)Ljava/nio/DoubleBuffer;", false)
            visitVarInsn(ASTORE, 7)
            visitVarInsn(ALOAD, 7)
            visitInsn(ICONST_0)
            visitVarInsn(DLOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/DoubleBuffer", "put", "(ID)Ljava/nio/DoubleBuffer;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 7)
            visitInsn(ICONST_1)
            visitVarInsn(DLOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/DoubleBuffer", "put", "(ID)Ljava/nio/DoubleBuffer;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 7)
            visitInsn(ICONST_2)
            visitVarInsn(DLOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/DoubleBuffer", "put", "(ID)Ljava/nio/DoubleBuffer;", false)
            visitInsn(POP)

            visitVarInsn(ALOAD, 7)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/DoubleBuffer", "get", "(I)D", false)
            visitVarInsn(ALOAD, 7)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/DoubleBuffer", "get", "(I)D", false)
            visitInsn(DADD)
            visitVarInsn(ALOAD, 7)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/DoubleBuffer", "capacity", "()I", false)
            visitInsn(I2D)
            visitInsn(DADD)
            visitVarInsn(DSTORE, 8)

            pureDoubleRegimeLoop(8, random, policy, rounds = 12)
            clampDoubleSlot(8)
            visitVarInsn(DLOAD, 8)
            policy.profile?.let { emitProfileDoubleStamp(it) }
            visitInsn(DRETURN)
        }
    }

    // R8 (kind = 31): (FFF)F — FloatBuffer (indexed) + pure float arithmetic regime
    // Slots: 0=this, 1=a, 2=b, 3=c, 4=fb, 5=acc
    private fun floatBufferArithmeticMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(31)) {
            clampFloatSlot(1)
            clampFloatSlot(2)
            clampFloatSlot(3)
            visitInsn(ICONST_4)
            visitMethodInsn(INVOKESTATIC, "java/nio/FloatBuffer", "allocate", "(I)Ljava/nio/FloatBuffer;", false)
            visitVarInsn(ASTORE, 4)
            for (idx in 0..2) {
                visitVarInsn(ALOAD, 4)
                visitInsn(ICONST_0 + idx)
                visitVarInsn(FLOAD, idx + 1)
                visitMethodInsn(INVOKEVIRTUAL, "java/nio/FloatBuffer", "put", "(IF)Ljava/nio/FloatBuffer;", false)
                visitInsn(POP)
            }
            visitVarInsn(ALOAD, 4)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/FloatBuffer", "get", "(I)F", false)
            visitVarInsn(ALOAD, 4)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/FloatBuffer", "get", "(I)F", false)
            visitInsn(FADD)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/FloatBuffer", "capacity", "()I", false)
            visitInsn(I2F)
            visitInsn(FADD)
            visitVarInsn(FSTORE, 5)

            pureFloatRegimeLoop(5, random, policy, rounds = 12)
            clampFloatSlot(5)
            visitVarInsn(FLOAD, 5)
            policy.profile?.let { emitProfileFloatStamp(it) }
            visitInsn(FRETURN)
        }
    }

    // R9 (kind = 32): (DF)D — StrictMath disjoint subset + D/F arithmetic
    // Slots: 0=this, 1-2=a, 3=b, 4-5=acc
    private fun strictMathHyperbolicMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(32)) {
            sanitizeDoubleSlot(1)
            sanitizeFloatSlot(3)
            visitVarInsn(DLOAD, 1)
            visitVarInsn(FLOAD, 3)
            visitInsn(F2D)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "atan2", "(DD)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "sinh", "(D)D", false)
            visitVarInsn(DSTORE, 4)

            visitVarInsn(DLOAD, 4)
            visitInsn(DCONST_1)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "atan2", "(DD)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "cosh", "(D)D", false)
            visitVarInsn(DLOAD, 4)
            visitInsn(DCONST_1)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "atan2", "(DD)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "expm1", "(D)D", false)
            visitInsn(DADD)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "cbrt", "(D)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "rint", "(D)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "floor", "(D)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "ceil", "(D)D", false)
            visitVarInsn(DSTORE, 4)

            // Bound input for log1p into [0, pi/2] without touching StrictMath.abs (exclusive to F0).
            val nonNeg = Label()
            visitVarInsn(DLOAD, 4)
            visitInsn(DCONST_0)
            visitInsn(DCMPL)
            visitJumpInsn(IFGE, nonNeg)
            visitVarInsn(DLOAD, 4)
            visitInsn(DNEG)
            visitVarInsn(DSTORE, 4)
            visitLabel(nonNeg)
            visitVarInsn(DLOAD, 4)
            visitInsn(DCONST_1)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "atan2", "(DD)D", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "log1p", "(D)D", false)
            visitInsn(D2F)
            visitInsn(F2D)
            visitVarInsn(DSTORE, 4)

            pureDoubleRegimeLoop(4, random, policy, rounds = 10)
            clampDoubleSlot(4)
            visitVarInsn(DLOAD, 4)
            policy.profile?.let { emitProfileDoubleStamp(it) }
            visitInsn(DRETURN)
        }
    }

    // R10 (kind = 33): ([F)F — float[] + StrictMath(float) + FALOAD/FASTORE loop
    // Slots: 0=this, 1=arr, 2=copy, 3=acc, 4=tmp
    private fun floatArrayStrictMathMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(33)) {
            copyBoundedArray(1, 2, "[F", T_FLOAT, 16) { idx ->
                visitLdcInsn(idx * 1.25f + 0.5f)
                visitInsn(FASTORE)
            }
            visitVarInsn(ALOAD, 2)
            visitInsn(ICONST_0)
            visitInsn(FALOAD)
            visitVarInsn(FSTORE, 3)
            clampFloatSlot(3)

            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([F)I", false)
            visitInsn(I2F)
            visitVarInsn(FLOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "abs", "(F)F", false)
            visitLdcInsn(1.0f)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "max", "(FF)F", false)
            visitLdcInsn(32.0f)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "min", "(FF)F", false)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "signum", "(F)F", false)
            visitVarInsn(FLOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "ulp", "(F)F", false)
            visitInsn(FADD)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "round", "(F)I", false)
            visitInsn(I2F)
            visitInsn(FADD)
            visitVarInsn(FSTORE, 3)
            clampFloatSlot(3)

            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "sort", "([F)V", false)
            visitLdcInsn(4)
            visitIntInsn(NEWARRAY, T_FLOAT)
            visitVarInsn(ASTORE, 4)
            visitVarInsn(ALOAD, 4)
            visitVarInsn(FLOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([FF)V", false)
            visitVarInsn(ALOAD, 2)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "equals", "([F[F)Z", false)
            visitInsn(POP)

            repeat(regimeStepCount(random, policy, 10)) { step ->
                val idx = step % 4
                if (step % 2 == 0) {
                    visitVarInsn(ALOAD, 2)
                    visitInsn(ICONST_0 + idx)
                    visitInsn(FALOAD)
                    visitVarInsn(FSTORE, 5)
                    clampFloatSlot(5)
                    visitVarInsn(FLOAD, 3)
                    visitVarInsn(FLOAD, 5)
                    visitInsn(FADD)
                    visitVarInsn(FSTORE, 3)
                } else {
                    visitVarInsn(ALOAD, 2)
                    visitInsn(ICONST_0 + idx)
                    visitVarInsn(FLOAD, 3)
                    visitInsn(FASTORE)
                }
            }
            pureFloatRegimeLoop(3, random, policy, rounds = 6)
            clampFloatSlot(3)
            visitVarInsn(FLOAD, 3)
            policy.profile?.let { emitProfileFloatStamp(it) }
            visitInsn(FRETURN)
        }
    }

    // R11 (kind = 34): (JJJ)J — AtomicLong + LongBuffer (indexed) + pure long loop
    // Slots: 0=this, 1-2=a, 3-4=b, 5-6=c, 7=al, 8=lb, 9-10=acc
    private fun atomicLongBufferMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(34)) {
            visitTypeInsn(NEW, "java/util/concurrent/atomic/AtomicLong")
            visitInsn(DUP)
            visitVarInsn(LLOAD, 1)
            visitMethodInsn(INVOKESPECIAL, "java/util/concurrent/atomic/AtomicLong", "<init>", "(J)V", false)
            visitVarInsn(ASTORE, 7)

            visitInsn(ICONST_4)
            visitMethodInsn(INVOKESTATIC, "java/nio/LongBuffer", "allocate", "(I)Ljava/nio/LongBuffer;", false)
            visitVarInsn(ASTORE, 8)
            visitVarInsn(ALOAD, 8)
            visitInsn(ICONST_0)
            visitVarInsn(LLOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/LongBuffer", "put", "(IJ)Ljava/nio/LongBuffer;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 8)
            visitInsn(ICONST_1)
            visitVarInsn(LLOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/LongBuffer", "put", "(IJ)Ljava/nio/LongBuffer;", false)
            visitInsn(POP)

            visitVarInsn(ALOAD, 7)
            visitVarInsn(LLOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLong", "addAndGet", "(J)J", false)
            visitVarInsn(ALOAD, 7)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLong", "incrementAndGet", "()J", false)
            visitInsn(LXOR)
            visitVarInsn(ALOAD, 7)
            visitVarInsn(LLOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLong", "getAndSet", "(J)J", false)
            visitInsn(LADD)
            visitVarInsn(ALOAD, 7)
            visitVarInsn(LLOAD, 5)
            visitVarInsn(LLOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLong", "compareAndSet", "(JJ)Z", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 7)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLong", "get", "()J", false)
            visitInsn(LXOR)
            visitVarInsn(ALOAD, 8)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/LongBuffer", "get", "(I)J", false)
            visitInsn(LADD)
            visitVarInsn(ALOAD, 8)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/LongBuffer", "capacity", "()I", false)
            visitInsn(I2L)
            visitInsn(LXOR)
            visitVarInsn(LSTORE, 9)

            pureLongRegimeLoop(9, random, policy, rounds = 12)
            visitVarInsn(LLOAD, 9)
            policy.profile?.let { emitProfileLongStamp(it) }
            visitInsn(LRETURN)
        }
    }

    // R12 (kind = 35): (JJI)J — UUID + Random(seed) + pure long bit/shift loop
    // Slots: 0=this, 1-2=a, 3-4=b, 5=mode, 6=rng, 7=uuid, 8-9=acc
    private fun uuidRandomLongMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(35)) {
            visitTypeInsn(NEW, "java/util/Random")
            visitInsn(DUP)
            visitVarInsn(LLOAD, 1)
            visitVarInsn(LLOAD, 3)
            visitInsn(LXOR)
            visitMethodInsn(INVOKESPECIAL, "java/util/Random", "<init>", "(J)V", false)
            visitVarInsn(ASTORE, 6)

            visitVarInsn(ALOAD, 6)
            visitVarInsn(LLOAD, 1)
            visitVarInsn(ILOAD, 5)
            visitInsn(I2L)
            visitInsn(LADD)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Random", "setSeed", "(J)V", false)

            visitTypeInsn(NEW, "java/util/UUID")
            visitInsn(DUP)
            visitVarInsn(ALOAD, 6)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Random", "nextLong", "()J", false)
            visitVarInsn(ALOAD, 6)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Random", "nextLong", "()J", false)
            visitMethodInsn(INVOKESPECIAL, "java/util/UUID", "<init>", "(JJ)V", false)
            visitVarInsn(ASTORE, 7)

            visitVarInsn(ALOAD, 7)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/UUID", "getMostSignificantBits", "()J", false)
            visitVarInsn(ALOAD, 7)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/UUID", "getLeastSignificantBits", "()J", false)
            visitInsn(LXOR)
            visitVarInsn(ALOAD, 7)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/UUID", "version", "()I", false)
            visitVarInsn(ALOAD, 7)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/UUID", "variant", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 6)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Random", "nextInt", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 6)
            visitIntInsn(BIPUSH, 64)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Random", "nextInt", "(I)I", false)
            visitInsn(IADD)
            visitInsn(I2L)
            visitInsn(LXOR)
            visitVarInsn(LSTORE, 8)

            pureLongRegimeLoop(8, random, policy, rounds = 12)
            visitVarInsn(LLOAD, 8)
            policy.profile?.let { emitProfileLongStamp(it) }
            visitInsn(LRETURN)
        }
    }

    // -------------------------------------------------------------------------
    // V32 New Families (kinds 36..51)
    // -------------------------------------------------------------------------

    // R0 (kind = 36): (IIIZ)I — AtomicIntegerArray + pureIntRegimeLoop
    // Slots: 0=this, 1=a, 2=b, 3=c, 4=flag, 5=arr, 6=acc, 7=tmp
    private fun atomicIntArraySwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(36)) {
            visitTypeInsn(NEW, "java/util/concurrent/atomic/AtomicIntegerArray")
            visitInsn(DUP)
            pushSmallInt(4)
            visitMethodInsn(INVOKESPECIAL, "java/util/concurrent/atomic/AtomicIntegerArray", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 5)

            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_0)
            visitVarInsn(ILOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicIntegerArray", "set", "(II)V", false)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_1)
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicIntegerArray", "set", "(II)V", false)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_0)
            visitVarInsn(ILOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicIntegerArray", "addAndGet", "(II)I", false)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_1)
            visitVarInsn(ILOAD, 2)
            visitVarInsn(ILOAD, 3)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicIntegerArray", "compareAndSet", "(III)Z", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicIntegerArray", "get", "(I)I", false)
            visitInsn(IXOR)
            visitVarInsn(ALOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicIntegerArray", "length", "()I", false)
            visitVarInsn(ILOAD, 4)
            visitInsn(IADD)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 6)

            pureIntRegimeLoop(6, 7, random, policy, maxSteps = 12, includeDivision = true, includeSwitch = true)
            visitVarInsn(ILOAD, 6)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R1 (kind = 37): (IJI)I — AtomicLongArray + pureBitShiftRegimeLoop
    // Slots: 0=this, 1=a, 2-3=b, 4=c, 5=arr, 6=acc, 7=tmp
    private fun atomicLongArrayShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(37)) {
            visitTypeInsn(NEW, "java/util/concurrent/atomic/AtomicLongArray")
            visitInsn(DUP)
            pushSmallInt(4)
            visitMethodInsn(INVOKESPECIAL, "java/util/concurrent/atomic/AtomicLongArray", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 5)

            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_0)
            visitVarInsn(LLOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLongArray", "set", "(IJ)V", false)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_0)
            visitVarInsn(ILOAD, 1)
            visitInsn(I2L)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLongArray", "addAndGet", "(IJ)J", false)
            visitInsn(L2I)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_1)
            visitInsn(LCONST_0)
            visitVarInsn(LLOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLongArray", "compareAndSet", "(IJJ)Z", false)
            visitInsn(IXOR)
            visitVarInsn(ALOAD, 5)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLongArray", "get", "(I)J", false)
            visitInsn(L2I)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicLongArray", "length", "()I", false)
            visitVarInsn(ILOAD, 4)
            visitInsn(IXOR)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 6)

            pureBitShiftRegimeLoop(6, 7, random, policy, maxSteps = 12)
            visitVarInsn(ILOAD, 6)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R1 (kind = 38): (IIIB)I — ByteOrder + Integer bits + pureBitShiftRegimeLoop
    // Slots: 0=this, 1=a, 2=b, 3=c, 4=d, 5=order, 6=acc, 7=tmp
    private fun byteOrderBitShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(38)) {
            visitMethodInsn(INVOKESTATIC, "java/nio/ByteOrder", "nativeOrder", "()Ljava/nio/ByteOrder;", false)
            visitVarInsn(ASTORE, 5)
            visitVarInsn(ALOAD, 5)
            visitFieldInsn(GETSTATIC, "java/nio/ByteOrder", "BIG_ENDIAN", "Ljava/nio/ByteOrder;")
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Object", "equals", "(Ljava/lang/Object;)Z", false)
            visitVarInsn(ALOAD, 5)
            visitFieldInsn(GETSTATIC, "java/nio/ByteOrder", "LITTLE_ENDIAN", "Ljava/nio/ByteOrder;")
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Object", "equals", "(Ljava/lang/Object;)Z", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 5)
            visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteOrder", "toString", "()Ljava/lang/String;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "length", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "highestOneBit", "(I)I", false)
            visitInsn(IXOR)
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "lowestOneBit", "(I)I", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "reverse", "(I)I", false)
            visitInsn(IXOR)
            visitVarInsn(ILOAD, 4)
            visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "signum", "(I)I", false)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 6)

            pureBitShiftRegimeLoop(6, 7, random, policy, maxSteps = 12)
            visitVarInsn(ILOAD, 6)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R1 (kind = 39): (ICI)I — Character + pureBitShiftRegimeLoop
    // Slots: 0=this, 1=a, 2=c, 3=radix, 4=acc, 5=tmp
    private fun charDigitBitShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(39)) {
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Character", "reverseBytes", "(C)C", false)
            visitVarInsn(ILOAD, 2)
            pushSmallInt(16)
            visitMethodInsn(INVOKESTATIC, "java/lang/Character", "digit", "(CI)I", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 1)
            pushSmallInt(15)
            visitInsn(IAND)
            pushSmallInt(16)
            visitMethodInsn(INVOKESTATIC, "java/lang/Character", "forDigit", "(II)C", false)
            visitInsn(IXOR)
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Character", "getNumericValue", "(C)I", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 3)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 4)

            pureBitShiftRegimeLoop(4, 5, random, policy, maxSteps = 12)
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R1 (kind = 40): (ISI)I — Short + pureBitShiftRegimeLoop
    // Slots: 0=this, 1=a, 2=s, 3=c, 4=acc, 5=tmp
    private fun shortReverseBitShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(40)) {
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Short", "reverseBytes", "(S)S", false)
            visitVarInsn(ILOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Short", "valueOf", "(S)Ljava/lang/Short;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Short", "shortValue", "()S", false)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 2)
            visitVarInsn(ILOAD, 3)
            visitInsn(I2S)
            visitMethodInsn(INVOKESTATIC, "java/lang/Short", "compare", "(SS)I", false)
            visitInsn(IXOR)
            visitVarInsn(ILOAD, 1)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 4)

            pureBitShiftRegimeLoop(4, 5, random, policy, maxSteps = 12)
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R2 (kind = 41): (DDI)D — StrictMath roots/ulp/signum + pureDoubleRegimeLoop
    // Slots: 0=this, 1-2=a, 3-4=b, 5=n, 6-7=acc
    private fun strictMathRootsDoubleMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(41)) {
            clampDoubleSlot(1)
            clampDoubleSlot(3)
            visitVarInsn(DLOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "cbrt", "(D)D", false)
            visitVarInsn(DLOAD, 1)
            visitVarInsn(DLOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "hypot", "(DD)D", false)
            visitInsn(DADD)
            visitVarInsn(DLOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "rint", "(D)D", false)
            visitInsn(DSUB)
            visitVarInsn(DLOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "ulp", "(D)D", false)
            visitInsn(DADD)
            visitVarInsn(DLOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/lang/StrictMath", "signum", "(D)D", false)
            visitInsn(DADD)
            visitVarInsn(ILOAD, 5)
            pushSmallInt(15)
            visitInsn(IAND)
            visitInsn(I2D)
            visitInsn(DADD)
            visitVarInsn(DSTORE, 6)

            pureDoubleRegimeLoop(6, random, policy, rounds = 10)
            clampDoubleSlot(6)
            visitVarInsn(DLOAD, 6)
            policy.profile?.let { emitProfileDoubleStamp(it) }
            visitInsn(DRETURN)
        }
    }

    // R3 (kind = 42): (FFI)F — Math copySign/nextAfter/ulp/scalb/signum + pureFloatRegimeLoop
    // Slots: 0=this, 1=a, 2=b, 3=n, 4=acc
    private fun mathCopySignFloatMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(42)) {
            clampFloatSlot(1)
            clampFloatSlot(2)
            visitVarInsn(FLOAD, 1)
            visitVarInsn(FLOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "copySign", "(FF)F", false)
            visitVarInsn(FLOAD, 1)
            visitVarInsn(FLOAD, 2)
            visitInsn(F2D)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "nextAfter", "(FD)F", false)
            visitInsn(FADD)
            visitVarInsn(FLOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "ulp", "(F)F", false)
            visitInsn(FADD)
            visitVarInsn(FLOAD, 1)
            visitVarInsn(ILOAD, 3)
            pushSmallInt(3)
            visitInsn(IAND)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "scalb", "(FI)F", false)
            visitInsn(FSUB)
            visitVarInsn(FLOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/lang/Math", "signum", "(F)F", false)
            visitInsn(FADD)
            visitVarInsn(FSTORE, 4)

            pureFloatRegimeLoop(4, random, policy, rounds = 10)
            clampFloatSlot(4)
            visitVarInsn(FLOAD, 4)
            policy.profile?.let { emitProfileFloatStamp(it) }
            visitInsn(FRETURN)
        }
    }

    // R4 (kind = 43): (JZZ)J — Long bit order/signum + pureLongRegimeLoop
    // Slots: 0=this, 1-2=a, 3=f1, 4=f2, 5-6=acc
    private fun longBitOrderArithmeticMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(43)) {
            visitVarInsn(LLOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Long", "reverse", "(J)J", false)
            visitVarInsn(LLOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Long", "reverseBytes", "(J)J", false)
            visitInsn(LXOR)
            visitVarInsn(LLOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Long", "highestOneBit", "(J)J", false)
            visitInsn(LADD)
            visitVarInsn(LLOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Long", "lowestOneBit", "(J)J", false)
            visitInsn(LXOR)
            visitVarInsn(LLOAD, 1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Long", "signum", "(J)I", false)
            visitInsn(I2L)
            visitInsn(LADD)
            visitVarInsn(LLOAD, 1)
            visitInsn(LCONST_1)
            visitMethodInsn(INVOKESTATIC, "java/lang/Long", "compare", "(JJ)I", false)
            visitVarInsn(ILOAD, 3)
            visitVarInsn(ILOAD, 4)
            visitInsn(IADD)
            visitInsn(IADD)
            visitInsn(I2L)
            visitInsn(LADD)
            visitVarInsn(LSTORE, 5)

            pureLongRegimeLoop(5, random, policy, rounds = 12)
            visitVarInsn(LLOAD, 5)
            policy.profile?.let { emitProfileLongStamp(it) }
            visitInsn(LRETURN)
        }
    }

    // R6 (kind = 44): ([I[I)I — two int[] + Arrays + IALOAD/IASTORE
    // Slots: 0=this, 1=a, 2=b, 3=ca, 4=cb, 5=acc, 6=fillArr
    private fun twoIntArraysMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(44)) {
            copyBoundedArray(1, 3, "[I", T_INT, 16) { idx ->
                pushSmallInt(idx * 7 + 3)
                visitInsn(IASTORE)
            }
            copyBoundedArray(2, 4, "[I", T_INT, 16) { idx ->
                pushSmallInt(idx * 11 + 5)
                visitInsn(IASTORE)
            }
            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([I)I", false)
            visitVarInsn(ALOAD, 3)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "equals", "([I[I)Z", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 3)
            visitInsn(ARRAYLENGTH)
            visitVarInsn(ALOAD, 4)
            visitInsn(ARRAYLENGTH)
            visitInsn(IADD)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 5)

            pushSmallInt(4)
            visitIntInsn(NEWARRAY, T_INT)
            visitVarInsn(ASTORE, 6)
            visitVarInsn(ALOAD, 6)
            visitVarInsn(ILOAD, 5)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([II)V", false)

            repeat(regimeStepCount(random, policy, 10)) { step ->
                val idx = step and 3
                val targetSlot = if (step % 2 == 0) 3 else 4
                visitVarInsn(ALOAD, targetSlot)
                pushSmallInt(idx)
                visitInsn(IALOAD)
                visitVarInsn(ALOAD, 6)
                pushSmallInt(idx)
                visitInsn(IALOAD)
                visitInsn(IXOR)
                visitVarInsn(ILOAD, 5)
                visitInsn(IADD)
                visitVarInsn(ISTORE, 5)
                visitVarInsn(ALOAD, 6)
                pushSmallInt((idx + 1) and 3)
                visitVarInsn(ILOAD, 5)
                visitInsn(IASTORE)
            }
            visitVarInsn(ILOAD, 5)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R6 (kind = 45): ([ZI)I — boolean[] + Arrays + BALOAD/BASTORE
    // Slots: 0=this, 1=arr, 2=seed, 3=copy, 4=acc, 5=fillArr
    private fun booleanArrayMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(45)) {
            copyBoundedArray(1, 3, "[Z", T_BOOLEAN, 16) { idx ->
                visitInsn(if (idx % 2 == 0) ICONST_1 else ICONST_0)
                visitInsn(BASTORE)
            }
            pushSmallInt(4)
            visitIntInsn(NEWARRAY, T_BOOLEAN)
            visitVarInsn(ASTORE, 5)
            visitVarInsn(ALOAD, 5)
            visitVarInsn(ILOAD, 2)
            visitInsn(ICONST_1)
            visitInsn(IAND)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "fill", "([ZZ)V", false)

            visitVarInsn(ALOAD, 3)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([Z)I", false)
            visitVarInsn(ALOAD, 3)
            visitVarInsn(ALOAD, 5)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "equals", "([Z[Z)Z", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 3)
            visitInsn(ARRAYLENGTH)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 2)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 4)

            pureArrayReadLoop(copySlot = 3, accSlot = 4, loadOpcode = BALOAD, storeOpcode = BASTORE, isLongAcc = false, rounds = 10, random = random)
            visitVarInsn(ILOAD, 4)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R6 (kind = 46): ([Ljava/lang/String;)I — String[] + Arrays + AALOAD/AASTORE
    // Slots: 0=this, 1=arr, 2=local, 3=acc, 4=n
    private fun stringArrayMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(46)) {
            pushSmallInt(4)
            visitTypeInsn(ANEWARRAY, "java/lang/String")
            visitVarInsn(ASTORE, 2)
            for (idx in 0..3) {
                visitVarInsn(ALOAD, 2)
                pushSmallInt(idx)
                visitLdcInsn("v$idx")
                visitInsn(AASTORE)
            }
            val skipCopy = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, skipCopy)
            visitVarInsn(ALOAD, 1)
            visitInsn(ARRAYLENGTH)
            visitInsn(DUP)
            pushSmallInt(4)
            val lenOk = Label()
            visitJumpInsn(IF_ICMPLE, lenOk)
            visitInsn(POP)
            pushSmallInt(4)
            visitLabel(lenOk)
            visitVarInsn(ISTORE, 4)
            for (idx in 0..3) {
                val skipElem = Label()
                visitVarInsn(ILOAD, 4)
                pushSmallInt(idx)
                visitJumpInsn(IF_ICMPLE, skipElem)
                visitVarInsn(ALOAD, 1)
                pushSmallInt(idx)
                visitInsn(AALOAD)
                visitJumpInsn(IFNULL, skipElem)
                visitVarInsn(ALOAD, 2)
                pushSmallInt(idx)
                visitVarInsn(ALOAD, 1)
                pushSmallInt(idx)
                visitInsn(AALOAD)
                visitInsn(AASTORE)
                visitLabel(skipElem)
            }
            visitLabel(skipCopy)

            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "hashCode", "([Ljava/lang/Object;)I", false)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "deepHashCode", "([Ljava/lang/Object;)I", false)
            visitInsn(IXOR)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Arrays", "asList", "([Ljava/lang/Object;)Ljava/util/List;", false)
            visitMethodInsn(INVOKEINTERFACE, "java/util/List", "size", "()I", true)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 3)

            repeat(regimeStepCount(random, policy, 8)) { step ->
                val a = step and 3
                val b = (step + 1) and 3
                visitVarInsn(ALOAD, 2)
                pushSmallInt(a)
                visitInsn(AALOAD)
                visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "hashCode", "()I", false)
                visitVarInsn(ILOAD, 3)
                visitInsn(IXOR)
                visitVarInsn(ISTORE, 3)
                visitVarInsn(ALOAD, 2)
                pushSmallInt(a)
                visitVarInsn(ALOAD, 2)
                pushSmallInt(b)
                visitInsn(AALOAD)
                visitInsn(AASTORE)
            }
            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R6 (kind = 47): ([Ljava/lang/Object;)I — Object[] + System.arraycopy + Collections
    // Slots: 0=this, 1=arr, 2=dest, 3=acc, 4=n
    private fun objectArrayCopyMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(47)) {
            pushSmallInt(4)
            visitTypeInsn(ANEWARRAY, "java/lang/Object")
            visitVarInsn(ASTORE, 2)
            for (idx in 0..3) {
                visitVarInsn(ALOAD, 2)
                pushSmallInt(idx)
                pushSmallInt(idx + 11)
                boxInt()
                visitInsn(AASTORE)
            }
            val skipCopy = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, skipCopy)
            visitVarInsn(ALOAD, 1)
            visitInsn(ARRAYLENGTH)
            visitInsn(DUP)
            pushSmallInt(4)
            val lenOk = Label()
            visitJumpInsn(IF_ICMPLE, lenOk)
            visitInsn(POP)
            pushSmallInt(4)
            visitLabel(lenOk)
            visitVarInsn(ISTORE, 4)
            visitVarInsn(ALOAD, 1)
            visitInsn(ICONST_0)
            visitVarInsn(ALOAD, 2)
            visitInsn(ICONST_0)
            visitVarInsn(ILOAD, 4)
            visitMethodInsn(INVOKESTATIC, "java/lang/System", "arraycopy", "(Ljava/lang/Object;ILjava/lang/Object;II)V", false)
            visitLabel(skipCopy)

            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Collections", "singletonList", "(Ljava/lang/Object;)Ljava/util/List;", false)
            visitMethodInsn(INVOKEINTERFACE, "java/util/List", "size", "()I", true)
            pushSmallInt(3)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Collections", "nCopies", "(ILjava/lang/Object;)Ljava/util/List;", false)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKESTATIC, "java/util/Collections", "frequency", "(Ljava/util/Collection;Ljava/lang/Object;)I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 2)
            visitInsn(ARRAYLENGTH)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 3)

            repeat(regimeStepCount(random, policy, 8)) { step ->
                val a = step and 3
                val b = (step + 1) and 3
                val isNull = Label()
                val afterElem = Label()
                visitVarInsn(ALOAD, 2)
                pushSmallInt(a)
                visitInsn(AALOAD)
                visitJumpInsn(IFNULL, isNull)
                visitIincInsn(3, 3)
                visitJumpInsn(GOTO, afterElem)
                visitLabel(isNull)
                visitVarInsn(ALOAD, 2)
                pushSmallInt(a)
                visitVarInsn(ALOAD, 2)
                pushSmallInt(b)
                visitInsn(AALOAD)
                visitInsn(AASTORE)
                visitLabel(afterElem)
            }
            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R7 (kind = 48): (Ljava/util/Queue;)I — Queue + LinkedList + Iterator
    // Slots: 0=this, 1=input, 2=local, 3=acc, 4=iter, 5=item
    private fun queueLinkedListMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(48)) {
            newObject("java/util/LinkedList")
            visitVarInsn(ASTORE, 2)
            for (idx in 0..3) {
                visitVarInsn(ALOAD, 2)
                pushSmallInt(random.nextInt(1, 32) + idx)
                boxInt()
                visitMethodInsn(INVOKEINTERFACE, "java/util/Queue", "offer", "(Ljava/lang/Object;)Z", true)
                visitInsn(POP)
            }
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Queue", "size", "()I", true)
            visitVarInsn(ISTORE, 3)

            val skipInput = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, skipInput)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Queue", "isEmpty", "()Z", true)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Queue", "size", "()I", true)
            visitInsn(IADD)
            visitVarInsn(ILOAD, 3)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 3)

            val nullPeek = Label()
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Queue", "peek", "()Ljava/lang/Object;", true)
            visitJumpInsn(IFNULL, nullPeek)
            visitIincInsn(3, 5)
            visitLabel(nullPeek)

            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/util/Queue", "iterator", "()Ljava/util/Iterator;", true)
            visitVarInsn(ASTORE, 4)
            repeat(4) {
                val loopDone = Label()
                visitVarInsn(ALOAD, 4)
                visitMethodInsn(INVOKEINTERFACE, "java/util/Iterator", "hasNext", "()Z", true)
                visitJumpInsn(IFEQ, loopDone)
                visitVarInsn(ALOAD, 4)
                visitMethodInsn(INVOKEINTERFACE, "java/util/Iterator", "next", "()Ljava/lang/Object;", true)
                visitVarInsn(ASTORE, 5)
                val notInt = Label()
                visitVarInsn(ALOAD, 5)
                visitTypeInsn(INSTANCEOF, "java/lang/Integer")
                visitJumpInsn(IFEQ, notInt)
                visitVarInsn(ALOAD, 5)
                visitTypeInsn(CHECKCAST, "java/lang/Integer")
                visitMethodInsn(INVOKEVIRTUAL, "java/lang/Integer", "intValue", "()I", false)
                visitVarInsn(ILOAD, 3)
                visitInsn(IADD)
                visitVarInsn(ISTORE, 3)
                visitLabel(notInt)
                visitLabel(loopDone)
            }
            visitLabel(skipInput)

            repeat(regimeStepCount(random, policy, 4)) {
                val empty = Label()
                visitVarInsn(ALOAD, 2)
                visitMethodInsn(INVOKEINTERFACE, "java/util/Queue", "poll", "()Ljava/lang/Object;", true)
                visitInsn(DUP)
                visitJumpInsn(IFNULL, empty)
                unboxNullableInt(1)
                visitVarInsn(ILOAD, 3)
                visitInsn(IXOR)
                visitVarInsn(ISTORE, 3)
                val endStep = Label()
                visitJumpInsn(GOTO, endStep)
                visitLabel(empty)
                visitInsn(POP)
                visitLabel(endStep)
            }
            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R8 (kind = 49): (Ljava/lang/Number;)I — Number + AtomicReference
    // Slots: 0=this, 1=num, 2=ref, 3=acc, 4=curr
    private fun numberAtomicRefMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(49)) {
            val present = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNONNULL, present)
            pushSmallInt(7)
            boxInt()
            visitVarInsn(ASTORE, 1)
            visitLabel(present)

            visitTypeInsn(NEW, "java/util/concurrent/atomic/AtomicReference")
            visitInsn(DUP)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKESPECIAL, "java/util/concurrent/atomic/AtomicReference", "<init>", "(Ljava/lang/Object;)V", false)
            visitVarInsn(ASTORE, 2)

            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicReference", "get", "()Ljava/lang/Object;", false)
            visitTypeInsn(CHECKCAST, "java/lang/Number")
            visitVarInsn(ASTORE, 4)

            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Number", "intValue", "()I", false)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Number", "longValue", "()J", false)
            visitInsn(L2I)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Number", "floatValue", "()F", false)
            visitInsn(F2I)
            visitInsn(IXOR)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Number", "doubleValue", "()D", false)
            visitInsn(D2I)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Number", "byteValue", "()B", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 4)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Number", "shortValue", "()S", false)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 3)

            visitVarInsn(ALOAD, 2)
            pushSmallInt(random.nextInt(3, 64))
            boxInt()
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicReference", "getAndSet", "(Ljava/lang/Object;)Ljava/lang/Object;", false)
            visitInsn(POP)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/concurrent/atomic/AtomicReference", "get", "()Ljava/lang/Object;", false)
            visitTypeInsn(CHECKCAST, "java/lang/Number")
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/Number", "intValue", "()I", false)
            visitVarInsn(ILOAD, 3)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 3)

            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R8 (kind = 50): (Ljava/lang/CharSequence;)I — CharSequence + StringWriter
    // Slots: 0=this, 1=cs, 2=sw, 3=acc, 4=len
    private fun charSeqStringWriterMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(50)) {
            visitTypeInsn(NEW, "java/io/StringWriter")
            visitInsn(DUP)
            pushSmallInt(32)
            visitMethodInsn(INVOKESPECIAL, "java/io/StringWriter", "<init>", "(I)V", false)
            visitVarInsn(ASTORE, 2)

            visitInsn(ICONST_0)
            visitVarInsn(ISTORE, 4)

            val nullInput = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, nullInput)

            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEINTERFACE, "java/lang/CharSequence", "length", "()I", true)
            visitInsn(DUP)
            pushSmallInt(32)
            val lenOk = Label()
            visitJumpInsn(IF_ICMPLE, lenOk)
            visitInsn(POP)
            pushSmallInt(32)
            visitLabel(lenOk)
            visitVarInsn(ISTORE, 4)

            visitVarInsn(ALOAD, 2)
            visitVarInsn(ALOAD, 1)
            visitInsn(ICONST_0)
            visitVarInsn(ILOAD, 4)
            visitMethodInsn(INVOKEINTERFACE, "java/lang/CharSequence", "subSequence", "(II)Ljava/lang/CharSequence;", true)
            visitMethodInsn(INVOKEVIRTUAL, "java/io/StringWriter", "append", "(Ljava/lang/CharSequence;)Ljava/io/StringWriter;", false)
            visitInsn(POP)
            val afterAppend = Label()
            visitJumpInsn(GOTO, afterAppend)

            visitLabel(nullInput)
            visitVarInsn(ALOAD, 2)
            visitLdcInsn("v32")
            visitMethodInsn(INVOKEVIRTUAL, "java/io/StringWriter", "append", "(Ljava/lang/CharSequence;)Ljava/io/StringWriter;", false)
            visitInsn(POP)
            visitLabel(afterAppend)

            visitVarInsn(ALOAD, 2)
            pushSmallInt('A'.code + random.nextInt(16))
            visitMethodInsn(INVOKEVIRTUAL, "java/io/StringWriter", "write", "(I)V", false)

            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/io/StringWriter", "toString", "()Ljava/lang/String;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "hashCode", "()I", false)
            visitVarInsn(ILOAD, 4)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 3)

            val empty = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNULL, empty)
            visitVarInsn(ILOAD, 4)
            visitJumpInsn(IFLE, empty)
            visitVarInsn(ILOAD, 3)
            visitVarInsn(ALOAD, 1)
            visitInsn(ICONST_0)
            visitMethodInsn(INVOKEINTERFACE, "java/lang/CharSequence", "charAt", "(I)C", true)
            visitInsn(IXOR)
            visitVarInsn(ISTORE, 3)
            visitLabel(empty)

            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    // R8 (kind = 51): (Ljava/util/Locale;)I — Locale + TimeZone
    // Slots: 0=this, 1=loc, 2=tz, 3=acc
    private fun localeTimeZoneMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
        writer.method(ACC_PUBLIC, name, descriptorFor(51)) {
            val present = Label()
            visitVarInsn(ALOAD, 1)
            visitJumpInsn(IFNONNULL, present)
            visitFieldInsn(GETSTATIC, "java/util/Locale", "US", "Ljava/util/Locale;")
            visitVarInsn(ASTORE, 1)
            visitLabel(present)

            visitLdcInsn("UTC")
            visitMethodInsn(INVOKESTATIC, "java/util/TimeZone", "getTimeZone", "(Ljava/lang/String;)Ljava/util/TimeZone;", false)
            visitVarInsn(ASTORE, 2)

            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Locale", "getLanguage", "()Ljava/lang/String;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "length", "()I", false)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Locale", "getCountry", "()Ljava/lang/String;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "length", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Locale", "getVariant", "()Ljava/lang/String;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "length", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 1)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/Locale", "hashCode", "()I", false)
            visitInsn(IXOR)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/TimeZone", "getRawOffset", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/TimeZone", "useDaylightTime", "()Z", false)
            visitInsn(IADD)
            visitVarInsn(ALOAD, 2)
            visitMethodInsn(INVOKEVIRTUAL, "java/util/TimeZone", "getID", "()Ljava/lang/String;", false)
            visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "length", "()I", false)
            visitInsn(IADD)
            visitVarInsn(ISTORE, 3)

            if (random.nextBoolean()) {
                visitVarInsn(ALOAD, 1)
                visitMethodInsn(INVOKEVIRTUAL, "java/util/Locale", "toString", "()Ljava/lang/String;", false)
                visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "hashCode", "()I", false)
                visitVarInsn(ILOAD, 3)
                visitInsn(IXOR)
                visitVarInsn(ISTORE, 3)
            }
            visitVarInsn(ILOAD, 3)
            policy.profile?.let { emitProfileIntStamp(it) }
            visitInsn(IRETURN)
        }
    }

    private fun MethodVisitor.newObject(name: String) {
        visitTypeInsn(NEW, name)
        visitInsn(DUP)
        visitMethodInsn(INVOKESPECIAL, name, "<init>", "()V", false)
    }
}
