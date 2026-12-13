/*
 * Presentation helpers for download items.
 */

package com.tachibana.downloader.ui.compose

import android.content.Context
import android.text.format.Formatter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.ui.graphics.vector.ImageVector
import com.tachibana.downloader.R
import com.tachibana.downloader.core.model.data.StatusCode
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces
import java.text.DateFormat
import java.util.Date

data class SpeedText(val number: String, val unit: String)

fun InfoAndPieces.downloadedBytes(): Long =
    pieces.sumOf { piece -> info.getDownloadedBytes(piece) }

fun InfoAndPieces.currentSpeed(): Long =
    pieces.sumOf { piece -> piece.speed }

fun InfoAndPieces.progressOrNull(): Float? {
    val total = info.totalBytes
    if (total <= 0) return null
    return (downloadedBytes().toFloat() / total.toFloat()).coerceIn(0f, 1f)
}

val InfoAndPieces.isRunning: Boolean
    get() = info.statusCode == StatusCode.STATUS_RUNNING ||
        info.statusCode == StatusCode.STATUS_FETCH_METADATA

val InfoAndPieces.isActive: Boolean
    get() = isRunning ||
        info.statusCode == StatusCode.STATUS_WAITING_FOR_NETWORK ||
        info.statusCode == StatusCode.STATUS_WAITING_TO_RETRY

val InfoAndPieces.isQueued: Boolean
    get() = info.statusCode == StatusCode.STATUS_PENDING ||
        info.statusCode == StatusCode.STATUS_PAUSED ||
        info.statusCode == StatusCode.STATUS_STOPPED

val InfoAndPieces.isFinished: Boolean
    get() = StatusCode.isStatusSuccess(info.statusCode)

val InfoAndPieces.isFailed: Boolean
    get() = StatusCode.isStatusError(info.statusCode)

val InfoAndPieces.isPausedOrStopped: Boolean
    get() = info.statusCode == StatusCode.STATUS_PAUSED ||
        info.statusCode == StatusCode.STATUS_STOPPED

fun formatBytes(context: Context, bytes: Long): String =
    if (bytes < 0) context.getString(R.string.not_available)
    else Formatter.formatFileSize(context, bytes)

fun speedText(bytesPerSecond: Long): SpeedText {
    if (bytesPerSecond <= 0L) return SpeedText("0", "B/s")
    val units = arrayOf("B/s", "KB/s", "MB/s", "GB/s", "TB/s")
    var value = bytesPerSecond.toDouble()
    var index = 0
    while (value >= 1024.0 && index < units.lastIndex) {
        value /= 1024.0
        index++
    }
    val number = when {
        value >= 100 -> String.format("%.0f", value)
        value >= 10 -> String.format("%.1f", value)
        else -> String.format("%.2f", value)
    }
    return SpeedText(number, units[index])
}

fun formatDate(millis: Long): String =
    if (millis <= 0) "" else DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(millis))

fun statusLabel(context: Context, item: InfoAndPieces): String {
    val info = item.info
    return when (info.statusCode) {
        StatusCode.STATUS_RUNNING -> context.getString(R.string.downloading)
        StatusCode.STATUS_FETCH_METADATA -> context.getString(R.string.downloading_metadata)
        StatusCode.STATUS_PAUSED -> context.getString(R.string.pause)
        StatusCode.STATUS_STOPPED -> context.getString(R.string.stopped)
        StatusCode.STATUS_PENDING -> context.getString(R.string.pending)
        StatusCode.STATUS_WAITING_FOR_NETWORK -> context.getString(R.string.waiting_for_network)
        StatusCode.STATUS_WAITING_TO_RETRY -> context.getString(R.string.waiting_for_retry)
        else -> when {
            StatusCode.isStatusSuccess(info.statusCode) -> context.getString(R.string.fragment_title_completed)
            StatusCode.isStatusError(info.statusCode) ->
                info.statusMsg?.takeIf { it.isNotBlank() }
                    ?: context.getString(R.string.error)
            else -> context.getString(R.string.pending)
        }
    }
}

fun fileIcon(item: InfoAndPieces): ImageVector {
    val mime = item.info.mimeType?.lowercase().orEmpty()
    val name = item.info.fileName.lowercase()
    return when {
        mime.startsWith("video/") || name.endsWith(".mp4") || name.endsWith(".mkv") ||
            name.endsWith(".webm") || name.endsWith(".avi") -> Icons.Rounded.Movie
        mime.startsWith("audio/") || name.endsWith(".mp3") || name.endsWith(".flac") ||
            name.endsWith(".ogg") || name.endsWith(".m4a") -> Icons.Rounded.MusicNote
        mime.startsWith("image/") -> Icons.Rounded.Image
        mime.contains("zip") || mime.contains("rar") || mime.contains("tar") ||
            mime.contains("gzip") || mime.contains("7z") -> Icons.Rounded.FolderZip
        mime.contains("android.package") || name.endsWith(".apk") -> Icons.Rounded.Android
        mime.startsWith("text/") || mime.contains("pdf") || mime.contains("word") ||
            mime.contains("document") -> Icons.Rounded.Description
        else -> Icons.Rounded.InsertDriveFile
    }
}
