package com.example.videoplayer.domain

import com.example.videoplayer.data.local.TranscriptSegmentEntity
import com.example.videoplayer.data.local.VideoTranscriptEntity
import com.example.videoplayer.data.remote.model.TranscriptionResponse

interface TranscriptRepo {
    suspend fun saveTranscript(videoUri: String, response: TranscriptionResponse)
    suspend fun getTranscript(videoUri: String): VideoTranscriptEntity?
    suspend fun getSegments(videoUri: String): List<TranscriptSegmentEntity>
}