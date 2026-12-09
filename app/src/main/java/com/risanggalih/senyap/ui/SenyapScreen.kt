package com.risanggalih.senyap.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule
import com.risanggalih.senyap.scheduler.ScheduleTimeCalculator
import com.risanggalih.senyap.ui.theme.AmbientBackdropBrush
import com.risanggalih.senyap.ui.theme.GlassBorderBrush
import com.risanggalih.senyap.ui.theme.GlassPanelBrush
import com.risanggalih.senyap.ui.theme.Hairline
import com.risanggalih.senyap.ui.theme.HairlineStrong
import com.risanggalih.senyap.ui.theme.InkMuted
import com.risanggalih.senyap.ui.theme.InkPrimary
import com.risanggalih.senyap.ui.theme.InkSecondary
import com.risanggalih.senyap.ui.theme.SemanticSound
import com.risanggalih.senyap.ui.theme.SemanticVibrate
import com.risanggalih.senyap.ui.theme.SignalVermilion
import com.risanggalih.senyap.ui.theme.SurfaceSubtle
import com.risanggalih.senyap.widget.SenyapWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(16.dp)
): Modifier = this
    .clip(shape)
    .background(GlassPanelBrush)
    .border(BorderStroke(1.dp, GlassBorderBrush), shape)

@Composable
fun SenyapScreen(
    currentMode: RingerTarget,
    hasDndPermission: Boolean,
    canExactAlarm: Boolean,
    quickTimerEndMillis: Long,
    holidayNameToday: String?,
    isTodayCustomOff: Boolean,
    schedules: List<SilentSchedule>,
    onSelectMode: (RingerTarget) -> Unit,
    onStartQuickTimer: (Int) -> Unit,
    onCancelQuickTimer: () -> Unit,
    onToggleTodayOff: () -> Unit,
    onToggleSchedule: (String, Boolean) -> Unit,
    onSaveSchedule: (SilentSchedule) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onRequestDndPermission: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit
) {
    val context = LocalContext.current
    var editingSchedule by remember { mutableStateOf<SilentSchedule?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val nextSummary = remember(schedules) {
        ScheduleTimeCalculator.nextEventSummary(schedules, System.currentTimeMillis())
    }

    val ambientTint by animateColorAsState(
        targetValue = when (currentMode) {
            RingerTarget.SILENT -> SignalVermilion
            RingerTarget.VIBRATE -> SemanticVibrate
            RingerTarget.NORMAL -> SemanticSound
        },
        animationSpec = tween(400),
        label = "ambientTint"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmbientBackdropBrush)
    ) {
        // Subtle diffused ambient wash behind the frosted glass panels
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ambientTint.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(300f, 380f),
                        radius = 780f
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SENYAP",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 13.sp,
                        letterSpacing = 2.6.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "Pasang Widget",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SignalVermilion,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val manager = AppWidgetManager.getInstance(context)
                                if (manager.isRequestPinAppWidgetSupported) {
                                    val provider = ComponentName(
                                        context,
                                        SenyapWidgetProvider::class.java
                                    )
                                    manager.requestPinAppWidget(provider, null, null)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Tambahkan widget Senyap dari layar utama",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        editingSchedule = null
                        showEditor = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    containerColor = SignalVermilion,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Jadwal")
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!hasDndPermission || !canExactAlarm) {
                    item {
                        PermissionGlassStrip(
                            hasDndPermission = hasDndPermission,
                            canExactAlarm = canExactAlarm,
                            onRequestDnd = onRequestDndPermission,
                            onRequestExactAlarm = onRequestExactAlarmPermission
                        )
                    }
                }

                item {
                    AcousticGlassPanel(
                        currentMode = currentMode,
                        nextSummary = nextSummary,
                        quickTimerEndMillis = quickTimerEndMillis,
                        onSelectMode = onSelectMode,
                        onStartQuickTimer = onStartQuickTimer,
                        onCancelQuickTimer = onCancelQuickTimer
                    )
                }

                item {
                    HolidayGlassStrip(
                        holidayNameToday = holidayNameToday,
                        isTodayCustomOff = isTodayCustomOff,
                        onToggleTodayOff = onToggleTodayOff
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "JADWAL TERJADWAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Text(
                            text = "${schedules.count { it.enabled }}/${schedules.size} aktif",
                            fontSize = 12.sp,
                            color = InkMuted,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(RoundedCornerShape(16.dp))
                    ) {
                        if (schedules.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 28.dp)
                            ) {
                                Text(
                                    text = "Belum ada jadwal.",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InkPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Ketuk + untuk menjadwalkan jam kantor, istirahat, dan pulang.",
                                    fontSize = 13.sp,
                                    color = InkSecondary
                                )
                            }
                        } else {
                            schedules.forEachIndexed { index, schedule ->
                                ScheduleGlassRow(
                                    schedule = schedule,
                                    onToggle = { enabled -> onToggleSchedule(schedule.id, enabled) },
                                    onClick = {
                                        editingSchedule = schedule
                                        showEditor = true
                                    }
                                )
                                if (index < schedules.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        thickness = 1.dp,
                                        color = Hairline
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ScheduleEditorSheet(
            initialSchedule = editingSchedule,
            onDismiss = { showEditor = false },
            onSave = { updated ->
                onSaveSchedule(updated)
                showEditor = false
            },
            onDelete = editingSchedule?.let { existing ->
                {
                    onDeleteSchedule(existing.id)
                    showEditor = false
                }
            }
        )
    }
}

@Composable
private fun HolidayGlassStrip(
    holidayNameToday: String?,
    isTodayCustomOff: Boolean,
    onToggleTodayOff: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(RoundedCornerShape(14.dp))
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            if (holidayNameToday != null && !isTodayCustomOff) {
                Text(
                    text = "Tanggal Merah: $holidayNameToday",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SemanticSound
                )
                Text(
                    text = "Jadwal kantor otomatis dilewati · HP tetap Bunyi",
                    fontSize = 12.sp,
                    color = InkSecondary
                )
            } else {
                Text(
                    text = "Mode Cuti / Libur Hari Ini",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkPrimary
                )
                Text(
                    text = if (isTodayCustomOff) {
                        "Aktif · Jadwal silent kantor dilewati hari ini"
                    } else {
                        "Aktifkan jika hari ini libur/cuti agar HP tetap bunyi"
                    },
                    fontSize = 12.sp,
                    color = if (isTodayCustomOff) SemanticSound else InkSecondary
                )
            }
        }

        if (holidayNameToday == null || isTodayCustomOff) {
            Switch(
                checked = isTodayCustomOff,
                onCheckedChange = { onToggleTodayOff() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SemanticSound,
                    uncheckedThumbColor = InkSecondary,
                    uncheckedTrackColor = Color.Black.copy(alpha = 0.35f),
                    uncheckedBorderColor = HairlineStrong
                )
            )
        }
    }
}

@Composable
private fun PermissionGlassStrip(
    hasDndPermission: Boolean,
    canExactAlarm: Boolean,
    onRequestDnd: () -> Unit,
    onRequestExactAlarm: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .glassSurface(RoundedCornerShape(14.dp))
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(SignalVermilion)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!hasDndPermission) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Akses Jangan Ganggu (DND) belum aktif",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Diperlukan agar mode Senyap berfungsi.",
                            fontSize = 12.sp,
                            color = InkSecondary
                        )
                    }
                    Text(
                        text = "Izinkan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SignalVermilion,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onRequestDnd)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
            if (!canExactAlarm) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Izin Alarm Tepat Waktu nonaktif",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Agar jadwal berganti tepat di menitnya.",
                            fontSize = 12.sp,
                            color = InkSecondary
                        )
                    }
                    Text(
                        text = "Izinkan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SignalVermilion,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onRequestExactAlarm)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AcousticGlassPanel(
    currentMode: RingerTarget,
    nextSummary: String?,
    quickTimerEndMillis: Long,
    onSelectMode: (RingerTarget) -> Unit,
    onStartQuickTimer: (Int) -> Unit,
    onCancelQuickTimer: () -> Unit
) {
    val statusDotColor by animateColorAsState(
        targetValue = when (currentMode) {
            RingerTarget.SILENT -> SignalVermilion
            RingerTarget.VIBRATE -> SemanticVibrate
            RingerTarget.NORMAL -> SemanticSound
        },
        animationSpec = tween(180),
        label = "statusDotColor"
    )

    val modeLabel = when (currentMode) {
        RingerTarget.SILENT -> "Senyap"
        RingerTarget.VIBRATE -> "Getar"
        RingerTarget.NORMAL -> "Bunyi"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(RoundedCornerShape(18.dp))
            .padding(20.dp)
    ) {
        Text(
            text = "STATUS PERANGKAT",
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusDotColor)
            )
            Text(
                text = modeLabel,
                style = MaterialTheme.typography.displaySmall,
                color = InkPrimary
            )
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = nextSummary?.let { "Berikutnya: $it" } ?: "Tidak ada jadwal aktif",
            fontSize = 13.sp,
            color = InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.28f))
                .border(BorderStroke(1.dp, Hairline), RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                RingerTarget.NORMAL to "Bunyi",
                RingerTarget.VIBRATE to "Getar",
                RingerTarget.SILENT to "Senyap"
            ).forEach { (target, label) ->
                val selected = currentMode == target
                val activeBg by animateColorAsState(
                    targetValue = when {
                        !selected -> Color.Transparent
                        target == RingerTarget.SILENT -> SignalVermilion
                        else -> SurfaceSubtle.copy(alpha = 0.9f)
                    },
                    animationSpec = tween(160),
                    label = "segBg"
                )
                val textColor = when {
                    selected && target == RingerTarget.SILENT -> Color.White
                    selected -> InkPrimary
                    else -> InkSecondary
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(activeBg)
                        .then(
                            if (selected && target != RingerTarget.SILENT) {
                                Modifier.border(
                                    BorderStroke(1.dp, HairlineStrong),
                                    RoundedCornerShape(7.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelectMode(target) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = textColor
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val now = System.currentTimeMillis()
        if (quickTimerEndMillis > now) {
            val endStr = remember(quickTimerEndMillis) {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(quickTimerEndMillis))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(BorderStroke(1.dp, Hairline), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Senyap sementara hingga $endStr",
                    fontSize = 13.sp,
                    color = InkPrimary,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                TextButton(
                    onClick = onCancelQuickTimer,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Batalkan", fontSize = 12.sp, color = SignalVermilion)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Senyap cepat",
                    fontSize = 12.sp,
                    color = InkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15 to "15m", 30 to "30m", 60 to "1j", 120 to "2j").forEach { (mins, label) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(BorderStroke(1.dp, Hairline), RoundedCornerShape(7.dp))
                                .clickable { onStartQuickTimer(mins) }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = InkPrimary,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleGlassRow(
    schedule: SilentSchedule,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val timeText = when (schedule.actionType) {
        ScheduleActionType.RANGE_SILENT_TO_SOUND ->
            "${schedule.formattedStartTime()} — ${schedule.formattedEndTime()}"
        ScheduleActionType.SILENT_ONLY, ScheduleActionType.SOUND_ONLY ->
            schedule.formattedStartTime()
    }

    val parts = buildList {
        add(schedule.name)
        if (schedule.hasBreak) {
            add("Istirahat ${schedule.formattedBreakRange()}")
        }
        if (schedule.skipHolidays) {
            add("Libur tetap bunyi")
        }
        add(schedule.formattedDays())
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = timeText,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (schedule.enabled) InkPrimary else InkMuted,
                style = TextStyle(
                    fontFeatureSettings = "tnum",
                    letterSpacing = (-0.4).sp
                )
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = parts.joinToString(" · "),
                fontSize = 13.sp,
                color = if (schedule.enabled) InkSecondary else InkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Switch(
            checked = schedule.enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SignalVermilion,
                uncheckedThumbColor = InkSecondary,
                uncheckedTrackColor = Color.Black.copy(alpha = 0.35f),
                uncheckedBorderColor = HairlineStrong
            )
        )
    }
}
