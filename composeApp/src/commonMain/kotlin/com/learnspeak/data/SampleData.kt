package com.learnspeak.data

import com.learnspeak.domain.HebrewLetter
import com.learnspeak.domain.NikudMark
import com.learnspeak.domain.VocabularyWord
import com.learnspeak.domain.WordCategory
import com.learnspeak.domain.WordCategory.ANIMALS
import com.learnspeak.domain.WordCategory.AROUND_US
import com.learnspeak.domain.WordCategory.COLORS
import com.learnspeak.domain.WordCategory.FAMILY
import com.learnspeak.domain.WordCategory.FOOD
import com.learnspeak.domain.WordCategory.NUMBERS

/**
 * Built-in lesson content. To add a word, add a line to [words]; to attach a real voice
 * recording, put the file in composeResources/files/audio/ and set audioFile = "files/audio/<name>.mp3".
 */
object SampleData {

    val words: List<VocabularyWord> = listOf(
        // Animals
        VocabularyWord("lion", "אַרְיֵה", "lion", "🦁", ANIMALS),
        VocabularyWord("dog", "כֶּלֶב", "dog", "🐶", ANIMALS),
        VocabularyWord("cat", "חָתוּל", "cat", "🐱", ANIMALS),
        VocabularyWord("horse", "סוּס", "horse", "🐴", ANIMALS),
        VocabularyWord("fish", "דָּג", "fish", "🐟", ANIMALS),
        VocabularyWord("elephant", "פִּיל", "elephant", "🐘", ANIMALS),
        VocabularyWord("monkey", "קוֹף", "monkey", "🐒", ANIMALS),
        VocabularyWord("turtle", "צָב", "turtle", "🐢", ANIMALS),
        VocabularyWord("cow", "פָּרָה", "cow", "🐄", ANIMALS),
        VocabularyWord("bear", "דּוֹב", "bear", "🐻", ANIMALS),
        VocabularyWord("camel", "גָּמָל", "camel", "🐫", ANIMALS),
        VocabularyWord("snake", "נָחָשׁ", "snake", "🐍", ANIMALS),
        VocabularyWord("mouse", "עַכְבָּר", "mouse", "🐭", ANIMALS),
        VocabularyWord("zebra", "זֶבְּרָה", "zebra", "🦓", ANIMALS),
        VocabularyWord("peacock", "טַוָּוס", "peacock", "🦚", ANIMALS),
        VocabularyWord("hippo", "הִיפּוֹפּוֹטָם", "hippo", "🦛", ANIMALS),
        // Colors
        VocabularyWord("red", "אָדוֹם", "red", "🔴", COLORS),
        VocabularyWord("blue", "כָּחוֹל", "blue", "🔵", COLORS),
        VocabularyWord("yellow", "צָהוֹב", "yellow", "🟡", COLORS),
        VocabularyWord("green", "יָרוֹק", "green", "🟢", COLORS),
        VocabularyWord("white", "לָבָן", "white", "⚪", COLORS),
        VocabularyWord("black", "שָׁחוֹר", "black", "⚫", COLORS),
        VocabularyWord("orange", "כָּתוֹם", "orange", "🟠", COLORS),
        VocabularyWord("pink", "וָרוֹד", "pink", "🩷", COLORS),
        // Food
        VocabularyWord("bread", "לֶחֶם", "bread", "🍞", FOOD),
        VocabularyWord("apple", "תַּפּוּחַ", "apple", "🍎", FOOD),
        VocabularyWord("banana", "בָּנָנָה", "banana", "🍌", FOOD),
        VocabularyWord("milk", "חָלָב", "milk", "🥛", FOOD),
        VocabularyWord("egg", "בֵּיצָה", "egg", "🥚", FOOD),
        VocabularyWord("cake", "עוּגָה", "cake", "🎂", FOOD),
        VocabularyWord("water", "מַיִם", "water", "💧", FOOD),
        VocabularyWord("lemon", "לִימוֹן", "lemon", "🍋", FOOD),
        VocabularyWord("carrot", "גֶּזֶר", "carrot", "🥕", FOOD),
        VocabularyWord("cheese", "גְּבִינָה", "cheese", "🧀", FOOD),
        // Numbers
        VocabularyWord("one", "אַחַת", "one", "1️⃣", NUMBERS),
        VocabularyWord("two", "שְׁתַּיִים", "two", "2️⃣", NUMBERS),
        VocabularyWord("three", "שָׁלוֹשׁ", "three", "3️⃣", NUMBERS),
        VocabularyWord("four", "אַרְבַּע", "four", "4️⃣", NUMBERS),
        VocabularyWord("five", "חָמֵשׁ", "five", "5️⃣", NUMBERS),
        VocabularyWord("six", "שֵׁשׁ", "six", "6️⃣", NUMBERS),
        VocabularyWord("seven", "שֶׁבַע", "seven", "7️⃣", NUMBERS),
        VocabularyWord("ten", "עֶשֶׂר", "ten", "🔟", NUMBERS),
        // Family
        VocabularyWord("dad", "אַבָּא", "dad", "👨", FAMILY),
        VocabularyWord("mom", "אִמָּא", "mom", "👩", FAMILY),
        VocabularyWord("grandpa", "סָבָא", "grandpa", "👴", FAMILY),
        VocabularyWord("grandma", "סָבְתָא", "grandma", "👵", FAMILY),
        VocabularyWord("brother", "אָח", "brother", "👦", FAMILY),
        VocabularyWord("sister", "אָחוֹת", "sister", "👧", FAMILY),
        VocabularyWord("baby", "תִּינוֹק", "baby", "👶", FAMILY),
        // Around us
        VocabularyWord("house", "בַּיִת", "house", "🏠", AROUND_US),
        VocabularyWord("sun", "שֶׁמֶשׁ", "sun", "☀️", AROUND_US),
        VocabularyWord("moon", "יָרֵחַ", "moon", "🌙", AROUND_US),
        VocabularyWord("tree", "עֵץ", "tree", "🌳", AROUND_US),
        VocabularyWord("sea", "יָם", "sea", "🌊", AROUND_US),
        VocabularyWord("king", "מֶלֶךְ", "king", "👑", AROUND_US),
        VocabularyWord("spoon", "כַּף", "spoon", "🥄", AROUND_US),
        VocabularyWord("balloon", "בָּלוֹן", "balloon", "🎈", AROUND_US),
        VocabularyWord("train", "רַכֶּבֶת", "train", "🚂", AROUND_US),
        VocabularyWord("rose", "וֶרֶד", "rose", "🌹", AROUND_US),
        VocabularyWord("mountain", "הַר", "mountain", "⛰️", AROUND_US),
        VocabularyWord("ball", "כַּדּוּר", "ball", "⚽", AROUND_US),
    )

    val letters: List<HebrewLetter> = listOf(
        HebrewLetter("alef", "א", "אָלֶף", "Alef", "silent / a", "אַ", "lion"),
        HebrewLetter("bet", "ב", "בֵּית", "Bet", "b / v", "בַּ", "house"),
        HebrewLetter("gimel", "ג", "גִּימֶל", "Gimel", "g", "גַּ", "camel"),
        HebrewLetter("dalet", "ד", "דָּלֶת", "Dalet", "d", "דַּ", "fish"),
        HebrewLetter("he", "ה", "הֵא", "He", "h", "הַ", "hippo"),
        HebrewLetter("vav", "ו", "וָו", "Vav", "v / o / u", "וַ", "rose"),
        HebrewLetter("zayin", "ז", "זַיִן", "Zayin", "z", "זַ", "zebra"),
        HebrewLetter("het", "ח", "חֵית", "Het", "ch", "חַ", "cat"),
        HebrewLetter("tet", "ט", "טֵית", "Tet", "t", "טַ", "peacock"),
        HebrewLetter("yod", "י", "יוֹד", "Yod", "y / i", "יַ", "moon"),
        HebrewLetter("kaf", "כ", "כַּף", "Kaf", "k / kh", "כַּ", "dog"),
        HebrewLetter("kaf_sofit", "ך", "כַף סוֹפִית", "Final Kaf", "kh", "אַךְ", "king", isFinal = true, baseLetterId = "kaf"),
        HebrewLetter("lamed", "ל", "לָמֶד", "Lamed", "l", "לַ", "lemon"),
        HebrewLetter("mem", "מ", "מֵם", "Mem", "m", "מַ", "water"),
        HebrewLetter("mem_sofit", "ם", "מֵם סוֹפִית", "Final Mem", "m", "אַם", "sea", isFinal = true, baseLetterId = "mem"),
        HebrewLetter("nun", "נ", "נוּן", "Nun", "n", "נַ", "snake"),
        HebrewLetter("nun_sofit", "ן", "נוּן סוֹפִית", "Final Nun", "n", "אַן", "balloon", isFinal = true, baseLetterId = "nun"),
        HebrewLetter("samekh", "ס", "סָמֶךְ", "Samekh", "s", "סַ", "horse"),
        HebrewLetter("ayin", "ע", "עַיִן", "Ayin", "silent / a", "עַ", "mouse"),
        HebrewLetter("pe", "פ", "פֵּא", "Pe", "p / f", "פַּ", "elephant"),
        HebrewLetter("pe_sofit", "ף", "פֵא סוֹפִית", "Final Pe", "f", "אַף", "spoon", isFinal = true, baseLetterId = "pe"),
        HebrewLetter("tsadi", "צ", "צָדִי", "Tsadi", "ts", "צַ", "turtle"),
        HebrewLetter("tsadi_sofit", "ץ", "צָדִי סוֹפִית", "Final Tsadi", "ts", "אַץ", "tree", isFinal = true, baseLetterId = "tsadi"),
        HebrewLetter("qof", "ק", "קוֹף", "Qof", "k", "קַ", "monkey"),
        HebrewLetter("resh", "ר", "רֵישׁ", "Resh", "r", "רַ", "train"),
        HebrewLetter("shin", "ש", "שִׁין", "Shin", "sh / s", "שַׁ", "sun"),
        HebrewLetter("tav", "ת", "תָּו", "Tav", "t", "תַּ", "apple"),
    )

    val nikud: List<NikudMark> = listOf(
        NikudMark("kamatz", "ָ", "קָמָץ", "Kamatz", "a"),
        NikudMark("patach", "ַ", "פַּתָּח", "Patach", "a"),
        NikudMark("tzere", "ֵ", "צֵירֵי", "Tzere", "e"),
        NikudMark("segol", "ֶ", "סֶגּוֹל", "Segol", "e"),
        NikudMark("hirik", "ִ", "חִירִיק", "Hirik", "i"),
        NikudMark("holam", "ֹ", "חוֹלָם", "Holam", "o"),
        NikudMark("kubutz", "ֻ", "קֻבּוּץ", "Kubutz", "u"),
    )

    private val wordsById = words.associateBy { it.id }
    private val lettersById = letters.associateBy { it.id }

    fun word(id: String): VocabularyWord = wordsById.getValue(id)
    fun letter(id: String): HebrewLetter = lettersById.getValue(id)
    fun wordsIn(category: WordCategory?): List<VocabularyWord> =
        if (category == null) words else words.filter { it.category == category }

    /** Words short enough for the Word Builder game (2–4 letters). */
    val builderWords: List<VocabularyWord> get() = words.filter { it.letters.size in 2..4 }

    /** Plain letters (no finals duplicated) used as distractor tiles. */
    val plainLetterChars: List<String> = letters.map { it.char }

    /** Fun emoji stickers unlocked with stars, in order. */
    val stickers: List<String> = listOf(
        "🦄", "🚀", "🌈", "🦖", "🍦", "🎸", "🐙", "🏰", "🦋", "🍉",
        "🚒", "🐳", "🌻", "🎠", "🦒", "🍩", "🛸", "🐧", "🎡", "🦜",
    )
}
