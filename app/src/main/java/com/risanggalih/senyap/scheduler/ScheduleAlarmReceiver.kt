package com.risanggalih.senyap.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.risanggalih.senyap.audio.RingerController
import com.risanggalih.senyap.data.ScheduleRepository
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.widget.SenyapWidgetProvider

class ScheduleAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val targetName = intent.getStringExtra(ScheduleAlarmManager.EXTRA_TARGET_MODE) ?: return
        val target = runCatching { RingerTarget.valueOf(targetName) }.getOrNull() ?: return
        val isQuickTimer = intent.getBooleanExtra(ScheduleAlarmManager.EXTRA_IS_QUICK_TIMER, false)
        val restoreVol = if (intent.hasExtra(ScheduleAlarmManager.EXTRA_RESTORE_VOLUME)) {
            intent.getIntExtra(ScheduleAlarmManager.EXTRA_RESTORE_VOLUME, -1).takeIf { it > 0 }
        } else {
            null
        }

        RingerController.setRingerTarget(context, target, restoreVol)

        val repo = ScheduleRepository(context)
        if (isQuickTimer) {
            repo.clearQuickTimer()
            SenyapWidgetProvider.updateAllWidgets(context)
            return
        }

        val scheduleId = intent.getStringExtra(ScheduleAlarmManager.EXTRA_SCHEDULE_ID) ?: return
        val isEndEvent = intent.getBooleanExtra(ScheduleAlarmManager.EXTRA_IS_END_EVENT, false)
        val schedule = repo.getSchedules().firstOrNull { it.id == scheduleId } ?: return

        // If one-time schedule finished its final event, disable it; otherwise reschedule next occurrence
        if (schedule.daysOfWeek.isEmpty()) {
            val shouldDisable = when (schedule.actionType) {
                ScheduleActionType.RANGE_SILENT_TO_SOUND -> isEndEvent
                ScheduleActionType.SILENT_ONLY, ScheduleActionType.SOUND_ONLY -> true
            }
            if (shouldDisable) {
                repo.toggleSchedule(schedule.id, false)
            }
        } else if (schedule.enabled) {
            ScheduleAlarmManager.scheduleAlarms(context, schedule)
        }

        SenyapWidgetProvider.updateAllWidgets(context)
    }
}
