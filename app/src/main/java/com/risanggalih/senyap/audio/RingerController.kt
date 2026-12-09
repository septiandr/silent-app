package com.risanggalih.senyap.audio

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import com.risanggalih.senyap.data.ScheduleRepository
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.widget.SenyapWidgetProvider
import kotlin.math.roundToInt

sealed class RingerResult {
    data class Success(val appliedTarget: RingerTarget) : RingerResult()
    data object NeedsDndPermission : RingerResult()
}

object RingerController {

    fun hasDndPermission(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return nm.isNotificationPolicyAccessGranted
    }

    fun openDndSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun getCurrentRingerTarget(context: Context): RingerTarget {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return when (am.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> RingerTarget.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> RingerTarget.VIBRATE
            else -> RingerTarget.NORMAL
        }
    }

    fun setRingerTarget(
        context: Context,
        target: RingerTarget,
        restoreVolumePercent: Int? = null
    ): RingerResult {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val repo = ScheduleRepository(context)

        if (target == RingerTarget.SILENT && !hasDndPermission(context)) {
            return RingerResult.NeedsDndPermission
        }

        // Save current normal ring volume before muting
        if (am.ringerMode == AudioManager.RINGER_MODE_NORMAL && target != RingerTarget.NORMAL) {
            val currentVol = am.getStreamVolume(AudioManager.STREAM_RING)
            repo.saveNormalVolume(currentVol)
        }

        when (target) {
            RingerTarget.SILENT -> {
                am.ringerMode = AudioManager.RINGER_MODE_SILENT
            }
            RingerTarget.VIBRATE -> {
                am.ringerMode = AudioManager.RINGER_MODE_VIBRATE
            }
            RingerTarget.NORMAL -> {
                am.ringerMode = AudioManager.RINGER_MODE_NORMAL
                val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_RING)
                val targetVol = when {
                    restoreVolumePercent != null -> {
                        ((restoreVolumePercent.coerceIn(10, 100) / 100f) * maxVol).roundToInt()
                            .coerceAtLeast(1)
                    }
                    am.getStreamVolume(AudioManager.STREAM_RING) == 0 -> {
                        val saved = repo.getSavedNormalVolume()
                        if (saved > 0) saved.coerceAtMost(maxVol) else (maxVol * 0.6f).roundToInt()
                            .coerceAtLeast(1)
                    }
                    else -> null
                }
                if (targetVol != null) {
                    am.setStreamVolume(AudioManager.STREAM_RING, targetVol, 0)
                }
            }
        }

        LauncherIconManager.syncIcon(context, target)
        SenyapWidgetProvider.updateAllWidgets(context)
        return RingerResult.Success(target)
    }

    /**
     * Toggles between SILENT (or VIBRATE) and NORMAL.
     * If currently NORMAL -> switches to SILENT (or VIBRATE if DND permission isn't granted).
     * If currently SILENT or VIBRATE -> switches to NORMAL.
     */
    fun toggleSilentNormal(context: Context): RingerResult {
        val current = getCurrentRingerTarget(context)
        return if (current == RingerTarget.NORMAL) {
            if (hasDndPermission(context)) {
                setRingerTarget(context, RingerTarget.SILENT)
            } else {
                RingerResult.NeedsDndPermission
            }
        } else {
            ScheduleRepository(context).clearQuickTimer()
            setRingerTarget(context, RingerTarget.NORMAL)
        }
    }
}
