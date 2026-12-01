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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.DomainAdd
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ApplicationLog
import com.example.data.model.AuditLog
import com.example.data.model.Experience
import com.example.data.model.FavoriteItem
import com.example.data.model.Invitation
import com.example.data.model.ModerationReport
import com.example.data.model.Network
import com.example.data.model.NetworkSchool
import com.example.data.model.OrbitaRole
import com.example.data.model.Project
import com.example.data.model.ResourceMatchResult
import com.example.data.model.ResourceMatchStatus
import com.example.data.model.School
import com.example.data.model.SchoolMember
import com.example.data.model.SchoolResource
import com.example.data.model.SchoolUnit
import com.example.data.model.SubscriptionPlan
import com.example.data.model.ThematicCollection
import com.example.ui.components.OrbitaEmptyState
import com.example.ui.components.OrbitaSectionHeader
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesGraphite
import com.example.ui.theme.PleiadesInfo
import com.example.ui.theme.PleiadesInfoSoft
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesOrangeHover
import com.example.ui.theme.PleiadesSuccess
import com.example.ui.theme.PleiadesSuccessSoft
import com.example.ui.theme.PleiadesWarning
import com.example.ui.theme.PleiadesWarningSoft
import com.example.ui.theme.PleiadesWhite

@Composable
fun RoleHubScreen(
    selectedRole: OrbitaRole,
    isPleiadesAdmin: Boolean,
    schools: List<School>,
    activeSchool: School?,
    memberships: List<SchoolMember>,
    units: List<SchoolUnit>,
    resources: List<SchoolResource>,
    matches: List<ResourceMatchResult>,
    favorites: List<FavoriteItem>,
    applicationLogs: List<ApplicationLog>,
    myAuthoredExperiences: List<Experience>,
    collections: List<ThematicCollection>,
    projects: List<Project>,
    incomingInvitations: List<Invitation>,
    sentInvitations: List<Invitation>,
    myNetworks: List<Network>,
    networkSchools: List<NetworkSchool>,
    adminExperiencesQueue: List<Experience>,
    reports: List<ModerationReport>,
    plans: List<SubscriptionPlan>,
    auditLogs: List<AuditLog>,
    onSelectRole: (OrbitaRole) -> Unit,
    onSelectSchool: (String) -> Unit,
    onSelectExperience: (ResourceMatchResult) -> Unit,
    onCreateSchool: (name: String, city: String, state: String, inepCode: String?) -> Unit,
    onCreateUnit: (unitName: String, address: String?, city: String) -> Unit,
    onInviteMember: (email: String, role: String) -> Unit,
    onAcceptInvitation: (Invitation) -> Unit,
    onCreateNetwork: (name: String, networkType: String, region: String?) -> Unit,
    onCreateCollection: (title: String, theme: String, description: String, experienceIds: List<String>, visibility: String) -> Unit,
    onSeedOfficialCatalog: () -> Unit,
    onReviewExperience: (experienceId: String, newStatus: String, notes: String) -> Unit,
    onResolveReport: (reportId: String, newStatus: String) -> Unit
) {
    val availableRoles = remember(isPleiadesAdmin) {
        OrbitaRole.entries.filter { it != OrbitaRole.ADMIN_PLEIADES || isPleiadesAdmin }
    }

    var showCreateSchoolDialog by remember { mutableStateOf(false) }
    var showCreateUnitDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var showCreateNetworkDialog by remember { mutableStateOf(false) }
    var showCreateCollectionDialog by remember { mutableStateOf(false) }
    var reviewTargetExperience by remember { mutableStateOf<Experience?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OrbitaSectionHeader(
                title = "Perfis & Espaços Institucionais",
                subtitle = "Alterne entre seu papel pedagógico e suas escolas ou redes vinculadas"
            )
        }

        // Role Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableRoles) { role ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = { onSelectRole(role) },
                        label = { Text(role.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PleiadesBlack,
                            selectedLabelColor = PleiadesOrangeHover
                        ),
                        modifier = Modifier.testTag("role_chip_${role.key}")
                    )
                }
            }
        }

        // Multi-School Context Selector
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Vínculo Escolar Ativo", style = MaterialTheme.typography.titleSmall)
                        }
                        TextButton(
                            onClick = { showCreateSchoolDialog = true },
                            modifier = Modifier.testTag("role_hub_new_school_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nova Escola")
                        }
                    }

                    if (schools.isEmpty()) {
                        Text(
                            text = "Nenhuma escola selecionada. Você opera em modo autônomo ou pode cadastrar sua escola para ativar o inventário institucional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(schools, key = { it.id }) { school ->
                                FilterChip(
                                    selected = activeSchool?.id == school.id,
                                    onClick = { onSelectSchool(school.id) },
                                    label = { Text("${school.name} (${school.city})") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PleiadesOrange,
                                        selectedLabelColor = PleiadesBlack
                                    )
                                )
                            }
                        }
                    }

                    if (memberships.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Seus papéis registrados: " + memberships.joinToString { "${it.schoolName} (${it.role})" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Incoming Invitations Banner (visible in any role when pending)
        val pendingIncoming = incomingInvitations.filter { it.status == "pendente" }
        if (pendingIncoming.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PleiadesInfoSoft),
                    border = BorderStroke(1.dp, PleiadesInfo.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Convites Institucionais Pendentes (${pendingIncoming.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = PleiadesInfo
                        )
                        pendingIncoming.forEach { invite ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(invite.schoolName, style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        text = "Papel: ${invite.role} • Código ${invite.inviteCode}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Button(
                                    onClick = { onAcceptInvitation(invite) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PleiadesBlack,
                                        contentColor = PleiadesOrangeHover
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Aceitar")
                                }
                            }
                        }
                    }
                }
            }
        }

        // ROLE-SPECIFIC CONTENT
        when (selectedRole) {
            OrbitaRole.PROFESSOR -> {
                item {
                    val readyCount = matches.count { it.status == ResourceMatchStatus.READY_WITH_SCHOOL_RESOURCES }
                    RoleSummaryBanner(
                        title = "Minha Órbita Docente",
                        subtitle = "Acompanhe favoritos, registros privados de aplicação e propostas enviadas à curadoria.",
                        metrics = listOf(
                            "Favoritas" to favorites.size.toString(),
                            "Aplicações" to applicationLogs.size.toString(),
                            "Prontas p/ escola" to readyCount.toString()
                        )
                    )
                }

                item {
                    PrivacyGuaranteeCard(
                        text = "Privacidade Docente: seus registros de aplicação, adaptações e reflexões são estritamente privados e nunca visíveis a gestores ou coordenadores."
                    )
                }

                item {
                    OrbitaSectionHeader(
                        title = "Experiências Favoritas (${favorites.size})",
                        subtitle = "Acesso rápido às práticas que você salvou"
                    )
                }

                if (favorites.isEmpty()) {
                    item {
                        OrbitaEmptyState(
                            title = "Nenhum favorito salvo ainda",
                            subtitle = "Toque no ícone de marcador em qualquer experiência para salvá-la na sua Órbita."
                        )
                    }
                } else {
                    items(favorites, key = { it.id }) { fav ->
                        val match = matches.firstOrNull { it.experience.id == fav.experienceId }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = match != null) {
                                    match?.let(onSelectExperience)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(fav.experienceTitle, style = MaterialTheme.typography.titleSmall)
                                    if (match != null) {
                                        Text(
                                            text = "${match.experience.stage} • ${match.status.label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    OrbitaSectionHeader(
                        title = "Registros Privados de Aplicação (${applicationLogs.size})",
                        subtitle = "Histórico pessoal de adaptações e evidências em sala"
                    )
                }

                if (applicationLogs.isEmpty()) {
                    item {
                        OrbitaEmptyState(
                            title = "Sem aplicações registradas",
                            subtitle = "Abra qualquer experiência e toque em 'Registrar Aplicação' para guardar suas adaptações."
                        )
                    }
                } else {
                    items(applicationLogs, key = { it.id }) { log ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(log.experienceTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Turma: ${log.classGroupLabel} • Data: ${log.appliedDateLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                if (log.adaptationNotes.isNotBlank()) {
                                    Text("Adaptações: ${log.adaptationNotes}", style = MaterialTheme.typography.bodySmall)
                                }
                                if (log.reflectionNotes.isNotBlank()) {
                                    Text("Reflexão: ${log.reflectionNotes}", style = MaterialTheme.typography.bodySmall)
                                }
                                if (log.evidencesSummary.isNotBlank()) {
                                    Text("Evidências: ${log.evidencesSummary}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                if (myAuthoredExperiences.isNotEmpty()) {
                    item {
                        OrbitaSectionHeader(
                            title = "Minhas Propostas (${myAuthoredExperiences.size})",
                            subtitle = "Rascunhos e envios para curadoria Pleiades"
                        )
                    }
                    items(myAuthoredExperiences, key = { it.id }) { exp ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(exp.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Status editorial: ${exp.editorialStatus}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                if (!exp.reviewNotes.isNullOrBlank()) {
                                    Text(
                                        text = "Notas da curadoria: ${exp.reviewNotes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PleiadesWarning
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OrbitaRole.COORDENADOR -> {
                item {
                    RoleSummaryBanner(
                        title = "Coordenação Pedagógica",
                        subtitle = "Organize coleções temáticas, acompanhe projetos compartilhados e apoie o planejamento interdisciplinar.",
                        metrics = listOf(
                            "Coleções" to collections.size.toString(),
                            "Projetos" to projects.size.toString(),
                            "Recursos" to resources.size.toString()
                        )
                    )
                }

                item {
                    PrivacyGuaranteeCard(
                        text = "Ética e LGPD: a coordenação visualiza apenas coleções, projetos compartilhados e contagens agregadas de recursos — sem acesso a reflexões privadas ou ranking individual de docentes."
                    )
                }

                item {
                    OrbitaSectionHeader(
                        title = "Coleções Temáticas & Trilhas",
                        subtitle = "Pensamento Computacional, Cultura Maker, Inclusão e mais",
                        trailing = {
                            Button(
                                onClick = { showCreateCollectionDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack),
                                modifier = Modifier.testTag("create_collection_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Nova Coleção")
                            }
                        }
                    )
                }

                items(collections, key = { it.id.ifBlank { it.title } }) { col ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(col.theme, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${col.experienceIds.size} experiências • ${col.visibility}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(col.title, style = MaterialTheme.typography.titleMedium)
                            Text(col.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            OrbitaRole.GESTOR_ESCOLAR -> {
                item {
                    RoleSummaryBanner(
                        title = "Gestão Escolar",
                        subtitle = activeSchool?.let { "${it.name} • ${it.city}/${it.state} • Plano ${it.planTier}" }
                            ?: "Cadastre uma escola para estruturar unidades, inventário e convites de equipe.",
                        metrics = listOf(
                            "Unidades" to units.size.toString(),
                            "Recursos" to resources.size.toString(),
                            "Convites" to sentInvitations.size.toString()
                        )
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCreateUnitDialog = true },
                            enabled = activeSchool != null,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("add_unit_button")
                        ) {
                            Icon(Icons.Filled.Apartment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nova Unidade")
                        }
                        Button(
                            onClick = { showInviteDialog = true },
                            enabled = activeSchool != null,
                            colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("invite_member_button")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Convidar Equipe")
                        }
                    }
                }

                item {
                    OrbitaSectionHeader(
                        title = "Unidades Escolares (${units.size})",
                        subtitle = "Espaços físicos e anexos com inventário próprio"
                    )
                }

                if (units.isEmpty()) {
                    item {
                        OrbitaEmptyState(
                            title = "Nenhuma unidade ativa",
                            subtitle = "Cadastre sua escola acima para criar automaticamente a Unidade Sede e novas unidades."
                        )
                    }
                } else {
                    items(units, key = { it.id }) { unit ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(unit.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = listOfNotNull(unit.address, unit.city).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    OrbitaSectionHeader(
                        title = "Convites Enviados (${sentInvitations.size})",
                        subtitle = "Compartilhe o código gerado para vinculação segura por e-mail Google"
                    )
                }

                if (sentInvitations.isEmpty()) {
                    item {
                        OrbitaEmptyState(
                            title = "Nenhum convite enviado",
                            subtitle = "Convide professores e coordenadores pelo e-mail institucional ou Google."
                        )
                    }
                } else {
                    items(sentInvitations, key = { it.id }) { inv ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(inv.invitedEmail, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${inv.schoolName} • Papel: ${inv.role}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = if (inv.status == "aceito") PleiadesSuccessSoft else PleiadesWarningSoft,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${inv.inviteCode} • ${inv.status}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (inv.status == "aceito") PleiadesSuccess else PleiadesWarning,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OrbitaRole.GESTOR_REDE -> {
                item {
                    RoleSummaryBanner(
                        title = "Gestão de Rede de Ensino",
                        subtitle = "Governança multiunidade com isolamento seguro entre redes municipais, estaduais ou privadas.",
                        metrics = listOf(
                            "Redes" to myNetworks.size.toString(),
                            "Escolas" to networkSchools.size.toString(),
                            "Recursos" to networkSchools.sumOf { it.resourceCount }.toString()
                        )
                    )
                }

                item {
                    Button(
                        onClick = { showCreateNetworkDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("create_network_button")
                    ) {
                        Icon(Icons.Filled.DomainAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cadastrar Nova Rede de Ensino")
                    }
                }

                if (myNetworks.isEmpty()) {
                    item {
                        OrbitaEmptyState(
                            title = "Nenhuma rede vinculada",
                            subtitle = "Crie uma rede de ensino para consolidar indicadores agregados das escolas participantes."
                        )
                    }
                } else {
                    items(myNetworks, key = { it.id }) { net ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(net.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Tipo: ${net.networkType} • Região: ${net.region ?: "Não informada"} • Escolas: ${net.schoolCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (networkSchools.isNotEmpty()) {
                    item {
                        OrbitaSectionHeader(
                            title = "Indicadores Consolidados da Rede",
                            subtitle = "Visão agregada por unidade escolar (sem exposição de dados individuais)"
                        )
                    }
                    items(networkSchools, key = { it.id }) { ns ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(ns.schoolName, style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Unidades: ${ns.unitCount} • Recursos: ${ns.resourceCount} • Aplicações: ${ns.appliedCount} • Projetos: ${ns.projectCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            OrbitaRole.ADMIN_PLEIADES -> {
                item {
                    RoleSummaryBanner(
                        title = "Administração & Curadoria Pleiades",
                        subtitle = "Sincronize a base oficial BNCC, aprove experiências, modere denúncias e audite operações críticas.",
                        metrics = listOf(
                            "Fila Curadoria" to adminExperiencesQueue.count { it.editorialStatus == "em_revisao" }.toString(),
                            "Denúncias" to reports.count { it.status == "pendente" }.toString(),
                            "Auditoria" to auditLogs.size.toString()
                        )
                    )
                }

                item {
                    Button(
                        onClick = onSeedOfficialCatalog,
                        colors = ButtonDefaults.buttonColors(containerColor = PleiadesBlack, contentColor = PleiadesOrangeHover),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("admin_seed_catalog_button")
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sincronizar Base Oficial BNCC & Experiências no Firestore")
                    }
                }

                item {
                    OrbitaSectionHeader(
                        title = "Curadoria Editorial (${adminExperiencesQueue.size})",
                        subtitle = "Toque em Revisar para publicar, solicitar correção ou arquivar"
                    )
                }

                items(adminExperiencesQueue, key = { it.id }) { exp ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exp.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Autor: ${exp.authorName} • Status: ${exp.editorialStatus}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { reviewTargetExperience = exp }) {
                                Text("Revisar")
                            }
                        }
                    }
                }

                item {
                    OrbitaSectionHeader(
                        title = "Moderação de Denúncias (${reports.size})",
                        subtitle = "Segurança da comunidade e proteção LGPD"
                    )
                }

                if (reports.isEmpty()) {
                    item {
                        OrbitaEmptyState(
                            title = "Nenhuma denúncia pendente",
                            subtitle = "A comunidade está em conformidade com as diretrizes Pleiades."
                        )
                    }
                } else {
                    items(reports, key = { it.id }) { rep ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = PleiadesWarning, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${rep.reason} (${rep.status})", style = MaterialTheme.typography.titleSmall)
                                }
                                if (rep.details.isNotBlank()) {
                                    Text(rep.details, style = MaterialTheme.typography.bodySmall)
                                }
                                if (rep.status == "pendente" || rep.status == "em_analise") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onResolveReport(rep.id, "resolvido") },
                                            colors = ButtonDefaults.buttonColors(containerColor = PleiadesSuccess, contentColor = PleiadesWhite)
                                        ) { Text("Resolver") }
                                        OutlinedButton(onClick = { onResolveReport(rep.id, "descartado") }) {
                                            Text("Descartar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    OrbitaSectionHeader(
                        title = "Planos & Logs de Auditoria",
                        subtitle = "${plans.size} planos cadastrados • ${auditLogs.size} eventos registrados"
                    )
                }

                items(auditLogs.take(10), key = { it.id }) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${log.action} • ${log.targetType}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                            Text(log.summary, style = MaterialTheme.typography.bodySmall)
                            Text(log.actorEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showCreateSchoolDialog) {
        RoleHubCreateSchoolDialog(
            onDismiss = { showCreateSchoolDialog = false },
            onCreate = { name, city, state, inep ->
                onCreateSchool(name, city, state, inep)
                showCreateSchoolDialog = false
            }
        )
    }

    if (showCreateUnitDialog) {
        CreateUnitDialog(
            defaultCity = activeSchool?.city.orEmpty(),
            onDismiss = { showCreateUnitDialog = false },
            onCreate = { name, address, city ->
                onCreateUnit(name, address, city)
                showCreateUnitDialog = false
            }
        )
    }

    if (showInviteDialog) {
        InviteMemberDialog(
            onDismiss = { showInviteDialog = false },
            onSend = { email, role ->
                onInviteMember(email, role)
                showInviteDialog = false
            }
        )
    }

    if (showCreateNetworkDialog) {
        CreateNetworkDialog(
            onDismiss = { showCreateNetworkDialog = false },
            onCreate = { name, type, region ->
                onCreateNetwork(name, type, region)
                showCreateNetworkDialog = false
            }
        )
    }

    if (showCreateCollectionDialog) {
        CreateCollectionDialog(
            experiences = matches.map { it.experience },
            onDismiss = { showCreateCollectionDialog = false },
            onCreate = { title, theme, desc, expIds, vis ->
                onCreateCollection(title, theme, desc, expIds, vis)
                showCreateCollectionDialog = false
            }
        )
    }

    reviewTargetExperience?.let { targetExp ->
        ReviewExperienceDialog(
            experience = targetExp,
            onDismiss = { reviewTargetExperience = null },
            onSubmitReview = { status, notes ->
                onReviewExperience(targetExp.id, status, notes)
                reviewTargetExperience = null
            }
        )
    }
}

@Composable
private fun RoleSummaryBanner(
    title: String,
    subtitle: String,
    metrics: List<Pair<String, String>>
) {
    Surface(
        color = PleiadesBlack,
        contentColor = PleiadesWhite,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge.copy(color = PleiadesOrange, fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFD5D4CE)))
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                metrics.forEach { (label, value) ->
                    Surface(
                        color = PleiadesGraphite,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(value, style = MaterialTheme.typography.titleLarge.copy(color = PleiadesOrangeHover, fontWeight = FontWeight.Bold))
                            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = PleiadesWhite))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyGuaranteeCard(text: String) {
    Surface(
        color = PleiadesSuccessSoft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PleiadesSuccess.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = PleiadesSuccess, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = PleiadesSuccess)
        }
    }
}

@Composable
private fun RoleHubCreateSchoolDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("SP") }
    var inep by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cadastrar Nova Escola") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da escola *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Município *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("UF *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = inep, onValueChange = { inep = it }, label = { Text("Código INEP (opcional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, city, state, inep.ifBlank { null }) },
                enabled = name.trim().length >= 2 && city.trim().length >= 2 && state.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Cadastrar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CreateUnitDialog(
    defaultCity: String,
    onDismiss: () -> Unit,
    onCreate: (String, String?, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(defaultCity) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova Unidade Escolar") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da unidade *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Endereço (opcional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Município *") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, address.ifBlank { null }, city) },
                enabled = name.trim().length >= 2 && city.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Criar Unidade") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InviteMemberDialog(
    onDismiss: () -> Unit,
    onSend: (String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("professor") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Convidar Membro da Equipe") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail Google do educador *") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Papel na escola:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("professor" to "Professor", "coordenador" to "Coordenação", "gestor_escolar" to "Gestor Escolar").forEach { (key, label) ->
                        FilterChip(
                            selected = role == key,
                            onClick = { role = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSend(email, role) },
                enabled = email.contains("@") && email.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Gerar Convite") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateNetworkDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var networkType by remember { mutableStateOf("municipal") }
    var region by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova Rede de Ensino") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da rede *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Região / Secretaria (opcional)") }, modifier = Modifier.fillMaxWidth())
                Text("Tipo de rede:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("municipal", "estadual", "privada", "comunitaria").forEach { type ->
                        FilterChip(selected = networkType == type, onClick = { networkType = type }, label = { Text(type) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, networkType, region.ifBlank { null }) },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Criar Rede") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateCollectionDialog(
    experiences: List<Experience>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, List<String>, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var theme by remember { mutableStateOf("Pensamento Computacional") }
    var description by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf("institucional") }
    val selectedExpIds = remember { mutableStateListOf<String>() }

    val themes = listOf(
        "Pensamento Computacional",
        "Cultura Maker",
        "Inclusão",
        "Educação Ambiental",
        "Matemática Aplicada",
        "Cultura Digital",
        "Interdisciplinaridade"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova Coleção Temática") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título da coleção *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descrição pedagógica") }, modifier = Modifier.fillMaxWidth())
                Text("Tema:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    themes.forEach { t ->
                        FilterChip(selected = theme == t, onClick = { theme = t }, label = { Text(t) })
                    }
                }
                Text("Visibilidade:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("institucional", "publica").forEach { v ->
                        FilterChip(selected = visibility == v, onClick = { visibility = v }, label = { Text(v) })
                    }
                }
                if (experiences.isNotEmpty()) {
                    Text("Experiências na trilha:", style = MaterialTheme.typography.labelMedium)
                    experiences.take(6).forEach { exp ->
                        val checked = exp.id in selectedExpIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedExpIds.remove(exp.id) else selectedExpIds.add(exp.id)
                                }
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedExpIds.add(exp.id) else selectedExpIds.remove(exp.id)
                                }
                            )
                            Text(exp.title, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, theme, description, selectedExpIds.toList(), visibility) },
                enabled = title.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Salvar Coleção") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewExperienceDialog(
    experience: Experience,
    onDismiss: () -> Unit,
    onSubmitReview: (String, String) -> Unit
) {
    var status by remember { mutableStateOf("publicada") }
    var notes by remember { mutableStateOf(experience.reviewNotes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Curadoria: ${experience.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Status atual: ${experience.editorialStatus}", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("publicada", "aprovada", "correcao_solicitada", "arquivada").forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) })
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Parecer / notas da curadoria") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitReview(status, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack)
            ) { Text("Atualizar Status") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
