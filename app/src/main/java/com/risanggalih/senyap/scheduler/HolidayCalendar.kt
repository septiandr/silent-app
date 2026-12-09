package com.risanggalih.senyap.scheduler

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object HolidayCalendar {

    // Hari Libur Nasional Indonesia (2026 - 2027) dalam format YYYY-MM-DD
    private val nationalHolidays: Map<String, String> = mapOf(
        // 2026
        "2026-01-01" to "Tahun Baru 2026",
        "2026-01-16" to "Isra Mi'raj Nabi Muhammad SAW",
        "2026-02-17" to "Tahun Baru Imlek 2577",
        "2026-03-19" to "Hari Suci Nyepi",
        "2026-03-20" to "Hari Raya Idul Fitri 1447 H",
        "2026-03-21" to "Hari Raya Idul Fitri 1447 H",
        "2026-04-03" to "Wafat Yesus Kristus",
        "2026-04-05" to "Kebangkitan Yesus Kristus",
        "2026-05-01" to "Hari Buruh Internasional",
        "2026-05-14" to "Kenaikan Yesus Kristus",
        "2026-05-27" to "Hari Raya Idul Adha 1447 H",
        "2026-05-31" to "Hari Raya Waisak 2570 BE",
        "2026-06-01" to "Hari Lahir Pancasila",
        "2026-06-16" to "Tahun Baru Islam 1448 H",
        "2026-08-17" to "Hari Kemerdekaan RI",
        "2026-08-25" to "Maulid Nabi Muhammad SAW",
        "2026-12-25" to "Hari Raya Natal",
        // 2027
        "2027-01-01" to "Tahun Baru 2027",
        "2027-01-05" to "Isra Mi'raj Nabi Muhammad SAW",
        "2027-02-06" to "Tahun Baru Imlek 2578",
        "2027-03-08" to "Hari Suci Nyepi",
        "2027-03-10" to "Hari Raya Idul Fitri 1448 H",
        "2027-03-11" to "Hari Raya Idul Fitri 1448 H",
        "2027-03-26" to "Wafat Yesus Kristus",
        "2027-05-01" to "Hari Buruh Internasional",
        "2027-05-06" to "Kenaikan Yesus Kristus",
        "2027-05-16" to "Hari Raya Idul Adha 1448 H",
        "2027-05-20" to "Hari Raya Waisak 2571 BE",
        "2027-06-01" to "Hari Lahir Pancasila",
        "2027-06-06" to "Tahun Baru Islam 1449 H",
        "2027-08-15" to "Maulid Nabi Muhammad SAW",
        "2027-08-17" to "Hari Kemerdekaan RI",
        "2027-12-25" to "Hari Raya Natal"
    )

    fun dateKey(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }
        return sdf.format(Date(millis))
    }

    fun getHolidayName(
        millis: Long,
        customOffDays: Set<String> = emptySet(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String? {
        val key = dateKey(millis, timeZone)
        if (customOffDays.contains(key)) {
            return nationalHolidays[key] ?: "Hari Libur / Cuti Pribadi"
        }
        return nationalHolidays[key]
    }

    fun isOffDay(
        millis: Long,
        customOffDays: Set<String> = emptySet(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val key = dateKey(millis, timeZone)
        return nationalHolidays.containsKey(key) || customOffDays.contains(key)
    }

    fun upcomingHolidays(
        fromMillis: Long,
        limit: Int = 8,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<Pair<String, String>> {
        val todayKey = dateKey(fromMillis, timeZone)
        return nationalHolidays.entries
            .filter { it.key >= todayKey }
            .sortedBy { it.key }
            .take(limit)
            .map { it.key to it.value }
    }
}
