package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdvancedThemeConfig
import com.example.data.BibleBook
import com.example.data.BibleChapterItem
import com.example.data.BibleChapterResult
import com.example.data.BibleTranslation
import com.example.data.CustomMod
import com.example.data.CustomThemePalette
import com.example.data.ModLoaderProfile
import com.example.data.NivBibleCatalog
import com.example.data.NivBibleRepository
import com.example.data.PhotoStorageMode
import com.example.data.PrayerVideo
import com.example.data.ShalomMediaRepository
import com.example.data.SongLanguage
import com.example.data.SongScriptMode
import com.example.data.SongbookRepository
import com.example.data.StartupIntroStyle
import com.example.data.Testament
import com.example.data.ThemeMode
import com.example.data.TncfContent
import com.example.data.TncfPreferencesRepository
import com.example.data.TncfUserPreferences
import com.example.data.VideoCategory
import com.example.data.VideosFeedResult
import com.example.data.WorshipSong
import com.example.firebase.VersePictureRepository
import com.example.firebase.VersePictureResult
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface VideosUiState {
    data object Loading : VideosUiState
    data class Ready(
        val videos: List<PrayerVideo>,
        val isLiveFromFeed: Boolean,
        val statusNotice: String? = null
    ) : VideosUiState
}

sealed interface BibleChapterContentState {
    data object Loading : BibleChapterContentState
    data class Ready(
        val items: List<BibleChapterItem>,
        val webUrl: String
    ) : BibleChapterContentState
    data class Error(
        val message: String,
        val webUrl: String
    ) : BibleChapterContentState
}

sealed interface VersePictureUiState {
    data object Idle : VersePictureUiState
    data object Loading : VersePictureUiState
    data class Success(
        val file: File,
        val fromCache: Boolean,
        val version: Long
    ) : VersePictureUiState
    data class Error(val message: String) : VersePictureUiState
}

data class BibleUiState(
    val currentBook: BibleBook = NivBibleCatalog.defaultBook,
    val currentChapter: Int = 1,
    val translation: BibleTranslation = BibleTranslation.BSB,
    val selectedTestament: Testament = Testament.ALL,
    val bookSearchQuery: String = "",
    val chapterContent: BibleChapterContentState = BibleChapterContentState.Loading,
    val activePictureVerseNumber: Int? = null,
    val versePictureState: VersePictureUiState = VersePictureUiState.Idle,
    val savedVersePictureKeys: Set<String> = emptySet()
)

enum class SongFilter(val label: String) {
    ALL("All"),
    VERSEVIEW("VerseVIEW"),
    OTHER("Other #"),
    FAVORITES("Saved")
}

data class SongsUiState(
    val isLoading: Boolean = true,
    val totalCount: Int = 0,
    val verseViewCount: Int = 0,
    val otherCount: Int = 0,
    val lastVerseViewNumber: Int = 0,
    val firstOtherNumber: Int = 0,
    val lastOtherNumber: Int = 0,
    val languageCounts: Map<SongLanguage, Int> = emptyMap(),
    val allSongs: List<WorshipSong> = emptyList(),
    val filteredSongs: List<WorshipSong> = emptyList(),
    val searchQuery: String = "",
    val selectedLanguage: SongLanguage = SongLanguage.ALL,
    val selectedFilter: SongFilter = SongFilter.ALL,
    val selectedSong: WorshipSong? = null,
    val mobileReaderOpen: Boolean = false
)

data class TncfUiState(
    val isLoadingSplash: Boolean = true,
    val activeSplashStyle: StartupIntroStyle = StartupIntroStyle.CLASSIC_RED,
    val needsUsernameSetup: Boolean = false,
    val showWebsiteShutdownNotice: Boolean = false,
    val splashProgress: Float = 0f,
    val activeScriptureIndex: Int = 0,
    val videosState: VideosUiState = VideosUiState.Loading,
    val videoSearchQuery: String = "",
    val selectedVideoCategory: VideoCategory = VideoCategory.ALL,
    val activePlayerVideo: PrayerVideo? = null,
    val selectedTabletVideo: PrayerVideo? = null,
    val bibleState: BibleUiState = BibleUiState(),
    val songsState: SongsUiState = SongsUiState(),
    val preferences: TncfUserPreferences = TncfUserPreferences(),
    val sessionStartupId: String = ""
) {
    val activeStartupId: String
        get() = preferences.devStartupId.ifBlank { sessionStartupId }
}

class TncfViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = TncfPreferencesRepository(application)
    private val shalomMediaRepository = ShalomMediaRepository()
    private val nivBibleRepository = NivBibleRepository(application)
    private val versePictureRepository = VersePictureRepository(application)
    private val songbookRepository = SongbookRepository(application)

    private val sessionStartupId: String = run {
        val stamp = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val token = java.util.UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        "TNCF-$stamp-$token"
    }

    private val _isLoadingSplash = MutableStateFlow(true)
    private val _activeSplashStyle = MutableStateFlow(preferencesRepository.getStartupIntroStyleSync())
    private val _needsUsernameSetup = MutableStateFlow(!preferencesRepository.hasCompletedAndroidSetupSync())
    private val _showWebsiteShutdownNotice = MutableStateFlow(!preferencesRepository.hasSeenWebsiteShutdownNoticeSync())
    private val _splashProgress = MutableStateFlow(0f)
    private val _activeScriptureIndex = MutableStateFlow(0)

    private val _videosState = MutableStateFlow<VideosUiState>(VideosUiState.Loading)
    private val _videoSearchQuery = MutableStateFlow("")
    private val _selectedVideoCategory = MutableStateFlow(VideoCategory.ALL)
    private val _activePlayerVideo = MutableStateFlow<PrayerVideo?>(null)
    private val _selectedTabletVideo = MutableStateFlow<PrayerVideo?>(null)

    private val initialSyncBookAndChapter: Pair<BibleBook, Int> = run {
        val (bookId, ch) = preferencesRepository.getLastBiblePositionSync()
        val book = NivBibleCatalog.findBookById(bookId)
        book to ch.coerceIn(1, book.chapters)
    }
    private val _bibleState = MutableStateFlow(
        BibleUiState(
            currentBook = initialSyncBookAndChapter.first,
            currentChapter = initialSyncBookAndChapter.second
        )
    )
    private var bibleLoadJob: Job? = null
    private var versePictureJob: Job? = null
    private var pendingPictureVerseTarget: String? = null
    private var hasUserChangedBibleChapter = false
    private val _allSongs = MutableStateFlow<List<WorshipSong>>(emptyList())
    private val _songsLoaded = MutableStateFlow(false)
    private val _songLanguageCounts = MutableStateFlow<Map<SongLanguage, Int>>(emptyMap())
    private val _verseViewCount = MutableStateFlow(0)
    private val _otherCount = MutableStateFlow(0)
    private val _lastVerseViewNumber = MutableStateFlow(0)
    private val _firstOtherNumber = MutableStateFlow(0)
    private val _lastOtherNumber = MutableStateFlow(0)
    private val _songSearchQuery = MutableStateFlow("")
    private val _selectedSongLanguage = MutableStateFlow(SongLanguage.ALL)
    private val _selectedSongFilter = MutableStateFlow(SongFilter.ALL)
    private val _selectedSong = MutableStateFlow<WorshipSong?>(null)
    private val _mobileSongReaderOpen = MutableStateFlow(false)

    private val favoriteSongIdsFlow = preferencesRepository.preferencesFlow
        .map { it.favoriteSongIds }
        .distinctUntilChanged()

    private val filteredSongsFlow = combine(
        _allSongs,
        _songSearchQuery,
        _selectedSongLanguage,
        _selectedSongFilter,
        favoriteSongIdsFlow
    ) { songs, query, language, filter, favorites ->
        val q = query.trim()
        val lookupNum = extractVerseViewLookupNumber(q)
        val normalizedCompact = q.uppercase().removePrefix("#").replace(" ", "")
        val isVvPrefixQuery = normalizedCompact.startsWith("VV")

        val matched = songs.filter { song ->
            val matchesLanguage = language == SongLanguage.ALL || song.language == language
            val matchesFilter = when (filter) {
                SongFilter.ALL -> true
                SongFilter.VERSEVIEW -> song.hasVerseViewNumber
                SongFilter.OTHER -> !song.hasVerseViewNumber
                SongFilter.FAVORITES -> song.id in favorites
            }
            if (!matchesLanguage || !matchesFilter) return@filter false
            if (q.isEmpty()) return@filter true

            val matchesLookup = lookupNum != null && (
                song.verseViewNumeric == lookupNum ||
                    song.numericLabelValue == lookupNum ||
                    song.numberLabel.equals(lookupNum.toString(), ignoreCase = true) ||
                    song.numberLabel.equals("VV-$lookupNum", ignoreCase = true) ||
                    song.id == lookupNum
                )
            val matchesCompactVv = isVvPrefixQuery &&
                song.verseViewNumber.replace("-", "").contains(normalizedCompact.replace("-", ""))

            matchesLookup ||
                matchesCompactVv ||
                song.numberLabel.equals(q, ignoreCase = true) ||
                song.numberLabel.equals(normalizedCompact, ignoreCase = true) ||
                song.verseViewNumber.equals(q, ignoreCase = true) ||
                song.verseViewNumber.equals(normalizedCompact, ignoreCase = true) ||
                song.id.toString() == q ||
                song.title.contains(q, ignoreCase = true) ||
                song.altTitle.contains(q, ignoreCase = true) ||
                song.book.contains(q, ignoreCase = true) ||
                song.author.contains(q, ignoreCase = true) ||
                song.stanzas.any {
                    it.text.contains(q, ignoreCase = true) ||
                        it.translit.contains(q, ignoreCase = true)
                }
        }

        when {
            lookupNum != null -> matched.sortedWith(
                compareBy<WorshipSong>(
                    { song -> songNumberMatchRank(song, lookupNum) },
                    { song -> if (song.isDirectVerseViewSong) 0 else 1 },
                    { song -> song.verseViewNumeric ?: Int.MAX_VALUE },
                    { song -> song.numericLabelValue ?: Int.MAX_VALUE },
                    { song -> song.id }
                )
            )
            filter == SongFilter.VERSEVIEW && q.isEmpty() -> matched.sortedWith(
                compareBy<WorshipSong>(
                    { song -> song.verseViewNumeric ?: Int.MAX_VALUE },
                    { song -> if (song.isDirectVerseViewSong) 0 else 1 },
                    { song -> song.id }
                )
            )
            filter == SongFilter.OTHER && q.isEmpty() -> matched.sortedWith(
                compareBy<WorshipSong>(
                    { song -> song.numericLabelValue ?: Int.MAX_VALUE },
                    { song -> song.id }
                )
            )
            isVvPrefixQuery -> matched.sortedWith(
                compareBy<WorshipSong>(
                    { song -> if (song.isDirectVerseViewSong) 0 else 1 },
                    { song -> song.verseViewNumeric ?: Int.MAX_VALUE },
                    { song -> song.id }
                )
            )
            else -> matched
        }
    }.flowOn(Dispatchers.Default)

    private val songMetaFlow = combine(
        _songsLoaded,
        _allSongs,
        _verseViewCount,
        _songLanguageCounts,
        _songSearchQuery
    ) { loaded, allSongs, vvCount, counts, query ->
        SongMetaSnapshot(
            loaded = loaded,
            totalCount = allSongs.size,
            verseViewCount = vvCount,
            otherCount = _otherCount.value,
            lastVerseViewNumber = _lastVerseViewNumber.value,
            firstOtherNumber = _firstOtherNumber.value,
            lastOtherNumber = _lastOtherNumber.value,
            languageCounts = counts,
            searchQuery = query,
            allSongs = allSongs
        )
    }

    private val _songsState = combine(
        songMetaFlow,
        filteredSongsFlow,
        _selectedSongLanguage,
        _selectedSongFilter,
        _selectedSong,
        _mobileSongReaderOpen
    ) { args ->
        val meta = args[0] as SongMetaSnapshot
        @Suppress("UNCHECKED_CAST")
        val filtered = args[1] as List<WorshipSong>
        val selectedLang = args[2] as SongLanguage
        val filter = args[3] as SongFilter
        val selected = args[4] as WorshipSong?
        val mobileOpen = args[5] as Boolean
        SongsUiState(
            isLoading = !meta.loaded,
            totalCount = meta.totalCount,
            verseViewCount = meta.verseViewCount,
            otherCount = meta.otherCount,
            lastVerseViewNumber = meta.lastVerseViewNumber,
            firstOtherNumber = meta.firstOtherNumber,
            lastOtherNumber = meta.lastOtherNumber,
            languageCounts = meta.languageCounts,
            allSongs = meta.allSongs,
            filteredSongs = filtered,
            searchQuery = meta.searchQuery,
            selectedLanguage = selectedLang,
            selectedFilter = filter,
            selectedSong = selected ?: filtered.firstOrNull(),
            mobileReaderOpen = mobileOpen
        )
    }

    private val splashAndScriptureFlow = combine(
        combine(_isLoadingSplash, _activeSplashStyle, _needsUsernameSetup) { isLoading, activeStyle, needsUsername ->
            Triple(isLoading, activeStyle, needsUsername)
        },
        combine(_showWebsiteShutdownNotice, _splashProgress, _activeScriptureIndex) { showWebsiteNotice, progress, scriptureIdx ->
            Triple(showWebsiteNotice, progress, scriptureIdx)
        }
    ) { (isLoading, activeStyle, needsUsername), (showWebsiteNotice, progress, scriptureIdx) ->
        StartupSnapshot(
            isLoadingSplash = isLoading,
            activeSplashStyle = activeStyle,
            needsUsernameSetup = needsUsername,
            showWebsiteShutdownNotice = showWebsiteNotice,
            splashProgress = progress,
            activeScriptureIndex = scriptureIdx
        )
    }

    private val videoControlsFlow = combine(
        _videosState,
        _videoSearchQuery,
        _selectedVideoCategory,
        _activePlayerVideo,
        _selectedTabletVideo
    ) { videosState, query, category, playerVideo, tabletVideo ->
        VideoControlsSnapshot(
            videosState = videosState,
            videoSearchQuery = query,
            selectedVideoCategory = category,
            activePlayerVideo = playerVideo,
            selectedTabletVideo = tabletVideo
        )
    }

    val uiState: StateFlow<TncfUiState> = combine(
        splashAndScriptureFlow,
        videoControlsFlow,
        _bibleState,
        _songsState,
        preferencesRepository.preferencesFlow
    ) { startup, videoSnapshot, bibleState, songsState, prefs ->
        TncfUiState(
            isLoadingSplash = startup.isLoadingSplash,
            activeSplashStyle = startup.activeSplashStyle,
            needsUsernameSetup = startup.needsUsernameSetup,
            showWebsiteShutdownNotice = startup.showWebsiteShutdownNotice,
            splashProgress = startup.splashProgress,
            activeScriptureIndex = startup.activeScriptureIndex,
            videosState = videoSnapshot.videosState,
            videoSearchQuery = videoSnapshot.videoSearchQuery,
            selectedVideoCategory = videoSnapshot.selectedVideoCategory,
            activePlayerVideo = videoSnapshot.activePlayerVideo,
            selectedTabletVideo = videoSnapshot.selectedTabletVideo,
            bibleState = bibleState,
            songsState = songsState,
            preferences = prefs,
            sessionStartupId = sessionStartupId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TncfUiState(
            activeSplashStyle = preferencesRepository.getStartupIntroStyleSync(),
            needsUsernameSetup = !preferencesRepository.hasCompletedAndroidSetupSync(),
            showWebsiteShutdownNotice = !preferencesRepository.hasSeenWebsiteShutdownNoticeSync(),
            preferences = TncfUserPreferences(
                username = preferencesRepository.getSavedUsernameSync(),
                hasSeenUsernamePrompt = preferencesRepository.hasCompletedUsernamePromptSync(),
                devStartupIntroStyle = preferencesRepository.getStartupIntroStyleSync()
            ),
            sessionStartupId = sessionStartupId
        )
    )

    init {
        runSplashSequence()
        refreshPrayerVideos()
        loadInitialBiblePosition()
        loadSavedVersePictures()
        loadSongbook()
    }

    fun replaySplash() {
        runSplashSequence(null)
    }

    fun previewSplashVideo() {
        runSplashSequence(StartupIntroStyle.CUSTOM_VIDEO)
    }

    fun dismissSplashEarly() {
        _splashProgress.value = 1f
        _isLoadingSplash.value = false
    }

    fun completeAndroidSetup(username: String) {
        _needsUsernameSetup.value = false
        viewModelScope.launch {
            preferencesRepository.markAndroidSetupCompleted(username)
        }
    }

    fun skipStartupUsername() {
        _needsUsernameSetup.value = false
        viewModelScope.launch {
            preferencesRepository.skipUsernamePrompt()
        }
    }

    fun replayAndroidSetup() {
        _needsUsernameSetup.value = true
    }

    fun dismissWebsiteShutdownNotice() {
        _showWebsiteShutdownNotice.value = false
        viewModelScope.launch {
            preferencesRepository.markWebsiteShutdownNoticeSeen()
        }
    }

    fun updateUsername(name: String) {
        viewModelScope.launch {
            preferencesRepository.setUsername(name)
        }
    }

    private fun runSplashSequence(overrideStyle: StartupIntroStyle? = null) {
        viewModelScope.launch {
            val style = overrideStyle ?: preferencesRepository.getStartupIntroStyleSync()
            _activeSplashStyle.value = style
            _splashProgress.value = 0f
            _isLoadingSplash.value = true
            if (style == StartupIntroStyle.CUSTOM_VIDEO) {
                // StartupVideoSplashScreen owns completion timing (with its own safety timeout)
                return@launch
            }
            delay(320L)
            val totalSteps = 26
            for (step in 1..totalSteps) {
                if (!_isLoadingSplash.value) return@launch
                delay(90L)
                _splashProgress.value = step / totalSteps.toFloat()
            }
            delay(300L)
            _isLoadingSplash.value = false
        }
    }

    private fun loadSongbook() {
        viewModelScope.launch {
            val loaded = songbookRepository.loadAllSongs()
            val counts = HashMap<SongLanguage, Int>()
            counts[SongLanguage.ALL] = loaded.size
            var vvCount = 0
            var otherCount = 0
            var maxVv = 0
            var minOther = Int.MAX_VALUE
            var maxOther = 0
            for (song in loaded) {
                counts[song.language] = (counts[song.language] ?: 0) + 1
                if (song.hasVerseViewNumber) {
                    vvCount += 1
                    val n = song.verseViewNumeric ?: 0
                    if (n > maxVv) maxVv = n
                } else {
                    otherCount += 1
                    val n = song.numericLabelValue ?: 0
                    if (n > 0) {
                        if (n < minOther) minOther = n
                        if (n > maxOther) maxOther = n
                    }
                }
            }
            _songLanguageCounts.value = counts
            _verseViewCount.value = vvCount
            _otherCount.value = otherCount
            _lastVerseViewNumber.value = maxVv
            _firstOtherNumber.value = if (minOther == Int.MAX_VALUE) 0 else minOther
            _lastOtherNumber.value = maxOther
            _allSongs.value = loaded
            _songsLoaded.value = true
            if (_selectedSong.value == null) {
                _selectedSong.value = loaded.firstOrNull()
            }
        }
    }

    fun updateSongSearch(query: String) {
        _songSearchQuery.value = query
    }

    fun selectSongLanguage(language: SongLanguage) {
        _selectedSongLanguage.value = language
        val current = _selectedSong.value
        if (language != SongLanguage.ALL && current?.language != language) {
            _selectedSong.value = _allSongs.value.firstOrNull { it.language == language }
        }
    }

    fun selectSongFilter(filter: SongFilter) {
        _selectedSongFilter.value = filter
    }

    fun openSong(song: WorshipSong, openMobileReader: Boolean) {
        _selectedSong.value = song
        _mobileSongReaderOpen.value = openMobileReader
    }

    fun closeMobileSongReader() {
        _mobileSongReaderOpen.value = false
    }

    fun stepSong(delta: Int) {
        val list = uiState.value.songsState.filteredSongs
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == _selectedSong.value?.id }.coerceAtLeast(0)
        val nextIdx = (currentIdx + delta).coerceIn(0, list.lastIndex)
        _selectedSong.value = list[nextIdx]
    }

    fun toggleFavoriteSong(songId: Int) {
        viewModelScope.launch {
            preferencesRepository.toggleFavoriteSong(songId)
        }
    }

    fun setSongScriptMode(mode: SongScriptMode) {
        viewModelScope.launch {
            preferencesRepository.setSongScriptMode(mode)
        }
    }

    private fun loadInitialBiblePosition() {
        viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            if (hasUserChangedBibleChapter) return@launch
            val book = NivBibleCatalog.findBookById(prefs.lastBibleBookId)
            val chapter = prefs.lastBibleChapter.coerceIn(1, book.chapters)
            fetchAndUpdateBibleChapter(book, chapter, prefs.bibleTranslation, persistPosition = false)
        }
    }

    fun selectBibleTranslation(translation: BibleTranslation) {
        hasUserChangedBibleChapter = true
        val current = _bibleState.value
        viewModelScope.launch {
            preferencesRepository.setBibleTranslation(translation)
        }
        fetchAndUpdateBibleChapter(current.currentBook, current.currentChapter, translation, persistPosition = false)
    }

    fun selectBibleTestament(testament: Testament) {
        _bibleState.value = _bibleState.value.copy(selectedTestament = testament)
    }

    fun updateBibleBookSearch(query: String) {
        _bibleState.value = _bibleState.value.copy(bookSearchQuery = query)
    }

    fun loadBibleChapter(book: BibleBook, chapter: Int) {
        hasUserChangedBibleChapter = true
        fetchAndUpdateBibleChapter(book, chapter, _bibleState.value.translation, persistPosition = true)
    }

    private fun fetchAndUpdateBibleChapter(
        book: BibleBook,
        chapter: Int,
        translation: BibleTranslation,
        persistPosition: Boolean
    ) {
        val safeChapter = chapter.coerceIn(1, book.chapters)
        _bibleState.value = _bibleState.value.copy(
            currentBook = book,
            currentChapter = safeChapter,
            translation = translation,
            chapterContent = BibleChapterContentState.Loading
        )
        bibleLoadJob?.cancel()
        bibleLoadJob = viewModelScope.launch {
            if (persistPosition) {
                withContext(NonCancellable) {
                    preferencesRepository.saveBiblePosition(book.id, safeChapter)
                }
            }
            val result = nivBibleRepository.fetchChapter(book, safeChapter, translation)
            val contentState = when (result) {
                is BibleChapterResult.Success -> BibleChapterContentState.Ready(
                    items = result.items,
                    webUrl = result.webUrl
                )
                is BibleChapterResult.Error -> BibleChapterContentState.Error(
                    message = result.message,
                    webUrl = result.webUrl
                )
            }
            val pendingTarget = pendingPictureVerseTarget
            val nextActiveVerse = if (pendingTarget != null && contentState is BibleChapterContentState.Ready) {
                pendingPictureVerseTarget = null
                val verses = contentState.items.filterIsInstance<BibleChapterItem.Verse>()
                when (pendingTarget) {
                    "start" -> verses.firstOrNull()?.number
                    "end" -> verses.lastOrNull()?.number
                    else -> null
                }
            } else {
                _bibleState.value.activePictureVerseNumber
            }
            _bibleState.value = _bibleState.value.copy(
                currentBook = book,
                currentChapter = safeChapter,
                translation = translation,
                chapterContent = contentState,
                activePictureVerseNumber = nextActiveVerse,
                versePictureState = if (nextActiveVerse != null) VersePictureUiState.Idle else _bibleState.value.versePictureState
            )
            if (nextActiveVerse != null && _bibleState.value.activePictureVerseNumber == nextActiveVerse && pendingTarget != null) {
                loadCachedVersePicture(book.id, safeChapter, nextActiveVerse)
            }
        }
    }

    private fun loadSavedVersePictures() {
        viewModelScope.launch {
            val keys = versePictureRepository.loadSavedKeys()
            _bibleState.value = _bibleState.value.copy(savedVersePictureKeys = keys)
        }
    }

    fun versePictureKey(bookId: String, chapter: Int, verse: Int): String =
        versePictureRepository.keyFor(bookId, chapter, verse)

    fun openVersePictureBook(verseNumber: Int? = null) {
        val current = _bibleState.value
        val verses = (current.chapterContent as? BibleChapterContentState.Ready)
            ?.items
            ?.filterIsInstance<BibleChapterItem.Verse>()
            .orEmpty()
        val targetVerse = verseNumber ?: verses.firstOrNull()?.number ?: 1
        _bibleState.value = current.copy(
            activePictureVerseNumber = targetVerse,
            versePictureState = VersePictureUiState.Idle
        )
        loadCachedVersePicture(current.currentBook.id, current.currentChapter, targetVerse)
    }

    fun selectPictureBookVerse(verseNumber: Int) {
        val current = _bibleState.value
        versePictureJob?.cancel()
        _bibleState.value = current.copy(
            activePictureVerseNumber = verseNumber,
            versePictureState = VersePictureUiState.Idle
        )
        loadCachedVersePicture(current.currentBook.id, current.currentChapter, verseNumber)
    }

    fun closeVersePictureBook() {
        versePictureJob?.cancel()
        pendingPictureVerseTarget = null
        _bibleState.value = _bibleState.value.copy(
            activePictureVerseNumber = null,
            versePictureState = VersePictureUiState.Idle
        )
    }

    private fun loadCachedVersePicture(bookId: String, chapter: Int, verseNumber: Int) {
        versePictureJob?.cancel()
        versePictureJob = viewModelScope.launch {
            val cached = versePictureRepository.getCachedFile(bookId, chapter, verseNumber)
            val state = _bibleState.value
            if (state.currentBook.id == bookId &&
                state.currentChapter == chapter &&
                state.activePictureVerseNumber == verseNumber
            ) {
                if (cached != null) {
                    _bibleState.value = state.copy(
                        versePictureState = VersePictureUiState.Success(
                            file = cached,
                            fromCache = true,
                            version = cached.lastModified()
                        )
                    )
                } else {
                    _bibleState.value = state.copy(versePictureState = VersePictureUiState.Idle)
                }
            }
        }
    }

    fun generateActiveVersePicture(forceRegenerate: Boolean = false) {
        val current = _bibleState.value
        val verseNum = current.activePictureVerseNumber ?: return
        val verses = (current.chapterContent as? BibleChapterContentState.Ready)
            ?.items
            ?.filterIsInstance<BibleChapterItem.Verse>()
            .orEmpty()
        val verse = verses.firstOrNull { it.number == verseNum } ?: return
        val book = current.currentBook
        val chapter = current.currentChapter
        val translation = current.translation

        versePictureJob?.cancel()
        _bibleState.value = current.copy(versePictureState = VersePictureUiState.Loading)
        versePictureJob = viewModelScope.launch {
            val result = versePictureRepository.generateAndCache(
                book = book,
                chapter = chapter,
                verseNumber = verse.number,
                verseText = verse.text,
                translation = translation,
                forceRegenerate = forceRegenerate
            )
            val latest = _bibleState.value
            if (latest.currentBook.id != book.id ||
                latest.currentChapter != chapter ||
                latest.activePictureVerseNumber != verse.number
            ) {
                // Still record the saved key if the user flipped away while it finished
                if (result is VersePictureResult.Success) {
                    val key = versePictureRepository.keyFor(book.id, chapter, verse.number)
                    _bibleState.value = latest.copy(
                        savedVersePictureKeys = latest.savedVersePictureKeys + key
                    )
                }
                return@launch
            }
            when (result) {
                is VersePictureResult.Success -> {
                    val key = versePictureRepository.keyFor(book.id, chapter, verse.number)
                    _bibleState.value = latest.copy(
                        savedVersePictureKeys = latest.savedVersePictureKeys + key,
                        versePictureState = VersePictureUiState.Success(
                            file = result.file,
                            fromCache = result.fromCache,
                            version = System.currentTimeMillis()
                        )
                    )
                }
                is VersePictureResult.Error -> {
                    _bibleState.value = latest.copy(
                        versePictureState = VersePictureUiState.Error(result.message)
                    )
                }
            }
        }
    }

    fun deleteActiveVersePicture() {
        val current = _bibleState.value
        val verseNum = current.activePictureVerseNumber ?: return
        val bookId = current.currentBook.id
        val chapter = current.currentChapter
        versePictureJob?.cancel()
        viewModelScope.launch {
            versePictureRepository.deleteCachedFile(bookId, chapter, verseNum)
            val key = versePictureRepository.keyFor(bookId, chapter, verseNum)
            val latest = _bibleState.value
            _bibleState.value = latest.copy(
                savedVersePictureKeys = latest.savedVersePictureKeys - key,
                versePictureState = if (latest.currentBook.id == bookId &&
                    latest.currentChapter == chapter &&
                    latest.activePictureVerseNumber == verseNum
                ) {
                    VersePictureUiState.Idle
                } else {
                    latest.versePictureState
                }
            )
        }
    }

    fun nextVerseInPictureBook() {
        val current = _bibleState.value
        val verses = (current.chapterContent as? BibleChapterContentState.Ready)
            ?.items
            ?.filterIsInstance<BibleChapterItem.Verse>()
            .orEmpty()
        val activeNum = current.activePictureVerseNumber ?: return
        val idx = verses.indexOfFirst { it.number == activeNum }
        if (idx >= 0 && idx < verses.lastIndex) {
            selectPictureBookVerse(verses[idx + 1].number)
        } else {
            val bookIdx = NivBibleCatalog.books.indexOfFirst { it.id == current.currentBook.id }
            val hasNextChapter = current.currentChapter < current.currentBook.chapters ||
                bookIdx in 0 until NivBibleCatalog.books.lastIndex
            if (hasNextChapter) {
                versePictureJob?.cancel()
                pendingPictureVerseTarget = "start"
                nextBibleChapter()
            }
        }
    }

    fun previousVerseInPictureBook() {
        val current = _bibleState.value
        val verses = (current.chapterContent as? BibleChapterContentState.Ready)
            ?.items
            ?.filterIsInstance<BibleChapterItem.Verse>()
            .orEmpty()
        val activeNum = current.activePictureVerseNumber ?: return
        val idx = verses.indexOfFirst { it.number == activeNum }
        if (idx > 0) {
            selectPictureBookVerse(verses[idx - 1].number)
        } else {
            val bookIdx = NivBibleCatalog.books.indexOfFirst { it.id == current.currentBook.id }
            val hasPrevChapter = current.currentChapter > 1 || bookIdx > 0
            if (hasPrevChapter) {
                versePictureJob?.cancel()
                pendingPictureVerseTarget = "end"
                previousBibleChapter()
            }
        }
    }

    fun nextBibleChapter() {
        val current = _bibleState.value
        if (current.currentChapter < current.currentBook.chapters) {
            loadBibleChapter(current.currentBook, current.currentChapter + 1)
        } else {
            val idx = NivBibleCatalog.books.indexOfFirst { it.id == current.currentBook.id }
            if (idx in 0 until NivBibleCatalog.books.lastIndex) {
                loadBibleChapter(NivBibleCatalog.books[idx + 1], 1)
            }
        }
    }

    fun previousBibleChapter() {
        val current = _bibleState.value
        if (current.currentChapter > 1) {
            loadBibleChapter(current.currentBook, current.currentChapter - 1)
        } else {
            val idx = NivBibleCatalog.books.indexOfFirst { it.id == current.currentBook.id }
            if (idx > 0) {
                val prevBook = NivBibleCatalog.books[idx - 1]
                loadBibleChapter(prevBook, prevBook.chapters)
            }
        }
    }

    fun refreshPrayerVideos() {
        viewModelScope.launch {
            _videosState.value = VideosUiState.Loading
            _videosState.value = when (val result = shalomMediaRepository.fetchChannelVideos()) {
                is VideosFeedResult.Success -> {
                    if (_selectedTabletVideo.value == null && result.videos.isNotEmpty()) {
                        _selectedTabletVideo.value = result.videos.first()
                    }
                    VideosUiState.Ready(
                        videos = result.videos,
                        isLiveFromFeed = result.isLiveFromFeed
                    )
                }
                is VideosFeedResult.Error -> {
                    if (_selectedTabletVideo.value == null && result.cachedVideos.isNotEmpty()) {
                        _selectedTabletVideo.value = result.cachedVideos.first()
                    }
                    VideosUiState.Ready(
                        videos = result.cachedVideos,
                        isLiveFromFeed = false,
                        statusNotice = result.message
                    )
                }
            }
        }
    }

    fun updateVideoSearch(query: String) {
        _videoSearchQuery.value = query
    }

    fun selectVideoCategory(category: VideoCategory) {
        _selectedVideoCategory.value = category
    }

    fun openVideoPlayer(video: PrayerVideo) {
        _activePlayerVideo.value = video
    }

    fun selectTabletVideo(video: PrayerVideo) {
        _selectedTabletVideo.value = video
    }

    fun closeVideoPlayer() {
        _activePlayerVideo.value = null
    }

    fun nextScripture() {
        val total = TncfContent.featuredScriptures.size
        _activeScriptureIndex.value = (_activeScriptureIndex.value + 1) % total
    }

    fun previousScripture() {
        val total = TncfContent.featuredScriptures.size
        _activeScriptureIndex.value = (_activeScriptureIndex.value - 1 + total) % total
    }

    fun setLargeReadingText(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setLargeReadingText(enabled)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun applyCustomTheme(palette: CustomThemePalette) {
        viewModelScope.launch {
            preferencesRepository.saveCustomTheme(palette)
        }
    }

    fun resetCustomTheme() {
        viewModelScope.launch {
            preferencesRepository.clearCustomTheme()
        }
    }

    fun updateThemeConfig(config: AdvancedThemeConfig) {
        viewModelScope.launch {
            preferencesRepository.saveThemeConfig(config)
        }
    }

    fun resetThemeConfig() {
        viewModelScope.launch {
            preferencesRepository.resetThemeConfig()
        }
    }

    fun saveCustomPalette(palette: CustomThemePalette) {
        viewModelScope.launch {
            preferencesRepository.saveCustomPaletteToLibrary(palette)
        }
    }

    fun deleteSavedPalette(paletteId: String) {
        viewModelScope.launch {
            preferencesRepository.deleteCustomPaletteFromLibrary(paletteId)
        }
    }

    fun setItsAiEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setItsAiEnabled(enabled)
        }
    }

    fun setThemesEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setThemesEnabled(enabled)
        }
    }

    fun setPhotoStorageMode(mode: PhotoStorageMode) {
        viewModelScope.launch {
            preferencesRepository.setPhotoStorageMode(mode)
        }
    }

    fun setPicturesBibleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPicturesBibleEnabled(enabled)
        }
    }

    fun setDeveloperOptionsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDeveloperOptionsEnabled(enabled)
        }
    }

    fun saveDeveloperOverrides(
        customGreeting: String,
        bannerText: String,
        shareUrlOverride: String,
        showDebugBadge: Boolean
    ) {
        viewModelScope.launch {
            preferencesRepository.saveDeveloperOverrides(
                customGreeting = customGreeting,
                bannerText = bannerText,
                shareUrlOverride = shareUrlOverride,
                showDebugBadge = showDebugBadge
            )
        }
    }

    fun resetDeveloperOverrides() {
        viewModelScope.launch {
            preferencesRepository.resetDeveloperOverrides()
        }
    }

    fun saveDevStartupId(startupId: String) {
        viewModelScope.launch {
            preferencesRepository.saveDevStartupId(startupId)
        }
    }

    fun setDevShowStartupIdOnSplash(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDevShowStartupIdOnSplash(enabled)
        }
    }

    fun setDevStartupIntroStyle(style: StartupIntroStyle) {
        viewModelScope.launch {
            preferencesRepository.setDevStartupIntroStyle(style)
        }
    }

    fun setDevStartupSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDevStartupSoundEnabled(enabled)
        }
    }

    fun setDevFeatureFlag(flagId: String, enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDevFeatureFlag(flagId, enabled)
        }
    }

    fun resetAllDevFlags() {
        viewModelScope.launch {
            preferencesRepository.resetAllDevFlags()
        }
    }

    fun setDevModLoader(loader: ModLoaderProfile) {
        viewModelScope.launch {
            preferencesRepository.setDevModLoader(loader)
        }
    }

    fun setDevModEnabled(modId: String, enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDevModEnabled(modId, enabled)
        }
    }

    fun enableFabricLiteModPack() {
        viewModelScope.launch {
            preferencesRepository.enableFabricLiteModPack()
        }
    }

    fun disableAllDevMods() {
        viewModelScope.launch {
            preferencesRepository.disableAllDevMods()
        }
    }

    fun resetAllDevMods() {
        viewModelScope.launch {
            preferencesRepository.resetAllDevMods()
        }
    }

    fun saveCustomMod(mod: CustomMod) {
        viewModelScope.launch {
            preferencesRepository.saveCustomMod(mod)
        }
    }

    fun toggleCustomMod(modId: String, enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.toggleCustomMod(modId, enabled)
        }
    }

    fun deleteCustomMod(modId: String) {
        viewModelScope.launch {
            preferencesRepository.deleteCustomMod(modId)
        }
    }

    fun saveDreamsUiConfig(config: com.example.data.DreamsUiConfig) {
        viewModelScope.launch {
            preferencesRepository.saveDreamsUiConfig(config)
        }
    }

    fun saveSermonNote(note: com.example.data.SermonNote) {
        viewModelScope.launch {
            preferencesRepository.saveSermonNote(note)
        }
    }

    fun deleteSermonNote(noteId: String) {
        viewModelScope.launch {
            preferencesRepository.deleteSermonNote(noteId)
        }
    }

    fun toggleReadingPlanDay(dayId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleReadingPlanDay(dayId)
        }
    }

    fun incrementPrayerTimerSessions() {
        viewModelScope.launch {
            preferencesRepository.incrementPrayerTimerSessions()
        }
    }

    fun addPrayerRequest(authorName: String, message: String) {
        viewModelScope.launch {
            preferencesRepository.addPrayerRequest(authorName, message)
        }
    }

    fun incrementPrayerSupport(id: String) {
        viewModelScope.launch {
            preferencesRepository.incrementPrayerSupport(id)
        }
    }

    fun togglePrayerAnswered(id: String) {
        viewModelScope.launch {
            preferencesRepository.togglePrayerAnswered(id)
        }
    }

    fun deletePrayerRequest(id: String) {
        viewModelScope.launch {
            preferencesRepository.deletePrayerRequest(id)
        }
    }

    fun addLocalPhoto(
        uri: android.net.Uri,
        title: String,
        caption: String,
        category: com.example.data.PhotoCategory,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = preferencesRepository.addLocalPhoto(uri, title, caption, category)
            onResult(result)
        }
    }

    fun deleteLocalPhoto(photoId: String) {
        viewModelScope.launch {
            preferencesRepository.deleteLocalPhoto(photoId)
        }
    }

    private data class StartupSnapshot(
        val isLoadingSplash: Boolean,
        val activeSplashStyle: StartupIntroStyle,
        val needsUsernameSetup: Boolean,
        val showWebsiteShutdownNotice: Boolean,
        val splashProgress: Float,
        val activeScriptureIndex: Int
    )

    private fun extractVerseViewLookupNumber(raw: String): Int? {
        if (raw.isBlank()) return null
        val cleaned = raw.trim().uppercase()
            .removePrefix("#")
            .replace(" ", "")
        val digits = when {
            cleaned.startsWith("VV-") -> cleaned.removePrefix("VV-")
            cleaned.startsWith("VV") -> cleaned.removePrefix("VV")
            else -> cleaned
        }
        return digits.toIntOrNull()?.takeIf { it > 0 }
    }

    private fun songNumberMatchRank(song: WorshipSong, lookupNum: Int): Int = when {
        song.isDirectVerseViewSong && song.verseViewNumeric == lookupNum -> 0
        song.numericLabelValue == lookupNum -> 1
        song.verseViewNumeric == lookupNum -> 2
        song.id == lookupNum -> 3
        else -> 4
    }

    private data class SongMetaSnapshot(
        val loaded: Boolean,
        val totalCount: Int,
        val verseViewCount: Int,
        val otherCount: Int,
        val lastVerseViewNumber: Int,
        val firstOtherNumber: Int,
        val lastOtherNumber: Int,
        val languageCounts: Map<SongLanguage, Int>,
        val searchQuery: String,
        val allSongs: List<WorshipSong>
    )

    private data class VideoControlsSnapshot(
        val videosState: VideosUiState,
        val videoSearchQuery: String,
        val selectedVideoCategory: VideoCategory,
        val activePlayerVideo: PrayerVideo?,
        val selectedTabletVideo: PrayerVideo?
    )
}
