package org.tool.kit.data.generator

import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Label
import org.objectweb.asm.Opcodes.AALOAD
import org.objectweb.asm.Opcodes.AASTORE
import org.objectweb.asm.Opcodes.ACC_PUBLIC
import org.objectweb.asm.Opcodes.ALOAD
import org.objectweb.asm.Opcodes.ANEWARRAY
import org.objectweb.asm.Opcodes.ARRAYLENGTH
import org.objectweb.asm.Opcodes.ASTORE
import org.objectweb.asm.Opcodes.BALOAD
import org.objectweb.asm.Opcodes.BASTORE
import org.objectweb.asm.Opcodes.CHECKCAST
import org.objectweb.asm.Opcodes.D2I
import org.objectweb.asm.Opcodes.DADD
import org.objectweb.asm.Opcodes.DLOAD
import org.objectweb.asm.Opcodes.DRETURN
import org.objectweb.asm.Opcodes.DSTORE
import org.objectweb.asm.Opcodes.DSUB
import org.objectweb.asm.Opcodes.DUP
import org.objectweb.asm.Opcodes.F2D
import org.objectweb.asm.Opcodes.F2I
import org.objectweb.asm.Opcodes.FADD
import org.objectweb.asm.Opcodes.FLOAD
import org.objectweb.asm.Opcodes.FRETURN
import org.objectweb.asm.Opcodes.FSTORE
import org.objectweb.asm.Opcodes.FSUB
import org.objectweb.asm.Opcodes.GETSTATIC
import org.objectweb.asm.Opcodes.GOTO
import org.objectweb.asm.Opcodes.I2D
import org.objectweb.asm.Opcodes.I2L
import org.objectweb.asm.Opcodes.I2S
import org.objectweb.asm.Opcodes.IADD
import org.objectweb.asm.Opcodes.IALOAD
import org.objectweb.asm.Opcodes.IAND
import org.objectweb.asm.Opcodes.IASTORE
import org.objectweb.asm.Opcodes.ICONST_0
import org.objectweb.asm.Opcodes.ICONST_1
import org.objectweb.asm.Opcodes.IFEQ
import org.objectweb.asm.Opcodes.IFLE
import org.objectweb.asm.Opcodes.IFNONNULL
import org.objectweb.asm.Opcodes.IFNULL
import org.objectweb.asm.Opcodes.IF_ICMPLE
import org.objectweb.asm.Opcodes.ILOAD
import org.objectweb.asm.Opcodes.INSTANCEOF
import org.objectweb.asm.Opcodes.INVOKEINTERFACE
import org.objectweb.asm.Opcodes.INVOKESPECIAL
import org.objectweb.asm.Opcodes.INVOKESTATIC
import org.objectweb.asm.Opcodes.INVOKEVIRTUAL
import org.objectweb.asm.Opcodes.IRETURN
import org.objectweb.asm.Opcodes.ISTORE
import org.objectweb.asm.Opcodes.IXOR
import org.objectweb.asm.Opcodes.L2I
import org.objectweb.asm.Opcodes.LADD
import org.objectweb.asm.Opcodes.LCONST_0
import org.objectweb.asm.Opcodes.LCONST_1
import org.objectweb.asm.Opcodes.LLOAD
import org.objectweb.asm.Opcodes.LRETURN
import org.objectweb.asm.Opcodes.LSTORE
import org.objectweb.asm.Opcodes.LXOR
import org.objectweb.asm.Opcodes.NEW
import org.objectweb.asm.Opcodes.NEWARRAY
import org.objectweb.asm.Opcodes.POP
import org.objectweb.asm.Opcodes.T_BOOLEAN
import org.objectweb.asm.Opcodes.T_INT
import org.tool.kit.data.generator.JunkExtraMethodFamilies.descriptorFor
import kotlin.random.Random

/** V32 expanded pure-regime `step#` method families (kinds 36..51). */
// -------------------------------------------------------------------------
// V32 New Families (kinds 36..51)
// -------------------------------------------------------------------------

// R0 (kind = 36): (IIIZ)I — AtomicIntegerArray + pureIntRegimeLoop
// Slots: 0=this, 1=a, 2=b, 3=c, 4=flag, 5=arr, 6=acc, 7=tmp
internal fun atomicIntArraySwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun atomicLongArrayShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun byteOrderBitShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun charDigitBitShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun shortReverseBitShiftMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun strictMathRootsDoubleMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun mathCopySignFloatMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun longBitOrderArithmeticMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun twoIntArraysMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun booleanArrayMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun stringArrayMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun objectArrayCopyMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun queueLinkedListMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun numberAtomicRefMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun charSeqStringWriterMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun localeTimeZoneMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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

