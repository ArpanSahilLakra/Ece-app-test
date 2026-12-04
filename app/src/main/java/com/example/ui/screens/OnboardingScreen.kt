package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GurujiAvatar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onFinishOnboarding: (
        language: String,
        knowledgeLevel: String,
        dailyHours: Int,
        weakSubjects: String,
        studentName: String
    ) -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("Hinglish") }
    var selectedLevel by remember { mutableStateOf("Absolute Beginner") }
    var studyHours by remember { mutableIntStateOf(2) }
    var weakSubjects by remember { mutableStateOf(setOf("BSC101", "ECE101")) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GurujiAvatar(size = 84.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Welcome to ECE Saathi",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "XIPT Namkum • JUT Ranchi • Semester 1 (2026-27)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("Your Name (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                    )

                    Text(text = "Preferred Teaching Language", fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Hinglish", "English", "Hindi").forEach { lang ->
                            FilterChip(
                                selected = selectedLanguage == lang,
                                onClick = { selectedLanguage = lang },
                                label = { Text(lang) }
                            )
                        }
                    }

                    Text(text = "Current Knowledge Level", fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Absolute Beginner", "Basic", "Exam Ready").forEach { lvl ->
                            FilterChip(
                                selected = selectedLevel == lvl,
                                onClick = { selectedLevel = lvl },
                                label = { Text(lvl, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text(text = "Daily Study Goal", fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, 2, 4).forEach { hrs ->
                            FilterChip(
                                selected = studyHours == hrs,
                                onClick = { studyHours = hrs },
                                label = { Text("$hrs Hours") }
                            )
                        }
                    }

                    Text(text = "Weak Subjects (Extra Focus)", fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("BSC101", "BSC102", "BSC103", "ECE101").forEach { code ->
                            val isSelected = code in weakSubjects
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    weakSubjects = if (isSelected) weakSubjects - code else weakSubjects + code
                                },
                                label = { Text(code) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onFinishOnboarding(
                        selectedLanguage,
                        selectedLevel,
                        studyHours,
                        weakSubjects.joinToString(","),
                        studentName.ifBlank { "ECE Student" }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(52.dp)
                    .testTag("start_learning_button")
            ) {
                Text(text = "Start Learning with Guruji", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
