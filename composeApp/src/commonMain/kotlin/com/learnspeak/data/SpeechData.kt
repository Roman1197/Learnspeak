package com.learnspeak.data

/** Groups of practice items. Each pack has its own vehicle and destination in Say & Drive. */
enum class SpeechPack(
    val nameHe: String,
    val nameEn: String,
    val emoji: String,
    /** The vehicle the child drives in Say & Drive. */
    val vehicle: String,
    /** Where the drive ends. */
    val destination: String,
) {
    VEHICLES("רְכָבִים", "Vehicles", "🚚", "🚚", "🏁"),
    FARM("חַוָּה", "Farm", "🐄", "🚜", "🏡"),
    FIRST_WORDS("מִלִּים רִאשׁוֹנוֹת", "First words", "💬", "🚌", "🏠"),
}

/**
 * Something the child hears and tries to say: an onomatopoeia ("טוּק טוּק") or an early word.
 * Texts are written with nikud so text-to-speech pronounces them correctly.
 * Put a recording (e.g. in the therapist's voice) in composeResources/files/audio/ and set
 * [audioFile] to use it instead of text-to-speech.
 */
data class SpeechItem(
    val id: String,
    val emoji: String,
    val word: String,
    val english: String,
    val pack: SpeechPack,
    /** The sound it makes, for vehicles and animals. Null for plain words. */
    val sound: String? = null,
    val audioFile: String? = null,
) {
    /** What the child is asked to imitate: the sound if there is one, otherwise the word. */
    val target: String get() = sound ?: word

    /** Full prompt: "טְרַקְטוֹר... טוּק טוּק טוּק". */
    val prompt: String get() = if (sound != null) "$word... $sound" else word
}

object SpeechData {
    val items: List<SpeechItem> = listOf(
        // Vehicles
        SpeechItem("tractor", "🚜", "טְרַקְטוֹר", "tractor", SpeechPack.VEHICLES, "טוּק טוּק טוּק"),
        SpeechItem("truck", "🚚", "מַשָּׂאִית", "truck", SpeechPack.VEHICLES, "וְרוּם וְרוּם"),
        SpeechItem("fire_truck", "🚒", "כַּבָּאִית", "fire truck", SpeechPack.VEHICLES, "נִי נוּ, נִי נוּ"),
        SpeechItem("ambulance", "🚑", "אַמְבּוּלַנְס", "ambulance", SpeechPack.VEHICLES, "וִיוּ, וִיוּ"),
        SpeechItem("police", "🚓", "מִשְׁטָרָה", "police car", SpeechPack.VEHICLES, "אוּ אָה, אוּ אָה"),
        SpeechItem("bus", "🚌", "אוֹטוֹבּוּס", "bus", SpeechPack.VEHICLES, "בִּיפּ בִּיפּ"),
        SpeechItem("car", "🚗", "אוֹטוֹ", "car", SpeechPack.VEHICLES, "טוּט טוּט"),
        SpeechItem("train", "🚂", "רַכֶּבֶת", "train", SpeechPack.VEHICLES, "צ'וּ צ'וּ"),
        SpeechItem("motorcycle", "🏍️", "אוֹפַנּוֹעַ", "motorcycle", SpeechPack.VEHICLES, "בְּרוּם בְּרוּם"),
        SpeechItem("race_car", "🏎️", "מְכוֹנִית מֵרוֹץ", "race car", SpeechPack.VEHICLES, "זוּם!"),
        SpeechItem("airplane", "✈️", "מָטוֹס", "airplane", SpeechPack.VEHICLES, "וּוּוּשׁ"),
        SpeechItem("helicopter", "🚁", "מַסּוֹק", "helicopter", SpeechPack.VEHICLES, "טַק טַק טַק"),
        SpeechItem("ship", "🚢", "סְפִינָה", "ship", SpeechPack.VEHICLES, "טוּ טוּ"),
        // Farm (the tractor visits the animals)
        SpeechItem("cow", "🐄", "פָּרָה", "cow", SpeechPack.FARM, "מוּ"),
        SpeechItem("sheep", "🐑", "כִּבְשָׂה", "sheep", SpeechPack.FARM, "מֶה"),
        SpeechItem("dog", "🐶", "כֶּלֶב", "dog", SpeechPack.FARM, "הַב הַב"),
        SpeechItem("cat", "🐱", "חָתוּל", "cat", SpeechPack.FARM, "מְיָאוּ"),
        SpeechItem("rooster", "🐓", "תַּרְנְגוֹל", "rooster", SpeechPack.FARM, "קוּקוּרִיקוּ"),
        SpeechItem("duck", "🦆", "בַּרְוָז", "duck", SpeechPack.FARM, "גַּע גַּע"),
        SpeechItem("donkey", "🫏", "חֲמוֹר", "donkey", SpeechPack.FARM, "אִי אָה"),
        SpeechItem("chick", "🐥", "אֶפְרוֹחַ", "chick", SpeechPack.FARM, "צִיף צִיף"),
        SpeechItem("horse", "🐴", "סוּס", "horse", SpeechPack.FARM, "הִי הִי הִי"),
        SpeechItem("bee", "🐝", "דְּבוֹרָה", "bee", SpeechPack.FARM, "בְּזְזְז"),
        // First words: short, early-developing sounds (b, m, p, d, t, a, o, u)
        SpeechItem("dad", "👨", "אַבָּא", "dad", SpeechPack.FIRST_WORDS),
        SpeechItem("mom", "👩", "אִמָּא", "mom", SpeechPack.FIRST_WORDS),
        SpeechItem("water", "💧", "מַיִם", "water", SpeechPack.FIRST_WORDS),
        SpeechItem("ball", "⚽", "כַּדּוּר", "ball", SpeechPack.FIRST_WORDS),
        SpeechItem("doll", "🪆", "בּוּבָּה", "doll", SpeechPack.FIRST_WORDS),
        SpeechItem("bottle", "🍼", "בַּקְבּוּק", "bottle", SpeechPack.FIRST_WORDS),
        SpeechItem("fish", "🐟", "דָּג", "fish", SpeechPack.FIRST_WORDS),
        SpeechItem("house", "🏠", "בַּיִת", "house", SpeechPack.FIRST_WORDS),
        SpeechItem("shoe", "👟", "נַעַל", "shoe", SpeechPack.FIRST_WORDS),
        SpeechItem("apple", "🍎", "תַּפּוּחַ", "apple", SpeechPack.FIRST_WORDS),
        SpeechItem("bye", "👋", "בַּי בַּי", "bye bye", SpeechPack.FIRST_WORDS),
        SpeechItem("hello", "📞", "הָלוֹ", "hello", SpeechPack.FIRST_WORDS),
        SpeechItem("more", "🙌", "עוֹד", "more", SpeechPack.FIRST_WORDS),
        SpeechItem("hot", "🔥", "חַם", "hot", SpeechPack.FIRST_WORDS),
    )

    fun inPack(pack: SpeechPack): List<SpeechItem> = items.filter { it.pack == pack }

    /** Items that make sense in "Where is the ...?" (things you can point at). */
    val listenable: List<SpeechItem> get() = items.filter { it.pack != SpeechPack.FIRST_WORDS }
}
