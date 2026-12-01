package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Experience
import com.example.data.model.Project
import com.example.data.model.SchoolResource
import com.example.ui.components.OrbitaEmptyState
import com.example.ui.components.OrbitaSectionHeader
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesOrangeHover
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectsScreen(
    projectsState: UiState<List<Project>>,
    availableExperiences: List<Experience>,
    schoolResources: List<SchoolResource>,
    preselectedExperience: Experience? = null,
    onClearPreselectedExperience: () -> Unit = {},
    onCreateProject: (
        title: String,
        description: String,
        challenge: String,
        objectives: List<String>,
        stages: List<String>,
        subjects: List<String>,
        gradeLevel: String,
        experienceIds: List<String>,
        resourceNames: List<String>,
        deadline: String,
        visibility: String
    ) -> Unit,
    onUpdateProjectProgress: (projectId: String, newStatus: String, evidencesSummary: String) -> Unit,
    onDuplicateProject: (Project) -> Unit
) {
    var statusFilter by remember { mutableStateOf("todos") }
    var showCreateDialog by remember(preselectedExperience) { mutableStateOf(preselectedExperience != null) }
    var editingProject by remember { mutableStateOf<Project?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = PleiadesOrange,
                contentColor = PleiadesBlack,
                modifier = Modifier.testTag("create_project_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Criar projeto interdisciplinar")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OrbitaSectionHeader(
                    title = "Projetos Interdisciplinares",
                    subtitle = "Conecte múltiplas disciplinas, experiências e recursos reais da escola"
                )
            }

            item {
                val statuses = listOf(
                    "todos" to "Todos",
                    "planejamento" to "Planejamento",
                    "em_andamento" to "Em andamento",
                    "concluido" to "Concluídos"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(statuses) { (key, label) ->
                        FilterChip(
                            selected = statusFilter == key,
                            onClick = { statusFilter = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PleiadesBlack,
                                selectedLabelColor = PleiadesOrangeHover
                            )
                        )
                    }
                }
            }

            when (projectsState) {
                is UiState.Loading -> {
                    item { CircularProgressIndicator(color = PleiadesOrange) }
                }
                is UiState.Error -> {
                    item {
                        OrbitaEmptyState(
                            title = "Erro ao carregar projetos",
                            subtitle = projectsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = projectsState.data.filter {
                        statusFilter == "todos" || it.status == statusFilter
                    }
                    if (filtered.isEmpty()) {
                        item {
                            OrbitaEmptyState(
                                title = "Nenhum projeto nesta visão",
                                subtitle = "Crie um projeto interdisciplinar conectando experiências do catálogo aos recursos da escola.",
                                action = {
                                    Button(
                                        onClick = { showCreateDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                                    ) {
                                        Icon(Icons.Filled.AccountTree, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Criar Projeto")
                                    }
                                }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { proj ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "${proj.status.replace("_", " ").uppercase()} • ${proj.visibility.uppercase()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = { onDuplicateProject(proj) }) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicar como modelo")
                                            }
                                            IconButton(onClick = { editingProject = proj }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Atualizar andamento")
                                            }
                                        }
                                    }
                                    Text(proj.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text(proj.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (proj.subjects.isNotEmpty()) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            proj.subjects.forEach { subj ->
                                                Surface(
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(subj, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                }
                                            }
                                        }
                                    }
                                    if (proj.resourceNames.isNotEmpty()) {
                                        Text(
                                            "Recursos vinculados: ${proj.resourceNames.joinToString()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    if (proj.evidencesSummary.isNotBlank()) {
                                        Text("Evidências: ${proj.evidencesSummary}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        "Etapas: ${proj.stages.size} • Prazo: ${proj.deadline.ifBlank { "Flexível" }} • Responsável: ${proj.ownerName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showCreateDialog) {
        CreateProjectDialog(
            availableExperiences = availableExperiences,
            schoolResources = schoolResources,
            preselectedExperience = preselectedExperience,
            onDismiss = {
                showCreateDialog = false
                onClearPreselectedExperience()
            },
            onSave = { title, desc, challenge, objs, stages, subjects, grade, expIds, resNames, deadline, vis ->
                onCreateProject(title, desc, challenge, objs, stages, subjects, grade, expIds, resNames, deadline, vis)
                showCreateDialog = false
                onClearPreselectedExperience()
            }
        )
    }

    if (editingProject != null) {
        val proj = editingProject!!
        var status by remember(proj.id) { mutableStateOf(proj.status) }
        var evidences by remember(proj.id) { mutableStateOf(proj.evidencesSummary) }

        AlertDialog(
            onDismissRequest = { editingProject = null },
            title = { Text("Atualizar Andamento") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(proj.title, style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("planejamento" to "Planejamento", "em_andamento" to "Em andamento", "concluido" to "Concluído").forEach { (k, l) ->
                            FilterChip(selected = status == k, onClick = { status = k }, label = { Text(l) })
                        }
                    }
                    OutlinedTextField(
                        value = evidences,
                        onValueChange = { evidences = it },
                        label = { Text("Registro de andamento e evidências (sem PII de alunos)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProjectProgress(proj.id, status, evidences)
                        editingProject = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                ) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { editingProject = null }) { Text("Cancelar") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateProjectDialog(
    availableExperiences: List<Experience>,
    schoolResources: List<SchoolResource>,
    preselectedExperience: Experience?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        challenge: String,
        objectives: List<String>,
        stages: List<String>,
        subjects: List<String>,
        gradeLevel: String,
        experienceIds: List<String>,
        resourceNames: List<String>,
        deadline: String,
        visibility: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(preselectedExperience?.let { "Projeto: ${it.title.take(60)}" } ?: "") }
    var description by remember { mutableStateOf(preselectedExperience?.description ?: "") }
    var challenge by remember { mutableStateOf(preselectedExperience?.challenge ?: "") }
    var subjectsText by remember { mutableStateOf(preselectedExperience?.subjects?.joinToString() ?: "Ciências, Matemática, Computação") }
    var gradeLevel by remember { mutableStateOf(preselectedExperience?.gradeLevel ?: "6º Ano") }
    var deadline by remember { mutableStateOf("4 semanas") }
    var visibility by remember { mutableStateOf("institucional") }
    var selectedExpIds by remember {
        mutableStateOf(preselectedExperience?.id?.let { setOf(it) } ?: emptySet())
    }
    var selectedResources by remember {
        mutableStateOf(
            (preselectedExperience?.requiredResources.orEmpty() + schoolResources.map { it.name }).take(2).toSet()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo Projeto Interdisciplinar") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descrição *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = challenge, onValueChange = { challenge = it }, label = { Text("Desafio integrador") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subjectsText, onValueChange = { subjectsText = it }, label = { Text("Disciplinas") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gradeLevel, onValueChange = { gradeLevel = it }, label = { Text("Ano escolar") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Prazo estimado") }, modifier = Modifier.fillMaxWidth())

                Text("Visibilidade:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("privado" to "Privado", "institucional" to "Institucional", "rede" to "Rede", "publico" to "Público").forEach { (k, l) ->
                        FilterChip(selected = visibility == k, onClick = { visibility = k }, label = { Text(l) })
                    }
                }

                if (availableExperiences.isNotEmpty()) {
                    Text("Experiências vinculadas:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        availableExperiences.take(5).forEach { exp ->
                            val sel = exp.id in selectedExpIds
                            FilterChip(
                                selected = sel,
                                onClick = { selectedExpIds = if (sel) selectedExpIds - exp.id else selectedExpIds + exp.id },
                                label = { Text(exp.title.take(26)) }
                            )
                        }
                    }
                }

                if (schoolResources.isNotEmpty()) {
                    Text("Recursos do Radar escolar:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        schoolResources.take(6).forEach { res ->
                            val sel = res.name in selectedResources
                            FilterChip(
                                selected = sel,
                                onClick = { selectedResources = if (sel) selectedResources - res.name else selectedResources + res.name },
                                label = { Text(res.name) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        description,
                        challenge,
                        listOf("Integrar saberes disciplinares com recursos reais da unidade"),
                        listOf("1. Levantamento de recursos", "2. Prototipagem colaborativa", "3. Compartilhamento dos resultados"),
                        subjectsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                        gradeLevel,
                        selectedExpIds.toList(),
                        selectedResources.toList(),
                        deadline,
                        visibility
                    )
                },
                enabled = title.trim().length >= 3 && description.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Criar Projeto") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
