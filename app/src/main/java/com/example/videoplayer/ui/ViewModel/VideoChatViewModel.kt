package com.example.videoplayer.ui.ViewModel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.audio.AudioExtractor
import com.example.videoplayer.domain.AudioUploadRepo
import com.example.videoplayer.domain.TranscriptRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


@HiltViewModel
class VideoChatViewModel @Inject constructor(
    private val audioExtractor: AudioExtractor,
    private val audioUploadRepo: AudioUploadRepo,
    private val transcriptRepo: TranscriptRepo
) : ViewModel() {

    private val _isExtracting = MutableStateFlow(false)
    val isExtracting = _isExtracting.asStateFlow()

    private val _audioFile = MutableStateFlow<File?>(null)
    val audioFile = _audioFile.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun extractAudio(videoUri: Uri) {
        viewModelScope.launch {
            _isExtracting.value = true
            _error.value = null

            try {
                val file = audioExtractor.extractToM4a(videoUri)
                _audioFile.value = file
                val response = audioUploadRepo.uploadAudio(file)
                Log.e("Response", "Upload response: $response")
                transcribeAudio(filename = response.filename, videoUri = videoUri.toString())
            } catch (e: Exception) {
                _error.value = e.message ?: "Audio extraction failed"
            } finally {
                _isExtracting.value = false
            }
        }
    }

    fun transcribeAudio(filename: String,videoUri: String) {
        viewModelScope.launch {
            _error.value = null
            try {
                val response = audioUploadRepo.transcribeAudio(filename)
                Log.d("VideoChatViewModel", "Transcription response: $response")
                transcriptRepo.saveTranscript(
                    videoUri = videoUri,
                    response = response
                )
                Log.d("VideoChatViewModel", "Transcript saved successfully")
                val savedTranscript = transcriptRepo.getTranscript(
                    videoUri
                )

                val savedSegments = transcriptRepo.getSegments(
                    videoUri
                )

                Log.d("ROOM_TEST", "Transcript: ${savedTranscript?.transcript}")
                Log.d("ROOM_TEST", "Language: ${savedTranscript?.language}")
                Log.d("ROOM_TEST", "Total segments: ${savedSegments.size}")

                savedSegments.forEach { segment ->
                    Log.d(
                        "ROOM_TEST",
                        "${segment.start} - ${segment.end}: ${segment.text}"
                    )
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Audio transcription failed"
                Log.d("VideoChatViewModel", "Transcription response: ${e.message}")
            }
        }
    }
}
