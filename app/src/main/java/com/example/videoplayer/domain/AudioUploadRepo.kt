package com.example.videoplayer.domain

import com.example.videoplayer.data.remote.AudioUploadResponse
import java.io.File

interface AudioUploadRepo {
    suspend fun uploadAudio(file: File): AudioUploadResponse
}