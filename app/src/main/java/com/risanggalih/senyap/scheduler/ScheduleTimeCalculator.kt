package com.risanggalih.senyap.scheduler

import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule
import java.util.Calendar
import java.util.TimeZone

data class ActiveSessionInfo(
    val scheduleId: String,
    val scheduleName: String,
    val endHour: Int,
    val endMinute: Int,
    val remainingMinutes: Int,
    val progress: Float
)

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

    fun activeSessionInfo(
        schedules: List<SilentSchedule>,
        nowMillis: Long,
        customOffDays: Set<String> = emptySet(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): ActiveSessionInfo? {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val todayDow = cal.get(Calendar.DAY_OF_WEEK)
        val yesterdayDow = if (todayDow == Calendar.SUNDAY) Calendar.SATURDAY else todayDow - 1
        val isHolidayToday = HolidayCalendar.isOffDay(nowMillis, customOffDays, timeZone)

        for (s in schedules) {
            if (!s.enabled || s.actionType != ScheduleActionType.RANGE_SILENT_TO_SOUND) continue
            if (s.skipHolidays && isHolidayToday) continue

            val startMin = s.startHour * 60 + s.startMinute
            val endMin = s.endHour * 60 + s.endMinute

            if (endMin > startMin) {
                if (s.daysOfWeek.isNotEmpty() && !s.daysOfWeek.contains(todayDow)) continue
                if (nowMin in startMin until endMin) {
                    if (s.hasBreak) {
                        val bStart = s.breakStartHour * 60 + s.breakStartMinute
                        val bEnd = s.breakEndHour * 60 + s.breakEndMinute
                        if (nowMin in bStart until bEnd) continue
                        if (nowMin < bStart) {
                            val total = (bStart - startMin).coerceAtLeast(1)
                            val elapsed = (nowMin - startMin).coerceAtLeast(0)
                            return ActiveSessionInfo(
                                scheduleId = s.id,
                                scheduleName = s.name,
                                endHour = s.breakStartHour,
                                endMinute = s.breakStartMinute,
                                remainingMinutes = (bStart - nowMin).coerceAtLeast(1),
                                progress = (elapsed.toFloat() / total).coerceIn(0f, 1f)
                            )
                        } else {
                            val total = (endMin - bEnd).coerceAtLeast(1)
                            val elapsed = (nowMin - bEnd).coerceAtLeast(0)
                            return ActiveSessionInfo(
                                scheduleId = s.id,
                                scheduleName = s.name,
                                endHour = s.endHour,
                                endMinute = s.endMinute,
                                remainingMinutes = (endMin - nowMin).coerceAtLeast(1),
                                progress = (elapsed.toFloat() / total).coerceIn(0f, 1f)
                            )
                        }
                    }
                    val total = (endMin - startMin).coerceAtLeast(1)
                    val elapsed = (nowMin - startMin).coerceAtLeast(0)
                    return ActiveSessionInfo(
                        scheduleId = s.id,
                        scheduleName = s.name,
                        endHour = s.endHour,
                        endMinute = s.endMinute,
                        remainingMinutes = (endMin - nowMin).coerceAtLeast(1),
                        progress = (elapsed.toFloat() / total).coerceIn(0f, 1f)
                    )
                }
            } else {
                // Overnight schedule (e.g. 22:00 -> 06:00)
                val inEvening = nowMin >= startMin && (s.daysOfWeek.isEmpty() || s.daysOfWeek.contains(todayDow))
                val inMorning = nowMin < endMin && (s.daysOfWeek.isEmpty() || s.daysOfWeek.contains(yesterdayDow))
                if (inEvening || inMorning) {
                    val total = (24 * 60 - startMin + endMin).coerceAtLeast(1)
                    val elapsed = if (inEvening) (nowMin - startMin) else (24 * 60 - startMin + nowMin)
                    return ActiveSessionInfo(
                        scheduleId = s.id,
                        scheduleName = s.name,
                        endHour = s.endHour,
                        endMinute = s.endMinute,
                        remainingMinutes = (total - elapsed).coerceAtLeast(1),
                        progress = (elapsed.toFloat() / total).coerceIn(0f, 1f)
                    )
                }
            }
        }
        return null
    }
}
