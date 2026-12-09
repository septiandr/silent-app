package com.risanggalih.senyap.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.RemoteViews
import android.widget.Toast
import com.risanggalih.senyap.MainActivity
import com.risanggalih.senyap.R
import com.risanggalih.senyap.audio.LauncherIconManager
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
                    notifyNeedsDnd(context)
                }
                updateAllWidgets(context)
            }
            ACTION_SET_SILENT -> {
                val result = RingerController.setRingerTarget(
                    context,
                    RingerTarget.SILENT,
                    playFeedback = true
                )
                if (result is RingerResult.NeedsDndPermission) {
                    notifyNeedsDnd(context)
                }
                updateAllWidgets(context)
            }
            ACTION_SET_VIBRATE -> {
                RingerController.setRingerTarget(context, RingerTarget.VIBRATE, playFeedback = true)
                updateAllWidgets(context)
            }
            ACTION_SET_NORMAL -> {
                ScheduleRepository(context).clearQuickTimer()
                RingerController.setRingerTarget(context, RingerTarget.NORMAL, playFeedback = true)
                updateAllWidgets(context)
            }
            ACTION_WIDGET_PINNED -> {
                Toast.makeText(
                    context,
                    "Widget Senyap berhasil dipasang di layar utama!",
                    Toast.LENGTH_SHORT
                ).show()
                updateAllWidgets(context)
            }
            AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                LauncherIconManager.syncIcon(
                    context,
                    RingerController.getCurrentRingerTarget(context)
                )
                updateAllWidgets(context)
            }
        }
    }

    private fun notifyNeedsDnd(context: Context) {
        Toast.makeText(
            context,
            "Aktifkan izin Jangan Ganggu (DND) untuk mode Senyap",
            Toast.LENGTH_LONG
        ).show()
        RingerController.openDndSettings(context)
    }

    companion object {
        const val ACTION_TOGGLE_SILENT = "com.risanggalih.senyap.ACTION_WIDGET_TOGGLE_SILENT"
        const val ACTION_SET_SILENT = "com.risanggalih.senyap.ACTION_WIDGET_SET_SILENT"
        const val ACTION_SET_VIBRATE = "com.risanggalih.senyap.ACTION_WIDGET_SET_VIBRATE"
        const val ACTION_SET_NORMAL = "com.risanggalih.senyap.ACTION_WIDGET_SET_NORMAL"
        const val ACTION_WIDGET_PINNED = "com.risanggalih.senyap.ACTION_WIDGET_PINNED"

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

            val idleTint = 0xFFCBD5E1.toInt()
            val whiteTint = 0xFFFFFFFF.toInt()
            val emeraldTint = 0xFF10B981.toInt()
            val amberTint = 0xFFF59E0B.toInt()

            when (currentMode) {
                RingerTarget.NORMAL -> {
                    views.setTextViewText(R.id.widget_status_title, "Bunyi")
                    views.setTextColor(R.id.widget_status_title, emeraldTint)

                    views.setInt(R.id.widget_btn_sound, "setBackgroundResource", R.drawable.widget_icon_btn_active_sound)
                    views.setInt(R.id.widget_btn_vibrate, "setBackgroundResource", R.drawable.widget_icon_btn_idle)
                    views.setInt(R.id.widget_btn_silent, "setBackgroundResource", R.drawable.widget_icon_btn_idle)

                    views.setInt(R.id.widget_icon_sound, "setColorFilter", emeraldTint)
                    views.setInt(R.id.widget_icon_vibrate, "setColorFilter", idleTint)
                    views.setInt(R.id.widget_icon_silent, "setColorFilter", idleTint)
                }
                RingerTarget.VIBRATE -> {
                    views.setTextViewText(R.id.widget_status_title, "Getar")
                    views.setTextColor(R.id.widget_status_title, amberTint)

                    views.setInt(R.id.widget_btn_sound, "setBackgroundResource", R.drawable.widget_icon_btn_idle)
                    views.setInt(R.id.widget_btn_vibrate, "setBackgroundResource", R.drawable.widget_icon_btn_active_vibrate)
                    views.setInt(R.id.widget_btn_silent, "setBackgroundResource", R.drawable.widget_icon_btn_idle)

                    views.setInt(R.id.widget_icon_sound, "setColorFilter", idleTint)
                    views.setInt(R.id.widget_icon_vibrate, "setColorFilter", amberTint)
                    views.setInt(R.id.widget_icon_silent, "setColorFilter", idleTint)
                }
                RingerTarget.SILENT -> {
                    views.setTextViewText(R.id.widget_status_title, "Senyap")
                    views.setTextColor(R.id.widget_status_title, 0xFFFF6B35.toInt())

                    views.setInt(R.id.widget_btn_sound, "setBackgroundResource", R.drawable.widget_icon_btn_idle)
                    views.setInt(R.id.widget_btn_vibrate, "setBackgroundResource", R.drawable.widget_icon_btn_idle)
                    views.setInt(R.id.widget_btn_silent, "setBackgroundResource", R.drawable.widget_icon_btn_active_silent)

                    views.setInt(R.id.widget_icon_sound, "setColorFilter", idleTint)
                    views.setInt(R.id.widget_icon_vibrate, "setColorFilter", idleTint)
                    views.setInt(R.id.widget_icon_silent, "setColorFilter", whiteTint)
                }
            }

            views.setTextViewText(
                R.id.widget_subtitle,
                nextEvent ?: "Tidak ada jadwal aktif"
            )

            // 1. Sound icon click
            views.setOnClickPendingIntent(
                R.id.widget_btn_sound,
                actionPendingIntent(context, 101, ACTION_SET_NORMAL)
            )
            // 2. Vibrate icon click
            views.setOnClickPendingIntent(
                R.id.widget_btn_vibrate,
                actionPendingIntent(context, 102, ACTION_SET_VIBRATE)
            )
            // 3. Silent icon click
            views.setOnClickPendingIntent(
                R.id.widget_btn_silent,
                actionPendingIntent(context, 103, ACTION_SET_SILENT)
            )

            // Open main app when tapping status area
            val openAppIntent = Intent(context, MainActivity::class.java)
            val openAppPending = PendingIntent.getActivity(
                context,
                104,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_info_container, openAppPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun actionPendingIntent(
            context: Context,
            requestCode: Int,
            action: String
        ): PendingIntent {
            val intent = Intent(context, SenyapWidgetProvider::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
