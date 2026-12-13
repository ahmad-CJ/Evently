package com.example.pdfstudio.ui.viewer

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pdfstudio.R
import com.example.pdfstudio.data.RecentFilesRepository
import com.example.pdfstudio.pdf.PdfPageRenderer
import com.example.pdfstudio.util.displayName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val InvertFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(uri: Uri, onBack: () -> Unit) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val title = remember(uri) { context.displayName(uri) }
    var night by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val loaded by produceState<Result<PdfPageRenderer>?>(null, uri) {
        value = withContext(Dispatchers.IO) { runCatching { PdfPageRenderer(appContext, uri) } }
    }
    DisposableEffect(loaded) { onDispose { loaded?.getOrNull()?.close() } }
    LaunchedEffect(loaded) {
        if (loaded?.isSuccess == true) RecentFilesRepository(appContext).add(uri, title)
    }

    val listState = rememberLazyListState()
    val currentPage by remember { derivedStateOf { listState.firstVisibleItemIndex + 1 } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(title, maxLines = 1, style = MaterialTheme.typography.titleMedium)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, stringResource(R.string.more))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.night_mode)) },
                            trailingIcon = { Checkbox(checked = night, onCheckedChange = null) },
                            onClick = { night = !night; menuOpen = false }
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            val result = loaded
            when {
                result == null -> CircularProgressIndicator()
                result.isFailure -> {
                    val message = if (result.exceptionOrNull() is SecurityException)
                        R.string.error_password else R.string.error_open
                    Text(stringResource(message), modifier = Modifier.padding(32.dp))
                }
                else -> {
                    val renderer = result.getOrThrow()
                    PdfPages(renderer, listState, night)
                    Surface(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                        shape = MaterialTheme.shapes.large,
                        tonalElevation = 6.dp
                    ) {
                        Text(
                            stringResource(R.string.page_of, currentPage, renderer.pageCount),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfPages(
    renderer: PdfPageRenderer,
    listState: androidx.compose.foundation.lazy.LazyListState,
    night: Boolean
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var viewWidth by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(if (night) Color(0xFF121212) else Color(0xFFE0E0E0))
            .clipToBounds()
            .onSizeChanged { viewWidth = it.width.toFloat() }
            // Two-finger pinch/pan only, so one-finger scrolling still reaches the list.
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.size >= 2) {
                            scale = (scale * event.calculateZoom()).coerceIn(1f, 5f)
                            val minX = -(viewWidth * (scale - 1f))
                            offsetX = (offsetX + event.calculatePan().x).coerceIn(minX, 0f)
                            event.changes.forEach { it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        // Render at 1.5x screen width so mild zoom stays sharp (PDFium tiling comes later).
        val widthPx = (constraints.maxWidth * 1.5f).toInt().coerceIn(600, 2200)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                },
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(renderer.pageCount, key = { it }) { index ->
                PdfPageItem(renderer, index, widthPx, night)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PdfPageItem(renderer: PdfPageRenderer, index: Int, widthPx: Int, night: Boolean) {
    val bitmap by produceState<ImageBitmap?>(null, renderer, index, widthPx) {
        value = runCatching { renderer.render(index, widthPx)?.asImageBitmap() }.getOrNull()
    }
    val aspect = bitmap?.let { it.width.toFloat() / it.height } ?: 0.707f
    Box(
        Modifier.fillMaxWidth().aspectRatio(aspect).background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp == null) CircularProgressIndicator()
        else Image(
            bitmap = bmp,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            colorFilter = if (night) InvertFilter else null
        )
    }
}
