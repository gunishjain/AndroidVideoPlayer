package com.gunishjain.videoplayer.ui.videoplayer.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
    var bufferedPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    LaunchedEffect(player, updateIntervalMs) {
        while (isActive) {
            val currentDur = player.duration
            val currentPos = player.currentPosition
            val currentBuffered = player.bufferedPosition

            if (currentDur != C.TIME_UNSET) {
                duration = currentDur
                currentPosition = currentPos.coerceIn(0L, currentDur)
                bufferedPosition = currentBuffered.coerceIn(0L, currentDur)
            } else {
                duration = 0L
                currentPosition = 0L
                bufferedPosition = 0L
            }
            delay(updateIntervalMs)
        }
    }

    return remember(currentPosition, bufferedPosition, duration) {
        Media3ProgressState(currentPosition, bufferedPosition, duration)
    }
}

@Stable
data class Media3ProgressState(
    val currentPosition: Long,
    val bufferedPosition: Long,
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
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            // 1. Bottom layer: The Buffered Progress (Gray)
            if (progressState.duration > 0) {
                LinearProgressIndicator(
                    progress = { progressState.bufferedPosition.toFloat() / progressState.duration.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 0.dp), // Match slider's padding if needed
                    color = Color.Gray.copy(alpha = 0.5f),
                    trackColor = Color.Gray.copy(alpha = 0.2f),
                )
            }

            // 2. Top layer: The Seekable Slider (Red)
            Slider(
                value = currentPos.toFloat(),
                valueRange = 0f..progressState.duration.coerceAtLeast(1L).toFloat(),
                onValueChange = { newPos ->
                    if (!isScrubbing) {
                        isScrubbing = true
                        player.pause()
                    }
                    val seekTarget = newPos.toLong()
                    scrubPosition = seekTarget
                    player.seekTo(seekTarget)
                },
                onValueChangeFinished = {
                    player.seekTo(scrubPosition)
                    isScrubbing = false
                    player.play()
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.Red,
                    activeTrackColor = Color.Red,
                    inactiveTrackColor = Color.Transparent // Make inactive track transparent to see buffer underneath
                )
            )
        }
    }
}