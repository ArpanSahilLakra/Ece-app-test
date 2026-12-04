package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.PracticalEntity
import com.example.data.VivaEntity
import com.example.ui.components.EngineeringDiagramDispatcher
import com.example.ui.components.VerificationBadgeRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabsScreen(
    labs: List<PracticalEntity>,
    vivas: List<VivaEntity>,
    onBack: () -> Unit,
    onSelectLab: (PracticalEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = All 6 Labs, 1 = Viva Bank, 2 = Circuit Tools
    var selectedCourse by remember { mutableStateOf("ALL") }

    val filteredLabs = remember(labs, selectedCourse) {
        if (selectedCourse == "ALL") labs else labs.filter { it.labCourseCode == selectedCourse }
    }
    val revealedVivaIds = remember { mutableStateMapOf<String, Boolean>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Practicals, Viva & Circuit Tools", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("6 Lab Courses") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Viva (${vivas.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Lab Simulators") })
            }

            when (selectedTab) {
                0 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ALL", "ECE101P", "BSC102P", "BSC103P", "BSC104P", "CSE101P", "CSE103P").forEach { code ->
                            FilterChip(
                                selected = selectedCourse == code,
                                onClick = { selectedCourse = code },
                                label = { Text(code) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        item(key = "lab_banner") {
                            val labCtx = LocalContext.current
                            val labReq = remember(labCtx) {
                                ImageRequest.Builder(labCtx)
                                    .data(R.drawable.img_lab_banner_1796370009256)
                                    .size(960, 360)
                                    .crossfade(false)
                                    .build()
                            }
                            AsyncImage(
                                model = labReq,
                                contentDescription = "ECE Laboratory Workbench",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(120.dp).clip(MaterialTheme.shapes.medium)
                            )
                        }

                        items(filteredLabs, key = { it.labId }) { lab ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onSelectLab(lab) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${lab.labCourseCode} • Exp ${lab.experimentNumber} (PDF p.${lab.sourcePdfPage})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(lab.experimentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(lab.aim, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(vivas, key = { it.vivaId }) { v ->
                            val revealed = revealedVivaIds[v.vivaId] == true
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { revealedVivaIds[v.vivaId] = !revealed }
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    VerificationBadgeRow(v.contentLabel, v.verificationStatus, v.sourcePdfPage, v.sourceBookPage)
                                    Text("${v.subjectCode} • ${v.topicTag}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text("Q: ${v.question}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (revealed) {
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), shape = MaterialTheme.shapes.small) {
                                            Text("A: ${v.answer}", modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
                                        }
                                    } else {
                                        Text("Tap to reveal Viva Answer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item { EngineeringDiagramDispatcher("RESISTOR_CALC") }
                        item { EngineeringDiagramDispatcher("DIODE_RECTIFIER") }
                        item { EngineeringDiagramDispatcher("BJT_CE_CURVE") }
                    }
                }
            }
        }
    }
}
