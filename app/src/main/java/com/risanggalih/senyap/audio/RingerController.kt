package com.risanggalih.senyap.audio

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
        restoreVolumePercent: Int? = null,
        playFeedback: Boolean = false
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
                if (playFeedback) {
                    vibratePulse(context, doublePulse = false)
                }
                am.ringerMode = AudioManager.RINGER_MODE_SILENT
            }
            RingerTarget.VIBRATE -> {
                am.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                if (playFeedback) {
                    vibratePulse(context, doublePulse = true)
                }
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
                if (playFeedback) {
                    playNotificationChime(context)
                }
            }
        }

        LauncherIconManager.syncIcon(context, target)
        SenyapWidgetProvider.updateAllWidgets(context)
        return RingerResult.Success(target)
    }

    /**
     * Toggles between SILENT and NORMAL with user feedback.
     */
    fun toggleSilentNormal(context: Context): RingerResult {
        val current = getCurrentRingerTarget(context)
        return if (current == RingerTarget.NORMAL) {
            if (hasDndPermission(context)) {
                setRingerTarget(context, RingerTarget.SILENT, playFeedback = true)
            } else {
                RingerResult.NeedsDndPermission
            }
        } else {
            ScheduleRepository(context).clearQuickTimer()
            setRingerTarget(context, RingerTarget.NORMAL, playFeedback = true)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibratePulse(context: Context, doublePulse: Boolean) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return

            val effect = if (doublePulse) {
                VibrationEffect.createWaveform(
                    longArrayOf(0L, 120L, 80L, 120L),
                    intArrayOf(0, 255, 0, 255),
                    -1
                )
            } else {
                VibrationEffect.createOneShot(140L, 255)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_ALARM)
                    .build()
                vibrator.vibrate(effect, attrs)
            } else {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                vibrator.vibrate(effect, attrs)
            }
        }
    }

    private fun playNotificationChime(context: Context) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: return
            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone.play()
        }
    }
}
