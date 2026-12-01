package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.NotificationItem
import com.example.data.model.UserProfile
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesSuccess
import com.example.ui.theme.PleiadesSuccessSoft

@Composable
fun NotificationsDialog(
    notifications: List<NotificationItem>,
    profile: UserProfile?,
    onMarkRead: (String) -> Unit,
    onSavePreferences: (
        displayName: String,
        areaOfPractice: String,
        city: String?,
        state: String?,
        notifyInvites: Boolean,
        notifyComments: Boolean,
        notifyProjects: Boolean,
        notifyCuratorship: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var notifyInvites by remember(profile) { mutableStateOf(profile?.notifyInvites ?: true) }
    var notifyComments by remember(profile) { mutableStateOf(profile?.notifyComments ?: true) }
    var notifyProjects by remember(profile) { mutableStateOf(profile?.notifyProjects ?: true) }
    var notifyCuratorship by remember(profile) { mutableStateOf(profile?.notifyCuratorship ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Central de Notificações")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (notifications.isEmpty()) {
                    Text(
                        text = "Sem notificações no momento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    notifications.take(12).forEach { item ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!item.read && item.id.isNotBlank()) onMarkRead(item.id)
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${item.category.uppercase()} • ${if (item.read) "Lida" else "Nova"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Text(item.title, style = MaterialTheme.typography.titleSmall)
                                Text(item.body, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text("Preferências de Alerta", style = MaterialTheme.typography.titleSmall)
                PreferenceToggleRow("Convites institucionais", notifyInvites) { notifyInvites = it }
                PreferenceToggleRow("Comentários na Comunidade", notifyComments) { notifyComments = it }
                PreferenceToggleRow("Andamento de projetos", notifyProjects) { notifyProjects = it }
                PreferenceToggleRow("Curadoria editorial", notifyCuratorship) { notifyCuratorship = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeName = profile?.displayName?.takeIf { it.length >= 2 } ?: "Educador(a) Pleiades"
                    val safeArea = profile?.areaOfPractice.orEmpty().ifBlank { "Educação Básica" }
                    onSavePreferences(
                        safeName,
                        safeArea,
                        profile?.city,
                        profile?.state,
                        notifyInvites,
                        notifyComments,
                        notifyProjects,
                        notifyCuratorship
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack),
                modifier = Modifier.testTag("save_notification_prefs_button")
            ) { Text("Salvar Preferências") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fechar") }
        }
    )
}

@Composable
private fun PreferenceToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ProfileAndLgpdDialog(
    profile: UserProfile?,
    userEmail: String,
    isPleiadesAdmin: Boolean,
    onSaveProfile: (
        displayName: String,
        areaOfPractice: String,
        city: String?,
        state: String?,
        notifyInvites: Boolean,
        notifyComments: Boolean,
        notifyProjects: Boolean,
        notifyCuratorship: Boolean
    ) -> Unit,
    onOpenInstitutionalPortal: () -> Unit,
    onBuildLgpdSummary: () -> String,
    onDeleteProfileData: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var displayName by remember(profile) { mutableStateOf(profile?.displayName.orEmpty().ifBlank { "Educador(a)" }) }
    var area by remember(profile) { mutableStateOf(profile?.areaOfPractice.orEmpty().ifBlank { "Educação Básica" }) }
    var city by remember(profile) { mutableStateOf(profile?.city.orEmpty()) }
    var state by remember(profile) { mutableStateOf(profile?.state.orEmpty()) }
    var lgpdPreview by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Perfil, LGPD & Conta") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = PleiadesSuccessSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = PleiadesSuccess, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPleiadesAdmin) "Conta Google verificada • Administrador(a) Pleiades\n$userEmail"
                            else "Conta Google autenticada\n$userEmail",
                            style = MaterialTheme.typography.bodySmall,
                            color = PleiadesSuccess
                        )
                    }
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Nome de exibição *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("Área de atuação") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Município") },
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text("UF") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = {
                        onSaveProfile(
                            displayName,
                            area,
                            city.ifBlank { null },
                            state.ifBlank { null },
                            profile?.notifyInvites ?: true,
                            profile?.notifyComments ?: true,
                            profile?.notifyProjects ?: true,
                            profile?.notifyCuratorship ?: true
                        )
                    },
                    enabled = displayName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = PleiadesOrange, contentColor = PleiadesBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("save_profile_button")
                ) {
                    Text("Salvar Alterações do Perfil", fontWeight = FontWeight.Bold)
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenInstitutionalPortal()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("open_institutional_portal_button")
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver Portal Institucional & Planos")
                }

                OutlinedButton(
                    onClick = { lgpdPreview = onBuildLgpdSummary() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("export_lgpd_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar Meus Dados (LGPD)")
                }

                lgpdPreview?.let { summary ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(summary, style = MaterialTheme.typography.bodySmall)
                            TextButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Exportação LGPD — Pleiades Órbita")
                                        putExtra(Intent.EXTRA_TEXT, summary)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Compartilhar exportação LGPD"))
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Compartilhar / Salvar arquivo de texto")
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("delete_profile_lgpd_button")
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Excluir Dados do Perfil (LGPD)")
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onSignOut()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sair da Conta Google")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fechar") }
        }
    )

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Confirmar exclusão de perfil") },
            text = {
                Text("Seus dados cadastrais de perfil serão removidos do Cloud Firestore e sua sessão será encerrada em seguida. Deseja continuar?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDismiss()
                        onDeleteProfileData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Confirmar Exclusão") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
            }
        )
    }
}
