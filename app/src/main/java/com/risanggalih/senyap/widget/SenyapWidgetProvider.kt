package com.risanggalih.senyap.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import com.risanggalih.senyap.MainActivity
import com.risanggalih.senyap.R
import com.risanggalih.senyap.audio.RingerController
import com.risanggalih.senyap.audio.RingerResult
import com.risanggalih.senyap.data.ScheduleRepository
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.scheduler.ScheduleTimeCalculator

class SenyapWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE_SILENT -> {
                val result = RingerController.toggleSilentNormal(context)
                if (result is RingerResult.NeedsDndPermission) {
                    Toast.makeText(
                        context,
                        "Aktifkan izin Jangan Ganggu (DND) untuk mode Senyap",
                        Toast.LENGTH_LONG
                    ).show()
                    RingerController.openDndSettings(context)
                }
                updateAllWidgets(context)
            }
            ACTION_SET_VIBRATE -> {
                RingerController.setRingerTarget(context, RingerTarget.VIBRATE)
                updateAllWidgets(context)
            }
            ACTION_SET_NORMAL -> {
                ScheduleRepository(context).clearQuickTimer()
                RingerController.setRingerTarget(context, RingerTarget.NORMAL)
                updateAllWidgets(context)
            }
            AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                com.risanggalih.senyap.audio.LauncherIconManager.syncIcon(
                    context,
                    RingerController.getCurrentRingerTarget(context)
                )
                updateAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_SILENT = "com.risanggalih.senyap.ACTION_WIDGET_TOGGLE_SILENT"
        const val ACTION_SET_VIBRATE = "com.risanggalih.senyap.ACTION_WIDGET_SET_VIBRATE"
        const val ACTION_SET_NORMAL = "com.risanggalih.senyap.ACTION_WIDGET_SET_NORMAL"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, SenyapWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                for (id in ids) {
                    updateWidget(context, manager, id)
                }
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_senyap)
            val currentMode = RingerController.getCurrentRingerTarget(context)
            val schedules = ScheduleRepository(context).getSchedules()
            val nextEvent = ScheduleTimeCalculator.nextEventSummary(
                schedules,
                System.currentTimeMillis()
            )

            when (currentMode) {
                RingerTarget.SILENT -> {
                    views.setTextViewText(R.id.widget_status_title, "Senyap")
                    views.setTextColor(R.id.widget_status_title, 0xFFFF6B35.toInt())
                    views.setImageViewResource(R.id.widget_status_icon, R.drawable.ic_volume_off)
                    views.setTextViewText(R.id.widget_btn_primary, "Bunyikan")
                    views.setInt(
                        R.id.widget_btn_primary,
                        "setBackgroundResource",
                        R.drawable.widget_btn_normal
                    )
                    views.setViewVisibility(R.id.widget_btn_vibrate, View.VISIBLE)
                }
                RingerTarget.VIBRATE -> {
                    views.setTextViewText(R.id.widget_status_title, "Getar")
                    views.setTextColor(R.id.widget_status_title, 0xFFF59E0B.toInt())
                    views.setImageViewResource(R.id.widget_status_icon, R.drawable.ic_vibration)
                    views.setTextViewText(R.id.widget_btn_primary, "Bunyikan")
                    views.setInt(
                        R.id.widget_btn_primary,
                        "setBackgroundResource",
                        R.drawable.widget_btn_normal
                    )
                    views.setViewVisibility(R.id.widget_btn_vibrate, View.GONE)
                }
                RingerTarget.NORMAL -> {
                    views.setTextViewText(R.id.widget_status_title, "Bunyi")
                    views.setTextColor(R.id.widget_status_title, 0xFF10B981.toInt())
                    views.setImageViewResource(R.id.widget_status_icon, R.drawable.ic_volume_up)
                    views.setTextViewText(R.id.widget_btn_primary, "Silent")
                    views.setInt(
                        R.id.widget_btn_primary,
                        "setBackgroundResource",
                        R.drawable.widget_btn_silent
                    )
                    views.setViewVisibility(R.id.widget_btn_vibrate, View.VISIBLE)
                }
            }

            views.setTextViewText(
                R.id.widget_subtitle,
                nextEvent ?: "Tidak ada jadwal aktif"
            )

            // Primary toggle button
            val toggleIntent = Intent(context, SenyapWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_SILENT
            }
            val togglePending = PendingIntent.getBroadcast(
                context,
                101,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_primary, togglePending)

            // Secondary Vibrate button
            val vibrateIntent = Intent(context, SenyapWidgetProvider::class.java).apply {
                action = ACTION_SET_VIBRATE
            }
            val vibratePending = PendingIntent.getBroadcast(
                context,
                102,
                vibrateIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_vibrate, vibratePending)

            // Open main app when tapping status area
            val openAppIntent = Intent(context, MainActivity::class.java)
            val openAppPending = PendingIntent.getActivity(
                context,
                103,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_info_container, openAppPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
