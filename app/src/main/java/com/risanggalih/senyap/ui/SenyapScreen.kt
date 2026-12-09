package com.risanggalih.senyap.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Vibration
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
import androidx.compose.ui.draw.scale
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
import com.risanggalih.senyap.widget.SenyapWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BetterUiEaseOut = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(18.dp)
): Modifier = this
    .clip(shape)
    .background(GlassPanelBrush)
    .border(BorderStroke(1.dp, GlassBorderBrush), shape)

@Composable
private fun rememberPressScale(enabled: Boolean = true): Pair<MutableInteractionSource, Float> {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 150, easing = BetterUiEaseOut),
        label = "pressScale"
    )
    return interactionSource to scale
}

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
        animationSpec = tween(durationMillis = 300, easing = BetterUiEaseOut),
        label = "ambientTint"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmbientBackdropBrush)
    ) {
        // Atmospheric light field so frosted glass layers have real depth to refract
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ambientTint.copy(alpha = 0.16f),
                            Color(0xFF1D2B44).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(540f, 340f),
                        radius = 960f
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

                    val (widgetInteract, widgetScale) = rememberPressScale()
                    Box(
                        modifier = Modifier
                            .scale(widgetScale)
                            .glassSurface(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = widgetInteract,
                                indication = null
                            ) {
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
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Pasang Widget",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkPrimary
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (!hasDndPermission || !canExactAlarm) {
                    item {
                        PermissionBanner(
                            hasDndPermission = hasDndPermission,
                            canExactAlarm = canExactAlarm,
                            onRequestDnd = onRequestDndPermission,
                            onRequestExactAlarm = onRequestExactAlarmPermission
                        )
                    }
                }

                // Seamless Hero directly on the atmospheric canvas (no boxed card!)
                item {
                    SeamlessAcousticHero(
                        currentMode = currentMode,
                        ambientTint = ambientTint,
                        nextSummary = nextSummary,
                        quickTimerEndMillis = quickTimerEndMillis,
                        onSelectMode = onSelectMode,
                        onStartQuickTimer = onStartQuickTimer,
                        onCancelQuickTimer = onCancelQuickTimer
                    )
                }

                // Sleek Holiday / Cuti pill
                item {
                    HolidayGlassPill(
                        holidayNameToday = holidayNameToday,
                        isTodayCustomOff = isTodayCustomOff,
                        onToggleTodayOff = onToggleTodayOff
                    )
                }

                // Schedules Section Header with inline "+ Jadwal" button (zero FAB overlap!)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "JADWAL OTOMATIS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                                Text(
                                    text = "${schedules.count { it.enabled }} dari ${schedules.size} aktif",
                                    fontSize = 12.sp,
                                    color = InkMuted,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }

                            val (addInteract, addScale) = rememberPressScale()
                            Row(
                                modifier = Modifier
                                    .scale(addScale)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SignalVermilion)
                                    .clickable(
                                        interactionSource = addInteract,
                                        indication = null
                                    ) {
                                        editingSchedule = null
                                        showEditor = true
                                    }
                                    .padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Jadwal",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }

                        // Single frosted glass ledger for schedules
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSurface(RoundedCornerShape(18.dp))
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
                                        text = "Ketuk + Jadwal untuk mengatur jam kantor, istirahat, dan pulang.",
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
private fun SeamlessAcousticHero(
    currentMode: RingerTarget,
    ambientTint: Color,
    nextSummary: String?,
    quickTimerEndMillis: Long,
    onSelectMode: (RingerTarget) -> Unit,
    onStartQuickTimer: (Int) -> Unit,
    onCancelQuickTimer: () -> Unit
) {
    val modeLabel = when (currentMode) {
        RingerTarget.SILENT -> "Senyap"
        RingerTarget.VIBRATE -> "Getar"
        RingerTarget.NORMAL -> "Bunyi"
    }

    val modeIcon = when (currentMode) {
        RingerTarget.SILENT -> Icons.Outlined.NotificationsOff
        RingerTarget.VIBRATE -> Icons.Outlined.Vibration
        RingerTarget.NORMAL -> Icons.Outlined.NotificationsActive
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Status readout directly on the seamless canvas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ambientTint)
                    )
                    Text(
                        text = "STATUS PERANGKAT",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = modeLabel,
                    style = MaterialTheme.typography.displaySmall,
                    color = InkPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = nextSummary?.let { "Berikutnya: $it" } ?: "Tidak ada jadwal aktif",
                    fontSize = 13.sp,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Frosted acoustic emblem badge
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .glassSurface(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = modeIcon,
                    contentDescription = modeLabel,
                    tint = ambientTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Concentric 3-way frosted glass switcher: outer 14.dp, padding 4.dp -> inner 10.dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                RingerTarget.NORMAL to "Bunyi",
                RingerTarget.VIBRATE to "Getar",
                RingerTarget.SILENT to "Senyap"
            ).forEach { (target, label) ->
                val selected = currentMode == target
                val (interact, scale) = rememberPressScale()
                val activeBg by animateColorAsState(
                    targetValue = when {
                        !selected -> Color.Transparent
                        target == RingerTarget.SILENT -> SignalVermilion
                        else -> Color.White.copy(alpha = 0.14f)
                    },
                    animationSpec = tween(durationMillis = 150, easing = BetterUiEaseOut),
                    label = "segBg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .scale(scale)
                        .clip(RoundedCornerShape(10.dp))
                        .background(activeBg)
                        .then(
                            if (selected && target != RingerTarget.SILENT) {
                                Modifier.border(
                                    BorderStroke(1.dp, HairlineStrong),
                                    RoundedCornerShape(10.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = interact,
                            indication = null
                        ) { onSelectMode(target) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) Color.White else InkSecondary
                    )
                }
            }
        }

        // Quick Timer strip
        val now = System.currentTimeMillis()
        if (quickTimerEndMillis > now) {
            val endStr = remember(quickTimerEndMillis) {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(quickTimerEndMillis))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15 to "15m", 30 to "30m", 60 to "1j", 120 to "2j").forEach { (mins, label) ->
                        val (chipInteract, chipScale) = rememberPressScale()
                        Box(
                            modifier = Modifier
                                .scale(chipScale)
                                .glassSurface(RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = chipInteract,
                                    indication = null
                                ) { onStartQuickTimer(mins) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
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
private fun HolidayGlassPill(
    holidayNameToday: String?,
    isTodayCustomOff: Boolean,
    onToggleTodayOff: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    text = "Jadwal kantor dilewati · HP tetap Bunyi",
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
                        "Aktif · Jadwal silent kantor dilewati"
                    } else {
                        "Lewati silent kantor khusus hari ini"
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
                    uncheckedTrackColor = Color.Black.copy(alpha = 0.3f),
                    uncheckedBorderColor = HairlineStrong
                )
            )
        }
    }
}

@Composable
private fun PermissionBanner(
    hasDndPermission: Boolean,
    canExactAlarm: Boolean,
    onRequestDnd: () -> Unit,
    onRequestExactAlarm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!hasDndPermission) {
            PermissionRow(
                title = "Akses Jangan Ganggu (DND)",
                subtitle = "Diperlukan agar mode Senyap berfungsi",
                onClick = onRequestDnd
            )
        }
        if (!hasDndPermission && !canExactAlarm) {
            HorizontalDivider(thickness = 1.dp, color = Hairline)
        }
        if (!canExactAlarm) {
            PermissionRow(
                title = "Izin Alarm Tepat Waktu",
                subtitle = "Agar jadwal berganti akurat di menitnya",
                onClick = onRequestExactAlarm
            )
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val (interact, scale) = rememberPressScale()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = InkSecondary
            )
        }
        Box(
            modifier = Modifier
                .scale(scale)
                .clip(RoundedCornerShape(8.dp))
                .background(SignalVermilion.copy(alpha = 0.16f))
                .border(BorderStroke(1.dp, SignalVermilion.copy(alpha = 0.45f)), RoundedCornerShape(8.dp))
                .clickable(
                    interactionSource = interact,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Izinkan",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = SignalVermilion
            )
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
                color = if (schedule.enabled) InkPrimary else InkSecondary,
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
                uncheckedTrackColor = Color.Black.copy(alpha = 0.3f),
                uncheckedBorderColor = HairlineStrong
            )
        )
    }
}
