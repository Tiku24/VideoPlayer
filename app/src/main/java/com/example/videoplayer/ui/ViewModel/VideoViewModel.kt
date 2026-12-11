package com.example.videoplayer.ui.ViewModel

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.VideoFile
import com.example.videoplayer.domain.VideoPlayerRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoViewModel @Inject constructor(private val application: Application, private val repo: VideoPlayerRepo):ViewModel() {
    val videoList = MutableStateFlow(emptyList<VideoFile>())
    init {
        loadAllVideos()
    }
    fun loadAllVideos(){
        viewModelScope.launch {
            repo.getAllVideos(application).collectLatest {
                videoList.value = it
                Log.d("TAG", "loadAllVideos: $it")
            }
        }
    }
}