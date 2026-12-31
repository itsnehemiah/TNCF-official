package com.example.data

enum class Testament(val label: String) {
    ALL("All"),
    OLD("Old Testament"),
    NEW("New Testament")
}

enum class BibleTranslation(
    val shortLabel: String,
    val fullLabel: String,
    val badge: String,
    val copyrightNotice: String
) {
    BSB(
        shortLabel = "English (BSB)",
        fullLabel = "Berean Standard Bible (BSB)",
        badge = "BSB",
        copyrightNotice = "Berean Standard Bible (BSB) · Public Domain (CC0). Complete 66-book Bible included offline."
    ),
    MAL1910(
        shortLabel = "മലയാളം (1910)",
        fullLabel = "സത്യവേദപുസ്തകം 1910 (Malayalam)",
        badge = "ML 1910",
        copyrightNotice = "Sathyavedapusthakam (1910 Malayalam Bible) · Public Domain (no copyright). Complete 66-book Bible included offline."
    );

    companion object {
        fun fromName(raw: String?): BibleTranslation =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: BSB
    }
}

data class BibleBook(
    val id: String,
    val name: String,
    val malayalamName: String,
    val chapters: Int,
    val testament: Testament
) {
    val queryName: String
        get() = name.replace(" ", "+")

    fun displayName(translation: BibleTranslation): String =
        if (translation == BibleTranslation.MAL1910) malayalamName else name
}

object NivBibleCatalog {
    val books: List<BibleBook> = listOf(
        // Old Testament (39 books)
        BibleBook("gen", "Genesis", "ഉല്പത്തി", 50, Testament.OLD),
        BibleBook("exod", "Exodus", "പുറപ്പാട്", 40, Testament.OLD),
        BibleBook("lev", "Leviticus", "ലേവ്യപുസ്തകം", 27, Testament.OLD),
        BibleBook("num", "Numbers", "സംഖ്യാപുസ്തകം", 36, Testament.OLD),
        BibleBook("deut", "Deuteronomy", "ആവർത്തനം", 34, Testament.OLD),
        BibleBook("josh", "Joshua", "യോശുവ", 24, Testament.OLD),
        BibleBook("judg", "Judges", "ന്യായാധിപന്മാർ", 21, Testament.OLD),
        BibleBook("ruth", "Ruth", "രൂത്ത്", 4, Testament.OLD),
        BibleBook("1sam", "1 Samuel", "1 ശമൂവേൽ", 31, Testament.OLD),
        BibleBook("2sam", "2 Samuel", "2 ശമൂവേൽ", 24, Testament.OLD),
        BibleBook("1kgs", "1 Kings", "1 രാജാക്കന്മാർ", 22, Testament.OLD),
        BibleBook("2kgs", "2 Kings", "2 രാജാക്കന്മാർ", 25, Testament.OLD),
        BibleBook("1chr", "1 Chronicles", "1 ദിനവൃത്താന്തം", 29, Testament.OLD),
        BibleBook("2chr", "2 Chronicles", "2 ദിനവൃത്താന്തം", 36, Testament.OLD),
        BibleBook("ezra", "Ezra", "എസ്രാ", 10, Testament.OLD),
        BibleBook("neh", "Nehemiah", "നെഹെമ്യാവു", 13, Testament.OLD),
        BibleBook("esth", "Esther", "എസ്ഥേർ", 10, Testament.OLD),
        BibleBook("job", "Job", "ഇയ്യോബ്", 42, Testament.OLD),
        BibleBook("ps", "Psalms", "സങ്കീർത്തനങ്ങൾ", 150, Testament.OLD),
        BibleBook("prov", "Proverbs", "സദൃശവാക്യങ്ങൾ", 31, Testament.OLD),
        BibleBook("eccl", "Ecclesiastes", "സഭാപ്രസംഗി", 12, Testament.OLD),
        BibleBook("song", "Song of Solomon", "ഉത്തമഗീതം", 8, Testament.OLD),
        BibleBook("isa", "Isaiah", "യെശയ്യാവു", 66, Testament.OLD),
        BibleBook("jer", "Jeremiah", "യിരെമ്യാവു", 52, Testament.OLD),
        BibleBook("lam", "Lamentations", "വിലാപങ്ങൾ", 5, Testament.OLD),
        BibleBook("ezek", "Ezekiel", "യെഹെസ്കേൽ", 48, Testament.OLD),
        BibleBook("dan", "Daniel", "ദാനീയേൽ", 12, Testament.OLD),
        BibleBook("hos", "Hosea", "ഹോശേയ", 14, Testament.OLD),
        BibleBook("joel", "Joel", "യോവേൽ", 3, Testament.OLD),
        BibleBook("amos", "Amos", "ആമോസ്", 9, Testament.OLD),
        BibleBook("obad", "Obadiah", "ഓബദ്യാവു", 1, Testament.OLD),
        BibleBook("jonah", "Jonah", "യോനാ", 4, Testament.OLD),
        BibleBook("mic", "Micah", "മീഖാ", 7, Testament.OLD),
        BibleBook("nah", "Nahum", "നാഹൂം", 3, Testament.OLD),
        BibleBook("hab", "Habakkuk", "ഹബക്കൂക്", 3, Testament.OLD),
        BibleBook("zeph", "Zephaniah", "സെഫന്യാവു", 3, Testament.OLD),
        BibleBook("hag", "Haggai", "ഹഗ്ഗായി", 2, Testament.OLD),
        BibleBook("zech", "Zechariah", "സെഖര്യാവു", 14, Testament.OLD),
        BibleBook("mal", "Malachi", "മലാഖി", 4, Testament.OLD),
        // New Testament (27 books)
        BibleBook("matt", "Matthew", "മത്തായി", 28, Testament.NEW),
        BibleBook("mark", "Mark", "മർക്കൊസ്", 16, Testament.NEW),
        BibleBook("luke", "Luke", "ലൂക്കൊസ്", 24, Testament.NEW),
        BibleBook("john", "John", "യോഹന്നാൻ", 21, Testament.NEW),
        BibleBook("acts", "Acts", "അപ്പൊസ്തലന്മാരുടെ പ്രവൃത്തികൾ", 28, Testament.NEW),
        BibleBook("rom", "Romans", "റോമർ", 16, Testament.NEW),
        BibleBook("1cor", "1 Corinthians", "1 കൊരിന്ത്യർ", 16, Testament.NEW),
        BibleBook("2cor", "2 Corinthians", "2 കൊരിന്ത്യർ", 13, Testament.NEW),
        BibleBook("gal", "Galatians", "ഗലാത്യർ", 6, Testament.NEW),
        BibleBook("eph", "Ephesians", "എഫെസ്യർ", 6, Testament.NEW),
        BibleBook("phil", "Philippians", "ഫിലിപ്പിയർ", 4, Testament.NEW),
        BibleBook("col", "Colossians", "കൊലൊസ്സ്യർ", 4, Testament.NEW),
        BibleBook("1thess", "1 Thessalonians", "1 തെസ്സലൊനീക്യർ", 5, Testament.NEW),
        BibleBook("2thess", "2 Thessalonians", "2 തെസ്സലൊനീക്യർ", 3, Testament.NEW),
        BibleBook("1tim", "1 Timothy", "1 തിമൊഥെയൊസ്", 6, Testament.NEW),
        BibleBook("2tim", "2 Timothy", "2 തിമൊഥെയൊസ്", 4, Testament.NEW),
        BibleBook("titus", "Titus", "തീത്തൊസ്", 3, Testament.NEW),
        BibleBook("phlm", "Philemon", "ഫിലേമോൻ", 1, Testament.NEW),
        BibleBook("heb", "Hebrews", "എബ്രായർ", 13, Testament.NEW),
        BibleBook("jas", "James", "യാക്കോബ്", 5, Testament.NEW),
        BibleBook("1pet", "1 Peter", "1 പത്രൊസ്", 5, Testament.NEW),
        BibleBook("2pet", "2 Peter", "2 പത്രൊസ്", 3, Testament.NEW),
        BibleBook("1john", "1 John", "1 യോഹന്നാൻ", 5, Testament.NEW),
        BibleBook("2john", "2 John", "2 യോഹന്നാൻ", 1, Testament.NEW),
        BibleBook("3john", "3 John", "3 യോഹന്നാൻ", 1, Testament.NEW),
        BibleBook("jude", "Jude", "യൂദാ", 1, Testament.NEW),
        BibleBook("rev", "Revelation", "വെളിപ്പാടു", 22, Testament.NEW)
    )

    val defaultBook: BibleBook = books.first { it.id == "1cor" }

    fun findBookById(id: String): BibleBook =
        books.find { it.id == id } ?: defaultBook
}
