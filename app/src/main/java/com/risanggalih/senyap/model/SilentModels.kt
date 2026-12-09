package com.risanggalih.senyap.model

import java.util.Calendar
import java.util.UUID

enum class RingerTarget(val labelId: String) {
    NORMAL("Bunyi"),
    VIBRATE("Getar"),
    SILENT("Senyap")
}

enum class ScheduleActionType(val label: String, val description: String) {
    RANGE_SILENT_TO_SOUND(
        label = "Silent → Bunyi",
        description = "Otomatis silent di jam mulai, lalu bunyi lagi di jam selesai"
    ),
    SILENT_ONLY(
        label = "Hanya Silent",
        description = "Ubah ke mode senyap/getar pada jam yang ditentukan"
    ),
    SOUND_ONLY(
        label = "Hanya Bunyi",
        description = "Aktifkan suara dering pada jam yang ditentukan"
    )
}

data class SilentSchedule(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val actionType: ScheduleActionType = ScheduleActionType.RANGE_SILENT_TO_SOUND,
    val silentTarget: RingerTarget = RingerTarget.SILENT,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int = 6,
    val endMinute: Int = 0,
    val hasBreak: Boolean = false,
    val breakStartHour: Int = 12,
    val breakStartMinute: Int = 0,
    val breakEndHour: Int = 13,
    val breakEndMinute: Int = 0,
    val skipHolidays: Boolean = false,
    val daysOfWeek: Set<Int> = emptySet(), // Calendar.SUNDAY..Calendar.SATURDAY; empty = sekali jalan
    val enabled: Boolean = true,
    val restoreVolumePercent: Int? = null
) {
    fun formattedStartTime(): String = String.format("%02d:%02d", startHour, startMinute)

    fun formattedEndTime(): String = String.format("%02d:%02d", endHour, endMinute)

    fun formattedBreakRange(): String = String.format(
        "%02d:%02d–%02d:%02d",
        breakStartHour,
        breakStartMinute,
        breakEndHour,
        breakEndMinute
    )

    fun formattedDays(): String {
        if (daysOfWeek.isEmpty()) return "Sekali jalan"
        if (daysOfWeek.size == 7) return "Setiap hari"
        val weekdays = setOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY
        )
        val weekend = setOf(Calendar.SATURDAY, Calendar.SUNDAY)
        if (daysOfWeek == weekdays) return "Senin – Jumat"
        if (daysOfWeek == weekend) return "Akhir pekan"

        val orderedDays = listOf(
            Calendar.MONDAY to "Sen",
            Calendar.TUESDAY to "Sel",
            Calendar.WEDNESDAY to "Rab",
            Calendar.THURSDAY to "Kam",
            Calendar.FRIDAY to "Jum",
            Calendar.SATURDAY to "Sab",
            Calendar.SUNDAY to "Min"
        )
        return orderedDays.filter { daysOfWeek.contains(it.first) }.joinToString(", ") { it.second }
    }
}
