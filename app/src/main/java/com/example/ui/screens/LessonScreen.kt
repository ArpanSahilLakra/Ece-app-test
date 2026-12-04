package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LessonEntity
import com.example.ui.components.EngineeringDiagramDispatcher
import com.example.ui.components.FormulaCodeBlock
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    lessons: List<LessonEntity>,
    onBack: () -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    onAskGuruji: (String) -> Unit,
    onTeachItBack: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Interactive Lessons", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = lessons,
                key = { it.lessonId },
                contentType = { "lesson_card" }
            ) { lesson ->
                val accent = subjectColor(lesson.subjectCode)
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VerificationBadgeRow(
                            contentLabel = lesson.contentLabel,
                            verificationStatus = lesson.verificationStatus,
                            pdfPage = lesson.sourcePdfPage,
                            bookPage = lesson.sourceBookPage,
                            discrepancyNote = lesson.discrepancyNote
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onToggleBookmark(lesson.lessonId, !lesson.isBookmarked) },
                                modifier = Modifier.testTag("bookmark_lesson_${lesson.lessonId}")
                            ) {
                                Icon(
                                    imageVector = if (lesson.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Bookmark Lesson",
                                    tint = accent
                                )
                            }
                        }

                        // Card 1: AI Hinglish Explanation
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("AI-GENERATED EXPLANATION • Guruji Hinglish Intuition", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = lesson.hinglishExplanation, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        // Card 2: Daily-Life Analogy
                        Text("Daily-Life Analogy", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(text = lesson.dailyLifeExample, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        // Card 3: Original Book Definition
                        Text("Official Definition & Rules (Master Book)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(text = lesson.formalDefinition, style = MaterialTheme.typography.bodyMedium)

                        // Card 4: Key Formula
                        Text("Key Formulas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        FormulaCodeBlock(formula = lesson.formula, accentColor = accent)

                        // Card 5: Interactive Canvas Diagram (when present)
                        if (lesson.diagramKey.isNotBlank()) {
                            EngineeringDiagramDispatcher(diagramKey = lesson.diagramKey)
                        }

                        // Card 6: Solved Example
                        Text("Solved Book Example", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = lesson.workedExample, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                        }

                        // Card 7: Exam Tip
                        Text("JUT Exam Tip", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                        Text(text = lesson.examTip, style = MaterialTheme.typography.bodySmall)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onAskGuruji("Explain '${lesson.title}' (from PDF p.${lesson.sourcePdfPage}) simply with an extra example.") },
                                modifier = Modifier.weight(1f).testTag("ask_guruji_lesson_btn")
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Explain Again")
                            }
                            Button(
                                onClick = { onTeachItBack(lesson.title) },
                                modifier = Modifier.weight(1f).testTag("teach_it_back_btn")
                            ) {
                                Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Teach Back")
                            }
                        }
                    }
                }
            }
        }
    }
}
