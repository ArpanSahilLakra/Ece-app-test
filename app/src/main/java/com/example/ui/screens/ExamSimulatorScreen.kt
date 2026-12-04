package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.theme.VerifiedGreen
import com.example.viewmodel.EceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamSimulatorScreen(
    viewModel: EceViewModel,
    allQuestions: List<QuestionEntity>,
    onBack: () -> Unit
) {
    val session by viewModel.examSessionState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "JUT 70M SEE Exam Simulator", fontWeight = FontWeight.Bold)
                        ExamTimerSubtitle(
                            viewModel = viewModel,
                            examStarted = session.examStarted,
                            examSubmitted = session.examSubmitted,
                            selectedOptionalCount = session.selectedOptionalNumbers.size
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (!session.examStarted || session.paper == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Official JUT 70-Mark SEE Pattern (PDF p.8)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "• Duration: 3 Hours (180 Minutes)\n• Full Marks: 70 (Pass: 21/70; Combined with 30M CIE >= 40/100)\n• Q1 Compulsory: 7 MCQs × 2M = 14 Marks (Auto-graded)\n• Q2–Q6 Descriptive: 5 questions, (a) 7M + (b) 7M each\n• Q7 Short Notes: Any 4 of 5 sub-notes × 3.5M = 14 Marks\n• Rule: Q1 + Answer ANY 4 of Q2–Q7 (4 × 14 = 56 Marks)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text("Select Subject Paper:", fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("ALL", "BSC101", "BSC102", "BSC103", "ECE101").forEach { code ->
                                FilterChip(
                                    selected = session.selectedSubject == code,
                                    onClick = { viewModel.selectExamSubject(code) },
                                    label = { Text(code) }
                                )
                            }
                        }
                        Button(
                            onClick = { viewModel.startJutExam() },
                            enabled = allQuestions.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("start_exam_button")
                        ) {
                            Text("Start Official 70-Mark SEE Paper", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            val paper = session.paper!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Question Palette & Section Switcher (Q1 Compulsory + Q2..Q7)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val q1Count = remember(paper.compulsoryMcqs, session.mcqSelections) {
                        paper.compulsoryMcqs.count { session.mcqSelections.containsKey(it.questionId) }
                    }
                    FilterChip(
                        selected = session.activeSectionIndex == 0,
                        onClick = { viewModel.selectExamSection(0) },
                        label = { Text("Q1* ($q1Count/7)") }
                    )
                    paper.optionalBlocks.forEachIndexed { idx, block ->
                        val sectionIdx = idx + 1
                        val isChosen = block.questionNumber in session.selectedOptionalNumbers
                        FilterChip(
                            selected = session.activeSectionIndex == sectionIdx,
                            onClick = { viewModel.selectExamSection(sectionIdx) },
                            leadingIcon = if (isChosen) {
                                { Icon(Icons.Default.CheckCircle, contentDescription = "Attempted block", modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = {
                                Text(
                                    text = "Q${block.questionNumber}" + if (isChosen) " (14M)" else "",
                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }

                session.validationWarning?.let { warn ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = warn,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    session.gradeResult?.let { result ->
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (result.passed) VerifiedGreen.copy(alpha = 0.18f) else MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (result.passed)
                                            "PASSED SEE! Score: ${result.totalObtainedMarks} / ${result.totalPossibleMarks}"
                                        else
                                            "NEEDS REVISION: ${result.totalObtainedMarks} / ${result.totalPossibleMarks} (Pass >= 21/70)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Q1 Compulsory: ${result.q1Marks}/14 (${result.q1CorrectCount}/7 MCQs) • Optional Q${result.selectedOptionalNumbers.sorted().joinToString(", Q")}: ${result.optionalMarks}/56",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Note: Final JUT grade combines 70M SEE + 30M CIE (minimum 40/100 overall). Weak questions synced to Mistake Book.",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Button(onClick = { viewModel.resetJutExam() }) {
                                        Text("Start Another Paper")
                                    }
                                }
                            }
                        }
                    }

                    if (session.activeSectionIndex == 0) {
                        item {
                            Text(
                                text = "Q1. Compulsory Objective Questions (7 × 2 = 14 Marks)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        itemsIndexed(
                            items = paper.compulsoryMcqs,
                            key = { _, q -> q.questionId },
                            contentType = { _, _ -> "exam_mcq" }
                        ) { idx, q ->
                            val chosen = session.mcqSelections[q.questionId]
                            val flagged = "q1_${q.questionId}" in session.flaggedQuestions
                            val opts = listOfNotNull(q.optionA, q.optionB, q.optionC, q.optionD)
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    VerificationBadgeRow(q.contentLabel, q.verificationStatus, q.sourcePdfPage, q.sourceBookPage, q.discrepancyNote)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Q1(${idx + 1}) • ${q.subjectCode} • 2 Marks",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        IconButton(onClick = { viewModel.toggleExamMarkForReview("q1_${q.questionId}") }) {
                                            Icon(
                                                imageVector = if (flagged) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Mark Question for Review",
                                                tint = if (flagged) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(q.questionText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    opts.forEach { opt ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clickable(enabled = !session.examSubmitted) {
                                                    viewModel.selectExamMcq(q.questionId, opt)
                                                }
                                        ) {
                                            RadioButton(
                                                selected = chosen == opt,
                                                onClick = { if (!session.examSubmitted) viewModel.selectExamMcq(q.questionId, opt) }
                                            )
                                            Text(opt, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                    if (session.examSubmitted) {
                                        val right = chosen == q.correctAnswer
                                        Text(
                                            text = if (right) "Correct (+2M): ${q.correctAnswer}" else "Wrong (0M) • Verified Answer: ${q.correctAnswer}",
                                            color = if (right) VerifiedGreen else MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    } else {
                        val block = paper.optionalBlocks[session.activeSectionIndex - 1]
                        val isBlockSelected = block.questionNumber in session.selectedOptionalNumbers
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isBlockSelected)
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(block.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (isBlockSelected)
                                                "Included in your 4 optional questions (56M pool)"
                                            else
                                                "Not included — tap switch to attempt (swap with another Q2–Q7)",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Switch(
                                        checked = isBlockSelected,
                                        enabled = !session.examSubmitted,
                                        onCheckedChange = { viewModel.toggleExamOptionalBlock(block.questionNumber) }
                                    )
                                }
                            }
                        }

                        if (!block.isShortNotes) {
                            listOfNotNull(block.partA, block.partB).forEach { part ->
                                item(key = part.partId) {
                                    val note = session.descriptiveNotes[part.partId].orEmpty()
                                    val score = session.descriptiveScores[part.partId] ?: DescriptiveSelfScore.UNATTEMPTED
                                    val revealed = part.partId in session.revealedRubrics || session.examSubmitted
                                    val flagged = part.partId in session.flaggedQuestions

                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            VerificationBadgeRow(
                                                part.question.contentLabel,
                                                part.question.verificationStatus,
                                                part.question.sourcePdfPage,
                                                part.question.sourceBookPage,
                                                part.question.discrepancyNote
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Q${block.questionNumber}${part.label} • ${part.question.subjectCode} • ${part.marks} Marks",
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                IconButton(onClick = { viewModel.toggleExamMarkForReview(part.partId) }) {
                                                    Icon(
                                                        imageVector = if (flagged) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                        contentDescription = "Mark for Review"
                                                    )
                                                }
                                            }
                                            Text(part.question.questionText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            OutlinedTextField(
                                                value = note,
                                                onValueChange = { viewModel.updateExamNote(part.partId, it) },
                                                enabled = !session.examSubmitted,
                                                label = { Text("Your Steps / Formula Working (Rough Sheet)") },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 2
                                            )
                                            TextButton(onClick = { viewModel.toggleExamRubricReveal(part.partId) }) {
                                                Text(if (revealed) "Hide Verified Marking Rubric" else "Check Rubric & Reveal Solution")
                                            }
                                            if (revealed) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                                    shape = MaterialTheme.shapes.small
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Text("Verified Master Book Solution:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                                        Text(part.rubricSteps, style = MaterialTheme.typography.bodySmall)
                                                    }
                                                }
                                            }
                                            Text("Self-Evaluation (against rubric):", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                DescriptiveSelfScore.entries.forEach { opt ->
                                                    FilterChip(
                                                        selected = score == opt,
                                                        enabled = !session.examSubmitted && isBlockSelected,
                                                        onClick = { viewModel.setDescriptiveSelfScore(part.partId, opt) },
                                                        label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = block.shortNotes,
                                key = { _, sn -> sn.noteId },
                                contentType = { _, _ -> "exam_short_note" }
                            ) { _, sn ->
                                val note = session.descriptiveNotes[sn.noteId].orEmpty()
                                val score = session.shortNoteScores[sn.noteId] ?: ShortNoteSelfScore.UNATTEMPTED
                                val revealed = sn.noteId in session.revealedRubrics || session.examSubmitted

                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        VerificationBadgeRow(sn.contentLabel, VerificationStatus.VERIFIED, sn.sourcePdfPage, sn.sourceBookPage)
                                        Text(
                                            text = "Q7(${sn.label}) • ${sn.subjectCode} • 3.5 Marks",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(sn.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        OutlinedTextField(
                                            value = note,
                                            onValueChange = { viewModel.updateExamNote(sn.noteId, it) },
                                            enabled = !session.examSubmitted,
                                            label = { Text("Short Note Key Points") },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 2
                                        )
                                        TextButton(onClick = { viewModel.toggleExamRubricReveal(sn.noteId) }) {
                                            Text(if (revealed) "Hide Verified Short Note" else "Reveal Verified Short Note")
                                        }
                                        if (revealed) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Text(sn.verifiedAnswer, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            ShortNoteSelfScore.entries.forEach { opt ->
                                                FilterChip(
                                                    selected = score == opt,
                                                    enabled = !session.examSubmitted && isBlockSelected,
                                                    onClick = { viewModel.setShortNoteSelfScore(sn.noteId, opt) },
                                                    label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!session.examSubmitted) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { viewModel.submitJutExam() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_exam_button")
                            ) {
                                Text("Submit & Grade 70-Mark Paper", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamTimerSubtitle(
    viewModel: EceViewModel,
    examStarted: Boolean,
    examSubmitted: Boolean,
    selectedOptionalCount: Int
) {
    val remainingSeconds by viewModel.examRemainingSeconds.collectAsStateWithLifecycle()

    LaunchedEffect(examStarted, examSubmitted) {
        if (!examStarted || examSubmitted) return@LaunchedEffect
        while (isActive && viewModel.examRemainingSeconds.value > 0) {
            delay(1000L)
            viewModel.tickExamTimerOneSecond()
        }
        if (isActive && viewModel.examRemainingSeconds.value <= 0) {
            viewModel.submitJutExam()
        }
    }

    if (examStarted && !examSubmitted) {
        val hrs = remainingSeconds / 3600
        val mins = (remainingSeconds % 3600) / 60
        val secs = remainingSeconds % 60
        val timeFormatted = "%02d:%02d:%02d".format(hrs, mins, secs)
        Text(
            text = "Time Left: $timeFormatted • Optional: $selectedOptionalCount/4",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
