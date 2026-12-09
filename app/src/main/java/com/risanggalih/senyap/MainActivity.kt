package com.risanggalih.senyap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.risanggalih.senyap.audio.RingerController
import com.risanggalih.senyap.audio.RingerResult
import com.risanggalih.senyap.data.ScheduleRepository
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.SilentSchedule
import com.risanggalih.senyap.scheduler.HolidayCalendar
import com.risanggalih.senyap.scheduler.ScheduleAlarmManager
import com.risanggalih.senyap.ui.SenyapScreen
import com.risanggalih.senyap.ui.theme.SenyapTheme
import com.risanggalih.senyap.widget.SenyapWidgetProvider

class MainActivity : ComponentActivity() {

    private lateinit var repository: ScheduleRepository

    private var currentMode by mutableStateOf(RingerTarget.NORMAL)
    private var hasDndPermission by mutableStateOf(false)
    private var canExactAlarm by mutableStateOf(true)
    private var quickTimerEndMillis by mutableLongStateOf(0L)
    private var holidayNameToday by mutableStateOf<String?>(null)
    private var isTodayCustomOff by mutableStateOf(false)
    private var customOffDays by mutableStateOf<Set<String>>(emptySet())
    private var schedules by mutableStateOf<List<SilentSchedule>>(emptyList())

    private val ringerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshState()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = ScheduleRepository(this)
        refreshState()

        setContent {
            SenyapTheme {
                SenyapScreen(
                    currentMode = currentMode,
                    hasDndPermission = hasDndPermission,
                    canExactAlarm = canExactAlarm,
                    quickTimerEndMillis = quickTimerEndMillis,
                    holidayNameToday = holidayNameToday,
                    isTodayCustomOff = isTodayCustomOff,
                    customOffDays = customOffDays,
                    schedules = schedules,
                    onSelectMode = { target ->
                        if (target == RingerTarget.NORMAL) {
                            ScheduleAlarmManager.cancelQuickTimer(this)
                        }
                        when (RingerController.setRingerTarget(this, target, playFeedback = true)) {
                            is RingerResult.NeedsDndPermission -> {
                                Toast.makeText(
                                    this,
                                    "Aktifkan izin Jangan Ganggu (DND) terlebih dahulu",
                                    Toast.LENGTH_SHORT
                                ).show()
                                RingerController.openDndSettings(this)
                            }
                            is RingerResult.Success -> refreshState()
                        }
                    },
                    onStartQuickTimer = { minutes ->
                        val result = RingerController.setRingerTarget(
                            this,
                            RingerTarget.SILENT,
                            playFeedback = true
                        )
                        if (result is RingerResult.NeedsDndPermission) {
                            Toast.makeText(
                                this,
                                "Aktifkan izin Jangan Ganggu (DND) terlebih dahulu",
                                Toast.LENGTH_SHORT
                            ).show()
                            RingerController.openDndSettings(this)
                        } else {
                            ScheduleAlarmManager.scheduleQuickTimer(this, minutes)
                            refreshState()
                        }
                    },
                    onCancelQuickTimer = {
                        ScheduleAlarmManager.cancelQuickTimer(this)
                        RingerController.setRingerTarget(
                            this,
                            RingerTarget.NORMAL,
                            playFeedback = true
                        )
                        refreshState()
                    },
                    onToggleTodayOff = {
                        val todayKey = HolidayCalendar.dateKey(System.currentTimeMillis())
                        val updated = repository.toggleCustomOffDay(todayKey)
                        if (updated.contains(todayKey) && currentMode != RingerTarget.NORMAL) {
                            RingerController.setRingerTarget(this, RingerTarget.NORMAL)
                        }
                        refreshState()
                    },
                    onToggleCustomOffDate = { dateKey ->
                        val updated = repository.toggleCustomOffDay(dateKey)
                        val todayKey = HolidayCalendar.dateKey(System.currentTimeMillis())
                        if (dateKey == todayKey && updated.contains(todayKey) && currentMode != RingerTarget.NORMAL) {
                            RingerController.setRingerTarget(this, RingerTarget.NORMAL)
                        }
                        refreshState()
                    },
                    onToggleSchedule = { id, enabled ->
                        val updated = repository.toggleSchedule(id, enabled)
                        val target = updated.firstOrNull { it.id == id }
                        if (target != null) {
                            if (enabled) {
                                ScheduleAlarmManager.scheduleAlarms(this, target)
                            } else {
                                ScheduleAlarmManager.cancelScheduleAlarms(this, id)
                            }
                        }
                        SenyapWidgetProvider.updateAllWidgets(this)
                        refreshState()
                    },
                    onSaveSchedule = { schedule ->
                        repository.upsertSchedule(schedule)
                        if (schedule.enabled) {
                            ScheduleAlarmManager.scheduleAlarms(this, schedule)
                        } else {
                            ScheduleAlarmManager.cancelScheduleAlarms(this, schedule.id)
                        }
                        SenyapWidgetProvider.updateAllWidgets(this)
                        refreshState()
                    },
                    onDeleteSchedule = { id ->
                        ScheduleAlarmManager.cancelScheduleAlarms(this, id)
                        repository.deleteSchedule(id)
                        SenyapWidgetProvider.updateAllWidgets(this)
                        refreshState()
                    },
                    onApplyOfficeTemplate = {
                        val weekdays = setOf(
                            java.util.Calendar.MONDAY,
                            java.util.Calendar.TUESDAY,
                            java.util.Calendar.WEDNESDAY,
                            java.util.Calendar.THURSDAY,
                            java.util.Calendar.FRIDAY
                        )
                        val morning = SilentSchedule(
                            id = "template_office_morning",
                            name = "Kantor Pagi",
                            actionType = com.risanggalih.senyap.model.ScheduleActionType.RANGE_SILENT_TO_SOUND,
                            silentTarget = RingerTarget.SILENT,
                            startHour = 8,
                            startMinute = 0,
                            endHour = 12,
                            endMinute = 0,
                            skipHolidays = true,
                            daysOfWeek = weekdays,
                            enabled = true
                        )
                        val afternoon = SilentSchedule(
                            id = "template_office_afternoon",
                            name = "Kantor Siang",
                            actionType = com.risanggalih.senyap.model.ScheduleActionType.RANGE_SILENT_TO_SOUND,
                            silentTarget = RingerTarget.SILENT,
                            startHour = 13,
                            startMinute = 0,
                            endHour = 17,
                            endMinute = 0,
                            skipHolidays = true,
                            daysOfWeek = weekdays,
                            enabled = true
                        )
                        repository.upsertSchedule(afternoon)
                        repository.upsertSchedule(morning)
                        ScheduleAlarmManager.scheduleAlarms(this, morning)
                        ScheduleAlarmManager.scheduleAlarms(this, afternoon)
                        SenyapWidgetProvider.updateAllWidgets(this)
                        refreshState()
                        Toast.makeText(
                            this,
                            "Template Kantor 08:00–12:00 & 13:00–17:00 aktif",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onRequestDndPermission = {
                        RingerController.openDndSettings(this)
                    },
                    onRequestExactAlarmPermission = {
                        ScheduleAlarmManager.openExactAlarmSettings(this)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(
            ringerReceiver,
            IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION)
        )
        refreshState()
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(ringerReceiver)
    }

    private fun refreshState() {
        val now = System.currentTimeMillis()
        val loadedOffDays = repository.getCustomOffDays()
        val todayKey = HolidayCalendar.dateKey(now)

        val mode = RingerController.getCurrentRingerTarget(this)
        com.risanggalih.senyap.audio.LauncherIconManager.syncIcon(this, mode)
        currentMode = mode
        hasDndPermission = RingerController.hasDndPermission(this)
        canExactAlarm = ScheduleAlarmManager.canScheduleExactAlarms(this)
        quickTimerEndMillis = repository.getQuickTimerEndMillis()
        customOffDays = loadedOffDays
        isTodayCustomOff = loadedOffDays.contains(todayKey)
        holidayNameToday = HolidayCalendar.getHolidayName(now, loadedOffDays)
        schedules = repository.getSchedules()
    }
}
