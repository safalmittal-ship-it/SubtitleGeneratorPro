package com.safal.subtitlegenerator.engine

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.safal.subtitlegenerator.model.SubtitleSegment
import com.safal.subtitlegenerator.model.SubtitleStyle
import java.io.File
import java.io.FileOutputStream

object SubtitleExporter {

    fun exportSrt(
        context: Context,
        segments: List<SubtitleSegment>,
        baseFileName: String
    ): Uri? {
        val srtContent = SrtGenerator.generateSrt(segments)
        val cleanName = baseFileName.substringBeforeLast(".") + "_subtitles.srt"
        return saveTextFile(context, cleanName, "text/plain", srtContent)
    }

    fun exportAss(
        context: Context,
        segments: List<SubtitleSegment>,
        style: SubtitleStyle,
        baseFileName: String,
        width: Int = 1080,
        height: Int = 1920
    ): Uri? {
        val assContent = AssGenerator.generateAss(segments, style, width, height)
        val cleanName = baseFileName.substringBeforeLast(".") + "_karaoke.ass"
        return saveTextFile(context, cleanName, "text/plain", assContent)
    }

    private fun saveTextFile(
        context: Context,
        fileName: String,
        mimeType: String,
        content: String
    ): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SubtitleGeneratorPro")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(content.toByteArray(Charsets.UTF_8))
                    }
                }
                uri
            } else {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SubtitleGeneratorPro")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { it.write(content.toByteArray(Charsets.UTF_8)) }
                Uri.fromFile(file)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to internal cache and FileProvider
            val cacheFile = File(context.cacheDir, fileName)
            cacheFile.writeText(content)
            Uri.fromFile(cacheFile)
        }
    }

    fun shareSubtitleFile(context: Context, fileUri: Uri, title: String = "Share Subtitle File") {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
