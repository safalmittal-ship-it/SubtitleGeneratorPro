package com.safal.subtitlegenerator.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safal.subtitlegenerator.model.SubtitleSegment
import com.safal.subtitlegenerator.model.SubtitleStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KaraokeOverlay(
    segments: List<SubtitleSegment>,
    currentPositionMs: Long,
    style: SubtitleStyle,
    modifier: Modifier = Modifier
) {
    // Find the currently active segment
    val currentSegment = segments.firstOrNull {
        currentPositionMs in it.startMs..it.endMs
    } ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .background(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            for (word in currentSegment.words) {
                val isActive = currentPositionMs in word.startMs..word.endMs
                val scale by animateFloatAsState(
                    targetValue = if (isActive) 1.18f else 1.0f,
                    animationSpec = tween(durationMillis = 80),
                    label = "wordScale"
                )

                val wordColor = if (isActive) style.activeWordColor else style.primaryColor
                val wordWeight = if (isActive) FontWeight.Black else FontWeight.Bold

                Text(
                    text = word.word,
                    modifier = Modifier
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                        .scale(scale),
                    color = wordColor,
                    fontSize = style.fontSizeSp.sp,
                    fontWeight = wordWeight,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        shadow = Shadow(
                            color = style.outlineColor,
                            blurRadius = 8f
                        )
                    )
                )
            }
        }
    }
}
