package com.davi.motopulse.model

import java.util.UUID

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class ComponentStatus(val label: String) {
    AMAN("Aman"),
    SIAP("Siap servis"),
    LEWAT("Lewat jadwal"),
    BELUM("Belum dicatat")
}

data class Motorcycle(
    val name: String = "Yamaha NMAX Old",
    val year: Int = 2018,
    val plate: String = "",
    val odometerKm: Int = 0,
    val odometerSet: Boolean = false
)

data class MaintenanceComponent(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val iconKey: String = "build",
    val intervalKm: Int? = null,
    val intervalMonths: Int? = null,
    val lastServiceEpochDay: Long? = null,
    val lastServiceOdometerKm: Int? = null,
    val notes: String = ""
)

data class ServiceRecord(
    val id: String = UUID.randomUUID().toString(),
    val componentId: String,
    val componentName: String,
    val epochDay: Long,
    val odometerKm: Int,
    val costRupiah: Long = 0L,
    val workshop: String = "",
    val notes: String = ""
)

data class KirianSetup(
    val roller: String = "11 gram rata",
    val cvtSpring: String = "1000 rpm",
    val clutchSpring: String = "1000 rpm",
    val pulley: String = "13,5 derajat, kerok jalur",
    val clutchBell: String = "Mangkok kartel",
    val installedEpochDay: Long? = null,
    val installedOdometerKm: Int? = null,
    val notes: String = ""
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val haptic: Boolean = true,
    val reduceMotion: Boolean = false
)

data class AppData(
    val motorcycle: Motorcycle = Motorcycle(),
    val components: List<MaintenanceComponent> = seedComponents(),
    val history: List<ServiceRecord> = emptyList(),
    val kirian: KirianSetup = KirianSetup(),
    val settings: AppSettings = AppSettings()
) {
    companion object {
        fun seed(): AppData = AppData()
    }
}

fun seedComponents(): List<MaintenanceComponent> = listOf(
    MaintenanceComponent(name = "Oli mesin", iconKey = "oil", intervalKm = 2_000, intervalMonths = 3),
    MaintenanceComponent(name = "Oli gardan", iconKey = "gear", intervalKm = 8_000, intervalMonths = 12),
    MaintenanceComponent(name = "Servis CVT", iconKey = "cvt", intervalKm = 8_000, intervalMonths = 12),
    MaintenanceComponent(name = "V-belt", iconKey = "belt", intervalKm = 24_000, intervalMonths = 24),
    MaintenanceComponent(name = "Roller", iconKey = "roller", intervalKm = 12_000, intervalMonths = 12),
    MaintenanceComponent(name = "Kampas ganda", iconKey = "clutch", intervalKm = 20_000, intervalMonths = 24),
    MaintenanceComponent(name = "Kampas rem", iconKey = "brake", intervalKm = 10_000, intervalMonths = 12),
    MaintenanceComponent(name = "Busi", iconKey = "spark", intervalKm = 8_000, intervalMonths = 12),
    MaintenanceComponent(name = "Ban", iconKey = "tire", intervalKm = 15_000, intervalMonths = 24),
    MaintenanceComponent(name = "Aki", iconKey = "battery", intervalKm = null, intervalMonths = 24),
    MaintenanceComponent(name = "Air radiator", iconKey = "coolant", intervalKm = 10_000, intervalMonths = 24),
    MaintenanceComponent(name = "Filter udara", iconKey = "filter", intervalKm = 12_000, intervalMonths = 12)
)
