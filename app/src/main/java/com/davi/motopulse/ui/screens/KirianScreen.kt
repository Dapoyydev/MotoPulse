package com.davi.motopulse.ui.screens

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davi.motopulse.logic.formatEpochDay
import com.davi.motopulse.logic.formatKm
import com.davi.motopulse.model.AppData
import com.davi.motopulse.ui.components.AnimatedCard
import com.davi.motopulse.ui.components.StaggeredEntrance
import com.davi.motopulse.ui.theme.Tokens

@Composable
fun KirianScreen(
    data: AppData,
    reduceMotion: Boolean,
    haptic: Boolean,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val k = data.kirian
    val ageKm = if (k.installedOdometerKm != null && data.motorcycle.odometerSet) {
        (data.motorcycle.odometerKm - k.installedOdometerKm).coerceAtLeast(0)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Tokens.SpaceL),
        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceL)
    ) {
        item(key = "header") {
            StaggeredEntrance(index = 0, reduceMotion = reduceMotion) {
                Column(verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs)) {
                    Text("Racikan kirian", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Catatan setup CVT ${data.motorcycle.name} ${data.motorcycle.year} " +
                            "untuk touring, tanjakan, dan harian.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item(key = "setup") {
            StaggeredEntrance(index = 1, reduceMotion = reduceMotion) {
                AnimatedCard(
                    onClick = onEdit,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(Tokens.SpaceL),
                        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Speed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(Modifier.size(Tokens.SpaceS))
                            Text(
                                "Setup terpasang",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        SetupRow("Roller", k.roller)
                        SetupRow("Per CVT", k.cvtSpring)
                        SetupRow("Per sentri", k.clutchSpring)
                        SetupRow("Pulley", k.pulley)
                        SetupRow("Mangkok ganda", k.clutchBell)
                    }
                }
            }
        }
        item(key = "install") {
            StaggeredEntrance(index = 2, reduceMotion = reduceMotion) {
                AnimatedCard(
                    onClick = onEdit,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(Tokens.SpaceL),
                        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
                    ) {
                        Text("Pemasangan", style = MaterialTheme.typography.titleMedium)
                        SetupRow(
                            "Tanggal pasang",
                            k.installedEpochDay?.let { formatEpochDay(it) } ?: "Belum dicatat"
                        )
                        SetupRow(
                            "Odometer pasang",
                            k.installedOdometerKm?.let { formatKm(it) } ?: "Belum dicatat"
                        )
                        SetupRow(
                            "Umur pakai",
                            ageKm?.let { formatKm(it) } ?: "Isi odometer untuk menghitung"
                        )
                        if (k.notes.isNotBlank()) {
                            HorizontalDivider()
                            Text(k.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item(key = "tip") {
            StaggeredEntrance(index = 3, reduceMotion = reduceMotion) {
                AnimatedCard(
                    onClick = null,
                    reduceMotion = reduceMotion,
                    haptic = haptic,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(Tokens.SpaceL),
                        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceS)
                    ) {
                        Text("Pengingat CVT", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Servis CVT berkala membantu roller, V-belt, dan kampas ganda " +
                                "tetap sehat, terutama setelah touring dan tanjakan panjang. " +
                                "Intervalnya bisa diatur di halaman Komponen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item(key = "editButton") {
            StaggeredEntrance(index = 4, reduceMotion = reduceMotion) {
                Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(Tokens.SpaceS))
                    Text("Edit racikan kirian")
                }
            }
        }
        item(key = "bottomSpace") { Spacer(Modifier.height(88.dp)) }
    }
}

@Composable
private fun SetupRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
