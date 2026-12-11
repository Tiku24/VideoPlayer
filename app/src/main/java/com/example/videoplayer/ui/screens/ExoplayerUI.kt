package com.example.videoplayer.ui.screens

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.videoplayer.ui.ViewModel.VideoChatViewModel
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ExoplayerUI(videoUri:String,chatViewModel: VideoChatViewModel= hiltViewModel()) {

    val isExtracting by chatViewModel.isExtracting.collectAsStateWithLifecycle()
    val audioFile by chatViewModel.audioFile.collectAsStateWithLifecycle()
    val error by chatViewModel.error.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val exoPlayer = remember(context, videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        PlayerScreen(exoPlayer = exoPlayer)

        Button(
            onClick = {
                chatViewModel.extractAudio(videoUri.toUri())
            }
        ) {
            Text("Prepare video for AI")
        }

        if (isExtracting) {
            CircularProgressIndicator()
            Text("Extracting audio...")
        }

        audioFile?.let {
            Text("Audio extraction completed!${it.name}")
            Text( "Exists: ${it.exists()}")
            Text("Size: ${it.length()} bytes")
        }

        error?.let {
            Text(it)
        }
    }



//    Column{
//        DisposableEffect(
//            AndroidView(
//                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
//                factory = {
//                    PlayerView(context).apply {
//                        player = exoPlayer
//                    }
//                },
//                update = {
//                    it.player = exoPlayer
//                }
//            )
//        ) {
//            onDispose {
//                exoPlayer.release()
//            }
//        }
//    }
}


@Composable
fun PlayerScreen(exoPlayer: ExoPlayer) {
    val context = LocalContext.current
    var showLoading by remember(exoPlayer) {
        mutableStateOf(exoPlayer.playbackState != Player.STATE_READY)
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                showLoading = playbackState == Player.STATE_BUFFERING || playbackState == Player.STATE_IDLE
            }

            override fun onPlayerError(error: PlaybackException) {
                showLoading = false
                Log.e("VideoPlayer", "Playback failed for ${exoPlayer.currentMediaItem?.localConfiguration?.uri}", error)
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ){
        AndroidView(
            factory = {
                PlayerView(context).apply {
                    player = exoPlayer
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (showLoading){
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
