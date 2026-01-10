package com.gunishjain.videoplayer.ui.videoplayerAndroidView

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.gunishjain.videoplayer.ui.videoplayer.MetaDataReader
import com.gunishjain.videoplayer.ui.videoplayer.VideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AndroidViewPlayerViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    val player: Player,
    private val metaDataReader: MetaDataReader
): ViewModel() {

    private val videoUris = savedStateHandle.getStateFlow("videoUris", emptyList<Uri>())

    val videoItems = videoUris.map { uris ->
        uris.map { uri ->
            VideoItem(
                contentUri = uri,
                name = metaDataReader.getMetaDataFromUri(uri)?.fileName ?: "Unknown Video",
                mediaItem = MediaItem.fromUri(uri)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {

        player.prepare()
        player.repeatMode = Player.REPEAT_MODE_OFF
        
        // LISTENER: React to player events (this is how you detect video transitions)
        player.addListener(object : Player.Listener {
            // Called whenever playback state changes (IDLE, BUFFERING, READY, ENDED)
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_ENDED -> {
                        // All videos in the playlist have finished
                        // You could show a "Replay All" button or navigate away
                    }
                    Player.STATE_READY -> {
                        // Video is loaded and ready to play
                        // This fires for EACH video in the playlist as they become ready
                    }
                }
            }
            
            // Called when the player moves to a different MediaItem in the playlist
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                // reason can be MEDIA_ITEM_TRANSITION_REASON_AUTO (auto-advance)
                // or MEDIA_ITEM_TRANSITION_REASON_SEEK (user manually skipped)
                // You could update UI here to show "Now Playing: Video 2"
            }
        })
    }

    fun addVideoUri(uri: Uri) {
        savedStateHandle["videoUris"] = videoUris.value + uri
        player.addMediaItem(MediaItem.fromUri(uri))
        
        // If player is idle (no videos were playing), start playback
        if (player.playbackState == Player.STATE_IDLE) {
            player.prepare() // Re-prepare if needed
            player.play()
        }
    }

    fun playVideo(uri: Uri) {
        val mediaItem = videoItems.value.find { it.contentUri == uri }?.mediaItem ?: return
        
        // Replace entire playlist with this single video
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    fun playAllVideos() {
        if (videoItems.value.isEmpty()) return
        
        val mediaItems = videoItems.value.map { it.mediaItem }
        
        // Load all videos into the player's queue
        player.setMediaItems(mediaItems)
        
        // Start from the beginning of the first video
        player.seekTo(0, 0)
        
        player.prepare()
        player.play()
    }

    fun skipToNext() {
        if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
        }
    }

    fun skipToPrevious() {
        if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
        }
    }

    /**
     * CLEANUP: Always release the player when the ViewModel is destroyed.
     * - ExoPlayer allocates native memory (decoders, buffers) outside the JVM
     * - If you don't call release(), these resources leak even after garbage collection
     * - This can cause "Too many open files" errors or decoder allocation failures
     */
    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
