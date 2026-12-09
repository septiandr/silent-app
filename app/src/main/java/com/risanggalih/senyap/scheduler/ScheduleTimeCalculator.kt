package com.risanggalih.senyap.scheduler

import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule
import java.util.Calendar
import java.util.TimeZone

object ScheduleTimeCalculator {

    fun nextTriggerMillis(
        nowMillis: Long,
        hour: Int,
        minute: Int,
        daysOfWeek: Set<Int>,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val candidate = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (daysOfWeek.isEmpty()) {
            if (candidate.timeInMillis <= nowMillis) {
                candidate.add(Calendar.DAY_OF_YEAR, 1)
            }
            return candidate.timeInMillis
        }

        for (offset in 0..7) {
            val check = (candidate.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val dow = check.get(Calendar.DAY_OF_WEEK)
            if (daysOfWeek.contains(dow) && check.timeInMillis > nowMillis) {
                return check.timeInMillis
            }
        }

        candidate.add(Calendar.DAY_OF_YEAR, 1)
        return candidate.timeInMillis
    }

    fun endDaysForSchedule(schedule: SilentSchedule): Set<Int> {
        if (schedule.daysOfWeek.isEmpty()) return emptySet()
        val startTotal = schedule.startHour * 60 + schedule.startMinute
        val endTotal = schedule.endHour * 60 + schedule.endMinute
        return if (endTotal <= startTotal) {
            schedule.daysOfWeek.map { day ->
                if (day == Calendar.SATURDAY) Calendar.SUNDAY else day + 1
            }.toSet()
        } else {
            schedule.daysOfWeek
        }
    }

    fun nextEventSummary(schedules: List<SilentSchedule>, nowMillis: Long): String? {
        val enabled = schedules.filter { it.enabled }
        if (enabled.isEmpty()) return null

        var earliestTime = Long.MAX_VALUE
        var earliestLabel: String? = null

        fun consider(timeMs: Long, label: String) {
            if (timeMs < earliestTime) {
                earliestTime = timeMs
                earliestLabel = label
            }
        }

        for (s in enabled) {
            when (s.actionType) {
                ScheduleActionType.RANGE_SILENT_TO_SOUND -> {
                    consider(
                        nextTriggerMillis(nowMillis, s.startHour, s.startMinute, s.daysOfWeek),
                        "${s.silentTarget.labelId} ${s.formattedStartTime()} (${s.name})"
                    )
                    if (s.hasBreak) {
                        consider(
                            nextTriggerMillis(
                                nowMillis,
                                s.breakStartHour,
                                s.breakStartMinute,
                                s.daysOfWeek
                            ),
                            String.format(
                                "Istirahat %02d:%02d (%s)",
                                s.breakStartHour,
                                s.breakStartMinute,
                                s.name
                            )
                        )
                        consider(
                            nextTriggerMillis(
                                nowMillis,
                                s.breakEndHour,
                                s.breakEndMinute,
                                s.daysOfWeek
                            ),
                            String.format(
                                "%s %02d:%02d (%s)",
                                s.silentTarget.labelId,
                                s.breakEndHour,
                                s.breakEndMinute,
                                s.name
                            )
                        )
                    }
                    consider(
                        nextTriggerMillis(nowMillis, s.endHour, s.endMinute, endDaysForSchedule(s)),
                        "Bunyi ${s.formattedEndTime()} (${s.name})"
                    )
                }
                ScheduleActionType.SILENT_ONLY -> {
                    consider(
                        nextTriggerMillis(nowMillis, s.startHour, s.startMinute, s.daysOfWeek),
                        "${s.silentTarget.labelId} ${s.formattedStartTime()} (${s.name})"
                    )
                }
                ScheduleActionType.SOUND_ONLY -> {
                    consider(
                        nextTriggerMillis(nowMillis, s.startHour, s.startMinute, s.daysOfWeek),
                        "Bunyi ${s.formattedStartTime()} (${s.name})"
                    )
                }
            }
        }
        return earliestLabel
    }
}
