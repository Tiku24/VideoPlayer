package com.example.videoplayer.data

import com.example.videoplayer.data.local.TranscriptSegmentEntity
import com.example.videoplayer.data.local.VideoTranscriptEntity
import com.example.videoplayer.data.local.dao.TranscriptDao
import com.example.videoplayer.data.remote.model.TranscriptionResponse
import com.example.videoplayer.domain.TranscriptRepo
import javax.inject.Inject
import javax.inject.Singleton

class TranscriptRepoImpl @Inject constructor(
    private val transcriptDao: TranscriptDao
): TranscriptRepo {
    override suspend fun saveTranscript(
        videoUri: String,
        response: TranscriptionResponse
    ) {
        // Convert API response into Room entity
        val transcriptEntity = VideoTranscriptEntity(
            videoUri = videoUri,
            transcript = response.transcript,
            language = response.language
        )

        // Convert API segments into Room entities
        val segmentEntities = response.segments.map { segment ->

            TranscriptSegmentEntity(
                videoUri = videoUri,
                start = segment.start,
                end = segment.end,
                text = segment.text
            )
        }

        // Save everything in database
        transcriptDao.upsertTranscript(transcriptEntity)

        // Remove old segments if this video was transcribed before
        transcriptDao.deleteSegments(videoUri)

        // Insert new segments
        if (segmentEntities.isNotEmpty()) {
            transcriptDao.insertSegments(segmentEntities)
        }
    }

    override suspend fun getTranscript(videoUri: String): VideoTranscriptEntity? {
        return transcriptDao.getTranscript(videoUri)
    }

    override suspend fun getSegments(videoUri: String): List<TranscriptSegmentEntity> {
        return transcriptDao.getSegments(videoUri)
    }
}