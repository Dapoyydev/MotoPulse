package com.davi.motopulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davi.motopulse.logic.ComponentAssessment
import com.davi.motopulse.logic.DueLogic
import com.davi.motopulse.model.ComponentStatus
import com.davi.motopulse.ui.components.ComponentCard
import com.davi.motopulse.ui.components.EmptyState
import com.davi.motopulse.ui.components.StaggeredEntrance
import com.davi.motopulse.ui.forms.DropdownField
import com.davi.motopulse.ui.theme.Motion
import com.davi.motopulse.ui.theme.Tokens

enum class ComponentSort(val label: String) {
    MENDESAK("Paling mendesak"),
    NAMA("Nama A–Z"),
    SISA_KM("Sisa km terkecil")
}

@Composable
fun ComponentsScreen(
    assessments: List<ComponentAssessment>,
    reduceMotion: Boolean,
    haptic: Boolean,
    onComponentClick: (ComponentAssessment) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<ComponentStatus?>(null) }
    var sort by rememberSaveable { mutableStateOf(ComponentSort.MENDESAK) }

    val visible = remember(assessments, query, filter, sort) {
        val filtered = assessments.filter { a ->
            (filter == null || a.status == filter) &&
                (query.isBlank() || a.component.name.contains(query.trim(), ignoreCase = true))
        }
        when (sort) {
            ComponentSort.MENDESAK -> DueLogic.sortedByUrgency(filtered)
            ComponentSort.NAMA -> filtered.sortedBy { it.component.name.lowercase() }
            ComponentSort.SISA_KM -> filtered.sortedWith(
                compareBy<ComponentAssessment> { it.remainingKm ?: Int.MAX_VALUE }
                    .thenBy { it.remainingDays ?: Long.MAX_VALUE }
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = Tokens.SpaceL, vertical = Tokens.SpaceM),
            verticalArrangement = Arrangement.spacedBy(Tokens.SpaceM)
        ) {
            Text("Komponen", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari komponen") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceS)
            ) {
                FilterChip(
                    selected = filter == null,
                    onClick = { filter = null },
                    label = { Text("Semua") }
                )
                ComponentStatus.entries.forEach { status ->
                    FilterChip(
                        selected = filter == status,
                        onClick = { filter = if (filter == status) null else status },
                        label = { Text(status.label) }
                    )
                }
            }
            DropdownField(
                label = "Urutkan",
                options = ComponentSort.entries,
                selected = sort,
                optionLabel = { it.label },
                onSelect = { sort = it }
            )
        }

        AnimatedContent(
            targetState = visible.isEmpty(),
            transitionSpec = {
                fadeIn(Motion.microTween(reduceMotion)) togetherWith
                    fadeOut(Motion.microTween(reduceMotion))
            },
            label = "componentsEmpty"
        ) { isEmpty ->
            if (isEmpty) {
                EmptyState(
                    icon = if (assessments.isEmpty()) Icons.Filled.Build else Icons.Filled.SearchOff,
                    title = if (assessments.isEmpty()) {
                        "Belum ada komponen"
                    } else {
                        "Tidak ada yang cocok"
                    },
                    message = if (assessments.isEmpty()) {
                        "Tambahkan komponen lewat tombol + di kanan bawah."
                    } else {
                        "Coba ubah kata kunci atau filter statusnya."
                    },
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
                    itemsIndexed(visible, key = { _, a -> a.component.id }) { index, assessment ->
                        StaggeredEntrance(
                            index = index,
                            reduceMotion = reduceMotion,
                            modifier = Modifier.animateItem()
                        ) {
                            ComponentCard(
                                assessment = assessment,
                                reduceMotion = reduceMotion,
                                haptic = haptic,
                                onClick = { onComponentClick(assessment) }
                            )
                        }
                    }
                    item(key = "bottomSpace") { Spacer(Modifier.height(88.dp)) }
                }
            }
        }
    }
}
