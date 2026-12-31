package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SongScriptMode
import com.example.data.WorshipSong
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory

/**
 * Live worship-leader keypad to jump directly to any original VerseVIEW number (`VV-104`)
 * or sequential Other # (`#207629`).
 */
@Composable
fun SongNumberJumpDialog(
    allSongs: List<WorshipSong>,
    onSelectSong: (WorshipSong) -> Unit,
    onDismiss: () -> Unit
) {
    var digits by remember { mutableStateOf("") }
    var searchOther by remember { mutableStateOf(false) }

    val targetNum = digits.toIntOrNull()
    val matchedSong = remember(targetNum, searchOther, allSongs) {
        if (targetNum == null || targetNum <= 0) {
            null
        } else {
            val exact = if (searchOther) {
                allSongs.firstOrNull { !it.hasVerseViewNumber && it.numericLabelValue == targetNum }
            } else {
                allSongs.firstOrNull { it.isDirectVerseViewSong && it.verseViewNumeric == targetNum }
                    ?: allSongs.firstOrNull { it.verseViewNumeric == targetNum }
            }
            exact ?: allSongs.firstOrNull { it.numericLabelValue == targetNum }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jump to Song #",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("song_jump_close")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close number pad"
                        )
                    }
                }

                // Prefix selector: VerseVIEW vs Other #
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (!searchOther) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { searchOther = false }
                            .testTag("song_jump_prefix_vv")
                    ) {
                        Text(
                            text = "VV- (Original)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (!searchOther) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    Surface(
                        color = if (searchOther) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { searchOther = true }
                            .testTag("song_jump_prefix_other")
                    ) {
                        Text(
                            text = "# (Other)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (searchOther) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }

                // Display + live preview
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (digits.isEmpty()) {
                                if (searchOther) "#______" else "VV-____"
                            } else {
                                if (searchOther) "#$digits" else "VV-$digits"
                            },
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("song_jump_display")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when {
                                digits.isEmpty() -> "Enter a song number to jump right to it"
                                matchedSong != null -> "${matchedSong.displayBadge} · ${matchedSong.title}"
                                else -> "No song matches that number yet"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (matchedSong != null) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Keypad grid
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "DEL")
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { key ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            when (key) {
                                                "C" -> digits = ""
                                                "DEL" -> if (digits.isNotEmpty()) digits = digits.dropLast(1)
                                                else -> if (digits.length < 7) digits += key
                                            }
                                        }
                                        .testTag("song_jump_key_$key")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                                contentDescription = "Backspace",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { matchedSong?.let { onSelectSong(it) } },
                    enabled = matchedSong != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("song_jump_go_button")
                ) {
                    Text(
                        text = if (matchedSong != null) "Open ${matchedSong.displayBadge}" else "Open Song"
                    )
                }
            }
        }
    }
}

/**
 * Full-screen distraction-free Stage / Projection Mode inspired by VerseVIEW live slides.
 */
@Composable
fun SongPresentationDialog(
    song: WorshipSong,
    initialStanzaIndex: Int,
    scriptMode: SongScriptMode,
    onDismiss: () -> Unit
) {
    val stanzas = song.stanzas
    var currentIndex by remember(song.id) {
        mutableIntStateOf(initialStanzaIndex.coerceIn(0, (stanzas.size - 1).coerceAtLeast(0)))
    }
    var stageFontSp by remember { mutableIntStateOf(26) }
    val activeStanza = stanzas.getOrNull(currentIndex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MidnightNavy, DeepSanctuaryNavy)
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top minimal stage header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = LuminousGold,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = song.displayBadge,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DeepSanctuaryNavy
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = if (song.hasTranslit && scriptMode == SongScriptMode.MANGLISH && song.altTitle.isNotBlank()) {
                                song.altTitle
                            } else {
                                song.title
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = SoftIvory
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { stageFontSp = (stageFontSp - 2).coerceAtLeast(18) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = "Smaller slide lyrics",
                                tint = SoftIvory
                            )
                        }
                        IconButton(
                            onClick = { stageFontSp = (stageFontSp + 2).coerceAtMost(42) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Larger slide lyrics",
                                tint = SoftIvory
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("song_stage_close")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Exit Stage View",
                                tint = SoftIvory
                            )
                        }
                    }
                }

                HorizontalDivider(color = LuminousGold.copy(alpha = 0.25f))

                // Centered slide lyrics
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (activeStanza != null) {
                        AnimatedContent(
                            targetState = activeStanza to currentIndex,
                            transitionSpec = {
                                fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                            },
                            label = "stage_slide"
                        ) { (stanza, idx) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Surface(
                                    color = LuminousGold.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "${stanza.label} · Slide ${idx + 1} / ${stanzas.size}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = LuminousGold,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                    )
                                }

                                if (!song.hasTranslit || stanza.translit.isBlank()) {
                                    Text(
                                        text = stanza.text,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = stageFontSp.sp,
                                            lineHeight = (stageFontSp + 12).sp,
                                            fontWeight = FontWeight.Medium,
                                            color = SoftIvory
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    if (scriptMode != SongScriptMode.MANGLISH) {
                                        Text(
                                            text = stanza.text,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontSize = stageFontSp.sp,
                                                lineHeight = (stageFontSp + 12).sp,
                                                fontWeight = FontWeight.Medium,
                                                color = SoftIvory
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (scriptMode == SongScriptMode.BOTH) {
                                        HorizontalDivider(
                                            color = LuminousGold.copy(alpha = 0.3f),
                                            modifier = Modifier.width(120.dp)
                                        )
                                    }
                                    if (scriptMode != SongScriptMode.MALAYALAM) {
                                        Text(
                                            text = stanza.translit,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = (stageFontSp - 4).coerceAtLeast(16).sp,
                                                lineHeight = (stageFontSp + 6).sp,
                                                fontStyle = if (scriptMode == SongScriptMode.BOTH) FontStyle.Italic else FontStyle.Normal,
                                                color = SoftIvory.copy(alpha = 0.88f)
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Stanza Quick-Jump Pills (great for jumping straight back to Chorus!)
                if (stanzas.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(stanzas) { idx, st ->
                            val selected = idx == currentIndex
                            Surface(
                                color = if (selected) LuminousGold else SoftIvory.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { currentIndex = idx }
                            ) {
                                Text(
                                    text = st.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) DeepSanctuaryNavy else SoftIvory
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = LuminousGold.copy(alpha = 0.25f))

                // Bottom slide navigation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex -= 1 },
                        enabled = currentIndex > 0,
                        border = BorderStroke(1.dp, SoftIvory.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("song_stage_prev")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Prev Slide")
                    }

                    Text(
                        text = "${currentIndex + 1} / ${stanzas.size}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = LuminousGold,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Button(
                        onClick = { if (currentIndex < stanzas.lastIndex) currentIndex += 1 },
                        enabled = currentIndex < stanzas.lastIndex,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuminousGold,
                            contentColor = DeepSanctuaryNavy
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("song_stage_next")
                    ) {
                        Text("Next Slide")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
