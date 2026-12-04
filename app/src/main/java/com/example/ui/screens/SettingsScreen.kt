package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.GoogleSignInButton
import com.example.firebase.signOutGoogle
import com.example.ui.theme.VerifiedGreen
import com.example.viewmodel.CloudSyncState
import com.example.viewmodel.EceViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: EceViewModel,
    isSignedIn: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val audit by viewModel.auditSummary.collectAsStateWithLifecycle()
    val syncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    var authError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Settings & Verification Audit", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Institution & Academic Details", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("College: Xavier Institute of Polytechnic and Technology (XIPT), Namkum")
                        Text("University: Jharkhand University of Technology (JUT), Ranchi")
                        Text("Branch: Diploma ECE • Semester 1 (NEP-2024, 2026-27)")
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Teaching & Voice Preferences", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Hinglish", "English", "Hindi").forEach { lang ->
                                FilterChip(
                                    selected = profile.preferredLanguage == lang,
                                    onClick = {
                                        viewModel.updateOnboardingProfile(
                                            language = lang,
                                            knowledgeLevel = profile.knowledgeLevel,
                                            dailyHours = profile.dailyStudyHours,
                                            weakSubjects = profile.weakSubjects,
                                            studentName = profile.studentName
                                        )
                                    },
                                    label = { Text(lang) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Voice Teacher (Auto-Speak Replies)", fontWeight = FontWeight.SemiBold)
                                Text("Uses on-device Android TTS for Guruji replies", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = profile.voiceTeacherEnabled,
                                onCheckedChange = { viewModel.toggleVoiceTeacher(it) }
                            )
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Google Sign-In & Cloud Sync (Optional)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (!isSignedIn) {
                            Text(
                                "You are studying in Offline-First Mode. Sign in with Google to back up your progress to Cloud Firestore.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            GoogleSignInButton(
                                onAuthSuccess = {
                                    authError = null
                                    viewModel.syncWithCloudNow()
                                },
                                onAuthError = { authError = it }
                            )
                            authError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                        } else {
                            val email = Firebase.auth.currentUser?.email ?: "Signed In"
                            Text("Connected Account: $email", style = MaterialTheme.typography.bodySmall, color = VerifiedGreen, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.syncWithCloudNow() },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("sync_now_btn")
                                ) {
                                    Text("Sync Now")
                                }
                                OutlinedButton(
                                    onClick = { signOutGoogle(credentialManager, scope) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("sign_out_btn")
                                ) {
                                    Text("Sign Out")
                                }
                            }
                            if (syncState is CloudSyncState.Synced) {
                                Text("Synced ${(syncState as CloudSyncState.Synced).count} documents.", style = MaterialTheme.typography.labelSmall, color = VerifiedGreen)
                            } else if (syncState is CloudSyncState.Error) {
                                Text((syncState as CloudSyncState.Error).message, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            audit?.let { report ->
                item {
                    Card(modifier = Modifier.fillMaxWidth().testTag("extraction_audit_card")) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Master Book Extraction Completeness Report", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("• Total PDF Pages Indexed: ${report.totalPdfPages} / 49 (100%)", style = MaterialTheme.typography.bodySmall)
                            Text("• Content Pages: ${report.verifiedContentPages} | Blank Filler Pages: ${report.blankPagesCount}", style = MaterialTheme.typography.bodySmall)
                            Text("• Typo/Discrepancy Flags: ${report.typoFlaggedCount} (2025 Math Q1(i) solved x=2, y=9)", style = MaterialTheme.typography.bodySmall)
                            Text("• Subjects: ${report.subjectsCount} | Official Units: ${report.unitsCount} | Chapters: ${report.chaptersCount}", style = MaterialTheme.typography.bodySmall)
                            Text("• Lessons: ${report.lessonsCount} | Questions: ${report.questionsCount} | Step Answers: ${report.answersCount}", style = MaterialTheme.typography.bodySmall)
                            Text("• Formulas: ${report.formulasCount} | Labs: ${report.practicalsCount} | Viva Bank: ${report.vivasCount}", style = MaterialTheme.typography.bodySmall)
                            Text("• Diagrams: ${report.diagramsCount} | Study Plan Blocks: ${report.studyPlansCount}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
