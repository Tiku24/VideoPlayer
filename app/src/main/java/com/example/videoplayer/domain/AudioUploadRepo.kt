package com.example.videoplayer.domain

import com.example.videoplayer.data.remote.AudioUploadResponse
import com.example.videoplayer.data.remote.model.TranscriptionResponse
import java.io.File

interface AudioUploadRepo {
    suspend fun uploadAudio(file: File): AudioUploadResponse
    suspend fun transcribeAudio(filename: String): TranscriptionResponse
}