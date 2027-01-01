package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.net.Uri
import com.example.firebase.compressUriToSharedJpeg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.tncfDataStore: DataStore<Preferences> by preferencesDataStore(name = "tncf_preferences")

enum class ThemeMode(val label: String) {
    LIGHT("White"),
    DARK("Dark"),
    SYSTEM("System")
}

enum class PhotoStorageMode(val label: String) {
    LOCAL("Local (No Account)"),
    GOOGLE("Google Shared")
}

enum class StartupIntroStyle(val label: String) {
    CLASSIC_RED("Red Animation"),
    CUSTOM_VIDEO("Intro Video");

    companion object {
        fun fromName(raw: String?): StartupIntroStyle =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_RED
    }
}

data class PrayerRequestItem(
    val id: String,
    val authorName: String,
    val message: String,
    val dateLabel: String,
    val isAnswered: Boolean = false,
    val prayingCount: Int = 0
)

data class LocalGalleryPhoto(
    val id: String,
    val fileName: String,
    val title: String,
    val caption: String,
    val category: PhotoCategory,
    val addedAtMillis: Long
)

data class TncfUserPreferences(
    val username: String = "",
    val hasSeenUsernamePrompt: Boolean = false,
    val largeReadingText: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val lastBibleBookId: String = "1cor",
    val lastBibleChapter: Int = 1,
    val bookmarkedBibleChapters: Set<String> = emptySet(),
    val favoriteSongIds: Set<Int> = emptySet(),
    val songScriptMode: SongScriptMode = SongScriptMode.BOTH,
    val prayerRequests: List<PrayerRequestItem> = emptyList(),
    val customThemePalette: CustomThemePalette? = null,
    val itsAiEnabled: Boolean = false,
    val themesEnabled: Boolean = false,
    val localPhotos: List<LocalGalleryPhoto> = emptyList(),
    val photoStorageMode: PhotoStorageMode = PhotoStorageMode.LOCAL,
    val picturesBibleEnabled: Boolean = false,
    val bibleTranslation: BibleTranslation = BibleTranslation.BSB,
    val challengeStreakCount: Int = 0,
    val challengeLastStreakDay: String = "",
    val challengeBestScore: Int = 0,
    val challengeMemorySolved: Int = 0,
    val developerOptionsEnabled: Boolean = false,
    val devCustomGreeting: String = "",
    val devBannerText: String = "",
    val devShareUrlOverride: String = "",
    val devShowDebugBadge: Boolean = false,
    val devFeatureFlags: Set<String> = emptySet(),
    val devStartupId: String = "",
    val devShowStartupIdOnSplash: Boolean = false,
    val devStartupIntroStyle: StartupIntroStyle = StartupIntroStyle.CLASSIC_RED,
    val devStartupSoundEnabled: Boolean = true,
    val themeConfig: AdvancedThemeConfig = AdvancedThemeConfig(),
    val savedCustomPalettes: List<CustomThemePalette> = emptyList(),
    val devModLoader: ModLoaderProfile = ModLoaderProfile.FABRIC,
    val devModOverrides: Set<String> = emptySet(),
    val devCustomMods: List<CustomMod> = emptyList(),
    val dreamsUiConfig: DreamsUiConfig = DreamsUiConfig(),
    val sermonNotes: List<SermonNote> = emptyList(),
    val completedReadingDays: Set<String> = emptySet(),
    val prayerTimerSessions: Int = 0
)

class TncfPreferencesRepository(private val context: Context) {

    private val syncBiblePrefs by lazy {
        context.applicationContext.getSharedPreferences("tncf_bible_position_prefs", Context.MODE_PRIVATE)
    }

    private object Keys {
        val USERNAME = stringPreferencesKey("user_display_name")
        val HAS_SEEN_USERNAME_PROMPT = booleanPreferencesKey("has_seen_username_prompt")
        val HAS_COMPLETED_ANDROID_SETUP = booleanPreferencesKey("has_completed_android_setup_v1")
        val HAS_SEEN_WEBSITE_SHUTDOWN_NOTICE = booleanPreferencesKey("has_seen_website_shutdown_notice_v1")
        val LARGE_READING_TEXT = booleanPreferencesKey("large_reading_text")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_BIBLE_BOOK_ID = stringPreferencesKey("last_bible_book_id")
        val LAST_BIBLE_CHAPTER = intPreferencesKey("last_bible_chapter")
        val BOOKMARKED_BIBLE_CHAPTERS = stringSetPreferencesKey("bookmarked_bible_chapters")
        val FAVORITE_SONG_IDS = stringSetPreferencesKey("favorite_song_ids")
        val SONG_SCRIPT_MODE = stringPreferencesKey("song_script_mode")
        val PRAYER_REQUESTS_JSON = stringPreferencesKey("in_app_prayer_requests_json")
        val CUSTOM_THEME_JSON = stringPreferencesKey("its_ai_custom_theme_json")
        val ITS_AI_ENABLED = booleanPreferencesKey("its_ai_enabled")
        val THEMES_ENABLED = booleanPreferencesKey("themes_enabled")
        val LOCAL_PHOTOS_JSON = stringPreferencesKey("local_gallery_photos_json")
        val PHOTO_STORAGE_MODE = stringPreferencesKey("photo_storage_mode")
        val PICTURES_BIBLE_ENABLED = booleanPreferencesKey("pictures_bible_enabled")
        val BIBLE_TRANSLATION = stringPreferencesKey("bible_translation")
        val CHALLENGE_STREAK_COUNT = intPreferencesKey("bible_challenge_streak_count")
        val CHALLENGE_LAST_STREAK_DAY = stringPreferencesKey("bible_challenge_last_streak_day")
        val CHALLENGE_BEST_SCORE = intPreferencesKey("bible_challenge_best_score")
        val CHALLENGE_MEMORY_SOLVED = intPreferencesKey("bible_challenge_memory_solved")
        val DEV_OPTIONS_ENABLED = booleanPreferencesKey("dev_options_enabled")
        val DEV_CUSTOM_GREETING = stringPreferencesKey("dev_custom_greeting")
        val DEV_BANNER_TEXT = stringPreferencesKey("dev_banner_text")
        val DEV_SHARE_URL_OVERRIDE = stringPreferencesKey("dev_share_url_override")
        val DEV_SHOW_DEBUG_BADGE = booleanPreferencesKey("dev_show_debug_badge")
        val DEV_FEATURE_FLAGS = stringSetPreferencesKey("dev_feature_flags_v1")
        val DEV_STARTUP_ID = stringPreferencesKey("dev_startup_id")
        val DEV_SHOW_STARTUP_ID_ON_SPLASH = booleanPreferencesKey("dev_show_startup_id_on_splash")
        val DEV_STARTUP_INTRO_STYLE = stringPreferencesKey("dev_startup_intro_style")
        val DEV_STARTUP_SOUND_ENABLED = booleanPreferencesKey("dev_startup_sound_enabled")
        val THEME_CONFIG_JSON = stringPreferencesKey("advanced_theme_config_json")
        val SAVED_CUSTOM_PALETTES_JSON = stringPreferencesKey("saved_custom_palettes_json")
        val DEV_MOD_LOADER = stringPreferencesKey("dev_mod_loader_v1")
        val DEV_MOD_OVERRIDES = stringSetPreferencesKey("dev_mod_overrides_v1")
        val DEV_CUSTOM_MODS_JSON = stringPreferencesKey("dev_custom_mods_json_v1")
        val DREAMS_UI_CONFIG_JSON = stringPreferencesKey("dreams_ui_config_json_v1")
        val SERMON_NOTES_JSON = stringPreferencesKey("sermon_notes_json_v1")
        val COMPLETED_READING_DAYS = stringSetPreferencesKey("completed_reading_days_v1")
        val PRAYER_TIMER_SESSIONS = intPreferencesKey("prayer_timer_sessions_v1")
    }

    fun getLastBiblePositionSync(): Pair<String, Int> {
        val bookId = syncBiblePrefs.getString("last_bible_book_id", null) ?: "1cor"
        val chapter = syncBiblePrefs.getInt("last_bible_chapter", 1).coerceAtLeast(1)
        return bookId to chapter
    }

    fun getSavedUsernameSync(): String =
        syncBiblePrefs.getString("user_display_name", null).orEmpty()

    fun hasCompletedUsernamePromptSync(): Boolean {
        val savedName = getSavedUsernameSync()
        return savedName.isNotBlank() || syncBiblePrefs.getBoolean("has_seen_username_prompt", false)
    }

    fun hasCompletedAndroidSetupSync(): Boolean =
        syncBiblePrefs.getBoolean("has_completed_android_setup_v1", false)

    fun getStartupIntroStyleSync(): StartupIntroStyle =
        StartupIntroStyle.fromName(syncBiblePrefs.getString("dev_startup_intro_style", null))

    fun hasSeenWebsiteShutdownNoticeSync(): Boolean =
        syncBiblePrefs.getBoolean("has_seen_website_shutdown_notice_v1", false)

    val preferencesFlow: Flow<TncfUserPreferences> = context.tncfDataStore.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name
        val themeMode = ThemeMode.entries.find { it.name == modeName } ?: ThemeMode.LIGHT
        val scriptModeName = prefs[Keys.SONG_SCRIPT_MODE] ?: SongScriptMode.BOTH.name
        val scriptMode = SongScriptMode.entries.find { it.name == scriptModeName } ?: SongScriptMode.BOTH
        val favIds = (prefs[Keys.FAVORITE_SONG_IDS] ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()
        val bookmarkedChapters = prefs[Keys.BOOKMARKED_BIBLE_CHAPTERS] ?: emptySet()
        val syncPos = getLastBiblePositionSync()
        val syncUsername = getSavedUsernameSync()
        val prayerRequests = parsePrayerRequests(prefs[Keys.PRAYER_REQUESTS_JSON].orEmpty())
        val username = prefs[Keys.USERNAME] ?: syncUsername
        val seenPrompt = prefs[Keys.HAS_SEEN_USERNAME_PROMPT] ?: hasCompletedUsernamePromptSync()
        val customTheme = CustomThemePalette.fromJson(prefs[Keys.CUSTOM_THEME_JSON].orEmpty())

        val photoModeName = prefs[Keys.PHOTO_STORAGE_MODE] ?: PhotoStorageMode.LOCAL.name
        val photoStorageMode = PhotoStorageMode.entries.find { it.name == photoModeName } ?: PhotoStorageMode.LOCAL

        TncfUserPreferences(
            username = username,
            hasSeenUsernamePrompt = seenPrompt,
            largeReadingText = prefs[Keys.LARGE_READING_TEXT] ?: false,
            themeMode = themeMode,
            lastBibleBookId = prefs[Keys.LAST_BIBLE_BOOK_ID] ?: syncPos.first,
            lastBibleChapter = prefs[Keys.LAST_BIBLE_CHAPTER] ?: syncPos.second,
            bookmarkedBibleChapters = bookmarkedChapters,
            favoriteSongIds = favIds,
            songScriptMode = scriptMode,
            prayerRequests = prayerRequests,
            customThemePalette = customTheme,
            itsAiEnabled = prefs[Keys.ITS_AI_ENABLED] ?: false,
            themesEnabled = prefs[Keys.THEMES_ENABLED] ?: false,
            localPhotos = parseLocalPhotos(prefs[Keys.LOCAL_PHOTOS_JSON].orEmpty()),
            photoStorageMode = photoStorageMode,
            picturesBibleEnabled = prefs[Keys.PICTURES_BIBLE_ENABLED] ?: false,
            bibleTranslation = BibleTranslation.fromName(prefs[Keys.BIBLE_TRANSLATION]),
            challengeStreakCount = prefs[Keys.CHALLENGE_STREAK_COUNT] ?: 0,
            challengeLastStreakDay = prefs[Keys.CHALLENGE_LAST_STREAK_DAY] ?: "",
            challengeBestScore = prefs[Keys.CHALLENGE_BEST_SCORE] ?: 0,
            challengeMemorySolved = prefs[Keys.CHALLENGE_MEMORY_SOLVED] ?: 0,
            developerOptionsEnabled = prefs[Keys.DEV_OPTIONS_ENABLED] ?: false,
            devCustomGreeting = prefs[Keys.DEV_CUSTOM_GREETING] ?: "",
            devBannerText = prefs[Keys.DEV_BANNER_TEXT] ?: "",
            devShareUrlOverride = prefs[Keys.DEV_SHARE_URL_OVERRIDE] ?: "",
            devShowDebugBadge = prefs[Keys.DEV_SHOW_DEBUG_BADGE] ?: false,
            devFeatureFlags = prefs[Keys.DEV_FEATURE_FLAGS] ?: emptySet(),
            devStartupId = prefs[Keys.DEV_STARTUP_ID] ?: "",
            devShowStartupIdOnSplash = prefs[Keys.DEV_SHOW_STARTUP_ID_ON_SPLASH] ?: false,
            devStartupIntroStyle = StartupIntroStyle.fromName(prefs[Keys.DEV_STARTUP_INTRO_STYLE]),
            devStartupSoundEnabled = prefs[Keys.DEV_STARTUP_SOUND_ENABLED] ?: true,
            themeConfig = AdvancedThemeConfig.fromJson(prefs[Keys.THEME_CONFIG_JSON].orEmpty()),
            savedCustomPalettes = decodeCustomPaletteList(prefs[Keys.SAVED_CUSTOM_PALETTES_JSON].orEmpty()),
            devModLoader = ModLoaderProfile.fromName(prefs[Keys.DEV_MOD_LOADER]),
            devModOverrides = prefs[Keys.DEV_MOD_OVERRIDES] ?: emptySet(),
            devCustomMods = decodeCustomModList(prefs[Keys.DEV_CUSTOM_MODS_JSON].orEmpty()),
            dreamsUiConfig = DreamsUiConfig.fromJson(prefs[Keys.DREAMS_UI_CONFIG_JSON].orEmpty()),
            sermonNotes = decodeSermonNotes(prefs[Keys.SERMON_NOTES_JSON].orEmpty()),
            completedReadingDays = prefs[Keys.COMPLETED_READING_DAYS] ?: emptySet(),
            prayerTimerSessions = prefs[Keys.PRAYER_TIMER_SESSIONS] ?: 0
        )
    }

    suspend fun setUsername(name: String) {
        val clean = name.trim()
        syncBiblePrefs.edit()
            .putString("user_display_name", clean)
            .putBoolean("has_seen_username_prompt", true)
            .putBoolean("has_completed_android_setup_v1", true)
            .apply()
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.USERNAME] = clean
            prefs[Keys.HAS_SEEN_USERNAME_PROMPT] = true
            prefs[Keys.HAS_COMPLETED_ANDROID_SETUP] = true
        }
    }

    suspend fun skipUsernamePrompt() {
        syncBiblePrefs.edit()
            .putBoolean("has_seen_username_prompt", true)
            .putBoolean("has_completed_android_setup_v1", true)
            .apply()
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_USERNAME_PROMPT] = true
            prefs[Keys.HAS_COMPLETED_ANDROID_SETUP] = true
        }
    }

    suspend fun markAndroidSetupCompleted(username: String) {
        val clean = username.trim()
        syncBiblePrefs.edit()
            .apply {
                if (clean.isNotEmpty()) putString("user_display_name", clean)
                putBoolean("has_seen_username_prompt", true)
                putBoolean("has_completed_android_setup_v1", true)
            }
            .apply()
        context.tncfDataStore.edit { prefs ->
            if (clean.isNotEmpty()) prefs[Keys.USERNAME] = clean
            prefs[Keys.HAS_SEEN_USERNAME_PROMPT] = true
            prefs[Keys.HAS_COMPLETED_ANDROID_SETUP] = true
        }
    }

    suspend fun markWebsiteShutdownNoticeSeen() {
        syncBiblePrefs.edit()
            .putBoolean("has_seen_website_shutdown_notice_v1", true)
            .apply()
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_WEBSITE_SHUTDOWN_NOTICE] = true
        }
    }

    suspend fun setLargeReadingText(enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.LARGE_READING_TEXT] = enabled
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun saveCustomTheme(palette: CustomThemePalette) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_THEME_JSON] = palette.toJson()
        }
    }

    suspend fun clearCustomTheme() {
        context.tncfDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_THEME_JSON)
        }
    }

    suspend fun saveThemeConfig(config: AdvancedThemeConfig) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.THEME_CONFIG_JSON] = config.toJson()
        }
    }

    suspend fun resetThemeConfig() {
        context.tncfDataStore.edit { prefs ->
            prefs.remove(Keys.THEME_CONFIG_JSON)
        }
    }

    suspend fun saveCustomPaletteToLibrary(palette: CustomThemePalette) {
        context.tncfDataStore.edit { prefs ->
            val current = decodeCustomPaletteList(prefs[Keys.SAVED_CUSTOM_PALETTES_JSON].orEmpty())
            val updated = (listOf(palette) + current.filterNot { it.id == palette.id }).take(24)
            prefs[Keys.SAVED_CUSTOM_PALETTES_JSON] = encodeCustomPaletteList(updated)
        }
    }

    suspend fun deleteCustomPaletteFromLibrary(paletteId: String) {
        context.tncfDataStore.edit { prefs ->
            val current = decodeCustomPaletteList(prefs[Keys.SAVED_CUSTOM_PALETTES_JSON].orEmpty())
            prefs[Keys.SAVED_CUSTOM_PALETTES_JSON] = encodeCustomPaletteList(current.filterNot { it.id == paletteId })
        }
    }

    suspend fun setItsAiEnabled(enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.ITS_AI_ENABLED] = enabled
        }
    }

    suspend fun setThemesEnabled(enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.THEMES_ENABLED] = enabled
        }
    }

    suspend fun setPhotoStorageMode(mode: PhotoStorageMode) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.PHOTO_STORAGE_MODE] = mode.name
        }
    }

    suspend fun setPicturesBibleEnabled(enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.PICTURES_BIBLE_ENABLED] = enabled
        }
    }

    suspend fun setBibleTranslation(translation: BibleTranslation) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.BIBLE_TRANSLATION] = translation.name
        }
    }

    suspend fun setDeveloperOptionsEnabled(enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_OPTIONS_ENABLED] = enabled
        }
    }

    suspend fun saveDeveloperOverrides(
        customGreeting: String,
        bannerText: String,
        shareUrlOverride: String,
        showDebugBadge: Boolean
    ) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_CUSTOM_GREETING] = customGreeting.trim().take(240)
            prefs[Keys.DEV_BANNER_TEXT] = bannerText.trim().take(180)
            prefs[Keys.DEV_SHARE_URL_OVERRIDE] = shareUrlOverride.trim().take(300)
            prefs[Keys.DEV_SHOW_DEBUG_BADGE] = showDebugBadge
        }
    }

    suspend fun resetDeveloperOverrides() {
        context.tncfDataStore.edit { prefs ->
            prefs.remove(Keys.DEV_CUSTOM_GREETING)
            prefs.remove(Keys.DEV_BANNER_TEXT)
            prefs.remove(Keys.DEV_SHARE_URL_OVERRIDE)
            prefs[Keys.DEV_SHOW_DEBUG_BADGE] = false
        }
    }

    suspend fun saveDevStartupId(startupId: String) {
        val cleaned = startupId.trim().take(120)
        context.tncfDataStore.edit { prefs ->
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.DEV_STARTUP_ID)
            } else {
                prefs[Keys.DEV_STARTUP_ID] = cleaned
            }
        }
    }

    suspend fun setDevShowStartupIdOnSplash(enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_SHOW_STARTUP_ID_ON_SPLASH] = enabled
        }
    }

    suspend fun setDevStartupIntroStyle(style: StartupIntroStyle) {
        syncBiblePrefs.edit()
            .putString("dev_startup_intro_style", style.name)
            .apply()
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_STARTUP_INTRO_STYLE] = style.name
        }
    }

    suspend fun setDevStartupSoundEnabled(enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_STARTUP_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setDevFeatureFlag(flagId: String, enabled: Boolean) {
        val default = DeveloperFeatureCatalog.defaultFor(flagId)
        context.tncfDataStore.edit { prefs ->
            val current = prefs[Keys.DEV_FEATURE_FLAGS] ?: emptySet()
            prefs[Keys.DEV_FEATURE_FLAGS] = current.withDevFlag(flagId, enabled, default)
        }
    }

    suspend fun resetAllDevFlags() {
        context.tncfDataStore.edit { prefs ->
            prefs.remove(Keys.DEV_FEATURE_FLAGS)
        }
    }

    suspend fun setDevModLoader(loader: ModLoaderProfile) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_MOD_LOADER] = loader.name
        }
    }

    suspend fun setDevModEnabled(modId: String, enabled: Boolean) {
        val default = ModLoaderCatalog.defaultFor(modId)
        context.tncfDataStore.edit { prefs ->
            val current = prefs[Keys.DEV_MOD_OVERRIDES] ?: emptySet()
            prefs[Keys.DEV_MOD_OVERRIDES] = current.withModOverride(modId, enabled, default)
        }
    }

    suspend fun enableFabricLiteModPack() {
        val overrides = buildSet {
            for (mod in ModLoaderCatalog.allMods) {
                val target = mod.loader == ModLoaderProfile.FABRIC
                if (target != mod.defaultEnabled) {
                    add("${mod.id}:${if (target) "1" else "0"}")
                }
            }
        }
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_MOD_LOADER] = ModLoaderProfile.FABRIC.name
            prefs[Keys.DEV_MOD_OVERRIDES] = overrides
        }
    }

    suspend fun disableAllDevMods() {
        val overrides = buildSet {
            for (mod in ModLoaderCatalog.allMods) {
                if (mod.defaultEnabled) {
                    add("${mod.id}:0")
                }
            }
        }
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DEV_MOD_OVERRIDES] = overrides
        }
    }

    suspend fun resetAllDevMods() {
        context.tncfDataStore.edit { prefs ->
            prefs.remove(Keys.DEV_MOD_OVERRIDES)
        }
    }

    suspend fun saveCustomMod(mod: CustomMod) {
        context.tncfDataStore.edit { prefs ->
            val current = decodeCustomModList(prefs[Keys.DEV_CUSTOM_MODS_JSON].orEmpty())
            val exists = current.any { it.id == mod.id }
            val updated = if (exists) {
                current.map { if (it.id == mod.id) mod else it }
            } else {
                listOf(mod) + current
            }.take(50)
            prefs[Keys.DEV_CUSTOM_MODS_JSON] = encodeCustomModList(updated)
        }
    }

    suspend fun toggleCustomMod(modId: String, enabled: Boolean) {
        context.tncfDataStore.edit { prefs ->
            val current = decodeCustomModList(prefs[Keys.DEV_CUSTOM_MODS_JSON].orEmpty())
            val updated = current.map { if (it.id == modId) it.copy(enabled = enabled) else it }
            prefs[Keys.DEV_CUSTOM_MODS_JSON] = encodeCustomModList(updated)
        }
    }

    suspend fun deleteCustomMod(modId: String) {
        context.tncfDataStore.edit { prefs ->
            val current = decodeCustomModList(prefs[Keys.DEV_CUSTOM_MODS_JSON].orEmpty())
            prefs[Keys.DEV_CUSTOM_MODS_JSON] = encodeCustomModList(current.filterNot { it.id == modId })
        }
    }

    suspend fun saveDreamsUiConfig(config: DreamsUiConfig) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.DREAMS_UI_CONFIG_JSON] = config.toJson().toString()
        }
    }

    suspend fun saveSermonNote(note: SermonNote) {
        context.tncfDataStore.edit { prefs ->
            val current = decodeSermonNotes(prefs[Keys.SERMON_NOTES_JSON].orEmpty())
            val exists = current.any { it.id == note.id }
            val updated = if (exists) {
                current.map { if (it.id == note.id) note else it }
            } else {
                listOf(note) + current
            }.sortedByDescending { it.updatedAtMillis }.take(150)
            prefs[Keys.SERMON_NOTES_JSON] = encodeSermonNotes(updated)
        }
    }

    suspend fun deleteSermonNote(noteId: String) {
        context.tncfDataStore.edit { prefs ->
            val current = decodeSermonNotes(prefs[Keys.SERMON_NOTES_JSON].orEmpty())
            prefs[Keys.SERMON_NOTES_JSON] = encodeSermonNotes(current.filterNot { it.id == noteId })
        }
    }

    suspend fun toggleReadingPlanDay(dayId: String) {
        context.tncfDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_READING_DAYS] ?: emptySet()
            prefs[Keys.COMPLETED_READING_DAYS] = if (dayId in current) current - dayId else current + dayId
        }
    }

    suspend fun incrementPrayerTimerSessions() {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.PRAYER_TIMER_SESSIONS] = (prefs[Keys.PRAYER_TIMER_SESSIONS] ?: 0) + 1
        }
    }

    suspend fun recordChallengeActivity(
        solvedMemoryVerse: Boolean = false,
        triviaScore: Int? = null
    ) {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = java.util.Calendar.getInstance()
        val today = formatter.format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        val yesterday = formatter.format(cal.time)

        context.tncfDataStore.edit { prefs ->
            val lastDay = prefs[Keys.CHALLENGE_LAST_STREAK_DAY].orEmpty()
            val currentStreak = prefs[Keys.CHALLENGE_STREAK_COUNT] ?: 0
            val nextStreak = when (lastDay) {
                today -> currentStreak.coerceAtLeast(1)
                yesterday -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.CHALLENGE_STREAK_COUNT] = nextStreak
            prefs[Keys.CHALLENGE_LAST_STREAK_DAY] = today

            if (solvedMemoryVerse) {
                prefs[Keys.CHALLENGE_MEMORY_SOLVED] = (prefs[Keys.CHALLENGE_MEMORY_SOLVED] ?: 0) + 1
            }
            if (triviaScore != null) {
                val prevBest = prefs[Keys.CHALLENGE_BEST_SCORE] ?: 0
                if (triviaScore > prevBest) {
                    prefs[Keys.CHALLENGE_BEST_SCORE] = triviaScore
                }
            }
        }
    }

    suspend fun saveBiblePosition(bookId: String, chapter: Int) {
        syncBiblePrefs.edit()
            .putString("last_bible_book_id", bookId)
            .putInt("last_bible_chapter", chapter)
            .apply()
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.LAST_BIBLE_BOOK_ID] = bookId
            prefs[Keys.LAST_BIBLE_CHAPTER] = chapter
        }
    }

    suspend fun toggleBibleChapterBookmark(bookId: String, chapter: Int) {
        context.tncfDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_BIBLE_CHAPTERS] ?: emptySet()
            val key = "$bookId:$chapter"
            prefs[Keys.BOOKMARKED_BIBLE_CHAPTERS] = if (key in current) current - key else current + key
        }
    }

    suspend fun toggleFavoriteSong(songId: Int) {
        context.tncfDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_SONG_IDS] ?: emptySet()
            val key = songId.toString()
            prefs[Keys.FAVORITE_SONG_IDS] = if (key in current) current - key else current + key
        }
    }

    suspend fun setSongScriptMode(mode: SongScriptMode) {
        context.tncfDataStore.edit { prefs ->
            prefs[Keys.SONG_SCRIPT_MODE] = mode.name
        }
    }

    suspend fun addPrayerRequest(authorName: String, message: String) {
        val cleanName = authorName.trim()
        val cleanMessage = message.trim()
        if (cleanName.isEmpty() || cleanMessage.isEmpty()) return
        val dateLabel = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date())
        val newItem = PrayerRequestItem(
            id = UUID.randomUUID().toString(),
            authorName = cleanName,
            message = cleanMessage,
            dateLabel = dateLabel,
            isAnswered = false,
            prayingCount = 0
        )
        context.tncfDataStore.edit { prefs ->
            val existing = parsePrayerRequests(prefs[Keys.PRAYER_REQUESTS_JSON].orEmpty())
            prefs[Keys.PRAYER_REQUESTS_JSON] = encodePrayerRequests(listOf(newItem) + existing)
        }
    }

    suspend fun incrementPrayerSupport(id: String) {
        context.tncfDataStore.edit { prefs ->
            val existing = parsePrayerRequests(prefs[Keys.PRAYER_REQUESTS_JSON].orEmpty())
            val updated = existing.map { item ->
                if (item.id == id) item.copy(prayingCount = item.prayingCount + 1) else item
            }
            prefs[Keys.PRAYER_REQUESTS_JSON] = encodePrayerRequests(updated)
        }
    }

    suspend fun togglePrayerAnswered(id: String) {
        context.tncfDataStore.edit { prefs ->
            val existing = parsePrayerRequests(prefs[Keys.PRAYER_REQUESTS_JSON].orEmpty())
            val updated = existing.map { item ->
                if (item.id == id) item.copy(isAnswered = !item.isAnswered) else item
            }
            prefs[Keys.PRAYER_REQUESTS_JSON] = encodePrayerRequests(updated)
        }
    }

    suspend fun deletePrayerRequest(id: String) {
        context.tncfDataStore.edit { prefs ->
            val existing = parsePrayerRequests(prefs[Keys.PRAYER_REQUESTS_JSON].orEmpty())
            prefs[Keys.PRAYER_REQUESTS_JSON] = encodePrayerRequests(existing.filterNot { it.id == id })
        }
    }

    private fun parsePrayerRequests(raw: String): List<PrayerRequestItem> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val authorName = obj.optString("authorName", "TNCF Member")
                    val message = obj.optString("message")
                    val dateLabel = obj.optString("dateLabel")
                    val isAnswered = obj.optBoolean("isAnswered", false)
                    val prayingCount = obj.optInt("prayingCount", 0)
                    if (id.isNotBlank() && message.isNotBlank()) {
                        add(
                            PrayerRequestItem(
                                id = id,
                                authorName = authorName.ifBlank { "TNCF Member" },
                                message = message,
                                dateLabel = dateLabel,
                                isAnswered = isAnswered,
                                prayingCount = prayingCount
                            )
                        )
                    }
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun encodePrayerRequests(items: List<PrayerRequestItem>): String {
        val array = JSONArray()
        for (item in items) {
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("authorName", item.authorName)
                    put("message", item.message)
                    put("dateLabel", item.dateLabel)
                    put("isAnswered", item.isAnswered)
                    put("prayingCount", item.prayingCount)
                }
            )
        }
        return array.toString()
    }

    private fun localPhotosDir(): File =
        File(context.applicationContext.filesDir, "local_photos").apply { mkdirs() }

    private fun safeLocalPhotoFile(fileName: String): File? {
        if (fileName.isBlank() || fileName.contains('/') || fileName.contains('\\') || fileName.contains("..")) {
            return null
        }
        val baseDir = localPhotosDir().canonicalFile
        val target = File(baseDir, fileName).canonicalFile
        return if (target.path.startsWith(baseDir.path + File.separator)) target else null
    }

    suspend fun addLocalPhoto(
        uri: Uri,
        title: String,
        caption: String,
        category: PhotoCategory
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val compressed = compressUriToSharedJpeg(context, uri)
        val bytes = compressed.getOrElse { return@withContext Result.failure(it) }
        val photoId = UUID.randomUUID().toString()
        val fileName = "$photoId.jpg"
        val targetFile = safeLocalPhotoFile(fileName)
            ?: return@withContext Result.failure(IllegalStateException("Invalid photo filename."))
        runCatching {
            targetFile.writeBytes(bytes)
            val safeCategory = if (category == PhotoCategory.ALL) PhotoCategory.FELLOWSHIP else category
            val newPhoto = LocalGalleryPhoto(
                id = photoId,
                fileName = fileName,
                title = title.trim().ifBlank { "Fellowship Photo" }.take(80),
                caption = caption.trim().take(240),
                category = safeCategory,
                addedAtMillis = System.currentTimeMillis()
            )
            context.tncfDataStore.edit { prefs ->
                val existing = parseLocalPhotos(prefs[Keys.LOCAL_PHOTOS_JSON].orEmpty())
                prefs[Keys.LOCAL_PHOTOS_JSON] = encodeLocalPhotos(listOf(newPhoto) + existing)
            }
            Unit
        }
    }

    suspend fun deleteLocalPhoto(photoId: String) = withContext(Dispatchers.IO) {
        var fileNameToRemove: String? = null
        context.tncfDataStore.edit { prefs ->
            val existing = parseLocalPhotos(prefs[Keys.LOCAL_PHOTOS_JSON].orEmpty())
            fileNameToRemove = existing.firstOrNull { it.id == photoId }?.fileName
            prefs[Keys.LOCAL_PHOTOS_JSON] = encodeLocalPhotos(existing.filterNot { it.id == photoId })
        }
        fileNameToRemove?.let { safeLocalPhotoFile(it)?.delete() }
    }

    private fun parseLocalPhotos(raw: String): List<LocalGalleryPhoto> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val fileName = obj.optString("fileName")
                    val file = safeLocalPhotoFile(fileName) ?: continue
                    if (id.isBlank() || !file.exists()) continue
                    val catName = obj.optString("category", PhotoCategory.FELLOWSHIP.name)
                    val category = PhotoCategory.entries
                        .firstOrNull { it != PhotoCategory.ALL && it.name == catName }
                        ?: PhotoCategory.FELLOWSHIP
                    add(
                        LocalGalleryPhoto(
                            id = id,
                            fileName = fileName,
                            title = obj.optString("title", "Fellowship Photo").ifBlank { "Fellowship Photo" },
                            caption = obj.optString("caption", ""),
                            category = category,
                            addedAtMillis = obj.optLong("addedAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun encodeLocalPhotos(items: List<LocalGalleryPhoto>): String {
        val array = JSONArray()
        for (item in items) {
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("fileName", item.fileName)
                    put("title", item.title)
                    put("caption", item.caption)
                    put("category", item.category.name)
                    put("addedAtMillis", item.addedAtMillis)
                }
            )
        }
        return array.toString()
    }
}
