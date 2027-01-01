package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeveloperMode
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.CustomMod
import com.example.data.DevFeatureFlag
import com.example.data.DevFlagCategory
import com.example.data.DeveloperFeatureCatalog
import com.example.data.ModLoaderCatalog
import com.example.data.ModLoaderProfile
import com.example.data.TncfContent
import com.example.data.resolveDevFlag
import com.example.ui.TncfUiState
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class DevDialogTab(val label: String) {
    CUSTOMIZE("Customize"),
    FLAGS("Flags"),
    MODS("Mods")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperOptionsDialog(
    uiState: TncfUiState,
    onSaveOverrides: (customGreeting: String, bannerText: String, shareUrlOverride: String, showDebugBadge: Boolean) -> Unit,
    onResetOverrides: () -> Unit,
    onToggleFeatureFlag: (flagId: String, enabled: Boolean) -> Unit = { _, _ -> },
    onResetAllFlags: () -> Unit = {},
    onSelectModLoader: (ModLoaderProfile) -> Unit = {},
    onToggleMod: (modId: String, enabled: Boolean) -> Unit = { _, _ -> },
    onEnableFabricLitePack: () -> Unit = {},
    onDisableAllMods: () -> Unit = {},
    onResetMods: () -> Unit = {},
    onSaveCustomMod: (CustomMod) -> Unit = {},
    onToggleCustomMod: (modId: String, enabled: Boolean) -> Unit = { _, _ -> },
    onDeleteCustomMod: (modId: String) -> Unit = {},
    onSaveDreamsUiConfig: (com.example.data.DreamsUiConfig) -> Unit = {},
    onSaveStartupId: (String) -> Unit = {},
    onSetShowStartupIdOnSplash: (Boolean) -> Unit = {},
    onSetStartupIntroStyle: (com.example.data.StartupIntroStyle) -> Unit = {},
    onSetStartupSoundEnabled: (Boolean) -> Unit = {},
    onPreviewIntroVideo: () -> Unit = {},
    onItsAiEnabledChange: (Boolean) -> Unit,
    onThemesEnabledChange: (Boolean) -> Unit,
    onPicturesBibleEnabledChange: (Boolean) -> Unit,
    onReplayAndroidSetup: () -> Unit,
    onReplaySplash: () -> Unit,
    onLockDeveloperOptions: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = uiState.preferences

    var activeTab by remember { mutableStateOf(DevDialogTab.CUSTOMIZE) }
    var customGreeting by remember(prefs.devCustomGreeting) { mutableStateOf(prefs.devCustomGreeting) }
    var bannerText by remember(prefs.devBannerText) { mutableStateOf(prefs.devBannerText) }
    var shareUrlOverride by remember(prefs.devShareUrlOverride) { mutableStateOf(prefs.devShareUrlOverride) }
    var showDebugBadge by remember(prefs.devShowDebugBadge) { mutableStateOf(prefs.devShowDebugBadge) }
    var startupIdInput by remember(prefs.devStartupId) { mutableStateOf(prefs.devStartupId) }
    var savedToastText by remember { mutableStateOf<String?>(null) }
    var savedPictureCount by remember { mutableIntStateOf(0) }

    // 200-flag explorer state
    var flagSearch by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(DevFlagCategory.ALL) }
    var modifiedOnly by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        savedPictureCount = withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "verse_pictures")
            if (dir.isDirectory) dir.listFiles()?.count { it.isFile && it.name.endsWith(".jpg") } ?: 0 else 0
        }
    }

    val allFlags = remember { DeveloperFeatureCatalog.allFlags }
    val filteredFlags = remember(flagSearch, selectedCategory, modifiedOnly, prefs.devFeatureFlags) {
        val q = flagSearch.trim().lowercase()
        allFlags.filter { flag ->
            val matchCat = selectedCategory == DevFlagCategory.ALL || flag.category == selectedCategory
            val isModified = "${flag.id}:1" in prefs.devFeatureFlags || "${flag.id}:0" in prefs.devFeatureFlags
            val matchModified = !modifiedOnly || isModified
            val matchQuery = q.isEmpty() ||
                flag.title.lowercase().contains(q) ||
                flag.description.lowercase().contains(q) ||
                flag.id.lowercase().contains(q)
            matchCat && matchModified && matchQuery
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, LuminousGold.copy(alpha = 0.75f)),
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.96f)
                .widthIn(max = 600.dp)
                .testTag("developer_options_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightNavy)
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = LuminousGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.BugReport,
                                        contentDescription = null,
                                        tint = LuminousGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Developer Options",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = PlayfairDisplayFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftIvory
                                    )
                                )
                                Text(
                                    text = "${allFlags.size} flags · ${ModLoaderCatalog.TOTAL_MOD_COUNT} mods · ${prefs.devModLoader.displayName}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SoftIvory.copy(alpha = 0.82f)
                                    )
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dev_options_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close Developer Options",
                                tint = SoftIvory
                            )
                        }
                    }
                }

                // Tab switcher: Customize vs Flags (200)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        DevDialogTab.entries.forEachIndexed { index, tab ->
                            val label = when (tab) {
                                DevDialogTab.CUSTOMIZE -> "Customize"
                                DevDialogTab.FLAGS -> "Flags (${allFlags.size})"
                                DevDialogTab.MODS -> "Mods (3K)"
                            }
                            SegmentedButton(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = DevDialogTab.entries.size
                                ),
                                icon = {
                                    SegmentedButtonDefaults.Icon(active = activeTab == tab) {
                                        Icon(
                                            imageVector = when (tab) {
                                                DevDialogTab.CUSTOMIZE -> Icons.Outlined.Tune
                                                DevDialogTab.FLAGS -> Icons.Outlined.Flag
                                                DevDialogTab.MODS -> Icons.Outlined.Extension
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_tab_${tab.name.lowercase()}")
                            ) {
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (activeTab == DevDialogTab.MODS) {
                    ModLoadersTab(
                        selectedLoader = prefs.devModLoader,
                        modOverrides = prefs.devModOverrides,
                        customMods = prefs.devCustomMods,
                        onSelectLoader = onSelectModLoader,
                        onToggleMod = onToggleMod,
                        onEnableFabricLitePack = onEnableFabricLitePack,
                        onDisableAllMods = onDisableAllMods,
                        onResetMods = onResetMods,
                        onSaveCustomMod = onSaveCustomMod,
                        onToggleCustomMod = onToggleCustomMod,
                        onDeleteCustomMod = onDeleteCustomMod,
                        dreamsUiConfig = prefs.dreamsUiConfig,
                        fallbackPlayerName = prefs.username,
                        onSaveDreamsUiConfig = onSaveDreamsUiConfig,
                        modifier = Modifier.weight(1f)
                    )
                } else if (activeTab == DevDialogTab.CUSTOMIZE) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Real USB / ADB / System Developer Tools
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Usb,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Update via USB & System Tools",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Connect via USB with ADB enabled, then run the copied command from your computer to update TNCF without losing data.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    color = MidnightNavy,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "adb install -r TNCF.apk",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = LuminousGold
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("ADB USB Update", "adb install -r TNCF.apk"))
                                            Toast.makeText(context, "Copied: adb install -r TNCF.apk", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_copy_usb_cmd_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy ADB", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            try {
                                                context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                                            } catch (_: Exception) {
                                                try {
                                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                                } catch (_: Exception) {
                                                    Toast.makeText(context, "Open Settings → Developer Options", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_open_system_dev_options_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeveloperMode,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Phone Dev", maxLines = 1)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val qrDir = File(context.cacheDir, "shared_qr")
                                            var freedBytes = 0L
                                            if (qrDir.isDirectory) {
                                                qrDir.listFiles()?.forEach { f ->
                                                    freedBytes += f.length()
                                                    f.delete()
                                                }
                                            }
                                            val kb = freedBytes / 1024L
                                            Toast.makeText(context, "Cleared temp QR cache (${kb} KB freed)", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_clear_temp_cache_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CleaningServices,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Clear Cache", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val report = buildString {
                                                appendLine("TNCF Diagnostic Report")
                                                appendLine("App ID: ${BuildConfig.APPLICATION_ID}")
                                                appendLine("Startup ID: ${uiState.activeStartupId.ifBlank { "N/A" }}")
                                                appendLine("Version: ${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
                                                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                                                appendLine("Android API: ${Build.VERSION.SDK_INT}")
                                                appendLine("Songs: ${uiState.songsState.totalCount}")
                                                appendLine("Bible: ${uiState.bibleState.translation.name}")
                                                appendLine("Challenge Streak: ${prefs.challengeStreakCount} days (Best ${prefs.challengeBestScore}/10)")
                                                appendLine("Saved AI Verse Art: $savedPictureCount")
                                                appendLine("Photo Mode: ${prefs.photoStorageMode.label}")
                                                appendLine("Modified Flags: ${prefs.devFeatureFlags.size} / ${allFlags.size}")
                                            }
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("TNCF Diagnostics", report))
                                            Toast.makeText(context, "Copied full diagnostic report", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_copy_diagnostics_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy Report", maxLines = 1)
                                    }
                                }
                            }
                        }

                        // Startup ID Card
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Startup Intro & Startup ID",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Choose the app launch intro (classic red animation or your custom TNCF Mojang-font intro video) and manage your Startup ID.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                    com.example.data.StartupIntroStyle.entries.forEachIndexed { index, style ->
                                        SegmentedButton(
                                            selected = prefs.devStartupIntroStyle == style,
                                            onClick = {
                                                onSetStartupIntroStyle(style)
                                                Toast.makeText(context, "Startup intro set to ${style.label}", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = index,
                                                count = com.example.data.StartupIntroStyle.entries.size
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("dev_startup_style_${style.name.lowercase()}")
                                        ) {
                                            Text(style.label, maxLines = 1)
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onPreviewIntroVideo()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_preview_intro_video_button")
                                ) {
                                    Text("Play TNCF Intro Video Now")
                                }
                                DevSwitchRow(
                                    title = "Intro Sound Chime",
                                    subtitle = "Play TNCF's original ambient startup chime during the intro",
                                    checked = prefs.devStartupSoundEnabled,
                                    onCheckedChange = onSetStartupSoundEnabled,
                                    testTag = "dev_startup_sound_switch"
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Surface(
                                    color = MidnightNavy,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = uiState.activeStartupId.ifBlank { "Not generated" },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = LuminousGold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = if (prefs.devStartupId.isNotBlank()) "CUSTOM" else "SESSION",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = SoftIvory.copy(alpha = 0.78f)
                                            )
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = startupIdInput,
                                    onValueChange = { startupIdInput = it.take(120) },
                                    label = { Text("Custom Startup ID Override") },
                                    placeholder = { Text(uiState.sessionStartupId.ifBlank { "Paste Startup ID here" }) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dev_startup_id_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onSaveStartupId(startupIdInput)
                                            Toast.makeText(
                                                context,
                                                if (startupIdInput.isBlank()) "Reverted to session Startup ID" else "Startup ID saved",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_save_startup_id_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Save,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Save ID", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            val value = uiState.activeStartupId
                                            cm?.setPrimaryClip(ClipData.newPlainText("TNCF Startup ID", value))
                                            Toast.makeText(context, "Copied Startup ID", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_copy_startup_id_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy", maxLines = 1)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val stamp = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
                                            val token = java.util.UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
                                            val generated = "TNCF-$stamp-$token"
                                            startupIdInput = generated
                                            onSaveStartupId(generated)
                                            Toast.makeText(context, "Generated $generated", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_generate_startup_id_button")
                                    ) {
                                        Text("New ID", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            startupIdInput = ""
                                            onSaveStartupId("")
                                            Toast.makeText(context, "Using live session Startup ID", Toast.LENGTH_SHORT).show()
                                        },
                                        enabled = prefs.devStartupId.isNotBlank() || startupIdInput.isNotBlank(),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_clear_startup_id_button")
                                    ) {
                                        Text("Reset", maxLines = 1)
                                    }
                                }
                                DevSwitchRow(
                                    title = "Show Startup ID on Loading Screen",
                                    subtitle = "Display the active Startup ID above the splash progress bar",
                                    checked = prefs.devShowStartupIdOnSplash,
                                    onCheckedChange = onSetShowStartupIdOnSplash,
                                    testTag = "dev_show_startup_id_switch"
                                )
                            }
                        }

                        AppCheckDebugTokenCard()

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Build & Diagnostics",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                DiagnosticRow("App ID", BuildConfig.APPLICATION_ID)
                                DiagnosticRow("Startup ID", uiState.activeStartupId.ifBlank { "N/A" })
                                DiagnosticRow("Version", "${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
                                DiagnosticRow("Device", "${Build.MANUFACTURER} ${Build.MODEL}")
                                DiagnosticRow("Android SDK", "API ${Build.VERSION.SDK_INT}")
                                DiagnosticRow("Songs Loaded", uiState.songsState.totalCount.toString())
                                DiagnosticRow("Bible Translation", uiState.bibleState.translation.name)
                                DiagnosticRow("Challenge Streak", "${prefs.challengeStreakCount} days · Best ${prefs.challengeBestScore}/10")
                                DiagnosticRow("Saved AI Verse Art", "$savedPictureCount images")
                                DiagnosticRow("Photo Mode", prefs.photoStorageMode.label)
                                DiagnosticRow("Custom Flags", "${prefs.devFeatureFlags.size} / ${allFlags.size} changed")
                            }
                        }

                        Text(
                            text = "Customize App (Saved Locally)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = bannerText,
                            onValueChange = { bannerText = it; savedToastText = null },
                            label = { Text("Top Announcement Badge") },
                            placeholder = { Text("e.g. Easter Service 10:00 AM") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dev_banner_text_input")
                        )

                        OutlinedTextField(
                            value = customGreeting,
                            onValueChange = { customGreeting = it; savedToastText = null },
                            label = { Text("Menu Welcome Subtitle") },
                            placeholder = { Text("Leave blank for default greeting") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dev_greeting_input")
                        )

                        OutlinedTextField(
                            value = shareUrlOverride,
                            onValueChange = { shareUrlOverride = it; savedToastText = null },
                            label = { Text("Default QR Share App URL") },
                            placeholder = { Text(TncfContent.APP_SHARE_URL) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dev_share_url_input")
                        )

                        DevSwitchRow(
                            title = "Show DEV MODE Badge",
                            subtitle = "Display a gold DEV MODE pill on the main menu",
                            checked = showDebugBadge,
                            onCheckedChange = { showDebugBadge = it; savedToastText = null },
                            testTag = "dev_show_badge_switch"
                        )

                        if (savedToastText != null) {
                            Text(
                                text = savedToastText.orEmpty(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveOverrides(customGreeting, bannerText, shareUrlOverride, showDebugBadge)
                                    savedToastText = "Saved! Check the Main Menu & QR dialog."
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_save_overrides_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Apply")
                            }
                            OutlinedButton(
                                onClick = {
                                    customGreeting = ""
                                    bannerText = ""
                                    shareUrlOverride = ""
                                    showDebugBadge = false
                                    onResetOverrides()
                                    savedToastText = "Reset to church defaults."
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_reset_overrides_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset")
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "Quick Feature Switches",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        DevSwitchRow(
                            title = "its.ai Tab",
                            subtitle = "Show its.ai companion in navigation",
                            checked = prefs.itsAiEnabled,
                            onCheckedChange = onItsAiEnabledChange,
                            testTag = "dev_toggle_its_ai"
                        )
                        DevSwitchRow(
                            title = "Themes Tab",
                            subtitle = "Show AI Theme Studio in navigation",
                            checked = prefs.themesEnabled,
                            onCheckedChange = onThemesEnabledChange,
                            testTag = "dev_toggle_themes"
                        )
                        DevSwitchRow(
                            title = "Pictures Bible",
                            subtitle = "Show storybook illustrations on every verse",
                            checked = prefs.picturesBibleEnabled,
                            onCheckedChange = onPicturesBibleEnabledChange,
                            testTag = "dev_toggle_pictures_bible"
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onReplayAndroidSetup()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text("Setup Wizard", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onReplaySplash()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text("Replay Intro", maxLines = 1)
                            }
                        }

                        TextButton(
                            onClick = {
                                onLockDeveloperOptions()
                                onDismiss()
                            },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .minimumInteractiveComponentSize()
                                .testTag("dev_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hide & Lock Developer Options")
                        }
                    }
                } else {
                    // 200-Option Feature Flags Explorer
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = flagSearch,
                                onValueChange = { flagSearch = it },
                                placeholder = { Text("Search ${allFlags.size} options (e.g. confetti, serif, qr)…") },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                                },
                                trailingIcon = {
                                    if (flagSearch.isNotEmpty()) {
                                        IconButton(
                                            onClick = { flagSearch = "" },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dev_flags_search_input")
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                item(key = "cat_modified") {
                                    FilterChip(
                                        selected = modifiedOnly,
                                        onClick = { modifiedOnly = !modifiedOnly },
                                        label = { Text("Changed (${prefs.devFeatureFlags.size})", maxLines = 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                                items(DevFlagCategory.entries, key = { it.name }) { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat.label, maxLines = 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Showing ${filteredFlags.size} of ${allFlags.size} options",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            val summary = if (prefs.devFeatureFlags.isEmpty()) {
                                                "TNCF Developer Flags: all 200 options at default."
                                            } else {
                                                "TNCF Developer Flags (${prefs.devFeatureFlags.size} changed):\n" +
                                                    prefs.devFeatureFlags.sorted().joinToString("\n")
                                            }
                                            clipboard?.setPrimaryClip(ClipData.newPlainText("TNCF Dev Flags", summary))
                                            Toast.makeText(context, "Copied flag summary", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy", style = MaterialTheme.typography.labelMedium)
                                    }
                                    TextButton(
                                        onClick = {
                                            onResetAllFlags()
                                            Toast.makeText(context, "All 200 flags reset to defaults", Toast.LENGTH_SHORT).show()
                                        },
                                        enabled = prefs.devFeatureFlags.isNotEmpty(),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("dev_reset_all_flags_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.RestartAlt,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reset All", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredFlags, key = { it.id }) { flag ->
                                val isEnabled = resolveDevFlag(flag.id, prefs.devFeatureFlags, flag.defaultEnabled)
                                val isModified = "${flag.id}:1" in prefs.devFeatureFlags || "${flag.id}:0" in prefs.devFeatureFlags
                                DevFlagRowCard(
                                    flag = flag,
                                    checked = isEnabled,
                                    isModified = isModified,
                                    onCheckedChange = { checked ->
                                        onToggleFeatureFlag(flag.id, checked)
                                    }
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
private fun DevFlagRowCard(
    flag: DevFeatureFlag,
    checked: Boolean,
    isModified: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isModified) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isModified) LuminousGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = flag.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isModified) {
                        Surface(
                            color = LuminousGold,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "MODIFIED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DeepSanctuaryNavy
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = flag.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${flag.category.label} · ${flag.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dev_flag_${flag.id}")
            )
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DevSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        )
    }
}
