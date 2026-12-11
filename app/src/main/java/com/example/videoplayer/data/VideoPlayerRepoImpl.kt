package com.example.videoplayer.data

import android.app.Application
import android.content.ContentUris
import android.provider.MediaStore
import com.example.videoplayer.domain.VideoPlayerRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.io.File

class VideoPlayerRepoImpl: VideoPlayerRepo {
    override suspend fun getAllVideos(application: Application): Flow<List<VideoFile>> {
        val allVideos = ArrayList<VideoFile>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.RELATIVE_PATH,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DATA
        )
        val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val cursor = application.contentResolver.query(uri, projection, null, null, null)

        if (cursor != null){
            while (cursor.moveToNext()){
                val id = cursor.getString(0)
                val title = cursor.getString(1)
                val size = cursor.getString(2)
                val duration = cursor.getString(3)
                val path = cursor.getString(4)
                val fileName = cursor.getString(5)
                val dateAdded = cursor.getString(6)
                val data = cursor.getString(7)

                val thumbnails = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id.toLong()
                )
                val videoFile = VideoFile(
                    id = id,
                    path = path,
                    title = title,
                    fileName = fileName,
                    size = size,
                    duration = duration,
                    thumbnail = thumbnails.toString(),
                    dateAdded = dateAdded,
                    data = data
                )
                allVideos.add(videoFile)
                if (cursor.isLast) {
                    break
                }
            }
        }
        cursor?.close()
        return flow {
            emit(allVideos)
        }
    }

    override suspend fun getVideosByFolder(application: Application): Flow<Map<String, List<VideoFile>>> {
        val allVideos = getAllVideos(application).first()
        val videosByFolder = allVideos.groupBy {
            File(it.path).parentFile?.name ?: "Unknown"
        }
        return flow {
            emit(videosByFolder)
        }
    }
}