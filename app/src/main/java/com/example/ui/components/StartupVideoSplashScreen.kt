package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import kotlinx.coroutines.delay

@Composable
fun StartupVideoSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    startupId: String? = null,
    playIntroSound: Boolean = true
) {
    StartupIntroChimeEffect(enabled = playIntroSound)
    val context = LocalContext.current
    val currentOnFinished by rememberUpdatedState(onFinished)
    var hasFinished by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!hasFinished) {
            hasFinished = true
            currentOnFinished()
        }
    }

    // Safety timeout in case a device/emulator fails to emit completion
    LaunchedEffect(Unit) {
        delay(5_500L)
        finishOnce()
    }

    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var activeSurface by remember { mutableStateOf<Surface?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activePlayer?.stop() }
            runCatching { activePlayer?.release() }
            activePlayer = null
            runCatching { activeSurface?.release() }
            activeSurface = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            )
            .testTag("startup_video_splash_screen")
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = true
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private fun applyFitCenterTransform(view: TextureView, videoW: Int, videoH: Int) {
                            if (videoW <= 0 || videoH <= 0 || view.width <= 0 || view.height <= 0) return
                            val viewW = view.width.toFloat()
                            val viewH = view.height.toFloat()
                            val videoAspect = videoW.toFloat() / videoH.toFloat()
                            val viewAspect = viewW / viewH
                            val scaleX: Float
                            val scaleY: Float
                            if (videoAspect > viewAspect) {
                                scaleX = 1f
                                scaleY = viewAspect / videoAspect
                            } else {
                                scaleX = videoAspect / viewAspect
                                scaleY = 1f
                            }
                            val matrix = Matrix()
                            matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
                            view.setTransform(matrix)
                        }

                        override fun onSurfaceTextureAvailable(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            val surface = Surface(surfaceTexture)
                            activeSurface = surface
                            runCatching {
                                val player = MediaPlayer()
                                activePlayer = player
                                val uri = Uri.parse("android.resource://${context.packageName}/${R.raw.tncf_mojang_intro}")
                                player.setDataSource(ctx, uri)
                                player.setSurface(surface)
                                player.isLooping = false
                                player.setOnVideoSizeChangedListener { _, vWidth, vHeight ->
                                    applyFitCenterTransform(this@apply, vWidth, vHeight)
                                }
                                player.setOnPreparedListener { mp ->
                                    applyFitCenterTransform(this@apply, mp.videoWidth, mp.videoHeight)
                                    mp.start()
                                }
                                player.setOnCompletionListener {
                                    finishOnce()
                                }
                                player.setOnErrorListener { _, _, _ ->
                                    finishOnce()
                                    true
                                }
                                player.prepareAsync()
                            }.onFailure {
                                finishOnce()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            val player = activePlayer ?: return
                            applyFitCenterTransform(this@apply, player.videoWidth, player.videoHeight)
                        }

                        override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                            runCatching { activePlayer?.stop() }
                            runCatching { activePlayer?.release() }
                            activePlayer = null
                            runCatching { activeSurface?.release() }
                            activeSurface = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                    }
                }
            }
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!startupId.isNullOrBlank()) {
                Text(
                    text = "STARTUP ID: $startupId",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.72f),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp
                    ),
                    modifier = Modifier.testTag("startup_video_id_text")
                )
            } else {
                Text(
                    text = "TNCF",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.45f),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp
                    )
                )
            }
            TextButton(
                onClick = { finishOnce() },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("startup_video_skip_button")
            ) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White.copy(alpha = 0.90f),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
