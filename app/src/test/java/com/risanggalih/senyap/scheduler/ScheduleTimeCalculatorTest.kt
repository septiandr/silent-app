package com.risanggalih.senyap.scheduler

import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ScheduleTimeCalculatorTest {

    private val tz = TimeZone.getTimeZone("Asia/Jakarta")

    private fun calMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(tz).apply {
            set(year, month, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun oneTimeSchedule_futureToday_schedulesToday() {
        val now = calMillis(2026, Calendar.DECEMBER, 9, 10, 0)
        val trigger = ScheduleTimeCalculator.nextTriggerMillis(now, 14, 30, emptySet(), tz)
        assertEquals(calMillis(2026, Calendar.DECEMBER, 9, 14, 30), trigger)
    }

    @Test
    fun oneTimeSchedule_pastToday_schedulesTomorrow() {
        val now = calMillis(2026, Calendar.DECEMBER, 9, 15, 0)
        val trigger = ScheduleTimeCalculator.nextTriggerMillis(now, 14, 30, emptySet(), tz)
        assertEquals(calMillis(2026, Calendar.DECEMBER, 10, 14, 30), trigger)
    }

    @Test
    fun weeklySchedule_skipsToMatchingDay() {
        // Dec 9, 2026 is Wednesday
        val now = calMillis(2026, Calendar.DECEMBER, 9, 12, 0)
        val trigger = ScheduleTimeCalculator.nextTriggerMillis(
            nowMillis = now,
            hour = 11,
            minute = 45,
            daysOfWeek = setOf(Calendar.FRIDAY),
            timeZone = tz
        )
        // Dec 11, 2026 is Friday
        assertEquals(calMillis(2026, Calendar.DECEMBER, 11, 11, 45), trigger)
    }

    @Test
    fun endDaysForSchedule_crossMidnight_shiftsDaysForward() {
        val schedule = SilentSchedule(
            name = "Malam Minggu",
            actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND,
            startHour = 22,
            startMinute = 0,
            endHour = 6,
            endMinute = 0,
            daysOfWeek = setOf(Calendar.SATURDAY)
        )
        val endDays = ScheduleTimeCalculator.endDaysForSchedule(schedule)
        assertEquals(setOf(Calendar.SUNDAY), endDays)
    }

    @Test
    fun endDaysForSchedule_sameDay_keepsSameDays() {
        val schedule = SilentSchedule(
            name = "Kerja",
            actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND,
            startHour = 9,
            startMinute = 0,
            endHour = 17,
            endMinute = 0,
            daysOfWeek = setOf(Calendar.MONDAY, Calendar.TUESDAY)
        )
        val endDays = ScheduleTimeCalculator.endDaysForSchedule(schedule)
        assertEquals(setOf(Calendar.MONDAY, Calendar.TUESDAY), endDays)
    }

    @Test
    fun nextEventSummary_returnsNullWhenAllDisabled() {
        val disabled = listOf(
            SilentSchedule(
                name = "Tidur",
                startHour = 22,
                startMinute = 0,
                enabled = false
            )
        )
        assertNull(ScheduleTimeCalculator.nextEventSummary(disabled, System.currentTimeMillis()))
    }

    @Test
    fun nextEventSummary_returnsEarliestEnabledEvent() {
        val now = calMillis(2026, Calendar.DECEMBER, 9, 8, 0)
        val schedules = listOf(
            SilentSchedule(
                name = "Tidur",
                actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND,
                silentTarget = RingerTarget.SILENT,
                startHour = 22,
                startMinute = 0,
                endHour = 6,
                endMinute = 0,
                daysOfWeek = emptySet(),
                enabled = true
            ),
            SilentSchedule(
                name = "Rapat Pagi",
                actionType = ScheduleActionType.SILENT_ONLY,
                silentTarget = RingerTarget.VIBRATE,
                startHour = 9,
                startMinute = 30,
                daysOfWeek = emptySet(),
                enabled = true
            )
        )
        val summary = ScheduleTimeCalculator.nextEventSummary(schedules, now)
        assertNotNull(summary)
        assertEquals("Getar 09:30 (Rapat Pagi)", summary)
    }

    @Test
    fun nextEventSummary_detectsBreakStartBeforeEnd() {
        val now = calMillis(2026, Calendar.DECEMBER, 9, 10, 0)
        val office = listOf(
            SilentSchedule(
                name = "Kantor",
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
                daysOfWeek = setOf(Calendar.WEDNESDAY),
                enabled = true
            )
        )
        val summary = ScheduleTimeCalculator.nextEventSummary(office, now)
        assertEquals("Istirahat 12:00 (Kantor)", summary)
    }

    @Test
    fun activeSessionInfo_detectsMorningSessionBeforeBreak() {
        val now = calMillis(2026, Calendar.DECEMBER, 9, 10, 0) // Wednesday
        val office = listOf(
            SilentSchedule(
                id = "off1",
                name = "Kantor",
                actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND,
                startHour = 8,
                startMinute = 0,
                endHour = 17,
                endMinute = 0,
                hasBreak = true,
                breakStartHour = 12,
                breakStartMinute = 0,
                breakEndHour = 13,
                breakEndMinute = 0,
                daysOfWeek = setOf(Calendar.WEDNESDAY),
                enabled = true
            )
        )
        val active = ScheduleTimeCalculator.activeSessionInfo(office, now, emptySet(), tz)
        assertNotNull(active)
        assertEquals(12, active?.endHour)
        assertEquals(120, active?.remainingMinutes)
    }
}
