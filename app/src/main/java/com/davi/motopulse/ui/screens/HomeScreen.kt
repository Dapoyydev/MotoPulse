package com.davi.motopulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davi.motopulse.logic.ComponentAssessment
import com.davi.motopulse.logic.formatKm
import com.davi.motopulse.model.AppData
import com.davi.motopulse.model.ComponentStatus
import com.davi.motopulse.ui.components.AnimatedCard
import com.davi.motopulse.ui.components.ComponentCard
import com.davi.motopulse.ui.components.SectionHeader
import com.davi.motopulse.ui.components.StaggeredEntrance
import com.davi.motopulse.ui.theme.Motion
import com.davi.motopulse.ui.theme.Tokens

@Composable
fun HomeScreen(
    data: AppData,
    assessments: List<ComponentAssessment>,
    healthScore: Int?,
    reduceMotion: Boolean,
    haptic: Boolean,
    onUpdateOdometer: () -> Unit,
    onOpenComponents: () -> Unit,
    onOpenKirian: () -> Unit,
    onComponentClick: (ComponentAssessment) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val parallax by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                (listState.firstVisibleItemScrollOffset / 3f).coerceAtMost(48f)
            } else 48f
        }
    }
    val urgent = assessments.filter {
        it.status == ComponentStatus.LEWAT || it.status == ComponentStatus.SIAP
    }
    val nextUp = assessments.take(3)
    val recordedCount = assessments.count { it.isRecorded }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Tokens.SpaceL),
        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
    ) {
        item(key = "hero") {
            StaggeredEntrance(index = 0, reduceMotion = reduceMotion) {
                HeroCard(
                    data = data,
                    healthScore = healthScore,
                    recordedCount = recordedCount,
                    totalCount = assessments.size,
                    parallax = if (reduceMotion) 0f else parallax,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    onUpdateOdometer = onUpdateOdometer
                )
            }
        }

        item(key = "reminder") {
            StaggeredEntrance(index = 1, reduceMotion = reduceMotion) {
                AnimatedContent(
                    targetState = urgent.size,
                    transitionSpec = {
                        fadeIn(Motion.microTween(reduceMotion)) togetherWith
                            fadeOut(Motion.microTween(reduceMotion))
                    },
                    label = "reminderCount"
                ) { count ->
                    ReminderCard(
                        urgentCount = count,
                        overdueCount = urgent.count { it.status == ComponentStatus.LEWAT },
                        reduceMotion = reduceMotion,
                        haptic = haptic,
                        onClick = onOpenComponents
                    )
                }
            }
        }

        item(key = "nextHeader") {
            StaggeredEntrance(index = 2, reduceMotion = reduceMotion) {
                SectionHeader(
                    title = "Paling mendesak",
                    actionLabel = "Lihat semua",
                    onAction = onOpenComponents
                )
            }
        }

        if (nextUp.isEmpty()) {
            item(key = "nextEmpty") {
                Text(
                    "Belum ada komponen. Tambahkan komponen lewat tombol + di kanan bawah.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            itemsIndexed(nextUp, key = { _, a -> a.component.id }) { index, assessment ->
                StaggeredEntrance(index = index + 3, reduceMotion = reduceMotion) {
                    ComponentCard(
                        assessment = assessment,
                        reduceMotion = reduceMotion,
                        haptic = haptic,
                        onClick = { onComponentClick(assessment) }
                    )
                }
            }
        }

        item(key = "kirian") {
            StaggeredEntrance(index = 6, reduceMotion = reduceMotion) {
                AnimatedCard(
                    onClick = onOpenKirian,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Column(modifier = Modifier.padding(Tokens.SpaceL)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Speed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(Modifier.size(Tokens.SpaceS))
                            Text(
                                "Racikan kirian",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Spacer(Modifier.height(Tokens.SpaceS))
                        Text(
                            "Roller ${data.kirian.roller} · Per CVT ${data.kirian.cvtSpring} · " +
                                "Per sentri ${data.kirian.clutchSpring}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            "Pulley ${data.kirian.pulley} · ${data.kirian.clutchBell}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
        item(key = "bottomSpace") { Spacer(Modifier.height(88.dp)) }
    }
}

@Composable
private fun HeroCard(
    data: AppData,
    healthScore: Int?,
    recordedCount: Int,
    totalCount: Int,
    parallax: Float,
    reduceMotion: Boolean,
    haptic: Boolean,
    onUpdateOdometer: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    colors = listOf(scheme.primaryContainer, scheme.secondaryContainer)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = scheme.primary.copy(alpha = 0.14f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.92f, size.height * 0.05f + parallax)
            )
            drawCircle(
                color = scheme.tertiary.copy(alpha = 0.16f),
                radius = size.minDimension * 0.34f,
                center = Offset(size.width * 0.78f, size.height * 0.95f + parallax * 0.6f)
            )
        }
        Column(
            modifier = Modifier
                .padding(Tokens.SpaceXl)
                .graphicsLayer { translationY = parallax * 0.35f }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = scheme.surface.copy(alpha = 0.65f),
                    contentColor = scheme.onPrimaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.TwoWheeler,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(Modifier.size(Tokens.SpaceM))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${data.motorcycle.name} ${data.motorcycle.year}",
                        style = MaterialTheme.typography.titleLarge,
                        color = scheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (data.motorcycle.plate.isBlank()) {
                            "Plat belum diisi"
                        } else {
                            data.motorcycle.plate
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        healthScore?.toString() ?: "—",
                        style = MaterialTheme.typography.displaySmall,
                        color = scheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "skor sehat",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(Modifier.height(Tokens.SpaceL))
            Text(
                if (data.motorcycle.odometerSet) {
                    formatKm(data.motorcycle.odometerKm)
                } else {
                    "Odometer belum diisi"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = scheme.onPrimaryContainer
            )
            Text(
                "$recordedCount dari $totalCount komponen sudah punya catatan servis terakhir.",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onPrimaryContainer.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(Tokens.SpaceL))
            Button(onClick = onUpdateOdometer) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(Tokens.SpaceS))
                Text(if (data.motorcycle.odometerSet) "Update odometer" else "Isi odometer")
            }
        }
    }
}

@Composable
private fun ReminderCard(
    urgentCount: Int,
    overdueCount: Int,
    reduceMotion: Boolean,
    haptic: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val container = when {
        overdueCount > 0 -> scheme.errorContainer
        urgentCount > 0 -> scheme.tertiaryContainer
        else -> scheme.surfaceContainerLow
    }
    val content = when {
        overdueCount > 0 -> scheme.onErrorContainer
        urgentCount > 0 -> scheme.onTertiaryContainer
        else -> scheme.onSurface
    }
    AnimatedCard(
        onClick = onClick,
        reduceMotion = reduceMotion,
        haptic = haptic,
        modifier = Modifier.fillMaxWidth(),
        containerColor = container
    ) {
        Row(
            modifier = Modifier.padding(Tokens.SpaceL),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when {
                    overdueCount > 0 -> Icons.Filled.WarningAmber
                    urgentCount > 0 -> Icons.Filled.NotificationsActive
                    else -> Icons.Filled.CheckCircle
                },
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.size(Tokens.SpaceM))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    when {
                        overdueCount > 0 -> "$overdueCount komponen lewat jadwal"
                        urgentCount > 0 -> "$urgentCount komponen siap servis"
                        else -> "Tidak ada yang mendesak"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = content
                )
                Text(
                    when {
                        urgentCount > 0 ->
                            "Ketuk untuk melihat komponen yang perlu perhatian."
                        else ->
                            "Pengingat muncul di sini saat komponen mendekati jadwalnya."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.85f)
                )
            }
        }
    }
}
