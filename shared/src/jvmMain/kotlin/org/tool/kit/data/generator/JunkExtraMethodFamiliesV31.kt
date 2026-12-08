package org.tool.kit.data.generator

import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Label
import org.objectweb.asm.Opcodes.ACC_PUBLIC
import org.objectweb.asm.Opcodes.ALOAD
import org.objectweb.asm.Opcodes.ASTORE
import org.objectweb.asm.Opcodes.BALOAD
import org.objectweb.asm.Opcodes.BASTORE
import org.objectweb.asm.Opcodes.BIPUSH
import org.objectweb.asm.Opcodes.D2F
import org.objectweb.asm.Opcodes.DADD
import org.objectweb.asm.Opcodes.DCMPL
import org.objectweb.asm.Opcodes.DCONST_0
import org.objectweb.asm.Opcodes.DCONST_1
import org.objectweb.asm.Opcodes.DLOAD
import org.objectweb.asm.Opcodes.DNEG
import org.objectweb.asm.Opcodes.DRETURN
import org.objectweb.asm.Opcodes.DSTORE
import org.objectweb.asm.Opcodes.DUP
import org.objectweb.asm.Opcodes.F2D
import org.objectweb.asm.Opcodes.FADD
import org.objectweb.asm.Opcodes.FALOAD
import org.objectweb.asm.Opcodes.FASTORE
import org.objectweb.asm.Opcodes.FLOAD
import org.objectweb.asm.Opcodes.FRETURN
import org.objectweb.asm.Opcodes.FSTORE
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
import org.objectweb.asm.Opcodes.ICONST_4
import org.objectweb.asm.Opcodes.IDIV
import org.objectweb.asm.Opcodes.IFGE
import org.objectweb.asm.Opcodes.ILOAD
import org.objectweb.asm.Opcodes.INVOKESPECIAL
import org.objectweb.asm.Opcodes.INVOKESTATIC
import org.objectweb.asm.Opcodes.INVOKEVIRTUAL
import org.objectweb.asm.Opcodes.IREM
import org.objectweb.asm.Opcodes.IRETURN
import org.objectweb.asm.Opcodes.ISTORE
import org.objectweb.asm.Opcodes.ISUB
import org.objectweb.asm.Opcodes.IXOR
import org.objectweb.asm.Opcodes.LADD
import org.objectweb.asm.Opcodes.LLOAD
import org.objectweb.asm.Opcodes.LOOKUPSWITCH
import org.objectweb.asm.Opcodes.LRETURN
import org.objectweb.asm.Opcodes.LSTORE
import org.objectweb.asm.Opcodes.LXOR
import org.objectweb.asm.Opcodes.NEW
import org.objectweb.asm.Opcodes.NEWARRAY
import org.objectweb.asm.Opcodes.POP
import org.objectweb.asm.Opcodes.TABLESWITCH
import org.objectweb.asm.Opcodes.T_BOOLEAN
import org.objectweb.asm.Opcodes.T_FLOAT
import org.tool.kit.data.generator.JunkExtraMethodFamilies.descriptorFor
import kotlin.random.Random

/** V31 pure-regime `step#` method families (kinds 23..35). */
// R0 (kind = 23): (III)I — AtomicInteger + TABLESWITCH / IINC
// Slots: 0=this, 1=a, 2=b, 3=c, 4=ai, 5=acc, 6=tmp
internal fun atomicIntSwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun intBufferSwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun atomicBoolBranchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun shortBufferDivMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun byteFlagArraySwitchMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun propertiesBitwiseMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun charBufferLookupMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun doubleBufferArithmeticMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun floatBufferArithmeticMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun strictMathHyperbolicMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun floatArrayStrictMathMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun atomicLongBufferMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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
internal fun uuidRandomLongMethod(writer: ClassWriter, name: String, random: Random, policy: JunkGenerationPolicy) {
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

