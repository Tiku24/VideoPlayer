package com.example.videoplayer.ui.ViewModel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.audio.AudioExtractor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


@HiltViewModel
class VideoChatViewModel @Inject constructor(
    private val audioExtractor: AudioExtractor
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
                val file = audioExtractor.extractToWav(videoUri)
                _audioFile.value = file
            } catch (e: Exception) {
                _error.value = e.message ?: "Audio extraction failed"
            } finally {
                _isExtracting.value = false
            }
        }
    }
}
