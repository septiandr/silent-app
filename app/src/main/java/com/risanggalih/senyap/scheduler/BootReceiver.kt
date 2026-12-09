package com.risanggalih.senyap.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.risanggalih.senyap.widget.SenyapWidgetProvider

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            ScheduleAlarmManager.rescheduleAll(context)
            SenyapWidgetProvider.updateAllWidgets(context)
        }
    }
}
