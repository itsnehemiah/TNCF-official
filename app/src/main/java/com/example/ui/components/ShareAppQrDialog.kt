package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material.icons.outlined.WifiTetheringOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.TncfContent
import com.example.share.LocalApkShareServer
import com.example.share.LocalApkShareSession
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ShareQrTarget(val label: String) {
    APP_LINK("App Link"),
    WIFI_APK("Wi-Fi APK"),
    WEBSITE("Website")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareAppQrDialog(
    defaultAppUrl: String = TncfContent.APP_SHARE_URL,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val requestParentalGate = LocalParentalGate.current
    val scope = rememberCoroutineScope()

    val resolvedDefaultUrl = defaultAppUrl.ifBlank { TncfContent.APP_SHARE_URL }
    var selectedTarget by remember { mutableStateOf(ShareQrTarget.APP_LINK) }
    var customAppUrl by remember(resolvedDefaultUrl) { mutableStateOf(resolvedDefaultUrl) }

    // Ephemeral NanoHTTPD local Wi-Fi APK share state
    var activeServer by remember { mutableStateOf<LocalApkShareServer?>(null) }
    var activeSession by remember { mutableStateOf<LocalApkShareSession?>(null) }
    var wifiStarting by remember { mutableStateOf(false) }
    var wifiError by remember { mutableStateOf<String?>(null) }
    var wifiRestartToken by remember { mutableIntStateOf(0) }

    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var copiedFeedback by remember { mutableStateOf(false) }
    var isSharingImage by remember { mutableStateOf(false) }
    var statusError by remember { mutableStateOf<String?>(null) }

    // Stop NanoHTTPD server whenever leaving Wi-Fi APK mode or closing dialog
    DisposableEffect(selectedTarget, wifiRestartToken) {
        if (selectedTarget == ShareQrTarget.WIFI_APK) {
            wifiStarting = true
            wifiError = null
            var startedServer: LocalApkShareServer? = null
            val job = scope.launch {
                val result = withContext(Dispatchers.IO) {
                    LocalApkShareServer.start(context.applicationContext)
                }
                result.onSuccess { (server, session) ->
                    startedServer = server
                    activeServer = server
                    activeSession = session
                }.onFailure { err ->
                    activeServer = null
                    activeSession = null
                    wifiError = err.message ?: "Could not start local Wi-Fi sharing."
                }
                wifiStarting = false
            }
            onDispose {
                job.cancel()
                startedServer?.stop()
                activeServer?.stop()
                activeServer = null
                activeSession = null
                wifiStarting = false
            }
        } else {
            activeServer?.stop()
            activeServer = null
            activeSession = null
            wifiError = null
            onDispose { }
        }
    }

    val effectiveUrl = when (selectedTarget) {
        ShareQrTarget.APP_LINK -> customAppUrl.trim()
        ShareQrTarget.WIFI_APK -> activeSession?.pageUrl.orEmpty()
        ShareQrTarget.WEBSITE -> TncfContent.OFFICIAL_WEBSITE
    }

    val effectiveSubtitle = when (selectedTarget) {
        ShareQrTarget.APP_LINK -> "Scan to open the app link (editable below)"
        ShareQrTarget.WIFI_APK -> if (activeSession != null) {
            "Scan on another phone on the same Wi-Fi to download TNCF.apk (${activeSession?.apkSizeMb} MB)"
        } else {
            "Share the installed TNCF app directly over local Wi-Fi"
        }
        ShareQrTarget.WEBSITE -> "Scan to visit the official church website"
    }

    val effectiveDisplayUrl = when (selectedTarget) {
        ShareQrTarget.APP_LINK -> effectiveUrl.ifBlank { "Paste an app URL above" }
        ShareQrTarget.WIFI_APK -> activeSession?.pageUrl ?: "Waiting for Wi-Fi / hotspot…"
        ShareQrTarget.WEBSITE -> TncfContent.OFFICIAL_DOMAIN
    }

    val effectiveShareMessage = when (selectedTarget) {
        ShareQrTarget.APP_LINK ->
            "Open the ${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME}) app:\n$effectiveUrl\n\"${TncfContent.MOTTO}\" (${TncfContent.MOTTO_REFERENCE})"
        ShareQrTarget.WIFI_APK ->
            "Download ${TncfContent.SHORT_NAME} over our shared Wi-Fi:\n$effectiveUrl"
        ShareQrTarget.WEBSITE ->
            "Visit ${TncfContent.FULL_NAME} (${TncfContent.SHORT_NAME}):\n${TncfContent.OFFICIAL_WEBSITE}\n\"${TncfContent.MOTTO}\" (${TncfContent.MOTTO_REFERENCE})"
    }

    LaunchedEffect(effectiveUrl) {
        statusError = null
        qrBitmap = if (effectiveUrl.isNotBlank()) {
            withContext(Dispatchers.Default) {
                runCatching {
                    generateQrBitmap(content = effectiveUrl, sizePx = 640)
                }.getOrNull()
            }
        } else {
            null
        }
    }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1800)
            copiedFeedback = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.65f)),
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .fillMaxWidth()
                .widthIn(max = 430.dp)
                .testTag("about_qr_share_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.QrCode2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Share Church App",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlayfairDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "QR link, custom URL, or local Wi-Fi APK",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("about_qr_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close QR share dialog"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ShareQrTarget.entries.forEachIndexed { index, target ->
                        SegmentedButton(
                            selected = selectedTarget == target,
                            onClick = {
                                selectedTarget = target
                                copiedFeedback = false
                                statusError = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ShareQrTarget.entries.size
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("about_qr_target_${target.name.lowercase()}")
                        ) {
                            Text(target.label, maxLines = 1)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Wi-Fi APK status badge
                AnimatedVisibility(visible = selectedTarget == ShareQrTarget.WIFI_APK) {
                    val isLive = activeSession != null
                    Surface(
                        color = if (isLive) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isLive) Icons.Outlined.WifiTethering else Icons.Outlined.WifiTetheringOff,
                                contentDescription = null,
                                tint = if (isLive) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        wifiStarting -> "Starting local Wi-Fi server…"
                                        isLive -> "Ready on local Wi-Fi · Stops when closed"
                                        else -> "Local Wi-Fi server unavailable"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isLive) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                                Text(
                                    text = wifiError ?: "Both phones must be on the same Wi-Fi or hotspot. Android asks before installing from a browser.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isLive) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                            if (!wifiStarting) {
                                IconButton(
                                    onClick = { wifiRestartToken += 1 },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("about_qr_wifi_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "Restart local Wi-Fi server"
                                    )
                                }
                            }
                        }
                    }
                }

                // Pure white background with deep navy modules so cameras scan reliably in Dark & Light mode.
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, LuminousGold),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(236.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(14.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                    ) {
                        val bmp = qrBitmap
                        when {
                            selectedTarget == ShareQrTarget.WIFI_APK && wifiStarting -> {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            bmp != null -> {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "QR code for ${selectedTarget.label}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(208.dp)
                                        .testTag("about_qr_bitmap_image")
                                )
                            }
                            else -> {
                                Text(
                                    text = if (selectedTarget == ShareQrTarget.WIFI_APK) {
                                        "Connect to Wi-Fi\nor turn on hotspot"
                                    } else {
                                        "Enter a valid link\nto show QR code"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF122239),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = effectiveSubtitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = effectiveDisplayUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                // Editable URL field when on App Link tab (supports pasting custom store/download links)
                AnimatedVisibility(visible = selectedTarget == ShareQrTarget.APP_LINK) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        OutlinedTextField(
                            value = customAppUrl,
                            onValueChange = { customAppUrl = it },
                            label = { Text("App URL") },
                            placeholder = { Text("Paste app URL") },
                            singleLine = true,
                            trailingIcon = {
                                if (customAppUrl.isNotEmpty()) {
                                    IconButton(
                                        onClick = { customAppUrl = "" },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Clear URL"
                                        )
                                    }
                                }
                            },
                            supportingText = {
                                if (customAppUrl.isNotBlank() &&
                                    !customAppUrl.trim().startsWith("https://") &&
                                    !customAppUrl.trim().startsWith("http://")
                                ) {
                                    Text("Tip: include https:// so cameras open it directly")
                                } else if (customAppUrl.trim() != TncfContent.APP_SHARE_URL) {
                                    Text("Custom link active — QR updates live")
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_qr_custom_url_input")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "“${TncfContent.MOTTO}” (${TncfContent.MOTTO_REFERENCE})",
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )

                if (statusError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = statusError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val currentBitmap = qrBitmap ?: return@Button
                        val target = selectedTarget
                        val displayText = effectiveDisplayUrl
                        val subtitleText = effectiveSubtitle
                        val shareMsg = effectiveShareMessage
                        requestParentalGate("the share menu") {
                            isSharingImage = true
                            statusError = null
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    saveShareableQrCard(
                                        context = context,
                                        qrBitmap = currentBitmap,
                                        target = target,
                                        subtitle = subtitleText,
                                        displayUrl = displayText
                                    )
                                }
                                isSharingImage = false
                                result.onSuccess { file ->
                                    try {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "image/png"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                                            clipData = ClipData.newRawUri("TNCF QR Code", uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "Share TNCF QR Code")
                                        )
                                    } catch (_: Exception) {
                                        statusError = "Unable to open share menu on this device."
                                    }
                                }.onFailure {
                                    statusError = "Could not prepare QR image to share."
                                }
                            }
                        }
                    },
                    enabled = qrBitmap != null && !isSharingImage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("about_qr_share_image_button")
                ) {
                    if (isSharingImage) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share QR Image")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val target = selectedTarget
                            val shareMsg = effectiveShareMessage
                            requestParentalGate("the share menu") {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareMsg)
                                }
                                context.startActivity(
                                    Intent.createChooser(intent, "Share ${target.label}")
                                )
                            }
                        },
                        enabled = effectiveUrl.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("about_qr_share_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Link", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (clipboard != null && effectiveUrl.isNotBlank()) {
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("TNCF ${selectedTarget.label}", effectiveUrl)
                                )
                                copiedFeedback = true
                            }
                        },
                        enabled = effectiveUrl.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("about_qr_copy_link_button")
                    ) {
                        Icon(
                            imageVector = if (copiedFeedback) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (copiedFeedback) "Copied" else "Copy Link", maxLines = 1)
                    }
                }
            }
        }
    }
}

private fun generateQrBitmap(content: String, sizePx: Int): Bitmap {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to 2,
        EncodeHintType.CHARACTER_SET to "UTF-8"
    )
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val width = bitMatrix.width
    val height = bitMatrix.height
    val pixels = IntArray(width * height)
    val moduleColor = AndroidColor.rgb(18, 34, 57) // Deep Sanctuary Navy
    val backgroundColor = AndroidColor.WHITE
    for (y in 0 until height) {
        val offset = y * width
        for (x in 0 until width) {
            pixels[offset + x] = if (bitMatrix[x, y]) moduleColor else backgroundColor
        }
    }
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, width, 0, 0, width, height)
    }
}

private fun saveShareableQrCard(
    context: Context,
    qrBitmap: Bitmap,
    target: ShareQrTarget,
    subtitle: String,
    displayUrl: String
): Result<File> = runCatching {
    val cardWidth = 960
    val cardHeight = 1180
    val output = Bitmap.createBitmap(cardWidth, cardHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)

    val navy = AndroidColor.rgb(18, 34, 57)
    val gold = AndroidColor.rgb(226, 180, 90)
    val ivory = AndroidColor.rgb(245, 239, 230)
    val mutedIvory = AndroidColor.rgb(212, 206, 196)

    canvas.drawColor(navy)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gold
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }
    canvas.drawRoundRect(RectF(28f, 28f, cardWidth - 28f, cardHeight - 28f), 40f, 40f, borderPaint)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ivory
        textSize = 52f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    canvas.drawText(TncfContent.SHORT_NAME, cardWidth / 2f, 128f, titlePaint)

    val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gold
        textSize = 30f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    canvas.drawText(TncfContent.FULL_NAME, cardWidth / 2f, 178f, subtitlePaint)

    // White QR card panel
    val panelSize = 680f
    val panelLeft = (cardWidth - panelSize) / 2f
    val panelTop = 230f
    val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE }
    canvas.drawRoundRect(
        RectF(panelLeft, panelTop, panelLeft + panelSize, panelTop + panelSize),
        32f,
        32f,
        panelPaint
    )

    val qrRect = RectF(panelLeft + 36f, panelTop + 36f, panelLeft + panelSize - 36f, panelTop + panelSize - 36f)
    canvas.drawBitmap(qrBitmap, null, qrRect, Paint(Paint.FILTER_BITMAP_FLAG))

    val scanLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ivory
        textSize = 32f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val shortSubtitle = if (subtitle.length > 52) subtitle.take(49) + "…" else subtitle
    canvas.drawText(shortSubtitle, cardWidth / 2f, 990f, scanLabelPaint)

    val domainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedIvory
        textSize = 24f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    val shortUrl = if (displayUrl.length > 56) displayUrl.take(53) + "…" else displayUrl
    canvas.drawText(shortUrl, cardWidth / 2f, 1042f, domainPaint)

    val mottoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gold
        textSize = 24f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    }
    canvas.drawText("“${TncfContent.MOTTO}” (${TncfContent.MOTTO_REFERENCE})", cardWidth / 2f, 1102f, mottoPaint)

    val dir = File(context.cacheDir, "shared_qr").apply { mkdirs() }
    val file = File(dir, "tncf_${target.name.lowercase()}_qr.png")
    FileOutputStream(file).use { out ->
        output.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    output.recycle()
    file
}
