package com.example.videoplayer.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "video_transcripts")
data class VideoTranscriptEntity(

    @PrimaryKey
    val videoUri: String,

    val transcript: String,

    val language: String?,

    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transcript_segments",
    foreignKeys = [
        ForeignKey(
            entity = VideoTranscriptEntity::class,
            parentColumns = ["videoUri"],
            childColumns = ["videoUri"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("videoUri")]
)
data class TranscriptSegmentEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val videoUri: String,

    val start: Double,

    val end: Double,

    val text: String
)