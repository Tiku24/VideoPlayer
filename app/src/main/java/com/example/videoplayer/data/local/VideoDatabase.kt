package com.example.videoplayer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.videoplayer.data.local.dao.TranscriptDao

@Database(
    entities = [
        VideoTranscriptEntity::class,
        TranscriptSegmentEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class VideoDatabase : RoomDatabase() {

    abstract fun transcriptDao(): TranscriptDao
}