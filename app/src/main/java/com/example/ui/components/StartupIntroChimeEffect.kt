package com.example.ui.components

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.example.R

/**
 * Plays TNCF's original, royalty-free ambient startup chime once per splash entry,
 * safely respecting lifecycle disposal and silently ignoring playback errors.
 */
@Composable
fun StartupIntroChimeEffect(enabled: Boolean) {
    if (!enabled) return
    val context = LocalContext.current
    DisposableEffect(Unit) {
        var player: MediaPlayer? = null
        var disposed = false
        runCatching {
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            context.applicationContext.resources.openRawResourceFd(R.raw.tncf_intro_chime).use { afd ->
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            mp.setOnPreparedListener { ready ->
                if (disposed) {
                    runCatching { ready.release() }
                    if (player === ready) player = null
                } else {
                    runCatching { ready.start() }
                }
            }
            mp.setOnCompletionListener { finished ->
                runCatching { finished.release() }
                if (player === finished) player = null
            }
            mp.setOnErrorListener { failed, _, _ ->
                runCatching { failed.release() }
                if (player === failed) player = null
                true
            }
            mp.prepareAsync()
        }.onFailure {
            val failed = player
            player = null
            if (failed != null) {
                runCatching { failed.release() }
            }
        }
        onDispose {
            disposed = true
            val current = player
            player = null
            if (current != null) {
                runCatching { if (current.isPlaying) current.stop() }
                runCatching { current.release() }
            }
        }
    }
}
