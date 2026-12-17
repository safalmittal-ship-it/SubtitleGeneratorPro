package com.safal.subtitlegenerator.engine

import com.safal.subtitlegenerator.model.SubtitleSegment

object SrtGenerator {

    /**
     * Converts milliseconds to SRT timestamp: HH:MM:SS,mmm
     */
    fun msToSrtTime(ms: Long): String {
        val totalMillis = ms.coerceAtLeast(0)
        val millis = totalMillis % 1000
        val totalSecs = totalMillis / 1000
        val secs = totalSecs % 60
        val totalMins = totalSecs / 60
        val mins = totalMins % 60
        val hours = totalMins / 60
        return String.format("%02d:%02d:%02d,%03d", hours, mins, secs, millis)
    }

    /**
     * Generates a standard SubRip (.srt) subtitle file content
     */
    fun generateSrt(segments: List<SubtitleSegment>): String {
        val sb = StringBuilder()
        for ((index, segment) in segments.withIndex()) {
            sb.appendLine((index + 1).toString())
            sb.appendLine("${msToSrtTime(segment.startMs)} --> ${msToSrtTime(segment.endMs)}")
            sb.appendLine(segment.text.trim())
            sb.appendLine()
        }
        return sb.toString().trimEnd()
    }
}
