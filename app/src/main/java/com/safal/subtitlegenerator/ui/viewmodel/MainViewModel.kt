package com.safal.subtitlegenerator.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.safal.subtitlegenerator.engine.SpeechRecognitionEngine
import com.safal.subtitlegenerator.engine.SubtitleExporter
import com.safal.subtitlegenerator.engine.VideoMetadataHelper
import com.safal.subtitlegenerator.model.SubtitleSegment
import com.safal.subtitlegenerator.model.SubtitleStyle
import com.safal.subtitlegenerator.model.VideoInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val speechEngine = SpeechRecognitionEngine(application)

    private val _videoInfo = MutableStateFlow<VideoInfo?>(null)
    val videoInfo: StateFlow<VideoInfo?> = _videoInfo.asStateFlow()

    private val _isTranscribing = MutableStateFlow(false)
    val isTranscribing: StateFlow<Boolean> = _isTranscribing.asStateFlow()

    private val _transcriptionProgress = MutableStateFlow(0f)
    val transcriptionProgress: StateFlow<Float> = _transcriptionProgress.asStateFlow()

    private val _transcriptionStatus = MutableStateFlow("")
    val transcriptionStatus: StateFlow<String> = _transcriptionStatus.asStateFlow()

    private val _subtitles = MutableStateFlow<List<SubtitleSegment>>(emptyList())
    val subtitles: StateFlow<List<SubtitleSegment>> = _subtitles.asStateFlow()

    private val _selectedStyle = MutableStateFlow(SubtitleStyle.HormoziViral)
    val selectedStyle: StateFlow<SubtitleStyle> = _selectedStyle.asStateFlow()

    private val _currentPlaybackMs = MutableStateFlow(0L)
    val currentPlaybackMs: StateFlow<Long> = _currentPlaybackMs.asStateFlow()

    private val _exportNotification = MutableStateFlow<String?>(null)
    val exportNotification: StateFlow<String?> = _exportNotification.asStateFlow()

    fun onVideoSelected(uri: Uri) {
        val info = VideoMetadataHelper.extractVideoInfo(getApplication(), uri)
        _videoInfo.value = info
        _subtitles.value = emptyList()
        // Automatically start transcription on selection
        startTranscription(uri, info.durationMs)
    }

    fun resetVideo() {
        _videoInfo.value = null
        _subtitles.value = emptyList()
        _isTranscribing.value = false
    }

    fun startTranscription(uri: Uri, durationMs: Long) {
        if (_isTranscribing.value) return
        viewModelScope.launch {
            _isTranscribing.value = true
            _transcriptionProgress.value = 0f
            _transcriptionStatus.value = "Starting..."

            try {
                val segments = speechEngine.transcribeVideo(
                    videoUri = uri,
                    durationMs = durationMs,
                    wordsPerSegment = _selectedStyle.value.wordsPerLine
                ) { progress, status ->
                    _transcriptionProgress.value = progress
                    _transcriptionStatus.value = status
                }
                _subtitles.value = segments
            } catch (e: Exception) {
                _transcriptionStatus.value = "Error: ${e.localizedMessage}"
            } finally {
                _isTranscribing.value = false
            }
        }
    }

    fun selectStyle(style: SubtitleStyle) {
        _selectedStyle.value = style
    }

    fun updatePlaybackPosition(ms: Long) {
        _currentPlaybackMs.value = ms
    }

    fun updateSegmentText(id: Int, newText: String) {
        _subtitles.value = _subtitles.value.map { seg ->
            if (seg.id == id) {
                // Adjust words if possible
                val newWords = newText.split("\\s+".toRegex()).filter { it.isNotBlank() }
                val updatedWords = if (newWords.size == seg.words.size) {
                    seg.words.mapIndexed { i, w -> w.copy(word = newWords[i]) }
                } else {
                    val step = (seg.durationMs / newWords.size.coerceAtLeast(1))
                    newWords.mapIndexed { i, w ->
                        com.safal.subtitlegenerator.model.WordTimestamp(
                            word = w,
                            startMs = seg.startMs + (i * step),
                            endMs = seg.startMs + ((i + 1) * step)
                        )
                    }
                }
                seg.copy(text = newText, words = updatedWords)
            } else seg
        }
    }

    fun exportSrt() {
        val info = _videoInfo.value ?: return
        val segments = _subtitles.value
        if (segments.isEmpty()) return

        val uri = SubtitleExporter.exportSrt(getApplication(), segments, info.name)
        _exportNotification.value = if (uri != null) {
            "SRT exported to Downloads/SubtitleGeneratorPro"
        } else {
            "Failed to export SRT"
        }
    }

    fun exportAss() {
        val info = _videoInfo.value ?: return
        val segments = _subtitles.value
        if (segments.isEmpty()) return

        val uri = SubtitleExporter.exportAss(
            getApplication(),
            segments,
            _selectedStyle.value,
            info.name,
            info.width,
            info.height
        )
        _exportNotification.value = if (uri != null) {
            "Karaoke ASS exported to Downloads/SubtitleGeneratorPro"
        } else {
            "Failed to export ASS"
        }
    }

    fun clearNotification() {
        _exportNotification.value = null
    }
}
