package com.example.videoplayer.data.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class AudioExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun extractToM4a(videoUri: Uri): File = withContext(Dispatchers.IO) {

        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false

        val outputFile = File(
            context.cacheDir,
            "extracted_audio_${System.currentTimeMillis()}.m4a"
        )

        try {
            extractor.setDataSource(context, videoUri, null)

            // Find the AAC audio track.
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME)

                Log.d("Audio", "Track $i MIME: $mime")

                if (mime == "audio/mp4a-latm") {
                    audioTrackIndex = i
                    audioFormat = format
                    break
                }
            }

            check(audioTrackIndex != -1 && audioFormat != null) {
                "AAC audio track not found in this video"
            }

            // Select only the audio track.
            extractor.selectTrack(audioTrackIndex)

            // Create an M4A container.
            muxer = MediaMuxer(
                outputFile.absolutePath,
                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
            )

            val outputTrackIndex = muxer.addTrack(audioFormat)
            muxer.start()
            muxerStarted = true

            // Read and copy compressed AAC samples.
            val maxInputSize = if (audioFormat.containsKey(
                    MediaFormat.KEY_MAX_INPUT_SIZE
                )
            ) {
                audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
            } else {
                1024 * 1024
            }

            val buffer = java.nio.ByteBuffer.allocate(maxInputSize)
            val bufferInfo = android.media.MediaCodec.BufferInfo()

            while (true) {
                buffer.clear()

                val sampleSize = extractor.readSampleData(buffer, 0)

                if (sampleSize < 0) break

                bufferInfo.offset = 0
                bufferInfo.size = sampleSize
                bufferInfo.presentationTimeUs = extractor.sampleTime
                bufferInfo.flags = MediaCodec.BUFFER_FLAG_SYNC_FRAME

                muxer.writeSampleData(
                    outputTrackIndex,
                    buffer,
                    bufferInfo
                )

                extractor.advance()
            }

            Log.d("Audio", "M4A saved: ${outputFile.absolutePath}")
            Log.d("Audio", "File size: ${outputFile.length() / (1024 * 1024)} MB")

            check(outputFile.exists() && outputFile.length() > 0) {
                "Audio extraction produced an empty file"
            }

            outputFile

        } catch (e: Exception) {
            outputFile.delete()
            throw e
        } finally {
            if (muxerStarted) {
                try {
                    muxer?.stop()
                } catch (e: Exception) {
                    Log.e("Audio", "Muxer stop failed", e)
                }
            }

            muxer?.release()
            extractor.release()
        }
    }
}