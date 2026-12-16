package com.example.videoplayer.data.di

import android.content.Context
import androidx.room.Room
import com.example.videoplayer.data.TranscriptRepoImpl
import com.example.videoplayer.data.VideoPlayerRepoImpl
import com.example.videoplayer.data.local.VideoDatabase
import com.example.videoplayer.data.local.dao.TranscriptDao
import com.example.videoplayer.domain.TranscriptRepo
import com.example.videoplayer.domain.VideoPlayerRepo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideVideoDatabase(
        @ApplicationContext context: Context
    ): VideoDatabase {

        return Room.databaseBuilder(
            context,
            VideoDatabase::class.java,
            "video_player_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideTranscriptDao(
        database: VideoDatabase
    ): TranscriptDao {
        return database.transcriptDao()
    }

    @Provides
    @Singleton
    fun provideTranscriptRepo(dao: TranscriptDao): TranscriptRepo{
        return TranscriptRepoImpl(dao)
    }

}