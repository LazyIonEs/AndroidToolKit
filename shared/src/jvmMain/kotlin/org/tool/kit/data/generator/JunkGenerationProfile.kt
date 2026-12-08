package org.tool.kit.data.generator

import org.tool.kit.domain.junk.CURRENT_JUNK_GENERATOR_VERSION

/** The first four choices are base-4 digits. Their sum determines the fifth choice. */
data class JunkGenerationProfile(val id: Int, val generatorVersion: Int = GENERATOR_VERSION) {
    init {
        require(id in 0 until CAPACITY) { "Profile ID must be in 0..${CAPACITY - 1}: $id" }
        requireSupportedVersion(generatorVersion)
    }

    internal enum class Roles(val valueType: JunkValueType) {
        MODELS(JunkValueType.NUMBER), RULES(JunkValueType.PREDICATE),
        COLLECTIONS(JunkValueType.ACCUMULATOR), CONFIGURATION(JunkValueType.TEXT),
    }
    internal enum class Input(val descriptor: String, val slots: Int = 1) {
        INTEGER("(I)I"), PAIR("(II)I", 2), WIDE("(J)I", 2), TEXT("(Ljava/lang/String;)I");

        val parameters = descriptor.substring(1, descriptor.indexOf(')'))
    }
    internal enum class Calls(val context: JunkTopologyContext) {
        FAN_OUT(JunkTopologyContext.NONE), CHAIN(JunkTopologyContext.CHAIN),
        PAIRS(JunkTopologyContext.PAIRS), TREE(JunkTopologyContext.TREE),
    }
    internal enum class Program(val resultType: JunkValueType) {
        ARITHMETIC(JunkValueType.NUMBER), BRANCHING(JunkValueType.PREDICATE),
        ACCUMULATION(JunkValueType.ACCUMULATOR), TEXT(JunkValueType.TEXT),
    }
    internal enum class State(val descriptor: String) {
        SCALAR("I"), WIDE("J"), ARRAY("[I"), BOXED("Ljava/lang/Integer;")
    }

    internal val roles = Roles.entries[id / 64]
    internal val input = Input.entries[id / 16 % 4]
    internal val calls = Calls.entries[id / 4 % 4]
    internal val program = Program.entries[id % 4]
    internal val state = State.entries[(roles.ordinal + input.ordinal + calls.ordinal + program.ordinal) % 4]
    internal val usesTypedStages = generatorVersion >= 2
    internal val usesProfiledComponentCalls = generatorVersion >= 3
    internal val usesPairedViewStages = generatorVersion >= 4 && calls == Calls.PAIRS
    internal val usesTopologyStages = generatorVersion >= 5
    internal val usesProgramContracts = generatorVersion >= 6
    internal val usesRoleCalculationContext = generatorVersion >= 7
    internal val usesPreparedOperands = generatorVersion >= 8
    internal val usesTopologyCalculationContext = generatorVersion >= 9
    internal val usesProfiledMethodBodies = generatorVersion >= 10
    internal val usesRoleSpecificMethods = generatorVersion >= 11
    internal val usesRequiredFieldsOnly = generatorVersion >= 11
    internal val reusesIdenticalResources = generatorVersion >= 11
    internal val usesProgramSpecificMethods = generatorVersion >= 12
    internal val usesProfiledBranchText = generatorVersion >= 13
    internal val usesProfiledLongAndPredicateMethods = generatorVersion >= 14
    internal val usesProgramSpecificLongMethods = generatorVersion >= 15
    internal val usesProfiledTextOperands = generatorVersion >= 16
    internal val usesProfiledLongOperands = generatorVersion >= 17
    internal val usesProfiledFilters = generatorVersion >= 18
    internal val groupsStringResources = generatorVersion >= 18
    internal val usesDrawablePalettes = generatorVersion >= 19
    internal val sharesVectorIcons = generatorVersion >= 20
    internal val sharesResourcePresets = generatorVersion >= 21
    internal val usesPurposeSpecificLayouts = generatorVersion >= 22
    internal val usesAdjustmentPageLayouts = generatorVersion >= 23
    internal val usesOptionalDtoStringAdapters = generatorVersion >= 24
    internal val prefersNonblankTextValue = generatorVersion >= 25 && input == Input.TEXT
    internal val usesOptionalDtoComparison = generatorVersion >= 26
    internal val usesTopologyIntSteps = generatorVersion >= 26
    internal val usesProgramSpecificModelCounts = generatorVersion >= 26
    internal val usesBalancedProfileAllocation = generatorVersion >= 27
    internal val usesPurposeLayoutThemes = generatorVersion >= 27
    internal val usesRoleAndInputStringSelection = generatorVersion >= 28
    internal val usesRoleWeightedExtraMethods = generatorVersion >= 28
    internal val usesExpandedLayoutThemes = generatorVersion >= 29
    internal val usesProfiledExtraMethodWeights = generatorVersion >= 29
    internal val usesProgramSpecificPredicates = generatorVersion >= 29
    internal val usesExpandedExtraMethodFamilies = generatorVersion >= 30
    internal val usesProfiledLifecycleResume = generatorVersion >= 30
    internal val usesOpcodeRegimeExtraMethods = generatorVersion >= 31
    internal val usesProfiledResourceTypes = generatorVersion >= 31
    internal val usesProfiledClassShapes = generatorVersion >= 31
    internal val usesProfiledBaseApis = generatorVersion >= 32
    internal val usesExpandedOpcodeRegimes = generatorVersion >= 32
    internal val usesProfiledResourceMix = generatorVersion >= 32
    internal val usesProfiledClassNaming = generatorVersion >= 32
    internal val usesPeakBalancedRegimeTable = generatorVersion >= 33
    internal val usesObfuscationFriendlyPackaging = generatorVersion >= 34

    internal fun classNameStem(): String = classStemPrefixes[id / 16] + classStemSuffixes[id % 16]

    internal fun snapshot() = linkedMapOf(
        "id" to id,
        "generatorVersion" to generatorVersion,
        "roles" to roles.name,
        "input" to input.name,
        "calls" to calls.name,
        "program" to program.name,
        "state" to state.name,
    )

    companion object {
        const val CAPACITY = 256
        const val GENERATOR_VERSION = CURRENT_JUNK_GENERATOR_VERSION

        private val classStemPrefixes = arrayOf(
            "Alder", "Beryl", "Cedar", "Delta", "Ember", "Fjord", "Glade", "Haven",
            "Ivory", "Jasper", "Kestrel", "Lumen", "Maple", "Nexus", "Opal", "Prism",
        )
        private val classStemSuffixes = arrayOf(
            "Arc", "Bridge", "Crest", "Drift", "Edge", "Forge", "Gate", "Harbor",
            "Index", "Junction", "Keep", "Lane", "Mesh", "Node", "Orbit", "Pulse",
        )

        // GF(4) multiplication table and the 8 dihedral permutations of Z_4 keep every
        // 16-profile orthogonal block balanced across all five dimensions, including state.
        private val gf4Mul = arrayOf(
            intArrayOf(0, 0, 0, 0),
            intArrayOf(0, 1, 2, 3),
            intArrayOf(0, 2, 3, 1),
            intArrayOf(0, 3, 1, 2),
        )
        private val dihedralZ4 = listOf(1, 3).flatMap { a ->
            (0..3).map { b -> IntArray(4) { x -> (a * x + b) % 4 } }
        }

        internal fun requireSupportedVersion(version: Int) {
            require(version in 1..GENERATOR_VERSION) { "Unsupported project generator version $version" }
        }

        internal fun usesBalancedProfileAllocation(version: Int): Boolean = version >= 27

        internal fun allocateBalanced(
            count: Int,
            version: Int,
            random: kotlin.random.Random,
            preassigned: Collection<Int> = emptyList(),
        ): List<JunkGenerationProfile> {
            requireSupportedVersion(version)
            return allocateBalancedIds(count, random, preassigned).map { JunkGenerationProfile(it, version) }
        }

        internal fun allocateBalancedIds(
            count: Int,
            random: kotlin.random.Random,
            preassigned: Collection<Int> = emptyList(),
        ): List<Int> {
            require(count >= 0) { "Requested profile count must be nonnegative: $count" }
            val pinned = preassigned.toList()
            for (id in pinned) {
                require(id in 0 until CAPACITY) { "Profile ID must be in 0..${CAPACITY - 1}: $id" }
            }
            val used = BooleanArray(CAPACITY)
            for (id in pinned) {
                require(!used[id]) { "Duplicate preassigned profile ID: $id" }
                used[id] = true
            }
            require(pinned.size + count <= CAPACITY) {
                "Cannot allocate $count profiles alongside ${pinned.size} preassigned within capacity $CAPACITY"
            }
            if (count == 0) return emptyList()

            val dims = Array(CAPACITY) { pid ->
                val r = pid / 64
                val i = pid / 16 % 4
                val c = pid / 4 % 4
                val p = pid % 4
                val s = (r + i + c + p) % 4
                intArrayOf(r, i, c, p, s)
            }
            val cR = IntArray(4)
            val cP = IntArray(4)
            val cC = IntArray(4)
            val cI = IntArray(4)
            val cS = IntArray(4)
            val cRP = IntArray(16)
            val cRC = IntArray(16)
            val cPC = IntArray(16)
            val cRPC = IntArray(64)
            val chosen = ArrayList<Int>(pinned.size + count)

            fun record(pid: Int) {
                val d = dims[pid]
                val r = d[0]; val i = d[1]; val c = d[2]; val p = d[3]; val s = d[4]
                cR[r]++; cP[p]++; cC[c]++; cI[i]++; cS[s]++
                cRP[r * 4 + p]++; cRC[r * 4 + c]++; cPC[p * 4 + c]++
                cRPC[(r * 4 + p) * 4 + c]++
                chosen += pid
            }
            pinned.forEach(::record)

            fun sharedCount(a: Int, b: Int): Int {
                val da = dims[a]; val db = dims[b]
                var sh = 0
                for (k in 0..4) if (da[k] == db[k]) sh++
                return sh
            }

            fun maxAndSumShared(pid: Int): Long {
                var mx = 0
                var sm = 0
                for (other in chosen) {
                    val sh = sharedCount(pid, other)
                    if (sh > mx) mx = sh
                    sm += sh
                }
                return (mx.toLong() shl 20) or sm.toLong()
            }

            // Build 4 passes x 4 OA(16,4,4,2) blocks x 4 groups of 4 profiles.
            val pr = dihedralZ4[random.nextInt(dihedralZ4.size)]
            val pp = dihedralZ4[random.nextInt(dihedralZ4.size)]
            val pc = dihedralZ4[random.nextInt(dihedralZ4.size)]
            val pi = dihedralZ4[random.nextInt(dihedralZ4.size)]
            val passShifts = (0..3).shuffled(random)
            val passes = passShifts.map { shift ->
                (0..3).shuffled(random).map { bc ->
                    val bi = bc xor shift
                    (0..3).shuffled(random).map { g ->
                        (0..3).shuffled(random).mapTo(mutableListOf()) { k ->
                            val r = pr[k]
                            val p = pp[k xor g]
                            val c = pc[gf4Mul[2][k] xor g xor bc]
                            val i = pi[gf4Mul[3][k] xor g xor bi]
                            r * 64 + i * 16 + c * 4 + p
                        }
                    }.toMutableList()
                }.toMutableList()
            }.toMutableList()

            val result = ArrayList<Int>(count)
            if (pinned.size <= 1) {
                if (pinned.size == 1) {
                    val p0 = pinned[0]
                    outer@ for (piIdx in passes.indices) {
                        val pass = passes[piIdx]
                        for (biIdx in pass.indices) {
                            val blk = pass[biIdx]
                            for (giIdx in blk.indices) {
                                if (p0 in blk[giIdx]) {
                                    blk[giIdx].remove(p0)
                                    val grp = blk.removeAt(giIdx)
                                    blk.add(0, grp)
                                    val movedBlk = pass.removeAt(biIdx)
                                    pass.add(0, movedBlk)
                                    val movedPass = passes.removeAt(piIdx)
                                    passes.add(0, movedPass)
                                    break@outer
                                }
                            }
                        }
                    }
                }
                val blocks = passes.flatten().toMutableList()
                var blockIdx = 0
                var activeGroup: MutableList<Int>? = null
                repeat(count) {
                    while (activeGroup == null || activeGroup.isEmpty()) {
                        while (blocks[blockIdx].isEmpty()) blockIdx++
                        val block = blocks[blockIdx]
                        val minS = cS.min()
                        var bestGi = 0
                        var bestGroupScore = Long.MAX_VALUE
                        for (gi in block.indices) {
                            val grp = block[gi]
                            var bestInGrp = Long.MAX_VALUE
                            for (pid in grp) {
                                val es = cS[dims[pid][4]] - minS
                                val ms = (maxAndSumShared(pid) ushr 20).toInt()
                                val score = (es.toLong() shl 28) or (ms.toLong() shl 16) or gi.toLong()
                                if (score < bestInGrp) bestInGrp = score
                            }
                            if (bestInGrp < bestGroupScore) {
                                bestGroupScore = bestInGrp
                                bestGi = gi
                            }
                        }
                        activeGroup = block.removeAt(bestGi)
                    }
                    val grp = activeGroup
                    val minS = cS.min()
                    var bestPid = grp[0]
                    var bestScore = Long.MAX_VALUE
                    for (idx in grp.indices) {
                        val pid = grp[idx]
                        val es = cS[dims[pid][4]] - minS
                        val shared = maxAndSumShared(pid)
                        val score = (es.toLong() shl 40) or (shared shl 4) or idx.toLong()
                        if (score < bestScore) {
                            bestScore = score
                            bestPid = pid
                        }
                    }
                    grp.remove(bestPid)
                    used[bestPid] = true
                    record(bestPid)
                    result += bestPid
                }
            } else {
                val flat = passes.flatten().flatten().flatten().filterNot { used[it] }
                val rank = IntArray(CAPACITY)
                flat.forEachIndexed { idx, pid -> rank[pid] = idx }
                repeat(count) {
                    val mR = cR.min(); val mP = cP.min(); val mC = cC.min()
                    val mI = cI.min(); val mS = cS.min()
                    val mRP = cRP.min(); val mRC = cRC.min(); val mPC = cPC.min(); val mRPC = cRPC.min()
                    var bestPid = -1
                    var bestKey: IntArray? = null
                    for (pid in flat) {
                        if (used[pid]) continue
                        val d = dims[pid]
                        val r = d[0]; val i = d[1]; val c = d[2]; val p = d[3]; val s = d[4]
                        val er = cR[r] - mR; val ep = cP[p] - mP; val ec = cC[c] - mC
                        val erp = cRP[r * 4 + p] - mRP; val erc = cRC[r * 4 + c] - mRC; val epc = cPC[p * 4 + c] - mPC
                        val erpc = cRPC[(r * 4 + p) * 4 + c] - mRPC
                        val ei = cI[i] - mI; val es = cS[s] - mS
                        val shared = maxAndSumShared(pid)
                        val maxSh = (shared ushr 20).toInt()
                        val sumSh = (shared and 0xFFFFFL).toInt()
                        val key = intArrayOf(
                            erpc,
                            maxOf(er, ep, ec), er + ep + ec,
                            maxOf(erp, erc, epc), erp + erc + epc,
                            maxOf(ei, es), ei, es,
                            maxSh, sumSh, rank[pid],
                        )
                        if (bestKey == null || compareLex(key, bestKey) < 0) {
                            bestKey = key
                            bestPid = pid
                        }
                    }
                    used[bestPid] = true
                    record(bestPid)
                    result += bestPid
                }
            }
            return result
        }

        private fun compareLex(a: IntArray, b: IntArray): Int {
            for (k in a.indices) {
                if (a[k] != b[k]) return a[k].compareTo(b[k])
            }
            return 0
        }
    }
}
