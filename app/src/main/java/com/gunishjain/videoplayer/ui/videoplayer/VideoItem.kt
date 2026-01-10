package com.gunishjain.videoplayer.ui.videoplayer

import android.net.Uri
import androidx.media3.common.MediaItem

data class VideoItem(
    val contentUri: Uri,
    val name: String,
    val mediaItem: MediaItem
)
