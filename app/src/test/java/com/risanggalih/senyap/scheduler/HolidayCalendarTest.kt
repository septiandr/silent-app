package com.risanggalih.senyap.scheduler

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class HolidayCalendarTest {

    private val tz = TimeZone.getTimeZone("Asia/Jakarta")

    private fun calMillis(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance(tz).apply {
            set(year, month, day, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun nationalHoliday_isDetected() {
        val aug17 = calMillis(2026, Calendar.AUGUST, 17)
        assertTrue(HolidayCalendar.isOffDay(aug17, emptySet(), tz))
        assertEquals("Hari Kemerdekaan RI", HolidayCalendar.getHolidayName(aug17, emptySet(), tz))
    }

    @Test
    fun regularWorkday_isNotHoliday_unlessCustomOffDay() {
        val dec9 = calMillis(2026, Calendar.DECEMBER, 9)
        assertFalse(HolidayCalendar.isOffDay(dec9, emptySet(), tz))
        assertNull(HolidayCalendar.getHolidayName(dec9, emptySet(), tz))

        val custom = setOf("2026-12-09")
        assertTrue(HolidayCalendar.isOffDay(dec9, custom, tz))
        assertEquals("Hari Libur / Cuti Pribadi", HolidayCalendar.getHolidayName(dec9, custom, tz))
    }
}
