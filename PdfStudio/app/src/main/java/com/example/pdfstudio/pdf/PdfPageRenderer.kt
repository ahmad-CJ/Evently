package com.example.pdfstudio.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.Closeable

/**
 * Bootstrap render engine based on the platform [PdfRenderer] (zero dependencies).
 * Phase 1b replaces/extends it with a PDFium engine (text layer, editing, tiled zoom).
 * Throws [SecurityException] for password-protected files.
 */
class PdfPageRenderer(context: Context, uri: Uri) : Closeable {

    private val pfd: ParcelFileDescriptor =
        context.contentResolver.openFileDescriptor(uri, "r") ?: error("Cannot open $uri")
    private val renderer: PdfRenderer
    private val lock = Any()
    @Volatile private var closed = false

    private val cache = object : LruCache<Int, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 6).toInt().coerceAtLeast(8 * 1024 * 1024)
    ) {
        override fun sizeOf(key: Int, value: Bitmap) = value.byteCount
    }

    init {
        renderer = try {
            PdfRenderer(pfd)
        } catch (t: Throwable) {
            pfd.close()
            throw t
        }
    }

    val pageCount: Int = renderer.pageCount

    /** Renders page [index] at [widthPx] wide. Returns null if the renderer was closed. */
    suspend fun render(index: Int, widthPx: Int): Bitmap? = withContext(Dispatchers.Default) {
        cache.get(index)?.takeIf { it.width == widthPx }?.let { return@withContext it }
        synchronized(lock) {
            if (closed) return@withContext null
            val page = renderer.openPage(index)
            try {
                val scale = widthPx.toFloat() / page.width
                val height = (page.height * scale).toInt().coerceIn(1, 8000)
                val bmp = Bitmap.createBitmap(widthPx, height, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                cache.put(index, bmp)
                bmp
            } finally {
                page.close()
            }
        }
    }

    override fun close() {
        synchronized(lock) {
            if (closed) return
            closed = true
            runCatching { renderer.close() }
            runCatching { pfd.close() }
            cache.evictAll()
        }
    }
}
