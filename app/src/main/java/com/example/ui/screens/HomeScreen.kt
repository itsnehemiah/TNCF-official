package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChurchNotice
import com.example.data.DailyScripture
import com.example.data.ShalomMediaConstants
import com.example.data.TncfContent
import com.example.data.WeeklyGathering
import com.example.ui.TncfUiState
import com.example.ui.components.LocalParentalGate
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory

@Composable
fun HomeScreen(
    uiState: TncfUiState,
    onPreviousScripture: () -> Unit,
    onNextScripture: () -> Unit,
    onOpenBible: () -> Unit,
    onOpenSongs: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenPhotos: (String?) -> Unit,
    onOpenWebsite: () -> Unit,
    onOpenMainMenu: () -> Unit,
    onReplaySplash: () -> Unit,
    onTriggerNoticeNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    val scripture = TncfContent.featuredScriptures[uiState.activeScriptureIndex]
    val featuredNotice = TncfContent.featuredNotice
    var showNoticeFlyer by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletLayout = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = if (isTabletLayout) 28.dp else 20.dp,
                vertical = if (isTabletLayout) 22.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Brand Identity Header
            item {
                HomeHeaderRow(
                    username = uiState.preferences.username,
                    onOpenMainMenu = onOpenMainMenu,
                    onReplaySplash = onReplaySplash
                )
            }

            // Sanctuary Hero Banner
            item {
                SanctuaryHeroCard(
                    username = uiState.preferences.username,
                    height = if (isTabletLayout) 276.dp else 232.dp
                )
            }

            // Featured Weekly Announcement (Notice Flyer & Reminder)
            item {
                FeaturedChurchNoticeCard(
                    notice = featuredNotice,
                    onViewFlyer = { showNoticeFlyer = true },
                    onNotifyClick = onTriggerNoticeNotification,
                    onDirectionsClick = {
                        requestParentalGate("Maps") {
                            val query = "${featuredNotice.venueTitle}, ${featuredNotice.addressLine} ${featuredNotice.postcode}"
                            val geoUri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                            } catch (_: Exception) {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(query)))
                                )
                            }
                        }
                    },
                    onShareClick = {
                        requestParentalGate("the share menu") {
                            shareChurchNotice(context, featuredNotice)
                        }
                    }
                )
            }

            if (isTabletLayout) {
                // Canonical Two-Column Tablet Dashboard
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Primary Column: Scripture Meditation + 2x2 Service Times Grid
                        Column(
                            modifier = Modifier.weight(1.18f),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            ScriptureCarouselCard(
                                scripture = scripture,
                                index = uiState.activeScriptureIndex,
                                total = TncfContent.featuredScriptures.size,
                                onPrevious = onPreviousScripture,
                                onNext = onNextScripture,
                                onShare = {
                                    requestParentalGate("the share menu") {
                                        shareScripture(context, scripture)
                                    }
                                }
                            )

                            Text(
                                text = "Weekly Service Times",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            val rows = TncfContent.weeklyGatherings.chunked(2)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                rows.forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEach { gathering ->
                                            WeeklyGatheringCard(
                                                gathering = gathering,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        // Supporting Pane: NIV Bible + Shalom Global Media Videos + Official Website + Venue Quick Card
                        Column(
                            modifier = Modifier.weight(0.82f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            NivBibleSpotlightCard(
                                lastBookName = uiState.bibleState.currentBook.name,
                                lastChapter = uiState.bibleState.currentChapter,
                                onOpenBible = onOpenBible
                            )

                            SongbookSpotlightCard(
                                totalSongs = uiState.songsState.totalCount,
                                onOpenSongs = onOpenSongs
                            )

                            PrayerVideosSpotlightCard(onOpenVideos = onOpenVideos)

                            FellowshipPhotosSpotlightCard(onOpenPhotos = onOpenPhotos)

                            OfficialWebsiteCard(
                                onOpenWebsite = onOpenWebsite,
                                onOpenBrowser = {
                                    requestParentalGate(TncfContent.OFFICIAL_DOMAIN) {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TncfContent.OFFICIAL_WEBSITE))
                                        context.startActivity(intent)
                                    }
                                }
                            )

                            TabletVenueQuickCard()
                        }
                    }
                }
            } else {
                // Mobile Vertical Layout
                item {
                    ScriptureCarouselCard(
                        scripture = scripture,
                        index = uiState.activeScriptureIndex,
                        total = TncfContent.featuredScriptures.size,
                        onPrevious = onPreviousScripture,
                        onNext = onNextScripture,
                        onShare = {
                            requestParentalGate("the share menu") {
                                shareScripture(context, scripture)
                            }
                        }
                    )
                }

                item {
                    FellowshipPhotosSpotlightCard(onOpenPhotos = onOpenPhotos)
                }

                item {
                    NivBibleSpotlightCard(
                        lastBookName = uiState.bibleState.currentBook.name,
                        lastChapter = uiState.bibleState.currentChapter,
                        onOpenBible = onOpenBible
                    )
                }

                item {
                    SongbookSpotlightCard(
                        totalSongs = uiState.songsState.totalCount,
                        onOpenSongs = onOpenSongs
                    )
                }

                item {
                    PrayerVideosSpotlightCard(onOpenVideos = onOpenVideos)
                }

                item {
                    OfficialWebsiteCard(
                        onOpenWebsite = onOpenWebsite,
                        onOpenBrowser = {
                            requestParentalGate(TncfContent.OFFICIAL_DOMAIN) {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TncfContent.OFFICIAL_WEBSITE))
                                context.startActivity(intent)
                            }
                        }
                    )
                }

                item {
                    Text(
                        text = "Weekly Service Times",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(TncfContent.weeklyGatherings, key = { it.id }) { gathering ->
                            WeeklyGatheringCard(
                                gathering = gathering,
                                modifier = Modifier.width(248.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNoticeFlyer) {
        NoticeFlyerDialog(
            notice = featuredNotice,
            onDismiss = { showNoticeFlyer = false }
        )
    }
}

@Composable
private fun HomeHeaderRow(
    username: String,
    onOpenMainMenu: () -> Unit,
    onReplaySplash: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_official_tncf_logo),
                contentDescription = "TNCF Official Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(50.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (username.isNotBlank()) "${TncfContent.SHORT_NAME} · $username" else TncfContent.SHORT_NAME,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = TncfContent.FULL_NAME,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenMainMenu,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_open_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.GridView,
                    contentDescription = "Open Main Menu",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onReplaySplash,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_replay_splash_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Replay,
                    contentDescription = "View TNCF welcome screen",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SanctuaryHeroCard(
    username: String,
    height: Dp
) {
    Card(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_sanctuary_banner),
                contentDescription = "The Nottingham Christian Fellowship Sanctuary",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DeepSanctuaryNavy.copy(alpha = 0.22f),
                                DeepSanctuaryNavy.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(22.dp)
            ) {
                Surface(
                    color = LuminousGold,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = TncfContent.MOTTO.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepSanctuaryNavy
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (username.isNotBlank()) {
                        "Grace & peace to you, $username"
                    } else {
                        "Grace & peace to you in Nottingham"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = SoftIvory
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = LuminousGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sunday Worship · 10:00 AM · Nuthall, NG16 1BT",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SoftIvory.copy(alpha = 0.94f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun FeaturedChurchNoticeCard(
    notice: ChurchNotice,
    onViewFlyer: () -> Unit,
    onNotifyClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, LuminousGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_featured_notice_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = LuminousGold,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "DEAR CHURCH · ${notice.badge}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepSanctuaryNavy
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Tap poster to enlarge",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = notice.flyerRes,
                    contentDescription = "${notice.title} Poster",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(102.dp)
                        .height(178.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(onClick = onViewFlyer)
                        .testTag("home_notice_flyer_thumb")
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notice.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = notice.dateLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = notice.timeLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${notice.venueTitle}\n${notice.addressLine}, ${notice.postcode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "“${notice.blessingMessage}”",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNotifyClick,
                    modifier = Modifier
                        .weight(1.2f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_notice_notify_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Notify Me", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onDirectionsClick,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_notice_directions_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Map", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_notice_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share notice",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun NoticeFlyerDialog(
    notice: ChurchNotice,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF090E1A))
        ) {
            AsyncImage(
                model = notice.flyerRes,
                contentDescription = notice.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            )

            Surface(
                color = DeepSanctuaryNavy.copy(alpha = 0.85f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("notice_flyer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close poster",
                        tint = SoftIvory
                    )
                }
            }
        }
    }
}

@Composable
private fun ScriptureCarouselCard(
    scripture: DailyScripture,
    index: Int,
    total: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_scripture_banner),
                    contentDescription = "Open Holy Scripture on oak lectern",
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
                                    DeepSanctuaryNavy.copy(alpha = 0.80f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = LuminousGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = scripture.reference,
                            style = MaterialTheme.typography.titleMedium.copy(color = SoftIvory)
                        )
                    }
                    Text(
                        text = "${index + 1}/$total",
                        style = MaterialTheme.typography.labelSmall.copy(color = LuminousGold)
                    )
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "“${scripture.verseText}”",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontStyle = FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = scripture.reflection,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onPrevious,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_prev_scripture_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronLeft,
                                contentDescription = "Previous scripture"
                            )
                        }
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_next_scripture_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = "Next scripture"
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onShare,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_share_scripture_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Verse")
                    }
                }
            }
        }
    }
}

@Composable
private fun NivBibleSpotlightCard(
    lastBookName: String,
    lastChapter: Int,
    onOpenBible: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Holy Bible · BSB",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "All 66 Books Offline · Continue $lastBookName $lastChapter",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onOpenBible,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_open_bible_button")
            ) {
                Text("Read")
            }
        }
    }
}

@Composable
private fun SongbookSpotlightCard(
    totalSongs: Int,
    onOpenSongs: () -> Unit
) {
    val countLabel = if (totalSongs > 0) "$totalSongs Songs" else "Song Book"
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LibraryMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "VerseVIEW & TNCF Song Book",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$countLabel · മലയാളം, English, தமிழ், हिन्दी & more",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onOpenSongs,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_open_songs_button")
            ) {
                Text("Open")
            }
        }
    }
}

@Composable
private fun PrayerVideosSpotlightCard(onOpenVideos: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.OndemandVideo,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Prayer & Worship Videos",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${ShalomMediaConstants.CHANNEL_NAME} on YouTube",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onOpenVideos,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_open_videos_button")
            ) {
                Text("Watch")
            }
        }
    }
}

@Composable
private fun FellowshipPhotosSpotlightCard(
    onOpenPhotos: (String?) -> Unit
) {
    val photos = TncfContent.fellowshipPhotos
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Fellowship Photos",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${photos.size} photos · VBS 2026, Outreach & Family",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { onOpenPhotos(null) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_open_photos_button")
                ) {
                    Text("View All")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(photos, key = { it.id }) { photo ->
                    Box(
                        modifier = Modifier
                            .width(156.dp)
                            .height(106.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onOpenPhotos(photo.id) }
                            .testTag("home_photo_thumb_${photo.id}")
                    ) {
                        AsyncImage(
                            model = photo.drawableRes,
                            contentDescription = photo.title,
                            contentScale = ContentScale.Crop,
                            alignment = BiasAlignment(0f, -0.35f),
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            DeepSanctuaryNavy.copy(alpha = 0.84f)
                                        )
                                    )
                                )
                        )
                        Text(
                            text = photo.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = SoftIvory
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialWebsiteCard(
    onOpenWebsite: () -> Unit,
    onOpenBrowser: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Official Church Website",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = TncfContent.OFFICIAL_WEBSITE,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenWebsite,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_open_website_in_app")
                ) {
                    Text("View in App")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedButton(
                    onClick = onOpenBrowser,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_open_website_browser")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Browser")
                }
            }
        }
    }
}

@Composable
internal fun TabletVenueQuickCard() {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Join Us in Nottingham",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = TncfContent.VENUE_NAME,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = TncfContent.CITY_ADDRESS,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Pastoral Contact: ${TncfContent.PASTORAL_PHONE}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
internal fun WeeklyGatheringCard(
    gathering: WeeklyGathering,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Church,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = gathering.dayTime,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = gathering.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = gathering.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = gathering.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

internal fun shareChurchNotice(context: android.content.Context, notice: ChurchNotice) {
    val text = "Dear Church — ${notice.badge}: ${notice.title}\n" +
        "Date: ${notice.dateLabel}\n" +
        "Time: ${notice.timeLabel}\n" +
        "Venue: ${notice.venueTitle}, ${notice.addressLine} ${notice.postcode}\n\n" +
        "${notice.blessingMessage}!\n\n${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME})"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Church Notice"))
}

private fun shareScripture(context: android.content.Context, scripture: DailyScripture) {
    val text = "\"${scripture.verseText}\" — ${scripture.reference}\n\nShared from ${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME}) — ${TncfContent.MOTTO}\n${TncfContent.OFFICIAL_WEBSITE}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Scripture"))
}
