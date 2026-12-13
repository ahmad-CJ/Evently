package com.example.pdfstudio.ui.tools

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdfstudio.R
import com.example.pdfstudio.pdf.PageRange
import com.example.pdfstudio.pdf.PdfOperations
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class Tool { MERGE, EXTRACT, DELETE, ROTATE }

class ToolsViewModel(private val app: Application) : AndroidViewModel(app) {

    var busy by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null); private set
    /** Result waiting to be saved by the user through the system file picker. */
    var readyOutput by mutableStateOf<File?>(null); private set

    fun clearMessage() { message = null }

    fun run(tool: Tool, uris: List<Uri>, pagesText: String, degrees: Int) {
        if (busy) return
        viewModelScope.launch {
            busy = true
            val out = File(app.cacheDir, "result_${System.nanoTime()}.pdf")
            try {
                withContext(Dispatchers.IO) { execute(tool, uris, pagesText, degrees, out) }
                readyOutput = out
            } catch (e: CancellationException) {
                out.delete(); throw e
            } catch (e: Exception) {
                out.delete()
                message = friendly(e)
            } finally {
                busy = false
            }
        }
    }

    private fun execute(tool: Tool, uris: List<Uri>, pagesText: String, degrees: Int, out: File) {
        if (tool == Tool.MERGE) {
            if (uris.size < 2) throw IllegalArgumentException(app.getString(R.string.error_need_two))
            PdfOperations.merge(app, uris, out)
            return
        }
        val src = uris.first()
        val count = PdfOperations.pageCount(app, src)
        val all = (0 until count).toSet()
        val selected = if (tool == Tool.ROTATE && pagesText.isBlank()) all
        else PageRange.parse(pagesText, count)
        when (tool) {
            Tool.EXTRACT -> PdfOperations.keepPages(app, src, out, selected)
            Tool.DELETE -> {
                if (selected.size >= count) throw IllegalArgumentException(app.getString(R.string.error_delete_all))
                PdfOperations.keepPages(app, src, out, all - selected)
            }
            Tool.ROTATE -> PdfOperations.rotatePages(app, src, out, selected, degrees)
            Tool.MERGE -> Unit
        }
    }

    /** Called with the destination chosen by the user, or null if they cancelled. */
    fun saveTo(dest: Uri?) {
        val file = readyOutput ?: return
        viewModelScope.launch {
            try {
                if (dest != null) {
                    withContext(Dispatchers.IO) {
                        app.contentResolver.openOutputStream(dest)?.use { o -> file.inputStream().use { it.copyTo(o) } }
                            ?: error("Cannot write")
                    }
                    message = app.getString(R.string.saved)
                }
            } catch (e: Exception) {
                message = friendly(e)
            } finally {
                file.delete()
                readyOutput = null
            }
        }
    }

    private fun friendly(e: Exception): String = when (e) {
        is PageRange.PageRangeException -> when (e.kind) {
            PageRange.Kind.EMPTY -> app.getString(R.string.error_pages_empty)
            PageRange.Kind.INVALID -> app.getString(R.string.error_pages_invalid, e.text)
            PageRange.Kind.OUT_OF_RANGE -> app.getString(R.string.error_pages_out_of_range, e.a, e.b)
        }
        is SecurityException -> app.getString(R.string.error_password)
        else -> e.localizedMessage ?: app.getString(R.string.error_generic)
    }
}
