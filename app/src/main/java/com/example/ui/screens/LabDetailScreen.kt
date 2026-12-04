package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PracticalEntity
import com.example.ui.components.VerificationBadgeRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabDetailScreen(
    lab: PracticalEntity,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "${lab.labCourseCode} Exp ${lab.experimentNumber}", fontWeight = FontWeight.Bold) },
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
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        VerificationBadgeRow(lab.contentLabel, lab.verificationStatus, lab.sourcePdfPage, lab.sourceBookPage)
                        Text(lab.experimentName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Course: ${lab.labCourseName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)

                        HorizontalDivider()
                        Text("Aim", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(lab.aim)

                        Text("Apparatus Required", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(lab.apparatus)

                        Text("Theory", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(lab.theory)

                        Text("Procedure", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(lab.procedure)

                        Text("Precautions", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        Text(lab.precautions)

                        Text("Viva Questions & Answers", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Text(lab.vivaQuestions)
                    }
                }
            }
        }
    }
}
