package com.learnspeak.practice

import kotlinx.serialization.Serializable

/**
 * The three steps of the speech progression, from easiest to hardest.
 * Clinical note: children usually master single CV syllables (ma, ba, po) before closed
 * syllables (bum, hav) and before words of 2+ syllables, so the app practises in that order.
 */
@Serializable
enum class PracticeLevel(val nameHe: String, val nameEn: String) {
    SYLLABLES("הֲבָרוֹת", "Syllables"),
    SHORT_WORDS("מִלִּים קְצָרוֹת", "Short words"),
    BIG_WORDS("מִלִּים אֲרוּכּוֹת", "Big words"),
}

/** The machines of the construction site. [syllables] are used when the child taps them in Free Play. */
@Serializable
enum class Machine(val nameHe: String, val nameEn: String, val syllables: List<String>) {
    CRANE("מָנוֹף", "Crane", listOf("מָ", "נוֹף")),
    DUMP_TRUCK("מַשָּׂאִית", "Dump truck", listOf("מַ", "שָּׂ", "אִית")),
    TRACTOR("טְרַקְטוֹר", "Tractor", listOf("טְרַק", "טוֹר")),
    EXCAVATOR("מַחְפֵּר", "Excavator", listOf("מַחְ", "פֵּר")),
    LOADER("שׁוֹפֶל", "Loader", listOf("שׁוֹ", "פֶל")),
}

/**
 * One practice target. Everything is written with nikud so text-to-speech pronounces it exactly.
 * [syllables] is the beat-by-beat split used for modelling (one entry for a single syllable).
 */
@Serializable
data class PracticeTarget(
    val id: String,
    val level: PracticeLevel,
    val word: String,
    val syllables: List<String>,
    val emoji: String = "📦",
    val custom: Boolean = false,
)

/** One turn in the practice loop: the child imitates [text]. A blend step puts the syllables together. */
data class PracticeStep(val text: String, val syllables: List<String>, val isBlend: Boolean)

/**
 * How a target is broken into turns:
 * - syllable or short word: one turn (short words are modelled slowly, syllable by syllable, then whole);
 * - big word: one turn per syllable, then a final "blend" turn for the whole word.
 */
fun PracticeTarget.steps(): List<PracticeStep> = when {
    level == PracticeLevel.BIG_WORDS && syllables.size > 1 ->
        syllables.map { PracticeStep(it, listOf(it), isBlend = false) } + PracticeStep(word, syllables, isBlend = true)
    else -> listOf(PracticeStep(word, syllables, isBlend = false))
}

/**
 * Built-in starter curriculum, ordered the way a speech therapist would introduce sounds:
 * early sounds first (lip sounds מ/ב/פ, then tip-of-tongue ט/ד/נ, open vowels), back sounds (ק/ג/כ) later.
 * Parents/therapists can switch targets off or add their own in the Parent Zone.
 */
object BuiltInCurriculum {
    val targets: List<PracticeTarget> = listOf(
        // 1. Single syllables — lips (מ ב פ) + vowels
        t("s_ma", PracticeLevel.SYLLABLES, "מָה", "🐑"),
        t("s_ba", PracticeLevel.SYLLABLES, "בָּה", "🧱"),
        t("s_po", PracticeLevel.SYLLABLES, "פּוֹ", "👉"),
        t("s_bu", PracticeLevel.SYLLABLES, "בּוּ", "👻"),
        t("s_mu", PracticeLevel.SYLLABLES, "מוּ", "🐄"),
        t("s_pa", PracticeLevel.SYLLABLES, "פָּה", "👄"),
        t("s_bum", PracticeLevel.SYLLABLES, "בּוּם", "💥"),
        // tongue tip (ט ד נ ת) + glottal ה
        t("s_to", PracticeLevel.SYLLABLES, "טוֹ", "🚂"),
        t("s_di", PracticeLevel.SYLLABLES, "דִּי", "🎵"),
        t("s_na", PracticeLevel.SYLLABLES, "נָה", "🎶"),
        t("s_ta", PracticeLevel.SYLLABLES, "תָּה", "🍵"),
        t("s_hav", PracticeLevel.SYLLABLES, "הָב", "🐶"),
        t("s_hop", PracticeLevel.SYLLABLES, "הוֹפּ", "🤸"),
        // back of the tongue (ק ג) — usually later
        t("s_ko", PracticeLevel.SYLLABLES, "קוֹ", "🐓"),
        t("s_ga", PracticeLevel.SYLLABLES, "גָּה", "🦆"),

        // 2. Short words (1–2 syllables)
        t("w_od", PracticeLevel.SHORT_WORDS, "עוֹד", "🙌"),
        t("w_har", PracticeLevel.SHORT_WORDS, "הַר", "⛰️"),
        t("w_kaf", PracticeLevel.SHORT_WORDS, "כַּף", "🥄"),
        t("w_bots", PracticeLevel.SHORT_WORDS, "בּוֹץ", "🟤"),
        t("w_hol", PracticeLevel.SHORT_WORDS, "חוֹל", "🏖️"),
        t("w_dag", PracticeLevel.SHORT_WORDS, "דָּג", "🐟"),
        t("w_pil", PracticeLevel.SHORT_WORDS, "פִּיל", "🐘"),
        t("w_tut", PracticeLevel.SHORT_WORDS, "תּוּת", "🍓"),
        t("w_mayim", PracticeLevel.SHORT_WORDS, "מַיִם", "💧", "מַ", "יִם"),
        t("w_bubba", PracticeLevel.SHORT_WORDS, "בּוּבָּה", "🪆", "בּוּ", "בָּה"),
        t("w_oto", PracticeLevel.SHORT_WORDS, "אוֹטוֹ", "🚗", "אוֹ", "טוֹ"),
        t("w_bayit", PracticeLevel.SHORT_WORDS, "בַּיִת", "🏠", "בַּ", "יִת"),
        t("w_even", PracticeLevel.SHORT_WORDS, "אֶבֶן", "🪨", "אֶ", "בֶן"),
        t("w_kadur", PracticeLevel.SHORT_WORDS, "כַּדּוּר", "⚽", "כַּ", "דּוּר"),
        t("w_galgal", PracticeLevel.SHORT_WORDS, "גַּלְגַּל", "🛞", "גַּל", "גַּל"),

        // 3. Big words, beat by beat
        t("b_tractor", PracticeLevel.BIG_WORDS, "טְרַקְטוֹר", "🚜", "טְרַק", "טוֹר"),
        t("b_crane", PracticeLevel.BIG_WORDS, "מָנוֹף", "🏗️", "מָ", "נוֹף"),
        t("b_airplane", PracticeLevel.BIG_WORDS, "מָטוֹס", "✈️", "מָ", "טוֹס"),
        t("b_car", PracticeLevel.BIG_WORDS, "מְכוֹנִית", "🚗", "מְכוֹ", "נִית"),
        t("b_digger", PracticeLevel.BIG_WORDS, "מַחְפְּרוֹן", "🚧", "מַחְ", "פְּרוֹן"),
        t("b_wagon", PracticeLevel.BIG_WORDS, "עֲגָלָה", "🛒", "עֲ", "גָ", "לָה"),
        t("b_truck", PracticeLevel.BIG_WORDS, "מַשָּׂאִית", "🚚", "מַ", "שָּׂ", "אִית"),
        t("b_banana", PracticeLevel.BIG_WORDS, "בָּנָנָה", "🍌", "בָּ", "נָ", "נָה"),
        t("b_train", PracticeLevel.BIG_WORDS, "רַכֶּבֶת", "🚂", "רַ", "כֶּ", "בֶת"),
        t("b_bus", PracticeLevel.BIG_WORDS, "אוֹטוֹבּוּס", "🚌", "אוֹ", "טוֹ", "בּוּס"),
        t("b_bike", PracticeLevel.BIG_WORDS, "אוֹפַנַּיִם", "🚲", "אוֹ", "פַ", "נַּ", "יִם"),
        t("b_helicopter", PracticeLevel.BIG_WORDS, "הֶלִיקוֹפְּטֶר", "🚁", "הֶ", "לִי", "קוֹפְּ", "טֶר"),
    )

    private fun t(id: String, level: PracticeLevel, word: String, emoji: String, vararg syllables: String) =
        PracticeTarget(id, level, word, if (syllables.isEmpty()) listOf(word) else syllables.toList(), emoji)
}

/** Warm, effort-focused praise (never "wrong"). */
object Praise {
    val bigPraise = listOf("יָפֶה מְאוֹד!", "כָּל הַכָּבוֹד!", "מְצֻיָּן!", "וָאוּ, אֵיזֶה יֹפִי!", "אַלּוּף!")
    val smallPraise = listOf("יֵשׁ!", "יוֹפִי!", "נֶהְדָּר!", "כֵּן!")
    const val TOGETHER = "בּוֹאוּ נַגִּיד בְּיַחַד"
    const val AGAIN = "עוֹד פַּעַם!"
    const val ALMOST = "כִּמְעַט! עוֹד פַּעַם:"
    const val GREAT_EFFORT = "אֵיזֶה נִסָּיוֹן יָפֶה!"
    const val ALL_TOGETHER_NOW = "וְעַכְשָׁו בְּיַחַד:"
}
