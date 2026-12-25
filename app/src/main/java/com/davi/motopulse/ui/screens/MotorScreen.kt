package com.davi.motopulse.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.davi.motopulse.logic.formatKm
import com.davi.motopulse.model.AppData
import com.davi.motopulse.model.AppSettings
import com.davi.motopulse.model.ThemeMode
import com.davi.motopulse.ui.components.AnimatedCard
import com.davi.motopulse.ui.components.StaggeredEntrance
import com.davi.motopulse.ui.theme.Motion
import com.davi.motopulse.ui.theme.Tokens

@Composable
fun MotorScreen(
    data: AppData,
    reduceMotion: Boolean,
    haptic: Boolean,
    onEditMotor: () -> Unit,
    onSettingsChange: (AppSettings) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = data.settings
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Tokens.SpaceL),
        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
    ) {
        item(key = "header") {
            StaggeredEntrance(index = 0, reduceMotion = reduceMotion) {
                Text("Motor & pengaturan", style = MaterialTheme.typography.headlineMedium)
            }
        }
        item(key = "motor") {
            StaggeredEntrance(index = 1, reduceMotion = reduceMotion) {
                AnimatedCard(
                    onClick = onEditMotor,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(Tokens.SpaceL),
                        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceS)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.TwoWheeler,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.size(Tokens.SpaceM))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${data.motorcycle.name} ${data.motorcycle.year}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    buildString {
                                        append(
                                            if (data.motorcycle.plate.isBlank()) {
                                                "Plat belum diisi"
                                            } else data.motorcycle.plate
                                        )
                                        append(" · ")
                                        append(
                                            if (data.motorcycle.odometerSet) {
                                                formatKm(data.motorcycle.odometerKm)
                                            } else "Odometer belum diisi"
                                        )
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Edit motor",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
        item(key = "theme") {
            StaggeredEntrance(index = 2, reduceMotion = reduceMotion) {
                AnimatedCard(
                    onClick = null,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(Tokens.SpaceL),
                        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
                    ) {
                        Text("Tampilan", style = MaterialTheme.typography.titleMedium)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val options = listOf(
                                ThemeMode.SYSTEM to ("Sistem" to Icons.Filled.PhoneAndroid),
                                ThemeMode.LIGHT to ("Terang" to Icons.Filled.LightMode),
                                ThemeMode.DARK to ("Gelap" to Icons.Filled.DarkMode)
                            )
                            options.forEachIndexed { index, (mode, labelIcon) ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = {
                                        onSettingsChange(settings.copy(themeMode = mode))
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = options.size
                                    ),
                                    icon = {
                                        Icon(
                                            labelIcon.second,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                ) {
                                    Text(labelIcon.first)
                                }
                            }
                        }
                        SettingSwitchRow(
                            icon = Icons.Filled.Palette,
                            title = "Warna dinamis",
                            subtitle = "Ikuti warna wallpaper di Android 12 ke atas.",
                            checked = settings.dynamicColor,
                            onCheckedChange = {
                                onSettingsChange(settings.copy(dynamicColor = it))
                            }
                        )
                        SettingSwitchRow(
                            icon = Icons.Filled.Vibration,
                            title = "Getaran sentuh",
                            subtitle = "Haptic feedback saat menekan kartu dan tombol penting.",
                            checked = settings.haptic,
                            onCheckedChange = {
                                onSettingsChange(settings.copy(haptic = it))
                            }
                        )
                        SettingSwitchRow(
                            icon = Icons.Outlined.Animation,
                            title = "Kurangi gerakan",
                            subtitle = "Matikan animasi besar untuk kenyamanan dan aksesibilitas.",
                            checked = settings.reduceMotion,
                            onCheckedChange = {
                                onSettingsChange(settings.copy(reduceMotion = it))
                            }
                        )
                    }
                }
            }
        }
        item(key = "data") {
            StaggeredEntrance(index = 3, reduceMotion = reduceMotion) {
                AnimatedCard(
                    onClick = null,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(Tokens.SpaceL),
                        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
                    ) {
                        Text("Data lokal", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Semua catatan tersimpan hanya di perangkat ini. " +
                                "Tidak ada akun, server, atau koneksi ke motor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
                            Icon(
                                Icons.Filled.DeleteForever,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(Tokens.SpaceS))
                            Text("Reset semua data", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        item(key = "about") {
            StaggeredEntrance(index = 4, reduceMotion = reduceMotion) {
                Text(
                    "MotoPulse 1.0 · Material You · Data odometer dan servis diisi manual.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item(key = "bottomSpace") { Spacer(Modifier.height(88.dp)) }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val iconTint by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = Motion.microTween(false),
        label = "settingIconTint"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint)
        Spacer(Modifier.size(Tokens.SpaceM))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
