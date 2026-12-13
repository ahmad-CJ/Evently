package com.example.pdfstudio.ui.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pdfstudio.R
import com.example.pdfstudio.ads.AdBanner

private data class ToolInfo(val tool: Tool, val icon: ImageVector, val title: Int, val desc: Int)

private val toolList = listOf(
    ToolInfo(Tool.MERGE, Icons.Default.Add, R.string.tool_merge, R.string.tool_merge_desc),
    ToolInfo(Tool.EXTRACT, Icons.Default.Done, R.string.tool_extract, R.string.tool_extract_desc),
    ToolInfo(Tool.DELETE, Icons.Default.Delete, R.string.tool_delete, R.string.tool_delete_desc),
    ToolInfo(Tool.ROTATE, Icons.Default.Refresh, R.string.tool_rotate, R.string.tool_rotate_desc),
)

private val PDF_MIME = arrayOf("application/pdf")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(onBack: () -> Unit, vm: ToolsViewModel = viewModel()) {
    val snackbar = remember { SnackbarHostState() }
    var tool by remember { mutableStateOf<Tool?>(null) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pagesText by remember { mutableStateOf("") }
    var degrees by remember { mutableIntStateOf(90) }

    val pickMany = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) vm.run(Tool.MERGE, uris, "", 0)
    }
    val pickOne = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        pickedUri = uri
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { dest ->
        vm.saveTo(dest)
    }

    LaunchedEffect(vm.readyOutput) {
        if (vm.readyOutput != null) save.launch("PdfStudio_${System.currentTimeMillis()}.pdf")
    }
    LaunchedEffect(vm.message) {
        vm.message?.let { snackbar.showSnackbar(it); vm.clearMessage() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tools)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { Box(Modifier.navigationBarsPadding()) { AdBanner() } }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(toolList.size) { i ->
                    val info = toolList[i]
                    ElevatedCard(
                        onClick = {
                            if (vm.busy) return@ElevatedCard
                            pagesText = ""
                            pickedUri = null
                            tool = info.tool
                            if (info.tool == Tool.MERGE) pickMany.launch(PDF_MIME) else pickOne.launch(PDF_MIME)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(info.icon, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.padding(start = 16.dp)) {
                                Text(stringResource(info.title), style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(info.desc), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    val current = tool
    val uri = pickedUri
    if (current != null && current != Tool.MERGE && uri != null) {
        AlertDialog(
            onDismissRequest = { pickedUri = null },
            title = { Text(stringResource(toolList.first { it.tool == current }.title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = pagesText,
                        onValueChange = { pagesText = it },
                        label = {
                            Text(
                                stringResource(
                                    if (current == Tool.ROTATE) R.string.pages_label_optional else R.string.pages_label
                                )
                            )
                        },
                        singleLine = true
                    )
                    if (current == Tool.ROTATE) {
                        Text(stringResource(R.string.rotation_label), style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(90, 180, 270).forEach { d ->
                                FilterChip(
                                    selected = degrees == d,
                                    onClick = { degrees = d },
                                    label = { Text("$d°") }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pickedUri = null
                    vm.run(current, listOf(uri), pagesText, degrees)
                }) { Text(stringResource(R.string.start)) }
            },
            dismissButton = {
                TextButton(onClick = { pickedUri = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
