package com.example.videoplayer.data.di

import com.example.videoplayer.data.AudioUploadRepoImpl
import com.example.videoplayer.data.remote.VideoChatApi
import com.example.videoplayer.domain.AudioUploadRepo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {


    @Provides
    fun provideRetrofit(): Retrofit{
        return Retrofit.Builder()
            .baseUrl("http://192.168.0.128:8000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    fun provideVideoChatApi(retrofit: Retrofit): VideoChatApi{
        return retrofit.create(VideoChatApi::class.java)
    }

    @Provides
    fun provideAudioUploadRepo(videoChatApi: VideoChatApi): AudioUploadRepo {
        return AudioUploadRepoImpl(videoChatApi)
    }
}