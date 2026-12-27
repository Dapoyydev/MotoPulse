package com.davi.motopulse.ui.forms

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.davi.motopulse.logic.MAX_COST_RUPIAH
import com.davi.motopulse.logic.MAX_INTERVAL_MONTHS
import com.davi.motopulse.logic.MAX_KM
import com.davi.motopulse.logic.formatEpochDay
import com.davi.motopulse.logic.parseWholeNumber
import com.davi.motopulse.model.KirianSetup
import com.davi.motopulse.model.MaintenanceComponent
import com.davi.motopulse.model.Motorcycle
import com.davi.motopulse.model.ServiceRecord
import com.davi.motopulse.ui.components.AnimatedDialog
import com.davi.motopulse.ui.theme.Tokens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private const val ODOMETER_RANGE = "0 sampai 9.999.999"

private fun parseKm(text: String): Int? = parseWholeNumber(text, MAX_KM)?.toInt()

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    suffix: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        supportingText = supportingText?.let { { Text(it) } },
        isError = isError,
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        suffix = suffix?.let { { Text(it) } },
        shape = RoundedCornerShape(Tokens.RadiusM),
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    epochDay: Long?,
    onChange: (Long?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    allowClear: Boolean = true
) {
    var showPicker by remember { mutableStateOf(false) }
    // A text field consumes taps itself, so Modifier.clickable on it never
    // fires. Listen to its press interactions instead.
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect {
            if (it is PressInteraction.Release) showPicker = true
        }
    }
    Column(modifier = modifier) {
        OutlinedTextField(
            value = epochDay?.let { formatEpochDay(it) } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Belum dicatat") },
            trailingIcon = {
                IconButton(onClick = { showPicker = true }) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = "Pilih tanggal")
                }
            },
            shape = RoundedCornerShape(Tokens.RadiusM),
            interactionSource = interactionSource,
            modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(
            visible = allowClear && epochDay != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            TextButton(onClick = { onChange(null) }) { Text("Kosongkan tanggal") }
        }
    }
    if (showPicker) {
        val initialMillis = (epochDay ?: LocalDate.now().toEpochDay()) * 86_400_000L
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val date = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC).toLocalDate()
                            onChange(date.toEpochDay())
                        }
                        showPicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownField(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected?.let(optionLabel) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                Icon(
                    Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.rotate(if (expanded) 180f else 0f)
                )
            },
            shape = RoundedCornerShape(Tokens.RadiusM),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    leadingIcon = if (option == selected) {
                        { Icon(Icons.Filled.Check, contentDescription = null) }
                    } else null,
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = Tokens.RadiusXl, topEnd = Tokens.RadiusXl),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Tokens.SpaceXl)
                .padding(bottom = Tokens.SpaceXl),
            verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            content()
        }
    }
}

@Composable
fun SheetActions(
    saveLabel: String,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    haptic: Boolean
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
            Text("Batal")
        }
        Button(
            onClick = {
                if (haptic) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onSave()
            },
            modifier = Modifier.weight(1.4f)
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(Tokens.SpaceS))
            Text(saveLabel)
        }
    }
}

@Composable
fun ComponentFormSheet(
    existing: MaintenanceComponent?,
    haptic: Boolean,
    onDismiss: () -> Unit,
    onSave: (MaintenanceComponent) -> Unit,
    onDelete: ((MaintenanceComponent) -> Unit)? = null
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var intervalKm by remember(existing?.id) {
        mutableStateOf(existing?.intervalKm?.toString() ?: "")
    }
    var intervalMonths by remember(existing?.id) {
        mutableStateOf(existing?.intervalMonths?.toString() ?: "")
    }
    var lastDay by remember(existing?.id) { mutableStateOf(existing?.lastServiceEpochDay) }
    var lastOdo by remember(existing?.id) {
        mutableStateOf(existing?.lastServiceOdometerKm?.toString() ?: "")
    }
    var notes by remember(existing?.id) { mutableStateOf(existing?.notes ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    FormSheet(
        title = if (existing == null) "Tambah komponen" else "Edit komponen",
        onDismiss = onDismiss
    ) {
        FormField(name, { name = it }, "Nama komponen", isError = error != null && name.isBlank())
        Row(horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceM)) {
            FormField(
                intervalKm, { intervalKm = it }, "Interval jarak",
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number, suffix = "km"
            )
            FormField(
                intervalMonths, { intervalMonths = it }, "Interval waktu",
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number, suffix = "bln"
            )
        }
        Text(
            "Isi salah satu atau keduanya. Komponen dianggap siap servis dari yang tercapai lebih dulu.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        DateField(lastDay, { lastDay = it }, "Terakhir servis (opsional)")
        FormField(
            lastOdo, { lastOdo = it }, "Odometer saat terakhir servis (opsional)",
            keyboardType = KeyboardType.Number, suffix = "km"
        )
        FormField(notes, { notes = it }, "Catatan (opsional)", singleLine = false)
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        SheetActions(
            saveLabel = "Simpan komponen",
            haptic = haptic,
            onCancel = onDismiss,
            onSave = {
                val km = if (intervalKm.isBlank()) null else parseKm(intervalKm)
                val months = if (intervalMonths.isBlank()) {
                    null
                } else {
                    parseWholeNumber(intervalMonths, MAX_INTERVAL_MONTHS)?.toInt()
                }
                val odo = if (lastOdo.isBlank()) null else parseKm(lastOdo)
                error = when {
                    name.isBlank() -> "Nama komponen wajib diisi."
                    intervalKm.isNotBlank() && (km == null || km <= 0) ->
                        "Interval km harus angka bulat 1 sampai 9.999.999."
                    intervalMonths.isNotBlank() && (months == null || months <= 0) ->
                        "Interval bulan harus angka bulat 1 sampai 600."
                    km == null && months == null ->
                        "Isi minimal satu interval, km atau bulan."
                    lastOdo.isNotBlank() && odo == null ->
                        "Odometer terakhir harus angka bulat $ODOMETER_RANGE."
                    lastDay != null && lastDay!! > LocalDate.now().toEpochDay() ->
                        "Tanggal terakhir servis tidak boleh di masa depan."
                    else -> null
                }
                if (error == null) {
                    onSave(
                        (existing ?: MaintenanceComponent(name = name.trim())).copy(
                            name = name.trim(),
                            intervalKm = km,
                            intervalMonths = months,
                            lastServiceEpochDay = lastDay,
                            lastServiceOdometerKm = odo,
                            notes = notes.trim()
                        )
                    )
                }
            }
        )
        if (existing != null && onDelete != null) {
            OutlinedButton(
                onClick = { onDelete(existing) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(Tokens.SpaceS))
                Text("Hapus komponen", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ServiceFormSheet(
    components: List<MaintenanceComponent>,
    preselected: MaintenanceComponent?,
    currentOdometerKm: Int,
    haptic: Boolean,
    onDismiss: () -> Unit,
    onSave: (ServiceRecord) -> Unit
) {
    var selected by remember(preselected?.id) {
        mutableStateOf(preselected ?: components.firstOrNull())
    }
    var day by remember { mutableStateOf<Long?>(LocalDate.now().toEpochDay()) }
    var odometer by remember {
        mutableStateOf(if (currentOdometerKm > 0) currentOdometerKm.toString() else "")
    }
    var cost by remember { mutableStateOf("") }
    var workshop by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    FormSheet(title = "Catat servis", onDismiss = onDismiss) {
        if (components.isEmpty()) {
            Text(
                "Belum ada komponen. Tambah komponen dulu sebelum mencatat servis.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Tutup")
            }
            return@FormSheet
        }
        DropdownField(
            label = "Komponen",
            options = components,
            selected = selected,
            optionLabel = { it.name },
            onSelect = { selected = it }
        )
        DateField(day, { day = it }, "Tanggal servis", allowClear = false)
        FormField(
            odometer, { odometer = it }, "Odometer saat servis",
            keyboardType = KeyboardType.Number, suffix = "km"
        )
        FormField(
            cost, { cost = it }, "Biaya (opsional)",
            keyboardType = KeyboardType.Number, suffix = "Rp"
        )
        FormField(workshop, { workshop = it }, "Bengkel (opsional)")
        FormField(notes, { notes = it }, "Catatan (opsional)", singleLine = false)
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        SheetActions(
            saveLabel = "Simpan servis",
            haptic = haptic,
            onCancel = onDismiss,
            onSave = {
                val component = selected
                val odo = parseKm(odometer)
                val costValue = if (cost.isBlank()) 0L else parseWholeNumber(cost, MAX_COST_RUPIAH)
                error = when {
                    component == null -> "Pilih komponen dulu."
                    day == null -> "Tanggal servis wajib diisi."
                    day!! > LocalDate.now().toEpochDay() ->
                        "Tanggal servis tidak boleh di masa depan."
                    odo == null -> "Odometer wajib diisi angka bulat $ODOMETER_RANGE."
                    costValue == null -> "Biaya harus angka bulat tanpa desimal."
                    else -> null
                }
                if (error == null && component != null && day != null && odo != null) {
                    onSave(
                        ServiceRecord(
                            componentId = component.id,
                            componentName = component.name,
                            epochDay = day!!,
                            odometerKm = odo,
                            costRupiah = costValue ?: 0L,
                            workshop = workshop.trim(),
                            notes = notes.trim()
                        )
                    )
                }
            }
        )
    }
}

@Composable
fun OdometerDialog(
    currentOdometerKm: Int,
    odometerSet: Boolean,
    reduceMotion: Boolean,
    haptic: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var text by remember { mutableStateOf(if (odometerSet) currentOdometerKm.toString() else "") }
    var error by remember { mutableStateOf<String?>(null) }
    AnimatedDialog(visible = true, onDismiss = onDismiss, reduceMotion = reduceMotion) {
        Column(
            modifier = Modifier.padding(Tokens.SpaceXl),
            verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
        ) {
            Text("Update odometer", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Masukkan angka odometer motor sekarang. Angka ini dipakai untuk menghitung sisa jarak semua komponen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FormField(
                text, { text = it }, "Odometer sekarang",
                keyboardType = KeyboardType.Number, suffix = "km",
                isError = error != null,
                supportingText = error
            )
            SheetActions(
                saveLabel = "Simpan",
                haptic = haptic,
                onCancel = onDismiss,
                onSave = {
                    val value = parseKm(text)
                    if (value == null) {
                        error = "Odometer harus angka bulat $ODOMETER_RANGE."
                    } else {
                        onSave(value)
                    }
                }
            )
        }
    }
}

@Composable
fun MotorcycleFormSheet(
    motorcycle: Motorcycle,
    haptic: Boolean,
    onDismiss: () -> Unit,
    onSave: (Motorcycle) -> Unit
) {
    var name by remember { mutableStateOf(motorcycle.name) }
    var year by remember { mutableStateOf(motorcycle.year.toString()) }
    var plate by remember { mutableStateOf(motorcycle.plate) }
    var odometer by remember {
        mutableStateOf(if (motorcycle.odometerSet) motorcycle.odometerKm.toString() else "")
    }
    var error by remember { mutableStateOf<String?>(null) }

    FormSheet(title = "Edit motor", onDismiss = onDismiss) {
        FormField(name, { name = it }, "Nama motor")
        Row(horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceM)) {
            FormField(
                year, { year = it }, "Tahun",
                modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number
            )
            FormField(
                plate, { plate = it }, "Plat nomor (opsional)",
                modifier = Modifier.weight(1.4f)
            )
        }
        FormField(
            odometer, { odometer = it }, "Odometer sekarang (opsional)",
            keyboardType = KeyboardType.Number, suffix = "km"
        )
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        SheetActions(
            saveLabel = "Simpan motor",
            haptic = haptic,
            onCancel = onDismiss,
            onSave = {
                val yearValue = year.trim().toIntOrNull()
                val odo = if (odometer.isBlank()) null else parseKm(odometer)
                error = when {
                    name.isBlank() -> "Nama motor wajib diisi."
                    yearValue == null || yearValue !in 1980..2100 -> "Tahun tidak valid."
                    odometer.isNotBlank() && odo == null ->
                        "Odometer harus angka bulat $ODOMETER_RANGE."
                    else -> null
                }
                if (error == null && yearValue != null) {
                    onSave(
                        motorcycle.copy(
                            name = name.trim(),
                            year = yearValue,
                            plate = plate.trim().uppercase(),
                            odometerKm = odo ?: motorcycle.odometerKm,
                            odometerSet = odo != null || motorcycle.odometerSet
                        )
                    )
                }
            }
        )
    }
}

@Composable
fun KirianFormSheet(
    kirian: KirianSetup,
    haptic: Boolean,
    onDismiss: () -> Unit,
    onSave: (KirianSetup) -> Unit
) {
    var roller by remember { mutableStateOf(kirian.roller) }
    var cvtSpring by remember { mutableStateOf(kirian.cvtSpring) }
    var clutchSpring by remember { mutableStateOf(kirian.clutchSpring) }
    var pulley by remember { mutableStateOf(kirian.pulley) }
    var clutchBell by remember { mutableStateOf(kirian.clutchBell) }
    var installedDay by remember { mutableStateOf(kirian.installedEpochDay) }
    var installedOdo by remember {
        mutableStateOf(kirian.installedOdometerKm?.toString() ?: "")
    }
    var notes by remember { mutableStateOf(kirian.notes) }
    var error by remember { mutableStateOf<String?>(null) }

    FormSheet(title = "Edit racikan kirian", onDismiss = onDismiss) {
        FormField(roller, { roller = it }, "Roller")
        Row(horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceM)) {
            FormField(cvtSpring, { cvtSpring = it }, "Per CVT", modifier = Modifier.weight(1f))
            FormField(
                clutchSpring, { clutchSpring = it }, "Per sentri",
                modifier = Modifier.weight(1f)
            )
        }
        FormField(pulley, { pulley = it }, "Pulley")
        FormField(clutchBell, { clutchBell = it }, "Mangkok ganda")
        DateField(installedDay, { installedDay = it }, "Tanggal pasang (opsional)")
        FormField(
            installedOdo, { installedOdo = it }, "Odometer saat pasang (opsional)",
            keyboardType = KeyboardType.Number, suffix = "km"
        )
        FormField(notes, { notes = it }, "Catatan (opsional)", singleLine = false)
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        SheetActions(
            saveLabel = "Simpan racikan",
            haptic = haptic,
            onCancel = onDismiss,
            onSave = {
                val odo = if (installedOdo.isBlank()) null else parseKm(installedOdo)
                error = when {
                    roller.isBlank() || cvtSpring.isBlank() || clutchSpring.isBlank() ->
                        "Roller, per CVT, dan per sentri wajib diisi."
                    installedOdo.isNotBlank() && odo == null ->
                        "Odometer pasang harus angka bulat $ODOMETER_RANGE."
                    installedDay != null &&
                        installedDay!! > LocalDate.now().toEpochDay() ->
                        "Tanggal pasang tidak boleh di masa depan."
                    else -> null
                }
                if (error == null) {
                    onSave(
                        KirianSetup(
                            roller = roller.trim(),
                            cvtSpring = cvtSpring.trim(),
                            clutchSpring = clutchSpring.trim(),
                            pulley = pulley.trim(),
                            clutchBell = clutchBell.trim(),
                            installedEpochDay = installedDay,
                            installedOdometerKm = odo,
                            notes = notes.trim()
                        )
                    )
                }
            }
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    reduceMotion: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AnimatedDialog(visible = true, onDismiss = onDismiss, reduceMotion = reduceMotion) {
        Column(
            modifier = Modifier.padding(Tokens.SpaceXl),
            verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Batal")
                }
                Button(onClick = onConfirm, modifier = Modifier.weight(1f)) {
                    Text(confirmLabel)
                }
            }
        }
    }
}
