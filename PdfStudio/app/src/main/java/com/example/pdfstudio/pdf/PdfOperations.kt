package com.example.pdfstudio.pdf

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.pdmodel.PDDocument
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

/** Structural PDF operations (PDFBox-Android, Apache-2.0). All functions BLOCK: call from Dispatchers.IO. */
object PdfOperations {

    fun pageCount(context: Context, uri: Uri): Int {
        val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: error("Cannot open $uri")
        pfd.use {
            val r = PdfRenderer(it)
            return try { r.pageCount } finally { r.close() }
        }
    }

    fun merge(context: Context, inputs: List<Uri>, output: File) {
        require(inputs.size >= 2)
        val streams = mutableListOf<InputStream>()
        try {
            inputs.forEach { uri ->
                streams += context.contentResolver.openInputStream(uri) ?: error("Cannot open $uri")
            }
            FileOutputStream(output).use { out ->
                val merger = PDFMergerUtility()
                streams.forEach { merger.addSource(it) }
                merger.destinationStream = out
                merger.mergeDocuments(MemoryUsageSetting.setupMixed(50L * 1024 * 1024))
            }
        } finally {
            streams.forEach { runCatching { it.close() } }
        }
    }

    /** Keeps only [keep] (0-based) pages, in original order. */
    fun keepPages(context: Context, input: Uri, output: File, keep: Set<Int>) {
        withDocument(context, input) { doc ->
            for (i in doc.numberOfPages - 1 downTo 0) if (i !in keep) doc.removePage(i)
            doc.save(output)
        }
    }

    fun rotatePages(context: Context, input: Uri, output: File, pages: Set<Int>, degrees: Int) {
        withDocument(context, input) { doc ->
            pages.forEach { i ->
                val page = doc.getPage(i)
                page.rotation = (((page.rotation + degrees) % 360) + 360) % 360
            }
            doc.save(output)
        }
    }

    private inline fun withDocument(context: Context, uri: Uri, block: (PDDocument) -> Unit) {
        val stream = context.contentResolver.openInputStream(uri) ?: error("Cannot open $uri")
        stream.use { s -> PDDocument.load(s).use { block(it) } }
    }
}
