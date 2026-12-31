package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TncfContent
import com.example.ui.theme.CrimsonCross
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftIvory

private data class SecondaryMenuTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun MainMenuScreen(
    username: String,
    totalSongs: Int,
    onOpenEvents: () -> Unit,
    onOpenSermons: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenBible: () -> Unit,
    onOpenChallenge: () -> Unit = {},
    onOpenSongs: () -> Unit,
    onOpenPhotos: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenWebsite: () -> Unit,
    onOpenItsAi: () -> Unit,
    onOpenThemes: () -> Unit,
    onReplaySplash: () -> Unit,
    itsAiEnabled: Boolean = false,
    themesEnabled: Boolean = false,
    devCustomGreeting: String = "",
    devBannerText: String = "",
    devShowDebugBadge: Boolean = false,
    modifier: Modifier = Modifier
) {
    val featuredNotice = TncfContent.featuredNotice
    val secondaryTiles = listOf(
        SecondaryMenuTile(
            id = "home",
            title = "Fellowship Home",
            subtitle = "Daily scripture & overview",
            icon = Icons.Outlined.Home,
            testTag = "menu_home_button",
            onClick = onOpenHome
        ),
        SecondaryMenuTile(
            id = "bible",
            title = "Holy Bible",
            subtitle = "Complete 66 books (BSB)",
            icon = Icons.Outlined.MenuBook,
            testTag = "menu_bible_button",
            onClick = onOpenBible
        ),
        SecondaryMenuTile(
            id = "challenge",
            title = "Bible Challenge",
            subtitle = "Trivia, memory verses & streaks",
            icon = Icons.Outlined.EmojiEvents,
            testTag = "menu_challenge_button",
            onClick = onOpenChallenge
        ),
        SecondaryMenuTile(
            id = "songs",
            title = "Worship Songs",
            subtitle = if (totalSongs > 0) "$totalSongs bilingual hymns" else "English & Malayalam hymns",
            icon = Icons.Outlined.LibraryMusic,
            testTag = "menu_songs_button",
            onClick = onOpenSongs
        ),
        SecondaryMenuTile(
            id = "photos",
            title = "Fellowship Photos",
            subtitle = "${TncfContent.fellowshipPhotos.size} gallery moments",
            icon = Icons.Outlined.PhotoLibrary,
            testTag = "menu_photos_button",
            onClick = onOpenPhotos
        ),
        SecondaryMenuTile(
            id = "about",
            title = "About",
            subtitle = "Beliefs, prayer, its.ai & Themes",
            icon = Icons.Outlined.Info,
            testTag = "menu_about_button",
            onClick = onOpenAbout
        ),
        SecondaryMenuTile(
            id = "website",
            title = "Official Website",
            subtitle = TncfContent.OFFICIAL_DOMAIN,
            icon = Icons.Outlined.Language,
            testTag = "menu_website_button",
            onClick = onOpenWebsite
        )
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isWideTablet = maxWidth >= 680.dp
        val maxContentWidth = if (isWideTablet) 820.dp else 540.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                horizontal = if (isWideTablet) 32.dp else 20.dp,
                vertical = if (isWideTablet) 24.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome & Motto Hero Card
            item {
                MainMenuWelcomeHero(
                    username = username,
                    devCustomGreeting = devCustomGreeting,
                    devBannerText = devBannerText,
                    devShowDebugBadge = devShowDebugBadge,
                    onOpenAbout = onOpenAbout,
                    onReplaySplash = onReplaySplash,
                    modifier = Modifier.widthIn(max = maxContentWidth)
                )
            }

            // Section label
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Main Menu",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Choose where you would like to begin today",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Primary Feature Navigation Buttons: Upcoming Church Events & Sermon Audio and Video
            item {
                val primaryRowModifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()

                if (isWideTablet) {
                    Row(
                        modifier = primaryRowModifier,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PrimaryMenuActionCard(
                            badge = featuredNotice.badge,
                            title = "Upcoming Church Events",
                            subtitle = "${featuredNotice.title} · ${featuredNotice.dateLabel} at ${featuredNotice.timeLabel}",
                            detail = "${featuredNotice.venueTitle} & weekly service schedule",
                            icon = Icons.Outlined.CalendarMonth,
                            accentColor = LuminousGold,
                            containerDark = DeepSanctuaryNavy,
                            onClick = onOpenEvents,
                            testTag = "menu_events_button",
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryMenuActionCard(
                            badge = "AUDIO & VIDEO",
                            title = "Sermon Audio & Video",
                            subtitle = "Sunday Worship, Annual Conventions & Hymns",
                            detail = "Watch Shalom Global Media or listen in Audio Focus",
                            icon = Icons.Outlined.OndemandVideo,
                            secondaryIcon = Icons.Outlined.Headphones,
                            accentColor = Color(0xFFEF323D),
                            containerDark = Color(0xFF2B1218),
                            onClick = onOpenSermons,
                            testTag = "menu_sermons_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = primaryRowModifier,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrimaryMenuActionCard(
                            badge = featuredNotice.badge,
                            title = "Upcoming Church Events",
                            subtitle = "${featuredNotice.title} · ${featuredNotice.dateLabel} at ${featuredNotice.timeLabel}",
                            detail = "${featuredNotice.venueTitle} & weekly church gatherings",
                            icon = Icons.Outlined.CalendarMonth,
                            accentColor = LuminousGold,
                            containerDark = DeepSanctuaryNavy,
                            onClick = onOpenEvents,
                            testTag = "menu_events_button"
                        )
                        PrimaryMenuActionCard(
                            badge = "AUDIO & VIDEO",
                            title = "Sermon Audio & Video",
                            subtitle = "Sunday Worship, Annual Conventions & Hymns",
                            detail = "Watch sermons or listen in Audio Focus mode",
                            icon = Icons.Outlined.OndemandVideo,
                            secondaryIcon = Icons.Outlined.Headphones,
                            accentColor = Color(0xFFE2B45A),
                            containerDark = CrimsonCross,
                            onClick = onOpenSermons,
                            testTag = "menu_sermons_button"
                        )
                    }
                }
            }

            // Optional feature cards (hidden unless enabled in About)
            if (itsAiEnabled || themesEnabled) {
                item {
                    val aiRowModifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()

                    if (isWideTablet && itsAiEnabled && themesEnabled) {
                        Row(
                            modifier = aiRowModifier,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PrimaryMenuActionCard(
                                badge = "ITS.AI",
                                title = "its.ai",
                                subtitle = "Powered by Claude and Gemini",
                                detail = "Everyday encouragement, prayer & reflection",
                                icon = Icons.Filled.AutoAwesome,
                                accentColor = Color(0xFF2A9D8F),
                                containerDark = Color(0xFF0E3D59),
                                onClick = onOpenItsAi,
                                testTag = "menu_its_ai_button",
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryMenuActionCard(
                                badge = "THEMES",
                                title = "Themes",
                                subtitle = "Powered by its.ai",
                                detail = "Create & apply custom app color palettes",
                                icon = Icons.Outlined.Palette,
                                accentColor = Color(0xFFE2B45A),
                                containerDark = Color(0xFF3E2457),
                                onClick = onOpenThemes,
                                testTag = "menu_themes_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(
                            modifier = aiRowModifier,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (itsAiEnabled) {
                                PrimaryMenuActionCard(
                                    badge = "ITS.AI",
                                    title = "its.ai",
                                    subtitle = "Powered by Claude and Gemini",
                                    detail = "Everyday encouragement, prayer & reflection",
                                    icon = Icons.Filled.AutoAwesome,
                                    accentColor = Color(0xFF2A9D8F),
                                    containerDark = Color(0xFF0E3D59),
                                    onClick = onOpenItsAi,
                                    testTag = "menu_its_ai_button"
                                )
                            }
                            if (themesEnabled) {
                                PrimaryMenuActionCard(
                                    badge = "THEMES",
                                    title = "Themes",
                                    subtitle = "Powered by its.ai",
                                    detail = "Create & apply custom app color palettes",
                                    icon = Icons.Outlined.Palette,
                                    accentColor = Color(0xFFE2B45A),
                                    containerDark = Color(0xFF3E2457),
                                    onClick = onOpenThemes,
                                    testTag = "menu_themes_button"
                                )
                            }
                        }
                    }
                }
            }

            // Secondary Fellowship Sections Grid
            item {
                val columns = if (isWideTablet) 3 else 2
                val rows = secondaryTiles.chunked(columns)
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "More in Fellowship",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    rows.forEach { rowTiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowTiles.forEach { tile ->
                                SecondaryMenuCard(
                                    tile = tile,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowTiles.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Footer address & Replay splash shortcut
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = "${TncfContent.VENUE_NAME} · ${TncfContent.CITY_ADDRESS}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onReplaySplash,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("menu_replay_splash_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Replay Intro Screen")
                    }
                }
            }
        }
    }
}

@Composable
private fun MainMenuWelcomeHero(
    username: String,
    devCustomGreeting: String,
    devBannerText: String,
    devShowDebugBadge: Boolean,
    onOpenAbout: () -> Unit,
    onReplaySplash: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = if (username.isNotBlank()) {
        "Welcome, $username"
    } else {
        "Welcome to ${TncfContent.SHORT_NAME}"
    }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MidnightNavy,
                            DeepSanctuaryNavy,
                            Color(0xFF213756)
                        )
                    )
                )
        ) {
            // Soft gold radial sanctuary glow
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(210.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                LuminousGold.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, LuminousGold)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_official_tncf_logo),
                                contentDescription = "TNCF Official Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(54.dp)
                                    .padding(6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = TncfContent.SHORT_NAME,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = LuminousGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.sp
                                )
                            )
                            Text(
                                text = TncfContent.FULL_NAME,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = SoftIvory,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenAbout,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("menu_hero_about_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Open About & Settings",
                                tint = SoftIvory.copy(alpha = 0.9f)
                            )
                        }
                        IconButton(
                            onClick = onReplaySplash,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("menu_hero_replay_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Replay,
                                contentDescription = "Replay TNCF intro",
                                tint = SoftIvory.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (devShowDebugBadge || devBannerText.isNotBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        if (devShowDebugBadge) {
                            Surface(
                                color = LuminousGold,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("menu_dev_mode_badge")
                            ) {
                                Text(
                                    text = "DEV MODE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepSanctuaryNavy
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (devBannerText.isNotBlank()) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = devBannerText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = SoftIvory
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    ),
                    modifier = Modifier.testTag("menu_welcome_title")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = devCustomGreeting.ifBlank {
                        "Grace and peace to you in Christ Jesus. Join us in worship, Scripture, prayer, and fellowship across Nottingham."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SoftIvory.copy(alpha = 0.86f)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Featured Church Motto Card
                Surface(
                    color = PureWhite.copy(alpha = 0.08f),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            color = LuminousGold,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "OUR MOTTO · ${TncfContent.MOTTO_REFERENCE.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = DeepSanctuaryNavy,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "“${TncfContent.MOTTO}”",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlayfairDisplayFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Bold,
                                color = LuminousGold
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("menu_motto_text")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryMenuActionCard(
    badge: String,
    title: String,
    subtitle: String,
    detail: String,
    icon: ImageVector,
    secondaryIcon: ImageVector? = null,
    accentColor: Color,
    containerDark: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = containerDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = accentColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (secondaryIcon != null) {
                        Icon(
                            imageVector = secondaryIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Open $title",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SecondaryMenuCard(
    tile: SecondaryMenuTile,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = tile.onClick)
            .testTag(tile.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tile.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tile.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
