package org.tool.kit.data.generator

import kotlin.random.Random

/**
 * Deterministic natural-word naming for V34+ obfuscation-friendly AAR packaging.
 *
 * Isolates all generated classes inside an AAR-unique root subpackage under [appPackageName]
 * so consumer R8 `-keep,allowobfuscation` rules never touch host code, while eliminating fixed
 * path/file patterns such as `p00_`, `generated<token>`, `toolkitres`, `layout_<token>_`,
 * and `_pool_assets_`.
 */
internal class JunkV34Naming(
    rootSeed: Long,
    profile: JunkGenerationProfile?,
    private val resPrefix: String,
    val appPackageName: String,
) {
    private val rng = Random(rootSeed)

    private val rootTag = base36Tag(rng, length = 3)
    private val rootWord = ROOT_WORDS.filterNot { it in RESERVED_HOST_SEGMENTS }.random(rng)

    /** Unique child package segment under [appPackageName], isolating all generated classes. */
    val uniqueRootSegment: String = "$rootWord$rootTag"
    val codeRootPackage: String = "$appPackageName.$uniqueRootSegment"

    private val resWord = RES_WORDS.filterNot { it == rootWord }.random(rng)
    private val resTag = base36Tag(rng, length = 3)

    /** Default Manifest `package` attribute distinct from [codeRootPackage] and host package. */
    val defaultResourceNamespace: String = "$appPackageName.$resWord$resTag"

    val sharedPackage: String = "$codeRootPackage.${SUB_PACKAGES.random(rng)}.${SUB_PACKAGES.random(rng)}"
    private val sharedStem = DOMAIN_PREFIXES.random(rng)
    private val sharedNoun = SHARED_NOUNS.random(rng)

    private val resStem = RESOURCE_POOL_PREFIXES.random(rng)
    private val resTagPrefix = base36Tag(rng, length = 2)

    /** Resource symbol prefix matching `[a-z][a-z0-9_]*`, avoiding `r<token>_`. */
    val resourcePoolPrefix: String = "${resPrefix}${resStem}${resTagPrefix}_"

    private val keepStem = KEEP_XML_STEMS.random(rng)
    val keepXmlName: String = "${resPrefix}${keepStem}_${base36Tag(rng, length = 3)}_rules"

    private val unitThemeWords = buildList {
        val baseList = profile?.let { WORDS_BY_ROLE[it.roles] } ?: DOMAIN_PREFIXES
        addAll(baseList)
    }

    fun sharedSimpleName(index: Int): String = "$sharedStem$sharedNoun$index"

    fun unitPackage(random: Random): String {
        val depth = random.nextInt(1, 4)
        val segments = List(depth) { SUB_PACKAGES.random(random) }
        return "$codeRootPackage.${segments.joinToString(".")}"
    }

    fun activitySimpleName(index: Int, random: Random): String {
        val w1 = unitThemeWords.random(random)
        val w2 = ACTIVITY_NOUNS.random(random)
        val tag = index.toString(36) + base36Tag(random, length = 2).replaceFirstChar(Char::uppercase)
        return "$w1$w2${tag}Activity"
    }

    fun plainUnitSimpleName(index: Int, random: Random): String {
        val w1 = unitThemeWords.random(random)
        val w2 = PLAIN_UNIT_NOUNS.random(random)
        val tag = index.toString(36) + base36Tag(random, length = 2).replaceFirstChar(Char::uppercase)
        return "$w1$w2$tag"
    }

    fun layoutName(index: Int, random: Random): String {
        val stem = LAYOUT_STEMS.random(random)
        val noun = LAYOUT_NOUNS.random(random)
        val tag = index.toString(36) + base36Tag(random, length = 2)
        return "${resPrefix}${stem}_${noun}_$tag"
    }

    internal companion object {
        private val RESERVED_HOST_SEGMENTS = setOf(
            "ui", "app", "base", "net", "data", "common", "core", "util", "utils", "model", "view",
            "widget", "service", "activity", "fragment", "adapter", "config", "feature", "module",
            "domain", "di", "api", "db", "res", "test", "main", "shared", "generated", "internal",
            "impl", "kit", "sdk", "lib",
        )

        private val ROOT_WORDS = listOf(
            "arbor", "bastion", "beacon", "briar", "cairn", "canopy", "cedar", "citadel",
            "cobalt", "compass", "corbel", "crescent", "crest", "cypress", "ember", "estuary",
            "ferry", "fjord", "forge", "fresco", "gantry", "garnet", "glade", "granite",
            "grove", "harbor", "hearth", "helix", "horizon", "juniper", "keystone", "lagoon",
            "lantern", "larch", "laurel", "ledger", "linden", "loft", "meadow", "meridian",
            "mosaic", "nexus", "oaten", "obsidian", "orchard", "osprey", "parapet", "pasture",
            "pavilion", "pebble", "pier", "pinnacle", "quarry", "quill", "redwood", "ripple",
            "rivulet", "sandstone", "sequoia", "shingle", "slate", "solstice", "spruce", "summit",
        )

        private val RES_WORDS = listOf(
            "atlas", "canvas", "chroma", "folio", "gallery", "glyph", "motif", "palette",
            "raster", "ribbon", "stencil", "swatch", "theme", "vector", "vignette", "weave",
        )

        private val SUB_PACKAGES = listOf(
            "ledger", "catalog", "vault", "sync", "render", "dispatch", "parser", "cache",
            "metric", "batch", "queue", "router", "codec", "frame", "channel", "session",
            "policy", "graph", "bridge", "worker", "store", "index", "filter", "format",
            "quota", "budget", "window", "stage", "stream", "buffer", "signal", "record",
        )

        private val HELPER_SUB_PACKAGES = listOf(
            "detail", "flow", "state", "entry", "node", "spec", "rule", "task",
            "plan", "calc", "meta", "ops", "stage", "part", "unit", "item",
        )

        private val DOMAIN_PREFIXES = listOf(
            "Ledger", "Catalog", "Beacon", "Route", "Metric", "Signal", "Policy", "Bridge",
            "Buffer", "Channel", "Session", "Index", "Quota", "Stage", "Graph", "Record",
        )

        private val WORDS_BY_ROLE = mapOf(
            JunkGenerationProfile.Roles.MODELS to listOf("Schema", "Entity", "Draft", "Snapshot", "Envelope", "Payload", "Record", "Model"),
            JunkGenerationProfile.Roles.RULES to listOf("Policy", "Gate", "Guard", "Filter", "Verdict", "Audit", "Rule", "Check"),
            JunkGenerationProfile.Roles.COLLECTIONS to listOf("Bucket", "Index", "Queue", "Roster", "Catalog", "Batch", "Series", "Pool"),
            JunkGenerationProfile.Roles.CONFIGURATION to listOf("Profile", "Preset", "Option", "Setting", "Switch", "Tuning", "Schema", "Scope"),
        )

        private val SHARED_NOUNS = listOf("Registry", "Broker", "Gateway", "Exchange", "Catalog", "Ledger")
        private val ACTIVITY_NOUNS = listOf("Workspace", "Console", "Overview", "Preview", "Summary", "Browser", "Inspector", "Detail")
        private val PLAIN_UNIT_NOUNS = listOf("Coordinator", "Processor", "Dispatcher", "Resolver", "Controller", "Engine", "Handler", "Orchestrator")

        private val LAYOUT_STEMS = listOf("panel", "sheet", "card", "board", "section", "screen", "view", "pane")
        private val LAYOUT_NOUNS = listOf("summary", "detail", "grid", "list", "header", "status", "metric", "content")
        private val RESOURCE_POOL_PREFIXES = listOf("arc", "elm", "fig", "hue", "ink", "knt", "mod", "orb", "pix", "ref", "set", "tag")
        private val KEEP_XML_STEMS = listOf("shield", "anchor", "guard", "retain", "pin", "stay")

        private val POOL_TYPE_STEMS = mapOf(
            "drawable" to listOf("bg", "card", "badge", "tile", "frame", "panel"),
            "mipmap" to listOf("ic", "mark", "glyph", "emblem"),
            "anim" to listOf("motion", "fade", "shift", "slide", "ease"),
            "string" to listOf("label", "caption", "title", "hint", "note"),
            "assets" to listOf("preset", "schema", "config", "catalog", "manifest"),
        )

        fun composerSubpackage(random: Random): String {
            val depth = random.nextInt(3)
            return (0 until depth).joinToString("") { "/${HELPER_SUB_PACKAGES.random(random)}" }
        }

        fun resourcePoolEntryName(prefix: String, type: String, index: Int, random: Random): String {
            val stems = POOL_TYPE_STEMS[type] ?: listOf(type)
            return "${prefix}${stems.random(random)}_$index"
        }

        private fun base36Tag(random: Random, length: Int): String = buildString(length) {
            val chars = "0123456789abcdefghijklmnopqrstuvwxyz"
            repeat(length) { append(chars[random.nextInt(chars.length)]) }
        }
    }
}
