package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * Provides a reusable parental gate check before leaving the app to external
 * browsers, YouTube, maps, or share sheets so the app stays safe for under 13s.
 */
val LocalParentalGate = compositionLocalOf<(actionLabel: String, onApproved: () -> Unit) -> Unit> {
    { _, onApproved -> onApproved() }
}

private data class PendingGatedAction(
    val actionLabel: String,
    val onApproved: () -> Unit
)

@Composable
fun ParentalGateHost(
    content: @Composable () -> Unit
) {
    var pendingAction by remember { mutableStateOf<PendingGatedAction?>(null) }

    val requestGate: (String, () -> Unit) -> Unit = remember {
        { label, onApproved ->
            pendingAction = PendingGatedAction(
                actionLabel = label,
                onApproved = onApproved
            )
        }
    }

    CompositionLocalProvider(LocalParentalGate provides requestGate) {
        content()
    }

    val current = pendingAction
    if (current != null) {
        ParentalGateDialog(
            actionLabel = current.actionLabel,
            onDismiss = { pendingAction = null },
            onApproved = {
                val action = current.onApproved
                pendingAction = null
                action()
            }
        )
    }
}

@Composable
private fun ParentalGateDialog(
    actionLabel: String,
    onDismiss: () -> Unit,
    onApproved: () -> Unit
) {
    var challengeSeed by remember { mutableIntStateOf(0) }
    val (leftOperand, rightOperand) = remember(challengeSeed) {
        val left = Random.nextInt(4, 10)
        val right = Random.nextInt(5, 11)
        left to right
    }
    val expectedAnswer = leftOperand + rightOperand

    var answerInput by remember(challengeSeed) { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    fun submitAnswer() {
        val parsed = answerInput.trim().toIntOrNull()
        if (parsed == expectedAnswer) {
            onApproved()
        } else {
            showError = true
            challengeSeed += 1
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FamilyRestroom,
                    contentDescription = "Grown-up check",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = "Grown-up check",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "If you're under 13, please ask a parent or guardian before continuing to $actionLabel.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "What is $leftOperand + $rightOperand?",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = answerInput,
                    onValueChange = { updated ->
                        answerInput = updated.filter { it.isDigit() }.take(3)
                        if (showError) showError = false
                    },
                    label = { Text("Enter answer") },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Not quite — please try the new question.") }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submitAnswer() }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parental_gate_input")
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = ::submitAnswer,
                enabled = answerInput.isNotBlank(),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("parental_gate_continue_button")
            ) {
                Text("Continue")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("parental_gate_cancel_button")
            ) {
                Text("Stay in app")
            }
        },
        modifier = Modifier.testTag("parental_gate_dialog")
    )
}
