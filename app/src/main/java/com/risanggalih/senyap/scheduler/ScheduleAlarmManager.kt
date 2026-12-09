package com.risanggalih.senyap.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.risanggalih.senyap.data.ScheduleRepository
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule

object ScheduleAlarmManager {

    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"
    const val EXTRA_TARGET_MODE = "extra_target_mode"
    const val EXTRA_IS_END_EVENT = "extra_is_end_event"
    const val EXTRA_IS_QUICK_TIMER = "extra_is_quick_timer"
    const val EXTRA_RESTORE_VOLUME = "extra_restore_volume"

    private const val QUICK_TIMER_REQ_CODE = 999_001
    private val ALARM_SLOTS = listOf("_START", "_BREAK_START", "_BREAK_END", "_END")

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun rescheduleAll(context: Context) {
        val repo = ScheduleRepository(context)
        val schedules = repo.getSchedules()
        schedules.forEach { schedule ->
            cancelScheduleAlarms(context, schedule.id)
            if (schedule.enabled) {
                scheduleAlarms(context, schedule)
            }
        }
    }

    fun scheduleAlarms(context: Context, schedule: SilentSchedule) {
        cancelScheduleAlarms(context, schedule.id)
        if (!schedule.enabled) return

        val now = System.currentTimeMillis()
        when (schedule.actionType) {
            ScheduleActionType.RANGE_SILENT_TO_SOUND -> {
                val startTrigger = ScheduleTimeCalculator.nextTriggerMillis(
                    nowMillis = now,
                    hour = schedule.startHour,
                    minute = schedule.startMinute,
                    daysOfWeek = schedule.daysOfWeek
                )
                setExactOrFallback(
                    context = context,
                    triggerAtMillis = startTrigger,
                    requestCode = requestCodeFor(schedule.id, "_START"),
                    intent = buildIntent(
                        context = context,
                        scheduleId = schedule.id,
                        target = schedule.silentTarget,
                        isEndEvent = false,
                        restoreVolume = schedule.restoreVolumePercent
                    )
                )

                if (schedule.hasBreak) {
                    val breakStartTrigger = ScheduleTimeCalculator.nextTriggerMillis(
                        nowMillis = now,
                        hour = schedule.breakStartHour,
                        minute = schedule.breakStartMinute,
                        daysOfWeek = schedule.daysOfWeek
                    )
                    setExactOrFallback(
                        context = context,
                        triggerAtMillis = breakStartTrigger,
                        requestCode = requestCodeFor(schedule.id, "_BREAK_START"),
                        intent = buildIntent(
                            context = context,
                            scheduleId = schedule.id,
                            target = RingerTarget.NORMAL,
                            isEndEvent = false,
                            restoreVolume = schedule.restoreVolumePercent
                        )
                    )

                    val breakEndTrigger = ScheduleTimeCalculator.nextTriggerMillis(
                        nowMillis = now,
                        hour = schedule.breakEndHour,
                        minute = schedule.breakEndMinute,
                        daysOfWeek = schedule.daysOfWeek
                    )
                    setExactOrFallback(
                        context = context,
                        triggerAtMillis = breakEndTrigger,
                        requestCode = requestCodeFor(schedule.id, "_BREAK_END"),
                        intent = buildIntent(
                            context = context,
                            scheduleId = schedule.id,
                            target = schedule.silentTarget,
                            isEndEvent = false,
                            restoreVolume = schedule.restoreVolumePercent
                        )
                    )
                }

                val endTrigger = ScheduleTimeCalculator.nextTriggerMillis(
                    nowMillis = now,
                    hour = schedule.endHour,
                    minute = schedule.endMinute,
                    daysOfWeek = ScheduleTimeCalculator.endDaysForSchedule(schedule)
                )
                setExactOrFallback(
                    context = context,
                    triggerAtMillis = endTrigger,
                    requestCode = requestCodeFor(schedule.id, "_END"),
                    intent = buildIntent(
                        context = context,
                        scheduleId = schedule.id,
                        target = RingerTarget.NORMAL,
                        isEndEvent = true,
                        restoreVolume = schedule.restoreVolumePercent
                    )
                )
            }

            ScheduleActionType.SILENT_ONLY -> {
                val startTrigger = ScheduleTimeCalculator.nextTriggerMillis(
                    nowMillis = now,
                    hour = schedule.startHour,
                    minute = schedule.startMinute,
                    daysOfWeek = schedule.daysOfWeek
                )
                setExactOrFallback(
                    context = context,
                    triggerAtMillis = startTrigger,
                    requestCode = requestCodeFor(schedule.id, "_START"),
                    intent = buildIntent(
                        context = context,
                        scheduleId = schedule.id,
                        target = schedule.silentTarget,
                        isEndEvent = false,
                        restoreVolume = null
                    )
                )
            }

            ScheduleActionType.SOUND_ONLY -> {
                val startTrigger = ScheduleTimeCalculator.nextTriggerMillis(
                    nowMillis = now,
                    hour = schedule.startHour,
                    minute = schedule.startMinute,
                    daysOfWeek = schedule.daysOfWeek
                )
                setExactOrFallback(
                    context = context,
                    triggerAtMillis = startTrigger,
                    requestCode = requestCodeFor(schedule.id, "_START"),
                    intent = buildIntent(
                        context = context,
                        scheduleId = schedule.id,
                        target = RingerTarget.NORMAL,
                        isEndEvent = false,
                        restoreVolume = schedule.restoreVolumePercent
                    )
                )
            }
        }
    }

    fun cancelScheduleAlarms(context: Context, scheduleId: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        ALARM_SLOTS.forEach { slot ->
            val pi = PendingIntent.getBroadcast(
                context,
                requestCodeFor(scheduleId, slot),
                Intent(context, ScheduleAlarmReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                am.cancel(pi)
                pi.cancel()
            }
        }
    }

    fun scheduleQuickTimer(context: Context, durationMinutes: Int): Long {
        val endMillis = System.currentTimeMillis() + durationMinutes * 60_000L
        ScheduleRepository(context).setQuickTimerEndMillis(endMillis)
        val intent = Intent(context, ScheduleAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TARGET_MODE, RingerTarget.NORMAL.name)
            putExtra(EXTRA_IS_QUICK_TIMER, true)
        }
        setExactOrFallback(context, endMillis, QUICK_TIMER_REQ_CODE, intent)
        return endMillis
    }

    fun cancelQuickTimer(context: Context) {
        ScheduleRepository(context).clearQuickTimer()
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context,
            QUICK_TIMER_REQ_CODE,
            Intent(context, ScheduleAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            am.cancel(pi)
            pi.cancel()
        }
    }

    private fun buildIntent(
        context: Context,
        scheduleId: String,
        target: RingerTarget,
        isEndEvent: Boolean,
        restoreVolume: Int?
    ): Intent {
        return Intent(context, ScheduleAlarmReceiver::class.java).apply {
            putExtra(EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(EXTRA_TARGET_MODE, target.name)
            putExtra(EXTRA_IS_END_EVENT, isEndEvent)
            if (restoreVolume != null) {
                putExtra(EXTRA_RESTORE_VOLUME, restoreVolume)
            }
        }
    }

    private fun setExactOrFallback(
        context: Context,
        triggerAtMillis: Long,
        requestCode: Int,
        intent: Intent
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (canScheduleExactAlarms(context)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun requestCodeFor(scheduleId: String, slot: String): Int {
        return (scheduleId + slot).hashCode()
    }
}
