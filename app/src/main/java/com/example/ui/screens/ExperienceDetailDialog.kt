package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.data.model.CurriculumSkill
import com.example.data.model.Experience
import com.example.data.model.ResourceMatchResult
import com.example.ui.components.BnccCodeChip
import com.example.ui.components.ResourceMatchPill
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesWhite

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExperienceDetailScreen(
    match: ResourceMatchResult,
    skills: List<CurriculumSkill>,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRecordApplication: (
        classGroupLabel: String,
        appliedDateLabel: String,
        adaptationNotes: String,
        reflectionNotes: String,
        evidencesSummary: String,
        shareWithCommunity: Boolean
    ) -> Unit,
    onCreateProjectFromExperience: (Experience) -> Unit,
    onShareToCommunity: (Experience) -> Unit
) {
    val exp = match.experience
    var showApplyDialog by remember { mutableStateOf(false) }
    var inspectedSkill by remember { mutableStateOf<CurriculumSkill?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes da Experiência", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("exp_detail_back")) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("exp_detail_fav")) {
                        Icon(
                            if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Favoritar",
                            tint = PleiadesOrange
                        )
                    }
                    IconButton(onClick = { onShareToCommunity(exp) }, modifier = Modifier.testTag("exp_detail_share")) {
                        Icon(Icons.Filled.Share, contentDescription = "Compartilhar na comunidade")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PleiadesBlack,
                    titleContentColor = PleiadesWhite,
                    navigationIconContentColor = PleiadesWhite,
                    actionIconContentColor = PleiadesWhite
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ResourceMatchPill(status = match.status)

            Text(text = exp.title, style = MaterialTheme.typography.headlineSmall)

            Text(
                text = "${exp.stage} • ${exp.gradeLevel} • ${exp.durationMinutes} min • ${exp.modality}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary
            )

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pergunta Mobilizadora", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(exp.mobilizingQuestion, style = MaterialTheme.typography.bodyLarge)
                }
            }

            DetailBlock("Desafio", exp.challenge)
            DetailBlock("Descrição", exp.description)

            // Action bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { showApplyDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("apply_experience_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Aplicar / Adaptar")
                }
                OutlinedButton(
                    onClick = { onCreateProjectFromExperience(exp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("create_project_from_exp_button")
                ) {
                    Icon(Icons.Filled.AccountTree, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Criar Projeto")
                }
            }

            // Recursos & Match Real da Escola
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Recursos e Radar da Escola", style = MaterialTheme.typography.titleMedium)
                    Text("Necessários: ${exp.requiredResources.joinToString()}", style = MaterialTheme.typography.bodyMedium)
                    if (match.matchedSchoolResources.isNotEmpty()) {
                        Text(
                            "Disponíveis na sua escola: ${match.matchedSchoolResources.joinToString { "${it.name} (${it.quantity}x)" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    if (match.missingRequiredLabels.isNotEmpty()) {
                        Text(
                            "Não cadastrados como disponíveis na escola: ${match.missingRequiredLabels.joinToString()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (exp.alternativeResources.isNotEmpty()) {
                        Text(
                            "Alternativas / baixo custo: ${exp.alternativeResources.joinToString()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // BNCC & BNCC Computação
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Alinhamento Curricular (toque para ler o texto oficial)", style = MaterialTheme.typography.titleMedium)
                    Text("Componentes: ${exp.subjects.joinToString()} | Interdisciplinar: ${exp.interdisciplinaryLinks.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    if (exp.computingAxes.isNotEmpty()) {
                        Text("Eixos de Computação: ${exp.computingAxes.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        exp.bnccCodes.forEach { code ->
                            val matchSkill = skills.firstOrNull { it.code == code }
                            BnccCodeChip(code = code, onClick = { matchSkill?.let { inspectedSkill = it } })
                        }
                        exp.bnccComputingCodes.forEach { code ->
                            val matchSkill = skills.firstOrNull { it.code == code }
                            BnccCodeChip(code = code, isComputing = true, onClick = { matchSkill?.let { inspectedSkill = it } })
                        }
                    }
                }
            }

            DetailListBlock("Objetivos", exp.objectives)
            DetailBlock("Preparação", exp.preparation)
            DetailListBlock("Passo a Passo", exp.stepByStep)
            DetailListBlock("Perguntas para Mediação", exp.mediationQuestions)
            DetailBlock("Adaptações de Acessibilidade", exp.accessibilityAdaptations)
            DetailBlock("Evidências de Aprendizagem", exp.learningEvidences)
            DetailBlock("Avaliação", exp.assessment)
            DetailBlock("Variações", exp.variations)
            DetailBlock("Referências", exp.references)
            DetailBlock("Autoria & Status Editorial", "${exp.authorName} • Status: ${exp.editorialStatus}")
        }
    }

    if (inspectedSkill != null) {
        val skill = inspectedSkill!!
        AlertDialog(
            onDismissRequest = { inspectedSkill = null },
            title = { Text("Código Oficial ${skill.code}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(skill.officialText, style = MaterialTheme.typography.bodyMedium)
                    Text("Documento: ${skill.sourceDocument}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Objeto: ${skill.knowledgeObject}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = { inspectedSkill = null }) { Text("Fechar") } }
        )
    }

    if (showApplyDialog) {
        var classGroup by remember { mutableStateOf("Turma 6º A") }
        var appliedDate by remember { mutableStateOf("01/12/2026") }
        var adaptation by remember { mutableStateOf("") }
        var reflection by remember { mutableStateOf("") }
        var evidences by remember { mutableStateOf("") }
        var shareCommunity by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showApplyDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EditNote, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Registrar Aplicação / Adaptação")
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "LGPD: Este registro é privado do professor. Nunca informe nomes completos, fotos ou diagnósticos de estudantes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    OutlinedTextField(value = classGroup, onValueChange = { classGroup = it }, label = { Text("Identificação da turma *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = appliedDate, onValueChange = { appliedDate = it }, label = { Text("Data da aplicação") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = adaptation, onValueChange = { adaptation = it }, label = { Text("Adaptações feitas para seus recursos") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reflection, onValueChange = { reflection = it }, label = { Text("Reflexão pedagógica (privada)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = evidences, onValueChange = { evidences = it }, label = { Text("Evidências observadas (sem PII)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = shareCommunity, onCheckedChange = { shareCommunity = it })
                        Text("Compartilhar síntese da adaptação na Comunidade Pleiades", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRecordApplication(classGroup, appliedDate, adaptation, reflection, evidences, shareCommunity)
                        showApplyDialog = false
                    },
                    enabled = classGroup.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                ) {
                    Text("Salvar Registro")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApplyDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DetailBlock(title: String, body: String) {
    if (body.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DetailListBlock(title: String, items: List<String>) {
    if (items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        items.forEach { line ->
            Text("• $line", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
