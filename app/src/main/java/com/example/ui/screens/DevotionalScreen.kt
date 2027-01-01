package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DevotionalCatalog
import com.example.data.DevotionalEntry
import com.example.ui.components.LocalParentalGate
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory

@Composable
fun DevotionalScreen(
    onOpenBibleChapter: (bookId: String, chapter: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    var selectedTopic by remember { mutableStateOf("All") }
    var activeIndex by remember { mutableIntStateOf(0) }

    val filtered = remember(selectedTopic) {
        if (selectedTopic == "All") DevotionalCatalog.entries
        else DevotionalCatalog.entries.filter { it.topic == selectedTopic }
    }
    val featured = filtered[activeIndex % filtered.size]

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Daily Devotional",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pick a topic or shuffle a fresh Scripture reflection.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DevotionalCatalog.topics) { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = {
                                selectedTopic = topic
                                activeIndex = 0
                            },
                            label = { Text(topic) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("devotional_topic_${topic.lowercase()}")
                        )
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    DeepSanctuaryNavy,
                                    MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = LuminousGold.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = featured.topic.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = LuminousGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "“${featured.verseText}”",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlayfairDisplayFamily,
                                fontStyle = FontStyle.Italic
                            ),
                            color = SoftIvory
                        )
                        Text(
                            text = "— ${featured.reference}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = LuminousGold
                        )
                        Text(
                            text = featured.reflection,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftIvory.copy(alpha = 0.90f)
                        )
                        Surface(
                            color = SoftIvory.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Prayer: ${featured.prayerLine}",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = SoftIvory.copy(alpha = 0.92f),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenBibleChapter(featured.bookId, featured.chapter) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("devotional_open_bible_button")
                            ) {
                                Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Read Chapter")
                            }
                            OutlinedButton(
                                onClick = { activeIndex++ },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("devotional_next_button")
                            ) {
                                Icon(Icons.Outlined.Casino, contentDescription = null, tint = SoftIvory, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Next", color = SoftIvory)
                            }
                            OutlinedButton(
                                onClick = {
                                    val shareText = "“${featured.verseText}”\n— ${featured.reference}\n\n${featured.reflection}\n\nPrayer: ${featured.prayerLine}"
                                    requestParentalGate("the share menu") {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Devotional"))
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("devotional_share_button")
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = "Share devotional", tint = SoftIvory, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "More Reflections (${filtered.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(filtered, key = { it.id }) { entry: DevotionalEntry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (entry.id == featured.id) 1.5.dp else 1.dp,
                        color = if (entry.id == featured.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = entry.reference,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = entry.topic,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = entry.reflection,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(2.dp))
                        OutlinedButton(
                            onClick = { onOpenBibleChapter(entry.bookId, entry.chapter) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Open ${entry.reference}")
                        }
                    }
                }
            }
        }
    }
}
