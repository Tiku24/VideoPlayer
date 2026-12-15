package com.example.videoplayer.data

import com.example.videoplayer.data.remote.AudioUploadResponse
import com.example.videoplayer.data.remote.VideoChatApi
import com.example.videoplayer.data.remote.model.TranscriptionResponse
import com.example.videoplayer.domain.AudioUploadRepo
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class AudioUploadRepoImpl @Inject constructor(private val videoChatApi: VideoChatApi): AudioUploadRepo {
    override suspend fun uploadAudio(file: File): AudioUploadResponse {
        val requestBody = file.asRequestBody(
            "audio/mp4".toMediaType()
        )

        val audioPart = MultipartBody.Part.createFormData(
            name = "file",
            filename = "audio.m4a",
            body = requestBody
        )

        val response = videoChatApi.uploadAudio(audioPart)

        if (!response.isSuccessful) {
            throw Exception("Upload failed: ${response.code()}")
        }

        return response.body()
            ?: throw Exception("Empty server response")
    }

    override suspend fun transcribeAudio(filename: String): TranscriptionResponse {
        val response = videoChatApi.transcribeAudio(filename)

        if (!response.isSuccessful) {
            throw Exception("Transcription failed: ${response.code()}")
        }

        return response.body()
            ?: throw Exception("Empty transcription response")
    }
}