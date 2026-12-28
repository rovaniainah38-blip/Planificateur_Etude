package com.example.planificateur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.planificateur.data.local.SubjectEntity
import com.example.planificateur.data.local.TaskStatus
import com.example.planificateur.ui.components.ConfirmDeleteDialog
import com.example.planificateur.ui.components.SubjectFormDialog
import com.example.planificateur.ui.viewmodel.StudyUiState
import com.example.planificateur.ui.viewmodel.StudyViewModel

@Composable
fun DashboardScreen(uiState: StudyUiState, viewModel: StudyViewModel) {
    val globalProgress = if (uiState.totalCount == 0) 0f
    else uiState.completedCount.toFloat() / uiState.totalCount.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Tableau de bord", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Progression globale", style = MaterialTheme.typography.titleMedium)
                    Text("${uiState.completedCount} / ${uiState.totalCount} tâches terminées")
                    LinearProgressIndicator(progress = { globalProgress }, modifier = Modifier.fillMaxWidth())
                    if (uiState.overdueTasks.isNotEmpty()) {
                        Text(
                            "${uiState.overdueTasks.size} tâche(s) en retard",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
        item {
            Text("Progression par matière", style = MaterialTheme.typography.titleMedium)
        }
        items(uiState.subjectsWithTasks, key = { it.subject.id }) { item ->
            val total = item.tasks.size
            val done = item.tasks.count { it.status == TaskStatus.DONE }
            val progress = if (total == 0) 0f else done.toFloat() / total.toFloat()
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.subject.name, style = MaterialTheme.typography.titleSmall)
                    Text("$done / $total terminées")
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun SubjectsScreen(uiState: StudyUiState, viewModel: StudyViewModel) {
    var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingSubject by remember { mutableStateOf<SubjectEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) { Text("+") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text("Matières", style = MaterialTheme.typography.headlineMedium) }
            items(uiState.subjectsWithTasks, key = { it.subject.id }) { item ->
                val total = item.tasks.size
                val done = item.tasks.count { it.status == TaskStatus.DONE }
                val progress = if (total == 0) 0f else done.toFloat() / total.toFloat()
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.subject.name, style = MaterialTheme.typography.titleMedium)
                        Text("Progression : $done / $total")
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Row {
                            TextButton(onClick = { editingSubject = item.subject }) { Text("Modifier") }
                            TextButton(onClick = { deletingSubject = item.subject }) { Text("Supprimer") }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingSubject != null) {
        SubjectFormDialog(
            existing = editingSubject,
            onSave = { id, name, color -> viewModel.saveSubject(id, name, color) },
            onDismiss = { showCreateDialog = false; editingSubject = null }
        )
    }

    deletingSubject?.let { subject ->
        ConfirmDeleteDialog(
            title = "Supprimer la matière",
            message = "Supprimer « ${subject.name} » et toutes ses tâches associées ?",
            onConfirm = { viewModel.deleteSubject(subject); deletingSubject = null },
            onDismiss = { deletingSubject = null }
        )
    }
}