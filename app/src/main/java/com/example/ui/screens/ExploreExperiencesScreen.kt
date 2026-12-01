package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CurriculumSkill
import com.example.data.model.Experience
import com.example.data.model.FavoriteItem
import com.example.data.model.ResourceMatchResult
import com.example.data.seed.PleiadesOfficialCatalog
import com.example.ui.components.BnccCodeChip
import com.example.ui.components.OrbitaEmptyState
import com.example.ui.components.OrbitaSectionHeader
import com.example.ui.components.ResourceMatchPill
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesOrangeHover
import com.example.ui.viewmodel.ExperienceFilterState
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreExperiencesScreen(
    experiencesState: UiState<List<Experience>>,
    filteredMatches: List<ResourceMatchResult>,
    skills: List<CurriculumSkill>,
    favorites: List<FavoriteItem>,
    filterState: ExperienceFilterState,
    onUpdateFilter: ((ExperienceFilterState) -> ExperienceFilterState) -> Unit,
    onSelectExperience: (ResourceMatchResult) -> Unit,
    onToggleFavorite: (Experience, Boolean) -> Unit,
    onSubmitNewExperience: (Experience, Boolean) -> Unit
) {
    var activeSubTab by remember { mutableIntStateOf(0) }
    var showAuthorDialog by remember { mutableStateOf(false) }
    var selectedSkillFilterAxis by remember { mutableStateOf("Todos") }
    var skillSearch by remember { mutableStateOf("") }
    var inspectedSkill by remember { mutableStateOf<CurriculumSkill?>(null) }

    val favoriteIds = remember(favorites) { favorites.map { it.experienceId }.toSet() }

    Scaffold(
        floatingActionButton = {
            if (activeSubTab == 0) {
                FloatingActionButton(
                    onClick = { showAuthorDialog = true },
                    containerColor = PleiadesOrange,
                    contentColor = PleiadesBlack,
                    modifier = Modifier.testTag("create_experience_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Propor nova experiência")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = activeSubTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.tertiary
            ) {
                Tab(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    text = { Text("Explorar Experiências") },
                    modifier = Modifier.testTag("tab_explore_catalog")
                )
                Tab(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    text = { Text("Biblioteca BNCC") },
                    modifier = Modifier.testTag("tab_explore_bncc")
                )
            }

            if (activeSubTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OrbitaSectionHeader(
                            title = "Catálogo de Experiências",
                            subtitle = "Conectando recursos reais, mediação pedagógica e BNCC"
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = filterState.query,
                            onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
                            placeholder = { Text("Buscar por tema, recurso, disciplina ou código BNCC") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (filterState.query.isNotEmpty()) {
                                    IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Limpar busca")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explore_search_input")
                        )
                    }

                    item {
                        val stages = listOf(
                            "Todas",
                            "Ensino Fundamental I",
                            "Ensino Fundamental II",
                            "Ensino Médio"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(stages) { stage ->
                                FilterChip(
                                    selected = filterState.stageFilter == stage,
                                    onClick = { onUpdateFilter { it.copy(stageFilter = stage) } },
                                    label = { Text(stage) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PleiadesBlack,
                                        selectedLabelColor = PleiadesOrangeHover
                                    )
                                )
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = filterState.onlyWithSchoolResources,
                                    onClick = {
                                        onUpdateFilter { it.copy(onlyWithSchoolResources = !it.onlyWithSchoolResources) }
                                    },
                                    label = { Text("Com recursos da escola") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filterState.onlyUnplugged,
                                    onClick = { onUpdateFilter { it.copy(onlyUnplugged = !it.onlyUnplugged) } },
                                    label = { Text("Desplugadas") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filterState.onlyLowCost,
                                    onClick = { onUpdateFilter { it.copy(onlyLowCost = !it.onlyLowCost) } },
                                    label = { Text("Baixo custo") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filterState.onlyWithTechnology,
                                    onClick = {
                                        onUpdateFilter { it.copy(onlyWithTechnology = !it.onlyWithTechnology) }
                                    },
                                    label = { Text("Com tecnologia") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filterState.onlyAccessibilityFocus,
                                    onClick = {
                                        onUpdateFilter { it.copy(onlyAccessibilityFocus = !it.onlyAccessibilityFocus) }
                                    },
                                    label = { Text("Acessibilidade") }
                                )
                            }
                        }
                    }

                    item {
                        val axes = listOf("Todos") + PleiadesOfficialCatalog.computingAxes
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(axes) { axis ->
                                FilterChip(
                                    selected = filterState.computingAxisFilter == axis,
                                    onClick = { onUpdateFilter { it.copy(computingAxisFilter = axis) } },
                                    label = { Text(if (axis == "Todos") "Eixo Computação: Todos" else axis) }
                                )
                            }
                        }
                    }

                    when (experiencesState) {
                        is UiState.Loading -> {
                            item {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp)
                                ) {
                                    CircularProgressIndicator(color = PleiadesOrange)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Carregando catálogo oficial...")
                                }
                            }
                        }
                        is UiState.Error -> {
                            item {
                                OrbitaEmptyState(
                                    title = "Não foi possível sincronizar",
                                    subtitle = experiencesState.message
                                )
                            }
                        }
                        is UiState.Success -> {
                            if (filteredMatches.isEmpty()) {
                                item {
                                    OrbitaEmptyState(
                                        title = "Nenhuma experiência com estes filtros",
                                        subtitle = "Tente ampliar os filtros de etapa, modalidade ou recursos.",
                                        action = {
                                            OutlinedButton(
                                                onClick = { onUpdateFilter { ExperienceFilterState() } }
                                            ) {
                                                Text("Limpar filtros")
                                            }
                                        }
                                    )
                                }
                            } else {
                                items(filteredMatches, key = { it.experience.id.ifBlank { it.experience.title } }) { match ->
                                    val exp = match.experience
                                    val isFav = exp.id in favoriteIds
                                    ExperienceCatalogCard(
                                        match = match,
                                        isFavorite = isFav,
                                        onClick = { onSelectExperience(match) },
                                        onToggleFavorite = { onToggleFavorite(exp, isFav) }
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(64.dp)) }
                }
            } else {
                // Biblioteca Curricular Oficial BNCC & BNCC Computação
                val filteredSkills = remember(skills, skillSearch, selectedSkillFilterAxis) {
                    skills.filter { s ->
                        val q = skillSearch.trim().lowercase()
                        val matchesQ = q.isEmpty() ||
                            s.code.lowercase().contains(q) ||
                            s.officialText.lowercase().contains(q) ||
                            s.subject.lowercase().contains(q) ||
                            s.knowledgeObject.lowercase().contains(q)
                        val matchesAxis = selectedSkillFilterAxis == "Todos" ||
                            s.computingAxis.equals(selectedSkillFilterAxis, ignoreCase = true)
                        matchesQ && matchesAxis
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OrbitaSectionHeader(
                            title = "Biblioteca Curricular BNCC",
                            subtitle = "Habilidades oficiais da BNCC e BNCC Computação (sem invenção de códigos)"
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = skillSearch,
                            onValueChange = { skillSearch = it },
                            placeholder = { Text("Buscar por código (ex: EF05CO03), objeto ou texto oficial") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bncc_search_input")
                        )
                    }
                    item {
                        val axes = listOf("Todos") + PleiadesOfficialCatalog.computingAxes
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(axes) { axis ->
                                FilterChip(
                                    selected = selectedSkillFilterAxis == axis,
                                    onClick = { selectedSkillFilterAxis = axis },
                                    label = { Text(axis) }
                                )
                            }
                        }
                    }
                    items(filteredSkills, key = { it.code }) { skill ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { inspectedSkill = skill }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    BnccCodeChip(
                                        code = skill.code,
                                        isComputing = skill.area.equals("Computação", ignoreCase = true)
                                    )
                                    Text(
                                        text = "${skill.stage} • ${skill.gradeRange}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = skill.officialText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${skill.subject}${if (skill.computingAxis.isNotBlank()) " • Eixo: ${skill.computingAxis}" else ""} • ${skill.knowledgeObject}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (inspectedSkill != null) {
        val skill = inspectedSkill!!
        val related = filteredMatches.filter {
            skill.code in it.experience.bnccCodes || skill.code in it.experience.bnccComputingCodes
        }
        AlertDialog(
            onDismissRequest = { inspectedSkill = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Habilidade ${skill.code}")
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(skill.officialText, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Fonte: ${skill.sourceDocument}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Objeto: ${skill.knowledgeObject}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Experiências relacionadas (${related.size}):",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (related.isEmpty()) {
                        Text("Nenhuma experiência vinculada com os filtros atuais.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        related.forEach { match ->
                            TextButton(
                                onClick = {
                                    inspectedSkill = null
                                    onSelectExperience(match)
                                }
                            ) {
                                Text("Abrir: ${match.experience.title}")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedSkill = null }) { Text("Fechar") }
            }
        )
    }

    if (showAuthorDialog) {
        AuthorExperienceDialog(
            skills = skills,
            onDismiss = { showAuthorDialog = false },
            onSave = { exp, submitForReview ->
                onSubmitNewExperience(exp, submitForReview)
                showAuthorDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperienceCatalogCard(
    match: ResourceMatchResult,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val exp = match.experience
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("experience_card_${exp.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                ResourceMatchPill(status = match.status)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("fav_btn_${exp.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isFavorite) "Remover dos favoritos" else "Favoritar experiência",
                        tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = exp.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "\"${exp.mobilizingQuestion}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = exp.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${exp.durationMinutes} min", style = MaterialTheme.typography.labelMedium)
                }
                Text("• ${exp.stage} (${exp.gradeLevel})", style = MaterialTheme.typography.labelMedium)
                Text("• ${exp.modality}", style = MaterialTheme.typography.labelMedium)
            }

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                exp.bnccCodes.forEach { BnccCodeChip(code = it) }
                exp.bnccComputingCodes.forEach { BnccCodeChip(code = it, isComputing = true) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuthorExperienceDialog(
    skills: List<CurriculumSkill>,
    onDismiss: () -> Unit,
    onSave: (Experience, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var mobilizingQuestion by remember { mutableStateOf("") }
    var challenge by remember { mutableStateOf("") }
    var gradeLevel by remember { mutableStateOf("6º Ano") }
    var stage by remember { mutableStateOf("Ensino Fundamental II") }
    var subjectText by remember { mutableStateOf("Ciências, Computação") }
    var resourcesText by remember { mutableStateOf("Papelaria, Materiais recicláveis") }
    var durationText by remember { mutableStateOf("50") }
    var accessibility by remember { mutableStateOf("") }
    var selectedSkillCodes by remember { mutableStateOf(setOf<String>()) }
    var unplugged by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Propor Experiência de Aprendizagem") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Propostas são salvas como Rascunho ou enviadas para curadoria Pleiades (nunca publicadas automaticamente).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mobilizingQuestion, onValueChange = { mobilizingQuestion = it }, label = { Text("Pergunta mobilizadora *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = challenge, onValueChange = { challenge = it }, label = { Text("Desafio pedagógico *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descrição detalhada *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gradeLevel, onValueChange = { gradeLevel = it }, label = { Text("Ano escolar") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subjectText, onValueChange = { subjectText = it }, label = { Text("Componentes (separados por vírgula)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = resourcesText, onValueChange = { resourcesText = it }, label = { Text("Recursos necessários") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = durationText, onValueChange = { durationText = it.filter(Char::isDigit) }, label = { Text("Duração (minutos)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = accessibility, onValueChange = { accessibility = it }, label = { Text("Adaptações de acessibilidade") }, modifier = Modifier.fillMaxWidth())

                Text("Vincular habilidades oficiais da base BNCC:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    skills.take(8).forEach { s ->
                        val selected = s.code in selectedSkillCodes
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedSkillCodes = if (selected) selectedSkillCodes - s.code else selectedSkillCodes + s.code
                            },
                            label = { Text(s.code) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = unplugged,
                        onClick = { unplugged = !unplugged },
                        label = { Text(if (unplugged) "Modalidade: Desplugada" else "Modalidade: Com tecnologia") }
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = {
                        val exp = buildDraftExperience(
                            title, description, mobilizingQuestion, challenge, gradeLevel, stage,
                            subjectText, resourcesText, durationText, accessibility, selectedSkillCodes, unplugged, skills
                        )
                        onSave(exp, false)
                    },
                    enabled = title.trim().length >= 3 && description.trim().length >= 10 &&
                        mobilizingQuestion.trim().length >= 5 && challenge.trim().length >= 5
                ) {
                    Text("Rascunho")
                }
                Button(
                    onClick = {
                        val exp = buildDraftExperience(
                            title, description, mobilizingQuestion, challenge, gradeLevel, stage,
                            subjectText, resourcesText, durationText, accessibility, selectedSkillCodes, unplugged, skills
                        )
                        onSave(exp, true)
                    },
                    enabled = title.trim().length >= 3 && description.trim().length >= 10 &&
                        mobilizingQuestion.trim().length >= 5 && challenge.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                ) {
                    Text("Enviar p/ Revisão")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

private fun buildDraftExperience(
    title: String,
    description: String,
    mobilizingQuestion: String,
    challenge: String,
    gradeLevel: String,
    stage: String,
    subjectText: String,
    resourcesText: String,
    durationText: String,
    accessibility: String,
    selectedCodes: Set<String>,
    unplugged: Boolean,
    skills: List<CurriculumSkill>
): Experience {
    val chosenSkills = skills.filter { it.code in selectedCodes }
    val computingCodes = chosenSkills.filter { it.area.equals("Computação", true) }.map { it.code }
    val generalCodes = chosenSkills.filterNot { it.area.equals("Computação", true) }.map { it.code }
    val axes = chosenSkills.mapNotNull { it.computingAxis.takeIf(String::isNotBlank) }.distinct()
    val resources = resourcesText.split(",").map { it.trim() }.filter { it.isNotBlank() }
    val subjects = subjectText.split(",").map { it.trim() }.filter { it.isNotBlank() }

    return Experience(
        title = title.trim(),
        description = description.trim(),
        mobilizingQuestion = mobilizingQuestion.trim(),
        challenge = challenge.trim(),
        gradeLevel = gradeLevel.trim(),
        stage = stage,
        subjects = subjects.ifEmpty { listOf("Interdisciplinar") },
        interdisciplinaryLinks = subjects.drop(1),
        bnccCodes = generalCodes,
        bnccComputingCodes = computingCodes,
        computingAxes = axes,
        objectives = listOf("Desenvolver o desafio proposto a partir dos recursos disponíveis"),
        durationMinutes = (durationText.toIntOrNull() ?: 50).coerceIn(5, 1200),
        requiredResources = resources.ifEmpty { listOf("Papelaria") },
        alternativeResources = listOf("Materiais disponíveis na unidade escolar"),
        modality = if (unplugged) "Desplugada" else "Híbrida",
        lowCost = unplugged,
        unplugged = unplugged,
        usesTechnology = !unplugged,
        preparation = "Organizar os recursos inventariados antes da aula.",
        stepByStep = listOf("1. Apresentar a pergunta mobilizadora", "2. Explorar recursos e construir protótipo", "3. Socializar descobertas"),
        mediationQuestions = listOf("Como os recursos disponíveis ajudaram a resolver o desafio?"),
        accessibilityAdaptations = accessibility.ifBlank { "Disponibilizar comandos visuais e táteis." },
        learningEvidences = "Registros visuais ou protótipos produzidos em grupo.",
        assessment = "Avaliação formativa por critérios de colaboração e investigação.",
        variations = "Adaptável conforme inventário local.",
        references = "Base Curricular Pleiades / BNCC"
    )
}
