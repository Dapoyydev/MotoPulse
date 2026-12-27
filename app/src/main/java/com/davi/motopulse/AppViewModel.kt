package com.davi.motopulse

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.davi.motopulse.data.MotoPulseRepository
import com.davi.motopulse.model.AppData
import com.davi.motopulse.model.AppSettings
import com.davi.motopulse.model.KirianSetup
import com.davi.motopulse.model.MaintenanceComponent
import com.davi.motopulse.model.Motorcycle
import com.davi.motopulse.model.ServiceRecord
import kotlin.math.max

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MotoPulseRepository(application)

    var data: AppData by mutableStateOf(repository.load())
        private set

    private fun commit(next: AppData) {
        data = next
        repository.save(next)
    }

    fun updateOdometer(km: Int) {
        commit(
            data.copy(
                motorcycle = data.motorcycle.copy(odometerKm = km, odometerSet = true)
            )
        )
    }

    fun updateMotorcycle(motorcycle: Motorcycle) {
        commit(data.copy(motorcycle = motorcycle))
    }

    fun saveComponent(component: MaintenanceComponent) {
        val exists = data.components.any { it.id == component.id }
        val next = if (exists) {
            data.components.map { if (it.id == component.id) component else it }
        } else {
            data.components + component
        }
        commit(data.copy(components = next))
    }

    fun deleteComponent(id: String) {
        // History entries keep their component-name snapshot, so they stay readable.
        commit(data.copy(components = data.components.filterNot { it.id == id }))
    }

    fun addService(record: ServiceRecord) {
        val components = data.components.map { c ->
            if (c.id != record.componentId) {
                c
            } else {
                // Backfilling an older service must not move the component's
                // baseline backwards when a newer service is already known.
                val baselineDay = c.lastServiceEpochDay
                val baselineOdo = c.lastServiceOdometerKm
                val recordIsNewer = baselineDay == null ||
                    record.epochDay > baselineDay ||
                    (record.epochDay == baselineDay &&
                        (baselineOdo == null || record.odometerKm >= baselineOdo))
                if (recordIsNewer) {
                    c.copy(
                        lastServiceEpochDay = record.epochDay,
                        lastServiceOdometerKm = record.odometerKm
                    )
                } else {
                    c
                }
            }
        }
        val motorcycle = data.motorcycle.copy(
            odometerKm = max(data.motorcycle.odometerKm, record.odometerKm),
            odometerSet = true
        )
        commit(
            data.copy(
                components = components,
                history = listOf(record) + data.history,
                motorcycle = motorcycle
            )
        )
    }

    fun deleteService(id: String) {
        val removed = data.history.firstOrNull { it.id == id } ?: return
        val remaining = data.history.filterNot { it.id == id }
        val latestForComponent = remaining
            .filter { it.componentId == removed.componentId }
            .maxWithOrNull(compareBy<ServiceRecord> { it.epochDay }.thenBy { it.odometerKm })
        val components = data.components.map { c ->
            // Only recompute the baseline when the deleted record is the one
            // the baseline currently points at. Otherwise the baseline may
            // have been entered manually and must be left alone.
            val baselineCameFromRemoved = c.id == removed.componentId &&
                c.lastServiceEpochDay == removed.epochDay &&
                c.lastServiceOdometerKm == removed.odometerKm
            if (baselineCameFromRemoved) {
                c.copy(
                    lastServiceEpochDay = latestForComponent?.epochDay,
                    lastServiceOdometerKm = latestForComponent?.odometerKm
                )
            } else c
        }
        commit(data.copy(components = components, history = remaining))
    }

    fun updateKirian(kirian: KirianSetup) {
        commit(data.copy(kirian = kirian))
    }

    fun updateSettings(settings: AppSettings) {
        commit(data.copy(settings = settings))
    }

    fun resetAll() {
        data = repository.reset()
    }
}
