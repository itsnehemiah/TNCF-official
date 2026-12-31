package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ChallengeDifficulty
import com.example.data.ChallengeMode
import com.example.data.LocalDevFlags
import com.example.ui.BibleChallengeUiState
import com.example.ui.BibleChallengeViewModel
import com.example.ui.MemoryVerseRoundState
import com.example.ui.TriviaRoundState
import com.example.ui.theme.DeepSanctuaryNavy
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftIvory
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val ChallengeSuccessGreen = Color(0xFF1F7A4C)
private val ChallengeSuccessTint = Color(0xFF2FA366)
private val ChallengeWrongRed = Color(0xFFB33939)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleChallengeScreen(
    modifier: Modifier = Modifier,
    challengeViewModel: BibleChallengeViewModel = viewModel()
) {
    val uiState by challengeViewModel.uiState.collectAsStateWithLifecycle()
    val devFlags = LocalDevFlags.current

    LaunchedEffect(Unit) {
        challengeViewModel.ensureInitialLoad()
    }

    val triviaComplete = uiState.mode == ChallengeMode.TRIVIA &&
        uiState.triviaState is TriviaRoundState.Complete &&
        !devFlags.isOn("chal_disable_confetti")
    val confettiNonce = (uiState.triviaState as? TriviaRoundState.Complete)?.confettiNonce ?: 0L

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ChallengeHeaderCard(
                    uiState = uiState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ChallengeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = uiState.mode == mode,
                                onClick = { challengeViewModel.selectMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ChallengeMode.entries.size
                                ),
                                icon = {
                                    SegmentedButtonDefaults.Icon(active = uiState.mode == mode) {
                                        Icon(
                                            imageVector = if (mode == ChallengeMode.TRIVIA) {
                                                Icons.Outlined.EmojiEvents
                                            } else {
                                                Icons.Outlined.School
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("challenge_mode_${mode.name.lowercase()}")
                            ) {
                                Text(mode.label, maxLines = 1)
                            }
                        }
                    }

                    // Difficulty buttons: Kids, Youth, All Ages
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChallengeDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = uiState.difficulty == diff,
                                onClick = { challengeViewModel.selectDifficulty(diff) },
                                label = {
                                    Text(
                                        text = diff.label,
                                        fontWeight = if (uiState.difficulty == diff) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("challenge_difficulty_${diff.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    when (uiState.mode) {
                        ChallengeMode.TRIVIA -> {
                            TriviaModeContent(
                                state = uiState.triviaState,
                                difficulty = uiState.difficulty,
                                bestScore = uiState.bestTriviaScore,
                                onSelectOption = challengeViewModel::answerTriviaQuestion,
                                onNextQuestion = challengeViewModel::advanceTriviaQuestion,
                                onRequestNewRound = { challengeViewModel.loadNewTriviaRound(uiState.difficulty) }
                            )
                        }

                        ChallengeMode.MEMORY_VERSE -> {
                            MemoryVerseModeContent(
                                state = uiState.memoryState,
                                difficulty = uiState.difficulty,
                                streakCount = uiState.streakCount,
                                practicedToday = uiState.practicedToday,
                                totalSolved = uiState.memoryVersesSolved,
                                onSelectWord = challengeViewModel::answerMemoryVerse,
                                onToggleHint = challengeViewModel::toggleMemoryHint,
                                onNextVerse = challengeViewModel::advanceMemoryVerse,
                                onRequestNewSet = { challengeViewModel.loadNewMemoryVerses(uiState.difficulty) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        // Fullscreen celebratory confetti overlay at the end of the trivia quiz
        if (triviaComplete && confettiNonce > 0L) {
            ConfettiCelebrationOverlay(
                triggerKey = confettiNonce,
                particleCount = if (devFlags.isOn("chal_extra_confetti")) 140 else 72,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ChallengeHeaderCard(
    uiState: BibleChallengeUiState,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(MidnightNavy, DeepSanctuaryNavy)
                    )
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = LuminousGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.55f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = LuminousGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Fresh every round by its.ai",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = LuminousGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bible Challenge",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            color = SoftIvory
                        )
                    )
                    Text(
                        text = "${uiState.difficulty.label} · ${uiState.difficulty.ageHint}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SoftIvory.copy(alpha = 0.8f)
                        )
                    )
                }

                // Daily streak pill
                Surface(
                    color = if (uiState.practicedToday) LuminousGold else SoftIvory.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("challenge_streak_badge")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = "Daily streak",
                                tint = if (uiState.practicedToday) DeepSanctuaryNavy else LuminousGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${uiState.streakCount}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.practicedToday) DeepSanctuaryNavy else SoftIvory
                                )
                            )
                        }
                        Text(
                            text = if (uiState.streakCount == 1) "day streak" else "days streak",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (uiState.practicedToday) DeepSanctuaryNavy.copy(alpha = 0.85f) else SoftIvory.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TriviaModeContent(
    state: TriviaRoundState,
    difficulty: ChallengeDifficulty,
    bestScore: Int,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRequestNewRound: () -> Unit
) {
    when (state) {
        TriviaRoundState.Idle,
        TriviaRoundState.Loading -> {
            ChallengeLoadingCard(
                title = "Asking its.ai for 10 fresh questions…",
                subtitle = "Building a new ${difficulty.label} Bible Trivia round just for you."
            )
        }

        is TriviaRoundState.Error -> {
            ChallengeErrorCard(
                message = state.message,
                onRetry = onRequestNewRound
            )
        }

        is TriviaRoundState.Active -> {
            val question = state.currentQuestion
            val total = state.questions.size
            val progress = (state.currentIndex + if (state.hasAnswered) 1 else 0).toFloat() / total.toFloat()

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Progress + live score row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${state.currentIndex + 1} of $total",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Score: ${state.score}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    color = LuminousGold,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )

                // Question Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 30.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("challenge_trivia_question")
                        )
                    }
                }

                // 4 Answer Options
                val letters = listOf("A", "B", "C", "D")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEachIndexed { idx, optionText ->
                        val isSelected = state.selectedOptionIndex == idx
                        val isRightOption = idx == question.correctIndex
                        val bgColor = when {
                            !state.hasAnswered -> MaterialTheme.colorScheme.surface
                            isRightOption -> ChallengeSuccessTint.copy(alpha = 0.16f)
                            isSelected -> ChallengeWrongRed.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                        }
                        val borderColor = when {
                            !state.hasAnswered -> MaterialTheme.colorScheme.outlineVariant
                            isRightOption -> ChallengeSuccessGreen
                            isSelected -> ChallengeWrongRed
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(if (state.hasAnswered && (isRightOption || isSelected)) 2.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !state.hasAnswered) { onSelectOption(idx) }
                                .testTag("challenge_trivia_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        !state.hasAnswered -> MaterialTheme.colorScheme.secondaryContainer
                                        isRightOption -> ChallengeSuccessGreen
                                        isSelected -> ChallengeWrongRed
                                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = letters.getOrElse(idx) { "" },
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = when {
                                                state.hasAnswered && (isRightOption || isSelected) -> Color.White
                                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                                            }
                                        )
                                    }
                                }

                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )

                                if (state.hasAnswered && isRightOption) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = "Correct answer",
                                        tint = ChallengeSuccessGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else if (state.hasAnswered && isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Cancel,
                                        contentDescription = "Incorrect answer",
                                        tint = ChallengeWrongRed,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Instant Feedback Card with Bible verse reference
                AnimatedVisibility(
                    visible = state.hasAnswered,
                    enter = fadeIn() + slideInVertically { it / 3 }
                ) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (state.isCorrect) {
                                ChallengeSuccessTint.copy(alpha = 0.14f)
                            } else {
                                ChallengeWrongRed.copy(alpha = 0.12f)
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (state.isCorrect) ChallengeSuccessGreen.copy(alpha = 0.7f) else ChallengeWrongRed.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("challenge_trivia_feedback")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.isCorrect) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                                    contentDescription = null,
                                    tint = if (state.isCorrect) ChallengeSuccessGreen else ChallengeWrongRed,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (state.isCorrect) "Well done! That's right!" else "Good try! Here's the verse:",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = question.reference,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (state.hasAnswered) {
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("challenge_trivia_next_button")
                    ) {
                        Text(if (state.isLastQuestion) "See Results" else "Next Question")
                    }
                } else {
                    TextButton(
                        onClick = onRequestNewRound,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .minimumInteractiveComponentSize()
                            .testTag("challenge_trivia_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ask its.ai for Different Questions")
                    }
                }
            }
        }

        is TriviaRoundState.Complete -> {
            val pct = (state.score * 100) / state.total.coerceAtLeast(1)
            val encouragement = when {
                pct >= 90 -> "Amazing Bible knowledge!"
                pct >= 70 -> "Wonderful job! Keep shining!"
                pct >= 50 -> "Great effort — you're growing in the Word!"
                else -> "Nice start! Every round helps you learn more."
            }
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, LuminousGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("challenge_trivia_results_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = LuminousGold.copy(alpha = 0.2f),
                        shape = CircleShape,
                        modifier = Modifier.size(68.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEvents,
                                contentDescription = "Celebration trophy",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Text(
                        text = encouragement,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "${state.score} / ${state.total}",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "${state.difficulty.label} Round · Best Score: ${maxOf(bestScore, state.score)} / 10",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onRequestNewRound,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuminousGold,
                            contentColor = DeepSanctuaryNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("challenge_trivia_play_again_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Play 10 New Questions (its.ai)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryVerseModeContent(
    state: MemoryVerseRoundState,
    difficulty: ChallengeDifficulty,
    streakCount: Int,
    practicedToday: Boolean,
    totalSolved: Int,
    onSelectWord: (String) -> Unit,
    onToggleHint: () -> Unit,
    onNextVerse: () -> Unit,
    onRequestNewSet: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Daily streak & stats banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStatCard(
                label = "Daily Streak",
                value = if (streakCount == 1) "1 day" else "$streakCount days",
                highlight = practicedToday,
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "Verses Solved",
                value = totalSolved.toString(),
                highlight = false,
                modifier = Modifier.weight(1f)
            )
        }

        when (state) {
            MemoryVerseRoundState.Idle,
            MemoryVerseRoundState.Loading -> {
                ChallengeLoadingCard(
                    title = "Asking its.ai for new memory verses…",
                    subtitle = "Preparing fresh ${difficulty.label} fill-in-the-blank verses."
                )
            }

            is MemoryVerseRoundState.Error -> {
                ChallengeErrorCard(
                    message = state.message,
                    onRetry = onRequestNewSet
                )
            }

            is MemoryVerseRoundState.Active -> {
                val verse = state.currentVerse
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, LuminousGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = verse.reference,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "Verse ${state.currentIndex + 1} / ${state.verses.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val verseDisplay = buildAnnotatedString {
                            if (verse.beforeBlank.isNotBlank()) {
                                append("“${verse.beforeBlank} ")
                            } else {
                                append("“")
                            }
                            if (state.hasAnswered) {
                                withStyle(
                                    SpanStyle(
                                        color = if (state.isCorrect) ChallengeSuccessGreen else LuminousGold,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append(verse.answerWord)
                                }
                            } else {
                                withStyle(
                                    SpanStyle(
                                        color = LuminousGold,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append("  ________  ")
                                }
                            }
                            if (verse.afterBlank.isNotBlank()) {
                                append(" ${verse.afterBlank}”")
                            } else {
                                append("”")
                            }
                        }

                        Text(
                            text = verseDisplay,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = PlayfairDisplayFamily,
                                fontStyle = FontStyle.Italic,
                                lineHeight = 34.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("challenge_memory_verse_text")
                        )

                        AnimatedVisibility(visible = state.showHint && !state.hasAnswered) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Hint: ${verse.hint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (!state.hasAnswered) {
                            TextButton(
                                onClick = onToggleHint,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("challenge_memory_hint_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (state.showHint) "Hide Hint" else "Need a Hint?")
                            }
                        }
                    }
                }

                // 2x2 word bank grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    verse.options.chunked(2).forEach { rowWords ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowWords.forEach { word ->
                                val isSelected = state.selectedOption == word
                                val isRight = word.equals(verse.answerWord, ignoreCase = true)
                                val bgColor = when {
                                    !state.hasAnswered -> MaterialTheme.colorScheme.surface
                                    isRight -> ChallengeSuccessTint.copy(alpha = 0.18f)
                                    isSelected -> ChallengeWrongRed.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                }
                                val borderColor = when {
                                    !state.hasAnswered -> MaterialTheme.colorScheme.outlineVariant
                                    isRight -> ChallengeSuccessGreen
                                    isSelected -> ChallengeWrongRed
                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(
                                        width = if (state.hasAnswered && (isRight || isSelected)) 2.dp else 1.dp,
                                        color = borderColor
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !state.hasAnswered) { onSelectWord(word) }
                                        .testTag("challenge_memory_word_${word.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = word,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = state.hasAnswered) {
                    Surface(
                        color = if (state.isCorrect) {
                            ChallengeSuccessTint.copy(alpha = 0.14f)
                        } else {
                            ChallengeWrongRed.copy(alpha = 0.12f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (state.isCorrect) ChallengeSuccessGreen else ChallengeWrongRed
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isCorrect) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                                contentDescription = null,
                                tint = if (state.isCorrect) ChallengeSuccessGreen else ChallengeWrongRed
                            )
                            Text(
                                text = if (state.isCorrect) {
                                    "You nailed it! Your daily streak is updated."
                                } else {
                                    "The missing word is “${verse.answerWord}”. Keep memorizing!"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (state.hasAnswered) {
                    Button(
                        onClick = onNextVerse,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("challenge_memory_next_button")
                    ) {
                        Text(if (state.isLastInSet) "Load 5 New Verses (its.ai)" else "Next Verse")
                    }
                } else {
                    OutlinedButton(
                        onClick = onRequestNewSet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("challenge_memory_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ask its.ai for New Verses")
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlight) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (highlight) LuminousGold else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (highlight) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChallengeLoadingCard(
    title: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = LuminousGold)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ChallengeErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "Could not load fresh questions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Try Again")
            }
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val speed: Float,
    val drift: Float,
    val sizeDp: Float,
    val color: Color,
    val rotationSpeed: Float,
    val phase: Float
)

@Composable
private fun ConfettiCelebrationOverlay(
    triggerKey: Long,
    particleCount: Int = 72,
    modifier: Modifier = Modifier
) {
    val progress = remember(triggerKey) { Animatable(0f) }
    val particles = remember(triggerKey, particleCount) {
        val rng = Random(triggerKey)
        val palette = listOf(
            LuminousGold,
            Color(0xFF4CAF50),
            Color(0xFF42A5F5),
            Color(0xFFEF5350),
            SoftIvory,
            Color(0xFFFFCA28)
        )
        List(particleCount) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                speed = 0.7f + rng.nextFloat() * 0.9f,
                drift = (rng.nextFloat() - 0.5f) * 90f,
                sizeDp = 6f + rng.nextFloat() * 8f,
                color = palette[rng.nextInt(palette.size)],
                rotationSpeed = (rng.nextFloat() - 0.5f) * 520f,
                phase = rng.nextFloat() * 6.28f
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3200, easing = LinearEasing)
        )
    }

    val t by progress.asState()
    if (t < 1f) {
        Canvas(modifier = modifier) {
            val alpha = (1f - t * t).coerceIn(0f, 1f)
            particles.forEach { p ->
                val y = -40f + (size.height + 120f) * t * p.speed
                val x = p.xFraction * size.width + sin(t * 6f + p.phase) * 28f + p.drift * t * 0.35f
                val w = p.sizeDp.dp.toPx()
                val h = w * 0.55f
                rotate(degrees = t * p.rotationSpeed, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - w / 2f, y - h / 2f),
                        size = Size(w, h)
                    )
                }
            }
        }
    }
}
