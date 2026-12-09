package com.risanggalih.senyap.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule
import java.util.Calendar

class ScheduleRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getSchedules(): List<SilentSchedule> {
        ensureStarterPresets()
        val json = prefs.getString(KEY_SCHEDULES, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SilentSchedule>>() {}.type
            gson.fromJson<List<SilentSchedule>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSchedules(schedules: List<SilentSchedule>) {
        prefs.edit().putString(KEY_SCHEDULES, gson.toJson(schedules)).apply()
    }

    fun upsertSchedule(schedule: SilentSchedule): List<SilentSchedule> {
        val current = getSchedules().toMutableList()
        val index = current.indexOfFirst { it.id == schedule.id }
        if (index >= 0) {
            current[index] = schedule
        } else {
            current.add(0, schedule)
        }
        saveSchedules(current)
        return current
    }

    fun deleteSchedule(id: String): List<SilentSchedule> {
        val updated = getSchedules().filterNot { it.id == id }
        saveSchedules(updated)
        return updated
    }

    fun toggleSchedule(id: String, enabled: Boolean): List<SilentSchedule> {
        val updated = getSchedules().map {
            if (it.id == id) it.copy(enabled = enabled) else it
        }
        saveSchedules(updated)
        return updated
    }

    fun getCustomOffDays(): Set<String> {
        return prefs.getStringSet(KEY_CUSTOM_OFF_DAYS, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleCustomOffDay(dateKey: String): Set<String> {
        val current = getCustomOffDays().toMutableSet()
        if (current.contains(dateKey)) {
            current.remove(dateKey)
        } else {
            current.add(dateKey)
        }
        prefs.edit().putStringSet(KEY_CUSTOM_OFF_DAYS, current).apply()
        return current
    }

    fun getSavedNormalVolume(): Int = prefs.getInt(KEY_SAVED_VOLUME, -1)

    fun saveNormalVolume(volume: Int) {
        if (volume > 0) {
            prefs.edit().putInt(KEY_SAVED_VOLUME, volume).apply()
        }
    }

    fun getQuickTimerEndMillis(): Long = prefs.getLong(KEY_QUICK_TIMER_END, 0L)

    fun setQuickTimerEndMillis(endMillis: Long) {
        prefs.edit().putLong(KEY_QUICK_TIMER_END, endMillis).apply()
    }

    fun clearQuickTimer() {
        prefs.edit().remove(KEY_QUICK_TIMER_END).apply()
    }

    private fun ensureStarterPresets() {
        if (prefs.getBoolean(KEY_STARTERS_CREATED, false)) return
        val weekdays = setOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY
        )
        val allDays = weekdays + setOf(Calendar.SATURDAY, Calendar.SUNDAY)
        val starters = listOf(
            SilentSchedule(
                id = "preset_office",
                name = "Jam Kerja Kantor",
                actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND,
                silentTarget = RingerTarget.SILENT,
                startHour = 8,
                startMinute = 0,
                endHour = 17,
                endMinute = 0,
                hasBreak = true,
                breakStartHour = 12,
                breakStartMinute = 0,
                breakEndHour = 13,
                breakEndMinute = 0,
                skipHolidays = true,
                daysOfWeek = weekdays,
                enabled = false
            ),
            SilentSchedule(
                id = "preset_sleep",
                name = "Tidur Malam",
                actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND,
                silentTarget = RingerTarget.SILENT,
                startHour = 22,
                startMinute = 0,
                endHour = 6,
                endMinute = 0,
                daysOfWeek = allDays,
                enabled = false
            )
        )
        prefs.edit()
            .putString(KEY_SCHEDULES, gson.toJson(starters))
            .putBoolean(KEY_STARTERS_CREATED, true)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "senyap_prefs"
        private const val KEY_SCHEDULES = "schedules_json"
        private const val KEY_STARTERS_CREATED = "starters_created"
        private const val KEY_CUSTOM_OFF_DAYS = "custom_off_days"
        private const val KEY_SAVED_VOLUME = "saved_normal_volume"
        private const val KEY_QUICK_TIMER_END = "quick_timer_end_millis"
    }
}
