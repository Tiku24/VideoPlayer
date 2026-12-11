package com.example.videoplayer.domain

import android.app.Application
import com.example.videoplayer.data.VideoFile
import kotlinx.coroutines.flow.Flow

interface VideoPlayerRepo {
    suspend fun getAllVideos(application: Application): Flow<List<VideoFile>>
    suspend fun getVideosByFolder(application: Application): Flow<Map<String,List<VideoFile>>>
}