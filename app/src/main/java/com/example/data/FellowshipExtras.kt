package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class SermonNote(
    val id: String,
    val title: String,
    val scriptureRef: String = "",
    val category: String = "Sunday Service",
    val body: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("scriptureRef", scriptureRef)
        put("category", category)
        put("body", body)
        put("updatedAtMillis", updatedAtMillis)
    }

    companion object {
        val CATEGORIES = listOf("Sunday Service", "Bible Class", "Personal Study", "Youth")

        fun fromJson(obj: JSONObject): SermonNote? {
            val id = obj.optString("id").trim()
            val title = obj.optString("title").trim()
            if (id.isEmpty() || title.isEmpty()) return null
            return SermonNote(
                id = id,
                title = title.take(80),
                scriptureRef = obj.optString("scriptureRef", "").trim().take(48),
                category = obj.optString("category", CATEGORIES.first()).ifBlank { CATEGORIES.first() },
                body = obj.optString("body", "").take(2000),
                updatedAtMillis = obj.optLong("updatedAtMillis", 0L)
            )
        }
    }
}

fun encodeSermonNotes(notes: List<SermonNote>): String {
    val arr = JSONArray()
    notes.forEach { arr.put(it.toJson()) }
    return arr.toString()
}

fun decodeSermonNotes(raw: String): List<SermonNote> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(raw)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                SermonNote.fromJson(obj)?.let { add(it) }
            }
        }
    }.getOrElse { emptyList() }
}

data class DevotionalEntry(
    val id: String,
    val topic: String,
    val reference: String,
    val verseText: String,
    val reflection: String,
    val bookId: String,
    val chapter: Int,
    val prayerLine: String
)

object DevotionalCatalog {
    val topics = listOf("All", "Peace", "Courage", "Joy", "Wisdom", "Grace", "Gratitude")

    val entries: List<DevotionalEntry> = listOf(
        DevotionalEntry(
            id = "peace_1",
            topic = "Peace",
            reference = "Philippians 4:6–7",
            verseText = "Be anxious for nothing, but in everything, by prayer and petition, with thanksgiving, present your requests to God. And the peace of God will guard your hearts and your minds in Christ Jesus.",
            reflection = "When worry builds up today, trade each anxious thought for a short prayer of trust.",
            bookId = "phil",
            chapter = 4,
            prayerLine = "Lord Jesus, guard my heart and mind with Your peace today."
        ),
        DevotionalEntry(
            id = "peace_2",
            topic = "Peace",
            reference = "Psalm 23:1–3",
            verseText = "The LORD is my shepherd; I shall not want. He makes me lie down in green pastures; He leads me beside quiet waters. He restores my soul.",
            reflection = "Our Shepherd does not drive us in fear — He leads us gently into rest and renewal.",
            bookId = "ps",
            chapter = 23,
            prayerLine = "Shepherd of my soul, lead me beside quiet waters today."
        ),
        DevotionalEntry(
            id = "courage_1",
            topic = "Courage",
            reference = "Joshua 1:9",
            verseText = "Have I not commanded you to be strong and courageous? Do not be afraid; do not be discouraged, for the LORD your God is with you wherever you go.",
            reflection = "Courage is not the absence of fear; it is stepping forward knowing God walks beside you.",
            bookId = "josh",
            chapter = 1,
            prayerLine = "Father, fill me with steady courage wherever You send me."
        ),
        DevotionalEntry(
            id = "courage_2",
            topic = "Courage",
            reference = "Isaiah 41:10",
            verseText = "Do not fear, for I am with you; do not be afraid, for I am your God. I will strengthen you; I will surely help you; I will uphold you with My righteous right hand.",
            reflection = "Whatever feels heavy this week, God's strength holds you up far better than your own.",
            bookId = "isa",
            chapter = 41,
            prayerLine = "Lord, uphold me with Your strong and faithful hand today."
        ),
        DevotionalEntry(
            id = "joy_1",
            topic = "Joy",
            reference = "Nehemiah 8:10",
            verseText = "Do not grieve, for the joy of the LORD is your strength.",
            reflection = "Joy rooted in Christ stays firm even on cloudy days because His love never changes.",
            bookId = "neh",
            chapter = 8,
            prayerLine = "Lord, renew my strength with Your steady joy."
        ),
        DevotionalEntry(
            id = "joy_2",
            topic = "Joy",
            reference = "Psalm 118:24",
            verseText = "This is the day that the LORD has made; we will rejoice and be glad in it.",
            reflection = "Every morning is a fresh gift from God — look for one small reason to rejoice right now.",
            bookId = "ps",
            chapter = 118,
            prayerLine = "Thank You, Lord, for the gift of this new day."
        ),
        DevotionalEntry(
            id = "wisdom_1",
            topic = "Wisdom",
            reference = "James 1:5",
            verseText = "Now if any of you lacks wisdom, he should ask God, who gives generously to all without finding fault, and it will be given to him.",
            reflection = "Before making a big choice, pause and ask — God delights in guiding His children.",
            bookId = "jas",
            chapter = 1,
            prayerLine = "God of wisdom, guide my decisions with clarity and kindness."
        ),
        DevotionalEntry(
            id = "wisdom_2",
            topic = "Wisdom",
            reference = "Proverbs 3:5–6",
            verseText = "Trust in the LORD with all your heart, and lean not on your own understanding; in all your ways acknowledge Him, and He will make your paths straight.",
            reflection = "Release the need to figure everything out alone and trust Him with the very next step.",
            bookId = "prov",
            chapter = 3,
            prayerLine = "Lord, I trust You with my heart and my path ahead."
        ),
        DevotionalEntry(
            id = "grace_1",
            topic = "Grace",
            reference = "2 Corinthians 12:9",
            verseText = "But He said to me, \"My grace is sufficient for you, for My power is perfected in weakness.\"",
            reflection = "Where we feel weak or tired, Christ's grace shows itself strongest and most faithful.",
            bookId = "2cor",
            chapter = 12,
            prayerLine = "Jesus, thank You that Your grace is enough for me today."
        ),
        DevotionalEntry(
            id = "grace_2",
            topic = "Grace",
            reference = "Ephesians 2:8",
            verseText = "For it is by grace you have been saved through faith, and this not from yourselves; it is the gift of God.",
            reflection = "Salvation is never earned by trying harder — it is received humbly as Christ's free gift.",
            bookId = "eph",
            chapter = 2,
            prayerLine = "Father, I receive Your grace with a grateful heart."
        ),
        DevotionalEntry(
            id = "gratitude_1",
            topic = "Gratitude",
            reference = "1 Thessalonians 5:16–18",
            verseText = "Rejoice at all times. Pray without ceasing. Give thanks in every circumstance, for this is God's will for you in Christ Jesus.",
            reflection = "Gratitude shifts our eyes from what is missing to the faithfulness already around us.",
            bookId = "1thess",
            chapter = 5,
            prayerLine = "Thank You, Lord, for Your goodness in every season."
        ),
        DevotionalEntry(
            id = "gratitude_2",
            topic = "Gratitude",
            reference = "Psalm 103:1–2",
            verseText = "Bless the LORD, O my soul, and all that is within me, bless His holy name. Bless the LORD, O my soul, and do not forget all His kind deeds.",
            reflection = "Take a moment today to name three kind things God has done for you or your family.",
            bookId = "ps",
            chapter = 103,
            prayerLine = "Bless the Lord, O my soul — help me remember Your faithfulness."
        )
    )
}

data class ReadingPlanDay(
    val id: String,
    val dayNumber: Int,
    val label: String,
    val bookId: String,
    val chapter: Int
)

data class ReadingPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val days: List<ReadingPlanDay>
)

object ReadingPlanCatalog {
    val plans: List<ReadingPlan> = listOf(
        ReadingPlan(
            id = "psalms_peace",
            title = "Psalms of Peace",
            subtitle = "7 gentle days resting in God's care",
            badge = "7 DAYS",
            days = listOf(
                ReadingPlanDay("pp_1", 1, "Psalm 1 · Rooted Life", "ps", 1),
                ReadingPlanDay("pp_2", 2, "Psalm 23 · The Good Shepherd", "ps", 23),
                ReadingPlanDay("pp_3", 3, "Psalm 27 · Fearless Confidence", "ps", 27),
                ReadingPlanDay("pp_4", 4, "Psalm 46 · God Our Refuge", "ps", 46),
                ReadingPlanDay("pp_5", 5, "Psalm 91 · Safe in His Shadow", "ps", 91),
                ReadingPlanDay("pp_6", 6, "Psalm 103 · Unending Mercy", "ps", 103),
                ReadingPlanDay("pp_7", 7, "Psalm 121 · Our Helper", "ps", 121)
            )
        ),
        ReadingPlan(
            id = "gospel_john",
            title = "Meet Jesus in John",
            subtitle = "7 chapters revealing the Light of the World",
            badge = "7 DAYS",
            days = listOf(
                ReadingPlanDay("gj_1", 1, "John 1 · The Word Made Flesh", "john", 1),
                ReadingPlanDay("gj_2", 2, "John 3 · Born Again & God's Love", "john", 3),
                ReadingPlanDay("gj_3", 3, "John 4 · Living Water", "john", 4),
                ReadingPlanDay("gj_4", 4, "John 10 · The Good Shepherd", "john", 10),
                ReadingPlanDay("gj_5", 5, "John 14 · The Way, Truth & Life", "john", 14),
                ReadingPlanDay("gj_6", 6, "John 15 · The True Vine", "john", 15),
                ReadingPlanDay("gj_7", 7, "John 20 · He Is Risen", "john", 20)
            )
        ),
        ReadingPlan(
            id = "proverbs_wisdom",
            title = "Daily Wisdom",
            subtitle = "5 practical chapters from Proverbs",
            badge = "5 DAYS",
            days = listOf(
                ReadingPlanDay("pw_1", 1, "Proverbs 1 · Listening Heart", "prov", 1),
                ReadingPlanDay("pw_2", 2, "Proverbs 3 · Trusting God", "prov", 3),
                ReadingPlanDay("pw_3", 3, "Proverbs 4 · Guard Your Heart", "prov", 4),
                ReadingPlanDay("pw_4", 4, "Proverbs 15 · Gentle Words", "prov", 15),
                ReadingPlanDay("pw_5", 5, "Proverbs 16 · Wise Plans", "prov", 16)
            )
        ),
        ReadingPlan(
            id = "cross_grace",
            title = "Christ & Grace",
            subtitle = "5 core chapters centered on the cross",
            badge = "5 DAYS",
            days = listOf(
                ReadingPlanDay("cg_1", 1, "1 Corinthians 1 · Christ Crucified", "1cor", 1),
                ReadingPlanDay("cg_2", 2, "1 Corinthians 13 · Way of Love", "1cor", 13),
                ReadingPlanDay("cg_3", 3, "Romans 8 · Life in the Spirit", "rom", 8),
                ReadingPlanDay("cg_4", 4, "Ephesians 2 · Saved by Grace", "eph", 2),
                ReadingPlanDay("cg_5", 5, "Philippians 2 · Humble Servant", "phil", 2)
            )
        )
    )
}
