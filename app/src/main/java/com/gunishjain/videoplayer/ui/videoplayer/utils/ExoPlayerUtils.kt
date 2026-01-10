package com.gunishjain.videoplayer.ui.videoplayer.utils

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.media3.common.C
import androidx.media3.common.Player
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay

@Composable
fun rememberMedia3ProgressState(
    player: Player,
    updateIntervalMs: Long = 200L
): Media3ProgressState {
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    LaunchedEffect(player, updateIntervalMs) {
        while (isActive) {
            val currentDur = player.duration
            val currentPos = player.currentPosition

            if (currentDur != C.TIME_UNSET) {
                duration = currentDur
                currentPosition = currentPos.coerceIn(0L, currentDur)
            } else {
                duration = 0L
                currentPosition = 0L
            }
            delay(updateIntervalMs)
        }
    }

    return remember(currentPosition, duration) {
        Media3ProgressState(currentPosition, duration)
    }
}

@Stable
data class Media3ProgressState(
    val currentPosition: Long,
    val duration: Long
)

@Composable
fun VideoScrubber(player: Player) {
    val progressState = rememberMedia3ProgressState(player)

    // Track if user is dragging locally
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosition by remember { mutableLongStateOf(0L) }

    val currentPos = if (isScrubbing) scrubPosition else progressState.currentPosition

    Column {
        Slider(
            value = currentPos.toFloat(),
            valueRange = 0f..progressState.duration.coerceAtLeast(1L).toFloat(),
            onValueChange = { newPos ->
                if (!isScrubbing) {
                    isScrubbing = true
                    player.pause() // Pause while scrubbing for smoothness
                }
                val seekTarget = newPos.toLong()
                scrubPosition = seekTarget
                player.seekTo(seekTarget) // Now works smoothly with SeekParameters.EXACT
            },
            onValueChangeFinished = {
                player.seekTo(scrubPosition)
                isScrubbing = false
                player.play() // Resume playback
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.Black,
                activeTrackColor = Color.Red,
                inactiveTrackColor = Color.Gray.copy(alpha = 0.5f)
            )
        )

    }
}