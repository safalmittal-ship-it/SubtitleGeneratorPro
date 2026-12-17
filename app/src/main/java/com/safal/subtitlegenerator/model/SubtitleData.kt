package com.safal.subtitlegenerator.model

import java.io.Serializable

data class WordTimestamp(
    val word: String,
    val startMs: Long,
    val endMs: Long
) : Serializable {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0)
}

data class SubtitleSegment(
    val id: Int,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val words: List<WordTimestamp> = emptyList()
) : Serializable {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0)

    fun formattedTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val millis = ms % 1000
        return String.format("%02d:%02d.%03d", minutes, seconds, millis)
    }

    val startTimeString: String get() = formattedTime(startMs)
    val endTimeString: String get() = formattedTime(endMs)
}

data class VideoInfo(
    val uriString: String,
    val name: String,
    val durationMs: Long,
    val width: Int = 1080,
    val height: Int = 1920,
    val sizeBytes: Long = 0
) : Serializable
