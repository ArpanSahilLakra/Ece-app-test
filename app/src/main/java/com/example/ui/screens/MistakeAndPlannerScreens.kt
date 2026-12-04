package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MistakeEntryEntity
import com.example.data.StudyPlanEntity
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MistakeBookScreen(
    mistakes: List<MistakeEntryEntity>,
    onReviewMistake: (questionId: String, wasCorrect: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val activeMistakes = remember(mistakes) { mistakes.filter { !it.resolved } }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mistake Book & Spaced Repetition", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (activeMistakes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text("No active mistakes in your SRS queue!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Any wrong answers in Practice or Exam Simulator automatically appear here on a 1 / 3 / 7 / 14 / 30 day schedule.", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activeMistakes, key = { it.questionId }) { m ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "${m.subjectCode} • ${m.topic}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = subjectColor(m.subjectCode),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Interval: ${m.reviewIntervalDays}d • Wrong x${m.wrongCount}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(m.questionText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Surface(color = VerifiedGreen.copy(alpha = 0.14f), shape = MaterialTheme.shapes.small) {
                                Text(
                                    text = "Verified Answer: ${m.correctAnswer}",
                                    modifier = Modifier.padding(8.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VerifiedGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { onReviewMistake(m.questionId, false) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Still Tricky (1d)")
                                }
                                Button(
                                    onClick = { onReviewMistake(m.questionId, true) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Got It!")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerScreen(
    activePlanType: String,
    allPlans: List<StudyPlanEntity>,
    onSelectPlanType: (String) -> Unit,
    onToggleTaskDone: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val visiblePlans = remember(allPlans, activePlanType) {
        allPlans.filter { it.planType == activePlanType }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Planner (PDF p.47 / Book p.41)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("30_DAY" to "30-Day Master", "15_DAY" to "15-Day Sprint", "7_DAY" to "7-Day Final").forEach { (key, label) ->
                    FilterChip(
                        selected = activePlanType == key,
                        onClick = { onSelectPlanType(key) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("plan_chip_$key")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(visiblePlans, key = { it.planId }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = item.isCompleted,
                                onCheckedChange = { onToggleTaskDone(item.planId, it) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(item.tasksText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
