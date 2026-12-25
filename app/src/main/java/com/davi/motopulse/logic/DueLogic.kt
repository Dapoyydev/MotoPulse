package com.davi.motopulse.logic

import com.davi.motopulse.model.ComponentStatus
import com.davi.motopulse.model.MaintenanceComponent
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max

data class ComponentAssessment(
    val component: MaintenanceComponent,
    val status: ComponentStatus,
    val remainingKm: Int?,
    val remainingDays: Long?,
    val progress: Float,
    val dueEpochDay: Long?,
    val dueOdometerKm: Int?
) {
    val isRecorded: Boolean get() = status != ComponentStatus.BELUM
}

object DueLogic {
    const val SOON_KM = 500
    const val SOON_DAYS = 30L
    const val SOON_PROGRESS = 0.85f

    fun assess(
        component: MaintenanceComponent,
        currentOdometerKm: Int,
        today: LocalDate = LocalDate.now()
    ): ComponentAssessment {
        val lastDay = component.lastServiceEpochDay
        val lastOdo = component.lastServiceOdometerKm
        if (lastDay == null && lastOdo == null) {
            return ComponentAssessment(component, ComponentStatus.BELUM, null, null, 0f, null, null)
        }

        var remainingKm: Int? = null
        var dueOdo: Int? = null
        var kmProgress: Float? = null
        if (component.intervalKm != null && component.intervalKm > 0 && lastOdo != null) {
            dueOdo = lastOdo + component.intervalKm
            remainingKm = dueOdo - currentOdometerKm
            kmProgress = (currentOdometerKm - lastOdo).toFloat() / component.intervalKm.toFloat()
        }

        var remainingDays: Long? = null
        var dueDay: Long? = null
        var timeProgress: Float? = null
        if (component.intervalMonths != null && component.intervalMonths > 0 && lastDay != null) {
            val lastDate = LocalDate.ofEpochDay(lastDay)
            val dueDate = lastDate.plusMonths(component.intervalMonths.toLong())
            dueDay = dueDate.toEpochDay()
            remainingDays = ChronoUnit.DAYS.between(today, dueDate)
            val totalDays = max(1L, ChronoUnit.DAYS.between(lastDate, dueDate))
            val elapsed = ChronoUnit.DAYS.between(lastDate, today)
            timeProgress = elapsed.toFloat() / totalDays.toFloat()
        }

        val progress = max(kmProgress ?: 0f, timeProgress ?: 0f)
        val overdue = (remainingKm != null && remainingKm < 0) ||
            (remainingDays != null && remainingDays < 0)
        val soon = (remainingKm != null && remainingKm <= SOON_KM) ||
            (remainingDays != null && remainingDays <= SOON_DAYS) ||
            progress >= SOON_PROGRESS
        val status = when {
            overdue -> ComponentStatus.LEWAT
            soon -> ComponentStatus.SIAP
            else -> ComponentStatus.AMAN
        }
        return ComponentAssessment(
            component = component,
            status = status,
            remainingKm = remainingKm,
            remainingDays = remainingDays,
            progress = progress.coerceIn(0f, 1.25f),
            dueEpochDay = dueDay,
            dueOdometerKm = dueOdo
        )
    }

    fun assessAll(
        components: List<MaintenanceComponent>,
        currentOdometerKm: Int,
        today: LocalDate = LocalDate.now()
    ): List<ComponentAssessment> = components.map { assess(it, currentOdometerKm, today) }

    /** Lower is more urgent. */
    fun urgencyRank(a: ComponentAssessment): Int = when (a.status) {
        ComponentStatus.LEWAT -> 0
        ComponentStatus.SIAP -> 1
        ComponentStatus.BELUM -> 2
        ComponentStatus.AMAN -> 3
    }

    fun sortedByUrgency(list: List<ComponentAssessment>): List<ComponentAssessment> =
        list.sortedWith(
            compareBy<ComponentAssessment> { urgencyRank(it) }
                .thenBy { it.remainingKm ?: Int.MAX_VALUE }
                .thenBy { it.remainingDays ?: Long.MAX_VALUE }
                .thenByDescending { it.progress }
                .thenBy { it.component.name.lowercase() }
        )

    /** 0..100, or null when nothing has been recorded yet. */
    fun healthScore(list: List<ComponentAssessment>): Int? {
        val recorded = list.filter { it.isRecorded }
        if (recorded.isEmpty()) return null
        val penalty = recorded.sumOf { a ->
            val base = a.progress.coerceIn(0f, 1f).toDouble() * 55.0
            val extra = when (a.status) {
                ComponentStatus.LEWAT -> 45.0
                ComponentStatus.SIAP -> 18.0
                else -> 0.0
            }
            base + extra
        } / recorded.size
        return (100.0 - penalty).toInt().coerceIn(0, 100)
    }
}
