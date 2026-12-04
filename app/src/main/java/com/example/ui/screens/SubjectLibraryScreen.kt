package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SubjectEntity
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectLibraryScreen(
    subjects: List<SubjectEntity>,
    onSelectSubject: (String) -> Unit,
    onNavigateToLabs: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "JUT Sem 1 Syllabus & Library", fontWeight = FontWeight.Bold) }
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        VerificationBadgeRow("ORIGINAL BOOK CONTENT", "VERIFIED", 7, "1-4")
                        Text("Official JUT NEP-2024 Scheme (21 Credits • 700 Marks)", fontWeight = FontWeight.Bold)
                        Text(
                            text = "• 4 Theory Courses: 70M SEE (3 Hr) + 30M CIE = 400 Marks (Pass SEE 21/70, Total 40/100)\n• 6 Lab/Workshop Courses: 300 Marks (BSC102P, BSC103P, BSC104P, CSE101P, CSE103P, ECE101P)\n• 1 Audit Course: AUC101P (Yoga/Sports/NSS/NCC)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            items(
                items = subjects,
                key = { it.subjectCode },
                contentType = { "subject_card" }
            ) { subject ->
                val accent = subjectColor(subject.subjectCode)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSubject(subject.subjectCode) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${subject.subjectCode} • ${subject.totalUnits} Units • ${subject.credits} Credits",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(subject.subjectName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(subject.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open ${subject.subjectCode}", tint = accent)
                    }
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigateToLabs() }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("All 6 Practical & Workshop Manuals (300 Marks)", fontWeight = FontWeight.Bold)
                            Text("BSC102P, BSC103P, ECE101P, BSC104P, CSE101P, CSE103P", style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open Labs")
                    }
                }
            }
        }
    }
}
