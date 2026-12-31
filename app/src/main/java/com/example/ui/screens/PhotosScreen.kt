package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FellowshipPhoto
import com.example.data.LocalGalleryPhoto
import com.example.data.PhotoCategory
import com.example.data.PhotoStorageMode
import com.example.data.TncfContent
import com.example.firebase.SharedPhoto
import com.example.firebase.signOutGoogle
import com.example.ui.PhotoUploadState
import com.example.ui.SharedPhotosFeedState
import com.example.ui.components.GoogleSignInPhotosDialog
import com.example.ui.components.SharePhotoSheet
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory
import java.io.File
import kotlinx.coroutines.launch

private sealed interface GalleryPhotoItem {
    val key: String
    val title: String
    val subtitle: String
    val category: PhotoCategory
    val badgeLabel: String?
    val footerLabel: String?
    val deletableSharedDocId: String?
    val deletableLocalPhotoId: String?

    data class BuiltIn(val photo: FellowshipPhoto) : GalleryPhotoItem {
        override val key: String = "builtin_${photo.id}"
        override val title: String = photo.title
        override val subtitle: String = photo.subtitle
        override val category: PhotoCategory = photo.category
        override val badgeLabel: String? = null
        override val footerLabel: String? = null
        override val deletableSharedDocId: String? = null
        override val deletableLocalPhotoId: String? = null
    }

    data class Local(
        val photo: LocalGalleryPhoto,
        val file: File
    ) : GalleryPhotoItem {
        override val key: String = "local_${photo.id}"
        override val title: String = photo.title
        override val subtitle: String = photo.caption.ifBlank { "Added to gallery" }
        override val category: PhotoCategory = photo.category
        override val badgeLabel: String = "Added"
        override val footerLabel: String = "On this device"
        override val deletableSharedDocId: String? = null
        override val deletableLocalPhotoId: String = photo.id
    }

    data class Shared(
        val photo: SharedPhoto,
        val imageBytes: ByteArray?,
        val canDelete: Boolean
    ) : GalleryPhotoItem {
        override val key: String = "shared_${photo.id}"
        override val title: String = photo.title
        override val subtitle: String = photo.caption.ifBlank { "Shared with TNCF Fellowship" }
        override val category: PhotoCategory = photo.photoCategory
        override val badgeLabel: String = "Shared"
        override val footerLabel: String = "Shared by ${photo.uploaderName.ifBlank { "TNCF Member" }}"
        override val deletableSharedDocId: String? = if (canDelete) photo.id else null
        override val deletableLocalPhotoId: String? = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotosScreen(
    initialPhotoId: String? = null,
    onOpenVideos: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    currentUserId: String? = null,
    defaultUploaderName: String = "",
    localPhotos: List<LocalGalleryPhoto> = emptyList(),
    photoStorageMode: PhotoStorageMode = PhotoStorageMode.LOCAL,
    onPhotoStorageModeChange: (PhotoStorageMode) -> Unit = {},
    sharedPhotosState: SharedPhotosFeedState? = null,
    uploadState: PhotoUploadState = PhotoUploadState.Idle,
    onAddLocalPhoto: (Uri, String, String, PhotoCategory, (Result<Unit>) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onDeleteLocalPhoto: (String) -> Unit = {},
    onUploadPhoto: (Uri, String, String, PhotoCategory, String) -> Unit = { _, _, _, _, _ -> },
    onResetUploadState: () -> Unit = {},
    onDeleteSharedPhoto: (String, (Result<Unit>) -> Unit) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val builtInItems = remember {
        TncfContent.fellowshipPhotos.map { GalleryPhotoItem.BuiltIn(it) }
    }
    val localItems = remember(localPhotos) {
        val baseDir = File(context.applicationContext.filesDir, "local_photos")
        localPhotos.mapNotNull { photo ->
            val file = File(baseDir, photo.fileName)
            if (file.exists()) GalleryPhotoItem.Local(photo = photo, file = file) else null
        }
    }
    val sharedItems = remember(sharedPhotosState, currentUserId) {
        if (sharedPhotosState is SharedPhotosFeedState.Success) {
            sharedPhotosState.photos.map { photo ->
                GalleryPhotoItem.Shared(
                    photo = photo,
                    imageBytes = photo.decodeImageBytes(),
                    canDelete = !currentUserId.isNullOrBlank() && photo.userId == currentUserId
                )
            }
        } else {
            emptyList()
        }
    }
    val allPhotos = remember(sharedItems, localItems, builtInItems) {
        sharedItems + localItems + builtInItems
    }

    var selectedCategory by remember { mutableStateOf(PhotoCategory.ALL) }
    var activePhotoIndex by remember { mutableStateOf<Int?>(null) }
    var showSignInDialog by remember { mutableStateOf(false) }
    var pendingUploadUri by remember { mutableStateOf<Uri?>(null) }
    var localSaveState by remember { mutableStateOf<PhotoUploadState>(PhotoUploadState.Idle) }

    val isCloudSignedIn = !currentUserId.isNullOrBlank()
    val effectiveUploadState = if (isCloudSignedIn) uploadState else localSaveState

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onResetUploadState()
            localSaveState = PhotoUploadState.Idle
            pendingUploadUri = uri
        }
    }

    fun launchPhotoPicker() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(uploadState) {
        if (uploadState is PhotoUploadState.Success) {
            pendingUploadUri = null
            onResetUploadState()
            Toast.makeText(
                context,
                "Photo shared! Everyone in the app can see it now.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(initialPhotoId, allPhotos) {
        if (initialPhotoId != null) {
            val idx = allPhotos.indexOfFirst { item ->
                (item is GalleryPhotoItem.BuiltIn && item.photo.id == initialPhotoId) ||
                    (item is GalleryPhotoItem.Shared && item.photo.id == initialPhotoId) ||
                    (item is GalleryPhotoItem.Local && item.photo.id == initialPhotoId)
            }
            if (idx >= 0) {
                activePhotoIndex = idx
            }
        }
    }

    val filteredPhotos = remember(selectedCategory, allPhotos) {
        if (selectedCategory == PhotoCategory.ALL) {
            allPhotos
        } else {
            allPhotos.filter { it.category == selectedCategory }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTabletLayout = maxWidth >= 680.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (isTabletLayout) 28.dp else 20.dp,
                    vertical = if (isTabletLayout) 22.dp else 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    PhotosHeader(
                        totalCount = allPhotos.size,
                        onNavigateBack = onNavigateBack
                    )
                }

                item {
                    PhotosSyncStrip(
                        isSignedIn = isCloudSignedIn,
                        photoStorageMode = photoStorageMode,
                        sharedCount = sharedItems.size,
                        feedState = sharedPhotosState,
                        onSignInClick = { showSignInDialog = true },
                        onSignOutClick = {
                            onPhotoStorageModeChange(PhotoStorageMode.LOCAL)
                            signOutGoogle(credentialManager, scope)
                        }
                    )
                }

                if (onOpenVideos != null) {
                    item {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = false,
                                onClick = onOpenVideos,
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
                                    .testTag("photos_switch_videos")
                            ) {
                                Text("Videos", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            SegmentedButton(
                                selected = true,
                                onClick = { },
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
                                    .testTag("photos_switch_photos")
                            ) {
                                Text(
                                    text = "Photos (${allPhotos.size})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(PhotoCategory.entries) { category ->
                            val count = if (category == PhotoCategory.ALL) {
                                allPhotos.size
                            } else {
                                allPhotos.count { it.category == category }
                            }
                            val selected = selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = category },
                                label = { Text("${category.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("photos_filter_${category.name.lowercase()}")
                            )
                        }
                    }
                }

                if (isTabletLayout) {
                    val rows = filteredPhotos.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            pair.forEach { photo ->
                                val fullIndex = allPhotos.indexOfFirst { it.key == photo.key }.coerceAtLeast(0)
                                GalleryPhotoCard(
                                    item = photo,
                                    onClick = { activePhotoIndex = fullIndex },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(filteredPhotos, key = { it.key }) { photo ->
                        val fullIndex = allPhotos.indexOfFirst { it.key == photo.key }.coerceAtLeast(0)
                        GalleryPhotoCard(
                            item = photo,
                            onClick = { activePhotoIndex = fullIndex },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(84.dp))
                }
            }
        }

        // Opens the normal photo picker immediately with no account or popup required
        FloatingActionButton(
            onClick = { launchPhotoPicker() },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .minimumInteractiveComponentSize()
                .testTag("photos_add_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add photo"
            )
        }
    }

    if (showSignInDialog) {
        GoogleSignInPhotosDialog(
            onDismiss = { showSignInDialog = false },
            onSignedIn = {
                onPhotoStorageModeChange(PhotoStorageMode.GOOGLE)
                showSignInDialog = false
            }
        )
    }

    val uriToAdd = pendingUploadUri
    if (uriToAdd != null) {
        SharePhotoSheet(
            photoUri = uriToAdd,
            isCloudSignedIn = isCloudSignedIn,
            defaultUploaderName = defaultUploaderName,
            uploadState = effectiveUploadState,
            onRequestSignIn = { showSignInDialog = true },
            onDismiss = {
                pendingUploadUri = null
                localSaveState = PhotoUploadState.Idle
                onResetUploadState()
            },
            onSubmit = { title, caption, category, uploaderName ->
                if (isCloudSignedIn) {
                    onUploadPhoto(uriToAdd, title, caption, category, uploaderName)
                } else {
                    localSaveState = PhotoUploadState.Processing
                    onAddLocalPhoto(uriToAdd, title, caption, category) { result ->
                        if (result.isSuccess) {
                            localSaveState = PhotoUploadState.Idle
                            pendingUploadUri = null
                            Toast.makeText(
                                context,
                                "Photo added to gallery.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            localSaveState = PhotoUploadState.Error(
                                result.exceptionOrNull()?.message ?: "Could not add photo."
                            )
                        }
                    }
                }
            }
        )
    }

    val openIndex = activePhotoIndex
    if (openIndex != null && allPhotos.isNotEmpty()) {
        PhotoLightboxDialog(
            photos = allPhotos,
            initialIndex = openIndex.coerceIn(0, allPhotos.lastIndex),
            onDeleteItem = { item, done ->
                val sharedId = item.deletableSharedDocId
                val localId = item.deletableLocalPhotoId
                when {
                    sharedId != null -> {
                        onDeleteSharedPhoto(sharedId) { result ->
                            if (result.isSuccess) {
                                Toast.makeText(context, "Shared photo removed.", Toast.LENGTH_SHORT).show()
                                activePhotoIndex = null
                            } else {
                                Toast.makeText(
                                    context,
                                    result.exceptionOrNull()?.message ?: "Could not remove photo.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            done()
                        }
                    }
                    localId != null -> {
                        onDeleteLocalPhoto(localId)
                        Toast.makeText(context, "Photo removed.", Toast.LENGTH_SHORT).show()
                        activePhotoIndex = null
                        done()
                    }
                    else -> done()
                }
            },
            onDismiss = { activePhotoIndex = null }
        )
    }
}

@Composable
private fun PhotosSyncStrip(
    isSignedIn: Boolean,
    photoStorageMode: PhotoStorageMode,
    sharedCount: Int,
    feedState: SharedPhotosFeedState?,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("photos_community_status_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isSignedIn) {
                Text(
                    text = if (photoStorageMode == PhotoStorageMode.GOOGLE) {
                        "Google Shared selected · Sign in to sync with everyone."
                    } else {
                        "Local mode · Tap + to add photos with no account."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onSignInClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("photos_banner_sign_in_button")
                ) {
                    Text(if (photoStorageMode == PhotoStorageMode.GOOGLE) "Sign in" else "Use Google")
                }
            } else {
                when (feedState) {
                    SharedPhotosFeedState.Loading, null -> {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Syncing shared photos…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    is SharedPhotosFeedState.Error -> {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = feedState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    is SharedPhotosFeedState.Success -> {
                        Icon(
                            imageVector = Icons.Outlined.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (sharedCount == 0) {
                                "Shared live · Tap + to share with everyone"
                            } else {
                                "$sharedCount shared photo${if (sharedCount == 1) "" else "s"} · Live"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                TextButton(
                    onClick = onSignOutClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("photos_sign_out_button")
                ) {
                    Text("Sign out")
                }
            }
        }
    }
}

@Composable
private fun PhotosHeader(
    totalCount: Int,
    onNavigateBack: (() -> Unit)?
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
            if (onNavigateBack != null) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("photos_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            } else {
                Icon(
                    imageVector = Icons.Outlined.Collections,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column {
                Text(
                    text = stringResource(R.string.photos_screen_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.photos_screen_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = "$totalCount Photos",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun GalleryPhotoCard(
    item: GalleryPhotoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageModel: Any? = when (item) {
        is GalleryPhotoItem.BuiltIn -> item.photo.drawableRes
        is GalleryPhotoItem.Local -> item.file
        is GalleryPhotoItem.Shared -> item.imageBytes
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("photo_card_${item.key}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    alignment = if (item is GalleryPhotoItem.BuiltIn) {
                        BiasAlignment(0f, -0.35f)
                    } else {
                        Alignment.Center
                    },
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
                                    DeepSanctuaryNavy.copy(alpha = 0.55f)
                                )
                            )
                        )
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Surface(
                        color = LuminousGold,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = item.category.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DeepSanctuaryNavy
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    val badge = item.badgeLabel
                    if (badge != null) {
                        Surface(
                            color = DeepSanctuaryNavy.copy(alpha = 0.82f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = SoftIvory
                                ),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = DeepSanctuaryNavy.copy(alpha = 0.72f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fullscreen,
                        contentDescription = "View full photo",
                        tint = SoftIvory,
                        modifier = Modifier
                            .padding(7.dp)
                            .size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val footer = item.footerLabel
                if (footer != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = footer,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoLightboxDialog(
    photos: List<GalleryPhotoItem>,
    initialIndex: Int,
    onDeleteItem: (GalleryPhotoItem, () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = initialIndex) { photos.size }
    val coroutineScope = rememberCoroutineScope()
    val currentPhoto = photos[pagerState.currentPage.coerceIn(0, photos.lastIndex)]
    var pendingDeleteItem by remember { mutableStateOf<GalleryPhotoItem?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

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
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                var scale by remember(page) { mutableFloatStateOf(1f) }
                var offset by remember(page) { mutableStateOf(Offset.Zero) }
                val pageItem = photos[page]
                val model: Any? = when (pageItem) {
                    is GalleryPhotoItem.BuiltIn -> pageItem.photo.drawableRes
                    is GalleryPhotoItem.Local -> pageItem.file
                    is GalleryPhotoItem.Shared -> pageItem.imageBytes
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.1f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.2f
                                    }
                                }
                            )
                        }
                        .pointerInput(page) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 3.5f)
                                scale = nextScale
                                offset = if (nextScale > 1.01f) {
                                    offset + pan
                                } else {
                                    Offset.Zero
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = model,
                        contentDescription = pageItem.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            }
                    )
                }
            }

            // Top bar: counter, category, delete, close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DeepSanctuaryNavy.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${photos.size} · ${currentPhoto.category.label}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = LuminousGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val canDelete = currentPhoto.deletableSharedDocId != null || currentPhoto.deletableLocalPhotoId != null
                    if (canDelete) {
                        Surface(
                            color = DeepSanctuaryNavy.copy(alpha = 0.82f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = { pendingDeleteItem = currentPhoto },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("photo_lightbox_delete_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove photo",
                                    tint = Color(0xFFFFB4AB)
                                )
                            }
                        }
                    }

                    Surface(
                        color = DeepSanctuaryNavy.copy(alpha = 0.82f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("photo_lightbox_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close photo viewer",
                                tint = SoftIvory
                            )
                        }
                    }
                }
            }

            // Bottom caption & prev/next controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF090E1A).copy(alpha = 0.88f),
                                Color(0xFF090E1A).copy(alpha = 0.96f)
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Text(
                    text = currentPhoto.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SoftIvory
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentPhoto.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftIvory.copy(alpha = 0.86f)
                )
                val footer = currentPhoto.footerLabel
                if (footer != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = footer,
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminousGold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Swipe left or right · Double-tap to zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftIvory.copy(alpha = 0.65f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = DeepSanctuaryNavy.copy(alpha = 0.85f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = {
                                    val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                    coroutineScope.launch { pagerState.animateScrollToPage(prev) }
                                },
                                enabled = pagerState.currentPage > 0,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("photo_lightbox_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChevronLeft,
                                    contentDescription = "Previous photo",
                                    tint = if (pagerState.currentPage > 0) SoftIvory else SoftIvory.copy(alpha = 0.35f)
                                )
                            }
                        }
                        Surface(
                            color = DeepSanctuaryNavy.copy(alpha = 0.85f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = {
                                    val next = (pagerState.currentPage + 1).coerceAtMost(photos.lastIndex)
                                    coroutineScope.launch { pagerState.animateScrollToPage(next) }
                                },
                                enabled = pagerState.currentPage < photos.lastIndex,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("photo_lightbox_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = "Next photo",
                                    tint = if (pagerState.currentPage < photos.lastIndex) SoftIvory else SoftIvory.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val itemToDelete = pendingDeleteItem
    if (itemToDelete != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) pendingDeleteItem = null },
            title = { Text("Remove photo?") },
            text = {
                Text(
                    if (itemToDelete.deletableSharedDocId != null) {
                        "This photo will be removed from everyone's gallery."
                    } else {
                        "This photo will be removed from this device."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeleting = true
                        onDeleteItem(itemToDelete) {
                            isDeleting = false
                            pendingDeleteItem = null
                        }
                    },
                    enabled = !isDeleting,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(if (isDeleting) "Removing…" else "Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteItem = null },
                    enabled = !isDeleting,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
