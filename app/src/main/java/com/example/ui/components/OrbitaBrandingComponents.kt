package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.OrbitaRole
import com.example.data.model.ResourceMatchStatus
import com.example.data.model.School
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
import kotlin.math.min

@Composable
fun PleiadesOrbitalCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.85f, h * 0.35f)
        val baseRadius = min(w, h) * 0.42f

        // Subtle orbital rings
        listOf(0.65f, 1.0f, 1.38f).forEachIndexed { idx, factor ->
            drawCircle(
                color = PleiadesOrange.copy(alpha = 0.18f - (idx * 0.04f)),
                radius = baseRadius * factor,
                center = center,
                style = Stroke(width = 1.6f, cap = StrokeCap.Round)
            )
        }

        // Geometric Pleiades circuit accent line (inspired by official shirt)
        val linePath = Path().apply {
            moveTo(0f, h * 0.88f)
            lineTo(w * 0.24f, h * 0.56f)
            lineTo(w * 0.42f, h * 0.56f)
        }
        drawPath(
            path = linePath,
            color = PleiadesOrange.copy(alpha = 0.25f),
            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
        )

        // 4-point Pleiades stars
        val starPoints = listOf(
            Offset(w * 0.14f, h * 0.24f) to 7f,
            Offset(w * 0.72f, h * 0.16f) to 5f,
            Offset(w * 0.90f, h * 0.78f) to 8f,
            Offset(w * 0.54f, h * 0.28f) to 4f
        )
        starPoints.forEach { (pos, r) ->
            val star = Path().apply {
                moveTo(pos.x, pos.y - r)
                quadraticTo(pos.x, pos.y, pos.x + r, pos.y)
                quadraticTo(pos.x, pos.y, pos.x, pos.y + r)
                quadraticTo(pos.x, pos.y, pos.x - r, pos.y)
                quadraticTo(pos.x, pos.y, pos.x, pos.y - r)
                close()
            }
            drawPath(star, color = PleiadesOrange.copy(alpha = 0.75f))
        }
    }
}

@Composable
fun OrbitaTopHeader(
    activeRole: OrbitaRole,
    activeSchool: School?,
    unreadNotifications: Int,
    onRoleOrSchoolClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PleiadesBlack,
        contentColor = PleiadesWhite,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            PleiadesOrbitalCanvas(
                modifier = Modifier
                    .matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.pleiades_mascot),
                            contentDescription = "Logotipo Pleiades Órbita",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "PLEIADES",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PleiadesOrange
                                    ),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ÓRBITA",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PleiadesWhite
                                    ),
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = activeSchool?.name ?: "Modo Professor Independente",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFD5D4CE)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = PleiadesGraphite,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, PleiadesOrange.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onRoleOrSchoolClick)
                                .testTag("header_role_pill")
                        ) {
                            Text(
                                text = activeRole.shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PleiadesOrangeHover,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                maxLines = 1
                            )
                        }

                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifications > 0) {
                                        Badge(containerColor = PleiadesOrange, contentColor = PleiadesBlack) {
                                            Text(unreadNotifications.coerceAtMost(99).toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Central de notificações",
                                    tint = PleiadesWhite
                                )
                            }
                        }

                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Perfil, LGPD e Portal Institucional",
                                tint = PleiadesWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BnccCodeChip(
    code: String,
    isComputing: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isComputing) PleiadesBlack else MaterialTheme.colorScheme.secondaryContainer
    val textColor = if (isComputing) PleiadesOrangeHover else MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = if (isComputing) BorderStroke(1.dp, PleiadesOrange.copy(alpha = 0.6f)) else null,
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall.copy(
                color = textColor,
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ResourceMatchPill(
    status: ResourceMatchStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (status) {
        ResourceMatchStatus.READY_WITH_SCHOOL_RESOURCES ->
            Triple(PleiadesSuccessSoft, PleiadesSuccess, Icons.Filled.CheckCircle)
        ResourceMatchStatus.READY_WITH_ALTERNATIVES ->
            Triple(PleiadesInfoSoft, PleiadesInfo, Icons.Outlined.AutoAwesome)
        ResourceMatchStatus.MISSING_RESOURCES ->
            Triple(PleiadesWarningSoft, PleiadesWarning, Icons.Outlined.Info)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = fg,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
fun OrbitaEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Radar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(14.dp))
                action()
            }
        }
    }
}

@Composable
fun OrbitaSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}
