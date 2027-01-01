package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.PrayerRequestItem
import com.example.data.ThemeMode
import com.example.data.TncfContent
import com.example.ui.TncfUiState
import com.example.ui.components.DeveloperOptionsDialog
import com.example.ui.components.LocalParentalGate
import com.example.ui.components.RulesAndTosCard
import com.example.ui.components.ShareAppQrDialog
import com.example.ui.theme.PlayfairDisplayFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    uiState: TncfUiState,
    onOpenPhotos: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLargeReadingTextChange: (Boolean) -> Unit,
    onReplaySplash: () -> Unit,
    onReplayAndroidSetup: () -> Unit,
    onTriggerNoticeNotification: () -> Unit,
    onUpdateUsername: (String) -> Unit,
    onAddPrayerRequest: (String, String) -> Unit,
    onPrayForRequest: (String) -> Unit,
    onTogglePrayerAnswered: (String) -> Unit,
    onDeletePrayerRequest: (String) -> Unit,
    onItsAiEnabledChange: (Boolean) -> Unit = {},
    onThemesEnabledChange: (Boolean) -> Unit = {},
    onPicturesBibleEnabledChange: (Boolean) -> Unit = {},
    onOpenItsAi: () -> Unit = {},
    onOpenThemes: () -> Unit = {},
    onOpenBible: () -> Unit = {},
    onSetDeveloperOptionsEnabled: (Boolean) -> Unit = {},
    onSaveDeveloperOverrides: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onResetDeveloperOverrides: () -> Unit = {},
    onToggleDevFeatureFlag: (String, Boolean) -> Unit = { _, _ -> },
    onResetAllDevFlags: () -> Unit = {},
    onSelectDevModLoader: (com.example.data.ModLoaderProfile) -> Unit = {},
    onToggleDevMod: (String, Boolean) -> Unit = { _, _ -> },
    onEnableFabricLiteModPack: () -> Unit = {},
    onDisableAllDevMods: () -> Unit = {},
    onResetAllDevMods: () -> Unit = {},
    onSaveCustomMod: (com.example.data.CustomMod) -> Unit = {},
    onToggleCustomMod: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteCustomMod: (String) -> Unit = {},
    onSaveDreamsUiConfig: (com.example.data.DreamsUiConfig) -> Unit = {},
    onSaveDevStartupId: (String) -> Unit = {},
    onSetDevShowStartupIdOnSplash: (Boolean) -> Unit = {},
    onSetDevStartupIntroStyle: (com.example.data.StartupIntroStyle) -> Unit = {},
    onSetDevStartupSoundEnabled: (Boolean) -> Unit = {},
    onPreviewIntroVideo: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expandedBeliefId by remember { mutableStateOf<String?>(TncfContent.coreBeliefs.first().id) }
    var prayerAuthorName by remember { mutableStateOf(uiState.preferences.username) }
    var prayerMessage by remember { mutableStateOf("") }
    var showShareQrDialog by remember { mutableStateOf(false) }
    var showDeveloperDialog by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }
    var activeToast by remember { mutableStateOf<Toast?>(null) }

    fun showQuickToast(message: String) {
        activeToast?.cancel()
        activeToast = Toast.makeText(context, message, Toast.LENGTH_SHORT).also { it.show() }
    }

    LaunchedEffect(uiState.preferences.username) {
        if (prayerAuthorName.isBlank() && uiState.preferences.username.isNotBlank()) {
            prayerAuthorName = uiState.preferences.username
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletLayout = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = if (isTabletLayout) 28.dp else 20.dp,
                vertical = if (isTabletLayout) 22.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (isTabletLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            IdentityCrestCard(
                                onShareQr = { showShareQrDialog = true }
                            )
                            OptionalFeaturesCard(
                                itsAiEnabled = uiState.preferences.itsAiEnabled,
                                themesEnabled = uiState.preferences.themesEnabled,
                                onItsAiEnabledChange = onItsAiEnabledChange,
                                onThemesEnabledChange = onThemesEnabledChange,
                                onOpenItsAi = onOpenItsAi,
                                onOpenThemes = onOpenThemes
                            )
                            WhatWeBelieveSection(
                                expandedBeliefId = expandedBeliefId,
                                onToggleBelief = { id ->
                                    expandedBeliefId = if (expandedBeliefId == id) null else id
                                }
                            )
                            PrivacyNoticeCard()
                            RulesAndTosCard()
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            VisitUsCard(context = context)
                            FellowshipPhotosAboutCard(onOpenPhotos = onOpenPhotos)
                            PrayerConnectCard(
                                context = context,
                                prayerAuthorName = prayerAuthorName,
                                prayerMessage = prayerMessage,
                                prayerRequests = uiState.preferences.prayerRequests,
                                onAuthorNameChange = { prayerAuthorName = it },
                                onMessageChange = { prayerMessage = it },
                                onSavePrayer = {
                                    onAddPrayerRequest(prayerAuthorName, prayerMessage)
                                    prayerMessage = ""
                                },
                                onPrayForRequest = onPrayForRequest,
                                onToggleAnswered = onTogglePrayerAnswered,
                                onDeletePrayer = onDeletePrayerRequest
                            )
                            DisplayPreferencesCard(
                                uiState = uiState,
                                onThemeModeChange = onThemeModeChange,
                                onLargeReadingTextChange = onLargeReadingTextChange,
                                onPicturesBibleEnabledChange = onPicturesBibleEnabledChange,
                                onOpenBible = onOpenBible,
                                onReplaySplash = onReplaySplash,
                                onReplayAndroidSetup = onReplayAndroidSetup,
                                onTriggerNoticeNotification = onTriggerNoticeNotification,
                                onUpdateUsername = onUpdateUsername
                            )
                        }
                    }
                }
            } else {
                item {
                    IdentityCrestCard(
                        onShareQr = { showShareQrDialog = true }
                    )
                }
                item {
                    OptionalFeaturesCard(
                        itsAiEnabled = uiState.preferences.itsAiEnabled,
                        themesEnabled = uiState.preferences.themesEnabled,
                        onItsAiEnabledChange = onItsAiEnabledChange,
                        onThemesEnabledChange = onThemesEnabledChange,
                        onOpenItsAi = onOpenItsAi,
                        onOpenThemes = onOpenThemes
                    )
                }
                item {
                    WhatWeBelieveSection(
                        expandedBeliefId = expandedBeliefId,
                        onToggleBelief = { id ->
                            expandedBeliefId = if (expandedBeliefId == id) null else id
                        }
                    )
                }
                item { VisitUsCard(context = context) }
                item { FellowshipPhotosAboutCard(onOpenPhotos = onOpenPhotos) }
                item {
                    PrayerConnectCard(
                        context = context,
                        prayerAuthorName = prayerAuthorName,
                        prayerMessage = prayerMessage,
                        prayerRequests = uiState.preferences.prayerRequests,
                        onAuthorNameChange = { prayerAuthorName = it },
                        onMessageChange = { prayerMessage = it },
                        onSavePrayer = {
                            onAddPrayerRequest(prayerAuthorName, prayerMessage)
                            prayerMessage = ""
                        },
                        onPrayForRequest = onPrayForRequest,
                        onToggleAnswered = onTogglePrayerAnswered,
                        onDeletePrayer = onDeletePrayerRequest
                    )
                }
                item {
                    DisplayPreferencesCard(
                        uiState = uiState,
                        onThemeModeChange = onThemeModeChange,
                        onLargeReadingTextChange = onLargeReadingTextChange,
                        onPicturesBibleEnabledChange = onPicturesBibleEnabledChange,
                        onOpenBible = onOpenBible,
                        onReplaySplash = onReplaySplash,
                        onReplayAndroidSetup = onReplayAndroidSetup,
                        onTriggerNoticeNotification = onTriggerNoticeNotification,
                        onUpdateUsername = onUpdateUsername
                    )
                }
                item { PrivacyNoticeCard() }
                item { RulesAndTosCard() }
            }

            if (uiState.preferences.developerOptionsEnabled) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("about_dev_options_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BugReport,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "Developer Options",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "Edit greeting, banner, QR link & flags",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showDeveloperDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("about_open_dev_options_button")
                            ) {
                                Text("Open")
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME}) · “${TncfContent.MOTTO}”",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .minimumInteractiveComponentSize()
                            .clickable {
                                if (uiState.preferences.developerOptionsEnabled) {
                                    showDeveloperDialog = true
                                    showQuickToast("You are already a developer.")
                                } else {
                                    versionTapCount += 1
                                    val remaining = 50 - versionTapCount
                                    when {
                                        remaining <= 0 -> {
                                            versionTapCount = 0
                                            onSetDeveloperOptionsEnabled(true)
                                            showDeveloperDialog = true
                                            showQuickToast("Developer Options unlocked!")
                                        }
                                        remaining <= 5 || (versionTapCount >= 10 && versionTapCount % 5 == 0) -> {
                                            showQuickToast("You are $remaining ${if (remaining == 1) "step" else "steps"} away from Developer Options.")
                                        }
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("about_version_tap_target")
                    )
                }
            }
        }
    }
    if (showShareQrDialog) {
        ShareAppQrDialog(
            defaultAppUrl = uiState.preferences.devShareUrlOverride.ifBlank { TncfContent.APP_SHARE_URL },
            onDismiss = { showShareQrDialog = false }
        )
    }
    if (showDeveloperDialog) {
        DeveloperOptionsDialog(
            uiState = uiState,
            onSaveOverrides = onSaveDeveloperOverrides,
            onResetOverrides = onResetDeveloperOverrides,
            onToggleFeatureFlag = onToggleDevFeatureFlag,
            onResetAllFlags = onResetAllDevFlags,
            onSelectModLoader = onSelectDevModLoader,
            onToggleMod = onToggleDevMod,
            onEnableFabricLitePack = onEnableFabricLiteModPack,
            onDisableAllMods = onDisableAllDevMods,
            onResetMods = onResetAllDevMods,
            onSaveCustomMod = onSaveCustomMod,
            onToggleCustomMod = onToggleCustomMod,
            onDeleteCustomMod = onDeleteCustomMod,
            onSaveDreamsUiConfig = onSaveDreamsUiConfig,
            onSaveStartupId = onSaveDevStartupId,
            onSetShowStartupIdOnSplash = onSetDevShowStartupIdOnSplash,
            onSetStartupIntroStyle = onSetDevStartupIntroStyle,
            onSetStartupSoundEnabled = onSetDevStartupSoundEnabled,
            onPreviewIntroVideo = onPreviewIntroVideo,
            onItsAiEnabledChange = onItsAiEnabledChange,
            onThemesEnabledChange = onThemesEnabledChange,
            onPicturesBibleEnabledChange = onPicturesBibleEnabledChange,
            onReplayAndroidSetup = onReplayAndroidSetup,
            onReplaySplash = onReplaySplash,
            onLockDeveloperOptions = {
                onSetDeveloperOptionsEnabled(false)
                showQuickToast("Developer Options hidden.")
            },
            onDismiss = { showDeveloperDialog = false }
        )
    }
}

@Composable
private fun IdentityCrestCard(
    onShareQr: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = TncfContent.MOTTO,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlayfairDisplayFamily,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Image(
                painter = painterResource(id = R.drawable.img_official_tncf_logo),
                contentDescription = "TNCF Official Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(124.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = TncfContent.SHORT_NAME,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlayfairDisplayFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = TncfContent.FULL_NAME,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${TncfContent.MOTTO_REFERENCE} · UK Charity No. ${TncfContent.CHARITY_NUMBER}",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onShareQr,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_share_qr_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCode2,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share App (QR Code)")
            }
        }
    }
}

@Composable
private fun WhatWeBelieveSection(
    expandedBeliefId: String?,
    onToggleBelief: (String) -> Unit
) {
    Column {
        Text(
            text = "What We Believe",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TncfContent.coreBeliefs.forEach { belief ->
                val isExpanded = expandedBeliefId == belief.id
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onToggleBelief(belief.id) }
                        .testTag("about_belief_${belief.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = belief.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = belief.scriptureRef,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = belief.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisitUsCard(context: Context) {
    val requestParentalGate = LocalParentalGate.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Visit Us in Nottingham",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sunday School 9:30 AM · Sunday Worship 10:00 AM – 1:00 PM · Tuesday Bible Class 6:00 PM",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = TncfContent.PASTORAL_PHONE,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        requestParentalGate("Maps") {
                            val query = "St. Patrick's Church Hall, Back Lane, Nuthall, Nottingham NG16 1BT"
                            val geoUri = Uri.parse("geo:52.9922,-1.2336?q=" + Uri.encode(query))
                            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                            try {
                                context.startActivity(mapIntent)
                            } catch (_: Exception) {
                                val webMap = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://maps.google.com/?q=" + Uri.encode(query))
                                )
                                context.startActivity(webMap)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_directions_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Directions")
                }

                OutlinedButton(
                    onClick = {
                        requestParentalGate("the share menu") {
                            val inviteText = "Join us this Sunday (Worship 10:00 AM) at ${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME}) — ${TncfContent.VENUE_NAME}, ${TncfContent.CITY_ADDRESS}.\n\"${TncfContent.MOTTO}\" (${TncfContent.MOTTO_REFERENCE})"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, inviteText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Invite to TNCF"))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_invite_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Invite")
                }
            }
        }
    }
}

@Composable
private fun FellowshipPhotosAboutCard(onOpenPhotos: () -> Unit) {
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
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Fellowship Photo Gallery",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${TncfContent.fellowshipPhotos.size} photos · VBS 2026, Outreach & Church Family",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onOpenPhotos,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("about_open_photos_button")
            ) {
                Text("Photos")
            }
        }
    }
}

@Composable
private fun PrayerConnectCard(
    context: Context,
    prayerAuthorName: String,
    prayerMessage: String,
    prayerRequests: List<PrayerRequestItem>,
    onAuthorNameChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSavePrayer: () -> Unit,
    onPrayForRequest: (String) -> Unit,
    onToggleAnswered: (String) -> Unit,
    onDeletePrayer: (String) -> Unit
) {
    val requestParentalGate = LocalParentalGate.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Prayer Requests",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enter your name/username and prayer request below—no sign-in required. Stored on your device with quick sharing to fellowship groups.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = prayerAuthorName,
                onValueChange = onAuthorNameChange,
                placeholder = { Text("Your Name or Username") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_prayer_name_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = prayerMessage,
                onValueChange = onMessageChange,
                placeholder = { Text("Write your prayer request...") },
                minLines = 3,
                maxLines = 5,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_prayer_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSavePrayer,
                enabled = prayerAuthorName.isNotBlank() && prayerMessage.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_send_prayer_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddCircleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Post Prayer Request")
            }

            if (prayerRequests.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Prayer Requests (${prayerRequests.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    prayerRequests.forEach { item ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_prayer_item_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { onToggleAnswered(item.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (item.isAnswered) {
                                                Icons.Filled.CheckCircle
                                            } else {
                                                Icons.Outlined.RadioButtonUnchecked
                                            },
                                            contentDescription = if (item.isAnswered) "Mark active" else "Mark answered",
                                            tint = if (item.isAnswered) {
                                                MaterialTheme.colorScheme.secondary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.authorName} · ${item.dateLabel}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.message,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                textDecoration = if (item.isAnswered) {
                                                    TextDecoration.LineThrough
                                                } else {
                                                    TextDecoration.None
                                                }
                                            ),
                                            color = if (item.isAnswered) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeletePrayer(item.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete prayer request",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onPrayForRequest(item.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = if (item.prayingCount > 0) "Praying (${item.prayingCount})" else "Pray",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            requestParentalGate("the share menu") {
                                                val shareText = "Prayer Request from ${item.authorName}:\n\"${item.message}\"\n\n${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME})"
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Share Prayer Request"))
                                            }
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share", style = MaterialTheme.typography.labelMedium)
                                    }
                                    if (item.isAnswered) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "Answered",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DisplayPreferencesCard(
    uiState: TncfUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLargeReadingTextChange: (Boolean) -> Unit,
    onPicturesBibleEnabledChange: (Boolean) -> Unit,
    onOpenBible: () -> Unit,
    onReplaySplash: () -> Unit,
    onReplayAndroidSetup: () -> Unit,
    onTriggerNoticeNotification: () -> Unit,
    onUpdateUsername: (String) -> Unit
) {
    var editingUsername by remember(uiState.preferences.username) {
        mutableStateOf(uiState.preferences.username)
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Reading & Display",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your Fellowship Username",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = editingUsername,
                    onValueChange = { editingUsername = it },
                    placeholder = { Text("Enter your username") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("about_username_input")
                )
                Button(
                    onClick = { onUpdateUsername(editingUsername) },
                    enabled = editingUsername.trim() != uiState.preferences.username,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("about_save_username_button")
                ) {
                    Text("Save")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Appearance",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = uiState.preferences.themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ThemeMode.entries.size
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("about_theme_${mode.name.lowercase()}")
                    ) {
                        Text(mode.label)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Larger Reading Text",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Increase font size for scripture and church info",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = uiState.preferences.largeReadingText,
                    onCheckedChange = onLargeReadingTextChange,
                    modifier = Modifier.testTag("about_large_text_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Use a Pictures Bible?",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Show illustrated Bible artwork and story captions alongside chapters",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = uiState.preferences.picturesBibleEnabled,
                    onCheckedChange = onPicturesBibleEnabledChange,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("about_pictures_bible_switch")
                )
            }

            AnimatedVisibility(visible = uiState.preferences.picturesBibleEnabled) {
                OutlinedButton(
                    onClick = onOpenBible,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("about_open_pictures_bible_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Pictures Bible")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onReplayAndroidSetup,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_replay_setup_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Run App Setup Wizard")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onReplaySplash,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_replay_splash_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Welcome Loading Screen")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onTriggerNoticeNotification,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_send_notice_notification_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send This Week's Notice Notification")
            }
        }
    }
}

@Composable
private fun OptionalFeaturesCard(
    itsAiEnabled: Boolean,
    themesEnabled: Boolean,
    onItsAiEnabledChange: (Boolean) -> Unit,
    onThemesEnabledChange: (Boolean) -> Unit,
    onOpenItsAi: () -> Unit,
    onOpenThemes: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_optional_features_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Optional Features",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "its.ai and Themes are turned off by default. Switch them on here whenever you want them in the menu and navigation bar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "its.ai",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Family-safe AI fellowship companion",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = itsAiEnabled,
                    onCheckedChange = onItsAiEnabledChange,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("about_toggle_its_ai")
                )
            }

            AnimatedVisibility(visible = itsAiEnabled) {
                OutlinedButton(
                    onClick = onOpenItsAi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("about_open_its_ai_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open its.ai")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Themes",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Custom app color palettes (powered by its.ai)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = themesEnabled,
                    onCheckedChange = onThemesEnabledChange,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("about_toggle_themes")
                )
            }

            AnimatedVisibility(visible = themesEnabled) {
                OutlinedButton(
                    onClick = onOpenThemes,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("about_open_themes_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Themes")
                }
            }
        }
    }
}

@Composable
private fun PrivacyNoticeCard() {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_privacy_notice_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = "Family Safety & Privacy Guarantee",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Privacy & Under-13 Safety",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("about_under_13_badge")
            ) {
                Text(
                    text = "All Ages · Suitable for Under 13s",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Safe for children, teens, and families — with no ads, trackers, or accounts.",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your reading preferences, custom theme, saved favorite songs, optional nickname, and last opened Bible chapter stay privately on this device only. No analytics, advertising IDs, location tracking, or account harvesting are used anywhere in the TNCF app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "its.ai uses strict family-safe content filtering, never sends your nickname to the AI, and never asks for personal details. External websites, YouTube, maps, and share options include a quick grown-up check before leaving the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
