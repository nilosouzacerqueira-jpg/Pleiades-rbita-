package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.remote.AuthManager
import com.example.data.seed.PleiadesOfficialCatalog
import com.example.ui.components.BnccCodeChip
import com.example.ui.components.PleiadesOrbitalCanvas
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesGraphite
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesOrangeHover
import com.example.ui.theme.PleiadesWhite

private enum class InstitutionalPage(val label: String) {
    INICIO("Início"),
    SOBRE("Sobre a Pleiades"),
    COMO_FUNCIONA("Como funciona"),
    PROFESSORES("Para professores"),
    ESCOLAS("Para escolas"),
    REDES("Para redes"),
    PLANOS("Planos"),
    CONTATO("Contato"),
    TERMOS_LGPD("Termos & Privacidade")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisitorPortalAndAuthScreen(
    onAuthSuccess: () -> Unit,
    isAuthenticatedPreview: Boolean = false,
    onClosePreview: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var selectedPage by remember { mutableStateOf(InstitutionalPage.INICIO) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                // Hero Pleiades Órbita
                Surface(
                    color = PleiadesBlack,
                    contentColor = PleiadesWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PleiadesOrbitalCanvas(modifier = Modifier.matchParentSize())
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.pleiades_mascot),
                                        contentDescription = "Mascote oficial Pleiades",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "PLEIADES ÓRBITA",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                color = PleiadesOrange,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = "Modo Visitante & Portal Institucional",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color(0xFFD0CFC8)
                                            )
                                        )
                                    }
                                }
                                if (isAuthenticatedPreview && onClosePreview != null) {
                                    OutlinedButton(
                                        onClick = onClosePreview,
                                        border = BorderStroke(1.dp, PleiadesOrange),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Voltar ao App", color = PleiadesWhite)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "Pleiades Órbita: conectando recursos, pessoas e experiências para transformar possibilidades em aprendizagem.",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = PleiadesWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Não somos um gerador genérico de planos de aula: partimos do inventário real da sua escola para conectar o que existe aos alinhamentos oficiais da BNCC.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color(0xFFD5D4CE)
                                )
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            if (!isAuthenticatedPreview) {
                                Button(
                                    onClick = {
                                        authError = null
                                        isLoading = true
                                        AuthManager.onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                isLoading = false
                                                onAuthSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isLoading = false
                                                authError = msg
                                            },
                                            scope = scope,
                                            onAuthCancelled = { isLoading = false }
                                        )
                                    },
                                    enabled = !isLoading,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PleiadesOrange,
                                        contentColor = PleiadesBlack
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("google_sign_in_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = PleiadesBlack,
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        Icon(Icons.Filled.Login, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Entrar ou Cadastrar com Google",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                                if (authError != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = authError!!,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Institutional Site Navigation Tabs
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(InstitutionalPage.entries) { page ->
                        FilterChip(
                            selected = selectedPage == page,
                            onClick = { selectedPage = page },
                            label = { Text(page.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PleiadesBlack,
                                selectedLabelColor = PleiadesOrangeHover
                            ),
                            modifier = Modifier.testTag("visitor_tab_${page.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    when (selectedPage) {
                        InstitutionalPage.INICIO -> VisitorHomeSection()
                        InstitutionalPage.SOBRE -> InstitutionalDetailCard(
                            title = "Sobre a Pleiades",
                            subtitle = "Exploração, descoberta, tecnologia, criatividade e colaboração educacional",
                            paragraphs = listOf(
                                "A Pleiades nasce com o propósito de aproximar inovação educacional da realidade concreta de cada escola brasileira.",
                                "No Pleiades Órbita, a tecnologia respeita o protagonismo docente e amplia as possibilidades com os materiais, espaços e equipamentos que a escola já possui."
                            ),
                            bullets = listOf(
                                "Arquitetura multi-institucional: participe de múltiplas escolas e redes com papéis distintos.",
                                "Curadoria pedagógica transparente com códigos oficiais da BNCC e BNCC Computação.",
                                "Compromisso integral com a LGPD: nenhum dado pessoal ou sensível de estudantes é coletado."
                            )
                        )
                        InstitutionalPage.COMO_FUNCIONA -> InstitutionalDetailCard(
                            title = "Como o Pleiades Órbita funciona",
                            subtitle = "Do inventário real de recursos à experiência aplicada em sala",
                            paragraphs = listOf(
                                "1. A escola ou educador cadastra os recursos disponíveis no Radar de Recursos (de sucatas e papelaria a micro:bit, Arduino, LEGO e impressoras 3D).",
                                "2. O motor de correspondência cruza os recursos disponíveis com o Catálogo de Experiências — sem nunca sugerir como disponível algo que a escola não possui.",
                                "3. Professores aplicam, registram adaptações privadas, constroem projetos interdisciplinares e compartilham relatos profissionais na Comunidade Pleiades."
                            ),
                            bullets = listOf(
                                "Experiências com recursos da escola",
                                "Experiências com materiais alternativos",
                                "Experiências desplugadas e de baixo custo",
                                "Experiências com tecnologia e acessibilidade"
                            )
                        )
                        InstitutionalPage.PROFESSORES -> InstitutionalDetailCard(
                            title = "Para Professores",
                            subtitle = "Autonomia docente e uso imediato, com ou sem escola vinculada",
                            paragraphs = listOf(
                                "Explore experiências prontas para aplicação com pergunta mobilizadora, desafio, mediação, acessibilidade e evidências de aprendizagem.",
                                "Seus registros privados de aplicação e reflexão pertencem exclusivamente a você."
                            ),
                            bullets = listOf(
                                "Busca por código BNCC, componente, etapa, eixo de Computação e duração",
                                "Favoritos, histórico de aplicações e registro de adaptações",
                                "Criação de projetos interdisciplinares em poucos toques"
                            )
                        )
                        InstitutionalPage.ESCOLAS -> InstitutionalDetailCard(
                            title = "Para Escolas e Coordenações",
                            subtitle = "Visibilidade dos recursos reais e apoio pedagógico colaborativo",
                            paragraphs = listOf(
                                "Coordenações criam coleções temáticas e trilhas; gestores escolares organizam unidades, inventariam laboratórios e convidam equipes.",
                                "O sistema nunca classifica ou ranqueia o desempenho individual de professores."
                            ),
                            bullets = listOf(
                                "Gestão de unidades e estado de conservação dos equipamentos",
                                "Relatórios agregados de utilização de recursos e projetos",
                                "Privacidade garantida aos registros pessoais dos docentes"
                            )
                        )
                        InstitutionalPage.REDES -> InstitutionalDetailCard(
                            title = "Para Redes de Ensino",
                            subtitle = "Governança multiunidade com isolamento seguro entre redes",
                            paragraphs = listOf(
                                "Secretarias municipais, estaduais e grupos educacionais acompanham indicadores consolidados entre unidades, criam coleções institucionais e promovem desafios em rede."
                            ),
                            bullets = listOf(
                                "Comparação de utilização agregada entre escolas e unidades",
                                "Campanhas e projetos compartilhados em rede",
                                "Controle estrito de acesso por unidade autorizada"
                            )
                        )
                        InstitutionalPage.PLANOS -> PlansPreviewSection()
                        InstitutionalPage.CONTATO -> InstitutionalDetailCard(
                            title = "Contato e Demonstração Institucional",
                            subtitle = "Fale com a equipe Pleiades para implantar na sua escola ou rede",
                            paragraphs = listOf(
                                "Solicite uma demonstração guiada para coordenações pedagógicas, escolas e secretarias de educação.",
                                "Canal institucional: contato@pleiades.edu.br | Suporte LGPD e privacidade: privacidade@pleiades.edu.br"
                            ),
                            bullets = listOf(
                                "Implantação assistida do Radar de Recursos",
                                "Modo demonstração imediato ao entrar com sua conta Google",
                                "Sem cobranças automáticas nesta versão"
                            )
                        )
                        InstitutionalPage.TERMOS_LGPD -> InstitutionalDetailCard(
                            title = "Termos de Uso & Política de Privacidade (LGPD)",
                            subtitle = "Minimização de dados e proteção integral de crianças e adolescentes",
                            paragraphs = listOf(
                                "O Pleiades Órbita coleta exclusivamente dados mínimos de perfil profissional do educador/gestor autenticado via Google Sign-In.",
                                "É estritamente proibido inserir nomes, fotos, diagnósticos ou dados pessoais identificáveis de estudantes em relatos, projetos ou publicações da comunidade."
                            ),
                            bullets = listOf(
                                "Autenticação verificada e regras zero-trust no Cloud Firestore",
                                "Exportação de dados pessoais e exclusão de perfil disponíveis nas Configurações",
                                "Nenhum dado educacional é utilizado para perfilamento comercial ou publicidade"
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisitorHomeSection() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Três pilares da plataforma",
            style = MaterialTheme.typography.titleLarge
        )
        PillarCard(
            icon = Icons.Filled.Explore,
            title = "Descobrir experiências",
            body = "Catálogo estruturado com pergunta mobilizadora, desafio, adaptações de acessibilidade e habilidades oficiais da BNCC e BNCC Computação."
        )
        PillarCard(
            icon = Icons.Filled.Radar,
            title = "Conectar recursos",
            body = "Radar de Recursos que cruza o inventário real de cada unidade escolar com experiências aplicáveis agora — inclusive desplugadas e de baixo custo."
        )
        PillarCard(
            icon = Icons.Filled.Groups,
            title = "Compartilhar possibilidades",
            body = "Projetos interdisciplinares e comunidade profissional de educadores para trocar adaptações reais sem expor dados de estudantes."
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Amostra do Catálogo Oficial",
            style = MaterialTheme.typography.titleLarge
        )
        PleiadesOfficialCatalog.officialExperiences.take(2).forEach { exp ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${exp.stage} • ${exp.durationMinutes} min • ${exp.modality}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = exp.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = exp.mobilizingQuestion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
    }
}

@Composable
private fun PillarCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = PleiadesBlack,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = PleiadesOrange)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InstitutionalDetailCard(
    title: String,
    subtitle: String,
    paragraphs: List<String>,
    bullets: List<String>
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(modifier = Modifier.height(12.dp))
            paragraphs.forEach { p ->
                Text(
                    text = p,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            bullets.forEach { b ->
                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = b,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun PlansPreviewSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Planos Pleiades Órbita",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Estrutura modular pronta para operação demonstrativa e implantação institucional.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        PleiadesOfficialCatalog.officialPlans.forEach { plan ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (plan.code == "orbita_escola") PleiadesGraphite else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (plan.code == "orbita_escola") PleiadesOrange else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                val dark = plan.code == "orbita_escola"
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = plan.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = if (dark) PleiadesOrange else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Até ${plan.maxUsers} usuários • ${plan.maxUnits} unid.",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (dark) Color(0xFFD5D4CE) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${plan.priceLabel} (${plan.billingPeriod})",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (dark) PleiadesWhite else MaterialTheme.colorScheme.tertiary
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    plan.features.forEach { feat ->
                        Text(
                            text = "• $feat",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (dark) Color(0xFFE6E5DF) else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
