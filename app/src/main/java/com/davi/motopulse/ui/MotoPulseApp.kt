package com.davi.motopulse.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.davi.motopulse.AppViewModel
import com.davi.motopulse.logic.DueLogic
import com.davi.motopulse.model.MaintenanceComponent
import com.davi.motopulse.model.ServiceRecord
import com.davi.motopulse.ui.components.LoadingSkeleton
import com.davi.motopulse.ui.forms.ComponentFormSheet
import com.davi.motopulse.ui.forms.ConfirmDialog
import com.davi.motopulse.ui.forms.KirianFormSheet
import com.davi.motopulse.ui.forms.MotorcycleFormSheet
import com.davi.motopulse.ui.forms.OdometerDialog
import com.davi.motopulse.ui.forms.ServiceFormSheet
import com.davi.motopulse.ui.screens.ComponentsScreen
import com.davi.motopulse.ui.screens.HistoryScreen
import com.davi.motopulse.ui.screens.HomeScreen
import com.davi.motopulse.ui.screens.KirianScreen
import com.davi.motopulse.ui.screens.MotorScreen
import com.davi.motopulse.ui.theme.Motion
import com.davi.motopulse.ui.theme.Tokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class Destination(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Filled.Home),
    KOMPONEN("Komponen", Icons.Filled.Build),
    RIWAYAT("Riwayat", Icons.Filled.History),
    KIRIAN("Kirian", Icons.Filled.Speed),
    MOTOR("Motor", Icons.Filled.TwoWheeler)
}

private sealed interface SheetState {
    data object None : SheetState
    data object AddComponent : SheetState
    data class EditComponent(val component: MaintenanceComponent) : SheetState
    data class AddService(val preselected: MaintenanceComponent?) : SheetState
    data object Odometer : SheetState
    data object EditMotor : SheetState
    data object EditKirian : SheetState
}

private sealed interface ConfirmState {
    data object None : ConfirmState
    data class DeleteComponent(val component: MaintenanceComponent) : ConfirmState
    data class DeleteService(val record: ServiceRecord) : ConfirmState
    data object Reset : ConfirmState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotoPulseApp(
    viewModel: AppViewModel,
    systemReduceMotion: Boolean
) {
    val data = viewModel.data
    val reduceMotion = data.settings.reduceMotion || systemReduceMotion
    val haptic = data.settings.haptic
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var destination by rememberSaveable { mutableStateOf(Destination.BERANDA) }
    var sheet by remember { mutableStateOf<SheetState>(SheetState.None) }
    var confirm by remember { mutableStateOf<ConfirmState>(ConfirmState.None) }
    var fabExpanded by remember { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(!reduceMotion) }

    LaunchedEffect(Unit) {
        if (loading) {
            delay(650)
            loading = false
        }
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigate(next: Destination) {
        if (next == destination) return
        destination = next
        fabExpanded = false
        if (haptic) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // The process can stay alive for days, so refresh the date on every resume.
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose { }
    }

    val assessments = remember(data.components, data.motorcycle.odometerKm, today) {
        DueLogic.sortedByUrgency(
            DueLogic.assessAll(data.components, data.motorcycle.odometerKm, today)
        )
    }
    val healthScore = remember(assessments) { DueLogic.healthScore(assessments) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "MotoPulse",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "${data.motorcycle.name} ${data.motorcycle.year}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Destination.entries.forEach { item ->
                            NavigationBarItem(
                                selected = destination == item,
                                onClick = { navigate(item) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                SpeedDialFab(
                    expanded = fabExpanded,
                    reduceMotion = reduceMotion,
                    onToggle = {
                        fabExpanded = !fabExpanded
                        if (haptic) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                    onAddService = {
                        fabExpanded = false
                        sheet = SheetState.AddService(null)
                    },
                    onUpdateOdometer = {
                        fabExpanded = false
                        sheet = SheetState.Odometer
                    },
                    onAddComponent = {
                        fabExpanded = false
                        sheet = SheetState.AddComponent
                    }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Spacer(Modifier.size(Tokens.SpaceL))
                        Destination.entries.forEach { item ->
                            NavigationRailItem(
                                selected = destination == item,
                                onClick = { navigate(item) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = loading,
                        transitionSpec = {
                            fadeIn(Motion.pageTween(reduceMotion)) togetherWith
                                fadeOut(Motion.pageTween(reduceMotion))
                        },
                        label = "loadingContent"
                    ) { isLoading ->
                        if (isLoading) {
                            LoadingSkeleton(reduceMotion = reduceMotion)
                        } else {
                            AnimatedContent(
                                targetState = destination,
                                transitionSpec = {
                                    val forward = targetState.ordinal >= initialState.ordinal
                                    val enter = fadeIn(Motion.pageTween(reduceMotion)) +
                                        slideInHorizontally(
                                            animationSpec = Motion.pageTween(reduceMotion),
                                            initialOffsetX = { width ->
                                                if (reduceMotion) 0
                                                else if (forward) width / 8 else -width / 8
                                            }
                                        )
                                    val exit = fadeOut(Motion.pageTween(reduceMotion)) +
                                        slideOutHorizontally(
                                            animationSpec = Motion.pageTween(reduceMotion),
                                            targetOffsetX = { width ->
                                                if (reduceMotion) 0
                                                else if (forward) -width / 8 else width / 8
                                            }
                                        )
                                    enter togetherWith exit
                                },
                                label = "destinationContent"
                            ) { current ->
                                when (current) {
                                    Destination.BERANDA -> HomeScreen(
                                        data = data,
                                        assessments = assessments,
                                        healthScore = healthScore,
                                        reduceMotion = reduceMotion,
                                        haptic = haptic,
                                        onUpdateOdometer = { sheet = SheetState.Odometer },
                                        onOpenComponents = { navigate(Destination.KOMPONEN) },
                                        onOpenKirian = { navigate(Destination.KIRIAN) },
                                        onComponentClick = {
                                            sheet = SheetState.EditComponent(it.component)
                                        }
                                    )
                                    Destination.KOMPONEN -> ComponentsScreen(
                                        assessments = assessments,
                                        reduceMotion = reduceMotion,
                                        haptic = haptic,
                                        onComponentClick = {
                                            sheet = SheetState.EditComponent(it.component)
                                        }
                                    )
                                    Destination.RIWAYAT -> HistoryScreen(
                                        history = data.history,
                                        reduceMotion = reduceMotion,
                                        haptic = haptic,
                                        onDelete = { confirm = ConfirmState.DeleteService(it) }
                                    )
                                    Destination.KIRIAN -> KirianScreen(
                                        data = data,
                                        reduceMotion = reduceMotion,
                                        haptic = haptic,
                                        onEdit = { sheet = SheetState.EditKirian }
                                    )
                                    Destination.MOTOR -> MotorScreen(
                                        data = data,
                                        reduceMotion = reduceMotion,
                                        haptic = haptic,
                                        onEditMotor = { sheet = SheetState.EditMotor },
                                        onSettingsChange = { viewModel.updateSettings(it) },
                                        onReset = { confirm = ConfirmState.Reset }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    when (val currentSheet = sheet) {
        SheetState.None -> Unit
        SheetState.AddComponent -> ComponentFormSheet(
            existing = null,
            haptic = haptic,
            onDismiss = { sheet = SheetState.None },
            onSave = {
                viewModel.saveComponent(it)
                sheet = SheetState.None
                showMessage("Komponen ${it.name} ditambahkan.")
            }
        )
        is SheetState.EditComponent -> ComponentFormSheet(
            existing = currentSheet.component,
            haptic = haptic,
            onDismiss = { sheet = SheetState.None },
            onSave = {
                viewModel.saveComponent(it)
                sheet = SheetState.None
                showMessage("Komponen ${it.name} disimpan.")
            },
            onDelete = {
                sheet = SheetState.None
                confirm = ConfirmState.DeleteComponent(it)
            }
        )
        is SheetState.AddService -> ServiceFormSheet(
            components = data.components.sortedBy { it.name.lowercase() },
            preselected = currentSheet.preselected,
            currentOdometerKm = data.motorcycle.odometerKm,
            haptic = haptic,
            onDismiss = { sheet = SheetState.None },
            onSave = {
                viewModel.addService(it)
                sheet = SheetState.None
                showMessage("Servis ${it.componentName} tercatat.")
            }
        )
        SheetState.Odometer -> OdometerDialog(
            currentOdometerKm = data.motorcycle.odometerKm,
            odometerSet = data.motorcycle.odometerSet,
            reduceMotion = reduceMotion,
            haptic = haptic,
            onDismiss = { sheet = SheetState.None },
            onSave = {
                viewModel.updateOdometer(it)
                sheet = SheetState.None
                showMessage("Odometer diperbarui.")
            }
        )
        SheetState.EditMotor -> MotorcycleFormSheet(
            motorcycle = data.motorcycle,
            haptic = haptic,
            onDismiss = { sheet = SheetState.None },
            onSave = {
                viewModel.updateMotorcycle(it)
                sheet = SheetState.None
                showMessage("Data motor disimpan.")
            }
        )
        SheetState.EditKirian -> KirianFormSheet(
            kirian = data.kirian,
            haptic = haptic,
            onDismiss = { sheet = SheetState.None },
            onSave = {
                viewModel.updateKirian(it)
                sheet = SheetState.None
                showMessage("Racikan kirian disimpan.")
            }
        )
    }

    when (val currentConfirm = confirm) {
        ConfirmState.None -> Unit
        is ConfirmState.DeleteComponent -> ConfirmDialog(
            title = "Hapus komponen?",
            message = "${currentConfirm.component.name} akan dihapus dari daftar. " +
                "Riwayat servisnya tetap tersimpan dengan nama komponen tersebut.",
            confirmLabel = "Hapus",
            reduceMotion = reduceMotion,
            onDismiss = { confirm = ConfirmState.None },
            onConfirm = {
                viewModel.deleteComponent(currentConfirm.component.id)
                confirm = ConfirmState.None
                showMessage("Komponen dihapus.")
            }
        )
        is ConfirmState.DeleteService -> ConfirmDialog(
            title = "Hapus riwayat?",
            message = "Catatan servis ${currentConfirm.record.componentName} akan dihapus. " +
                "Status komponen dihitung ulang dari catatan yang tersisa.",
            confirmLabel = "Hapus",
            reduceMotion = reduceMotion,
            onDismiss = { confirm = ConfirmState.None },
            onConfirm = {
                viewModel.deleteService(currentConfirm.record.id)
                confirm = ConfirmState.None
                showMessage("Riwayat servis dihapus.")
            }
        )
        ConfirmState.Reset -> ConfirmDialog(
            title = "Reset semua data?",
            message = "Motor kembali ke Yamaha NMAX Old 2018, komponen kembali ke daftar awal, " +
                "riwayat terhapus, serta racikan kirian dan pengaturan aplikasi kembali ke setelan awal. " +
                "Tindakan ini tidak bisa dibatalkan.",
            confirmLabel = "Reset",
            reduceMotion = reduceMotion,
            onDismiss = { confirm = ConfirmState.None },
            onConfirm = {
                viewModel.resetAll()
                confirm = ConfirmState.None
                destination = Destination.BERANDA
                showMessage("Data direset ke awal.")
            }
        )
    }
}

@Composable
private fun SpeedDialFab(
    expanded: Boolean,
    reduceMotion: Boolean,
    onToggle: () -> Unit,
    onAddService: () -> Unit,
    onUpdateOdometer: () -> Unit,
    onAddComponent: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded && !reduceMotion) 45f else 0f,
        animationSpec = Motion.pressSpring(reduceMotion),
        label = "fabRotation"
    )
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(Motion.microTween(reduceMotion)) +
                scaleIn(Motion.pressSpring(reduceMotion), initialScale = 0.8f),
            exit = fadeOut(Motion.microTween(reduceMotion)) +
                scaleOut(Motion.microTween(reduceMotion), targetScale = 0.8f)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
            ) {
                FabAction("Tambah komponen", Icons.Filled.Build, onAddComponent)
                FabAction("Update odometer", Icons.Filled.Speed, onUpdateOdometer)
                FabAction("Catat servis", Icons.Filled.Handyman, onAddService)
            }
        }
        ExtendedFloatingActionButton(
            onClick = onToggle,
            expanded = !expanded,
            icon = {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = if (expanded) "Tutup aksi" else "Buka aksi",
                    modifier = Modifier.rotate(rotation)
                )
            },
            text = { Text("Catat") }
        )
    }
}

@Composable
private fun FabAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceS)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = MaterialTheme.shapes.medium,
            shadowElevation = 3.dp
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = Tokens.SpaceM, vertical = Tokens.SpaceS)
            )
        }
        SmallFloatingActionButton(onClick = onClick) {
            Icon(icon, contentDescription = label)
        }
    }
}
