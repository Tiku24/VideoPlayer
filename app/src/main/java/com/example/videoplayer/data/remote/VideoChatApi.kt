package com.example.videoplayer.data.remote

import com.example.videoplayer.data.remote.model.TranscriptionResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

data class AudioUploadResponse(
    val message: String,
    val filename: String,
    val size_bytes: Long
)

interface VideoChatApi {

    @Multipart
    @POST("api/video/upload-audio")
    suspend fun uploadAudio(
        @Part file: MultipartBody.Part
    ): Response<AudioUploadResponse>

    @POST("api/video/transcribe/{filename}")
    suspend fun transcribeAudio(
        @Path("filename") filename: String
    ): Response<TranscriptionResponse>
}
