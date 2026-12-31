package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class BibleIllustration(
    @DrawableRes val drawableRes: Int,
    val sectionLabel: String,
    val sceneTitle: String,
    val caption: String
)

object PicturesBibleCatalog {

    private val creationArt = R.drawable.img_bible_creation_1798380916083
    private val historyProphetsArt = R.drawable.img_bible_history_prophets_1798380916265
    private val psalmsWisdomArt = R.drawable.img_bible_psalms_wisdom_1798380917044
    private val gospelsArt = R.drawable.img_bible_gospels_1798380917179
    private val epistlesArt = R.drawable.img_bible_epistles_revelation_1798380917530
    private val noahRainbowArt = R.drawable.img_bible_noah_rainbow_1798392771598
    private val shepherdHillsArt = R.drawable.img_bible_shepherd_hills_1798392772627
    private val bethlehemStarArt = R.drawable.img_bible_bethlehem_star_1798392772921
    private val prayerLanternArt = R.drawable.img_bible_prayer_lantern_1798392773205
    private val galileeSunriseArt = R.drawable.img_bible_galilee_sunrise_1798392774300

    private val allScenesOrdered = listOf(
        creationArt,
        shepherdHillsArt,
        prayerLanternArt,
        galileeSunriseArt,
        noahRainbowArt,
        bethlehemStarArt,
        gospelsArt,
        psalmsWisdomArt,
        historyProphetsArt,
        epistlesArt
    )

    private val bookHighlights: Map<String, Pair<String, String>> = mapOf(
        // Pentateuch (Creation & Covenant)
        "gen" to ("The Beginning of God's Creation" to "God forms light, sky, rivers, trees, animals, and humanity, and keeps His covenant promises."),
        "exod" to ("Journey Toward Freedom" to "God leads His people out of Egypt with a pillar of cloud and fire toward the promised land."),
        "lev" to ("Living Set Apart" to "God teaches His people how to worship with reverence, fairness, and care for neighbors."),
        "num" to ("Steps Through the Wilderness" to "Through every desert stop, God remains faithful to guide and provide for His people."),
        "deut" to ("Remembering God's Love" to "Moses reminds the new generation to love God with all their heart and walk in His ways."),
        // History
        "josh" to ("Entering the Promise" to "Be strong and courageous—the Lord goes with His people wherever they step."),
        "judg" to ("Faithful Rescue" to "Even when people drift away, God hears their prayers and raises up rescuers."),
        "ruth" to ("Kindness & Loyalty" to "A story of steadfast family love that prepares the way for King David."),
        "1sam" to ("God Sees the Heart" to "From young Samuel listening in the night to David trusting God, the Lord looks within."),
        "2sam" to ("A Shepherd King" to "God establishes David's kingdom and promises a lasting King whose reign will never end."),
        "1kgs" to ("Wisdom & Wonder" to "Solomon builds the temple and Elijah stands firm for the living God."),
        "2kgs" to ("Prophets of Hope" to "Through changing times, God's word stays true through faithful messengers like Elisha."),
        "1chr" to ("Praise & Heritage" to "Remembering the generations of faith and joyful temple songs of thanksgiving."),
        "2chr" to ("Turning Back to God" to "Whenever God's people humble themselves and pray, He hears and restores them."),
        "ezra" to ("Rebuilding Worship" to "Exiles return home with joy to rebuild God's house and read His Word together."),
        "neh" to ("Hands Together" to "God's people rebuild the city walls with courage, prayer, and teamwork."),
        "esth" to ("For Such a Time as This" to "Courage and quiet trust in God protect His people when they need help most."),
        // Wisdom & Poetry
        "job" to ("Trusting in the Storm" to "Even when life is confusing, God's wisdom and care are greater than every trial."),
        "ps" to ("Beside Still Waters" to "Songs of praise, courage, comfort, and honest prayers to our Good Shepherd."),
        "prov" to ("Pathways of Wisdom" to "Short treasures of kindness, honesty, and good choices for everyday life."),
        "eccl" to ("A Time for Everything" to "Lasting joy is found in reverencing God and cherishing each day He gives."),
        "song" to ("Song of Devotion" to "A poetic celebration of faithful love, beauty, and springtime renewal."),
        // Prophets
        "isa" to ("Light in the Darkness" to "Promises of the coming Prince of Peace and a new heaven and new earth."),
        "jer" to ("Plans for Hope" to "God calls His people back with compassion and promises a new covenant written on the heart."),
        "lam" to ("New Mercies Every Morning" to "Even in sorrow, God's compassions never fail—great is His faithfulness."),
        "ezek" to ("A New Heart" to "God promises to breathe fresh life and place a gentle, faithful spirit within His people."),
        "dan" to ("Brave Faith" to "Standing faithfully with God through lions' dens, fiery trials, and visions of His kingdom."),
        "hos" to ("Unfailing Love" to "God's steadfast mercy keeps calling His people home."),
        "joel" to ("Spirit Poured Out" to "A promise that young and old alike will rejoice as God renews His people."),
        "amos" to ("Justice Like a River" to "True worship shows up in kindness, fairness, and caring for others."),
        "obad" to ("The Lord Reigns" to "Pride fades, but God's kingdom endures forever."),
        "jonah" to ("Mercy Across the Sea" to "God's compassion reaches far and wide to every nation and city."),
        "mic" to ("Act Justly, Love Mercy" to "Walk humbly with your God—a promise pointing ahead to Bethlehem."),
        "nah" to ("Refuge in Trouble" to "The Lord is good, a strong refuge for all who trust in Him."),
        "hab" to ("Rejoicing in Faith" to "Even when figs do not bloom, we can rejoice in the God of our salvation."),
        "zeph" to ("Singing Over You" to "The Lord your God is with you, rejoicing over His people with gladness."),
        "hag" to ("God Is With You" to "Take heart and keep building—the Lord strengthens His people's hands."),
        "zech" to ("A Humble King" to "Prophecies of a gentle King bringing peace to the nations."),
        "mal" to ("The Sun of Righteousness" to "A closing Old Testament promise of rising light and healing."),
        // Gospels
        "matt" to ("The Kingdom of Heaven" to "Jesus teaches on the hillside, heals the hurting, and welcomes every heart."),
        "mark" to ("Compassion in Action" to "From calming the Sea of Galilee to blessing children, Jesus serves with love."),
        "luke" to ("Good News of Great Joy" to "Parables of the lost sheep and loving father show how deeply Jesus cares."),
        "john" to ("The Light of the World" to "Jesus is the Good Shepherd, the Living Water, and the Way to the Father."),
        // Acts, Epistles & Revelation
        "acts" to ("Good News to the Ends of the Earth" to "The Holy Spirit fills the early church with courage, joy, and fellowship."),
        "rom" to ("Nothing Can Separate Us" to "Grace and peace through Jesus, held secure in God's unbreakable love."),
        "1cor" to ("Love Never Fails" to "One body with many gifts, called to walk together in patient, kind love."),
        "2cor" to ("Treasure in Jars of Clay" to "God's strength shines brightest in our weakness and brings comfort in every season."),
        "gal" to ("Fruit of the Spirit" to "Love, joy, peace, patience, kindness, goodness, faithfulness, gentleness, and self-control."),
        "eph" to ("Strong in the Lord" to "Rooted in grace and equipped with God's armor of truth, peace, and faith."),
        "phil" to ("Rejoice Always" to "God's peace guards our hearts and minds when we bring every worry to Him."),
        "col" to ("Heart Set Above" to "Centered on Christ with gratitude, gentleness, and thankful songs."),
        "1thess" to ("Encouraging One Another" to "Pray continually, give thanks in all circumstances, and shine with hope."),
        "2thess" to ("Steady in Peace" to "Stand firm in the good news and never grow tired of doing what is right."),
        "1tim" to ("Setting an Example" to "Show God's love in speech, conduct, faith, and purity at every age."),
        "2tim" to ("Lamp for the Path" to "All Scripture is inspired by God and equips us for every good work."),
        "titus" to ("Doing Good Together" to "Live kindly, thoughtfully, and hopefully as God's family."),
        "phlm" to ("Welcoming as Family" to "Forgiveness and grace turn broken paths into joyful brotherhood."),
        "heb" to ("Running With Endurance" to "Keep your eyes fixed on Jesus, surrounded by a great cloud of faithful witnesses."),
        "jas" to ("Be Doers of the Word" to "Real faith listens well, speaks gently, and helps people in need."),
        "1pet" to ("A Living Hope" to "Cast all your anxiety on God, because He cares deeply for you."),
        "2pet" to ("Growing in Grace" to "Add goodness, knowledge, perseverance, and love as you know Jesus better."),
        "1john" to ("God Is Love" to "We love because He first loved us—walk in the light together."),
        "2john" to ("Walking in Truth" to "Live in truth and genuine love for one another."),
        "3john" to ("Joy in Hospitality" to "Support and welcome those who faithfully share the good news."),
        "jude" to ("Kept in God's Love" to "Build one another up in faith while trusting the One who keeps us safe."),
        "rev" to ("All Things Made New" to "A radiant horizon where God dwells with His people and wipes away every tear.")
    )

    private val pentateuchIds = setOf("gen", "exod", "lev", "num", "deut")
    private val wisdomIds = setOf("job", "ps", "prov", "eccl", "song")
    private val gospelIds = setOf("matt", "mark", "luke", "john")
    private val epistleAndRevIds = setOf(
        "acts", "rom", "1cor", "2cor", "gal", "eph", "phil", "col",
        "1thess", "2thess", "1tim", "2tim", "titus", "phlm",
        "heb", "jas", "1pet", "2pet", "1john", "2john", "3john", "jude", "rev"
    )

    private data class SceneTheme(
        @DrawableRes val drawable: Int,
        val label: String,
        val title: String,
        val caption: String,
        val keywords: List<String>
    )

    private val keywordThemes: List<SceneTheme> = listOf(
        SceneTheme(
            drawable = noahRainbowArt,
            label = "Covenant & Rescue",
            title = "Rainbow of Promise",
            caption = "God keeps His faithful promises through every rain and storm.",
            keywords = listOf(
                "rainbow", "ark", "noah", "flood", "rain", "dove", "covenant", "storm",
                "നോഹ", "പെട്ടകം", "മഴ", "പ്രാവ്", "മഴവില്ല്", "നിയമം", "പ്രളയം"
            )
        ),
        SceneTheme(
            drawable = shepherdHillsArt,
            label = "Care & Guidance",
            title = "Shepherd & Green Pastures",
            caption = "Our Good Shepherd leads us safely beside quiet waters and sunlit hills.",
            keywords = listOf(
                "shepherd", "sheep", "lamb", "flock", "pasture", "meadow", "grass", "rest", "green", "guide", "staff",
                "ഇടയൻ", "ആട്", "കുഞ്ഞാട്", "പച്ചപ്പുല്ല്", "ആട്ടിൻകൂട്ടം", "മേച്ചിൽ", "ആശ്വാസം"
            )
        ),
        SceneTheme(
            drawable = bethlehemStarArt,
            label = "Star & Night Watch",
            title = "Starlight Over Bethlehem",
            caption = "A gentle light shines brightly through the quiet night.",
            keywords = listOf(
                "star", "night", "moon", "bethlehem", "manger", "angel", "birth", "born", "dream", "midnight", "watch",
                "നക്ഷത്രം", "രാത്രി", "ചന്ദ്രൻ", "ബെത്‌ലഹേം", "ദൂതൻ", "ജനിച്ചു", "സ്വപ്നം"
            )
        ),
        SceneTheme(
            drawable = prayerLanternArt,
            label = "Word & Prayer",
            title = "Lamp for the Path",
            caption = "God's Word lights each step with wisdom, truth, and steady peace.",
            keywords = listOf(
                "lamp", "lantern", "scroll", "write", "wrote", "book", "law", "word", "wisdom", "truth", "teach",
                "command", "scripture", "pray", "prayer", "heart", "meditate", "understand", "knowledge",
                "വിളക്ക്", "വചനം", "പുസ്തകം", "ജ്ഞാനം", "സത്യം", "പ്രാർത്ഥന", "ഹൃദയം", "ഉപദേശം", "എഴുതി"
            )
        ),
        SceneTheme(
            drawable = galileeSunriseArt,
            label = "Waters & Dawn",
            title = "Morning on Galilee",
            caption = "Peace greets the shoreline with every new sunrise.",
            keywords = listOf(
                "boat", "ship", "fish", "fisher", "net", "galilee", "lake", "sea", "shore", "wave", "morning",
                "dawn", "sunrise", "sail", "calm", "bread", "water", "river", "stream",
                "പടക്", "വള്ളം", "മത്സ്യം", "വല", "കടൽ", "തടാകം", "നദി", "വെള്ളം", "രാവിലെ", "ഉദയം", "അപ്പം"
            )
        ),
        SceneTheme(
            drawable = creationArt,
            label = "Creation & Sky",
            title = "Wonder of Creation",
            caption = "Every tree, sky, river, and breath speaks of God's loving design.",
            keywords = listOf(
                "create", "created", "earth", "heaven", "light", "sun", "sky", "tree", "garden", "eden", "fruit",
                "bird", "animal", "flower", "field", "seed", "plant", "mountain", "hill", "good",
                "സൃഷ്ടി", "ഭൂമി", "ആകാശം", "വെളിച്ചം", "സൂര്യൻ", "മരം", "തോട്ടം", "ഫലം", "പർവ്വതം", "കുന്നു"
            )
        ),
        SceneTheme(
            drawable = psalmsWisdomArt,
            label = "Praise & Song",
            title = "Songs of Gratitude",
            caption = "Lift your voice in joyful thanksgiving and peaceful trust.",
            keywords = listOf(
                "sing", "song", "psalm", "praise", "harp", "music", "joy", "rejoice", "glad", "thanks", "bless", "mercy", "refuge",
                "പാട്ട്", "സ്തുതി", "സന്തോഷം", "സങ്കീർത്തനം", "നന്ദി", "കരുണ", "സങ്കേതം", "ആനന്ദം"
            )
        ),
        SceneTheme(
            drawable = gospelsArt,
            label = "Life of Jesus",
            title = "Grace & Compassion",
            caption = "Jesus welcomes every heart with gentleness, healing, and love.",
            keywords = listOf(
                "jesus", "christ", "heal", "child", "children", "disciple", "follow", "kingdom", "parable", "love",
                "forgive", "kind", "peace", "faith", "trust", "father", "grace",
                "യേശു", "ക്രിസ്തു", "ശിഷ്യൻ", "രാജ്യം", "സ്നേഹം", "സമാധാനം", "വിശ്വാസം", "പിതാവ്", "കൃപ", "കുഞ്ഞ്"
            )
        ),
        SceneTheme(
            drawable = epistlesArt,
            label = "Hope & Promise",
            title = "All Things Made New",
            caption = "Walk forward together in hope toward God's radiant new horizon.",
            keywords = listOf(
                "spirit", "church", "brother", "sister", "hope", "forever", "eternal", "glory", "crown", "throne",
                "new", "city", "jerusalem", "holy", "salvation", "life",
                "ആത്മാവ്", "സഭ", "പ്രത്യാശ", "നിത്യ", "മഹത്വം", "പുതിയ", "രക്ഷ", "ജീവൻ", "വിശുദ്ധ"
            )
        ),
        SceneTheme(
            drawable = historyProphetsArt,
            label = "Faithful Journey",
            title = "Courage on the Road",
            caption = "Step forward with courage—God goes with His people everywhere.",
            keywords = listOf(
                "king", "temple", "altar", "prophet", "journey", "road", "path", "city", "wall", "israel", "desert",
                "wilderness", "courage", "strong", "lord", "moses", "david", "solomon", "elijah",
                "രാജാവ്", "ആലയം", "പ്രവാചകൻ", "വഴി", "നഗരം", "മരുഭൂമി", "ധൈര്യം", "ദാവീദ്", "മോശെ"
            )
        )
    )

    fun illustrationFor(book: BibleBook, chapter: Int): BibleIllustration {
        val (drawable, section) = when {
            book.id == "gen" && chapter in 6..9 -> noahRainbowArt to "Genesis · Noah's Promise"
            book.id == "ps" && chapter == 23 -> shepherdHillsArt to "Psalm 23 · Good Shepherd"
            book.id == "luke" && chapter == 2 -> bethlehemStarArt to "Luke 2 · Birth of Jesus"
            book.id == "matt" && chapter == 2 -> bethlehemStarArt to "Matthew 2 · Star of Hope"
            book.id == "mark" && chapter == 4 -> galileeSunriseArt to "Mark 4 · Peace on Galilee"
            book.id == "john" && chapter == 21 -> galileeSunriseArt to "John 21 · Dawn on Galilee"
            book.id == "prov" || book.id == "2tim" -> prayerLanternArt to "Wisdom · Lamp for the Path"
            book.id in pentateuchIds -> creationArt to "Pentateuch · Creation & Promise"
            book.id in wisdomIds -> psalmsWisdomArt to "Psalms & Wisdom · Songs of Faith"
            book.id in gospelIds -> gospelsArt to "The Gospels · Life of Jesus"
            book.id in epistleAndRevIds -> epistlesArt to "Letters & Promise · Early Church"
            else -> historyProphetsArt to "History & Prophets · Faithful Journey"
        }
        val (defaultTitle, defaultCaption) = bookHighlights[book.id]
            ?: ("${book.name} · Story & Wisdom" to "Read and picture the people, places, and promises of God in ${book.name}.")

        val (title, caption) = when (book.id to chapter) {
            "gen" to 1 -> "In the Beginning" to "God creates the heavens, earth, light, seas, plants, creatures, and people—and calls it very good."
            "gen" to 6 -> "Noah's Covenant Promise" to "Through rain and calm skies, God keeps Noah's family safe and remembers His promise."
            "gen" to 9 -> "The Rainbow Promise" to "A radiant rainbow shines across the sky as God's lasting promise of care."
            "ps" to 23 -> "The Lord Is My Shepherd" to "He makes us lie down in green pastures and leads us beside quiet, peaceful waters."
            "ps" to 121 -> "Help From the Hills" to "I lift up my eyes to the hills—my help comes from the Lord, Maker of heaven and earth."
            "matt" to 5 -> "Blessings on the Hillside" to "Jesus teaches about mercy, peace, gentle hearts, and shining like a light for others."
            "luke" to 2 -> "A Peaceful Night in Bethlehem" to "Good news of great joy is announced for all people as Jesus is born."
            "john" to 1 -> "The True Light" to "In the beginning was the Word—and the light shines brightly in the darkness."
            "1cor" to 13 -> "The Way of Love" to "Love is patient, love is kind, and love never fails—our TNCF fellowship heart."
            "rev" to 21 -> "A New Horizon" to "God makes everything new and shines with lasting peace and joy."
            else -> defaultTitle to defaultCaption
        }

        return BibleIllustration(
            drawableRes = drawable,
            sectionLabel = section,
            sceneTitle = title,
            caption = caption
        )
    }

    /**
     * Returns a cohesive, context-matched storybook picture and short caption for **every verse**
     * across both English (BSB) and Malayalam (1910).
     */
    fun illustrationForVerse(
        book: BibleBook,
        chapter: Int,
        verseNumber: Int,
        verseText: String
    ): BibleIllustration {
        // Beloved signature verse overrides
        val signature = when (Triple(book.id, chapter, verseNumber)) {
            Triple("gen", 1, 1) -> BibleIllustration(
                drawableRes = creationArt,
                sectionLabel = "Genesis 1:1",
                sceneTitle = "In the Beginning",
                caption = "God creates the heavens and the earth with beauty and purpose."
            )
            Triple("gen", 1, 3) -> BibleIllustration(
                drawableRes = creationArt,
                sectionLabel = "Genesis 1:3",
                sceneTitle = "Let There Be Light",
                caption = "Warm radiant light fills the sky at God's spoken word."
            )
            Triple("gen", 9, 13) -> BibleIllustration(
                drawableRes = noahRainbowArt,
                sectionLabel = "Genesis 9:13",
                sceneTitle = "Rainbow in the Clouds",
                caption = "God places His rainbow as a timeless sign of His covenant love."
            )
            Triple("ps", 23, 1) -> BibleIllustration(
                drawableRes = shepherdHillsArt,
                sectionLabel = "Psalm 23:1",
                sceneTitle = "My Good Shepherd",
                caption = "The Lord watches over us with tender care every single day."
            )
            Triple("ps", 23, 2) -> BibleIllustration(
                drawableRes = shepherdHillsArt,
                sectionLabel = "Psalm 23:2",
                sceneTitle = "Beside Still Waters",
                caption = "Peaceful green pastures and quiet streams restore our hearts."
            )
            Triple("ps", 119, 105) -> BibleIllustration(
                drawableRes = prayerLanternArt,
                sectionLabel = "Psalm 119:105",
                sceneTitle = "A Lamp to My Feet",
                caption = "God's Word glows softly along every step of the journey."
            )
            Triple("luke", 2, 11) -> BibleIllustration(
                drawableRes = bethlehemStarArt,
                sectionLabel = "Luke 2:11",
                sceneTitle = "Good News in Bethlehem",
                caption = "The bright star shines over the peaceful town where Jesus is born."
            )
            Triple("john", 3, 16) -> BibleIllustration(
                drawableRes = bethlehemStarArt,
                sectionLabel = "John 3:16",
                sceneTitle = "God's Great Love",
                caption = "Heaven's light shines down in love and everlasting hope for everyone."
            )
            Triple("1cor", 13, 4) -> BibleIllustration(
                drawableRes = gospelsArt,
                sectionLabel = "1 Cor 13:4",
                sceneTitle = "Patient & Kind Love",
                caption = "True love shows patience, kindness, and grace in every home."
            )
            Triple("rev", 21, 5) -> BibleIllustration(
                drawableRes = epistlesArt,
                sectionLabel = "Rev 21:5",
                sceneTitle = "All Things Made New",
                caption = "A radiant sunrise promises joy and renewal forever."
            )
            else -> null
        }
        if (signature != null) return signature

        // Match English or Malayalam keywords inside the verse text
        val lower = verseText.lowercase()
        val matched = keywordThemes.firstOrNull { theme ->
            theme.keywords.any { kw -> lower.contains(kw) }
        }
        if (matched != null) {
            return BibleIllustration(
                drawableRes = matched.drawable,
                sectionLabel = matched.label,
                sceneTitle = matched.title,
                caption = matched.caption
            )
        }

        // Gentle deterministic rotation across curated scenes so neighboring verses look rich & varied
        val baseIndex = when {
            book.id == "gen" && chapter in 6..9 -> 4 // Noah
            book.id == "ps" -> 1 // Shepherd
            book.id == "prov" || book.id == "2tim" -> 2 // Lantern
            book.id in gospelIds -> 6 // Gospels
            book.id in epistleAndRevIds -> 9 // Epistles
            book.id in pentateuchIds -> 0 // Creation
            book.id in wisdomIds -> 7 // Psalms
            else -> 8 // History & Prophets
        }
        val pool = when {
            book.id in pentateuchIds -> listOf(creationArt, noahRainbowArt, shepherdHillsArt, prayerLanternArt, galileeSunriseArt)
            book.id in wisdomIds -> listOf(shepherdHillsArt, psalmsWisdomArt, prayerLanternArt, galileeSunriseArt, bethlehemStarArt)
            book.id in gospelIds -> listOf(gospelsArt, galileeSunriseArt, bethlehemStarArt, shepherdHillsArt, prayerLanternArt)
            book.id in epistleAndRevIds -> listOf(epistlesArt, prayerLanternArt, gospelsArt, bethlehemStarArt, galileeSunriseArt)
            else -> listOf(historyProphetsArt, prayerLanternArt, shepherdHillsArt, creationArt, epistlesArt)
        }
        val chosenRes = pool[(chapter * 3 + verseNumber + baseIndex) % pool.size]
        val themeInfo = keywordThemes.firstOrNull { it.drawable == chosenRes }
            ?: keywordThemes[baseIndex % keywordThemes.size]

        return BibleIllustration(
            drawableRes = chosenRes,
            sectionLabel = themeInfo.label,
            sceneTitle = themeInfo.title,
            caption = themeInfo.caption
        )
    }

    @DrawableRes
    fun thumbnailForBook(bookId: String): Int = when (bookId) {
        in pentateuchIds -> creationArt
        in wisdomIds -> shepherdHillsArt
        in gospelIds -> gospelsArt
        in epistleAndRevIds -> epistlesArt
        else -> historyProphetsArt
    }

    val totalCuratedScenes: Int get() = allScenesOrdered.size
}
