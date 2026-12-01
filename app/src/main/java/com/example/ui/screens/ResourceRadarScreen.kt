package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.model.ResourceMatchResult
import com.example.data.model.ResourceMatchStatus
import com.example.data.model.School
import com.example.data.model.SchoolResource
import com.example.data.model.SchoolUnit
import com.example.data.seed.PleiadesOfficialCatalog
import com.example.ui.components.OrbitaEmptyState
import com.example.ui.components.OrbitaSectionHeader
import com.example.ui.components.ResourceMatchPill
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesGraphite
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesOrangeHover
import com.example.ui.theme.PleiadesWhite
import com.example.ui.viewmodel.RadarFilterMode
import com.example.ui.viewmodel.UiState

@Composable
fun ResourceRadarScreen(
    schools: List<School>,
    activeSchool: School?,
    units: List<SchoolUnit>,
    resourcesState: UiState<List<SchoolResource>>,
    matchedExperiences: List<ResourceMatchResult>,
    radarFilterMode: RadarFilterMode,
    onSelectRadarMode: (RadarFilterMode) -> Unit,
    onSelectSchool: (String) -> Unit,
    onCreateSchool: (name: String, city: String, state: String, inepCode: String?) -> Unit,
    onAddResource: (
        unit: SchoolUnit?,
        name: String,
        category: String,
        description: String,
        quantity: Int,
        availability: String,
        conservation: String,
        notes: String?,
        responsibleName: String
    ) -> Unit,
    onUpdateResourceStatus: (resourceId: String, availability: String, conservation: String, quantity: Int) -> Unit,
    onDeleteResource: (String) -> Unit,
    onSelectExperience: (ResourceMatchResult) -> Unit
) {
    var showAddResourceDialog by remember { mutableStateOf(false) }
    var showCreateSchoolDialog by remember { mutableStateOf(false) }

    val readyCount = matchedExperiences.count { it.status == ResourceMatchStatus.READY_WITH_SCHOOL_RESOURCES }
    val altCount = matchedExperiences.count { it.status == ResourceMatchStatus.READY_WITH_ALTERNATIVES }

    Scaffold(
        floatingActionButton = {
            if (activeSchool != null) {
                FloatingActionButton(
                    onClick = { showAddResourceDialog = true },
                    containerColor = PleiadesOrange,
                    contentColor = PleiadesBlack,
                    modifier = Modifier.testTag("add_resource_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Cadastrar recurso no radar")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = PleiadesGraphite,
                    contentColor = PleiadesWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, PleiadesOrange.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Radar, contentDescription = null, tint = PleiadesOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Radar de Recursos",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = PleiadesOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "O sistema só marca como disponível o que a escola realmente cadastrou no inventário.",
                            style = MaterialTheme.typography.bodySmall.copy(color = PleiadesWhite)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RadarStatChip("Prontas com recursos", readyCount.toString())
                            RadarStatChip("Alternativas / Desplugadas", altCount.toString())
                        }
                    }
                }
            }

            if (schools.isEmpty()) {
                item {
                    OrbitaEmptyState(
                        title = "Nenhuma escola vinculada ainda",
                        subtitle = "Cadastre sua escola para inventariar kits, laboratórios e materiais, ou explore experiências desplugadas e alternativas abaixo.",
                        action = {
                            Button(
                                onClick = { showCreateSchoolDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack),
                                modifier = Modifier.testTag("radar_create_school_btn")
                            ) {
                                Icon(Icons.Filled.School, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cadastrar Escola no Radar")
                            }
                        }
                    )
                }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(schools, key = { it.id }) { s ->
                            FilterChip(
                                selected = activeSchool?.id == s.id,
                                onClick = { onSelectSchool(s.id) },
                                label = { Text(s.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PleiadesBlack,
                                    selectedLabelColor = PleiadesOrangeHover
                                )
                            )
                        }
                        item {
                            OutlinedButton(
                                onClick = { showCreateSchoolDialog = true },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("+ Nova Escola")
                            }
                        }
                    }
                }
            }

            item {
                OrbitaSectionHeader(
                    title = "Inventário da Unidade",
                    subtitle = activeSchool?.let { "${it.name} (${it.city}/${it.state})" } ?: "Modo Professor Independente"
                )
            }

            when (resourcesState) {
                is UiState.Loading -> {
                    item {
                        CircularProgressIndicator(color = PleiadesOrange)
                    }
                }
                is UiState.Error -> {
                    item {
                        OrbitaEmptyState(
                            title = "Erro ao carregar recursos",
                            subtitle = resourcesState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val resList = resourcesState.data
                    if (activeSchool != null && resList.isEmpty()) {
                        item {
                            OrbitaEmptyState(
                                title = "Inventário vazio nesta escola",
                                subtitle = "Toque em + para cadastrar notebooks, micro:bit, LEGO, recicláveis, papelaria ou espaços maker.",
                                action = {
                                    Button(
                                        onClick = { showAddResourceDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                                    ) {
                                        Text("Cadastrar Primeiro Recurso")
                                    }
                                }
                            )
                        }
                    } else if (resList.isNotEmpty()) {
                        items(resList, key = { it.id }) { res ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(res.name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${res.category} • Qtd: ${res.quantity}${if (!res.unitName.isNullOrBlank()) " • ${res.unitName}" else ""}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )
                                        }
                                        IconButton(onClick = { onDeleteResource(res.id) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remover recurso")
                                        }
                                    }
                                    if (res.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(res.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("disponivel" to "Disponível", "em_uso" to "Em uso", "manutencao" to "Manutenção").forEach { (key, label) ->
                                            FilterChip(
                                                selected = res.availability == key,
                                                onClick = { onUpdateResourceStatus(res.id, key, res.conservation, res.quantity) },
                                                label = { Text(label) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OrbitaSectionHeader(
                    title = "Experiências Compatíveis",
                    subtitle = "Pesquise pelo perfil de recursos e tecnologia"
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RadarFilterMode.entries) { mode ->
                        FilterChip(
                            selected = radarFilterMode == mode,
                            onClick = { onSelectRadarMode(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PleiadesBlack,
                                selectedLabelColor = PleiadesOrangeHover
                            )
                        )
                    }
                }
            }

            items(matchedExperiences, key = { "radar_${it.experience.id}" }) { match ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    onClick = { onSelectExperience(match) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ResourceMatchPill(status = match.status)
                        Text(match.experience.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Recursos: ${match.experience.requiredResources.joinToString()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showCreateSchoolDialog) {
        CreateSchoolDialog(
            onDismiss = { showCreateSchoolDialog = false },
            onSave = { name, city, state, inep ->
                onCreateSchool(name, city, state, inep)
                showCreateSchoolDialog = false
            }
        )
    }

    if (showAddResourceDialog) {
        AddResourceDialog(
            units = units,
            onDismiss = { showAddResourceDialog = false },
            onSave = { unit, name, cat, desc, qty, avail, cons, notes, resp ->
                onAddResource(unit, name, cat, desc, qty, avail, cons, notes, resp)
                showAddResourceDialog = false
            }
        )
    }
}

@Composable
private fun RadarStatChip(label: String, value: String) {
    Surface(
        color = PleiadesBlack,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, PleiadesOrange.copy(alpha = 0.4f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge.copy(color = PleiadesOrange, fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = PleiadesWhite))
        }
    }
}

@Composable
fun CreateSchoolDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, city: String, state: String, inep: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var inep by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cadastrar Escola") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da escola *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Município *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("Estado / UF *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = inep, onValueChange = { inep = it }, label = { Text("Código INEP (opcional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, city, state, inep.ifBlank { null }) },
                enabled = name.trim().length >= 2 && city.trim().length >= 2 && state.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Cadastrar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddResourceDialog(
    units: List<SchoolUnit>,
    onDismiss: () -> Unit,
    onSave: (
        unit: SchoolUnit?,
        name: String,
        category: String,
        description: String,
        quantity: Int,
        availability: String,
        conservation: String,
        notes: String?,
        responsibleName: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PleiadesOfficialCatalog.resourceCategories.first()) }
    var expandedCat by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("5") }
    var availability by remember { mutableStateOf("disponivel") }
    var conservation by remember { mutableStateOf("bom") }
    var responsible by remember { mutableStateOf("Coordenação / Laboratório") }
    var notes by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf(units.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cadastrar Recurso no Radar") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = expandedCat,
                    onExpandedChange = { expandedCat = !expandedCat }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoria *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCat,
                        onDismissRequest = { expandedCat = false }
                    ) {
                        PleiadesOfficialCatalog.resourceCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome do recurso *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descrição / especificações") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = quantityText, onValueChange = { quantityText = it.filter(Char::isDigit) }, label = { Text("Quantidade *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = responsible, onValueChange = { responsible = it }, label = { Text("Responsável *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Observações") }, modifier = Modifier.fillMaxWidth())

                if (units.isNotEmpty()) {
                    Text("Unidade:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(units) { u ->
                            FilterChip(
                                selected = selectedUnit?.id == u.id,
                                onClick = { selectedUnit = u },
                                label = { Text(u.name) }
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
                        selectedUnit,
                        name,
                        category,
                        description,
                        quantityText.toIntOrNull() ?: 1,
                        availability,
                        conservation,
                        notes.ifBlank { null },
                        responsible
                    )
                },
                enabled = name.trim().length >= 2 && responsible.trim().isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Salvar Recurso") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
