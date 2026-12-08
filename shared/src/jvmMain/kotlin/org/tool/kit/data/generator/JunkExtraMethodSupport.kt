package org.tool.kit.data.generator

import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes.ALOAD
import org.objectweb.asm.Opcodes.ARRAYLENGTH
import org.objectweb.asm.Opcodes.ASTORE
import org.objectweb.asm.Opcodes.BASTORE
import org.objectweb.asm.Opcodes.BIPUSH
import org.objectweb.asm.Opcodes.CASTORE
import org.objectweb.asm.Opcodes.CHECKCAST
import org.objectweb.asm.Opcodes.DADD
import org.objectweb.asm.Opcodes.DCMPG
import org.objectweb.asm.Opcodes.DCMPL
import org.objectweb.asm.Opcodes.DCONST_0
import org.objectweb.asm.Opcodes.DCONST_1
import org.objectweb.asm.Opcodes.DDIV
import org.objectweb.asm.Opcodes.DLOAD
import org.objectweb.asm.Opcodes.DMUL
import org.objectweb.asm.Opcodes.DNEG
import org.objectweb.asm.Opcodes.DREM
import org.objectweb.asm.Opcodes.DSTORE
import org.objectweb.asm.Opcodes.DSUB
import org.objectweb.asm.Opcodes.DUP
import org.objectweb.asm.Opcodes.DUP2
import org.objectweb.asm.Opcodes.FADD
import org.objectweb.asm.Opcodes.FCMPG
import org.objectweb.asm.Opcodes.FCMPL
import org.objectweb.asm.Opcodes.FCONST_0
import org.objectweb.asm.Opcodes.FCONST_1
import org.objectweb.asm.Opcodes.FDIV
import org.objectweb.asm.Opcodes.FLOAD
import org.objectweb.asm.Opcodes.FMUL
import org.objectweb.asm.Opcodes.FNEG
import org.objectweb.asm.Opcodes.FREM
import org.objectweb.asm.Opcodes.FSTORE
import org.objectweb.asm.Opcodes.FSUB
import org.objectweb.asm.Opcodes.GOTO
import org.objectweb.asm.Opcodes.I2B
import org.objectweb.asm.Opcodes.I2C
import org.objectweb.asm.Opcodes.I2D
import org.objectweb.asm.Opcodes.I2F
import org.objectweb.asm.Opcodes.I2L
import org.objectweb.asm.Opcodes.I2S
import org.objectweb.asm.Opcodes.IADD
import org.objectweb.asm.Opcodes.IAND
import org.objectweb.asm.Opcodes.ICONST_0
import org.objectweb.asm.Opcodes.ICONST_1
import org.objectweb.asm.Opcodes.ICONST_2
import org.objectweb.asm.Opcodes.ICONST_3
import org.objectweb.asm.Opcodes.IDIV
import org.objectweb.asm.Opcodes.IFEQ
import org.objectweb.asm.Opcodes.IFGE
import org.objectweb.asm.Opcodes.IFGT
import org.objectweb.asm.Opcodes.IFLE
import org.objectweb.asm.Opcodes.IFLT
import org.objectweb.asm.Opcodes.IFNONNULL
import org.objectweb.asm.Opcodes.IF_ICMPGE
import org.objectweb.asm.Opcodes.IF_ICMPLE
import org.objectweb.asm.Opcodes.IF_ICMPLT
import org.objectweb.asm.Opcodes.IF_ICMPNE
import org.objectweb.asm.Opcodes.ILOAD
import org.objectweb.asm.Opcodes.IMUL
import org.objectweb.asm.Opcodes.INEG
import org.objectweb.asm.Opcodes.INVOKESPECIAL
import org.objectweb.asm.Opcodes.INVOKESTATIC
import org.objectweb.asm.Opcodes.INVOKEVIRTUAL
import org.objectweb.asm.Opcodes.IOR
import org.objectweb.asm.Opcodes.IREM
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
import org.objectweb.asm.Opcodes.LOR
import org.objectweb.asm.Opcodes.LREM
import org.objectweb.asm.Opcodes.LSHL
import org.objectweb.asm.Opcodes.LSHR
import org.objectweb.asm.Opcodes.LSTORE
import org.objectweb.asm.Opcodes.LSUB
import org.objectweb.asm.Opcodes.LUSHR
import org.objectweb.asm.Opcodes.LXOR
import org.objectweb.asm.Opcodes.NEW
import org.objectweb.asm.Opcodes.NEWARRAY
import org.objectweb.asm.Opcodes.POP
import org.objectweb.asm.Opcodes.SASTORE
import org.objectweb.asm.Opcodes.SIPUSH
import org.objectweb.asm.Opcodes.SWAP
import org.tool.kit.data.generator.JunkGenerationProfile.Input
import org.tool.kit.data.generator.JunkGenerationProfile.Program
import org.tool.kit.data.generator.JunkGenerationProfile.Roles
import kotlin.random.Random

/** Shared ASM bytecode primitives, profile stamps, and regime loops for expanded `step#` method families. */
internal fun stepCount(random: Random, policy: JunkGenerationPolicy): Int {
    val budget = minOf(policy.maxMethodOperations, 9).coerceAtLeast(1)
    val minSteps = minOf(4, budget)
    return random.nextInt(minSteps, budget + 1)
}

internal fun MethodVisitor.boxInt() {
    visitMethodInsn(INVOKESTATIC, "java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;", false)
}

internal fun MethodVisitor.unboxNullableInt(fallback: Int) {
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
internal fun MethodVisitor.copyBoundedArray(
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

internal fun MethodVisitor.emitProfileIntStamp(profile: JunkGenerationProfile) {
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

internal fun MethodVisitor.emitProfileLongStamp(profile: JunkGenerationProfile) {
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

internal fun MethodVisitor.emitProfileDoubleStamp(profile: JunkGenerationProfile) {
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

internal fun MethodVisitor.emitProfileFloatStamp(profile: JunkGenerationProfile) {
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
// V31 Regime Helpers + 13 Pure-Regime Families (kinds 23..35)
// -------------------------------------------------------------------------

internal fun regimeStepCount(random: Random, policy: JunkGenerationPolicy, defaultMax: Int): Int {
    val budget = minOf(policy.maxMethodOperations, defaultMax).coerceAtLeast(1)
    val minSteps = minOf(6, budget)
    return random.nextInt(minSteps, budget + 1)
}

internal fun MethodVisitor.sanitizeDoubleSlot(slot: Int) {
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

internal fun MethodVisitor.sanitizeFloatSlot(slot: Int) {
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

internal fun MethodVisitor.clampDoubleSlot(slot: Int) {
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

internal fun MethodVisitor.clampFloatSlot(slot: Int) {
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

internal fun MethodVisitor.pushSmallInt(value: Int) {
    when (value) {
        in -1..5 -> visitInsn(ICONST_0 + value)
        in Byte.MIN_VALUE..Byte.MAX_VALUE -> visitIntInsn(BIPUSH, value)
        in Short.MIN_VALUE..Short.MAX_VALUE -> visitIntInsn(SIPUSH, value)
        else -> visitLdcInsn(value)
    }
}

internal fun MethodVisitor.pureIntRegimeLoop(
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

internal fun MethodVisitor.pureBitShiftRegimeLoop(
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

internal fun MethodVisitor.pureDoubleRegimeLoop(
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

internal fun MethodVisitor.pureFloatRegimeLoop(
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

internal fun MethodVisitor.pureLongRegimeLoop(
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

internal fun MethodVisitor.pureArrayReadLoop(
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


internal fun MethodVisitor.newObject(name: String) {
    visitTypeInsn(NEW, name)
    visitInsn(DUP)
    visitMethodInsn(INVOKESPECIAL, name, "<init>", "()V", false)
}

