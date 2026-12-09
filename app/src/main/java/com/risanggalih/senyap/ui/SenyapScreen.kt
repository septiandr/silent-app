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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.risanggalih.senyap.ui.theme.CanvasObsidian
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
import com.risanggalih.senyap.ui.theme.SurfaceElevated
import com.risanggalih.senyap.widget.SenyapWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BetterUiEaseOut = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(20.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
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
    var showQuickTimerSheet by remember { mutableStateOf(false) }
    var showPermissionsSheet by remember { mutableStateOf(false) }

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

    val needsAnyPermission = !hasDndPermission || !canExactAlarm

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmbientBackdropBrush)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ambientTint.copy(alpha = 0.14f),
                            Color(0xFF1D2B44).copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(540f, 320f),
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
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Senyap",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3).sp,
                        color = InkPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (needsAnyPermission) {
                            val (permInteract, permScale) = rememberPressScale()
                            Row(
                                modifier = Modifier
                                    .scale(permScale)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SignalVermilion.copy(alpha = 0.16f))
                                    .border(
                                        BorderStroke(1.dp, SignalVermilion.copy(alpha = 0.4f)),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(
                                        interactionSource = permInteract,
                                        indication = null
                                    ) { showPermissionsSheet = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(SignalVermilion)
                                )
                                Text(
                                    text = "Izin",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SignalVermilion
                                )
                            }
                        }

                        val (widgetInteract, widgetScale) = rememberPressScale()
                        Row(
                            modifier = Modifier
                                .scale(widgetScale)
                                .clip(RoundedCornerShape(10.dp))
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
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Widgets,
                                contentDescription = "Pasang Widget",
                                tint = InkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Widget",
                                fontSize = 13.sp,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // 1. Airy Status Hero + Concentric 3-way Mode Switcher
                item {
                    AiryStatusHero(
                        currentMode = currentMode,
                        ambientTint = ambientTint,
                        nextSummary = nextSummary,
                        holidayNameToday = holidayNameToday,
                        onSelectMode = onSelectMode
                    )
                }

                // 2. Two clean, spacious quick action pills (Senyap Cepat & Cuti Hari Ini)
                item {
                    QuickActionsRow(
                        quickTimerEndMillis = quickTimerEndMillis,
                        holidayNameToday = holidayNameToday,
                        isTodayCustomOff = isTodayCustomOff,
                        onOpenQuickTimer = { showQuickTimerSheet = true },
                        onCancelQuickTimer = onCancelQuickTimer,
                        onToggleTodayOff = onToggleTodayOff
                    )
                }

                // 3. Spacious Schedules Section
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Jadwal",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )

                            val (addInteract, addScale) = rememberPressScale()
                            Row(
                                modifier = Modifier
                                    .scale(addScale)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(
                                        interactionSource = addInteract,
                                        indication = null
                                    ) {
                                        editingSchedule = null
                                        showEditor = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = SignalVermilion,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Tambah",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SignalVermilion
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSurface(RoundedCornerShape(20.dp))
                        ) {
                            if (schedules.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp, vertical = 32.dp)
                                ) {
                                    Text(
                                        text = "Belum ada jadwal",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = InkPrimary
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Ketuk + Tambah untuk menjadwalkan jam kantor, istirahat, dan pulang.",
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
                                            modifier = Modifier.padding(horizontal = 22.dp),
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

    if (showQuickTimerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickTimerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceElevated,
            contentColor = InkPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Senyap Sementara",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                )
                Text(
                    text = "HP akan masuk mode Senyap dan otomatis kembali Bunyi setelah durasi selesai.",
                    fontSize = 13.sp,
                    color = InkSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(15 to "15m", 30 to "30m", 60 to "1 Jam", 120 to "2 Jam").forEach { (mins, label) ->
                        val (interact, scale) = rememberPressScale()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .scale(scale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CanvasObsidian)
                                .border(BorderStroke(1.dp, HairlineStrong), RoundedCornerShape(12.dp))
                                .clickable(
                                    interactionSource = interact,
                                    indication = null
                                ) {
                                    onStartQuickTimer(mins)
                                    showQuickTimerSheet = false
                                }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPermissionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPermissionsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceElevated,
            contentColor = InkPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Izin Sistem Diperlukan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                )
                if (!hasDndPermission) {
                    PermissionSheetRow(
                        title = "Akses Jangan Ganggu (DND)",
                        subtitle = "Agar aplikasi dan widget bisa mengaktifkan mode Senyap.",
                        onClick = {
                            showPermissionsSheet = false
                            onRequestDndPermission()
                        }
                    )
                }
                if (!canExactAlarm) {
                    PermissionSheetRow(
                        title = "Izin Alarm Tepat Waktu",
                        subtitle = "Agar pergantian jadwal masuk/istirahat/pulang tepat waktu.",
                        onClick = {
                            showPermissionsSheet = false
                            onRequestExactAlarmPermission()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiryStatusHero(
    currentMode: RingerTarget,
    ambientTint: Color,
    nextSummary: String?,
    holidayNameToday: String?,
    onSelectMode: (RingerTarget) -> Unit
) {
    val modeLabel = when (currentMode) {
        RingerTarget.SILENT -> "Senyap"
        RingerTarget.VIBRATE -> "Getar"
        RingerTarget.NORMAL -> "Bunyi"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Column {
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
                    text = holidayNameToday?.let { "Libur · $it" } ?: "Status Saat Ini",
                    fontSize = 13.sp,
                    color = if (holidayNameToday != null) SemanticSound else InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = modeLabel,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp,
                color = InkPrimary
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = nextSummary ?: "Tidak ada jadwal aktif",
                fontSize = 14.sp,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Concentric 3-way frosted glass switcher: outer 16.dp, padding 4.dp -> inner 12.dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(16.dp))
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(activeBg)
                        .then(
                            if (selected && target != RingerTarget.SILENT) {
                                Modifier.border(
                                    BorderStroke(1.dp, HairlineStrong),
                                    RoundedCornerShape(12.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = interact,
                            indication = null
                        ) { onSelectMode(target) }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) Color.White else InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    quickTimerEndMillis: Long,
    holidayNameToday: String?,
    isTodayCustomOff: Boolean,
    onOpenQuickTimer: () -> Unit,
    onCancelQuickTimer: () -> Unit,
    onToggleTodayOff: () -> Unit
) {
    val now = System.currentTimeMillis()
    val timerActive = quickTimerEndMillis > now

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val (timerInteract, timerScale) = rememberPressScale()
        Row(
            modifier = Modifier
                .weight(1f)
                .scale(timerScale)
                .glassSurface(RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = timerInteract,
                    indication = null
                ) {
                    if (timerActive) onCancelQuickTimer() else onOpenQuickTimer()
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = null,
                tint = if (timerActive) SignalVermilion else InkSecondary,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = if (timerActive) {
                        val endStr = SimpleDateFormat("HH:mm", Locale.getDefault())
                            .format(Date(quickTimerEndMillis))
                        "Hingga $endStr"
                    } else {
                        "Senyap Cepat"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (timerActive) SignalVermilion else InkPrimary,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = if (timerActive) "Ketuk untuk batal" else "15m – 2 jam",
                    fontSize = 11.sp,
                    color = InkMuted
                )
            }
        }

        val (offInteract, offScale) = rememberPressScale()
        val offActive = isTodayCustomOff || holidayNameToday != null
        Row(
            modifier = Modifier
                .weight(1f)
                .scale(offScale)
                .glassSurface(RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = offInteract,
                    indication = null,
                    enabled = holidayNameToday == null || isTodayCustomOff
                ) { onToggleTodayOff() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.EventAvailable,
                contentDescription = null,
                tint = if (offActive) SemanticSound else InkSecondary,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = if (isTodayCustomOff) "Cuti Aktif" else if (holidayNameToday != null) "Tanggal Merah" else "Cuti Hari Ini",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (offActive) SemanticSound else InkPrimary
                )
                Text(
                    text = if (offActive) "Kantor tetap bunyi" else "Ketuk jika libur",
                    fontSize = 11.sp,
                    color = InkMuted
                )
            }
        }
    }
}

@Composable
private fun PermissionSheetRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CanvasObsidian)
            .border(BorderStroke(1.dp, HairlineStrong), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
            Spacer(Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = InkSecondary)
        }
        Text(
            text = "Buka",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = SignalVermilion
        )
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

    val subtitleText = buildList {
        add(schedule.name)
        if (schedule.hasBreak) {
            add("Istirahat ${schedule.formattedBreakRange()}")
        }
        add(schedule.formattedDays())
    }.joinToString(" · ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = timeText,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (schedule.enabled) InkPrimary else InkSecondary,
                style = TextStyle(
                    fontFeatureSettings = "tnum",
                    letterSpacing = (-0.5).sp
                )
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitleText,
                fontSize = 13.sp,
                color = if (schedule.enabled) InkSecondary else InkMuted,
                maxLines = 1,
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
