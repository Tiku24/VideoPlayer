package com.example.videoplayer.ui.screens

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.videoplayer.ui.ViewModel.VideoViewModel
import com.example.videoplayer.ui.navigation.ExoPlayer

@Composable
fun VideoScreen(vm: VideoViewModel = hiltViewModel(),navController: NavController) {

    LaunchedEffect(Unit) {
        vm.loadAllVideos()
    }
    val list = vm.videoList.collectAsState()
    LazyColumn {
        items(list.value){
            Card(modifier = Modifier.fillMaxWidth().padding(10.dp).clickable {
                val videoUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    requireNotNull(it.id).toLong()
                )
                navController.navigate(ExoPlayer(videoUri.toString()))
            }) {
                Text(it.title!!)
//                Text(it.duration!!)
                Text(it.size!!)
                Text(it.dateAdded!!)
                Text(it.path!!)
                Text(it.thumbnail!!)
                Text(it.fileName!!)
                Text(it.id!!)
            }
        }
    }
}
