package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BuiltInMod
import com.example.data.CustomMod
import com.example.data.DreamsUiConfig
import com.example.data.ModCategory
import com.example.data.ModLoaderCatalog
import com.example.data.ModLoaderProfile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModLoadersTab(
    selectedLoader: ModLoaderProfile,
    modOverrides: Set<String>,
    customMods: List<CustomMod> = emptyList(),
    onSelectLoader: (ModLoaderProfile) -> Unit,
    onToggleMod: (modId: String, enabled: Boolean) -> Unit,
    onEnableFabricLitePack: () -> Unit,
    onDisableAllMods: () -> Unit,
    onResetMods: () -> Unit,
    onSaveCustomMod: (CustomMod) -> Unit = {},
    onToggleCustomMod: (modId: String, enabled: Boolean) -> Unit = { _, _ -> },
    onDeleteCustomMod: (modId: String) -> Unit = {},
    dreamsUiConfig: DreamsUiConfig = DreamsUiConfig(),
    fallbackPlayerName: String = "",
    onSaveDreamsUiConfig: (DreamsUiConfig) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var loaderFilter by remember { mutableStateOf<ModLoaderProfile?>(null) }
    var categoryFilter by remember { mutableStateOf(ModCategory.ALL) }
    var enabledOnly by remember { mutableStateOf(false) }
    var classicsOnly by remember { mutableStateOf(false) }
    var showBuilderDialog by remember { mutableStateOf(false) }
    var editingCustomMod by remember { mutableStateOf<CustomMod?>(null) }

    val allMods = remember { ModLoaderCatalog.allMods }
    val enabledCount = remember(modOverrides) { ModLoaderCatalog.countEnabled(modOverrides) }
    val overridesBytes = remember(modOverrides) { ModLoaderCatalog.estimateOverridesBytes(modOverrides) }

    val overridesFilterKey = if (enabledOnly) modOverrides else emptySet()
    val filteredMods = remember(searchQuery, loaderFilter, categoryFilter, enabledOnly, classicsOnly, overridesFilterKey) {
        val q = searchQuery.trim().lowercase()
        allMods.filter { mod ->
            val matchLoader = loaderFilter == null || mod.loader == loaderFilter
            val matchCategory = categoryFilter == ModCategory.ALL || mod.category == categoryFilter
            val matchClassic = !classicsOnly || mod.isClassic
            val matchEnabled = !enabledOnly ||
                ModLoaderCatalog.resolveModEnabled(mod.id, overridesFilterKey, mod.defaultEnabled)
            val matchQuery = q.isEmpty() ||
                mod.name.lowercase().contains(q) ||
                mod.summary.lowercase().contains(q) ||
                mod.codeLabel.lowercase().contains(q) ||
                mod.category.label.lowercase().contains(q) ||
                mod.loader.displayName.lowercase().contains(q) ||
                mod.uiElementsLabel.lowercase().contains(q) ||
                (mod.isClassic && "classic".contains(q))
            matchLoader && matchCategory && matchClassic && matchEnabled && matchQuery
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header_summary") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Extension,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Built-in Mod Loaders (${ModLoaderCatalog.TOTAL_MOD_COUNT})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "1,000 each · 0 MB",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "Active: ${selectedLoader.displayName} (${selectedLoader.uiQualityBadge}) · $enabledCount / ${ModLoaderCatalog.TOTAL_MOD_COUNT} mods on · Prefs ${overridesBytes} B",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Default: only Fabric Performance ON (${ModLoaderCatalog.defaultEnabledCount}) · ${ModLoaderCatalog.classicCount} Classics included",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Pure lightweight UI profiles — no external code, low RAM & storage on every phone.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "dreams_ui_section") {
                DreamsUiCard(
                    config = dreamsUiConfig,
                    fallbackPlayerName = fallbackPlayerName,
                    onUpdateConfig = onSaveDreamsUiConfig
                )
            }

            item(key = "loader_cards") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModLoaderProfile.entries.forEach { loader ->
                        val isSelected = selectedLoader == loader
                        val loaderModCount = when (loader) {
                            ModLoaderProfile.FABRIC -> ModLoaderCatalog.fabricCount
                            ModLoaderProfile.QUILT -> ModLoaderCatalog.quiltCount
                            ModLoaderProfile.NEOFORGE -> ModLoaderCatalog.neoforgeCount
                        }
                        val activeInLoader = remember(modOverrides, loader) {
                            ModLoaderCatalog.countEnabled(modOverrides, loader)
                        }
                        ModLoaderCard(
                            loader = loader,
                            isSelected = isSelected,
                            totalMods = loaderModCount,
                            activeMods = activeInLoader,
                            onSelect = {
                                onSelectLoader(loader)
                                Toast.makeText(
                                    context,
                                    "${loader.displayName} (${loader.uiQualityBadge}) active",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }

            item(key = "custom_mods_section") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Your Custom Mods (${customMods.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Build your own lightweight mods and pick exact UI elements.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = {
                                editingCustomMod = null
                                showBuilderDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("dev_add_custom_mod_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Add Custom Mod")
                        }
                        customMods.forEach { mod ->
                            CustomModRowCard(
                                mod = mod,
                                onToggle = { next -> onToggleCustomMod(mod.id, next) },
                                onEdit = {
                                    editingCustomMod = mod
                                    showBuilderDialog = true
                                },
                                onDelete = {
                                    onDeleteCustomMod(mod.id)
                                    Toast.makeText(context, "Deleted ${mod.name}", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }

            item(key = "quick_actions") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            onEnableFabricLitePack()
                            Toast.makeText(context, "Fabric Lite High-UI pack enabled", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dev_mods_enable_fabric_lite_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Fabric Lite Pack", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            onDisableAllMods()
                            Toast.makeText(context, "All ${ModLoaderCatalog.TOTAL_MOD_COUNT} mods disabled (ultra-lite)", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dev_mods_disable_all_button")
                    ) {
                        Text("Disable All", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = {
                            onResetMods()
                            Toast.makeText(context, "Reset: Fabric Performance only (${ModLoaderCatalog.defaultEnabledCount} on)", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dev_mods_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            item(key = "search_and_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search 3,000 built-in mods (1K per loader)…") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dev_mods_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = loaderFilter == null,
                                onClick = { loaderFilter = null },
                                label = { Text("All (${ModLoaderCatalog.TOTAL_MOD_COUNT})") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_mods_filter_all")
                            )
                        }
                        items(ModLoaderProfile.entries) { loader ->
                            val count = when (loader) {
                                ModLoaderProfile.FABRIC -> ModLoaderCatalog.fabricCount
                                ModLoaderProfile.QUILT -> ModLoaderCatalog.quiltCount
                                ModLoaderProfile.NEOFORGE -> ModLoaderCatalog.neoforgeCount
                            }
                            FilterChip(
                                selected = loaderFilter == loader,
                                onClick = { loaderFilter = if (loaderFilter == loader) null else loader },
                                label = { Text("${loader.displayName} ($count)") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_mods_filter_${loader.name.lowercase()}")
                            )
                        }
                        item {
                            FilterChip(
                                selected = classicsOnly,
                                onClick = { classicsOnly = !classicsOnly },
                                label = { Text("Classics (${ModLoaderCatalog.classicCount})") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_mods_filter_classics")
                            )
                        }
                        item {
                            FilterChip(
                                selected = enabledOnly,
                                onClick = { enabledOnly = !enabledOnly },
                                label = { Text("Enabled ($enabledCount)") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_mods_filter_enabled")
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ModCategory.entries) { category ->
                            FilterChip(
                                selected = categoryFilter == category,
                                onClick = { categoryFilter = category },
                                label = { Text(category.label) },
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
                            text = "Showing ${filteredMods.size} of ${ModLoaderCatalog.TOTAL_MOD_COUNT} mods",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Lite RAM • Instant Scroll",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            items(filteredMods, key = { it.id }) { mod ->
                val isEnabled = ModLoaderCatalog.resolveModEnabled(mod.id, modOverrides, mod.defaultEnabled)
                val isModified = ModLoaderCatalog.isModModified(mod.id, modOverrides)
                ModRowItem(
                    mod = mod,
                    checked = isEnabled,
                    isModified = isModified,
                    onCheckedChange = { next -> onToggleMod(mod.id, next) }
                )
            }
        }
    }

    if (showBuilderDialog) {
        CustomModBuilderDialog(
            initialMod = editingCustomMod,
            defaultLoader = selectedLoader,
            onSave = { saved ->
                onSaveCustomMod(saved)
                showBuilderDialog = false
                editingCustomMod = null
                Toast.makeText(context, "Saved mod: ${saved.name}", Toast.LENGTH_SHORT).show()
            },
            onDismiss = {
                showBuilderDialog = false
                editingCustomMod = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomModRowCard(
    mod: CustomMod,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val loaderColor = when (mod.loader) {
        ModLoaderProfile.FABRIC -> MaterialTheme.colorScheme.primary
        ModLoaderProfile.QUILT -> MaterialTheme.colorScheme.secondary
        ModLoaderProfile.NEOFORGE -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (mod.enabled) 1.5.dp else 1.dp,
            color = if (mod.enabled) loaderColor.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dev_custom_mod_card_${mod.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mod.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = loaderColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = mod.loader.displayName.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = loaderColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${mod.uiElements.size} UI elements · ${mod.estimatedBytes} B",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = mod.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dev_custom_mod_switch_${mod.id}")
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                mod.uiElements.take(6).forEach { el ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = el.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (mod.uiElements.size > 6) {
                    Text(
                        text = "+${mod.uiElements.size - 6} more",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dev_custom_mod_edit_${mod.id}")
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit")
                }
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dev_custom_mod_delete_${mod.id}")
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
private fun ModLoaderCard(
    loader: ModLoaderProfile,
    isSelected: Boolean,
    totalMods: Int,
    activeMods: Int,
    onSelect: () -> Unit
) {
    val accent = when (loader) {
        ModLoaderProfile.FABRIC -> MaterialTheme.colorScheme.primary
        ModLoaderProfile.QUILT -> MaterialTheme.colorScheme.secondary
        ModLoaderProfile.NEOFORGE -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            accent.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .testTag("dev_modloader_card_${loader.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Outlined.CheckCircle else Icons.Outlined.AutoAwesome,
                        contentDescription = if (isSelected) "Active loader" else null,
                        tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = loader.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accent.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = loader.tierLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = loader.tagline,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "$activeMods/$totalMods",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accent
                )
            }
            Text(
                text = loader.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniMeterBar(label = "UI Quality", filled = loader.uiDetailLevel, activeColor = accent)
                MiniMeterBar(label = "RAM Use", filled = loader.ramLevel, activeColor = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun MiniMeterBar(
    label: String,
    filled: Int,
    activeColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (index < filled) activeColor
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
            )
        }
    }
}

@Composable
private fun ModRowItem(
    mod: BuiltInMod,
    checked: Boolean,
    isModified: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val loaderColor = when (mod.loader) {
        ModLoaderProfile.FABRIC -> MaterialTheme.colorScheme.primary
        ModLoaderProfile.QUILT -> MaterialTheme.colorScheme.secondary
        ModLoaderProfile.NEOFORGE -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        color = if (isModified) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isModified) loaderColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dev_mod_row_${mod.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = mod.codeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = mod.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (mod.isClassic) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = loaderColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "CLASSIC",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = loaderColor,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = mod.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "UI: ${mod.uiElementsLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${mod.loader.displayName} · ${mod.category.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = loaderColor
                    )
                    Text(
                        text = "• ${mod.footprintLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dev_mod_switch_${mod.id}")
            )
        }
    }
}
