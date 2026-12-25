package com.davi.motopulse.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.davi.motopulse.logic.ComponentAssessment
import com.davi.motopulse.logic.formatEpochDay
import com.davi.motopulse.logic.intervalText
import com.davi.motopulse.logic.remainingDaysText
import com.davi.motopulse.logic.remainingKmText
import com.davi.motopulse.model.ComponentStatus
import com.davi.motopulse.ui.theme.Motion
import com.davi.motopulse.ui.theme.Tokens
import kotlinx.coroutines.delay

fun componentIcon(iconKey: String): ImageVector = when (iconKey) {
    "oil" -> Icons.Filled.Opacity
    "gear" -> Icons.Filled.Settings
    "cvt" -> Icons.Filled.DonutLarge
    "belt" -> Icons.Filled.Circle
    "roller" -> Icons.Filled.Circle
    "clutch" -> Icons.Filled.DonutLarge
    "brake" -> Icons.Filled.TireRepair
    "spark" -> Icons.Outlined.Bolt
    "tire" -> Icons.Filled.TireRepair
    "battery" -> Icons.Filled.BatteryFull
    "coolant" -> Icons.Filled.WaterDrop
    "filter" -> Icons.Filled.FilterAlt
    "fuel" -> Icons.Filled.LocalGasStation
    else -> Icons.Filled.Build
}

@Composable
fun statusColors(status: ComponentStatus): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (status) {
        ComponentStatus.AMAN -> scheme.primaryContainer to scheme.onPrimaryContainer
        ComponentStatus.SIAP -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        ComponentStatus.LEWAT -> scheme.errorContainer to scheme.onErrorContainer
        ComponentStatus.BELUM -> scheme.surfaceVariant to scheme.onSurfaceVariant
    }
}

@Composable
fun StatusPill(status: ComponentStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = statusColors(status)
    Surface(
        modifier = modifier,
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** Staggered fade + rise entrance for list items and screen sections. */
@Composable
fun StaggeredEntrance(
    index: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(Unit) {
        if (!reduceMotion) {
            delay((index.coerceAtMost(Tokens.StaggerMaxItems) * Tokens.StaggerStepMs).toLong())
            visible = true
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = Motion.microTween(reduceMotion),
        label = "staggerAlpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 24f,
        animationSpec = Motion.gentleSpring(reduceMotion),
        label = "staggerOffset"
    )
    Box(
        modifier = modifier
            .alpha(alpha)
            .graphicsLayer { translationY = offsetY }
    ) {
        content()
    }
}

/** Card with ripple, press scale, and elevation lift. */
@Composable
fun AnimatedCard(
    onClick: (() -> Unit)?,
    reduceMotion: Boolean,
    haptic: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.975f else 1f,
        animationSpec = Motion.pressSpring(reduceMotion),
        label = "cardScale"
    )
    val elevation by animateDpAsState(
        targetValue = if (pressed) Tokens.CardElevationPressed else Tokens.CardElevation,
        animationSpec = Motion.microTween(reduceMotion),
        label = "cardElevation"
    )
    val haptics = LocalHapticFeedback.current
    Card(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null
                    ) {
                        if (haptic) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClick()
                    }
                } else Modifier
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        // Inner ripple layer keeps Material ripple visible above the tonal surface.
        Box(
            modifier = if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interaction,
                    indication = androidx.compose.material3.ripple()
                ) {
                    if (haptic) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            } else Modifier
        ) {
            content()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onAction() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun ComponentCard(
    assessment: ComponentAssessment,
    reduceMotion: Boolean,
    haptic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = assessment.component
    val progress by animateFloatAsState(
        targetValue = assessment.progress.coerceIn(0f, 1f),
        animationSpec = Motion.gentleSpring(reduceMotion),
        label = "componentProgress"
    )
    val barColor = when (assessment.status) {
        ComponentStatus.LEWAT -> MaterialTheme.colorScheme.error
        ComponentStatus.SIAP -> MaterialTheme.colorScheme.tertiary
        ComponentStatus.AMAN -> MaterialTheme.colorScheme.primary
        ComponentStatus.BELUM -> MaterialTheme.colorScheme.outline
    }
    AnimatedCard(
        onClick = onClick,
        reduceMotion = reduceMotion,
        haptic = haptic,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(Tokens.SpaceL)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = componentIcon(c.iconKey),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(Modifier.size(Tokens.SpaceM))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = c.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Interval ${intervalText(c.intervalKm, c.intervalMonths)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(assessment.status)
            }
            Spacer(Modifier.height(Tokens.SpaceM))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(Tokens.SpaceS))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (assessment.isRecorded) {
                        remainingKmText(assessment.remainingKm)
                    } else {
                        "Terakhir servis belum dicatat"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (assessment.isRecorded) {
                        remainingDaysText(assessment.remainingDays)
                    } else {
                        formatEpochDay(c.lastServiceEpochDay)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    StaggeredEntrance(index = 0, reduceMotion = reduceMotion, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Tokens.SpaceXl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(34.dp))
                }
            }
            Spacer(Modifier.height(Tokens.SpaceL))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Tokens.SpaceXs))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false
) {
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surfaceContainerHighest
    val brush = if (reduceMotion) {
        Brush.linearGradient(listOf(base, base))
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val x by transition.animateFloat(
            initialValue = -400f,
            targetValue = 800f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmerX"
        )
        Brush.linearGradient(
            colors = listOf(base, highlight, base),
            start = Offset(x, 0f),
            end = Offset(x + 400f, 0f)
        )
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Tokens.RadiusM))
            .background(brush)
    )
}

@Composable
fun LoadingSkeleton(reduceMotion: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Tokens.SpaceL),
        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
    ) {
        SkeletonBlock(Modifier.fillMaxWidth().height(150.dp), reduceMotion)
        SkeletonBlock(Modifier.fillMaxWidth().height(28.dp), reduceMotion)
        repeat(3) {
            SkeletonBlock(Modifier.fillMaxWidth().height(104.dp), reduceMotion)
        }
    }
}

/** Dialog with scale + fade entrance/exit. */
@Composable
fun AnimatedDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    reduceMotion: Boolean,
    content: @Composable () -> Unit
) {
    if (!visible) return
    Dialog(onDismissRequest = onDismiss) {
        var shown by remember { mutableStateOf(reduceMotion) }
        LaunchedEffect(Unit) { shown = true }
        AnimatedVisibility(
            visible = shown,
            enter = fadeIn(Motion.microTween(reduceMotion)) +
                scaleIn(Motion.pressSpring(reduceMotion), initialScale = 0.92f),
            exit = fadeOut(Motion.microTween(reduceMotion)) +
                scaleOut(Motion.microTween(reduceMotion), targetScale = 0.95f)
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp
            ) {
                content()
            }
        }
    }
}
