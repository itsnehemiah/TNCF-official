package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import java.io.File
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.BibleBook
import com.example.data.BibleChapterItem
import com.example.data.BibleIllustration
import com.example.data.BibleTranslation
import com.example.data.NivBibleCatalog
import com.example.data.PicturesBibleCatalog
import com.example.data.Testament
import com.example.ui.BibleChapterContentState
import com.example.ui.BibleUiState
import com.example.ui.TncfUiState
import com.example.ui.components.LocalParentalGate
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    uiState: TncfUiState,
    onSelectTestament: (Testament) -> Unit,
    onBookSearchChange: (String) -> Unit,
    onLoadChapter: (BibleBook, Int) -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onToggleLargeReadingText: (Boolean) -> Unit,
    onSelectTranslation: (BibleTranslation) -> Unit = {},
    onOpenVersePictureBook: (Int?) -> Unit = {},
    onSelectPictureBookVerse: (Int) -> Unit = {},
    onCloseVersePictureBook: () -> Unit = {},
    onGenerateVersePicture: (Boolean) -> Unit = {},
    onDeleteVersePicture: () -> Unit = {},
    onPreviousPictureVerse: () -> Unit = {},
    onNextPictureVerse: () -> Unit = {},
    versePictureKeyFor: (String, Int, Int) -> String = { bookId, ch, v -> "${bookId}_${ch}_$v" },
    modifier: Modifier = Modifier
) {
    val bible = uiState.bibleState
    val picturesBibleEnabled = uiState.preferences.picturesBibleEnabled
    var showMobilePickerSheet by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletSplit = maxWidth >= 760.dp

        if (isTabletSplit) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left Books & Chapter Browser Pane
                BibleBooksSidebar(
                    bible = bible,
                    picturesBibleEnabled = picturesBibleEnabled,
                    onSelectTranslation = onSelectTranslation,
                    onSelectTestament = onSelectTestament,
                    onBookSearchChange = onBookSearchChange,
                    onSelectBook = { book ->
                        val targetChapter = if (book.id == bible.currentBook.id) bible.currentChapter else 1
                        onLoadChapter(book, targetChapter)
                    },
                    onSelectChapter = { ch -> onLoadChapter(bible.currentBook, ch) },
                    modifier = Modifier
                        .width(310.dp)
                        .fillMaxHeight()
                )

                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Right Chapter Reader Pane
                BibleChapterReaderPane(
                    bible = bible,
                    largeReadingText = uiState.preferences.largeReadingText,
                    picturesBibleEnabled = picturesBibleEnabled,
                    isTablet = true,
                    onSelectTranslation = onSelectTranslation,
                    onOpenBookPicker = { },
                    onSelectChapter = { ch -> onLoadChapter(bible.currentBook, ch) },
                    onPreviousChapter = onPreviousChapter,
                    onNextChapter = onNextChapter,
                    onToggleLargeReadingText = onToggleLargeReadingText,
                    onOpenVersePictureBook = onOpenVersePictureBook,
                    versePictureKeyFor = versePictureKeyFor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            // Mobile Single-Pane Reader + Modal Book/Chapter Sheet
            BibleChapterReaderPane(
                bible = bible,
                largeReadingText = uiState.preferences.largeReadingText,
                picturesBibleEnabled = picturesBibleEnabled,
                isTablet = false,
                onSelectTranslation = onSelectTranslation,
                onOpenBookPicker = { showMobilePickerSheet = true },
                onSelectChapter = { ch -> onLoadChapter(bible.currentBook, ch) },
                onPreviousChapter = onPreviousChapter,
                onNextChapter = onNextChapter,
                onToggleLargeReadingText = onToggleLargeReadingText,
                onOpenVersePictureBook = onOpenVersePictureBook,
                versePictureKeyFor = versePictureKeyFor,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    val activePictureVerse = bible.activePictureVerseNumber
    val readyContent = bible.chapterContent as? BibleChapterContentState.Ready
    if (activePictureVerse != null && readyContent != null) {
        val verses = remember(readyContent.items) {
            readyContent.items.filterIsInstance<BibleChapterItem.Verse>()
        }
        val activeIdx = verses.indexOfFirst { it.number == activePictureVerse }
        val isVeryFirstVerse = bible.currentBook.id == NivBibleCatalog.books.first().id &&
            bible.currentChapter == 1 && activeIdx <= 0
        val isVeryLastVerse = bible.currentBook.id == NivBibleCatalog.books.last().id &&
            bible.currentChapter == bible.currentBook.chapters && activeIdx >= verses.lastIndex
        VersePictureBookDialog(
            book = bible.currentBook,
            chapter = bible.currentChapter,
            translation = bible.translation,
            verses = verses,
            activeVerseNumber = activePictureVerse,
            pictureState = bible.versePictureState,
            savedKeys = bible.savedVersePictureKeys,
            largeReadingText = uiState.preferences.largeReadingText,
            onSelectVerse = onSelectPictureBookVerse,
            onGeneratePicture = onGenerateVersePicture,
            onDeletePicture = onDeleteVersePicture,
            onPreviousVerse = onPreviousPictureVerse,
            onNextVerse = onNextPictureVerse,
            canGoPrevious = !isVeryFirstVerse,
            canGoNext = !isVeryLastVerse,
            keyForVerse = { verseNum -> versePictureKeyFor(bible.currentBook.id, bible.currentChapter, verseNum) },
            onDismiss = onCloseVersePictureBook
        )
    }

    if (showMobilePickerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMobilePickerSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            BibleBooksSidebar(
                bible = bible,
                picturesBibleEnabled = picturesBibleEnabled,
                onSelectTranslation = onSelectTranslation,
                onSelectTestament = onSelectTestament,
                onBookSearchChange = onBookSearchChange,
                onSelectBook = { book ->
                    val targetChapter = if (book.id == bible.currentBook.id) bible.currentChapter else 1
                    onLoadChapter(book, targetChapter)
                },
                onSelectChapter = { ch ->
                    onLoadChapter(bible.currentBook, ch)
                    showMobilePickerSheet = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
                    .navigationBarsPadding()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun BibleBooksSidebar(
    bible: BibleUiState,
    picturesBibleEnabled: Boolean,
    onSelectTranslation: (BibleTranslation) -> Unit,
    onSelectTestament: (Testament) -> Unit,
    onBookSearchChange: (String) -> Unit,
    onSelectBook: (BibleBook) -> Unit,
    onSelectChapter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val translation = bible.translation
    val query = bible.bookSearchQuery.trim()
    val filteredBooks = remember(bible.selectedTestament, query) {
        NivBibleCatalog.books.filter { book ->
            val matchesTestament = bible.selectedTestament == Testament.ALL ||
                book.testament == bible.selectedTestament
            val matchesQuery = query.isEmpty() ||
                book.name.contains(query, ignoreCase = true) ||
                book.malayalamName.contains(query, ignoreCase = true)
            matchesTestament && matchesQuery
        }
    }
    val chapterRowState = rememberLazyListState()
    val bookListState = rememberLazyListState()

    LaunchedEffect(bible.currentBook.id, bible.currentChapter) {
        val chIndex = (bible.currentChapter - 1).coerceIn(0, (bible.currentBook.chapters - 1).coerceAtLeast(0))
        chapterRowState.scrollToItem(chIndex)
    }

    LaunchedEffect(bible.currentBook.id, filteredBooks) {
        val bookIndex = filteredBooks.indexOfFirst { it.id == bible.currentBook.id }
        if (bookIndex >= 0) {
            bookListState.scrollToItem(bookIndex)
        }
    }

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = if (picturesBibleEnabled) {
                "Pictures Bible · ${translation.badge}"
            } else {
                "Holy Bible · ${translation.badge}"
            },
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = if (translation == BibleTranslation.MAL1910) {
                "66 Books · സത്യവേദപുസ്തകം 1910 (Public Domain)"
            } else if (picturesBibleEnabled) {
                "66 Illustrated Books · Offline BSB"
            } else {
                "66 Books · Offline Berean Standard Bible"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            BibleTranslation.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = translation == option,
                    onClick = { onSelectTranslation(option) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = BibleTranslation.entries.size
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bible_sidebar_lang_${option.name.lowercase()}")
                ) {
                    Text(option.shortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = bible.bookSearchQuery,
            onValueChange = onBookSearchChange,
            placeholder = { Text("Find book (e.g. Psalms, John)") },
            leadingIcon = {
                Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
            },
            trailingIcon = {
                if (bible.bookSearchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onBookSearchChange("") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bible_book_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(Testament.entries, key = { it.name }) { testament ->
                FilterChip(
                    selected = bible.selectedTestament == testament,
                    onClick = { onSelectTestament(testament) },
                    label = { Text(testament.label) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bible_testament_${testament.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick chapter picker for the active book
        Text(
            text = "${bible.currentBook.name} Chapters",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(
            state = chapterRowState,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((1..bible.currentBook.chapters).toList(), key = { it }) { ch ->
                val selected = ch == bible.currentChapter
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectChapter(ch) }
                        .testTag("bible_chapter_chip_$ch")
                ) {
                    Text(
                        text = "$ch",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            state = bookListState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filteredBooks, key = { it.id }) { book ->
                val isSelected = book.id == bible.currentBook.id
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onSelectBook(book) }
                        .testTag("bible_book_${book.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (picturesBibleEnabled) {
                                val thumbRes = PicturesBibleCatalog.thumbnailForBook(book.id)
                                val previewPainter = if (LocalInspectionMode.current) {
                                    painterResource(thumbRes)
                                } else {
                                    null
                                }
                                AsyncImage(
                                    model = thumbRes,
                                    contentDescription = "${book.name} illustration preview",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 40.dp, height = 28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Column {
                                Text(
                                    text = book.displayName(translation),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (translation == BibleTranslation.MAL1910) {
                                    Text(
                                        text = book.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${book.chapters} ch",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BibleChapterReaderPane(
    bible: BibleUiState,
    largeReadingText: Boolean,
    picturesBibleEnabled: Boolean,
    isTablet: Boolean,
    onSelectTranslation: (BibleTranslation) -> Unit,
    onOpenBookPicker: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onToggleLargeReadingText: (Boolean) -> Unit,
    onOpenVersePictureBook: (Int?) -> Unit,
    versePictureKeyFor: (String, Int, Int) -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    val translation = bible.translation
    val currentBook = bible.currentBook
    val currentBookTitle = currentBook.displayName(translation)
    val currentChapter = bible.currentChapter
    val isFirstChapter = currentBook.id == NivBibleCatalog.books.first().id && currentChapter == 1
    val isLastChapter = currentBook.id == NivBibleCatalog.books.last().id && currentChapter == currentBook.chapters
    val activeIllustration = remember(currentBook.id, currentChapter) {
        PicturesBibleCatalog.illustrationFor(currentBook, currentChapter)
    }
    var showFullscreenArtwork by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Reader Top Toolbar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isTablet) 24.dp else 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (isTablet) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$currentBookTitle $currentChapter",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlayfairDisplayFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = translation.fullLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenBookPicker,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .minimumInteractiveComponentSize()
                                .testTag("bible_open_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$currentBookTitle $currentChapter",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (picturesBibleEnabled && bible.chapterContent is BibleChapterContentState.Ready) {
                            IconButton(
                                onClick = { onOpenVersePictureBook(null) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("bible_open_picture_book_toolbar_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = "Open verse-by-verse Picture Book",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        IconButton(
                            onClick = { onToggleLargeReadingText(!largeReadingText) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bible_font_size_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FormatSize,
                                contentDescription = "Toggle larger Bible text",
                                tint = if (largeReadingText) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        if (bible.chapterContent is BibleChapterContentState.Ready) {
                            val ready = bible.chapterContent
                            IconButton(
                                onClick = {
                                    val excerpt = ready.items
                                        .filterIsInstance<BibleChapterItem.Verse>()
                                        .take(5)
                                        .joinToString("\n") { "${it.number} ${it.text}" }
                                    val shareText = "$currentBookTitle $currentChapter (${translation.badge})\n\n$excerpt\n\n${translation.copyrightNotice}"
                                    requestParentalGate("the share menu") {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Bible Passage"))
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("bible_share_chapter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share chapter"
                                )
                            }
                        }
                    }
                }

                // Public-domain English (BSB) vs Malayalam (1910) switcher
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    BibleTranslation.entries.forEachIndexed { index, option ->
                        SegmentedButton(
                            selected = translation == option,
                            onClick = { onSelectTranslation(option) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = BibleTranslation.entries.size
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bible_lang_${option.name.lowercase()}")
                        ) {
                            Text(option.shortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Chapter quick switcher bar on mobile
        if (!isTablet) {
            val mobileChapterRowState = rememberLazyListState()
            LaunchedEffect(currentBook.id, currentChapter) {
                val chIndex = (currentChapter - 1).coerceIn(0, (currentBook.chapters - 1).coerceAtLeast(0))
                mobileChapterRowState.scrollToItem(chIndex)
            }
            LazyRow(
                state = mobileChapterRowState,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items((1..currentBook.chapters).toList(), key = { it }) { ch ->
                    val selected = ch == currentChapter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectChapter(ch) },
                        label = { Text("Ch $ch") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Chapter Content Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val content = bible.chapterContent) {
                is BibleChapterContentState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Loading $currentBookTitle $currentChapter (${translation.badge})…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is BibleChapterContentState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = content.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { onSelectChapter(currentChapter) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Retry")
                                    }
                                    Button(
                                        onClick = {
                                            requestParentalGate("an external Bible website") {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(content.webUrl))
                                                context.startActivity(intent)
                                            }
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.OpenInBrowser,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Open Online")
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { onSelectChapter(currentChapter) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("bible_retry_chapter_button")
                                    ) {
                                        Text("Retry")
                                    }
                                }
                            }
                        }
                    }
                }

                is BibleChapterContentState.Ready -> {
                    val isMalayalam = translation == BibleTranslation.MAL1910
                    val verseFontSize = when {
                        isMalayalam && largeReadingText -> 18.sp
                        isMalayalam -> 15.5.sp
                        largeReadingText -> 18.5.sp
                        else -> 16.sp
                    }
                    val verseLineHeight = when {
                        isMalayalam && largeReadingText -> 32.sp
                        isMalayalam -> 28.sp
                        largeReadingText -> 29.sp
                        else -> 25.5.sp
                    }
                    val headingFontFamily = if (isMalayalam) FontFamily.Default else PlayfairDisplayFamily
                    val versesListState = rememberLazyListState()
                    LaunchedEffect(currentBook.id, currentChapter, translation) {
                        versesListState.scrollToItem(0)
                    }

                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = if (isTablet) 24.dp else 12.dp, vertical = 12.dp)
                    ) {
                    LazyColumn(
                        state = versesListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = if (isTablet) 28.dp else 18.dp,
                            vertical = 18.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(if (isMalayalam) 12.dp else 10.dp)
                    ) {
                        item {
                            Text(
                                text = "$currentBookTitle · Chapter $currentChapter",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = headingFontFamily,
                                    lineHeight = if (isMalayalam) 40.sp else 36.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (picturesBibleEnabled) {
                                    "Pictures Bible · ${translation.fullLabel}"
                                } else {
                                    "Holy Bible · ${translation.fullLabel}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        if (picturesBibleEnabled) {
                            item(key = "pictures_bible_card_${currentBook.id}_$currentChapter") {
                                PicturesBibleIllustrationCard(
                                    illustration = activeIllustration,
                                    referenceLabel = "$currentBookTitle $currentChapter",
                                    savedPicturesCount = bible.savedVersePictureKeys.size,
                                    onClick = { showFullscreenArtwork = true },
                                    onOpenVerseBook = { onOpenVersePictureBook(null) }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }

                        items(content.items) { item ->
                            when (item) {
                                is BibleChapterItem.Heading -> {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = headingFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                                    )
                                }

                                is BibleChapterItem.Verse -> {
                                    val verseText = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = MaterialTheme.colorScheme.secondary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = if (largeReadingText) 14.sp else 12.sp
                                            )
                                        ) {
                                            append("${item.number}  ")
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        ) {
                                            append(item.text)
                                        }
                                    }
                                    if (picturesBibleEnabled) {
                                        val verseKey = versePictureKeyFor(
                                            currentBook.id,
                                            currentChapter,
                                            item.number
                                        )
                                        val isSaved = verseKey in bible.savedVersePictureKeys
                                        val savedFile = remember(verseKey, isSaved) {
                                            if (isSaved) {
                                                File(context.filesDir, "verse_pictures/$verseKey.jpg")
                                                    .takeIf { it.exists() && it.length() > 0L }
                                            } else {
                                                null
                                            }
                                        }
                                        val verseIllustration = remember(currentBook.id, currentChapter, item.number, item.text) {
                                            PicturesBibleCatalog.illustrationForVerse(
                                                book = currentBook,
                                                chapter = currentChapter,
                                                verseNumber = item.number,
                                                verseText = item.text
                                            )
                                        }
                                        val previewPainter = if (LocalInspectionMode.current) {
                                            painterResource(verseIllustration.drawableRes)
                                        } else {
                                            null
                                        }
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSaved) {
                                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerLow
                                                }
                                            ),
                                            border = BorderStroke(
                                                width = if (isSaved) 1.4.dp else 1.dp,
                                                color = if (isSaved) {
                                                    LuminousGold
                                                } else {
                                                    MaterialTheme.colorScheme.outlineVariant
                                                }
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onOpenVersePictureBook(item.number) }
                                                .testTag("bible_verse_${item.number}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(width = 104.dp, height = 74.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                ) {
                                                    AsyncImage(
                                                        model = savedFile ?: verseIllustration.drawableRes,
                                                        contentDescription = "${verseIllustration.sceneTitle} for $currentBookTitle $currentChapter:${item.number}",
                                                        placeholder = previewPainter,
                                                        error = previewPainter,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    if (isSaved) {
                                                        Surface(
                                                            color = LuminousGold,
                                                            shape = CircleShape,
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(4.dp)
                                                                .size(20.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    imageVector = Icons.Filled.AutoAwesome,
                                                                    contentDescription = "Custom painted illustration",
                                                                    tint = DeepSanctuaryNavy,
                                                                    modifier = Modifier.size(12.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = if (isSaved) {
                                                                "Custom Art · $currentChapter:${item.number}"
                                                            } else {
                                                                verseIllustration.sceneTitle
                                                            },
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = MaterialTheme.colorScheme.secondary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Icon(
                                                            imageVector = if (isSaved) {
                                                                Icons.Filled.AutoAwesome
                                                            } else {
                                                                Icons.Outlined.AutoAwesome
                                                            },
                                                            contentDescription = null,
                                                            tint = if (isSaved) {
                                                                LuminousGold
                                                            } else {
                                                                MaterialTheme.colorScheme.outline
                                                            },
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = verseText,
                                                        style = MaterialTheme.typography.bodyLarge.copy(
                                                            fontSize = verseFontSize,
                                                            lineHeight = verseLineHeight
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = verseText,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = verseFontSize,
                                                lineHeight = verseLineHeight
                                            ),
                                            modifier = Modifier.testTag("bible_verse_${item.number}")
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = translation.copyrightNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    }
                }
            }
        }

        // Bottom Prev / Next Chapter Bar
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isTablet) 24.dp else 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviousChapter,
                    enabled = !isFirstChapter,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bible_prev_chapter_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Previous")
                }

                Text(
                    text = "$currentBookTitle $currentChapter / ${currentBook.chapters}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Button(
                    onClick = onNextChapter,
                    enabled = !isLastChapter,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bible_next_chapter_button")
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

    if (showFullscreenArtwork) {
        PicturesBibleLightboxDialog(
            illustration = activeIllustration,
            referenceLabel = "${currentBook.name} $currentChapter",
            onDismiss = { showFullscreenArtwork = false }
        )
    }
}

@Composable
private fun PicturesBibleIllustrationCard(
    illustration: BibleIllustration,
    referenceLabel: String,
    savedPicturesCount: Int,
    onClick: () -> Unit,
    onOpenVerseBook: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(illustration.drawableRes)
    } else {
        null
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("bible_picture_card")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                AsyncImage(
                    model = illustration.drawableRes,
                    contentDescription = "${illustration.sceneTitle} illustration for $referenceLabel",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    DeepSanctuaryNavy.copy(alpha = 0.65f)
                                )
                            )
                        )
                )

                Surface(
                    color = LuminousGold,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = illustration.sectionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepSanctuaryNavy
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = DeepSanctuaryNavy.copy(alpha = 0.74f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Fullscreen,
                            contentDescription = "Expand Bible picture",
                            tint = SoftIvory,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = illustration.sceneTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        color = SoftIvory
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = illustration.caption,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (savedPicturesCount > 0) {
                            "$savedPicturesCount verse picture${if (savedPicturesCount == 1) "" else "s"} saved"
                        } else {
                            "Tap any verse to paint it"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onOpenVerseBook,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bible_open_verse_picture_book_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Picture Book")
                    }
                }
            }
        }
    }
}

@Composable
private fun PicturesBibleLightboxDialog(
    illustration: BibleIllustration,
    referenceLabel: String,
    onDismiss: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(illustration.drawableRes)
    } else {
        null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepSanctuaryNavy.copy(alpha = 0.96f))
                .clickable(onClick = onDismiss)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .testTag("bible_picture_lightbox_close")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Close picture",
                    tint = SoftIvory
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) { }
            ) {
                AsyncImage(
                    model = illustration.drawableRes,
                    contentDescription = "${illustration.sceneTitle} full illustration",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                )

                Text(
                    text = "$referenceLabel · ${illustration.sceneTitle}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        color = LuminousGold
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = illustration.caption,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = SoftIvory.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
