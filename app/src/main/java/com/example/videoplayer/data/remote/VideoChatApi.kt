package com.example.videoplayer.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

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
}
