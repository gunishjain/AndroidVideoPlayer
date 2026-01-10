package com.gunishjain.videoplayer.ui.videoplayerAndroidView

import android.content.pm.ActivityInfo
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView

@Composable
fun AndroidViewPlayerRoute(
    modifier: Modifier = Modifier,
    viewModel: AndroidViewPlayerViewModel = hiltViewModel(),
) {
    val videoItems by viewModel.videoItems.collectAsState()
    var isFullScreen by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    
    val selectVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let(viewModel::addVideoUri) // Add selected video to playlist
        }
    )

    LaunchedEffect(isFullScreen) {
        activity?.let { act ->
            if (isFullScreen) {
                // HIDE SYSTEM BARS (status bar at top, navigation bar at bottom)
                act.window?.insetsController?.apply {
                    hide(WindowInsets.Type.systemBars())
                    // BEHAVIOR: Swipe from edge shows bars temporarily, then auto-hides
                    systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
                
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                // RESTORE SYSTEM BARS when exiting fullscreen
                act.window?.insetsController?.show(WindowInsets.Type.systemBars())
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }
    
    BackHandler(enabled = isFullScreen) {
        isFullScreen = false
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.player.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    // viewModel.player.play() 
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (isFullScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidViewPlayerView(
                player = viewModel.player,
                isFullScreen = isFullScreen,
                onFullScreenToggle = { isFullScreen = it },
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            AndroidViewPlayerView(
                player = viewModel.player,
                isFullScreen = isFullScreen,
                onFullScreenToggle = { isFullScreen = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // PREVIOUS BUTTON
                IconButton(onClick = { viewModel.skipToPrevious() }) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Previous Video"
                    )
                }

                // ADD VIDEO BUTTON
                IconButton(onClick = {
                    selectVideoLauncher.launch("video/*") // Filter to show only videos
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Video"
                    )
                }

                // PLAY ALL BUTTON
                IconButton(
                    onClick = { viewModel.playAllVideos() },
                    enabled = videoItems.isNotEmpty() // Disable if no videos
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play All Videos"
                    )
                }

                // NEXT BUTTON
                IconButton(onClick = { viewModel.skipToNext() }) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Next Video"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Playlist (${videoItems.size} videos)",
                style = MaterialTheme.typography.titleMedium
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(videoItems) { videoItem ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                // Play this specific video immediately
                                viewModel.playVideo(videoItem.contentUri)
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = videoItem.name,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun AndroidViewPlayerView(
    player: androidx.media3.common.Player,
    isFullScreen: Boolean,
    onFullScreenToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context ->
            // FACTORY: Create the PlayerView once
            PlayerView(context).apply {

                this.player = player
                useController = true
                setFullscreenButtonClickListener { isNowFullscreen ->
                    onFullScreenToggle(isNowFullscreen)
                }

            }
        },
        update = { view ->
            // Called on every recomposition
            view.player = player
            // setControllerShowTimeoutMs = 0 means controls stay visible in fullscreen
            if (isFullScreen) {
                view.controllerShowTimeoutMs = 0 // Keep controls visible in fullscreen
            } else {
                view.controllerShowTimeoutMs = 2000 // Auto-hide after 5 seconds in normal mode
            }
        },
        modifier = modifier
    )
}

