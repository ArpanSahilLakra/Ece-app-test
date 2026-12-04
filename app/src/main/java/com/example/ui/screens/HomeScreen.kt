package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.SearchHit
import com.example.data.SubjectEntity
import com.example.ui.components.GurujiAvatar
import com.example.ui.theme.subjectColor
import com.example.viewmodel.EceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: EceViewModel,
    subjects: List<SubjectEntity>,
    onNavigateToSubject: (String) -> Unit,
    onNavigateToAiGuruji: () -> Unit,
    onNavigateToPractice: () -> Unit,
    onNavigateToWeakDrill: () -> Unit = onNavigateToPractice,
    onNavigateToExam: () -> Unit,
    onNavigateToFormulas: () -> Unit,
    onNavigateToMistakeBook: () -> Unit,
    onNavigateToStudyPlanner: () -> Unit,
    onNavigateToBookLibrary: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSearchHitClick: (SearchHit) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()
    val prepInsights by viewModel.prepInsights.collectAsStateWithLifecycle()
    val dueMistakesCount = remember(mistakes) {
        val now = System.currentTimeMillis()
        mistakes.count { !it.resolved && it.nextReviewAtMillis <= now + 86_400_000L }
    }
    val visibleHits = remember(searchResults) { searchResults.take(8) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "ECE Saathi", fontWeight = FontWeight.Bold)
                        Text(
                            text = "XIPT Namkum • JUT Sem 1 (2026-27)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToBookLibrary,
                        modifier = Modifier.testTag("open_book_library_icon")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = "49-Page Book Index")
                    }
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.testTag("open_settings_icon")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings & Cloud Sync")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // Hero Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        val heroContext = LocalContext.current
                        val heroRequest = remember(heroContext) {
                            ImageRequest.Builder(heroContext)
                                .data(R.drawable.img_hero_banner_1796370004375)
                                .size(960, 420)
                                .crossfade(false)
                                .build()
                        }
                        AsyncImage(
                            model = heroRequest,
                            contentDescription = "ECE Saathi Engineering Study Workspace",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xE61E1B4B), Color(0x991E1B4B))
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Namaste, ${profile.studentName}!",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "49-Page Master Book Indexed • ${profile.streakDays}d Streak • ${profile.preferredLanguage} Mode",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE0E7FF)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = onNavigateToAiGuruji,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                                        modifier = Modifier.testTag("hero_ask_guruji_btn")
                                    ) {
                                        Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ask Guruji (RAG)", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                GurujiAvatar(size = 64.dp)
                            }
                        }
                    }
                }
            }

            // Global Smart Search Bar (Hinglish, English, Formula, PYQ Year, PDF Page)
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search formula, Zener, Cramer, 2025 PYQ, page 25...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().testTag("global_smart_search_input")
                )
            }

            if (searchQuery.isNotBlank()) {
                if (searchResults.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("No exact match in local index for \"$searchQuery\"", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(onClick = {
                                    viewModel.askGuruji(searchQuery)
                                    onNavigateToAiGuruji()
                                }) {
                                    Text("Ask AI Guruji Instead")
                                }
                            }
                        }
                    }
                } else {
                    items(visibleHits, key = { "hit_${it.hitType}_${it.id}" }) { hit ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSearchHitClick(hit) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = subjectColor(hit.subjectCode).copy(alpha = 0.15f),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = hit.hitType,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = subjectColor(hit.subjectCode),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(hit.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = hit.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "p.${hit.sourcePdfPage}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Quick Feature Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickTile(Icons.Default.Quiz, "PYQ & Practice", "2022-26 Papers", MaterialTheme.colorScheme.primary, Modifier.weight(1f).testTag("tile_practice"), onNavigateToPractice)
                        QuickTile(Icons.Default.Timer, "70M Exam Sim", "3-Hr JUT Pattern", MaterialTheme.colorScheme.secondary, Modifier.weight(1f).testTag("tile_exam"), onNavigateToExam)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickTile(Icons.Default.Functions, "Formula Vault", "Master Sheet", Color(0xFF7C3AED), Modifier.weight(1f).testTag("tile_formulas"), onNavigateToFormulas)
                        QuickTile(Icons.Default.BookmarkAdded, "Mistake Book", "$dueMistakesCount Due SRS", Color(0xFFEA580C), Modifier.weight(1f).testTag("tile_mistakes"), onNavigateToMistakeBook)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickTile(Icons.Default.CalendarMonth, "Study Planner", "30 / 15 / 7-Day", Color(0xFF0284C7), Modifier.weight(1f).testTag("tile_planner"), onNavigateToStudyPlanner)
                        QuickTile(Icons.AutoMirrored.Filled.MenuBook, "Book Library", "49 PDF Pages", Color(0xFF059669), Modifier.weight(1f).testTag("tile_library"), onNavigateToBookLibrary)
                    }
                }
            }

            if (prepInsights.dailyActionTargets.isNotEmpty() || prepInsights.topWeakTopics.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("home_prep_spotlight"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Today's Prep Engine Target", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${prepInsights.overallReadinessPct}% Ready", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            prepInsights.dailyActionTargets.firstOrNull()?.let { firstTarget ->
                                Text(firstTarget, style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedButton(
                                onClick = onNavigateToWeakDrill,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Start Weak-Topic & Numerical Drill")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "JUT Sem 1 Core Theory Subjects (NEP-2024)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(subjects, key = { it.subjectCode }) { subject ->
                val accent = subjectColor(subject.subjectCode)
                val progress = if (subject.totalUnits > 0) subject.completedUnits.toFloat() / subject.totalUnits else 0f
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToSubject(subject.subjectCode) }
                        .testTag("subject_card_${subject.subjectCode}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = accent.copy(alpha = 0.14f), shape = MaterialTheme.shapes.small) {
                                Text(
                                    text = "${subject.subjectCode} • ${subject.credits} Cr",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${subject.completedUnits}/${subject.totalUnits} Units Done",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(subject.subjectName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subject.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = accent,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(MaterialTheme.shapes.small)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = modifier.heightIn(min = 56.dp).clickable(onClick = onClick),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}
