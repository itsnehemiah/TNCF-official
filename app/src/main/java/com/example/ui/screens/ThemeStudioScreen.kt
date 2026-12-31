package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AdvancedThemeConfig
import com.example.data.CustomThemePalette
import com.example.data.ItsAiPresetPalettes
import com.example.data.ThemeMode
import com.example.data.recommendedSkyForPalette
import com.example.data.toHexLabel
import com.example.data.wcagContrastRatio
import com.example.data.wcagGradeLabel
import com.example.ui.ItsAiUiState
import com.example.ui.ItsAiViewModel
import com.example.ui.components.SkyAtmosphereThumbnail
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite

private val QUICK_THEME_PROMPTS = listOf(
    "Cathedral sapphire & gold",
    "Northern lights emerald",
    "Warm sunset amber",
    "Peaceful olive garden",
    "Cedar & linen ivory",
    "Royal plum & gold",
    "Soft dawn rose"
)

private data class StudioTabItem(
    val label: String,
    val icon: ImageVector
)

private val STUDIO_TABS = listOf(
    StudioTabItem("Palettes", Icons.Filled.Palette),
    StudioTabItem("Atmosphere", Icons.Outlined.Nightlight),
    StudioTabItem("Style", Icons.Outlined.Tune),
    StudioTabItem("Color Lab", Icons.Outlined.ColorLens)
)

@Composable
fun ThemeStudioScreen(
    activeCustomTheme: CustomThemePalette?,
    themeMode: ThemeMode = ThemeMode.LIGHT,
    themeConfig: AdvancedThemeConfig = AdvancedThemeConfig(),
    savedPalettes: List<CustomThemePalette> = emptyList(),
    onApplyCustomTheme: (CustomThemePalette) -> Unit,
    onResetCustomTheme: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onUpdateThemeConfig: (AdvancedThemeConfig) -> Unit = {},
    onResetThemeConfig: () -> Unit = {},
    onSaveCustomPalette: (CustomThemePalette) -> Unit = {},
    onDeleteSavedPalette: (String) -> Unit = {},
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    itsAiViewModel: ItsAiViewModel = viewModel()
) {
    val state by itsAiViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxContentWidth = if (maxWidth >= 680.dp) 820.dp else 600.dp

        Column(
            modifier = Modifier
                .widthIn(max = maxContentWidth)
                .fillMaxSize()
                .align(Alignment.TopCenter)
        ) {
            ThemeStudioHeader(
                activePaletteName = activeCustomTheme?.name ?: "TNCF Classic",
                skyLabel = themeConfig.skyPreset.label,
                onNavigateBack = onNavigateBack
            )

            // Live miniature app preview banner pinned under header
            LiveThemePreviewBanner(
                palette = if (activeTab == 0) state.generatedTheme else (activeCustomTheme ?: state.generatedTheme),
                themeConfig = themeConfig,
                isDark = isDark,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            ScrollableTabRow(
                selectedTabIndex = activeTab,
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                STUDIO_TABS.forEachIndexed { index, tab ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        text = { Text(tab.label) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("theme_studio_tab_${tab.label.lowercase().replace(" ", "_")}")
                    )
                }
            }

            when (activeTab) {
                0 -> PalettesTabContent(
                    state = state,
                    activeCustomTheme = activeCustomTheme,
                    savedPalettes = savedPalettes,
                    themeConfig = themeConfig,
                    onPromptChange = itsAiViewModel::updateThemePrompt,
                    onGenerate = itsAiViewModel::generateTheme,
                    onSelectPreset = itsAiViewModel::selectPresetTheme,
                    onApplyTheme = onApplyCustomTheme,
                    onApplyWithSky = { palette ->
                        val matchedSky = recommendedSkyForPalette(palette)
                        onApplyCustomTheme(palette)
                        onUpdateThemeConfig(themeConfig.copy(skyPreset = matchedSky))
                        Toast.makeText(context, "Applied ${palette.name} + ${matchedSky.label}", Toast.LENGTH_SHORT).show()
                    },
                    onSavePalette = { palette ->
                        onSaveCustomPalette(palette)
                        Toast.makeText(context, "Saved \"${palette.name}\" to your library", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteSavedPalette = onDeleteSavedPalette,
                    onResetTheme = onResetCustomTheme,
                    modifier = Modifier.weight(1f)
                )
                1 -> AtmosphereTabContent(
                    themeConfig = themeConfig,
                    isDark = isDark,
                    onUpdateThemeConfig = onUpdateThemeConfig,
                    modifier = Modifier.weight(1f)
                )
                2 -> StyleTabContent(
                    themeMode = themeMode,
                    themeConfig = themeConfig,
                    onThemeModeChange = onThemeModeChange,
                    onUpdateThemeConfig = onUpdateThemeConfig,
                    onResetConfig = onResetThemeConfig,
                    modifier = Modifier.weight(1f)
                )
                else -> ColorLabTabContent(
                    initialPalette = activeCustomTheme ?: state.generatedTheme,
                    onApplyAndSave = { palette, save ->
                        if (save) onSaveCustomPalette(palette)
                        onApplyCustomTheme(palette)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ThemeStudioHeader(
    activePaletteName: String,
    skyLabel: String,
    onNavigateBack: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("themes_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "Theme Studio",
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.nav_themes),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$activePaletteName  •  $skyLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveThemePreviewBanner(
    palette: CustomThemePalette,
    themeConfig: AdvancedThemeConfig,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isDark) Color(palette.darkBackgroundHex) else Color(palette.lightBackgroundHex)
    val fgColor = if (isDark) Color(palette.secondaryHex) else Color(palette.primaryHex)
    val ratio = wcagContrastRatio(fgColor, bgColor)
    val grade = wcagGradeLabel(ratio)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
    ) {
        SkyAtmosphereThumbnail(
            preset = themeConfig.skyPreset,
            isDark = isDark,
            amoledTrueBlack = themeConfig.amoledTrueBlack,
            ambientGlowIntensity = themeConfig.ambientGlowIntensity,
            modifier = Modifier.fillMaxSize()
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.92f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    Box(Modifier.size(22.dp).clip(CircleShape).background(Color(palette.primaryHex)))
                    Box(Modifier.size(22.dp).clip(CircleShape).background(Color(palette.secondaryHex)))
                    Box(Modifier.size(22.dp).clip(CircleShape).background(Color(palette.tertiaryHex)))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = palette.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${themeConfig.cornerStyle.label} • ${themeConfig.surfaceStyle.label} • ${themeConfig.typographyStyle.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = if (ratio >= 4.5f) Color(0xFF1E8E3E).copy(alpha = 0.16f) else Color(0xFFD93025).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "$grade ${"%.1f".format(ratio)}:1",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (ratio >= 4.5f) Color(0xFF1E8E3E) else Color(0xFFD93025),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PalettesTabContent(
    state: ItsAiUiState,
    activeCustomTheme: CustomThemePalette?,
    savedPalettes: List<CustomThemePalette>,
    themeConfig: AdvancedThemeConfig,
    onPromptChange: (String) -> Unit,
    onGenerate: (String?) -> Unit,
    onSelectPreset: (CustomThemePalette) -> Unit,
    onApplyTheme: (CustomThemePalette) -> Unit,
    onApplyWithSky: (CustomThemePalette) -> Unit,
    onSavePalette: (CustomThemePalette) -> Unit,
    onDeleteSavedPalette: (String) -> Unit,
    onResetTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!state.isLiveConnected) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(R.string.its_ai_preview_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // AI Generator Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Design with its.ai",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Describe any sanctuary mood, season, or color pair to generate an accessible Material 3 palette.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.themePrompt,
                        onValueChange = onPromptChange,
                        placeholder = { Text("e.g. peaceful olive garden, stained glass dawn…") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("its_ai_theme_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QUICK_THEME_PROMPTS.forEach { idea ->
                            FilterChip(
                                selected = state.themePrompt.equals(idea, ignoreCase = true),
                                onClick = { onGenerate(idea) },
                                label = { Text(idea) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onGenerate(null) },
                        enabled = !state.isGeneratingTheme,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("its_ai_generate_theme_button")
                    ) {
                        if (state.isGeneratingTheme) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Crafting palette…")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Palette with its.ai")
                        }
                    }
                    state.themeError?.let { error ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    state.themeNotice?.let { notice ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(notice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Selected Palette Action Card
        item {
            val preview = state.generatedTheme
            val isApplied = activeCustomTheme?.id == preview.id
            val matchedSky = recommendedSkyForPalette(preview)
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, Color(preview.primaryHex).copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(preview.primaryHex), Color(preview.tertiaryHex))
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = preview.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlayfairDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PureWhite
                            )
                            Text(
                                text = preview.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.92f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColorSwatchDot("Primary", preview.primaryHex, Modifier.weight(1f))
                        ColorSwatchDot("Accent", preview.secondaryHex, Modifier.weight(1f))
                        ColorSwatchDot("Tertiary", preview.tertiaryHex, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onApplyTheme(preview) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("its_ai_apply_theme_button")
                        ) {
                            if (isApplied) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Applied")
                            } else {
                                Text("Apply")
                            }
                        }
                        OutlinedButton(
                            onClick = { onApplyWithSky(preview) },
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("its_ai_apply_with_sky_button")
                        ) {
                            Text("+ ${matchedSky.label}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(
                            onClick = { onSavePalette(preview) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("save_palette_button")
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save palette to library")
                        }
                    }
                    if (activeCustomTheme != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = onResetTheme,
                            modifier = Modifier
                                .align(Alignment.End)
                                .minimumInteractiveComponentSize()
                                .testTag("its_ai_reset_theme_button")
                        ) {
                            Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset to TNCF Classic")
                        }
                    }
                }
            }
        }

        // Saved Custom Palettes
        if (savedPalettes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your Saved Palettes (${savedPalettes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    savedPalettes.forEach { saved ->
                        PaletteListRow(
                            palette = saved,
                            isSelected = state.generatedTheme.id == saved.id,
                            isActive = activeCustomTheme?.id == saved.id,
                            onClick = { onSelectPreset(saved) },
                            onDelete = { onDeleteSavedPalette(saved.id) }
                        )
                    }
                }
            }
        }

        // Curated Gallery (10 palettes)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Curated Palettes (${ItsAiPresetPalettes.allPresets.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                ItsAiPresetPalettes.allPresets.forEach { preset ->
                    PaletteListRow(
                        palette = preset,
                        isSelected = state.generatedTheme.id == preset.id,
                        isActive = activeCustomTheme?.id == preset.id,
                        onClick = { onSelectPreset(preset) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaletteListRow(
    palette: CustomThemePalette,
    isSelected: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color(palette.primaryHex) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                Box(Modifier.size(26.dp).clip(CircleShape).background(Color(palette.primaryHex)))
                Box(Modifier.size(26.dp).clip(CircleShape).background(Color(palette.secondaryHex)))
                Box(Modifier.size(26.dp).clip(CircleShape).background(Color(palette.tertiaryHex)))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = palette.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = palette.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isActive) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Active theme",
                    tint = Color(palette.primaryHex),
                    modifier = Modifier.size(20.dp)
                )
            }
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete saved palette",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchDot(
    label: String,
    hex: Long,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(hex))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = hex.toHexLabel(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
