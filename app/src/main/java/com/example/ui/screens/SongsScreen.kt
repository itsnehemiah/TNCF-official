package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SongLanguage
import com.example.data.SongScriptMode
import com.example.data.TncfContent
import com.example.data.WorshipSong
import com.example.ui.SongFilter
import com.example.ui.SongsUiState
import com.example.ui.TncfUiState
import com.example.ui.components.LocalParentalGate
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import kotlinx.coroutines.launch

private enum class SongSortMode(val label: String) {
    DEFAULT("Number"),
    TITLE("Title A–Z"),
    VERSEVIEW_FIRST("VV First")
}

private fun isChorusLabel(label: String): Boolean {
    val low = label.lowercase()
    return low.contains("chorus") ||
        low.contains("refrain") ||
        low.contains("pallavi") ||
        label.contains("പല്ലവി")
}

@Composable
fun SongsScreen(
    uiState: TncfUiState,
    onSearchChange: (String) -> Unit,
    onSelectLanguage: (SongLanguage) -> Unit,
    onSelectFilter: (SongFilter) -> Unit,
    onSelectScriptMode: (SongScriptMode) -> Unit,
    onOpenSong: (WorshipSong, Boolean) -> Unit,
    onCloseMobileReader: () -> Unit,
    onStepSong: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleLargeReadingText: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val songsState = uiState.songsState
    val favorites = uiState.preferences.favoriteSongIds
    val scriptMode = uiState.preferences.songScriptMode
    val filteredSongs = songsState.filteredSongs
    val selectedIndex = filteredSongs.indexOfFirst { it.id == songsState.selectedSong?.id }
    var showNumberJump by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletSplit = maxWidth >= 760.dp

        if (isTabletSplit) {
            Row(modifier = Modifier.fillMaxSize()) {
                SongListPane(
                    songsState = songsState,
                    favorites = favorites,
                    scriptMode = scriptMode,
                    isTablet = true,
                    onSearchChange = onSearchChange,
                    onSelectLanguage = onSelectLanguage,
                    onSelectFilter = onSelectFilter,
                    onSelectScriptMode = onSelectScriptMode,
                    onOpenNumberJump = { showNumberJump = true },
                    onSongClick = { song -> onOpenSong(song, false) },
                    onToggleFavorite = onToggleFavorite,
                    modifier = Modifier
                        .width(370.dp)
                        .fillMaxHeight()
                )

                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SongReaderPane(
                    song = songsState.selectedSong,
                    positionIndex = selectedIndex,
                    filteredCount = filteredSongs.size,
                    isFavorite = songsState.selectedSong?.id in favorites,
                    scriptMode = scriptMode,
                    largeReadingText = uiState.preferences.largeReadingText,
                    showBackButton = false,
                    onBack = {},
                    onSelectScriptMode = onSelectScriptMode,
                    onToggleFavorite = { songsState.selectedSong?.let { onToggleFavorite(it.id) } },
                    onToggleLargeReadingText = onToggleLargeReadingText,
                    onPreviousSong = { onStepSong(-1) },
                    onNextSong = { onStepSong(1) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            if (songsState.mobileReaderOpen && songsState.selectedSong != null) {
                BackHandler { onCloseMobileReader() }
                SongReaderPane(
                    song = songsState.selectedSong,
                    positionIndex = selectedIndex,
                    filteredCount = filteredSongs.size,
                    isFavorite = songsState.selectedSong.id in favorites,
                    scriptMode = scriptMode,
                    largeReadingText = uiState.preferences.largeReadingText,
                    showBackButton = true,
                    onBack = onCloseMobileReader,
                    onSelectScriptMode = onSelectScriptMode,
                    onToggleFavorite = { onToggleFavorite(songsState.selectedSong.id) },
                    onToggleLargeReadingText = onToggleLargeReadingText,
                    onPreviousSong = { onStepSong(-1) },
                    onNextSong = { onStepSong(1) },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                SongListPane(
                    songsState = songsState,
                    favorites = favorites,
                    scriptMode = scriptMode,
                    isTablet = false,
                    onSearchChange = onSearchChange,
                    onSelectLanguage = onSelectLanguage,
                    onSelectFilter = onSelectFilter,
                    onSelectScriptMode = onSelectScriptMode,
                    onOpenNumberJump = { showNumberJump = true },
                    onSongClick = { song -> onOpenSong(song, true) },
                    onToggleFavorite = onToggleFavorite,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (showNumberJump) {
            SongNumberJumpDialog(
                allSongs = songsState.allSongs.ifEmpty { filteredSongs },
                onSelectSong = { jumpedSong ->
                    showNumberJump = false
                    onOpenSong(jumpedSong, !isTabletSplit)
                },
                onDismiss = { showNumberJump = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SongListPane(
    songsState: SongsUiState,
    favorites: Set<Int>,
    scriptMode: SongScriptMode,
    isTablet: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectLanguage: (SongLanguage) -> Unit,
    onSelectFilter: (SongFilter) -> Unit,
    onSelectScriptMode: (SongScriptMode) -> Unit,
    onOpenNumberJump: () -> Unit,
    onSongClick: (WorshipSong) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMode by remember { mutableStateOf(SongSortMode.DEFAULT) }
    val showDualScriptToggle = songsState.selectedLanguage in setOf(
        SongLanguage.ALL,
        SongLanguage.MALAYALAM,
        SongLanguage.TAMIL,
        SongLanguage.HINDI,
        SongLanguage.BENGALI
    )
    val displayedSongs = remember(songsState.filteredSongs, sortMode, scriptMode) {
        when (sortMode) {
            SongSortMode.DEFAULT -> songsState.filteredSongs
            SongSortMode.TITLE -> songsState.filteredSongs.sortedBy { song ->
                val title = if (song.hasTranslit && scriptMode == SongScriptMode.MANGLISH && song.altTitle.isNotBlank()) {
                    song.altTitle
                } else {
                    song.title
                }
                title.lowercase()
            }
            SongSortMode.VERSEVIEW_FIRST -> songsState.filteredSongs.sortedWith(
                compareBy<WorshipSong>(
                    { if (it.isDirectVerseViewSong) 0 else if (it.hasVerseViewNumber) 1 else 2 },
                    { it.verseViewNumeric ?: Int.MAX_VALUE },
                    { it.numericLabelValue ?: Int.MAX_VALUE },
                    { it.id }
                )
            )
        }
    }

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "VerseVIEW & TNCF Songs",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (songsState.totalCount > 0) {
                        if (songsState.firstOtherNumber > 0) {
                            "${songsState.totalCount} unique · VV-1–${songsState.lastVerseViewNumber} & #${songsState.firstOtherNumber}–${songsState.lastOtherNumber}"
                        } else {
                            "${songsState.totalCount} unique songs · ${songsState.verseViewCount} VerseVIEW"
                        }
                    } else {
                        "Complete VerseVIEW, Malayalam & English Song Book"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            FilterChip(
                selected = songsState.selectedFilter == SongFilter.FAVORITES,
                onClick = {
                    val next = if (songsState.selectedFilter == SongFilter.FAVORITES) {
                        SongFilter.ALL
                    } else {
                        SongFilter.FAVORITES
                    }
                    onSelectFilter(next)
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (songsState.selectedFilter == SongFilter.FAVORITES) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.Favorite
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("Saved (${favorites.size})") },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("songs_filter_favorites")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = songsState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search VV #, #207629, title, മലയാളം, or lyrics...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (songsState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("songs_clear_search_button")
                        ) {
                            Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .testTag("songs_search_input")
            )

            FilledTonalIconButton(
                onClick = onOpenNumberJump,
                modifier = Modifier
                    .size(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("songs_number_jump_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Dialpad,
                    contentDescription = "Jump to song number"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            item(key = "filter_all") {
                FilterChip(
                    selected = songsState.selectedFilter == SongFilter.ALL,
                    onClick = { onSelectFilter(SongFilter.ALL) },
                    label = { Text("All Books", maxLines = 1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("songs_filter_all")
                )
            }
            item(key = "filter_verseview") {
                val vvLabel = if (songsState.verseViewCount > 0) {
                    "VerseVIEW (${songsState.verseViewCount})"
                } else {
                    "VerseVIEW"
                }
                FilterChip(
                    selected = songsState.selectedFilter == SongFilter.VERSEVIEW,
                    onClick = {
                        val next = if (songsState.selectedFilter == SongFilter.VERSEVIEW) {
                            SongFilter.ALL
                        } else {
                            SongFilter.VERSEVIEW
                        }
                        onSelectFilter(next)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.LibraryMusic,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(vvLabel, maxLines = 1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("songs_filter_verseview")
                )
            }
            item(key = "filter_other") {
                val otherLabel = if (songsState.otherCount > 0) {
                    "Other # (${songsState.otherCount})"
                } else {
                    "Other #"
                }
                FilterChip(
                    selected = songsState.selectedFilter == SongFilter.OTHER,
                    onClick = {
                        val next = if (songsState.selectedFilter == SongFilter.OTHER) {
                            SongFilter.ALL
                        } else {
                            SongFilter.OTHER
                        }
                        onSelectFilter(next)
                    },
                    label = { Text(otherLabel, maxLines = 1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("songs_filter_other")
                )
            }
            item(key = "sort_toggle") {
                FilterChip(
                    selected = sortMode != SongSortMode.DEFAULT,
                    onClick = {
                        val entries = SongSortMode.entries
                        sortMode = entries[(sortMode.ordinal + 1) % entries.size]
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.SortByAlpha,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Sort: ${sortMode.label}", maxLines = 1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("songs_sort_chip")
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(SongLanguage.entries, key = { it.name }) { lang ->
                val count = songsState.languageCounts[lang] ?: 0
                if (lang == SongLanguage.ALL || count > 0) {
                    val chipText = when (lang) {
                        SongLanguage.ALL -> if (count > 0) "All ($count)" else "All"
                        SongLanguage.MALAYALAM -> "മലയാളം & Manglish ($count)"
                        SongLanguage.ENGLISH -> "English ($count)"
                        else -> "${lang.nativeLabel} ($count)"
                    }
                    FilterChip(
                        selected = songsState.selectedLanguage == lang,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(chipText, maxLines = 1) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("songs_lang_${lang.name.lowercase()}")
                    )
                }
            }
        }

        if (showDualScriptToggle) {
            Spacer(modifier = Modifier.height(6.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SongScriptMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = scriptMode == mode,
                        onClick = { onSelectScriptMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = SongScriptMode.entries.size
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("songs_script_${mode.name.lowercase()}")
                    ) {
                        Text(mode.labelFor(songsState.selectedLanguage), maxLines = 1)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        when {
            songsState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Loading VerseVIEW & TNCF Song Book…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            songsState.filteredSongs.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (songsState.selectedFilter == SongFilter.FAVORITES) {
                                "No saved songs yet"
                            } else {
                                "No matching songs found"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                onSearchChange("")
                                onSelectLanguage(SongLanguage.ALL)
                                onSelectFilter(SongFilter.ALL)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Show All Songs")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(displayedSongs, key = { it.id }) { song ->
                        val isSelected = isTablet && songsState.selectedSong?.id == song.id
                        val isFavorite = song.id in favorites
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onSongClick(song) }
                                .testTag("song_row_${song.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isVvBadge = song.displayBadge.startsWith("VV-", ignoreCase = true)
                                Surface(
                                    color = if (isVvBadge) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = song.displayBadge,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isVvBadge) {
                                            MaterialTheme.colorScheme.onSecondary
                                        } else {
                                            MaterialTheme.colorScheme.onPrimary
                                        },
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    val primaryTitle = when {
                                        song.hasTranslit && scriptMode == SongScriptMode.MANGLISH && song.altTitle.isNotBlank() ->
                                            song.altTitle
                                        else -> song.title
                                    }
                                    Text(
                                        text = primaryTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (song.hasTranslit && scriptMode == SongScriptMode.BOTH && song.altTitle.isNotBlank()) {
                                        Text(
                                            text = song.altTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val firstLinePreview = remember(song.id, scriptMode) {
                                        val first = song.stanzas.firstOrNull()
                                        val raw = when {
                                            first == null -> ""
                                            song.hasTranslit && scriptMode == SongScriptMode.MANGLISH && first.translit.isNotBlank() ->
                                                first.translit
                                            else -> first.text
                                        }
                                        raw.lineSequence()
                                            .map { it.trim() }
                                            .firstOrNull { it.isNotEmpty() }
                                            .orEmpty()
                                    }
                                    if (firstLinePreview.isNotBlank() && firstLinePreview != primaryTitle) {
                                        Text(
                                            text = firstLinePreview,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${song.language.label} · ${song.book}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (song.hasVerseViewNumber && !isVvBadge) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = song.verseViewNumber,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { onToggleFavorite(song.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("song_fav_${song.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (isFavorite) "Remove favorite" else "Save song",
                                        tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SongReaderPane(
    song: WorshipSong?,
    positionIndex: Int,
    filteredCount: Int,
    isFavorite: Boolean,
    scriptMode: SongScriptMode,
    largeReadingText: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onSelectScriptMode: (SongScriptMode) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLargeReadingText: (Boolean) -> Unit,
    onPreviousSong: () -> Unit,
    onNextSong: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    val readerListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showStageDialog by remember { mutableStateOf(false) }
    var stageStartStanza by remember { mutableIntStateOf(0) }

    if (song == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Select a song to view lyrics",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LaunchedEffect(song.id) {
        readerListState.scrollToItem(0)
        stageStartStanza = 0
    }

    val primaryFontSize = if (largeReadingText) 20.sp else 17.sp
    val primaryLineHeight = if (largeReadingText) 31.sp else 26.sp
    val secondaryFontSize = if (largeReadingText) 17.5.sp else 15.sp
    val secondaryLineHeight = if (largeReadingText) 27.sp else 23.sp

    val displayHeaderTitle = if (song.hasTranslit && scriptMode == SongScriptMode.MANGLISH && song.altTitle.isNotBlank()) {
        song.altTitle
    } else {
        song.title
    }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("song_reader_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to song list"
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = song.displayBadge,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = displayHeaderTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showStageDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("song_reader_stage_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fullscreen,
                            contentDescription = "Open Stage View slides",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }

                    IconButton(
                        onClick = { onToggleLargeReadingText(!largeReadingText) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FormatSize,
                            contentDescription = "Toggle larger lyrics",
                            tint = if (largeReadingText) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("song_reader_fav_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove favorite" else "Save song",
                            tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                append("${song.displayBadge} — ${song.title}")
                                if (song.altTitle.isNotBlank()) append(" (${song.altTitle})")
                                append("\n${song.language.label} · ${song.book}")
                                if (song.hasVerseViewNumber) append(" · ${song.verseViewLabel} (${song.verseViewNumber})")
                                append("\n\n")
                                song.stanzas.forEach { stanza ->
                                    append("[${stanza.label}]\n")
                                    if (!song.hasTranslit) {
                                        append("${stanza.text}\n")
                                    } else {
                                        if (scriptMode != SongScriptMode.MANGLISH) append("${stanza.text}\n")
                                        if (scriptMode != SongScriptMode.MALAYALAM && stanza.translit.isNotBlank()) {
                                            append("${stanza.translit}\n")
                                        }
                                    }
                                    append("\n")
                                }
                                append("${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME})")
                            }
                            requestParentalGate("the share menu") {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Song"))
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("song_reader_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share song lyrics"
                        )
                    }
                }
            }
        }

        if (showBackButton && song.hasTranslit) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SongScriptMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = scriptMode == mode,
                            onClick = { onSelectScriptMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = SongScriptMode.entries.size
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(mode.labelFor(song.language), maxLines = 1)
                        }
                    }
                }
            }
        }

        if (song.stanzas.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(song.stanzas) { idx, st ->
                    val isChorus = isChorusLabel(st.label)
                    Surface(
                        color = if (isChorus) {
                            LuminousGold.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isChorus) LuminousGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                stageStartStanza = idx
                                coroutineScope.launch {
                                    // +1 because index 0 is the song header card
                                    readerListState.animateScrollToItem(idx + 1)
                                }
                            }
                            .testTag("song_stanza_jump_$idx")
                    ) {
                        Text(
                            text = st.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isChorus) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isChorus) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            state = readerListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${song.language.label} · ${song.book}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (song.hasVerseViewNumber) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("song_reader_verseview_badge")
                                ) {
                                    Text(
                                        text = song.verseViewLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (!song.hasTranslit || scriptMode != SongScriptMode.MANGLISH) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = if (!song.hasTranslit) PlayfairDisplayFamily else MaterialTheme.typography.headlineMedium.fontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (song.altTitle.isNotBlank() && (!song.hasTranslit || scriptMode != SongScriptMode.MALAYALAM)) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = song.altTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlayfairDisplayFamily
                                ),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (song.author.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Author: ${song.author}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            itemsIndexed(song.stanzas) { stanzaIdx, stanza ->
                val isChorus = isChorusLabel(stanza.label)
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChorus) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isChorus) 1.5.dp else 1.dp,
                        color = if (isChorus) LuminousGold.copy(alpha = 0.72f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .clickable {
                            stageStartStanza = stanzaIdx
                            showStageDialog = true
                        }
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Surface(
                            color = if (isChorus) {
                                LuminousGold.copy(alpha = 0.28f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = stanza.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isChorus) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isChorus) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        if (!song.hasTranslit || stanza.translit.isBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stanza.text,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = primaryFontSize,
                                    lineHeight = primaryLineHeight,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            if (scriptMode != SongScriptMode.MANGLISH) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stanza.text,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = primaryFontSize,
                                        lineHeight = primaryLineHeight,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (scriptMode == SongScriptMode.BOTH) {
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(modifier = Modifier.height(10.dp))
                            } else if (scriptMode == SongScriptMode.MANGLISH) {
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (scriptMode != SongScriptMode.MALAYALAM) {
                                Text(
                                    text = stanza.translit,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = secondaryFontSize,
                                        lineHeight = secondaryLineHeight,
                                        fontStyle = if (scriptMode == SongScriptMode.BOTH) FontStyle.Italic else FontStyle.Normal
                                    ),
                                    color = if (scriptMode == SongScriptMode.BOTH) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviousSong,
                    enabled = positionIndex > 0,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("song_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Prev")
                }

                Text(
                    text = if (positionIndex >= 0 && filteredCount > 0) {
                        "${positionIndex + 1} / $filteredCount"
                    } else {
                        song.displayBadge
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onNextSong,
                    enabled = positionIndex in 0 until (filteredCount - 1),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("song_next_button")
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }

    if (showStageDialog) {
        SongPresentationDialog(
            song = song,
            initialStanzaIndex = stageStartStanza,
            scriptMode = scriptMode,
            onDismiss = { showStageDialog = false }
        )
    }
}
