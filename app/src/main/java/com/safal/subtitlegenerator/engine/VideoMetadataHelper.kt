package com.safal.subtitlegenerator.engine

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.safal.subtitlegenerator.model.VideoInfo

object VideoMetadataHelper {

    fun extractVideoInfo(context: Context, uri: Uri): VideoInfo {
        var name = "video.mp4"
        var sizeBytes = 0L

        // Query content resolver for display name and size
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex != -1) name = cursor.getString(nameIndex) ?: "video.mp4"
                if (sizeIndex != -1) sizeBytes = cursor.getLong(sizeIndex)
            }
        }

        var durationMs = 0L
        var width = 1080
        var height = 1920

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durationMs = durationStr?.toLongOrNull() ?: 0L

            val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            val rotationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)

            val parsedWidth = widthStr?.toIntOrNull() ?: 1080
            val parsedHeight = heightStr?.toIntOrNull() ?: 1920
            val rotation = rotationStr?.toIntOrNull() ?: 0

            if (rotation == 90 || rotation == 270) {
                width = parsedHeight
                height = parsedWidth
            } else {
                width = parsedWidth
                height = parsedHeight
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                // Ignore
            }
        }

        return VideoInfo(
            uriString = uri.toString(),
            name = name,
            durationMs = durationMs,
            width = width,
            height = height,
            sizeBytes = sizeBytes
        )
    }
}
