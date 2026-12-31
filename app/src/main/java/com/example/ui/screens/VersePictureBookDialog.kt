package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.BibleBook
import com.example.data.BibleChapterItem
import com.example.data.BibleIllustration
import com.example.data.BibleTranslation
import com.example.data.PicturesBibleCatalog
import com.example.ui.VersePictureUiState
import com.example.ui.components.LocalParentalGate
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory
import java.io.File

@Composable
fun VersePictureBookDialog(
    book: BibleBook,
    chapter: Int,
    translation: BibleTranslation,
    verses: List<BibleChapterItem.Verse>,
    activeVerseNumber: Int,
    pictureState: VersePictureUiState,
    savedKeys: Set<String>,
    largeReadingText: Boolean,
    onSelectVerse: (Int) -> Unit,
    onGeneratePicture: (forceRegenerate: Boolean) -> Unit,
    onDeletePicture: () -> Unit,
    onPreviousVerse: () -> Unit,
    onNextVerse: () -> Unit,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    keyForVerse: (Int) -> String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    val bookTitle = book.displayName(translation)
    val activeIndex = verses.indexOfFirst { it.number == activeVerseNumber }.coerceAtLeast(0)
    val activeVerse = verses.getOrNull(activeIndex)
    val activeCuratedIllustration = remember(book.id, chapter, activeVerse?.number, activeVerse?.text) {
        PicturesBibleCatalog.illustrationForVerse(
            book = book,
            chapter = chapter,
            verseNumber = activeVerse?.number ?: activeVerseNumber,
            verseText = activeVerse?.text.orEmpty()
        )
    }
    var fullscreenFile by remember { mutableStateOf<Pair<File, Long>?>(null) }
    var fullscreenCurated by remember { mutableStateOf<BibleIllustration?>(null) }

    val verseRowState = rememberLazyListState()
    LaunchedEffect(activeIndex, book.id, chapter) {
        if (verses.isNotEmpty()) {
            verseRowState.animateScrollToItem(activeIndex)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Storybook Header Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("verse_book_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Close Picture Book"
                                )
                            }
                            Column(modifier = Modifier.padding(start = 2.dp)) {
                                Text(
                                    text = "$bookTitle $chapter:${activeVerse?.number ?: activeVerseNumber}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = PlayfairDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Picture Book · ${translation.badge} · ${savedKeys.size} saved",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (activeVerse != null) {
                            IconButton(
                                onClick = {
                                    val shareText = "$bookTitle $chapter:${activeVerse.number} (${translation.badge})\n\n\"${activeVerse.text}\"\n\n${translation.copyrightNotice}"
                                    requestParentalGate("the share menu") {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(intent, "Share Bible Verse")
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("verse_book_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share verse"
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Storybook Page Content
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Main 16:9 Illustration Page Card
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = BorderStroke(1.2.dp, LuminousGold.copy(alpha = 0.72f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                                ) {
                                    AnimatedContent(
                                        targetState = pictureState,
                                        transitionSpec = {
                                            fadeIn(tween(260)) togetherWith fadeOut(tween(180))
                                        },
                                        label = "verse_picture_state"
                                    ) { state ->
                                        when (state) {
                                            is VersePictureUiState.Success -> {
                                                VersePictureCanvas(
                                                    file = state.file,
                                                    version = state.version,
                                                    fromCache = state.fromCache,
                                                    contentDescription = "Illustration for $bookTitle $chapter:${activeVerse?.number ?: activeVerseNumber}",
                                                    onExpand = { fullscreenFile = state.file to state.version }
                                                )
                                            }

                                            is VersePictureUiState.Loading -> {
                                                VersePictureShimmerPlaceholder(
                                                    reference = "$bookTitle $chapter:${activeVerse?.number ?: activeVerseNumber}"
                                                )
                                            }

                                            is VersePictureUiState.Error -> {
                                                VersePictureErrorCanvas(
                                                    message = state.message,
                                                    onRetry = { onGeneratePicture(true) }
                                                )
                                            }

                                            is VersePictureUiState.Idle -> {
                                                VersePictureCuratedCanvas(
                                                    illustration = activeCuratedIllustration,
                                                    reference = "$bookTitle $chapter:${activeVerse?.number ?: activeVerseNumber}",
                                                    onExpand = { fullscreenCurated = activeCuratedIllustration }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Action Strip beneath the 16:9 frame
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    when (pictureState) {
                                        is VersePictureUiState.Success -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Image,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = if (pictureState.fromCache) {
                                                        "Saved offline"
                                                    } else {
                                                        "Painted & saved"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                TextButton(
                                                    onClick = { onGeneratePicture(true) },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("verse_book_regenerate_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Refresh,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Repaint")
                                                }
                                                IconButton(
                                                    onClick = onDeletePicture,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("verse_book_delete_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.DeleteOutline,
                                                        contentDescription = "Remove saved illustration",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        is VersePictureUiState.Loading -> {
                                            Text(
                                                text = "Creating a calm, family-friendly oil painting…",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontStyle = FontStyle.Italic
                                                ),
                                                color = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }

                                        is VersePictureUiState.Error -> {
                                            Text(
                                                text = "Tap Retry above to try painting again.",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }

                                        is VersePictureUiState.Idle -> {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(vertical = 4.dp, horizontal = 2.dp)
                                            ) {
                                                Text(
                                                    text = activeCuratedIllustration.sceneTitle,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = activeCuratedIllustration.caption,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontStyle = FontStyle.Italic
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(
                                                onClick = { onGeneratePicture(false) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("verse_book_paint_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AutoAwesome,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Paint AI", maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Storybook Verse Text Card
                        if (activeVerse != null) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "Verse ${activeVerse.number} of ${verses.size}",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = book.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Text(
                                        text = activeVerse.text,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = if (translation == BibleTranslation.BSB) {
                                                PlayfairDisplayFamily
                                            } else {
                                                MaterialTheme.typography.bodyLarge.fontFamily
                                            },
                                            fontSize = if (largeReadingText) 23.sp else 20.sp,
                                            lineHeight = if (largeReadingText) 35.sp else 31.sp,
                                            fontWeight = FontWeight.Normal
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("verse_book_active_text")
                                    )

                                    Text(
                                        text = "— $bookTitle $chapter:${activeVerse.number} (${translation.badge})",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        // Quick Verse Selector Strip
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Jump to any verse in Chapter $chapter",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(
                                state = verseRowState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                itemsIndexed(
                                    items = verses,
                                    key = { _, v -> "${book.id}_${chapter}_${v.number}" }
                                ) { _, v ->
                                    val isSelected = v.number == activeVerseNumber
                                    val hasPicture = keyForVerse(v.number) in savedKeys
                                    Surface(
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            hasPicture -> MaterialTheme.colorScheme.secondaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                        border = BorderStroke(
                                            width = if (hasPicture && !isSelected) 1.2.dp else 1.dp,
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                hasPicture -> LuminousGold
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            }
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSelectVerse(v.number) }
                                            .testTag("verse_book_chip_${v.number}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            if (hasPicture) {
                                                Icon(
                                                    imageVector = Icons.Filled.AutoAwesome,
                                                    contentDescription = "Illustration saved",
                                                    tint = if (isSelected) LuminousGold else MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            Text(
                                                text = "${v.number}",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    hasPicture -> MaterialTheme.colorScheme.onSecondaryContainer
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Page-Turn Controls
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPreviousVerse,
                            enabled = canGoPrevious,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("verse_book_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Prev Verse")
                        }

                        Text(
                            text = "$chapter:${activeVerse?.number ?: activeVerseNumber}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onNextVerse,
                            enabled = canGoNext,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("verse_book_next_button")
                        ) {
                            Text("Next Verse")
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
        }
    }

    val zoomTarget = fullscreenFile
    if (zoomTarget != null) {
        Dialog(
            onDismissRequest = { fullscreenFile = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepSanctuaryNavy.copy(alpha = 0.96f))
                    .clickable { fullscreenFile = null }
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { fullscreenFile = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .minimumInteractiveComponentSize()
                        .testTag("verse_book_zoom_close")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close fullscreen artwork",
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
                    val req = ImageRequest.Builder(context)
                        .data(zoomTarget.first)
                        .memoryCacheKey("${zoomTarget.first.absolutePath}_${zoomTarget.second}")
                        .diskCacheKey("${zoomTarget.first.absolutePath}_${zoomTarget.second}")
                        .crossfade(true)
                        .build()
                    AsyncImage(
                        model = req,
                        contentDescription = "Fullscreen verse illustration",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    if (activeVerse != null) {
                        Text(
                            text = "$bookTitle $chapter:${activeVerse.number}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                color = LuminousGold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = activeVerse.text,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = SoftIvory.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    val zoomCurated = fullscreenCurated
    if (zoomCurated != null) {
        Dialog(
            onDismissRequest = { fullscreenCurated = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(zoomCurated.drawableRes)
            } else {
                null
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepSanctuaryNavy.copy(alpha = 0.96f))
                    .clickable { fullscreenCurated = null }
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { fullscreenCurated = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .minimumInteractiveComponentSize()
                        .testTag("verse_book_curated_zoom_close")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close fullscreen picture",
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
                        model = zoomCurated.drawableRes,
                        contentDescription = "${zoomCurated.sceneTitle} illustration",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Text(
                        text = "$bookTitle $chapter:${activeVerse?.number ?: activeVerseNumber} · ${zoomCurated.sceneTitle}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            color = LuminousGold
                        ),
                        textAlign = TextAlign.Center
                    )
                    if (activeVerse != null) {
                        Text(
                            text = activeVerse.text,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = SoftIvory.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VersePictureCuratedCanvas(
    illustration: BibleIllustration,
    reference: String,
    onExpand: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(illustration.drawableRes)
    } else {
        null
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onExpand)
    ) {
        AsyncImage(
            model = illustration.drawableRes,
            contentDescription = "${illustration.sceneTitle} illustration for $reference",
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
                        listOf(
                            Color.Transparent,
                            Color.Transparent,
                            DeepSanctuaryNavy.copy(alpha = 0.58f)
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
            color = DeepSanctuaryNavy.copy(alpha = 0.72f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Fullscreen,
                    contentDescription = "Expand illustration",
                    tint = SoftIvory,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = illustration.sceneTitle,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                color = SoftIvory
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun VersePictureCanvas(
    file: File,
    version: Long,
    fromCache: Boolean,
    contentDescription: String,
    onExpand: () -> Unit
) {
    val context = LocalContext.current
    val request = remember(file.absolutePath, version) {
        ImageRequest.Builder(context)
            .data(file)
            .memoryCacheKey("${file.absolutePath}_$version")
            .diskCacheKey("${file.absolutePath}_$version")
            .crossfade(true)
            .build()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onExpand)
    ) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Transparent,
                            DeepSanctuaryNavy.copy(alpha = 0.45f)
                        )
                    )
                )
        )
        Surface(
            color = if (fromCache) LuminousGold else SoftIvory,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = if (fromCache) "Saved Illustration" else "New Painting",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepSanctuaryNavy
                ),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Surface(
            color = DeepSanctuaryNavy.copy(alpha = 0.72f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Fullscreen,
                    contentDescription = "Expand illustration",
                    tint = SoftIvory,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun VersePictureIdleCanvas(
    reference: String,
    onPaint: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = LuminousGold.copy(alpha = 0.22f),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Text(
                text = "Paint $reference",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onPaint,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("verse_book_paint_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Paint This Verse")
            }
        }
    }
}

@Composable
private fun VersePictureShimmerPlaceholder(reference: String) {
    val transition = rememberInfiniteTransition(label = "verse_shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlight = LuminousGold.copy(alpha = 0.28f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(base, highlight, base),
                    start = Offset(shift - 400f, 0f),
                    end = Offset(shift, 400f)
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.secondary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "Painting $reference…",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "This usually takes 30–60 seconds.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun VersePictureErrorCanvas(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f))
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("verse_book_retry_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry")
            }
        }
    }
}
