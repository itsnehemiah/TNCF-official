package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TncfContent
import com.example.ui.components.LocalParentalGate
import com.example.ui.theme.PlayfairDisplayFamily

@Composable
fun EventsScreen(
    onOpenMainMenu: () -> Unit,
    onTriggerNoticeNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    val featuredNotice = TncfContent.featuredNotice
    var showNoticeFlyer by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideTablet = maxWidth >= 720.dp
        val maxContentWidth = if (isWideTablet) 820.dp else 560.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                horizontal = if (isWideTablet) 28.dp else 20.dp,
                vertical = if (isWideTablet) 22.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenMainMenu,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("events_back_to_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to Main Menu"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Upcoming Church Events",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${TncfContent.SHORT_NAME} · ${TncfContent.MOTTO}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                ) {
                    FeaturedChurchNoticeCard(
                        notice = featuredNotice,
                        onViewFlyer = { showNoticeFlyer = true },
                        onNotifyClick = onTriggerNoticeNotification,
                        onDirectionsClick = {
                            requestParentalGate("Maps") {
                                val query = "${featuredNotice.venueTitle}, ${featuredNotice.addressLine} ${featuredNotice.postcode}"
                                val geoUri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                } catch (_: Exception) {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://maps.google.com/?q=" + Uri.encode(query))
                                        )
                                    )
                                }
                            }
                        },
                        onShareClick = {
                            requestParentalGate("the share menu") {
                                shareChurchNotice(context, featuredNotice)
                            }
                        }
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Weekly Gatherings & Services",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (isWideTablet) {
                        val rows = TncfContent.weeklyGatherings.chunked(2)
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { gathering ->
                                    WeeklyGatheringCard(
                                        gathering = gathering,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        TncfContent.weeklyGatherings.forEach { gathering ->
                            WeeklyGatheringCard(
                                gathering = gathering,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                ) {
                    TabletVenueQuickCard()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showNoticeFlyer) {
        NoticeFlyerDialog(
            notice = featuredNotice,
            onDismiss = { showNoticeFlyer = false }
        )
    }
}
