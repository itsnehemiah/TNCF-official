package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.PrayerVideo
import com.example.data.ShalomMediaConstants
import com.example.data.TncfContent
import com.example.data.VideoCategory
import com.example.ui.TncfUiState
import com.example.ui.VideosUiState
import com.example.ui.components.LocalParentalGate
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PureWhite

@Composable
fun PrayerVideosScreen(
    uiState: TncfUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (VideoCategory) -> Unit,
    onRefresh: () -> Unit,
    onPlayVideo: (PrayerVideo) -> Unit,
    onSelectTabletVideo: (PrayerVideo) -> Unit,
    onOpenPhotos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    val videosState = uiState.videosState
    val query = uiState.videoSearchQuery.trim()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletListDetail = maxWidth >= 840.dp

        if (isTabletListDetail) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left List Pane
                PrayerVideosListPane(
                    uiState = uiState,
                    videosState = videosState,
                    query = query,
                    selectedVideoId = uiState.selectedTabletVideo?.videoId,
                    isTablet = true,
                    onSearchChange = onSearchChange,
                    onSelectCategory = onSelectCategory,
                    onRefresh = onRefresh,
                    onVideoClick = onSelectTabletVideo,
                    onShareClick = { video ->
                        requestParentalGate("the share menu") { shareVideo(context, video) }
                    },
                    onOpenPhotos = onOpenPhotos,
                    onOpenChannel = {
                        requestParentalGate("YouTube") {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ShalomMediaConstants.CHANNEL_URL)))
                        }
                    },
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                )

                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Right Inline YouTube Player Pane
                TabletVideoDetailPane(
                    video = uiState.selectedTabletVideo,
                    onShareClick = { video ->
                        requestParentalGate("the share menu") { shareVideo(context, video) }
                    },
                    onOpenInYouTube = { video ->
                        requestParentalGate("YouTube") {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.watchUrl)))
                        }
                    },
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                )
            }
        } else {
            PrayerVideosListPane(
                uiState = uiState,
                videosState = videosState,
                query = query,
                selectedVideoId = null,
                isTablet = false,
                onSearchChange = onSearchChange,
                onSelectCategory = onSelectCategory,
                onRefresh = onRefresh,
                onVideoClick = onPlayVideo,
                onShareClick = { video ->
                    requestParentalGate("the share menu") { shareVideo(context, video) }
                },
                onOpenPhotos = onOpenPhotos,
                onOpenChannel = {
                    requestParentalGate("YouTube") {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ShalomMediaConstants.CHANNEL_URL)))
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrayerVideosListPane(
    uiState: TncfUiState,
    videosState: VideosUiState,
    query: String,
    selectedVideoId: String?,
    isTablet: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (VideoCategory) -> Unit,
    onRefresh: () -> Unit,
    onVideoClick: (PrayerVideo) -> Unit,
    onShareClick: (PrayerVideo) -> Unit,
    onOpenPhotos: () -> Unit,
    onOpenChannel: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sermon Audio & Video",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${ShalomMediaConstants.CHANNEL_NAME} · ${ShalomMediaConstants.CHANNEL_HANDLE}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("videos_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh YouTube videos"
                    )
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = true,
                    onClick = { },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.OndemandVideo,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("media_switch_videos")
                ) {
                    Text("Videos", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = false,
                    onClick = onOpenPhotos,
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("media_switch_photos")
                ) {
                    Text(
                        text = "Photos (${TncfContent.fellowshipPhotos.size})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Watch all worship & prayer broadcasts",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sunday Worship, Conventions & Gospel Ministries",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedButton(
                        onClick = onOpenChannel,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("videos_open_channel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Channel")
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.videoSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search worship, convention, pastor...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.videoSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("videos_clear_search_button")
                        ) {
                            Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("videos_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VideoCategory.entries, key = { it.name }) { category ->
                    FilterChip(
                        selected = uiState.selectedVideoCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.label) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("videos_filter_${category.name.lowercase()}")
                    )
                }
            }
        }

        when (videosState) {
            is VideosUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Loading Shalom Global Media videos…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is VideosUiState.Ready -> {
                if (videosState.statusNotice != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = videosState.statusNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                val filtered = videosState.videos.filter { video ->
                    val matchesCategory = uiState.selectedVideoCategory == VideoCategory.ALL ||
                        video.category == uiState.selectedVideoCategory
                    val matchesQuery = query.isEmpty() ||
                        video.title.contains(query, ignoreCase = true) ||
                        video.publishedDate.contains(query, ignoreCase = true)
                    matchesCategory && matchesQuery
                }

                if (filtered.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.OndemandVideo,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No matching videos found",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        onSearchChange("")
                                        onSelectCategory(VideoCategory.ALL)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Show All Videos")
                                }
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.videoId }) { video ->
                        PrayerVideoCard(
                            video = video,
                            isSelected = isTablet && video.videoId == selectedVideoId,
                            isTabletList = isTablet,
                            onPlayClick = { onVideoClick(video) },
                            onShareClick = { onShareClick(video) }
                        )
                    }

                    item {
                        OutlinedButton(
                            onClick = onOpenChannel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("videos_browse_all_youtube")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Browse Full Archive on YouTube")
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TabletVideoDetailPane(
    video: PrayerVideo?,
    onShareClick: (PrayerVideo) -> Unit,
    onOpenInYouTube: (PrayerVideo) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        if (video == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.OndemandVideo,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Select a Prayer Video to Watch",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.medium)
                        ) {
                            key(video.videoId) {
                                AndroidView(
                                    factory = { ctx ->
                                        WebView(ctx).apply {
                                            settings.javaScriptEnabled = true
                                            settings.domStorageEnabled = true
                                            settings.allowFileAccess = false
                                            settings.allowContentAccess = false
                                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                            settings.javaScriptCanOpenWindowsAutomatically = false
                                            settings.setSupportMultipleWindows(false)
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                settings.safeBrowsingEnabled = true
                                            }
                                            settings.mediaPlaybackRequiresUserGesture = false
                                            webChromeClient = WebChromeClient()
                                            webViewClient = object : WebViewClient() {
                                                override fun shouldOverrideUrlLoading(
                                                    view: WebView?,
                                                    request: WebResourceRequest?
                                                ): Boolean {
                                                    val targetUri = request?.url ?: return false
                                                    val scheme = targetUri.scheme.orEmpty().lowercase()
                                                    val host = targetUri.host.orEmpty().lowercase()
                                                    val allowedHosts = listOf(
                                                        "youtube.com",
                                                        "youtube-nocookie.com",
                                                        "youtu.be",
                                                        "googlevideo.com",
                                                        "ytimg.com"
                                                    )
                                                    val isVideoHost = scheme == "https" && allowedHosts.any { allowed ->
                                                        host == allowed || host.endsWith(".$allowed")
                                                    }
                                                    if (isVideoHost && (request.url.path.orEmpty().startsWith("/embed/") || host.endsWith("googlevideo.com"))) {
                                                        return false
                                                    }
                                                    if (scheme == "https") {
                                                        requestParentalGate("an external video page") {
                                                            runCatching {
                                                                context.startActivity(Intent(Intent.ACTION_VIEW, targetUri))
                                                            }
                                                        }
                                                    }
                                                    return true
                                                }
                                            }
                                            loadUrl("https://www.youtube.com/embed/${video.videoId}?rel=0")
                                        }
                                    },
                                    onRelease = { view ->
                                        view.stopLoading()
                                        view.destroy()
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("tablet_video_player_webview")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${ShalomMediaConstants.CHANNEL_NAME} · ${video.category.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Published ${video.publishedDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onShareClick(video) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share Video")
                            }

                            Button(
                                onClick = { onOpenInYouTube(video) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open in YouTube")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerVideoCard(
    video: PrayerVideo,
    isSelected: Boolean,
    isTabletList: Boolean,
    onPlayClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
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
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onPlayClick)
            .testTag("video_card_${video.videoId}")
    ) {
        if (isTabletList) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(136.dp)
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.small)
                ) {
                    AsyncImage(
                        model = video.thumbnailUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = DeepSanctuaryNavy.copy(alpha = 0.78f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = LuminousGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${video.category.label} · ${video.publishedDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = video.thumbnailUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        color = DeepSanctuaryNavy.copy(alpha = 0.78f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play video",
                                tint = LuminousGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Surface(
                        color = DeepSanctuaryNavy.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = video.category.label,
                            style = MaterialTheme.typography.labelSmall.copy(color = PureWhite),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Shalom Global Media (TNCF) · ${video.publishedDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPlayClick,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("video_play_${video.videoId}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Watch")
                        }

                        OutlinedButton(
                            onClick = onShareClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("video_share_${video.videoId}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share video",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun shareVideo(context: android.content.Context, video: PrayerVideo) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(
            Intent.EXTRA_TEXT,
            "${video.title}\n${ShalomMediaConstants.CHANNEL_NAME}\n${video.watchUrl}"
        )
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Prayer Video"))
}
