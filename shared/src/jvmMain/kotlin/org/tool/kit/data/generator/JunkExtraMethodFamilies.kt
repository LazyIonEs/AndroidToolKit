package org.tool.kit.data.generator

import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes.ACONST_NULL
import org.objectweb.asm.Opcodes.ACC_PUBLIC
import org.objectweb.asm.Opcodes.ALOAD
import org.objectweb.asm.Opcodes.ANEWARRAY
import org.objectweb.asm.Opcodes.ASTORE
import org.objectweb.asm.Opcodes.BALOAD
import org.objectweb.asm.Opcodes.BASTORE
import org.objectweb.asm.Opcodes.BIPUSH
import org.objectweb.asm.Opcodes.CALOAD
import org.objectweb.asm.Opcodes.CASTORE
import org.objectweb.asm.Opcodes.CHECKCAST
import org.objectweb.asm.Opcodes.D2I
import org.objectweb.asm.Opcodes.DADD
import org.objectweb.asm.Opcodes.DALOAD
import org.objectweb.asm.Opcodes.DASTORE
import org.objectweb.asm.Opcodes.DCMPG
import org.objectweb.asm.Opcodes.DCMPL
import org.objectweb.asm.Opcodes.DCONST_0
import org.objectweb.asm.Opcodes.DCONST_1
import org.objectweb.asm.Opcodes.DMUL
import org.objectweb.asm.Opcodes.DNEG
import org.objectweb.asm.Opcodes.DRETURN
import org.objectweb.asm.Opcodes.DSTORE
import org.objectweb.asm.Opcodes.DSUB
import org.objectweb.asm.Opcodes.DLOAD
import org.objectweb.asm.Opcodes.DUP
import org.objectweb.asm.Opcodes.DUP2
import org.objectweb.asm.Opcodes.F2I
import org.objectweb.asm.Opcodes.FADD
import org.objectweb.asm.Opcodes.FCMPG
import org.objectweb.asm.Opcodes.FCONST_0
import org.objectweb.asm.Opcodes.FCONST_1
import org.objectweb.asm.Opcodes.FLOAD
import org.objectweb.asm.Opcodes.FMUL
import org.objectweb.asm.Opcodes.FNEG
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
import org.objectweb.asm.Opcodes.IFEQ
import org.objectweb.asm.Opcodes.IFGE
import org.objectweb.asm.Opcodes.IFNE
import org.objectweb.asm.Opcodes.IFNONNULL
import org.objectweb.asm.Opcodes.IFNULL
import org.objectweb.asm.Opcodes.IF_ICMPGE
import org.objectweb.asm.Opcodes.IF_ICMPLE
import org.objectweb.asm.Opcodes.ILOAD
import org.objectweb.asm.Opcodes.IMUL
import org.objectweb.asm.Opcodes.INEG
import org.objectweb.asm.Opcodes.INVOKEINTERFACE
import org.objectweb.asm.Opcodes.INVOKESPECIAL
import org.objectweb.asm.Opcodes.INVOKESTATIC
import org.objectweb.asm.Opcodes.INVOKEVIRTUAL
import org.objectweb.asm.Opcodes.IOR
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
import org.objectweb.asm.Opcodes.LCONST_1
import org.objectweb.asm.Opcodes.LLOAD
import org.objectweb.asm.Opcodes.LNEG
import org.objectweb.asm.Opcodes.LOR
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
import org.objectweb.asm.Opcodes.T_BYTE
import org.objectweb.asm.Opcodes.T_CHAR
import org.objectweb.asm.Opcodes.T_DOUBLE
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
    )

    internal fun descriptorFor(kind: Int): String {
        require(kind in CLASSIC_KIND_COUNT until TOTAL_KIND_COUNT) { "Invalid expanded kind: $kind" }
        return descriptors[kind - CLASSIC_KIND_COUNT]
    }

    internal fun activeWeights(profile: JunkGenerationProfile): List<Pair<Int, Int>> {
        val r = profile.roles.ordinal
        val i = profile.input.ordinal
        val p = profile.program.ordinal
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
            Program.TEXT -> { visitInsn(DCONST_1); visitInsn(DSUB) }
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
            Program.TEXT -> { visitInsn(FCONST_1); visitInsn(FSUB) }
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

    private fun MethodVisitor.newObject(name: String) {
        visitTypeInsn(NEW, name)
        visitInsn(DUP)
        visitMethodInsn(INVOKESPECIAL, name, "<init>", "()V", false)
    }
}
