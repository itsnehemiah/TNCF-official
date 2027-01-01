package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TncfContent

private data class PolicyEntry(
    val number: String,
    val title: String,
    val body: String,
    val isWarning: Boolean = false
)

private val appRulesEntries = listOf(
    PolicyEntry(
        number = "1",
        title = "Youth Meeting Bible Quiz Policy",
        body = "Only at Youth Meeting: the Bible Questions tab is not allowed during youth meeting because it can be used for Bible quizzes. You are welcome to use it for personal study at other times, but if seen using it at Youth Meeting, it will be removed for unfair use.",
        isWarning = true
    ),
    PolicyEntry(
        number = "2",
        title = "Honest Play in Bible Challenge",
        body = "Play trivia and memory verse rounds honestly during fellowship activities. Looking up answers or sharing quiz questions ahead of time goes against the spirit of friendly Bible learning."
    ),
    PolicyEntry(
        number = "3",
        title = "Respectful Fellowship Conduct",
        body = "Keep prayer requests, sermon notes, nicknames, and shared messages kind, encouraging, and appropriate for all ages—including children under 13."
    ),
    PolicyEntry(
        number = "4",
        title = "Safe Photo Sharing",
        body = "Only upload fellowship photos that honor the church community and that people pictured are comfortable sharing. Avoid posting private addresses, phone numbers, or sensitive information."
    ),
    PolicyEntry(
        number = "5",
        title = "Responsible Use of its.ai",
        body = "Use its.ai strictly for Bible study, encouragement, and family-safe questions. Never share passwords, payment details, or personal contact information with the AI."
    ),
    PolicyEntry(
        number = "6",
        title = "Developer Options & Custom Mods",
        body = "Developer tools, extra navigation bar tabs, and custom UI mods are intended for personal customization and approved testing only. Do not use them to gain an unfair advantage at church events."
    )
)

private val termsOfServiceEntries = listOf(
    PolicyEntry(
        number = "1",
        title = "Acceptance of Terms",
        body = "By accessing or using the TNCF app for ${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME}), you agree to follow these Terms of Service and all App Rules listed alongside them."
    ),
    PolicyEntry(
        number = "2",
        title = "Purpose of the App",
        body = "The TNCF app is provided free of charge to help members and guests read the Holy Bible, sing worship songs, track prayer requests, join reading plans, and stay informed about fellowship life."
    ),
    PolicyEntry(
        number = "3",
        title = "Fair Use & Feature Removal",
        body = "Fellowship leaders reserve the right to restrict, update, disable, or remove any feature—including the Bible Questions tab—if it is seen being used unfairly during Youth Meeting (personal study outside Youth Meeting is allowed)."
    ),
    PolicyEntry(
        number = "4",
        title = "Local Data & Shared Content",
        body = "Preferences, reading progress, notes, favorite songs, custom mods, and optional nicknames are stored privately on your device. If you sign in and upload photos to the shared gallery, you confirm you have permission to share them."
    ),
    PolicyEntry(
        number = "5",
        title = "AI Assistance & Scripture Accuracy",
        body = "Optional its.ai responses are generated automatically to assist personal study and may occasionally be inaccurate. Always verify spiritual teaching directly against the Holy Bible and fellowship leadership."
    ),
    PolicyEntry(
        number = "6",
        title = "External Links & Family Safety",
        body = "The app contains no ads or behavioral tracking and includes a grown-up check before opening external websites, maps, YouTube videos, or share menus. External services are governed by their own terms and privacy policies."
    ),
    PolicyEntry(
        number = "7",
        title = "Availability & Updates",
        body = "This app is provided “as is” without warranty of uninterrupted availability. Features, schedules, rules, and terms may be updated from time to time as fellowship needs evolve."
    ),
    PolicyEntry(
        number = "8",
        title = "Contact Fellowship Leadership",
        body = "If you have questions about these rules or terms, please speak with a TNCF leader at ${TncfContent.VENUE_NAME}, ${TncfContent.CITY_ADDRESS}, or call ${TncfContent.PASTORAL_PHONE}."
    )
)

@Composable
fun RulesAndTosCard(
    modifier: Modifier = Modifier
) {
    var dialogInitialTab by remember { mutableStateOf<Int?>(null) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("about_rules_tos_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Gavel,
                    contentDescription = "Rules and Terms of Service",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Rules & Terms of Service",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Community guidelines, Youth Meeting quiz rules, and app Terms of Service for ${TncfContent.SHORT_NAME}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = "Only at Youth Meeting: Bible Questions is not allowed during youth meeting because it can be used for Bible quizzes. Personal study at other times is fine — if seen using it at Youth Meeting, it will be removed for unfair use.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "• Keep prayer requests, notes, and shared photos respectful and family-safe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• Play Bible Challenge honestly and verify AI study answers against Scripture.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• TNCF leaders may update or remove any option used unfairly at church events.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { dialogInitialTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_view_rules_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Gavel,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rules", maxLines = 1)
                }

                Button(
                    onClick = { dialogInitialTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_view_tos_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Terms (ToS)", maxLines = 1)
                }
            }
        }
    }

    dialogInitialTab?.let { startTab ->
        RulesAndTosDialog(
            initialTab = startTab,
            onDismiss = { dialogInitialTab = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RulesAndTosDialog(
    initialTab: Int,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val scrollState = rememberScrollState()
    val tabs = listOf("App Rules", "Terms of Service")
    val entries = if (selectedTab == 0) appRulesEntries else termsOfServiceEntries

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 580.dp)
                .heightIn(max = 680.dp)
                .testTag("about_rules_tos_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTab == 0) Icons.Outlined.Gavel else Icons.Outlined.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedTab == 0) "TNCF App Rules" else "Terms of Service",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${TncfContent.FULL_NAME} · Effective Jan 2027",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag(if (index == 0) "rules_tos_tab_rules" else "rules_tos_tab_tos")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    entries.forEach { entry ->
                        val containerColor = if (entry.isWarning) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        val borderColor = if (entry.isWarning) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = containerColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${entry.number}. ${entry.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (entry.isWarning) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = entry.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (entry.isWarning) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("rules_tos_close_button")
                ) {
                    Text("Close")
                }
            }
        }
    }
}
