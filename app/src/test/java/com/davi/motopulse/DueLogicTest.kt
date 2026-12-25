package com.davi.motopulse

import com.davi.motopulse.logic.DueLogic
import com.davi.motopulse.model.ComponentStatus
import com.davi.motopulse.model.MaintenanceComponent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DueLogicTest {
    private val today: LocalDate = LocalDate.of(2026, 12, 25)

    private fun component(
        intervalKm: Int? = 2_000,
        intervalMonths: Int? = 3,
        lastDay: LocalDate? = today.minusDays(10),
        lastOdo: Int? = 10_000
    ) = MaintenanceComponent(
        name = "Oli mesin",
        intervalKm = intervalKm,
        intervalMonths = intervalMonths,
        lastServiceEpochDay = lastDay?.toEpochDay(),
        lastServiceOdometerKm = lastOdo
    )

    @Test
    fun `belum dicatat when no last service`() {
        val result = DueLogic.assess(
            component(lastDay = null, lastOdo = null),
            currentOdometerKm = 12_000,
            today = today
        )
        assertEquals(ComponentStatus.BELUM, result.status)
        assertNull(result.remainingKm)
        assertNull(result.remainingDays)
    }

    @Test
    fun `aman when far from due`() {
        val result = DueLogic.assess(component(), 10_500, today)
        assertEquals(ComponentStatus.AMAN, result.status)
        assertEquals(1_500, result.remainingKm)
    }

    @Test
    fun `siap when remaining km within threshold`() {
        val result = DueLogic.assess(component(), 11_700, today)
        assertEquals(ComponentStatus.SIAP, result.status)
        assertEquals(300, result.remainingKm)
    }

    @Test
    fun `lewat when odometer passes due`() {
        val result = DueLogic.assess(component(), 12_100, today)
        assertEquals(ComponentStatus.LEWAT, result.status)
        assertEquals(-100, result.remainingKm)
    }

    @Test
    fun `lewat by time even when km remains`() {
        val result = DueLogic.assess(
            component(lastDay = today.minusMonths(4), lastOdo = 10_000),
            currentOdometerKm = 10_100,
            today = today
        )
        assertEquals(ComponentStatus.LEWAT, result.status)
        assertTrue((result.remainingDays ?: 0) < 0)
    }

    @Test
    fun `time only component works without km interval`() {
        val result = DueLogic.assess(
            component(intervalKm = null, intervalMonths = 24, lastOdo = null),
            currentOdometerKm = 50_000,
            today = today
        )
        assertEquals(ComponentStatus.AMAN, result.status)
        assertNull(result.remainingKm)
        assertTrue((result.remainingDays ?: 0) > 30)
    }

    @Test
    fun `health score null when nothing recorded and drops when overdue`() {
        val unrecorded = listOf(
            DueLogic.assess(component(lastDay = null, lastOdo = null), 0, today)
        )
        assertNull(DueLogic.healthScore(unrecorded))

        val healthy = listOf(DueLogic.assess(component(), 10_100, today))
        val overdue = listOf(DueLogic.assess(component(), 13_000, today))
        assertTrue((DueLogic.healthScore(healthy) ?: 0) > (DueLogic.healthScore(overdue) ?: 100))
    }

    @Test
    fun `urgency sorting puts overdue first`() {
        val aman = DueLogic.assess(component(), 10_100, today)
        val lewat = DueLogic.assess(
            component().copy(name = "V-belt"),
            13_000,
            today
        )
        val belum = DueLogic.assess(
            component(lastDay = null, lastOdo = null).copy(name = "Busi"),
            10_100,
            today
        )
        val sorted = DueLogic.sortedByUrgency(listOf(aman, belum, lewat))
        assertEquals(ComponentStatus.LEWAT, sorted.first().status)
        assertEquals(ComponentStatus.AMAN, sorted.last().status)
    }
}
