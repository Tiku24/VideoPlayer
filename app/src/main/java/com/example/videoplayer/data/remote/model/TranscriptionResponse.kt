package com.example.videoplayer.data.remote.model

data class TranscriptionResponse(
    val language: String,
    val message: String,
    val segments: List<Segment>,
    val transcript: String
)