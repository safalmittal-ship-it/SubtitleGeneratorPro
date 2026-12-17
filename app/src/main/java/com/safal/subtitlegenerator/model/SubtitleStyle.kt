package com.safal.subtitlegenerator.model

import androidx.compose.ui.graphics.Color

enum class AnimationStyle {
    HORMOZI_POP,
    NEON_GLOW,
    MINIMAL_HIGHLIGHT,
    STATIC_CLEAN
}

data class SubtitleStyle(
    val id: String,
    val name: String,
    val description: String,
    val primaryColor: Color,
    val activeWordColor: Color,
    val outlineColor: Color,
    val outlineWidth: Float,
    val fontSizeSp: Int,
    val wordsPerLine: Int,
    val animation: AnimationStyle,
    val fontName: String = "sans-serif-black"
) {
    companion object {
        val HormoziViral = SubtitleStyle(
            id = "hormozi",
            name = "Hormozi Viral",
            description = "Bold white with active word popping in high-energy yellow",
            primaryColor = Color(0xFFFFFFFF),
            activeWordColor = Color(0xFFFFE600), // Hormozi Yellow
            outlineColor = Color(0xFF000000),
            outlineWidth = 5f,
            fontSizeSp = 28,
            wordsPerLine = 4,
            animation = AnimationStyle.HORMOZI_POP,
            fontName = "Arial Black"
        )

        val NeonCyan = SubtitleStyle(
            id = "neon_cyan",
            name = "Neon Cyan",
            description = "High-contrast cyan highlight optimized for TikTok & Reels",
            primaryColor = Color(0xFFFFFFFF),
            activeWordColor = Color(0xFF00F0FF), // Electric Cyan
            outlineColor = Color(0xFF000000),
            outlineWidth = 4f,
            fontSizeSp = 26,
            wordsPerLine = 4,
            animation = AnimationStyle.NEON_GLOW,
            fontName = "sans-serif-black"
        )

        val FlameOrange = SubtitleStyle(
            id = "flame_orange",
            name = "Flame Orange",
            description = "Urgent high-impact orange/red punchy active word",
            primaryColor = Color(0xFFFFFFFF),
            activeWordColor = Color(0xFFFF5722), // Vibrant Orange
            outlineColor = Color(0xFF000000),
            outlineWidth = 5f,
            fontSizeSp = 28,
            wordsPerLine = 3,
            animation = AnimationStyle.HORMOZI_POP,
            fontName = "sans-serif-black"
        )

        val CleanWhite = SubtitleStyle(
            id = "clean_white",
            name = "Clean Minimal",
            description = "Muted white text with subtle shadow for podcasts and talking heads",
            primaryColor = Color(0xFFEDEDED),
            activeWordColor = Color(0xFFFFFFFF),
            outlineColor = Color(0x99000000),
            outlineWidth = 2f,
            fontSizeSp = 24,
            wordsPerLine = 5,
            animation = AnimationStyle.STATIC_CLEAN,
            fontName = "sans-serif-medium"
        )

        val presets = listOf(HormoziViral, NeonCyan, FlameOrange, CleanWhite)
    }
}
