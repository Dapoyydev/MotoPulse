package com.davi.motopulse.data

import android.content.Context
import com.davi.motopulse.model.AppData
import com.davi.motopulse.model.AppSettings
import com.davi.motopulse.model.KirianSetup
import com.davi.motopulse.model.MaintenanceComponent
import com.davi.motopulse.model.Motorcycle
import com.davi.motopulse.model.ServiceRecord
import com.davi.motopulse.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local persistence with SharedPreferences + built-in org.json.
 * Deliberately dependency-light so the project compiles anywhere and
 * data stays fully on-device (no account, no server).
 */
class MotoPulseRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppData {
        val raw = prefs.getString(KEY_DATA, null) ?: return AppData.seed()
        return try {
            decode(JSONObject(raw))
        } catch (_: Exception) {
            // Keep the unreadable payload instead of silently discarding it.
            // The next save may replace KEY_DATA, but this backup remains
            // available for manual recovery.
            prefs.edit().putString(KEY_CORRUPT_BACKUP, raw).apply()
            AppData.seed()
        }
    }

    fun save(data: AppData) {
        prefs.edit().putString(KEY_DATA, encode(data).toString()).apply()
    }

    fun reset(): AppData {
        val seed = AppData.seed()
        save(seed)
        return seed
    }

    private fun encode(data: AppData): JSONObject = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("motorcycle", JSONObject().apply {
            put("name", data.motorcycle.name)
            put("year", data.motorcycle.year)
            put("plate", data.motorcycle.plate)
            put("odometerKm", data.motorcycle.odometerKm)
            put("odometerSet", data.motorcycle.odometerSet)
        })
        put("components", JSONArray().apply {
            data.components.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("iconKey", c.iconKey)
                    putNullableInt("intervalKm", c.intervalKm)
                    putNullableInt("intervalMonths", c.intervalMonths)
                    putNullableLong("lastServiceEpochDay", c.lastServiceEpochDay)
                    putNullableInt("lastServiceOdometerKm", c.lastServiceOdometerKm)
                    put("notes", c.notes)
                })
            }
        })
        put("history", JSONArray().apply {
            data.history.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("componentId", r.componentId)
                    put("componentName", r.componentName)
                    put("epochDay", r.epochDay)
                    put("odometerKm", r.odometerKm)
                    put("costRupiah", r.costRupiah)
                    put("workshop", r.workshop)
                    put("notes", r.notes)
                })
            }
        })
        put("kirian", JSONObject().apply {
            put("roller", data.kirian.roller)
            put("cvtSpring", data.kirian.cvtSpring)
            put("clutchSpring", data.kirian.clutchSpring)
            put("pulley", data.kirian.pulley)
            put("clutchBell", data.kirian.clutchBell)
            putNullableLong("installedEpochDay", data.kirian.installedEpochDay)
            putNullableInt("installedOdometerKm", data.kirian.installedOdometerKm)
            put("notes", data.kirian.notes)
        })
        put("settings", JSONObject().apply {
            put("themeMode", data.settings.themeMode.name)
            put("dynamicColor", data.settings.dynamicColor)
            put("haptic", data.settings.haptic)
            put("reduceMotion", data.settings.reduceMotion)
        })
    }

    private fun decode(root: JSONObject): AppData {
        val m = root.optJSONObject("motorcycle") ?: JSONObject()
        val motorcycle = Motorcycle(
            name = m.optString("name", "Yamaha NMAX Old"),
            year = m.optInt("year", 2018),
            plate = m.optString("plate", ""),
            odometerKm = m.optInt("odometerKm", 0),
            odometerSet = m.optBoolean("odometerSet", false)
        )
        val components = mutableListOf<MaintenanceComponent>()
        val compArray = root.optJSONArray("components")
        if (compArray != null) {
            for (i in 0 until compArray.length()) {
                val c = compArray.optJSONObject(i) ?: continue
                components += MaintenanceComponent(
                    id = c.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    name = c.optString("name", "Komponen"),
                    iconKey = c.optString("iconKey", "build"),
                    intervalKm = c.nullableInt("intervalKm"),
                    intervalMonths = c.nullableInt("intervalMonths"),
                    lastServiceEpochDay = c.nullableLong("lastServiceEpochDay"),
                    lastServiceOdometerKm = c.nullableInt("lastServiceOdometerKm"),
                    notes = c.optString("notes", "")
                )
            }
        }
        val history = mutableListOf<ServiceRecord>()
        val histArray = root.optJSONArray("history")
        if (histArray != null) {
            for (i in 0 until histArray.length()) {
                val r = histArray.optJSONObject(i) ?: continue
                history += ServiceRecord(
                    id = r.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    componentId = r.optString("componentId", ""),
                    componentName = r.optString("componentName", "Komponen"),
                    epochDay = r.optLong("epochDay", 0L),
                    odometerKm = r.optInt("odometerKm", 0),
                    costRupiah = r.optLong("costRupiah", 0L),
                    workshop = r.optString("workshop", ""),
                    notes = r.optString("notes", "")
                )
            }
        }
        val k = root.optJSONObject("kirian") ?: JSONObject()
        val kirian = KirianSetup(
            roller = k.optString("roller", "11 gram rata"),
            cvtSpring = k.optString("cvtSpring", "1000 rpm"),
            clutchSpring = k.optString("clutchSpring", "1000 rpm"),
            pulley = k.optString("pulley", "13,5 derajat, kerok jalur"),
            clutchBell = k.optString("clutchBell", "Mangkok kartel"),
            installedEpochDay = k.nullableLong("installedEpochDay"),
            installedOdometerKm = k.nullableInt("installedOdometerKm"),
            notes = k.optString("notes", "")
        )
        val s = root.optJSONObject("settings") ?: JSONObject()
        val settings = AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(s.optString("themeMode", "SYSTEM")) }
                .getOrDefault(ThemeMode.SYSTEM),
            dynamicColor = s.optBoolean("dynamicColor", true),
            haptic = s.optBoolean("haptic", true),
            reduceMotion = s.optBoolean("reduceMotion", false)
        )
        return AppData(
            motorcycle = motorcycle,
            // A missing array means old/partial data and falls back to the
            // seed list. An explicitly empty array is a real user choice:
            // deleting every component must survive an app restart.
            components = if (compArray == null) AppData.seed().components else components,
            history = history,
            kirian = kirian,
            settings = settings
        )
    }

    private fun JSONObject.putNullableInt(key: String, value: Int?) {
        if (value == null) put(key, JSONObject.NULL) else put(key, value)
    }

    private fun JSONObject.putNullableLong(key: String, value: Long?) {
        if (value == null) put(key, JSONObject.NULL) else put(key, value)
    }

    private fun JSONObject.nullableInt(key: String): Int? =
        if (!has(key) || isNull(key)) null else optInt(key)

    private fun JSONObject.nullableLong(key: String): Long? =
        if (!has(key) || isNull(key)) null else optLong(key)

    companion object {
        private const val PREFS_NAME = "moto_pulse"
        private const val KEY_DATA = "app_data_v1"
        private const val KEY_CORRUPT_BACKUP = "app_data_corrupt_backup"
        private const val SCHEMA_VERSION = 1
    }
}
