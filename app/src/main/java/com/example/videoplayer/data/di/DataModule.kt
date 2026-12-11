package com.example.videoplayer.data.di

import android.app.Application
import com.example.videoplayer.data.VideoPlayerRepoImpl
import com.example.videoplayer.data.audio.AudioExtractor
import com.example.videoplayer.domain.AudioUploadRepo
import com.example.videoplayer.domain.VideoPlayerRepo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    fun provideRepo(): VideoPlayerRepo{
        return VideoPlayerRepoImpl()
    }

    @Provides
    @Singleton
    fun provideAudioExtractor(application: Application): AudioExtractor{
        return AudioExtractor(application)
    }
}