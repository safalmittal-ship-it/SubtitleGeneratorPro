package com.safal.subtitlegenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.safal.subtitlegenerator.ui.screens.SubtitleEditorScreen
import com.safal.subtitlegenerator.ui.screens.VideoPickerScreen
import com.safal.subtitlegenerator.ui.theme.SubtitleGeneratorProTheme
import com.safal.subtitlegenerator.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SubtitleGeneratorProTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val exportNotification by viewModel.exportNotification.collectAsState()

                LaunchedEffect(exportNotification) {
                    exportNotification?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearNotification()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    AppContent(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AppContent(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val videoInfo by viewModel.videoInfo.collectAsState()
    val isTranscribing by viewModel.isTranscribing.collectAsState()
    val progress by viewModel.transcriptionProgress.collectAsState()
    val status by viewModel.transcriptionStatus.collectAsState()
    val subtitles by viewModel.subtitles.collectAsState()
    val selectedStyle by viewModel.selectedStyle.collectAsState()

    val currentVideo = videoInfo
    if (currentVideo == null) {
        VideoPickerScreen(
            onVideoSelected = { uri ->
                viewModel.onVideoSelected(uri)
            },
            modifier = modifier
        )
    } else {
        SubtitleEditorScreen(
            videoInfo = currentVideo,
            segments = subtitles,
            selectedStyle = selectedStyle,
            isTranscribing = isTranscribing,
            progress = progress,
            status = status,
            onBack = {
                // Return to video picker
                viewModel.resetVideo()
            },
            onStyleSelected = { style ->
                viewModel.selectStyle(style)
            },
            onSegmentUpdated = { id, text ->
                viewModel.updateSegmentText(id, text)
            },
            onPositionUpdate = { pos ->
                viewModel.updatePlaybackPosition(pos)
            },
            onExportSrt = {
                viewModel.exportSrt()
            },
            onExportAss = {
                viewModel.exportAss()
            },
            modifier = modifier
        )
    }
}
