package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SourcePageEntity
import com.example.data.VerificationStatus
import com.example.ui.theme.TypoRed
import com.example.ui.theme.TypoRedBg
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookLibraryScreen(
    sourcePages: List<SourcePageEntity>,
    onAskGurujiAboutPage: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var filterMode by remember { mutableStateOf("ALL") }
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var activePdfPageIndex by remember { mutableIntStateOf(0) } // 0-indexed for PdfRenderer
    var totalRendererPages by remember { mutableIntStateOf(0) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pdfError by remember { mutableStateOf<String?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedPdfUri = uri
            activePdfPageIndex = 0
            pdfError = null
        }
    }

    LaunchedEffect(selectedPdfUri, activePdfPageIndex) {
        val uri = selectedPdfUri ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            var pfd: ParcelFileDescriptor? = null
            var renderer: PdfRenderer? = null
            try {
                pfd = context.contentResolver.openFileDescriptor(uri, "r")
                if (pfd != null) {
                    renderer = PdfRenderer(pfd)
                    totalRendererPages = renderer.pageCount
                    val safeIdx = activePdfPageIndex.coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
                    val page = renderer.openPage(safeIdx)
                    val targetW = (page.width * 2).coerceIn(1, 1080)
                    val scale = targetW.toFloat() / page.width.coerceAtLeast(1)
                    val targetH = (page.height * scale).toInt().coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    renderedBitmap = bmp
                }
            } catch (e: Exception) {
                pdfError = e.localizedMessage ?: "Unable to open selected PDF."
            } finally {
                renderer?.close()
                pfd?.close()
            }
        }
    }

    val contentPageCount = remember(sourcePages) {
        sourcePages.count { it.extractionStatus != VerificationStatus.BLANK_PAGE }
    }
    val blankPageCount = remember(sourcePages) {
        sourcePages.count { it.extractionStatus == VerificationStatus.BLANK_PAGE }
    }

    val filteredPages = remember(sourcePages, filterMode) {
        when (filterMode) {
            "CONTENT" -> sourcePages.filter { it.extractionStatus != VerificationStatus.BLANK_PAGE }
            "BLANK" -> sourcePages.filter { it.extractionStatus == VerificationStatus.BLANK_PAGE }
            "FLAGS" -> sourcePages.filter {
                it.extractionStatus == VerificationStatus.TYPO_FLAGGED ||
                    it.extractionStatus == VerificationStatus.PARTIAL_SOURCE ||
                    it.discrepancyNote.isNotBlank()
            }
            else -> sourcePages
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "49-Page Master Book Library", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.testTag("open_local_pdf_btn")
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Open Local PDF")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (selectedPdfUri != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Local PDF Viewer • Page ${activePdfPageIndex + 1} / $totalRendererPages",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            TextButton(onClick = { selectedPdfUri = null; renderedBitmap = null }) {
                                Text("Close PDF")
                            }
                        }
                        if (pdfError != null) {
                            Text(pdfError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        renderedBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "PDF Page ${activePdfPageIndex + 1}",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { if (activePdfPageIndex > 0) activePdfPageIndex -= 1 },
                                enabled = activePdfPageIndex > 0
                            ) {
                                Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                                Text("Prev")
                            }
                            OutlinedButton(
                                onClick = { if (activePdfPageIndex + 1 < totalRendererPages) activePdfPageIndex += 1 },
                                enabled = activePdfPageIndex + 1 < totalRendererPages
                            ) {
                                Text("Next")
                                Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("JUT ECE Sem 1 Master Book (2026-27)", fontWeight = FontWeight.Bold)
                            Text("All 49 PDF pages verified & indexed ($contentPageCount content + $blankPageCount blank).", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) }) {
                            Text("Open PDF")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filterMode == "ALL", onClick = { filterMode = "ALL" }, label = { Text("All (${sourcePages.size})") })
                FilterChip(selected = filterMode == "CONTENT", onClick = { filterMode = "CONTENT" }, label = { Text("Content ($contentPageCount)") })
                FilterChip(selected = filterMode == "BLANK", onClick = { filterMode = "BLANK" }, label = { Text("Blank ($blankPageCount)") })
                FilterChip(selected = filterMode == "FLAGS", onClick = { filterMode = "FLAGS" }, label = { Text("Flags/Notes") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(filteredPages, key = { it.pdfPage }) { page ->
                    val isBlank = page.extractionStatus == VerificationStatus.BLANK_PAGE
                    val isFlagged = page.extractionStatus == VerificationStatus.TYPO_FLAGGED || page.discrepancyNote.isNotBlank()
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (selectedPdfUri != null) {
                                activePdfPageIndex = (page.pdfPage - 1).coerceAtLeast(0)
                            } else if (!isBlank) {
                                onAskGurujiAboutPage(page.pdfPage, "Summarize and explain PDF Page ${page.pdfPage} (Book p.${page.bookPageLabel}): ${page.topicSummary}")
                            }
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBlank) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PDF p.${page.pdfPage}  •  Book p.${page.bookPageLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = if (isFlagged) TypoRedBg else VerifiedGreenBg,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = page.extractionStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFlagged) TypoRed else VerifiedGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text("${page.chapterLabel} • ${page.subjectCode} (${page.unitLabel})", style = MaterialTheme.typography.labelMedium)
                            Text(page.topicSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (page.discrepancyNote.isNotBlank()) {
                                Text("Note: ${page.discrepancyNote}", style = MaterialTheme.typography.labelSmall, color = TypoRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
