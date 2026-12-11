package com.example.videoplayer.data

data class VideoFile(
    val id: String?,
    val path: String?,
    val title: String?,
    val fileName: String?,
    val size:String?,
    val duration:String?,
    val thumbnail:String? =null,
    val dateAdded: String?,
    val data:String?

)
