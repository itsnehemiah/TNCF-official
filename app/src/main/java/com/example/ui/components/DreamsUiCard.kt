package com.example.ui.components

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DreamAccentStyle
import com.example.data.DreamsAvatarStore
import com.example.data.DreamsUiConfig
import com.example.data.DreamsUiPinGate
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DreamsUiAvatar(
    avatarPath: String,
    accentColor: Color,
    pixelCrisp: Boolean,
    size: Dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, avatarPath) {
        value = if (avatarPath.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                val file = File(avatarPath)
                if (file.isFile) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(accentColor.copy(alpha = 0.18f))
            .border(width = 1.5.dp, color = accentColor, shape = shape)
    ) {
        val loaded = imageBitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = "Uploaded Minecraft avatar",
                contentScale = ContentScale.Crop,
                filterQuality = if (pixelCrisp) FilterQuality.None else FilterQuality.Low,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Crisp procedural fallback emblem (0 APK asset bytes).
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(size * 0.12f)
            ) {
                val w = this.size.width
                val h = this.size.height
                drawCircle(color = Color.White, radius = minOf(w, h) * 0.46f)
                val eyeR = minOf(w, h) * 0.065f
                drawCircle(
                    color = Color(0xFF0A0F0E),
                    radius = eyeR,
                    center = Offset(w * 0.34f, h * 0.40f)
                )
                drawCircle(
                    color = Color(0xFF0A0F0E),
                    radius = eyeR,
                    center = Offset(w * 0.66f, h * 0.40f)
                )
                drawArc(
                    color = Color(0xFF0A0F0E),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.25f, h * 0.42f),
                    size = Size(w * 0.50f, h * 0.34f),
                    style = Stroke(width = (minOf(w, h) * 0.07f).coerceAtLeast(2f), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DreamsUiCard(
    config: DreamsUiConfig,
    fallbackPlayerName: String,
    onUpdateConfig: (DreamsUiConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSavingAvatar by remember { mutableStateOf(false) }
    var isUnlocked by rememberSaveable { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    val accent = Color(config.accentStyle.primaryDarkHex)
    val deepBg = Color(config.accentStyle.darkBackgroundHex)
    val cardBg = Color(config.accentStyle.darkSurfaceHex)
    val displayPlayer = config.playerTag.ifBlank { fallbackPlayerName.ifBlank { "Player" } }

    fun attemptUnlock() {
        if (DreamsUiPinGate.verify(pinInput)) {
            isUnlocked = true
            pinInput = ""
            pinError = null
            Toast.makeText(context, "Dream's UI unlocked", Toast.LENGTH_SHORT).show()
        } else {
            pinError = "Incorrect PIN. Enter the 6-digit PIN."
            pinInput = ""
        }
    }

    // Zero-permission Android Photo Picker (compliant with Google Play policy).
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingAvatar = true
            scope.launch {
                val savedPath = DreamsAvatarStore.saveAvatar(
                    context = context,
                    sourceUri = uri,
                    previousPath = config.avatarPath
                )
                isSavingAvatar = false
                if (savedPath != null) {
                    onUpdateConfig(config.copy(avatarPath = savedPath, enabled = true))
                    Toast.makeText(context, "Minecraft avatar saved · Dream's UI ON", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not load that image. Please try a PNG or JPG.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (!isUnlocked) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = deepBg,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
            modifier = modifier
                .fillMaxWidth()
                .testTag("dreams_ui_locked_card")
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(deepBg, cardBg, accent.copy(alpha = 0.14f))
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Dream's UI locked",
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DREAM'S UI · LOCKED",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent
                        )
                        Text(
                            text = "Enter the 6-digit PIN to unlock avatar upload & theme controls.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                    if (config.enabled) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = accent.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "ON",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(6)
                            pinInput = digits
                            if (pinError != null) pinError = null
                        },
                        placeholder = { Text("Enter 6-digit PIN", color = Color.White.copy(alpha = 0.55f)) },
                        singleLine = true,
                        isError = pinError != null,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { attemptUnlock() }),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dreams_ui_pin_input")
                    )
                    Button(
                        onClick = ::attemptUnlock,
                        enabled = pinInput.length == 6,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color(0xFF07110E)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("dreams_ui_pin_unlock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Unlock Dream's UI", fontWeight = FontWeight.Bold)
                    }
                }

                pinError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        return
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (config.enabled) 1.5.dp else 1.dp,
            color = if (config.enabled) accent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dreams_ui_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Sleek Obsidian + Accent Hero Preview Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(deepBg, cardBg, accent.copy(alpha = 0.24f))
                        )
                    )
                    .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (config.enabled) accent else Color.Gray)
                        )
                        Text(
                            text = "DREAM'S UI",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { isUnlocked = false },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dreams_ui_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Lock Dream's UI controls",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Switch(
                            checked = config.enabled,
                            onCheckedChange = { next ->
                                onUpdateConfig(config.copy(enabled = next))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF06100C),
                                checkedTrackColor = accent
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dreams_ui_enable_switch")
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DreamsUiAvatar(
                        avatarPath = config.avatarPath,
                        accentColor = accent,
                        pixelCrisp = config.pixelCrisp,
                        size = 88.dp,
                        cornerRadius = 18.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = displayPlayer,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${config.accentStyle.label} · ${if (config.pixelCrisp) "Pixel Crisp" else "Smooth"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (config.enabled) "Active across app" else "Switched off",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            // Upload / Remove Minecraft Avatar buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isSavingAvatar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF07110E)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("dreams_ui_upload_avatar_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isSavingAvatar) "Saving…" else if (config.avatarPath.isBlank()) "Upload Avatar" else "Change Avatar",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (config.avatarPath.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            DreamsAvatarStore.deleteAvatarFile(context, config.avatarPath)
                            onUpdateConfig(config.copy(avatarPath = ""))
                            Toast.makeText(context, "Avatar reset to default emblem", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dreams_ui_remove_avatar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove uploaded avatar",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Accent palette selector
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "UI Glow Color",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DreamAccentStyle.entries.forEach { style ->
                        val chipColor = Color(style.primaryDarkHex)
                        FilterChip(
                            selected = config.accentStyle == style,
                            onClick = { onUpdateConfig(config.copy(accentStyle = style)) },
                            label = { Text(style.label, style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(chipColor)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dreams_ui_accent_${style.name.lowercase()}")
                        )
                    }
                }
            }

            // Optional Player Tag
            OutlinedTextField(
                value = config.playerTag,
                onValueChange = { raw ->
                    onUpdateConfig(config.copy(playerTag = raw.take(20)))
                },
                label = { Text("Display Tag (optional)") },
                placeholder = { Text(fallbackPlayerName.ifBlank { "Speedrunner" }) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dreams_ui_player_tag_input")
            )

            // Quick toggles: Pixel Crisp & Avatar HUD Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = config.pixelCrisp,
                    onClick = { onUpdateConfig(config.copy(pixelCrisp = !config.pixelCrisp)) },
                    label = { Text("Pixel Crisp") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dreams_ui_pixel_crisp_chip")
                )
                FilterChip(
                    selected = config.showHudPill,
                    onClick = { onUpdateConfig(config.copy(showHudPill = !config.showHudPill)) },
                    label = { Text("Top Avatar HUD") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dreams_ui_hud_pill_chip")
                )
            }

            Text(
                text = "Uses Android Photo Picker — zero storage permission needed. Saved locally at max 256×256 PNG.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Compact floating avatar HUD badge rendered across the app while Dream's UI is active.
 */
@Composable
fun DreamsUiHudOverlay(
    config: DreamsUiConfig,
    fallbackPlayerName: String,
    modifier: Modifier = Modifier
) {
    if (!config.enabled || !config.showHudPill) return
    val accent = Color(config.accentStyle.primaryDarkHex)
    val bg = Color(config.accentStyle.darkSurfaceHex).copy(alpha = 0.90f)
    val displayPlayer = config.playerTag.ifBlank { fallbackPlayerName.ifBlank { "Player" } }

    Box(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 8.dp, end = 12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = bg,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.82f)),
            shadowElevation = 6.dp,
            modifier = Modifier.testTag("dreams_ui_hud_pill")
        ) {
            Row(
                modifier = Modifier.padding(start = 5.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                DreamsUiAvatar(
                    avatarPath = config.avatarPath,
                    accentColor = accent,
                    pixelCrisp = config.pixelCrisp,
                    size = 38.dp,
                    cornerRadius = 999.dp
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = displayPlayer,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
