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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Shield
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
import com.example.data.model.CommunityPost
import com.example.data.model.Experience
import com.example.data.model.PostComment
import com.example.ui.components.OrbitaEmptyState
import com.example.ui.components.OrbitaSectionHeader
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesOrangeHover
import com.example.ui.viewmodel.UiState

private val COMMUNITY_POST_TYPES = listOf(
    "todos" to "Todos",
    "experiencia_aplicada" to "Experiência aplicada",
    "projeto_realizado" to "Projeto realizado",
    "adaptacao" to "Adaptação",
    "dica_recurso" to "Dica de recurso",
    "pergunta" to "Pergunta",
    "material_compartilhado" to "Material compartilhado",
    "relato_pratica" to "Relato de prática"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityScreen(
    postsState: UiState<List<CommunityPost>>,
    comments: List<PostComment>,
    availableExperiences: List<Experience>,
    preselectedExperience: Experience? = null,
    onClearPreselectedExperience: () -> Unit = {},
    onCreatePost: (postType: String, title: String, content: String, relatedExperience: Experience?, tags: List<String>) -> Unit,
    onReactToPost: (CommunityPost) -> Unit,
    onOpenComments: (String?) -> Unit,
    onAddComment: (CommunityPost, String) -> Unit,
    onReportPost: (postId: String, reason: String, details: String) -> Unit
) {
    var selectedType by remember { mutableStateOf("todos") }
    var showCreatePostDialog by remember(preselectedExperience) { mutableStateOf(preselectedExperience != null) }
    var activePostForComments by remember { mutableStateOf<CommunityPost?>(null) }
    var reportingPostId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreatePostDialog = true },
                containerColor = PleiadesOrange,
                contentColor = PleiadesBlack,
                modifier = Modifier.testTag("create_post_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nova publicação na comunidade")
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
                    title = "Comunidade Pleiades",
                    subtitle = "Troca profissional entre educadores"
                )
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Regra de Convivência & LGPD: compartilhe práticas, adaptações e dicas sem expor crianças, fotos identificáveis ou dados pessoais de estudantes.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(COMMUNITY_POST_TYPES) { (key, label) ->
                        FilterChip(
                            selected = selectedType == key,
                            onClick = { selectedType = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PleiadesBlack,
                                selectedLabelColor = PleiadesOrangeHover
                            )
                        )
                    }
                }
            }

            when (postsState) {
                is UiState.Loading -> {
                    item { CircularProgressIndicator(color = PleiadesOrange) }
                }
                is UiState.Error -> {
                    item {
                        OrbitaEmptyState(
                            title = "Erro ao carregar publicações",
                            subtitle = postsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val posts = postsState.data.filter {
                        selectedType == "todos" || it.postType == selectedType
                    }
                    if (posts.isEmpty()) {
                        item {
                            OrbitaEmptyState(
                                title = "Nenhuma publicação nesta categoria ainda",
                                subtitle = "Seja o primeiro educador a compartilhar uma adaptação ou dica de recurso!",
                                action = {
                                    Button(
                                        onClick = { showCreatePostDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                                    ) {
                                        Text("Publicar Relato")
                                    }
                                }
                            )
                        }
                    } else {
                        items(posts, key = { it.id }) { post ->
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${post.authorRole}${if (!post.schoolName.isNullOrBlank()) " • ${post.schoolName}" else ""}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { reportingPostId = post.id }) {
                                            Icon(Icons.Filled.Flag, contentDescription = "Denunciar publicação")
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        val typeLabel = COMMUNITY_POST_TYPES.firstOrNull { it.first == post.postType }?.second ?: post.postType
                                        Text(typeLabel, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                    Text(post.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text(post.content, style = MaterialTheme.typography.bodyMedium)
                                    if (!post.relatedExperienceTitle.isNullOrBlank()) {
                                        Text(
                                            "Experiência: ${post.relatedExperienceTitle}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    if (post.tags.isNotEmpty()) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            post.tags.forEach { tag ->
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("#$tag", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                                }
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        TextButton(onClick = { onReactToPost(post) }) {
                                            Icon(Icons.Filled.FavoriteBorder, contentDescription = "Apoiar publicação")
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("${post.reactionCount} apoios")
                                        }
                                        TextButton(
                                            onClick = {
                                                activePostForComments = post
                                                onOpenComments(post.id)
                                            }
                                        ) {
                                            Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Ver comentários")
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("${post.commentCount} comentários")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showCreatePostDialog) {
        var postType by remember { mutableStateOf(if (preselectedExperience != null) "experiencia_aplicada" else "relato_pratica") }
        var title by remember { mutableStateOf(preselectedExperience?.let { "Adaptação: ${it.title.take(80)}" } ?: "") }
        var content by remember { mutableStateOf("") }
        var tagsText by remember { mutableStateOf("Prática real, Recursos da escola") }
        var relatedExp by remember { mutableStateOf(preselectedExperience) }

        AlertDialog(
            onDismissRequest = {
                showCreatePostDialog = false
                onClearPreselectedExperience()
            },
            title = { Text("Nova Publicação na Comunidade") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Não insira nomes ou dados pessoais de estudantes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        COMMUNITY_POST_TYPES.drop(1).forEach { (k, l) ->
                            FilterChip(selected = postType == k, onClick = { postType = k }, label = { Text(l) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Relato / Dica *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagsText, onValueChange = { tagsText = it }, label = { Text("Tags (separadas por vírgula)") }, modifier = Modifier.fillMaxWidth())
                    if (availableExperiences.isNotEmpty() && relatedExp == null) {
                        Text("Vincular experiência (opcional):", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(availableExperiences.take(4)) { exp ->
                                FilterChip(
                                    selected = relatedExp?.id == exp.id,
                                    onClick = { relatedExp = exp },
                                    label = { Text(exp.title.take(22)) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePost(
                            postType,
                            title,
                            content,
                            relatedExp,
                            tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        )
                        showCreatePostDialog = false
                        onClearPreselectedExperience()
                    },
                    enabled = title.trim().length >= 3 && content.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                ) { Text("Publicar") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreatePostDialog = false
                        onClearPreselectedExperience()
                    }
                ) { Text("Cancelar") }
            }
        )
    }

    if (activePostForComments != null) {
        val post = activePostForComments!!
        var commentText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                activePostForComments = null
                onOpenComments(null)
            },
            title = { Text("Comentários") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (comments.isEmpty()) {
                        Text("Ainda não há comentários.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        comments.forEach { c ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${c.authorName} (${c.authorRole})", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(c.content, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        label = { Text("Adicionar comentário construtivo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddComment(post, commentText)
                        commentText = ""
                    },
                    enabled = commentText.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
                ) { Text("Enviar") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        activePostForComments = null
                        onOpenComments(null)
                    }
                ) { Text("Fechar") }
            }
        )
    }

    if (reportingPostId != null) {
        var reason by remember { mutableStateOf("Exposição de dados de estudante / LGPD") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportingPostId = null },
            title = { Text("Denunciar Publicação") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Motivo *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Detalhes para moderação") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportPost(reportingPostId!!, reason, details)
                        reportingPostId = null
                    },
                    enabled = reason.trim().length >= 3
                ) { Text("Enviar Denúncia") }
            },
            dismissButton = { TextButton(onClick = { reportingPostId = null }) { Text("Cancelar") } }
        )
    }
}
