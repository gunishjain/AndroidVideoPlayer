package com.gunishjain.videoplayer.ui.videoplayer

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.buttons.SeekBackButton
import androidx.media3.ui.compose.state.rememberPlayPauseButtonState
import com.gunishjain.videoplayer.ui.videoplayer.utils.VideoScrubber


@Composable
fun PlayerRoute(
    modifier: Modifier = Modifier,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val videoItems by viewModel.videoItems.collectAsState()
    val selectVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let(viewModel::addVideoUri)
        }
    )

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                        Lifecycle.Event.ON_STOP -> {
                    viewModel.player.pause()}
                Lifecycle.Event.ON_RESUME ->{
                    viewModel.player.play()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Box(modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            Column {
                PlayerSurface(
                    player = viewModel.player,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16 / 9f)
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    SimplePlayPauseButton(player = viewModel.player)
                }

                VideoScrubber(player = viewModel.player)
            }

        }


        Spacer(modifier = Modifier.height(8.dp))

        Row {
            IconButton(onClick = {
                selectVideoLauncher.launch("video/mp4")
            }) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Select video"
                )
            }

            IconButton(onClick = {
                viewModel.playOnlineVideo()
            }) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Select HLS Video"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(videoItems) { item ->
                Text(
                    text = item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.playVideo(item.contentUri)
                        }
                        .padding(16.dp)
                )
            }
        }
    }


}


@OptIn(UnstableApi::class)
@Composable
fun SimplePlayPauseButton(
    player: Player,
    modifier: Modifier = Modifier
) {
    val state = rememberPlayPauseButtonState(player = player)
    val isPlaying = !state.showPlay

    IconButton(
        onClick = state::onClick,
        enabled = state.isEnabled,
        modifier = modifier
    ) {
        val icon = if (state.showPlay) Icons.Filled.PlayArrow else Icons.Filled.Warning
        val contentDescription = if (state.showPlay) {
            "Play"
        } else {
            "Pause"
        }

        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}