package com.safal.subtitlegenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safal.subtitlegenerator.model.SubtitleSegment
import com.safal.subtitlegenerator.model.SubtitleStyle
import com.safal.subtitlegenerator.model.VideoInfo
import com.safal.subtitlegenerator.ui.theme.DarkCard
import com.safal.subtitlegenerator.ui.theme.DarkSurface
import com.safal.subtitlegenerator.ui.theme.HormoziYellow

@Composable
fun SubtitleEditorScreen(
    videoInfo: VideoInfo,
    segments: List<SubtitleSegment>,
    selectedStyle: SubtitleStyle,
    isTranscribing: Boolean,
    progress: Float,
    status: String,
    onBack: () -> Unit,
    onStyleSelected: (SubtitleStyle) -> Unit,
    onSegmentUpdated: (Int, String) -> Unit,
    onPositionUpdate: (Long) -> Unit,
    onExportSrt: () -> Unit,
    onExportAss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingSegmentId by remember { mutableStateOf<Int?>(null) }
    var editingText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D11))
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = videoInfo.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = "${segments.size} segments • ${videoInfo.durationMs / 1000}s",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        if (isTranscribing) {
            // Transcription Loading State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(64.dp),
                        color = HormoziYellow,
                        strokeWidth = 6.dp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Transcribing with Local AI",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = status,
                        fontSize = 14.sp,
                        color = Color.LightGray
                    )
                }
            }
        } else {
            // Video Player Preview (40% height)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(horizontal = 16.dp)
            ) {
                LivePreviewPlayer(
                    videoUriString = videoInfo.uriString,
                    segments = segments,
                    style = selectedStyle,
                    onPositionUpdate = onPositionUpdate,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Style Preset Selector Chips
            Text(
                text = "Caption Styles",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SubtitleStyle.presets) { preset ->
                    val isSelected = preset.id == selectedStyle.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) HormoziYellow else DarkCard)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) HormoziYellow else Color(0xFF333344),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onStyleSelected(preset) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = preset.name,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Editable Subtitle Segment List
            Text(
                text = "Word-by-Word Timeline",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(segments) { segment ->
                    val isEditing = editingSegmentId == segment.id
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${segment.startTimeString} → ${segment.endTimeString}",
                                    fontSize = 11.sp,
                                    color = HormoziYellow,
                                    fontWeight = FontWeight.Bold
                                )

                                Icon(
                                    imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = Color.LightGray,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable {
                                            if (isEditing) {
                                                onSegmentUpdated(segment.id, editingText)
                                                editingSegmentId = null
                                            } else {
                                                editingSegmentId = segment.id
                                                editingText = segment.text
                                            }
                                        }
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            if (isEditing) {
                                OutlinedTextField(
                                    value = editingText,
                                    onValueChange = { editingText = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                            } else {
                                Text(
                                    text = segment.text,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Export Actions Bottom Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF15151D))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onExportAss,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HormoziYellow,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export .ASS (Karaoke)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = onExportSrt,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export .SRT", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
