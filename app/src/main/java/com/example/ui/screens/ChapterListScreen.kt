package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChapterEntity
import com.example.data.UnitEntity
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterListScreen(
    subjectCode: String,
    units: List<UnitEntity>,
    chapters: List<ChapterEntity>,
    onBack: () -> Unit,
    onSelectChapter: (String) -> Unit,
    onToggleChapterDone: (String, Boolean) -> Unit
) {
    val accent = subjectColor(subjectCode)
    val unitByNumber = remember(units) { units.associateBy { it.unitNumber } }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "$subjectCode Units & Chapters", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(
                items = chapters,
                key = { it.chapterId },
                contentType = { "chapter_card" }
            ) { chapter ->
                val officialUnit = unitByNumber[chapter.unitNumber]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChapter(chapter.chapterId) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        VerificationBadgeRow(
                            contentLabel = chapter.contentLabel,
                            verificationStatus = chapter.verificationStatus,
                            pdfPage = chapter.sourcePdfPage,
                            bookPage = chapter.sourceBookPage
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Unit ${chapter.unitNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                                Text(chapter.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = officialUnit?.officialSyllabusTopics ?: chapter.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Checkbox(
                                checked = chapter.isCompleted,
                                onCheckedChange = { onToggleChapterDone(chapter.chapterId, it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
