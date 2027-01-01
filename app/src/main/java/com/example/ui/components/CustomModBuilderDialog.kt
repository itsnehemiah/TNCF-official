package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CustomMod
import com.example.data.ModAccentPreset
import com.example.data.ModBorderPreset
import com.example.data.ModCategory
import com.example.data.ModCornerPreset
import com.example.data.ModLoaderProfile
import com.example.data.ModMotionPreset
import com.example.data.ModTextScalePreset
import com.example.data.ModUiElement
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SoftIvory
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomModBuilderDialog(
    initialMod: CustomMod? = null,
    defaultLoader: ModLoaderProfile = ModLoaderProfile.FABRIC,
    onSave: (CustomMod) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditing = initialMod != null
    var modName by remember(initialMod) { mutableStateOf(initialMod?.name.orEmpty()) }
    var summary by remember(initialMod) { mutableStateOf(initialMod?.summary.orEmpty()) }
    var selectedLoader by remember(initialMod) { mutableStateOf(initialMod?.loader ?: defaultLoader) }
    var selectedCategory by remember(initialMod) { mutableStateOf(initialMod?.category ?: ModCategory.UI_POLISH) }
    var selectedElements by remember(initialMod) {
        mutableStateOf(
            initialMod?.uiElements ?: setOf(ModUiElement.CARD_BORDERS, ModUiElement.BUTTON_CORNERS)
        )
    }
    var cornerPreset by remember(initialMod) { mutableStateOf(initialMod?.cornerPreset ?: ModCornerPreset.ROUNDED) }
    var borderPreset by remember(initialMod) { mutableStateOf(initialMod?.borderPreset ?: ModBorderPreset.CRISP) }
    var textScalePreset by remember(initialMod) { mutableStateOf(initialMod?.textScalePreset ?: ModTextScalePreset.STANDARD) }
    var motionPreset by remember(initialMod) { mutableStateOf(initialMod?.motionPreset ?: ModMotionPreset.INSTANT) }
    var accentPreset by remember(initialMod) { mutableStateOf(initialMod?.accentPreset ?: ModAccentPreset.DEFAULT) }
    var highContrast by remember(initialMod) { mutableStateOf(initialMod?.highContrast ?: false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val builderCategories = remember { ModCategory.entries.filter { it != ModCategory.ALL } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, LuminousGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .widthIn(max = 500.dp)
                .testTag("custom_mod_builder_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightNavy)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddCircleOutline,
                            contentDescription = null,
                            tint = LuminousGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (isEditing) "Edit Custom Mod" else "Create Custom Mod",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SoftIvory
                            )
                            Text(
                                text = "Choose exact UI elements · 0 MB extra assets",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftIvory.copy(alpha = 0.8f)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("custom_mod_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close mod builder",
                            tint = SoftIvory
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Live mini preview of chosen UI elements
                    val previewAccent = accentPreset.hex?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
                    val previewShape = RoundedCornerShape(
                        if (ModUiElement.BUTTON_CORNERS in selectedElements) cornerPreset.mediumDp.dp else 12.dp
                    )
                    val previewBorderWidth = if (ModUiElement.CARD_BORDERS in selectedElements) borderPreset.widthDp.dp else 1.dp
                    Surface(
                        shape = previewShape,
                        color = if (highContrast && ModUiElement.CONTRAST in selectedElements) {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(previewBorderWidth, previewAccent.copy(alpha = 0.72f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = modName.ifBlank { "Live UI Preview" },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (ModUiElement.FONT_WEIGHT in selectedElements) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedLoader.displayName} · ${selectedElements.size} UI elements selected",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = previewAccent
                                )
                            }
                            Surface(
                                shape = previewShape,
                                color = previewAccent
                            ) {
                                Text(
                                    text = selectedLoader.tierLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = modName,
                        onValueChange = {
                            modName = it.take(48)
                            errorMessage = null
                        },
                        label = { Text("Mod Name") },
                        placeholder = { Text("e.g., Crisp Fabric Reading UI") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_mod_name_input")
                    )

                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it.take(120) },
                        label = { Text("Short Description (optional)") },
                        placeholder = { Text("What UI tweak does this mod apply?") },
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_mod_summary_input")
                    )

                    // Mod Loader selector
                    Text(
                        text = "Target Mod Loader",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ModLoaderProfile.entries.forEachIndexed { index, loader ->
                            SegmentedButton(
                                selected = selectedLoader == loader,
                                onClick = { selectedLoader = loader },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ModLoaderProfile.entries.size
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("custom_mod_loader_${loader.name.lowercase()}")
                            ) {
                                Text(loader.displayName, maxLines = 1)
                            }
                        }
                    }

                    // Selectable UI Elements
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Choose UI Elements (${selectedElements.size}/${ModUiElement.entries.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ModUiElement.entries.forEach { element ->
                            val isChosen = element in selectedElements
                            FilterChip(
                                selected = isChosen,
                                onClick = {
                                    errorMessage = null
                                    selectedElements = if (isChosen) {
                                        selectedElements - element
                                    } else {
                                        selectedElements + element
                                    }
                                },
                                label = { Text(element.label) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("custom_mod_element_${element.name.lowercase()}")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Category selector
                    Text(
                        text = "Mod Category",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        builderCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    // Conditional UI tuning controls for selected elements
                    if (ModUiElement.BUTTON_CORNERS in selectedElements) {
                        Text(
                            text = "Corner Roundness",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ModCornerPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = cornerPreset == preset,
                                    onClick = { cornerPreset = preset },
                                    label = { Text(preset.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    if (ModUiElement.CARD_BORDERS in selectedElements) {
                        Text(
                            text = "Border Thickness",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ModBorderPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = borderPreset == preset,
                                    onClick = { borderPreset = preset },
                                    label = { Text(preset.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    if (ModUiElement.TYPOGRAPHY_SCALE in selectedElements) {
                        Text(
                            text = "Text Size Scale",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ModTextScalePreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = textScalePreset == preset,
                                    onClick = { textScalePreset = preset },
                                    label = { Text(preset.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    if (ModUiElement.MOTION in selectedElements) {
                        Text(
                            text = "Motion & Transitions",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ModMotionPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = motionPreset == preset,
                                    onClick = { motionPreset = preset },
                                    label = { Text(preset.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    if (ModUiElement.HEADER_TINT in selectedElements ||
                        ModUiElement.FAB_STYLE in selectedElements ||
                        ModUiElement.BADGE_STYLE in selectedElements
                    ) {
                        Text(
                            text = "Accent Color Tint",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ModAccentPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = accentPreset == preset,
                                    onClick = { accentPreset = preset },
                                    leadingIcon = if (preset.hex != null) {
                                        {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(preset.hex))
                                            )
                                        }
                                    } else null,
                                    label = { Text(preset.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    if (ModUiElement.CONTRAST in selectedElements) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "High Contrast UI",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Sharper outlines and stronger text clarity",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = highContrast,
                                onCheckedChange = { highContrast = it },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("custom_mod_contrast_switch")
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val cleanName = modName.trim()
                            when {
                                cleanName.isEmpty() -> errorMessage = "Enter a name for your mod."
                                selectedElements.isEmpty() -> errorMessage = "Choose at least one UI element."
                                else -> {
                                    val savedMod = CustomMod(
                                        id = initialMod?.id ?: "cmod_${UUID.randomUUID().toString().take(8)}",
                                        name = cleanName,
                                        summary = summary.trim().ifBlank {
                                            "Custom ${selectedLoader.displayName} UI mod (${selectedElements.size} elements)"
                                        },
                                        loader = selectedLoader,
                                        category = selectedCategory,
                                        uiElements = selectedElements,
                                        cornerPreset = cornerPreset,
                                        borderPreset = borderPreset,
                                        textScalePreset = textScalePreset,
                                        motionPreset = motionPreset,
                                        accentPreset = accentPreset,
                                        highContrast = highContrast,
                                        enabled = initialMod?.enabled ?: true,
                                        createdAtMillis = initialMod?.createdAtMillis ?: System.currentTimeMillis()
                                    )
                                    onSave(savedMod)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("custom_mod_save_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEditing) "Update Mod" else "Save Mod")
                    }
                }
            }
        }
    }
}
