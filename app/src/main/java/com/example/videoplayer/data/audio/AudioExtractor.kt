package com.example.videoplayer.data.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import javax.inject.Inject

class AudioExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun extractToWav(uri: Uri): File =
        withContext(Dispatchers.IO) {

            val outputFile = File(
                context.cacheDir,
                "extracted_audio_${System.currentTimeMillis()}.wav"
            )

            val extractor = MediaExtractor()
            var decoder: MediaCodec? = null
            var wavFile: RandomAccessFile? = null

            try {
                // 1. Open the selected video.
                extractor.setDataSource(context, uri, null)

                // 2. Find an audio track.
                var audioTrackIndex = -1
                var audioFormat: MediaFormat? = null

                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(
                        MediaFormat.KEY_MIME
                    ) ?: continue

                    if (mime.startsWith("audio/")) {
                        audioTrackIndex = i
                        audioFormat = format
                        break
                    }
                }

                require(audioTrackIndex >= 0) {
                    "No audio track found in video"
                }

                val format = requireNotNull(audioFormat)
                val mime = requireNotNull(
                    format.getString(MediaFormat.KEY_MIME)
                )

                // 3. Select the audio track.
                extractor.selectTrack(audioTrackIndex)

                // 4. Create the audio decoder.
                decoder = MediaCodec.createDecoderByType(mime)

                decoder.configure(format, null, null, 0)
                decoder.start()

                // 5. Prepare WAV output.
                wavFile = RandomAccessFile(outputFile, "rw")
                wavFile.setLength(0)

                // Reserve 44 bytes for WAV header.
                wavFile.write(ByteArray(44))

                val codec = decoder
                val bufferInfo = MediaCodec.BufferInfo()

                var inputFinished = false
                var outputFinished = false

                var sampleRate = 0
                var channels = 0
                var totalPcmBytes = 0L

                // 6. Feed encoded samples and drain decoded PCM.
                while (!outputFinished) {

                    currentCoroutineContext().ensureActive()

                    // Feed decoder input.
                    if (!inputFinished) {
                        val inputIndex = codec.dequeueInputBuffer(10_000)

                        if (inputIndex >= 0) {
                            val inputBuffer =
                                codec.getInputBuffer(inputIndex)
                                    ?: error("Input buffer unavailable")

                            inputBuffer.clear()

                            val sampleSize =
                                extractor.readSampleData(inputBuffer, 0)

                            if (sampleSize < 0) {
                                codec.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    0,
                                    0L,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputFinished = true
                            } else {
                                codec.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    sampleSize,
                                    extractor.sampleTime,
                                    0
                                )
                                extractor.advance()
                            }
                        }
                    }

                    // Read decoded output.
                    val outputIndex = codec.dequeueOutputBuffer(
                        bufferInfo,
                        10_000
                    )

                    when {
                        outputIndex >= 0 -> {

                            if (bufferInfo.size > 0) {

                                val outputBuffer =
                                    codec.getOutputBuffer(outputIndex)
                                        ?: error("Output buffer unavailable")

                                val pcmEncoding = if (
                                    android.os.Build.VERSION.SDK_INT >= 24 &&
                                    codec.outputFormat.containsKey(
                                        MediaFormat.KEY_PCM_ENCODING
                                    )
                                ) {
                                    codec.outputFormat.getInteger(
                                        MediaFormat.KEY_PCM_ENCODING
                                    )
                                } else {
                                    android.media.AudioFormat.ENCODING_PCM_16BIT
                                }

                                require(
                                    pcmEncoding ==
                                            android.media.AudioFormat.ENCODING_PCM_16BIT
                                ) {
                                    "Only 16-bit PCM is supported in this version"
                                }

                                sampleRate = codec.outputFormat.getInteger(
                                    MediaFormat.KEY_SAMPLE_RATE
                                )

                                channels = codec.outputFormat.getInteger(
                                    MediaFormat.KEY_CHANNEL_COUNT
                                )

                                outputBuffer.position(bufferInfo.offset)
                                outputBuffer.limit(
                                    bufferInfo.offset + bufferInfo.size
                                )

                                val bytes = ByteArray(bufferInfo.size)
                                outputBuffer.get(bytes)

                                wavFile.write(bytes)
                                totalPcmBytes += bytes.size
                            }

                            codec.releaseOutputBuffer(outputIndex, false)

                            if (
                                bufferInfo.flags and
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                            ) {
                                outputFinished = true
                            }
                        }

                        outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            // Decoder output format is now available.
                        }
                    }
                }

                require(sampleRate > 0 && channels > 0) {
                    "Invalid decoded audio format"
                }

                // 7. Write the final WAV header.
                writeWavHeader(
                    wavFile,
                    totalPcmBytes,
                    sampleRate,
                    channels
                )

                outputFile

            } catch (e: Exception) {
                outputFile.delete()
                throw e

            } finally {
                try {
                    decoder?.stop()
                } catch (_: Exception) {
                }

                decoder?.release()
                extractor.release()
                wavFile?.close()
            }
        }

    private fun writeWavHeader(
        file: RandomAccessFile,
        pcmSize: Long,
        sampleRate: Int,
        channels: Int
    ) {
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8

        file.seek(0)

        file.writeBytes("RIFF")
        file.writeIntLE((36 + pcmSize).toInt())
        file.writeBytes("WAVE")

        file.writeBytes("fmt ")
        file.writeIntLE(16)
        file.writeShortLE(1)
        file.writeShortLE(channels)
        file.writeIntLE(sampleRate)
        file.writeIntLE(byteRate)
        file.writeShortLE(blockAlign)
        file.writeShortLE(bitsPerSample)

        file.writeBytes("data")
        file.writeIntLE(pcmSize.toInt())
    }

    private fun RandomAccessFile.writeIntLE(value: Int) {
        write(value and 0xFF)
        write((value shr 8) and 0xFF)
        write((value shr 16) and 0xFF)
        write((value shr 24) and 0xFF)
    }

    private fun RandomAccessFile.writeShortLE(value: Int) {
        write(value and 0xFF)
        write((value shr 8) and 0xFF)
    }
}
