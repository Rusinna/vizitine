package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VideocamOff
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red

private enum class VideoState { LOADING, READY, ERROR }

@Composable
fun VideoPlayer(
    uri: String,
    modifier: Modifier = Modifier,
    fit: Boolean = false,
) {
    val context = LocalContext.current
    var aspect by remember(uri) { mutableFloatStateOf(16f / 9f) }
    var state by remember(uri) { mutableStateOf(VideoState.LOADING) }

    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    aspect = videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
                }
            }

            override fun onRenderedFirstFrame() {
                state = VideoState.READY
            }

            override fun onPlayerError(error: PlaybackException) {
                state = VideoState.ERROR
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> player.pause()
                Lifecycle.Event.ON_RESUME -> player.play()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(
        if (fit) modifier.background(Color.Black) else modifier
            .fillMaxWidth()
            .aspectRatio(aspect)
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { TextureView(it) },
            update = { player.setVideoTextureView(it) },
            modifier = if (fit) Modifier.aspectRatio(aspect) else Modifier.fillMaxSize(),
        )
        when (state) {
            VideoState.LOADING -> MediaState(
                Modifier.fillMaxSize(), VideoIcon, stringResource(R.string.video_loading),
            ) { LinearProgressIndicator(Modifier.width(96.dp), color = Red) }

            VideoState.ERROR -> MediaState(
                Modifier.fillMaxSize(), Icons.Outlined.VideocamOff, stringResource(R.string.video_error),
            ) {
                RetryButton {
                    state = VideoState.LOADING
                    player.prepare()
                    player.play()
                }
            }

            VideoState.READY -> Unit
        }
    }
}
