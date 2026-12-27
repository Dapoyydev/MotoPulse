package com.davi.motopulse.logic

import com.davi.motopulse.model.ComponentStatus
import com.davi.motopulse.model.MaintenanceComponent
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min

data class ComponentAssessment(
    val component: MaintenanceComponent,
    val status: ComponentStatus,
    val remainingKm: Int?,
    val remainingDays: Long?,
    /** Fraction of the interval used; above 1 when overdue. */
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

    /**
     * The "soon" window never covers more than 1/3 of the interval, so short
     * intervals (e.g. 1 month or 500 km) are not "soon" right after a service.
     */
    private const val SOON_MAX_FRACTION = 3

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
        var soonKm = SOON_KM
        if (component.intervalKm != null && component.intervalKm > 0 && lastOdo != null) {
            // The odometer cannot be below the reading at the last service. When it
            // is (not filled in yet, or outdated), count from the service itself
            // instead of reporting more distance left than the whole interval.
            val effectiveOdo = max(currentOdometerKm, lastOdo)
            dueOdo = lastOdo + component.intervalKm
            remainingKm = dueOdo - effectiveOdo
            kmProgress = (effectiveOdo - lastOdo).toFloat() / component.intervalKm.toFloat()
            soonKm = min(SOON_KM, component.intervalKm / SOON_MAX_FRACTION)
        }

        var remainingDays: Long? = null
        var dueDay: Long? = null
        var timeProgress: Float? = null
        var soonDays = SOON_DAYS
        if (component.intervalMonths != null && component.intervalMonths > 0 && lastDay != null) {
            val lastDate = LocalDate.ofEpochDay(lastDay)
            val dueDate = lastDate.plusMonths(component.intervalMonths.toLong())
            dueDay = dueDate.toEpochDay()
            remainingDays = ChronoUnit.DAYS.between(today, dueDate)
            val totalDays = max(1L, ChronoUnit.DAYS.between(lastDate, dueDate))
            val elapsed = ChronoUnit.DAYS.between(lastDate, today)
            timeProgress = elapsed.toFloat() / totalDays.toFloat()
            soonDays = min(SOON_DAYS, totalDays / SOON_MAX_FRACTION)
        }

        // A partial baseline (for example a date without an odometer for a
        // km-only interval) cannot be assessed yet. Treat it as unrecorded
        // instead of reporting it as safely within schedule.
        if (kmProgress == null && timeProgress == null) {
            return ComponentAssessment(component, ComponentStatus.BELUM, null, null, 0f, null, null)
        }

        val progress = max(kmProgress ?: 0f, timeProgress ?: 0f).coerceAtLeast(0f)
        val overdue = (remainingKm != null && remainingKm < 0) ||
            (remainingDays != null && remainingDays < 0)
        val soon = (remainingKm != null && remainingKm <= soonKm) ||
            (remainingDays != null && remainingDays <= soonDays) ||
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
            progress = progress,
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
                // Progress compares km-based and time-based components fairly.
                .thenByDescending { it.progress }
                .thenBy { it.remainingKm ?: Int.MAX_VALUE }
                .thenBy { it.remainingDays ?: Long.MAX_VALUE }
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
