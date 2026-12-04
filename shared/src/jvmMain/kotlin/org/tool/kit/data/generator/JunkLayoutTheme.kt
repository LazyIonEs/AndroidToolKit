package org.tool.kit.data.generator

import org.tool.kit.data.generator.JunkGenerationProfile.Input
import org.tool.kit.data.generator.JunkGenerationProfile.Program
import org.tool.kit.data.generator.JunkGenerationProfile.Roles

/**
 * Purpose-, input-, and program-specific visual, spacing, and copy theme for generated layouts and strings.
 * V27-V28 provide 16 (roles, input) themes; V29 expands this to 64 (roles, input, program) themes with
 * globally unique color palettes (WCAG AA+ contrast), same-role disjoint spacing/typography tokens,
 * and pairwise disjoint word vocabularies.
 */
internal data class JunkLayoutTheme(
    val roles: Roles,
    val input: Input,
    val program: Program? = null,
    val backgrounds: List<String>,
    val foregrounds: List<String>,
    val surfaceDrawableColor: String,
    val controlDrawableColor: String,
    val controlStrokeColor: String,
    val iconFillColor: String,
    val widgetPaddingDp: Int,
    val containerPaddingDp: Int,
    val rootPaddingDp: Int,
    val marginTopDp: Int,
    val marginHorizontalDp: Int,
    val bodyTextSizeSp: Int,
    val titleTextSizeSp: Int,
    val labels: List<String>,
    val qualifiers: List<String>,
    val stringLabels: List<String>,
    val actionLabel: String,
    val toggleOnLabel: String,
    val toggleOffLabel: String,
    val imageDescription: String,
    val rangeTheme: RangeTheme? = null,
    val settingsTheme: SettingsTheme? = null,
) {
    internal data class RangeTheme(
        val lowLabel: String,
        val highLabel: String,
        val prefix: String,
        val modeDescription: String,
        val modes: List<String>,
        val previewLabel: String,
    )

    internal data class SettingsTheme(
        val enableAdjustmentsLabel: String,
        val sliderLabels: List<String>,
        val switchLabels: List<String>,
    )
    companion object {
        private val palettes: List<Palette> = listOf(
            Palette(listOf("#F6F0EF", "#EEE5E3", "#EAD8D7"), listOf("#3A1C18", "#492C22", "#301312"), "#F2EAE9", "#E7D6D0", "#562B25", "#4D2323"),
            Palette(listOf("#F6F2EF", "#EEE9E3", "#EADED7"), listOf("#3A2918", "#493A22", "#301E12"), "#F2EDE9", "#E7DED0", "#563E25", "#4D3323"),
            Palette(listOf("#F6F5EF", "#EEEEE3", "#EAE5D7"), listOf("#3A3618", "#494922", "#302912"), "#F2F1E9", "#E7E7D0", "#565025", "#4D4323"),
            Palette(listOf("#F4F6EF", "#E9EEE3", "#E7EAD7"), listOf("#313A18", "#3A4922", "#2C3012"), "#EFF2E9", "#DEE7D0", "#495625", "#474D23"),
            Palette(listOf("#F1F6EF", "#E5EEE3", "#E0EAD7"), listOf("#243A18", "#2C4922", "#213012"), "#ECF2E9", "#D6E7D0", "#375625", "#374D23"),
            Palette(listOf("#EFF6EF", "#E3EEE4", "#D9EAD7"), listOf("#183A18", "#224927", "#153012"), "#E9F2E9", "#D0E7D3", "#255625", "#274D23"),
            Palette(listOf("#EFF6F1", "#E3EEE8", "#D7EADC"), listOf("#183A25", "#224936", "#12301A"), "#E9F2EC", "#D0E7DB", "#255637", "#234D2E"),
            Palette(listOf("#EFF6F4", "#E3EEEC", "#D7EAE3"), listOf("#183A32", "#224944", "#123025"), "#E9F2F0", "#D0E7E4", "#25564A", "#234D3E"),
            Palette(listOf("#EFF5F6", "#E3EBEE", "#D7E9EA"), listOf("#18353A", "#223F49", "#123030"), "#E9F1F2", "#D0E1E7", "#254F56", "#234D4D"),
            Palette(listOf("#EFF2F6", "#E3E7EE", "#D7E2EA"), listOf("#18293A", "#223149", "#122430"), "#E9EDF2", "#D0D8E7", "#253D56", "#233D4D"),
            Palette(listOf("#EFF0F6", "#E3E3EE", "#D7DCEA"), listOf("#181C3A", "#222249", "#121930"), "#E9EAF2", "#D0D0E7", "#252A56", "#232D4D"),
            Palette(listOf("#F1EFF6", "#E7E3EE", "#DAD7EA"), listOf("#21183A", "#312249", "#161230"), "#EBE9F2", "#D8D0E7", "#312556", "#29234D"),
            Palette(listOf("#F3EFF6", "#EBE3EE", "#E1D7EA"), listOf("#2D183A", "#3F2249", "#221230"), "#EEE9F2", "#E1D0E7", "#442556", "#39234D"),
            Palette(listOf("#F6EFF6", "#EEE3EC", "#E8D7EA"), listOf("#3A183A", "#492244", "#2D1230"), "#F2E9F2", "#E7D0E4", "#562555", "#49234D"),
            Palette(listOf("#F6EFF3", "#EEE3E8", "#EAD7E5"), listOf("#3A182D", "#492236", "#301228"), "#F2E9EE", "#E7D0DB", "#562543", "#4D2342"),
            Palette(listOf("#F6EFF0", "#EEE3E4", "#EAD7DE"), listOf("#3A1820", "#492227", "#30121D"), "#F2E9EB", "#E7D0D3", "#562531", "#4D2332"),
        )

        private val themesByKey: Map<Pair<Roles, Input>, JunkLayoutTheme> = listOf(
            theme(
                roles = Roles.MODELS, input = Input.INTEGER,
                labels = listOf("Metric score", "Health index", "Rank rating", "Signal gauge", "Pulse readout", "Activity tally"),
                qualifiers = listOf("live", "daily", "nominal", "fresh"),
                stringLabels = listOf("Score report", "Index reading", "Gauge telemetry", "Pulse summary", "Rank snapshot", "Health badge"),
                actionLabel = "Inspect", toggleOnLabel = "Active", toggleOffLabel = "Idle", imageDescription = "Metric graphic",
            ),
            theme(
                roles = Roles.MODELS, input = Input.PAIR,
                labels = listOf("Baseline figure", "Target delta", "Axis coordinate", "Split contrast", "Variance benchmark", "Dual ratio"),
                qualifiers = listOf("synced", "measured", "balanced", "paired"),
                stringLabels = listOf("Delta comparison", "Coordinate duo", "Baseline contrast", "Ratio variance", "Benchmark figure", "Dual offset"),
                actionLabel = "Compare", toggleOnLabel = "Linked", toggleOffLabel = "Split", imageDescription = "Comparison diagram",
            ),
            theme(
                roles = Roles.MODELS, input = Input.WIDE,
                labels = listOf("Epoch timestamp", "Storage footprint", "Lifetime horizon", "Bandwidth volume", "Retention span", "Archive payload"),
                qualifiers = listOf("recorded", "elapsed", "total", "historic"),
                stringLabels = listOf("Footprint total", "Timestamp ledger", "Volume archive", "Retention horizon", "Payload bandwidth", "Elapsed epoch"),
                actionLabel = "Audit", toggleOnLabel = "Retained", toggleOffLabel = "Expired", imageDescription = "Timeline chart",
            ),
            theme(
                roles = Roles.MODELS, input = Input.TEXT,
                labels = listOf("Entity heading", "Author biography", "Record caption", "Catalog descriptor", "Document excerpt", "Subject digest"),
                qualifiers = listOf("draft", "signed", "public", "indexed"),
                stringLabels = listOf("Caption digest", "Catalog heading", "Author excerpt", "Subject biography", "Document descriptor", "Entity record"),
                actionLabel = "Review", toggleOnLabel = "Published", toggleOffLabel = "Hidden", imageDescription = "Document thumbnail",
            ),
            theme(
                roles = Roles.RULES, input = Input.INTEGER,
                labels = listOf("Quota count", "Divisor factor", "Parity grade", "Integer multiple", "Bucket slot", "Batch modulus"),
                qualifiers = listOf("discrete", "whole", "nonzero", "positive"),
                stringLabels = listOf("Count quota", "Modulus factor", "Grade parity", "Slot capacity", "Multiple divisor", "Integer bucket"),
                actionLabel = "Enforce", toggleOnLabel = "Permitted", toggleOffLabel = "Blocked", imageDescription = "Quota matrix",
            ),
            theme(
                roles = Roles.RULES, input = Input.PAIR,
                labels = listOf("Minimum bound", "Maximum bound", "Window margin", "Endpoint spread", "Clamp bracket", "Cutoff pair"),
                qualifiers = listOf("clamped", "mirrored", "locked", "bounded"),
                stringLabels = listOf("Bound bracket", "Window margin", "Endpoint cutoff", "Clamp spread", "Minimum pair", "Maximum window"),
                actionLabel = "Apply", toggleOnLabel = "Locked", toggleOffLabel = "Unlocked", imageDescription = "Bracket illustration",
                rangeLowLabel = "Minimum bound", rangeHighLabel = "Maximum bound", rangePrefix = "Bracket",
                rangeModeDescription = "Bracket mode", rangeModes = listOf("Clamp", "Rescale", "Wrap"), rangePreviewLabel = "Bracket preview",
            ),
            theme(
                roles = Roles.RULES, input = Input.WIDE,
                labels = listOf("Lower limit", "Upper limit", "Step increment", "Unit scale", "Threshold cap", "Stride ceiling"),
                qualifiers = listOf("inclusive", "aligned", "verified", "calibrated"),
                stringLabels = listOf("Limit floor", "Ceiling unit", "Step stride", "Scale threshold", "Numeric cap", "Increment boundary"),
                actionLabel = "Confirm", toggleOnLabel = "Enforced", toggleOffLabel = "Bypassed", imageDescription = "Scale ruler",
            ),
            theme(
                roles = Roles.RULES, input = Input.TEXT,
                labels = listOf("Character length", "Pattern match", "Prefix condition", "Suffix clause", "Symbol charset", "Letter casing"),
                qualifiers = listOf("strict", "exact", "trimmed", "required"),
                stringLabels = listOf("Length rule", "Character filter", "Match criterion", "Pattern guard", "Charset syntax", "Token clause"),
                actionLabel = "Validate", toggleOnLabel = "Matched", toggleOffLabel = "Unmatched", imageDescription = "Syntax glyph",
            ),
            theme(
                roles = Roles.COLLECTIONS, input = Input.INTEGER,
                labels = listOf("Queue entry", "Priority ticket", "Sprint backlog", "Task milestone", "Order sequence", "Stage checkpoint"),
                qualifiers = listOf("queued", "urgent", "next", "ranked"),
                stringLabels = listOf("Ticket backlog", "Priority queue", "Milestone order", "Sprint sequence", "Task checkpoint", "Stage entry"),
                actionLabel = "Reorder", toggleOnLabel = "Queued", toggleOffLabel = "Paused", imageDescription = "Queue emblem",
            ),
            theme(
                roles = Roles.COLLECTIONS, input = Input.PAIR,
                labels = listOf("Mapping row", "Relation edge", "Keyed tuple", "Cross pointer", "Alias binding", "Lookup table"),
                qualifiers = listOf("grouped", "merged", "mapped", "joined"),
                stringLabels = listOf("Tuple mapping", "Relation binding", "Alias lookup", "Keyed row", "Cross table", "Edge pointer"),
                actionLabel = "Relate", toggleOnLabel = "Joined", toggleOffLabel = "Detached", imageDescription = "Relation icon",
            ),
            theme(
                roles = Roles.COLLECTIONS, input = Input.WIDE,
                labels = listOf("Event chronicle", "Session history", "Stream journal", "Trace log", "History trail", "Chronicle reel"),
                qualifiers = listOf("recent", "past", "logged", "archived"),
                stringLabels = listOf("Chronicle log", "Session trail", "Event journal", "History stream", "Trace reel", "Archived session"),
                actionLabel = "Browse", toggleOnLabel = "Recording", toggleOffLabel = "Muted", imageDescription = "Journal crest",
            ),
            theme(
                roles = Roles.COLLECTIONS, input = Input.TEXT,
                labels = listOf("Media gallery", "Bookmark folder", "Tag cluster", "Visual album", "Topic shelf", "Library card"),
                qualifiers = listOf("featured", "pinned", "curated", "saved"),
                stringLabels = listOf("Gallery album", "Bookmark shelf", "Tag library", "Curated folder", "Topic card", "Visual cluster"),
                actionLabel = "Explore", toggleOnLabel = "Pinned", toggleOffLabel = "Unpinned", imageDescription = "Album cover",
            ),
            theme(
                roles = Roles.CONFIGURATION, input = Input.INTEGER,
                labels = listOf("Worker threads", "Retry attempts", "Cache depth", "Polling cadence", "Buffer headroom", "Pool concurrency"),
                qualifiers = listOf("tuned", "fast", "auto", "steady"),
                stringLabels = listOf("Thread pool", "Retry policy", "Cache headroom", "Polling depth", "Buffer cadence", "Worker tuning"),
                actionLabel = "Tune", toggleOnLabel = "Accelerated", toggleOffLabel = "Throttled", imageDescription = "Performance dial",
                enableAdjustmentsLabel = "Activate thread tuning",
                sliderSettingLabels = listOf("Worker threads", "Retry attempts", "Cache depth", "Buffer headroom"),
                switchSettingLabels = listOf("Keep fast polling", "Reset pool defaults", "Boost steady cadence"),
            ),
            theme(
                roles = Roles.CONFIGURATION, input = Input.PAIR,
                labels = listOf("Grid columns", "Pane proportion", "Zoom magnification", "Viewport aspect", "Gutter density", "Frame alignment"),
                qualifiers = listOf("compact", "fluid", "crisp", "adaptive"),
                stringLabels = listOf("Grid density", "Pane aspect", "Zoom alignment", "Viewport frame", "Column proportion", "Fluid gutter"),
                actionLabel = "Adjust", toggleOnLabel = "Fluid", toggleOffLabel = "Fixed", imageDescription = "Layout wireframe",
                enableAdjustmentsLabel = "Customize frame geometry",
                sliderSettingLabels = listOf("Grid columns", "Pane proportion", "Zoom magnification", "Gutter density"),
                switchSettingLabels = listOf("Preserve compact grid", "Restore crisp aspect", "Enable adaptive alignment"),
            ),
            theme(
                roles = Roles.CONFIGURATION, input = Input.WIDE,
                labels = listOf("Timeout period", "Sync interval", "Disk allowance", "Expiry deadline", "Backoff delay", "Lease duration"),
                qualifiers = listOf("scheduled", "periodic", "persistent", "quiet"),
                stringLabels = listOf("Sync schedule", "Timeout delay", "Disk lease", "Expiry interval", "Backoff period", "Allowance plan"),
                actionLabel = "Schedule", toggleOnLabel = "Scheduled", toggleOffLabel = "Suspended", imageDescription = "Clock indicator",
                enableAdjustmentsLabel = "Automate periodic sync",
                sliderSettingLabels = listOf("Timeout period", "Sync interval", "Disk allowance", "Backoff delay"),
                switchSettingLabels = listOf("Maintain quiet schedule", "Retain persistent lease", "Defer expiry deadline"),
            ),
            theme(
                roles = Roles.CONFIGURATION, input = Input.TEXT,
                labels = listOf("Server gateway", "Workspace moniker", "Channel namespace", "Locale dialect", "Domain route", "Host profile"),
                qualifiers = listOf("custom", "named", "local", "primary"),
                stringLabels = listOf("Gateway route", "Workspace locale", "Channel host", "Domain namespace", "Profile moniker", "Custom dialect"),
                actionLabel = "Save", toggleOnLabel = "Connected", toggleOffLabel = "Offline", imageDescription = "Network motif",
                enableAdjustmentsLabel = "Override workspace route",
                sliderSettingLabels = listOf("Channel namespace", "Domain route", "Server gateway", "Host profile"),
                switchSettingLabels = listOf("Use local moniker", "Select custom dialect", "Choose primary gateway"),
            ),
        ).associateBy { it.roles to it.input }

        private data class ExpandedThemeKey(val roles: Roles, val input: Input, val program: Program)

        private val expandedThemesByKey: Map<ExpandedThemeKey, JunkLayoutTheme> = listOf(
            // MODELS
            expandedTheme(Roles.MODELS, Input.INTEGER, Program.ARITHMETIC, listOf("Telemetry", "Velocity", "Altitude", "Gradient", "Voltage"), listOf("peak", "median", "scalar", "scaled"), "Compute", "Calibrated", "Bypassed", "Plot"),
            expandedTheme(Roles.MODELS, Input.INTEGER, Program.BRANCHING, listOf("Threshold", "Breaker", "Detent", "Relay", "Armature"), listOf("tripped", "armed", "guarded", "stable"), "Latch", "Engaged", "Cleared", "Beacon"),
            expandedTheme(Roles.MODELS, Input.INTEGER, Program.ACCUMULATION, listOf("Tally", "Histogram", "Summation", "Ledger", "Counter"), listOf("cumulative", "rolled", "ongoing", "aggregated"), "Accumulate", "Counting", "Halted", "Bar"),
            expandedTheme(Roles.MODELS, Input.INTEGER, Program.TEXT, listOf("Ticker", "Synopsis", "Badge", "Readout", "Headline"), listOf("concise", "formatted", "readable", "brief"), "Render", "Labeled", "Plain", "Card"),
            expandedTheme(Roles.MODELS, Input.PAIR, Program.ARITHMETIC, listOf("Vector", "Magnitude", "Parallax", "Bearing", "Axis"), listOf("orthogonal", "linear", "relative", "unitized"), "Project", "Aligned", "Skewed", "Scatter"),
            expandedTheme(Roles.MODELS, Input.PAIR, Program.BRANCHING, listOf("Comparator", "Differential", "Deviation", "Overlap", "Ratio"), listOf("divergent", "symmetrical", "adjacent", "opposite"), "Compare", "Paired", "Unpaired", "Diagram"),
            expandedTheme(Roles.MODELS, Input.PAIR, Program.ACCUMULATION, listOf("Covariance", "Matrix", "Cluster", "Binning", "Crossbar"), listOf("pooled", "combined", "joint", "blended"), "Consolidate", "Merged", "Isolated", "Grid"),
            expandedTheme(Roles.MODELS, Input.PAIR, Program.TEXT, listOf("Subtitle", "Byline", "Caption", "Heading", "Epigraph"), listOf("bilingual", "parallel", "twin", "counterpart"), "Annotate", "Coupled", "Uncoupled", "Banner"),
            expandedTheme(Roles.MODELS, Input.WIDE, Program.ARITHMETIC, listOf("Bitrate", "Throughput", "Bandwidth", "Latency", "Payload"), listOf("sampled", "sustained", "weighted", "average"), "Estimate", "Streaming", "Paused", "Waveform"),
            expandedTheme(Roles.MODELS, Input.WIDE, Program.BRANCHING, listOf("Watchdog", "Timeout", "Heartbeat", "Deadline", "Sentinel"), listOf("expired", "fresh", "timely", "stale"), "Monitor", "Alive", "Silent", "Gauge"),
            expandedTheme(Roles.MODELS, Input.WIDE, Program.ACCUMULATION, listOf("Archive", "Footprint", "Storage", "Capacity", "Volume"), listOf("total", "historic", "preserved", "compacted"), "Summarize", "Stored", "Purged", "Disk"),
            expandedTheme(Roles.MODELS, Input.WIDE, Program.TEXT, listOf("Chronicle", "Transcript", "Manifest", "Digest", "Colophon"), listOf("indexed", "published", "cataloged", "unabridged"), "Publish", "Listed", "Hidden", "Cover"),
            expandedTheme(Roles.MODELS, Input.TEXT, Program.ARITHMETIC, listOf("Lexicon", "Entropy", "Syllables", "Frequency", "Wordage"), listOf("numeric", "counted", "quantized", "metric"), "Score", "Measured", "Unscored", "Chart"),
            expandedTheme(Roles.MODELS, Input.TEXT, Program.BRANCHING, listOf("Classifier", "Sentiment", "Verdict", "Polarity", "Category"), listOf("positive", "objective", "certain", "assessed"), "Classify", "Verified", "Pending", "Emblem"),
            expandedTheme(Roles.MODELS, Input.TEXT, Program.ACCUMULATION, listOf("Corpus", "Glossary", "Compendium", "Anthology", "Abstract"), listOf("collected", "edited", "compiled", "complete"), "Compile", "Bound", "Loose", "Thumbnail"),
            expandedTheme(Roles.MODELS, Input.TEXT, Program.TEXT, listOf("Editorial", "Article", "Paragraph", "Prose", "Narrative"), listOf("drafted", "proofed", "curated", "printed"), "Review", "Approved", "Revision", "Poster"),
            // RULES
            expandedTheme(Roles.RULES, Input.INTEGER, Program.ARITHMETIC, listOf("Divisor", "Modulo", "Multiple", "Parity", "Quotient"), listOf("harmonic", "odd", "prime", "discrete"), "Factor", "Divisible", "Remainder", "Tile"),
            expandedTheme(Roles.RULES, Input.INTEGER, Program.BRANCHING, listOf("Quorum", "Gatekeeper", "Criterion", "Permit", "Mandate"), listOf("mandatory", "optional", "strict", "enforced"), "Enforce", "Allowed", "Denied", "Shield"),
            expandedTheme(Roles.RULES, Input.INTEGER, Program.ACCUMULATION, listOf("Bucket", "Partition", "Slot", "Allocation", "Batch"), listOf("filled", "balanced", "chunked", "spilled"), "Reserve", "Full", "Open", "Tray"),
            expandedTheme(Roles.RULES, Input.INTEGER, Program.TEXT, listOf("Clause", "Rulebook", "Statute", "Bylaw", "Rubric"), listOf("clear", "legal", "explicit", "written"), "Cite", "Cited", "Omitted", "Seal"),
            expandedTheme(Roles.RULES, Input.PAIR, Program.ARITHMETIC, listOf("Minimum", "Maximum", "Stride", "Spread", "Interval"), listOf("tight", "inclusive", "ordered", "bracketed"), "Clamp", "Clamped", "Free", "Slider"),
            expandedTheme(Roles.RULES, Input.PAIR, Program.BRANCHING, listOf("Bracket", "Envelope", "Aperture", "Fencing", "Window"), listOf("inside", "outside", "braced", "capped"), "Check", "Bounded", "Violated", "Frame"),
            expandedTheme(Roles.RULES, Input.PAIR, Program.ACCUMULATION, listOf("Quartile", "Coverage", "Span", "Tier", "Segment"), listOf("broad", "narrow", "covered", "grouped"), "Group", "Partitioned", "Single", "Band"),
            expandedTheme(Roles.RULES, Input.PAIR, Program.TEXT, listOf("Signature", "Contract", "Endorsement", "Warrant", "Accord"), listOf("signed", "countersigned", "attested", "sealed"), "Sign", "Valid", "Invalid", "Stamp"),
            expandedTheme(Roles.RULES, Input.WIDE, Program.ARITHMETIC, listOf("Ceiling", "Floor", "Increment", "Precision", "Granularity"), listOf("rounded", "exact", "stepped", "monotonic"), "Round", "Fixed", "Stepping", "Ruler"),
            expandedTheme(Roles.RULES, Input.WIDE, Program.BRANCHING, listOf("Overflow", "Limiter", "Headroom", "Guardrail", "Cutoff"), listOf("safe", "critical", "alert", "nominal"), "Protect", "Intact", "Exceeded", "Dial"),
            expandedTheme(Roles.RULES, Input.WIDE, Program.ACCUMULATION, listOf("Horizon", "Retention", "Budget", "Allotment", "CeilingCap"), listOf("rationed", "rolling", "accrued", "throttled"), "Allocate", "Funded", "Exhausted", "Meter"),
            expandedTheme(Roles.RULES, Input.WIDE, Program.TEXT, listOf("Specification", "Norm", "Directive", "Protocol", "Decree"), listOf("formal", "codified", "canonical", "issued"), "Declare", "Adopted", "Deferred", "Scroll"),
            expandedTheme(Roles.RULES, Input.TEXT, Program.ARITHMETIC, listOf("Length", "Codepoint", "Measure", "Extent", "Width"), listOf("compact", "minimal", "truncated", "long"), "Size", "Fits", "Oversize", "Glyph"),
            expandedTheme(Roles.RULES, Input.TEXT, Program.BRANCHING, listOf("Pattern", "Matcher", "Wildcard", "Delimiter", "Regex"), listOf("caseful", "trimmed", "anchored", "partial"), "Validate", "Matched", "Rejected", "Token"),
            expandedTheme(Roles.RULES, Input.TEXT, Program.ACCUMULATION, listOf("Charset", "Alphabet", "Whitelist", "Blacklist", "Symbols"), listOf("permitted", "restricted", "filtered", "screened"), "Filter", "Sanitized", "Blocked", "Sieve"),
            expandedTheme(Roles.RULES, Input.TEXT, Program.TEXT, listOf("Formatting", "Casing", "Punctuation", "Indentation", "Syntax"), listOf("clean", "uppercase", "lowercase", "normalized"), "Format", "Styled", "Unstyled", "Template"),
            // COLLECTIONS
            expandedTheme(Roles.COLLECTIONS, Input.INTEGER, Program.ARITHMETIC, listOf("Priority", "Rank", "Order", "Sequence", "Precedence"), listOf("ordinal", "ranked", "ascending", "descending"), "Sort", "Sorted", "Unsorted", "Ladder"),
            expandedTheme(Roles.COLLECTIONS, Input.INTEGER, Program.BRANCHING, listOf("Picker", "Selector", "Inclusion", "Subset", "Sampling"), listOf("picked", "excluded", "marked", "flagged"), "Pick", "Selected", "Skipped", "Checkmark"),
            expandedTheme(Roles.COLLECTIONS, Input.INTEGER, Program.ACCUMULATION, listOf("Backlog", "Waitlist", "Pipeline", "Queue", "Buffer"), listOf("queued", "drained", "batched", "queueditem"), "Enqueue", "Ready", "Idle", "Stack"),
            expandedTheme(Roles.COLLECTIONS, Input.INTEGER, Program.TEXT, listOf("Ticket", "Docket", "Agenda", "Checklist", "Bulletin"), listOf("urgent", "titled", "numbered", "quick"), "Itemize", "Tagged", "Untagged", "Clipboard"),
            expandedTheme(Roles.COLLECTIONS, Input.PAIR, Program.ARITHMETIC, listOf("Edge", "Coordinate", "Vertex", "Distance", "Pathway"), listOf("linkededge", "shortest", "sparse", "dense"), "Attach", "Joined", "Split", "Graph"),
            expandedTheme(Roles.COLLECTIONS, Input.PAIR, Program.BRANCHING, listOf("Relation", "Crosslink", "Predicate", "Coupling", "Tuple"), listOf("crossed", "mutual", "distinct", "keyed"), "Bind", "Tied", "Detached", "Knot"),
            expandedTheme(Roles.COLLECTIONS, Input.PAIR, Program.ACCUMULATION, listOf("Mapping", "Dictionary", "Adjacency", "Association", "Roster"), listOf("federated", "tabular", "unified", "clustered"), "Map", "Mapped", "Empty", "Table"),
            expandedTheme(Roles.COLLECTIONS, Input.PAIR, Program.TEXT, listOf("Alias", "Synonym", "Descriptor", "Labeling", "Cognomen"), listOf("descriptive", "bipartite", "bifold", "dualname"), "Tag", "Named", "Anonymous", "Bookmarklet"),
            expandedTheme(Roles.COLLECTIONS, Input.WIDE, Program.ARITHMETIC, listOf("Timestamp", "Duration", "Uptime", "Delta", "Epoch"), listOf("elapsed", "chronological", "timed", "sequential"), "Track", "Ticking", "Stopped", "Stopwatch"),
            expandedTheme(Roles.COLLECTIONS, Input.WIDE, Program.BRANCHING, listOf("Checkpoint", "Snapshot", "Milestone", "Marker", "Bookmark"), listOf("frozen", "recent", "tethered", "archived"), "Pin", "Pinned", "Released", "CompassIcon"),
            expandedTheme(Roles.COLLECTIONS, Input.WIDE, Program.ACCUMULATION, listOf("Journal", "Stream", "Feed", "Logbook", "History"), listOf("endless", "unbroken", "persisted", "recorded"), "Append", "Recording", "Muted", "Reel"),
            expandedTheme(Roles.COLLECTIONS, Input.WIDE, Program.TEXT, listOf("Diary", "Minutes", "Memoir", "Notebook", "Annals"), listOf("dated", "notarized", "personal", "public"), "Inscribe", "Logged", "Draft", "Book"),
            expandedTheme(Roles.COLLECTIONS, Input.TEXT, Program.ARITHMETIC, listOf("Gallery", "Shelf", "Carousel", "Showroom", "Mosaic"), listOf("wide", "tall", "regular", "uniformed"), "Arrange", "Populated", "Vacant", "Album"),
            expandedTheme(Roles.COLLECTIONS, Input.TEXT, Program.BRANCHING, listOf("Facet", "Curator", "Topic", "Spotlight", "Folio"), listOf("featured", "promoted", "concealed", "showcased"), "Curate", "Visible", "Undrawn", "FilterIcon"),
            expandedTheme(Roles.COLLECTIONS, Input.TEXT, Program.ACCUMULATION, listOf("Collection", "Folder", "Deck", "Portfolio", "Satchel"), listOf("bundled", "stuffed", "mounted", "sorteddeck"), "Gather", "Packed", "Unpacked", "Drawer"),
            expandedTheme(Roles.COLLECTIONS, Input.TEXT, Program.TEXT, listOf("Placard", "Sticker", "Monograph", "Postcard", "Brochure"), listOf("visual", "vibrant", "glossy", "framed"), "Display", "Shown", "HiddenCard", "Canvas"),
            // CONFIGURATION
            expandedTheme(Roles.CONFIGURATION, Input.INTEGER, Program.ARITHMETIC, listOf("Concurrency", "Workers", "Threads", "Cores", "Executors"), listOf("fast", "scalable", "tuned", "responsive"), "Tune", "Boosted", "Damped", "Gear"),
            expandedTheme(Roles.CONFIGURATION, Input.INTEGER, Program.BRANCHING, listOf("Toggle", "Switchboard", "Feature", "Option", "Control"), listOf("experimental", "gated", "legacy", "safemode"), "Flip", "Enabled", "Disabled", "Lever"),
            expandedTheme(Roles.CONFIGURATION, Input.INTEGER, Program.ACCUMULATION, listOf("Cache", "Ring", "Prefetch", "Pool", "Depth"), listOf("deep", "warm", "dynamic", "buffered"), "Resize", "Cached", "Flushed", "Tank"),
            expandedTheme(Roles.CONFIGURATION, Input.INTEGER, Program.TEXT, listOf("Preset", "Setting", "Preference", "Profile", "Title"), listOf("simple", "custom", "default", "basic"), "Configure", "Customized", "Baseline", "Plaque"),
            expandedTheme(Roles.CONFIGURATION, Input.PAIR, Program.ARITHMETIC, listOf("Columns", "Viewport", "Zoom", "Aspect", "RatioPx"), listOf("fluid", "symmetric", "crisp", "proportional"), "Align", "Snapped", "Freeform", "Wireframe"),
            expandedTheme(Roles.CONFIGURATION, Input.PAIR, Program.BRANCHING, listOf("Pane", "Orientation", "Fold", "Layout", "Snap"), listOf("adaptive", "layered", "stacked", "sideways"), "Dock", "Docked", "Unpinned", "BoxIcon"),
            expandedTheme(Roles.CONFIGURATION, Input.PAIR, Program.ACCUMULATION, listOf("Gutter", "Insets", "Margin", "Padding", "Spacing"), listOf("uniform", "padded", "comfy", "airy"), "Space", "Expanded", "Collapsed", "GapIcon"),
            expandedTheme(Roles.CONFIGURATION, Input.PAIR, Program.TEXT, listOf("Theme", "Palette", "Typography", "Appearance", "Finish"), listOf("contrasted", "bold", "light", "dark"), "Style", "Themed", "Monochrome", "Swatch"),
            expandedTheme(Roles.CONFIGURATION, Input.WIDE, Program.ARITHMETIC, listOf("Backoff", "Jitter", "Delay", "Cooldown", "Cadence"), listOf("gradual", "exponential", "smooth", "steady"), "Pace", "Waiting", "Immediate", "Metronome"),
            expandedTheme(Roles.CONFIGURATION, Input.WIDE, Program.BRANCHING, listOf("Scheduler", "Cron", "Alarm", "Sync", "Trigger"), listOf("periodic", "overnight", "quiet", "awake"), "Schedule", "Scheduled", "Suspended", "Clock"),
            expandedTheme(Roles.CONFIGURATION, Input.WIDE, Program.ACCUMULATION, listOf("Lease", "Quota", "HorizonSpan", "Expiry", "Allowance"), listOf("elastic", "persistent", "rotating", "steadfast"), "Extend", "Retained", "Evicted", "Vault"),
            expandedTheme(Roles.CONFIGURATION, Input.WIDE, Program.TEXT, listOf("Notice", "Announcement", "Reminder", "Prompt", "BannerMsg"), listOf("helpful", "urgentmsg", "silentmsg", "verbose"), "Announce", "Active", "Quiescent", "Megaphone"),
            expandedTheme(Roles.CONFIGURATION, Input.TEXT, Program.ARITHMETIC, listOf("Port", "Header", "Hop", "Retry", "Channel"), listOf("direct", "routed", "proxied", "local"), "Route", "Forwarded", "Dropped", "Compass"),
            expandedTheme(Roles.CONFIGURATION, Input.TEXT, Program.BRANCHING, listOf("Environment", "Endpoint", "Auth", "Proxy", "Tunnel"), listOf("secure", "sandbox", "production", "trusted"), "Connect", "Online", "Offline", "Padlock"),
            expandedTheme(Roles.CONFIGURATION, Input.TEXT, Program.ACCUMULATION, listOf("Namespace", "Registry", "Inventory", "Directory", "Catalog"), listOf("native", "remote", "federatedrealm", "resolved"), "Register", "Registered", "Unregistered", "LedgerBook"),
            expandedTheme(Roles.CONFIGURATION, Input.TEXT, Program.TEXT, listOf("Gateway", "Domain", "Hostname", "Locale", "Moniker"), listOf("primary", "regional", "verifiedhost", "aliased"), "Save", "Attached", "Disconnected", "Globe"),
        ).associateBy { ExpandedThemeKey(it.roles, it.input, requireNotNull(it.program)) }

        fun forProfile(profile: JunkGenerationProfile): JunkLayoutTheme =
            if (profile.usesExpandedLayoutThemes) {
                expandedThemesByKey.getValue(ExpandedThemeKey(profile.roles, profile.input, profile.program))
            } else {
                themesByKey.getValue(profile.roles to profile.input)
            }

        fun allThemes(): List<JunkLayoutTheme> = themesByKey.values.toList()

        fun allExpandedThemes(): List<JunkLayoutTheme> = expandedThemesByKey.values.toList()

        private fun expandedTheme(
            roles: Roles,
            input: Input,
            program: Program,
            nouns: List<String>,
            modifiers: List<String>,
            actionLabel: String,
            toggleOnLabel: String,
            toggleOffLabel: String,
            visualLabel: String,
        ): JunkLayoutTheme {
            val r = roles.ordinal
            val i = input.ordinal
            val p = program.ordinal
            val index = (r * 4 + i) * 4 + p
            val palette = expandedPalette(index)
            val widgetPad = 2 + (r * 2 + i * 1 + p * 3) % 8
            val containerPad = 10 + (r * 3 + i * 2 + p * 1) % 8
            val rootPad = 18 + (r * 3 + i * 1 + p * 5) % 12
            val marginTop = 2 + (r * 1 + i * 3 + p * 2) % 8
            val marginHorizontal = 2 + (r * 3 + i * 2 + p * 3) % 8
            val bodySp = 12 + (r * 3 + i * 1 + p * 5) % 8
            val titleSp = 20 + (r * 5 + i * 1 + p * 7) % 12

            fun cap(word: String): String = word.replaceFirstChar { it.uppercaseChar() }
            val n = nouns.map { it.lowercase() }
            val m = modifiers.map { it.lowercase() }
            val labels = listOf(
                "${cap(n[0])} ${n[1]}",
                "${cap(n[2])} ${n[3]}",
                "${cap(n[4])} ${n[0]}",
                "${cap(m[0])} ${n[1]}",
                "${cap(m[1])} ${n[2]}",
                "${cap(m[2])} ${n[4]}",
            )
            val stringLabels = listOf(
                "${cap(n[1])} ${n[2]}",
                "${cap(n[3])} ${n[4]}",
                "${cap(n[0])} ${n[3]}",
                "${cap(m[3])} ${n[0]}",
                "${cap(m[0])} ${n[3]}",
                "${cap(m[2])} ${n[1]}",
            )
            val rangeTheme = if (roles == Roles.RULES && input == Input.PAIR && program == Program.ARITHMETIC) {
                RangeTheme(
                    lowLabel = labels[0],
                    highLabel = labels[1],
                    prefix = cap(n[4]),
                    modeDescription = labels[2],
                    modes = m.take(3).map(::cap),
                    previewLabel = "${cap(n[4])} ${visualLabel.lowercase()}",
                )
            } else null
            val settingsTheme = if (roles == Roles.CONFIGURATION && program == Program.ARITHMETIC) {
                SettingsTheme(
                    enableAdjustmentsLabel = "${cap(actionLabel)} ${n[0]} ${n[1]}",
                    sliderLabels = labels.take(4),
                    switchLabels = listOf("${cap(m[0])} ${n[2]}", "${cap(m[1])} ${n[3]}", "${cap(m[2])} ${n[4]}"),
                )
            } else null
            return JunkLayoutTheme(
                roles = roles,
                input = input,
                program = program,
                backgrounds = palette.backgrounds,
                foregrounds = palette.foregrounds,
                surfaceDrawableColor = palette.surface,
                controlDrawableColor = palette.control,
                controlStrokeColor = palette.stroke,
                iconFillColor = palette.icon,
                widgetPaddingDp = widgetPad,
                containerPaddingDp = containerPad,
                rootPaddingDp = rootPad,
                marginTopDp = marginTop,
                marginHorizontalDp = marginHorizontal,
                bodyTextSizeSp = bodySp,
                titleTextSizeSp = titleSp,
                labels = labels,
                qualifiers = m,
                stringLabels = stringLabels,
                actionLabel = cap(actionLabel),
                toggleOnLabel = cap(toggleOnLabel),
                toggleOffLabel = cap(toggleOffLabel),
                imageDescription = "${cap(n[0])} ${visualLabel.lowercase()}",
                rangeTheme = rangeTheme,
                settingsTheme = settingsTheme,
            )
        }

        private fun expandedPalette(index: Int): Palette {
            val hueBase = index * (360.0 / 64.0)
            val tier = index % 4
            val dlBg = tier * 0.006
            val dlFg = tier * 0.008
            val dsBg = 0.22 + (tier % 2) * 0.09 + (index / 16) * 0.03
            val dsFg = 0.45 + (tier % 2) * 0.11 + (index / 16) * 0.03
            return Palette(
                backgrounds = listOf(
                    hslToHex(hueBase, dsBg, 0.966 - dlBg),
                    hslToHex(hueBase + 2.5, dsBg + 0.04, 0.930 - dlBg),
                    hslToHex(hueBase - 2.5, dsBg + 0.08, 0.892 - dlBg),
                ),
                foregrounds = listOf(
                    hslToHex(hueBase, dsFg, 0.140 + dlFg),
                    hslToHex(hueBase + 3.0, dsFg + 0.05, 0.175 + dlFg),
                    hslToHex(hueBase - 3.0, dsFg + 0.08, 0.105 + dlFg),
                ),
                surface = hslToHex(hueBase + 1.2, dsBg + 0.02, 0.948 - dlBg),
                control = hslToHex(hueBase - 1.2, dsBg + 0.06, 0.911 - dlBg),
                stroke = hslToHex(hueBase + 1.5, dsFg + 0.04, 0.205 + dlFg),
                icon = hslToHex(hueBase - 1.5, dsFg + 0.06, 0.158 + dlFg),
            )
        }

        private fun hslToHex(hueDegrees: Double, saturation: Double, lightness: Double): String {
            val h = (((hueDegrees % 360.0) + 360.0) % 360.0) / 360.0
            val r: Double
            val g: Double
            val b: Double
            if (saturation == 0.0) {
                r = lightness; g = lightness; b = lightness
            } else {
                val q = if (lightness < 0.5) lightness * (1.0 + saturation) else lightness + saturation - lightness * saturation
                val p = 2.0 * lightness - q
                fun hue2rgb(tRaw: Double): Double {
                    var t = tRaw
                    if (t < 0.0) t += 1.0
                    if (t > 1.0) t -= 1.0
                    return when {
                        t < 1.0 / 6.0 -> p + (q - p) * 6.0 * t
                        t < 0.5 -> q
                        t < 2.0 / 3.0 -> p + (q - p) * (2.0 / 3.0 - t) * 6.0
                        else -> p
                    }
                }
                r = hue2rgb(h + 1.0 / 3.0)
                g = hue2rgb(h)
                b = hue2rgb(h - 1.0 / 3.0)
            }
            val ri = Math.round(r * 255.0).toInt().coerceIn(0, 255)
            val gi = Math.round(g * 255.0).toInt().coerceIn(0, 255)
            val bi = Math.round(b * 255.0).toInt().coerceIn(0, 255)
            return "#%02X%02X%02X".format(ri, gi, bi)
        }

        private fun theme(
            roles: Roles,
            input: Input,
            labels: List<String>,
            qualifiers: List<String>,
            stringLabels: List<String>,
            actionLabel: String,
            toggleOnLabel: String,
            toggleOffLabel: String,
            imageDescription: String,
            rangeLowLabel: String? = null,
            rangeHighLabel: String? = null,
            rangePrefix: String? = null,
            rangeModeDescription: String? = null,
            rangeModes: List<String>? = null,
            rangePreviewLabel: String? = null,
            enableAdjustmentsLabel: String? = null,
            sliderSettingLabels: List<String>? = null,
            switchSettingLabels: List<String>? = null,
        ): JunkLayoutTheme {
            val r = roles.ordinal
            val i = input.ordinal
            val palette = palettes[r * 4 + i]
            val widgetPad = 2 + (r * 1 + i * 2) % 7
            val containerPad = 9 + (r * 3 + i * 1) % 7
            val rootPad = 16 + (r * 4 + i * 1) % 13
            val bodySp = 12 + (r * 2 + i * 1) % 6
            val titleSp = 18 + (r * 1 + i * 4) % 9
            val rangeTheme = if (rangeLowLabel != null) {
                RangeTheme(
                    lowLabel = rangeLowLabel,
                    highLabel = requireNotNull(rangeHighLabel),
                    prefix = requireNotNull(rangePrefix),
                    modeDescription = requireNotNull(rangeModeDescription),
                    modes = requireNotNull(rangeModes),
                    previewLabel = requireNotNull(rangePreviewLabel),
                )
            } else null
            val settingsTheme = if (enableAdjustmentsLabel != null) {
                SettingsTheme(
                    enableAdjustmentsLabel = enableAdjustmentsLabel,
                    sliderLabels = requireNotNull(sliderSettingLabels),
                    switchLabels = requireNotNull(switchSettingLabels),
                )
            } else null
            return JunkLayoutTheme(
                roles = roles,
                input = input,
                backgrounds = palette.backgrounds,
                foregrounds = palette.foregrounds,
                surfaceDrawableColor = palette.surface,
                controlDrawableColor = palette.control,
                controlStrokeColor = palette.stroke,
                iconFillColor = palette.icon,
                widgetPaddingDp = widgetPad,
                containerPaddingDp = containerPad,
                rootPaddingDp = rootPad,
                marginTopDp = widgetPad,
                marginHorizontalDp = widgetPad,
                bodyTextSizeSp = bodySp,
                titleTextSizeSp = titleSp,
                labels = labels,
                qualifiers = qualifiers,
                stringLabels = stringLabels,
                actionLabel = actionLabel,
                toggleOnLabel = toggleOnLabel,
                toggleOffLabel = toggleOffLabel,
                imageDescription = imageDescription,
                rangeTheme = rangeTheme,
                settingsTheme = settingsTheme,
            )
        }

        private data class Palette(
            val backgrounds: List<String>,
            val foregrounds: List<String>,
            val surface: String,
            val control: String,
            val stroke: String,
            val icon: String,
        )
    }
}
