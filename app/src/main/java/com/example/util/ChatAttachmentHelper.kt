package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.data.model.CommunityMessage
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale

data class PendingAttachment(
    val type: String, // "IMAGE", "PDF", "FILE"
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val base64Data: String
)

/**
 * Zero-permission attachment helper using Android Photo Picker & Storage Access Framework (SAF).
 * Compresses images for fast real-time sharing and caps raw file payloads safely within Firestore limits.
 */
object ChatAttachmentHelper {

    private const val MAX_RAW_FILE_BYTES = 480 * 1024 // 480 KB raw -> ~640 KB Base64 (< 1 MB doc limit)
    private const val MAX_IMAGE_EDGE_PX = 760

    fun readImageAttachment(context: Context, uri: Uri): Result<PendingAttachment> = runCatching {
        val resolver = context.contentResolver
        val displayName = resolveDisplayName(context, uri).ifBlank { "foto_${System.currentTimeMillis()}.jpg" }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: error("Gagal membaca file gambar.")

        val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var sampleSize = 1
        while (maxDim / (sampleSize * 2) >= MAX_IMAGE_EDGE_PX) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
            ?: error("Format gambar tidak didukung.")

        val scaled = scaleBitmapIfNeeded(decoded, MAX_IMAGE_EDGE_PX)
        if (scaled !== decoded) decoded.recycle()

        var quality = 74
        var compressed: ByteArray
        do {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            compressed = out.toByteArray()
            quality -= 12
        } while (compressed.size > 260 * 1024 && quality >= 30)
        scaled.recycle()

        if (compressed.size > MAX_RAW_FILE_BYTES) {
            error("Ukuran gambar terlalu besar untuk dibagikan.")
        }

        val base64 = Base64.encodeToString(compressed, Base64.NO_WRAP)
        PendingAttachment(
            type = "IMAGE",
            name = displayName.take(120),
            mimeType = "image/jpeg",
            sizeBytes = compressed.size.toLong(),
            base64Data = base64
        )
    }

    fun readDocumentAttachment(context: Context, uri: Uri): Result<PendingAttachment> = runCatching {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri)?.lowercase(Locale.ROOT) ?: "application/octet-stream"
        if (mime.startsWith("image/")) {
            return readImageAttachment(context, uri)
        }
        val displayName = resolveDisplayName(context, uri).ifBlank { "dokumen_${System.currentTimeMillis()}" }
        val bytes = resolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            var total = 0
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                total += read
                if (total > MAX_RAW_FILE_BYTES) {
                    error("Ukuran file maksimal 480 KB agar bisa langsung dibagikan di chat.")
                }
                out.write(buf, 0, read)
            }
            out.toByteArray()
        } ?: error("Gagal membaca file yang dipilih.")

        if (bytes.isEmpty()) error("File kosong tidak dapat dikirim.")

        val type = if (mime == "application/pdf" || displayName.lowercase(Locale.ROOT).endsWith(".pdf")) {
            "PDF"
        } else {
            "FILE"
        }
        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        PendingAttachment(
            type = type,
            name = displayName.take(120),
            mimeType = mime.take(90),
            sizeBytes = bytes.size.toLong(),
            base64Data = base64
        )
    }

    fun decodeBitmap(base64Data: String): Bitmap? {
        if (base64Data.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    fun formatSize(bytes: Long): String = when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${(bytes / 1024.0).toInt().coerceAtLeast(1)} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }

    fun openOrShareAttachment(context: Context, message: CommunityMessage): Result<Unit> = runCatching {
        require(message.attachmentData.isNotBlank()) { "Lampiran tidak tersedia." }
        val bytes = Base64.decode(message.attachmentData, Base64.DEFAULT)
        val dir = File(context.cacheDir, "shared_files").apply { mkdirs() }
        val safeName = message.attachmentName
            .replace(Regex("[^a-zA-Z0-9._\\- ]"), "_")
            .trim()
            .ifBlank {
                when (message.attachmentType) {
                    "IMAGE" -> "shared_image.jpg"
                    "PDF" -> "shared_document.pdf"
                    else -> "shared_file.bin"
                }
            }
        val outFile = File(dir, "${message.id.take(12).ifBlank { "file" }}_$safeName")
        outFile.writeBytes(bytes)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val mime = message.attachmentMime.ifBlank {
            when (message.attachmentType) {
                "IMAGE" -> "image/jpeg"
                "PDF" -> "application/pdf"
                else -> "*/*"
            }
        }

        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, safeName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            context.startActivity(viewIntent)
        } catch (_: Exception) {
            val chooser = Intent.createChooser(shareIntent, "Buka atau Simpan $safeName").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull().orEmpty()
    }

    private fun scaleBitmapIfNeeded(src: Bitmap, maxEdge: Int): Bitmap {
        val w = src.width
        val h = src.height
        val longest = maxOf(w, h)
        if (longest <= maxEdge) return src
        val ratio = maxEdge.toFloat() / longest.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }
}
