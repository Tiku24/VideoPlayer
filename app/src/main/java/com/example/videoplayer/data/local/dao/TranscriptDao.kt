package com.example.videoplayer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.videoplayer.data.local.TranscriptSegmentEntity
import com.example.videoplayer.data.local.VideoTranscriptEntity

@Dao
interface TranscriptDao {

    // Insert or update the complete transcript
    @Upsert
    suspend fun upsertTranscript(
        transcript: VideoTranscriptEntity
    )

    // Insert all timestamped segments
    @Insert
    suspend fun insertSegments(
        segments: List<TranscriptSegmentEntity>
    )

    // Delete existing segments before saving new ones
    @Query(
        "DELETE FROM transcript_segments WHERE videoUri = :videoUri"
    )
    suspend fun deleteSegments(videoUri: String)

    // Get complete transcript
    @Query(
        "SELECT * FROM video_transcripts WHERE videoUri = :videoUri"
    )
    suspend fun getTranscript(
        videoUri: String
    ): VideoTranscriptEntity?

    // Get all segments for a video
    @Query(
        "SELECT * FROM transcript_segments WHERE videoUri = :videoUri ORDER BY start ASC"
    )
    suspend fun getSegments(
        videoUri: String
    ): List<TranscriptSegmentEntity>

    // Delete transcript (segments are deleted automatically by foreign key)
    @Query(
        "DELETE FROM video_transcripts WHERE videoUri = :videoUri"
    )
    suspend fun deleteTranscript(videoUri: String)
}