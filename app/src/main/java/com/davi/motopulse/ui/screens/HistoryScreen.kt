package com.davi.motopulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davi.motopulse.logic.formatEpochDay
import com.davi.motopulse.logic.formatKm
import com.davi.motopulse.logic.formatRupiah
import com.davi.motopulse.model.ServiceRecord
import com.davi.motopulse.ui.components.AnimatedCard
import com.davi.motopulse.ui.components.EmptyState
import com.davi.motopulse.ui.components.StaggeredEntrance
import com.davi.motopulse.ui.theme.Motion
import com.davi.motopulse.ui.theme.Tokens

@Composable
fun HistoryScreen(
    history: List<ServiceRecord>,
    reduceMotion: Boolean,
    haptic: Boolean,
    onDelete: (ServiceRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val sorted = history.sortedWith(
        compareByDescending<ServiceRecord> { it.epochDay }
            .thenByDescending { it.odometerKm }
    )
    val totalCost = sorted.sumOf { it.costRupiah }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = Tokens.SpaceL, vertical = Tokens.SpaceM),
            verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs)
        ) {
            Text("Riwayat servis", style = MaterialTheme.typography.headlineMedium)
            AnimatedContent(
                targetState = sorted.size to totalCost,
                transitionSpec = {
                    fadeIn(Motion.microTween(reduceMotion)) togetherWith
                        fadeOut(Motion.microTween(reduceMotion))
                },
                label = "historySummary"
            ) { (count, cost) ->
                Text(
                    if (count == 0) {
                        "Catatan servis kamu akan muncul di sini."
                    } else {
                        "$count catatan · total biaya tercatat ${formatRupiah(cost)}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedContent(
            targetState = sorted.isEmpty(),
            transitionSpec = {
                fadeIn(Motion.microTween(reduceMotion)) togetherWith
                    fadeOut(Motion.microTween(reduceMotion))
            },
            label = "historyEmpty"
        ) { isEmpty ->
            if (isEmpty) {
                EmptyState(
                    icon = Icons.Filled.History,
                    title = "Belum ada riwayat",
                    message = "Catat servis pertama lewat tombol + lalu pilih Catat servis.",
                    reduceMotion = reduceMotion
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = Tokens.SpaceL,
                        end = Tokens.SpaceL,
                        bottom = Tokens.SpaceL
                    ),
                    verticalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
                ) {
                    itemsIndexed(sorted, key = { _, r -> r.id }) { index, record ->
                        StaggeredEntrance(
                            index = index,
                            reduceMotion = reduceMotion,
                            modifier = Modifier.animateItem()
                        ) {
                            AnimatedCard(
                                onClick = null,
                                reduceMotion = reduceMotion,
                                haptic = haptic,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(Tokens.SpaceL),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            record.componentName,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            "${formatEpochDay(record.epochDay)} · " +
                                                formatKm(record.odometerKm),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (record.costRupiah > 0) {
                                            Text(
                                                formatRupiah(record.costRupiah),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (record.workshop.isNotBlank()) {
                                            Text(
                                                record.workshop,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (record.notes.isNotBlank()) {
                                            Spacer(Modifier.height(Tokens.SpaceXs))
                                            Text(
                                                record.notes,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDelete(record) }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Hapus riwayat ${record.componentName}",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item(key = "bottomSpace") { Spacer(Modifier.height(88.dp)) }
                }
            }
        }
    }
}
