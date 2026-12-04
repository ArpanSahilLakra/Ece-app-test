package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ExamAttemptEntity
import com.example.data.MistakeEntryEntity
import com.example.data.SubjectEntity
import com.example.firebase.GoogleSignInButton
import com.example.ui.theme.subjectColor
import com.example.viewmodel.CloudSyncState
import com.example.viewmodel.EceViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    viewModel: EceViewModel,
    subjects: List<SubjectEntity>,
    attempts: List<ExamAttemptEntity>,
    mistakes: List<MistakeEntryEntity>,
    isSignedIn: Boolean,
    onNavigateToWeakDrill: () -> Unit = {}
) {
    val syncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val prepInsights by viewModel.prepInsights.collectAsStateWithLifecycle()
    var authError by remember { mutableStateOf<String?>(null) }

    val totalUnits = remember(subjects) { subjects.sumOf { it.totalUnits }.coerceAtLeast(1) }
    val completedUnits = remember(subjects) { subjects.sumOf { it.completedUnits } }
    val masteryPct = ((completedUnits.toFloat() / totalUnits) * 100).toInt()
    val insightBySubject = remember(prepInsights.subjectInsights) {
        prepInsights.subjectInsights.associateBy { it.subjectCode }
    }
    val recentAttempts = remember(attempts) { attempts.take(5) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Prep Engine & Cloud Sync", fontWeight = FontWeight.Bold) }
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
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Overall Syllabus Mastery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { completedUnits.toFloat() / totalUnits }, modifier = Modifier.fillMaxWidth())
                        Text(text = "$masteryPct% Completed • $completedUnits of $totalUnits Units Finished", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Readiness Index: ${prepInsights.overallReadinessPct}% • Due SRS Mistakes: ${prepInsights.dueMistakesTotal} • Numericals Ready: ${prepInsights.unresolvedNumericals.size}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // Personal Exam Preparation Engine Card
            item {
                Card(modifier = Modifier.fillMaxWidth().testTag("prep_engine_card")) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Personal Exam Prep Analytics", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (prepInsights.topWeakTopics.isNotEmpty()) {
                            Text("Ranked Weak Topics:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            prepInsights.topWeakTopics.take(4).forEachIndexed { idx, wt ->
                                Text(
                                    text = "${idx + 1}. ${wt.subjectCode} • ${wt.topic} (${wt.sourceReason})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        } else {
                            Text("No weak-topic flags yet. Complete chapters or take a 70M SEE mock paper to build targeted drills.", style = MaterialTheme.typography.bodySmall)
                        }
                        if (prepInsights.dailyActionTargets.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text("Today's Syllabus Targets:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            prepInsights.dailyActionTargets.forEach { target ->
                                Text("• $target", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(
                            onClick = onNavigateToWeakDrill,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("launch_weak_drill_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Launch Weak-Topic & Numerical Drill")
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Optional Cloud Progress Backup", fontWeight = FontWeight.Bold)
                        if (!isSignedIn) {
                            Text(
                                text = "Sign in with Google anytime to back up completed units, Mistake Book SRS intervals, and Exam History across devices.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            GoogleSignInButton(
                                onAuthSuccess = {
                                    authError = null
                                    viewModel.syncWithCloudNow()
                                },
                                onAuthError = { authError = it }
                            )
                            authError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            val userEmail = Firebase.auth.currentUser?.email ?: "Signed-in Student"
                            Text("Signed in as $userEmail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Button(
                                onClick = { viewModel.syncWithCloudNow() },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Sync Progress to Cloud Now")
                            }
                            when (val s = syncState) {
                                is CloudSyncState.Syncing -> Text("Syncing with Firestore...", style = MaterialTheme.typography.labelSmall)
                                is CloudSyncState.Synced -> Text("Synced ${s.count} records cleanly!", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                is CloudSyncState.Error -> Text(s.message, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                else -> Unit
                            }
                        }
                    }
                }
            }

            item {
                Text(text = "Subject Mastery & Accuracy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(
                items = subjects,
                key = { it.subjectCode },
                contentType = { "subject_progress" }
            ) { sub ->
                val accent = subjectColor(sub.subjectCode)
                val insight = insightBySubject[sub.subjectCode]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "${sub.subjectCode} • ${sub.subjectName}", fontWeight = FontWeight.Bold)
                            Text(text = "${sub.completedUnits}/${sub.totalUnits}", color = accent, fontWeight = FontWeight.Bold)
                        }
                        val progress = if (sub.totalUnits > 0) sub.completedUnits.toFloat() / sub.totalUnits else 0f
                        LinearProgressIndicator(progress = { progress }, color = accent, modifier = Modifier.fillMaxWidth())
                        val accLabel = insight?.examAccuracyPct?.let { "Exam Acc: $it%" } ?: "No exam taken yet"
                        Text(
                            text = "Readiness: ${insight?.readinessScorePct ?: 0}% • $accLabel • Mistakes: ${insight?.unresolvedMistakesCount ?: 0}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (attempts.isNotEmpty()) {
                item {
                    Text(text = "Recent Exam Simulator Attempts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(
                    items = recentAttempts,
                    key = { it.attemptId },
                    contentType = { "exam_attempt" }
                ) { att ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${att.examTitle}: ${att.obtainedMarks} / ${att.totalMarks}", fontWeight = FontWeight.Bold)
                            Text("Weak topics: ${att.weakTopics}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
