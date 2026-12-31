package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.firebase.clearAppCheckDebugToken
import com.example.firebase.getAppCheckStatus
import com.example.firebase.readPersistedAppCheckDebugToken
import com.example.firebase.saveAppCheckDebugToken
import com.example.firebase.testAppCheckToken

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppCheckDebugTokenCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var status by remember { mutableStateOf(getAppCheckStatus(context)) }
    var persistedToken by remember { mutableStateOf(readPersistedAppCheckDebugToken(context).orEmpty()) }
    var tokenInput by remember { mutableStateOf("") }
    var showFullToken by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }
    var isTestingToken by remember { mutableStateOf(false) }
    var testResultOk by remember { mutableStateOf<Boolean?>(null) }
    var testResultDetail by remember { mutableStateOf<String?>(null) }

    fun refreshLocalState() {
        status = getAppCheckStatus(context)
        persistedToken = readPersistedAppCheckDebugToken(context).orEmpty()
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Firebase App Check Token",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (status.isDebugBuild) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = if (status.isDebugBuild) "DEBUG" else "RELEASE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (status.isDebugBuild) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = if (status.isDebugBuild) {
                    "Enter a registered Firebase App Check debug token ID for standalone USB/QR builds, or copy the device token below to register it in Firebase Console."
                } else {
                    "Release builds verify requests automatically with reCAPTCHA Enterprise and do not accept manual debug tokens."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppCheckDiagnosticRow(
                        label = "Provider",
                        value = when {
                            !status.providerInstalled -> "Not installed"
                            status.isDebugBuild -> "Debug provider"
                            else -> "reCAPTCHA Enterprise"
                        }
                    )
                    AppCheckDiagnosticRow(
                        label = "Launch Intent Token",
                        value = if (status.receivedIntentToken) "Received" else "None (standalone)"
                    )
                    AppCheckDiagnosticRow(
                        label = "Release reCAPTCHA Key",
                        value = if (status.hasRecaptchaSiteKey) "Configured" else "Missing"
                    )
                }
            }

            if (status.isDebugBuild) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Saved Debug Token",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = when {
                                    persistedToken.isBlank() -> "None saved yet"
                                    showFullToken -> persistedToken
                                    else -> status.persistedTokenPreview
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("dev_appcheck_token_saved_value")
                            )
                        }
                        if (persistedToken.isNotBlank()) {
                            IconButton(
                                onClick = { showFullToken = !showFullToken },
                                modifier = Modifier.testTag("dev_appcheck_toggle_visibility_button")
                            ) {
                                Icon(
                                    imageVector = if (showFullToken) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (showFullToken) "Hide token" else "Show token",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("App Check Debug Token", persistedToken))
                                    Toast.makeText(context, "Copied debug token", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("dev_copy_appcheck_token_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy saved debug token",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = {
                        tokenInput = it.take(128)
                        feedbackMessage = null
                    },
                    label = { Text("Debug Token ID (UUID)") },
                    placeholder = { Text("Paste registered debug token UUID") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dev_appcheck_token_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            val result = saveAppCheckDebugToken(context, tokenInput)
                            result.onSuccess {
                                tokenInput = ""
                                refreshLocalState()
                                feedbackIsError = false
                                feedbackMessage = "Saved. Fully close and reopen the app to apply the new token."
                                Toast.makeText(context, "Debug token saved — restart app to apply", Toast.LENGTH_LONG).show()
                            }.onFailure { err ->
                                feedbackIsError = true
                                feedbackMessage = err.message ?: "Invalid debug token ID."
                            }
                        },
                        enabled = tokenInput.isNotBlank(),
                        modifier = Modifier.testTag("dev_save_appcheck_token_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Save Token")
                    }

                    OutlinedButton(
                        onClick = {
                            isTestingToken = true
                            testResultOk = null
                            testResultDetail = null
                            testAppCheckToken { ok, detail ->
                                isTestingToken = false
                                testResultOk = ok
                                testResultDetail = detail
                                refreshLocalState()
                            }
                        },
                        enabled = !isTestingToken,
                        modifier = Modifier.testTag("dev_test_appcheck_token_button")
                    ) {
                        if (isTestingToken) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (isTestingToken) "Testing…" else "Test Token")
                    }

                    if (persistedToken.isNotBlank()) {
                        TextButton(
                            onClick = {
                                val cleared = clearAppCheckDebugToken(context)
                                refreshLocalState()
                                if (cleared) {
                                    feedbackIsError = false
                                    feedbackMessage = "Cleared. Close and reopen the app to regenerate or use the preview token."
                                    Toast.makeText(context, "Debug token cleared — restart app", Toast.LENGTH_SHORT).show()
                                } else {
                                    feedbackIsError = true
                                    feedbackMessage = "Could not clear the saved debug token."
                                }
                            },
                            modifier = Modifier.testTag("dev_clear_appcheck_token_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Clear")
                        }
                    }
                }

                if (!feedbackMessage.isNullOrBlank()) {
                    Surface(
                        color = if (feedbackIsError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (feedbackIsError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                if (!testResultDetail.isNullOrBlank()) {
                    val ok = testResultOk == true
                    Surface(
                        color = if (ok) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dev_appcheck_test_result")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = if (ok) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = testResultDetail.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppCheckDiagnosticRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
