package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AnswerEntity
import com.example.data.PrepAnalyticsEngine
import com.example.data.QuestionEntity
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.subjectColor
import com.example.viewmodel.EceViewModel
import com.example.viewmodel.GurujiTeachingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    viewModel: EceViewModel,
    questions: List<QuestionEntity>,
    answers: List<AnswerEntity>,
    onBack: () -> Unit,
    onAskGuruji: (String, GurujiTeachingMode) -> Unit
) {
    var selectedSubject by remember { mutableStateOf("ALL") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var expandAllWritten by remember { mutableStateOf(false) }
    val selectedOptions = remember { mutableStateMapOf<String, String>() }
    val expandedWrittenIds = remember { mutableStateMapOf<String, Boolean>() }
    val scratchpadOpenIds = remember { mutableStateMapOf<String, Boolean>() }
    val draftWrittenAnswers = remember { mutableStateMapOf<String, String>() }

    val weakTopicOnly by viewModel.practiceWeakTopicFilter.collectAsStateWithLifecycle()
    val prepInsights by viewModel.prepInsights.collectAsStateWithLifecycle()
    val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()

    val weakTopicsSet = remember(prepInsights, mistakes) {
        (prepInsights.topWeakTopics.map { it.topic.lowercase() } +
            mistakes.filter { !it.resolved }.map { it.topic.lowercase() }).toSet()
    }
    val mistakeQuestionIds = remember(mistakes) {
        mistakes.filter { !it.resolved }.mapTo(HashSet()) { it.questionId }
    }
    val answersByQId = remember(answers) {
        answers.associateBy { it.questionId }
    }

    val filtered = remember(questions, selectedSubject, selectedFilter, weakTopicOnly, weakTopicsSet, mistakeQuestionIds) {
        questions.filter { q ->
            val subOk = selectedSubject == "ALL" || q.subjectCode == selectedSubject
            val isWritten = q.optionA == null
            val typeOk = when (selectedFilter) {
                "ALL" -> true
                "LONG" -> isWritten
                "MCQ" -> !isWritten
                "2025" -> q.year == "2025"
                "2024" -> q.year == "2024"
                "2023" -> q.year == "2023"
                "MODEL" -> q.questionType == "MODEL" || q.questionType == "LONG"
                "NUMERICAL" -> PrepAnalyticsEngine.isNumericalQuestion(q)
                else -> true
            }
            val weakOk = if (!weakTopicOnly) true else {
                q.questionId in mistakeQuestionIds ||
                    weakTopicsSet.any { wt -> q.topic.lowercase().contains(wt) } ||
                    PrepAnalyticsEngine.isNumericalQuestion(q)
            }
            subOk && typeOk && weakOk
        }
    }

    val longCount = remember(filtered) { filtered.count { it.optionA == null } }
    val mcqCount = filtered.size - longCount

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "PYQ & Practice Centre", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Subject Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "BSC101", "BSC102", "BSC103", "ECE101").forEach { code ->
                    FilterChip(
                        selected = selectedSubject == code,
                        onClick = { selectedSubject = code },
                        label = { Text(code) },
                        modifier = Modifier.testTag("filter_subject_$code")
                    )
                }
            }

            // Format (Long Written vs MCQ), Year & Prep Drill Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "LONG",
                    onClick = { selectedFilter = if (selectedFilter == "LONG") "ALL" else "LONG" },
                    label = { Text("Long / Written (7M-14M)") },
                    leadingIcon = {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("filter_chip_long_written")
                )
                FilterChip(
                    selected = selectedFilter == "MCQ",
                    onClick = { selectedFilter = if (selectedFilter == "MCQ") "ALL" else "MCQ" },
                    label = { Text("MCQ (2M)") },
                    modifier = Modifier.testTag("filter_chip_mcq")
                )
                FilterChip(
                    selected = weakTopicOnly,
                    onClick = { viewModel.setPracticeWeakTopicFilter(!weakTopicOnly) },
                    label = { Text("Weak & Numerical Drill") }
                )
                listOf(
                    "ALL" to "All",
                    "NUMERICAL" to "Numericals",
                    "2025" to "2025 NEP",
                    "2024" to "2024 NEP",
                    "2023" to "2023 Partial",
                    "MODEL" to "Model & Long"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                item(key = "practice_summary_banner") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${filtered.size} Questions • $longCount Long Written • $mcqCount MCQ",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (longCount > 0) {
                                    TextButton(
                                        onClick = { expandAllWritten = !expandAllWritten },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("toggle_all_written_answers")
                                    ) {
                                        Text(
                                            text = if (expandAllWritten) "Collapse All" else "Show All Written",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "• 2026: Exam Pending / Not Yet Held (Do not invent)\n• 2025 & 2024: Verified NEP-2024 MCQs & Full Written 7M/14M Answers\n• Master Book + Syllabus Long Answers cover BSC101, BSC102, BSC103 & ECE101",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                items(filtered, key = { it.questionId }, contentType = { "question_card" }) { q ->
                    val chosen = selectedOptions[q.questionId]
                    val detailedAns = answersByQId[q.questionId]
                    val accent = subjectColor(q.subjectCode)
                    val opts = listOfNotNull(q.optionA, q.optionB, q.optionC, q.optionD)
                    val isWritten = opts.isEmpty()
                    val isWrittenExpanded = expandedWrittenIds[q.questionId] ?: expandAllWritten
                    val isScratchpadOpen = scratchpadOpenIds[q.questionId] ?: false
                    val draftText = draftWrittenAnswers[q.questionId].orEmpty()

                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("practice_q_${q.questionId}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VerificationBadgeRow(
                                contentLabel = q.contentLabel,
                                verificationStatus = q.verificationStatus,
                                pdfPage = q.sourcePdfPage,
                                bookPage = q.sourceBookPage,
                                discrepancyNote = q.discrepancyNote
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${q.subjectCode} • Unit ${q.unitNumber} • ${q.marks}M ${q.year?.let { "• $it" } ?: ""}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isWritten) {
                                        Surface(
                                            color = accent.copy(alpha = 0.14f),
                                            shape = MaterialTheme.shapes.extraSmall
                                        ) {
                                            Text(
                                                text = "WRITTEN",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { viewModel.toggleQuestionFavorite(q.questionId, !q.isFavorite) }) {
                                    Icon(
                                        imageVector = if (q.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Save Question",
                                        tint = accent
                                    )
                                }
                            }

                            Text(q.questionText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                            if (!isWritten) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    opts.forEachIndexed { idx, optText ->
                                        val isPicked = chosen == optText
                                        val isCorrectOpt = optText == q.correctAnswer
                                        val bgColor = when {
                                            chosen == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            isPicked && isCorrectOpt -> VerifiedGreen.copy(alpha = 0.2f)
                                            isPicked && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                                            isCorrectOpt -> VerifiedGreen.copy(alpha = 0.14f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        }
                                        Surface(
                                            color = bgColor,
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                selectedOptions[q.questionId] = optText
                                                if (optText != q.correctAnswer) {
                                                    viewModel.recordWrongQuestion(q)
                                                }
                                            }
                                        ) {
                                            Text(
                                                text = "${'A' + idx}) $optText",
                                                modifier = Modifier.padding(10.dp),
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }

                                if (chosen != null) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Verified Answer: ${q.correctAnswer}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                            if (detailedAns != null) {
                                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                                Text("Step-by-Step Guide:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                                Text(detailedAns.stepByStepSolution, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Long Written-Form Question UI
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = { expandedWrittenIds[q.questionId] = !isWrittenExpanded },
                                        modifier = Modifier.weight(1f).testTag("toggle_written_answer_${q.questionId}")
                                    ) {
                                        Icon(
                                            imageVector = if (isWrittenExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isWrittenExpanded) "Hide Written Answer" else "Read ${q.marks}M Written Answer",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { scratchpadOpenIds[q.questionId] = !isScratchpadOpen },
                                        modifier = Modifier.testTag("toggle_draft_${q.questionId}")
                                    ) {
                                        Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isScratchpadOpen) "Hide Draft" else "Draft", style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                if (isScratchpadOpen) {
                                    OutlinedTextField(
                                        value = draftText,
                                        onValueChange = { draftWrittenAnswers[q.questionId] = it },
                                        label = { Text("Practice writing your ${q.marks}-mark exam answer") },
                                        placeholder = { Text("Write definition, formula, steps & conclusion here...") },
                                        minLines = 3,
                                        maxLines = 8,
                                        modifier = Modifier.fillMaxWidth().testTag("written_draft_input_${q.questionId}")
                                    )
                                }

                                if (isWrittenExpanded) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth().testTag("written_answer_box_${q.questionId}")
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "Key Answer Summary",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = q.correctAnswer,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                            Text(
                                                text = "Full Written Exam Answer (${q.marks} Marks)",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = detailedAns?.stepByStepSolution ?: q.explanation,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            val finalAnsText = detailedAns?.finalAnswer?.takeIf { it.isNotBlank() }
                                            if (finalAnsText != null) {
                                                Text(
                                                    text = "Final Conclusion: $finalAnsText",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VerifiedGreen
                                                )
                                            }
                                            val markingTipText = detailedAns?.markingSchemeTip?.takeIf { it.isNotBlank() }
                                            if (markingTipText != null) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                                    shape = MaterialTheme.shapes.extraSmall,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "Examiner Marking Tip: $markingTipText",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            TextButton(
                                onClick = {
                                    if (isWritten) {
                                        onAskGuruji(
                                            "Write a complete ${q.marks}-mark JUT diploma exam written answer (with definition, formula/diagram labels, full steps, and conclusion) for: ${q.questionText}",
                                            GurujiTeachingMode.EXAM_7_MARK
                                        )
                                    } else {
                                        onAskGuruji(
                                            "Explain this JUT question step-by-step: ${q.questionText}",
                                            GurujiTeachingMode.NUMERICAL_SOLVER
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("ask_guruji_written_${q.questionId}")
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isWritten) "Guruji ${q.marks}M Written Answer" else "Explain with Guruji")
                            }
                        }
                    }
                }
            }
        }
    }
}
