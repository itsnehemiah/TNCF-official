package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class DailyScripture(
    val id: String,
    val reference: String,
    val verseText: String,
    val reflection: String
)

data class WeeklyGathering(
    val id: String,
    val title: String,
    val dayTime: String,
    val location: String,
    val summary: String
)

data class CoreBelief(
    val id: String,
    val title: String,
    val scriptureRef: String,
    val summary: String
)

enum class PhotoCategory(val label: String) {
    ALL("All"),
    WORSHIP("Worship & Word"),
    VBS("VBS & Kids"),
    OUTREACH("Outreach"),
    FELLOWSHIP("Fellowship Trips")
}

data class FellowshipPhoto(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: PhotoCategory,
    @param:DrawableRes val drawableRes: Int
)

data class ChurchNotice(
    val id: String,
    val badge: String,
    val title: String,
    val dateLabel: String,
    val timeLabel: String,
    val venueTitle: String,
    val addressLine: String,
    val postcode: String,
    val blessingMessage: String,
    @param:DrawableRes val flyerRes: Int,
    val eventYear: Int,
    val eventMonthZeroBased: Int,
    val eventDayOfMonth: Int
)

object TncfContent {
    const val FULL_NAME = "The Nottingham Christian Fellowship"
    const val SHORT_NAME = "TNCF"
    const val MOTTO = "We preach Christ the Crucified"
    const val MOTTO_REFERENCE = "1 Corinthians 1:23"
    const val OFFICIAL_WEBSITE = "https://thenottinghamchristianfellowship.uk"
    const val OFFICIAL_DOMAIN = "thenottinghamchristianfellowship.uk"
    const val APP_SHARE_URL = "https://ais-pre-vww26i47okqmzbuwfhmfzy-397881049791.europe-west2.run.app"
    const val VENUE_NAME = "St. Patrick's Church Hall"
    const val CITY_ADDRESS = "Back Lane, Nuthall, Nottinghamshire, NG16 1BT"
    const val REGISTERED_ADDRESS = "14 Stanthorne Close, Nottingham, NG11 7DU"
    const val CHARITY_NUMBER = "1157395"
    const val PASTORAL_PHONE = "+44 7446 343678"
    const val CONTACT_EMAIL = "revthomast@gmail.com"

    val featuredNotice = ChurchNotice(
        id = "sunday_worship_2026_12_20",
        badge = "THIS SUNDAY",
        title = "Sunday Worship Service",
        dateLabel = "Sunday · 20/12/26",
        timeLabel = "10:00 AM – 1:00 PM",
        venueTitle = "The Nottingham Christian Fellowship",
        addressLine = "Kimberley, Nottinghamshire",
        postcode = "NG16 1BT",
        blessingMessage = "Oh come, let us worship and bow down; let us kneel before the Lord, our Maker!",
        flyerRes = R.drawable.notice_sunday_worship,
        eventYear = 2026,
        eventMonthZeroBased = 11, // December (Calendar.DECEMBER)
        eventDayOfMonth = 20
    )

    val featuredScriptures = listOf(
        DailyScripture(
            id = "1cor_1_23",
            reference = "1 Corinthians 1:23–24",
            verseText = "But we preach Christ crucified, unto the Jews a stumblingblock, and unto the Greeks foolishness; but unto them which are called, Christ the power of God, and the wisdom of God.",
            reflection = "At TNCF, everything we gather for—every song, prayer, and teaching—flows from the cross and resurrection of Jesus Christ."
        ),
        DailyScripture(
            id = "gal_2_20",
            reference = "Galatians 2:20",
            verseText = "I am crucified with Christ: nevertheless I live; yet not I, but Christ liveth in me: and the life which I now live in the flesh I live by the faith of the Son of God, who loved me, and gave himself for me.",
            reflection = "Christian life is shared life in Christ—walking together in Nottingham with humble gratitude for His grace."
        ),
        DailyScripture(
            id = "col_1_17",
            reference = "Colossians 1:17–18",
            verseText = "And he is before all things, and by him all things consist. And he is the head of the body, the church: who is the beginning, the firstborn from the dead.",
            reflection = "Christ is the centre and head of our church; we look to Him alone for wisdom, unity, and endurance."
        ),
        DailyScripture(
            id = "john_12_32",
            reference = "John 12:32",
            verseText = "And I, if I be lifted up from the earth, will draw all men unto me.",
            reflection = "When Christ the Crucified is lifted up in truth and love, people from every background in Nottingham find hope."
        )
    )

    val weeklyGatherings = listOf(
        WeeklyGathering(
            id = "sunday_school",
            title = "Sunday School",
            dayTime = "Sundays · 9:30 AM – 10:30 AM",
            location = VENUE_NAME,
            summary = "Bible teaching and foundational Christian instruction for children and young learners."
        ),
        WeeklyGathering(
            id = "sunday_worship",
            title = "Sunday Worship Service",
            dayTime = "Sundays · 10:00 AM – 1:00 PM",
            location = "St. Patrick's Church Hall, Nuthall",
            summary = "Spirit-led worship, prayer, Holy Communion, and preaching of Christ the Crucified."
        ),
        WeeklyGathering(
            id = "tuesday_bible_class",
            title = "Bible Class",
            dayTime = "Tuesdays · 6:00 PM",
            location = "Nottingham Area & Online",
            summary = "Mid-week Scripture study and shared prayer encouraging spiritual growth throughout the week."
        ),
        WeeklyGathering(
            id = "cottage_meeting",
            title = "Cottage Meeting",
            dayTime = "Wed 16/12/26 · 7:30 PM",
            location = "Abey brothers house · 8 Glensford Gardens, NG5 5BG",
            summary = "Fellowship prayer, worship, and encouragement in the Word at Abey brothers house. Please come and be blessed."
        ),
        WeeklyGathering(
            id = "prayer_outreach",
            title = "Youth, Prayer & Street Ministry",
            dayTime = "Regular Weekly Gatherings",
            location = "Nottinghamshire Community",
            summary = "Youth meetings, Ladies Chain Prayer, and local street evangelism sharing the gospel of Christ."
        )
    )

    val coreBeliefs = listOf(
        CoreBelief(
            id = "belief_cross",
            title = "Christ the Crucified & Risen Saviour",
            scriptureRef = "1 Corinthians 1:23 · 15:3–4",
            summary = "We proclaim Jesus Christ, truly God and truly man, who died on the cross for our sins according to the Scriptures, was buried, and rose triumphantly on the third day."
        ),
        CoreBelief(
            id = "belief_scripture",
            title = "The Authority of Holy Scripture",
            scriptureRef = "2 Timothy 3:16–17",
            summary = "The Bible is the inspired, trustworthy Word of God—our supreme authority for faith, teaching, and daily Christian living."
        ),
        CoreBelief(
            id = "belief_grace",
            title = "Salvation by Grace Through Faith",
            scriptureRef = "Ephesians 2:8–9",
            summary = "Forgiveness and eternal life are a free gift of God's grace received through repentance and faith in Jesus Christ alone."
        ),
        CoreBelief(
            id = "belief_church",
            title = "A Welcoming Church Family in Nottingham",
            scriptureRef = "John 13:34–35 · Hebrews 10:24–25",
            summary = "Serving the Christian community in Nottingham and across the UK with warm worship, prayer, and compassionate outreach."
        )
    )

    val fellowshipPhotos = listOf(
        FellowshipPhoto(
            id = "vbs_chosen_crew",
            title = "VBS 2026 — The Chosen Crew",
            subtitle = "Volunteer team gathered with the Welcome VBS 2026 Chosen Crew frame",
            category = PhotoCategory.VBS,
            drawableRes = R.drawable.photo_vbs_chosen_crew
        ),
        FellowshipPhoto(
            id = "vbs_kids_worship",
            title = "Children's Praise & Worship",
            subtitle = "Little ones clapping and singing joyfully during VBS worship",
            category = PhotoCategory.VBS,
            drawableRes = R.drawable.photo_vbs_kids_worship
        ),
        FellowshipPhoto(
            id = "vbs_kids_table",
            title = "VBS Bible Story & Crafts",
            subtitle = "Children learning Zacchaeus' story and doing activities with teachers",
            category = PhotoCategory.VBS,
            drawableRes = R.drawable.photo_vbs_kids_table
        ),
        FellowshipPhoto(
            id = "sunday_school_class",
            title = "Sunday School Classroom",
            subtitle = "Guided Bible study and activity workbooks with our Sunday School team",
            category = PhotoCategory.VBS,
            drawableRes = R.drawable.photo_sunday_school_class
        ),
        FellowshipPhoto(
            id = "vbs_volunteers",
            title = "VBS Volunteer Fellowship",
            subtitle = "Serving together with joy behind the scenes at church",
            category = PhotoCategory.VBS,
            drawableRes = R.drawable.photo_vbs_volunteers
        ),
        FellowshipPhoto(
            id = "sunday_preaching",
            title = "Sunday Word & Preaching",
            subtitle = "Proclaiming Christ the Crucified at the TNCF pulpit during Sunday worship",
            category = PhotoCategory.WORSHIP,
            drawableRes = R.drawable.photo_sunday_preaching
        ),
        FellowshipPhoto(
            id = "church_gathering_hall",
            title = "Church Hall Worship Gathering",
            subtitle = "Our Nottingham congregation united in worship and fellowship",
            category = PhotoCategory.WORSHIP,
            drawableRes = R.drawable.photo_church_gathering_hall
        ),
        FellowshipPhoto(
            id = "street_evangelism",
            title = "Nottingham Street Evangelism",
            subtitle = "Sharing Christ the Crucified in Nottingham town centre with our outreach team",
            category = PhotoCategory.OUTREACH,
            drawableRes = R.drawable.photo_street_evangelism
        ),
        FellowshipPhoto(
            id = "lake_group_trip",
            title = "Church Lake & Hills Outing",
            subtitle = "TNCF church family gathered together by the water and mountains",
            category = PhotoCategory.FELLOWSHIP,
            drawableRes = R.drawable.photo_lake_group_trip
        ),
        FellowshipPhoto(
            id = "fellowship_boat_trip",
            title = "Fellowship Boat Cruise",
            subtitle = "Laughter and joyful fellowship together on the lake cruise",
            category = PhotoCategory.FELLOWSHIP,
            drawableRes = R.drawable.photo_fellowship_boat_trip
        ),
        FellowshipPhoto(
            id = "fellowship_bridge",
            title = "Woodland Bridge Walk",
            subtitle = "Youth and church friends smiling along the forest footbridge",
            category = PhotoCategory.FELLOWSHIP,
            drawableRes = R.drawable.photo_fellowship_bridge
        ),
        FellowshipPhoto(
            id = "ladies_fellowship",
            title = "Ladies Fellowship Outing",
            subtitle = "Sisters in Christ sharing warm fellowship outdoors",
            category = PhotoCategory.FELLOWSHIP,
            drawableRes = R.drawable.photo_ladies_fellowship
        ),
        FellowshipPhoto(
            id = "church_outing",
            title = "Church Family Outdoor Gathering",
            subtitle = "Families, youth, and children enjoying fellowship together outdoors",
            category = PhotoCategory.FELLOWSHIP,
            drawableRes = R.drawable.photo_church_outing
        ),
        FellowshipPhoto(
            id = "fellowship_family",
            title = "Fellowship Family Portrait",
            subtitle = "Walking together in grace and unity outdoors",
            category = PhotoCategory.FELLOWSHIP,
            drawableRes = R.drawable.photo_fellowship_family
        ),
        FellowshipPhoto(
            id = "fellowship_picnic_smile",
            title = "Fellowship Picnic Moments",
            subtitle = "Sharing food, smiles, and warm hospitality during church picnic",
            category = PhotoCategory.FELLOWSHIP,
            drawableRes = R.drawable.photo_fellowship_picnic_smile
        )
    )
}
