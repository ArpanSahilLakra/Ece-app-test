package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FormulaEntity
import com.example.ui.components.FormulaCodeBlock
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaVaultScreen(
    formulas: List<FormulaEntity>,
    onToggleFavorite: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var selectedSubject by remember { mutableStateOf("ALL") }
    val filtered = remember(formulas, selectedSubject) {
        if (selectedSubject == "ALL") formulas else formulas.filter { it.subjectCode == selectedSubject }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Master Formula Vault (Ch 10)", fontWeight = FontWeight.Bold) },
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
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "BSC101", "BSC102", "BSC103", "ECE101").forEach { code ->
                    FilterChip(
                        selected = selectedSubject == code,
                        onClick = { selectedSubject = code },
                        label = { Text(code) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(filtered, key = { it.formulaId }) { formula ->
                    val accent = subjectColor(formula.subjectCode)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VerificationBadgeRow(formula.contentLabel, formula.verificationStatus, formula.sourcePdfPage, formula.sourceBookPage)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${formula.subjectCode} U${formula.unitNumber}: ${formula.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onToggleFavorite(formula.formulaId, !formula.isFavorite) }) {
                                    Icon(
                                        imageVector = if (formula.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Pin Formula",
                                        tint = accent
                                    )
                                }
                            }
                            FormulaCodeBlock(formula.formulaExpression, formula.siUnit, accentColor = accent)
                            Text(text = "Symbols: ${formula.symbolMeanings}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Memory Trick: ${formula.memoryTrick}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
