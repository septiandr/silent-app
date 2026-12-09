package com.risanggalih.senyap.audio

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.risanggalih.senyap.model.RingerTarget

object LauncherIconManager {

    private const val ALIAS_SOUND = "com.risanggalih.senyap.MainActivitySound"
    private const val ALIAS_SILENT = "com.risanggalih.senyap.MainActivitySilent"

    fun syncIcon(context: Context, mode: RingerTarget) {
        val pm = context.packageManager
        val soundComponent = ComponentName(context, ALIAS_SOUND)
        val silentComponent = ComponentName(context, ALIAS_SILENT)

        val wantSilent = mode == RingerTarget.SILENT
        val desiredSoundState = if (wantSilent) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
        val desiredSilentState = if (wantSilent) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }

        if (pm.getComponentEnabledSetting(soundComponent) != desiredSoundState) {
            pm.setComponentEnabledSetting(
                soundComponent,
                desiredSoundState,
                PackageManager.DONT_KILL_APP
            )
        }
        if (pm.getComponentEnabledSetting(silentComponent) != desiredSilentState) {
            pm.setComponentEnabledSetting(
                silentComponent,
                desiredSilentState,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
