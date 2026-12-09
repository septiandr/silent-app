package com.risanggalih.senyap.ui

import android.app.DatePickerDialog
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule
import com.risanggalih.senyap.scheduler.ActiveSessionInfo
import com.risanggalih.senyap.scheduler.HolidayCalendar
import com.risanggalih.senyap.scheduler.ScheduleTimeCalculator
import com.risanggalih.senyap.ui.theme.SemanticSound
import com.risanggalih.senyap.ui.theme.SemanticVibrate
import com.risanggalih.senyap.ui.theme.SenyapColors
import com.risanggalih.senyap.ui.theme.SignalVermilion
import com.risanggalih.senyap.widget.SenyapWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val BetterUiEaseOut = CubicBezierEasing(0.2f, 0f, 0f, 1f)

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
    customOffDays: Set<String>,
    schedules: List<SilentSchedule>,
    onSelectMode: (RingerTarget) -> Unit,
    onStartQuickTimer: (Int) -> Unit,
    onCancelQuickTimer: () -> Unit,
    onToggleTodayOff: () -> Unit,
    onToggleCustomOffDate: (String) -> Unit,
    onToggleSchedule: (String, Boolean) -> Unit,
    onSaveSchedule: (SilentSchedule) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onApplyOfficeTemplate: () -> Unit,
    onRequestDndPermission: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit
) {
    val context = LocalContext.current
    val palette = SenyapColors.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingSchedule by remember { mutableStateOf<SilentSchedule?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var showQuickTimerSheet by remember { mutableStateOf(false) }
    var showPermissionsSheet by remember { mutableStateOf(false) }

    val nextSummary = remember(schedules) {
        ScheduleTimeCalculator.nextEventSummary(schedules, System.currentTimeMillis())
    }
    val activeSession = remember(schedules, customOffDays) {
        ScheduleTimeCalculator.activeSessionInfo(
            schedules = schedules,
            nowMillis = System.currentTimeMillis(),
            customOffDays = customOffDays
        )
    }

    val needsAnyPermission = !hasDndPermission || !canExactAlarm

    Scaffold(
        containerColor = palette.canvas,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Senyap",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = palette.inkPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (needsAnyPermission) {
                        val (permInteract, permScale) = rememberPressScale()
                        Row(
                            modifier = Modifier
                                .scale(permScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SignalVermilion.copy(alpha = 0.14f))
                                .clickable(
                                    interactionSource = permInteract,
                                    indication = null
                                ) { showPermissionsSheet = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SignalVermilion)
                            )
                            Text(
                                text = "Izin",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SignalVermilion
                            )
                        }
                    }

                    val (widgetInteract, widgetScale) = rememberPressScale()
                    Row(
                        modifier = Modifier
                            .scale(widgetScale)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceCard)
                            .clickable(
                                interactionSource = widgetInteract,
                                indication = null
                            ) {
                                val manager = AppWidgetManager.getInstance(context)
                                val provider = ComponentName(
                                    context,
                                    SenyapWidgetProvider::class.java
                                )
                                val existingIds = manager.getAppWidgetIds(provider)
                                if (existingIds.isNotEmpty()) {
                                    Toast.makeText(
                                        context,
                                        "Widget Senyap sudah terpasang (${existingIds.size} aktif)",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else if (manager.isRequestPinAppWidgetSupported) {
                                    val callbackIntent = Intent(
                                        context,
                                        SenyapWidgetProvider::class.java
                                    ).apply {
                                        action = SenyapWidgetProvider.ACTION_WIDGET_PINNED
                                    }
                                    val successCallback = PendingIntent.getBroadcast(
                                        context,
                                        201,
                                        callbackIntent,
                                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                                    )
                                    val requested = manager.requestPinAppWidget(
                                        provider,
                                        null,
                                        successCallback
                                    )
                                    if (requested) {
                                        Toast.makeText(
                                            context,
                                            "Konfirmasi pemasangan widget di layar utama",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Tambahkan widget Senyap dari menu Widget layar utama",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Tambahkan widget Senyap dari menu Widget layar utama",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Widgets,
                            contentDescription = "Pasang Widget",
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Widget",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.inkPrimary
                        )
                    }
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                TonalBottomNav(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = selectedTab,
            animationSpec = tween(durationMillis = 150, easing = BetterUiEaseOut),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "tabCrossfade"
        ) { tab ->
            when (tab) {
                0 -> ControlTabContent(
                    currentMode = currentMode,
                    nextSummary = nextSummary,
                    activeSession = activeSession,
                    quickTimerEndMillis = quickTimerEndMillis,
                    holidayNameToday = holidayNameToday,
                    isTodayCustomOff = isTodayCustomOff,
                    onSelectMode = onSelectMode,
                    onOpenQuickTimer = { showQuickTimerSheet = true },
                    onCancelQuickTimer = onCancelQuickTimer,
                    onToggleTodayOff = onToggleTodayOff
                )
                else -> ScheduleTabContent(
                    schedules = schedules,
                    activeSession = activeSession,
                    customOffDays = customOffDays,
                    onToggleSchedule = onToggleSchedule,
                    onEditSchedule = {
                        editingSchedule = it
                        showEditor = true
                    },
                    onAddSchedule = {
                        editingSchedule = null
                        showEditor = true
                    },
                    onApplyOfficeTemplate = onApplyOfficeTemplate,
                    onToggleCustomOffDate = onToggleCustomOffDate
                )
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
            containerColor = palette.surfaceElevated,
            contentColor = palette.inkPrimary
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
                    color = palette.inkPrimary
                )
                Text(
                    text = "HP masuk mode Senyap dan otomatis kembali Bunyi saat timer selesai.",
                    fontSize = 13.sp,
                    color = palette.inkSecondary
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceTrack)
                                .clickable(
                                    interactionSource = interact,
                                    indication = null
                                ) {
                                    onStartQuickTimer(mins)
                                    showQuickTimerSheet = false
                                }
                                .padding(vertical = 15.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.inkPrimary,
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
            containerColor = palette.surfaceElevated,
            contentColor = palette.inkPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Izin Sistem Diperlukan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkPrimary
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
private fun ControlTabContent(
    currentMode: RingerTarget,
    nextSummary: String?,
    activeSession: ActiveSessionInfo?,
    quickTimerEndMillis: Long,
    holidayNameToday: String?,
    isTodayCustomOff: Boolean,
    onSelectMode: (RingerTarget) -> Unit,
    onOpenQuickTimer: () -> Unit,
    onCancelQuickTimer: () -> Unit,
    onToggleTodayOff: () -> Unit
) {
    val palette = SenyapColors.current
    val haptic = LocalHapticFeedback.current

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val remainder = 1000L - (nowMillis % 1000L)
            delay(remainder.coerceAtLeast(100L))
        }
    }

    val clockText = remember(nowMillis) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis / 60_000L) {
        SimpleDateFormat("EEEE, d MMM yyyy", Locale("id", "ID")).format(Date(nowMillis))
    }

    val heroStart by animateColorAsState(
        targetValue = when (currentMode) {
            RingerTarget.NORMAL -> palette.soundHeroStart
            RingerTarget.VIBRATE -> palette.vibrateHeroStart
            RingerTarget.SILENT -> palette.silentHeroStart
        },
        animationSpec = tween(durationMillis = 260, easing = BetterUiEaseOut),
        label = "heroStart"
    )
    val heroEnd by animateColorAsState(
        targetValue = when (currentMode) {
            RingerTarget.NORMAL -> palette.soundHeroEnd
            RingerTarget.VIBRATE -> palette.vibrateHeroEnd
            RingerTarget.SILENT -> palette.silentHeroEnd
        },
        animationSpec = tween(durationMillis = 260, easing = BetterUiEaseOut),
        label = "heroEnd"
    )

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
    val quickActionLabel = if (currentMode == RingerTarget.NORMAL) {
        "Ketuk untuk Senyap"
    } else {
        "Ketuk untuk Bunyikan"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sculpted Rich Gradient Hero Card
        val (heroInteract, heroScale) = rememberPressScale()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .scale(heroScale)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(colors = listOf(heroStart, heroEnd))
                )
                .clickable(
                    interactionSource = heroInteract,
                    indication = null
                ) {
                    val target = if (currentMode == RingerTarget.NORMAL) {
                        RingerTarget.SILENT
                    } else {
                        RingerTarget.NORMAL
                    }
                    onSelectMode(target)
                }
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top: Live Clock + Icon Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = clockText,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.heroInkPrimary,
                            style = TextStyle(
                                fontFeatureSettings = "tnum",
                                letterSpacing = 0.8.sp
                            )
                        )
                        Text(
                            text = dateText,
                            fontSize = 12.sp,
                            color = palette.heroInkSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.heroPillBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = modeIcon,
                            contentDescription = modeLabel,
                            tint = palette.heroInkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Middle: Large Status + Active Session / Next Schedule
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (holidayNameToday != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.heroPillBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Tanggal Merah · $holidayNameToday",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.heroInkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = modeLabel,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.4).sp,
                        color = palette.heroInkPrimary
                    )

                    if (activeSession != null) {
                        val endStr = String.format("%02d:%02d", activeSession.endHour, activeSession.endMinute)
                        val remStr = if (activeSession.remainingMinutes >= 60) {
                            "${activeSession.remainingMinutes / 60}j ${activeSession.remainingMinutes % 60}m"
                        } else {
                            "${activeSession.remainingMinutes}m"
                        }
                        Text(
                            text = "${activeSession.scheduleName} · Bunyi $endStr ($remStr lagi)",
                            fontSize = 13.sp,
                            color = palette.heroInkSecondary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(activeSession.progress.coerceIn(0.04f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    } else {
                        Text(
                            text = nextSummary?.let { "Berikutnya: $it" } ?: "Tidak ada jadwal aktif",
                            fontSize = 13.sp,
                            color = palette.heroInkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Bottom: 1-tap prompt pill inside hero
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.heroPillBg)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = quickActionLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.heroInkPrimary
                    )
                }
            }
        }

        // Clean Borderless 3-Way Segmented Mode Control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.surfaceCard)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf(
                Triple(RingerTarget.NORMAL, "Bunyi", SemanticSound),
                Triple(RingerTarget.VIBRATE, "Getar", SemanticVibrate),
                Triple(RingerTarget.SILENT, "Senyap", SignalVermilion)
            ).forEach { (target, label, accent) ->
                val selected = currentMode == target
                val (interact, scale) = rememberPressScale()
                val bg by animateColorAsState(
                    targetValue = if (selected) accent else Color.Transparent,
                    animationSpec = tween(durationMillis = 150, easing = BetterUiEaseOut),
                    label = "segBg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .scale(scale)
                        .clip(RoundedCornerShape(13.dp))
                        .background(bg)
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
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else palette.inkSecondary
                    )
                }
            }
        }

        // Two Clean Borderless Tonal Quick Tiles
        val timerActive = quickTimerEndMillis > nowMillis
        val offActive = isTodayCustomOff || holidayNameToday != null

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val (timerInteract, timerScale) = rememberPressScale()
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .scale(timerScale)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surfaceCard)
                    .clickable(
                        interactionSource = timerInteract,
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (timerActive) onCancelQuickTimer() else onOpenQuickTimer()
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (timerActive) SignalVermilion.copy(alpha = 0.16f) else palette.surfaceTrack
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = if (timerActive) SignalVermilion else palette.inkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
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
                        fontWeight = FontWeight.SemiBold,
                        color = if (timerActive) SignalVermilion else palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = if (timerActive) "Ketuk batal" else "15m – 2 jam",
                        fontSize = 11.sp,
                        color = palette.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val (offInteract, offScale) = rememberPressScale()
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .scale(offScale)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surfaceCard)
                    .clickable(
                        interactionSource = offInteract,
                        indication = null,
                        enabled = holidayNameToday == null || isTodayCustomOff
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleTodayOff()
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (offActive) SemanticSound.copy(alpha = 0.16f) else palette.surfaceTrack
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EventAvailable,
                        contentDescription = null,
                        tint = if (offActive) SemanticSound else palette.inkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isTodayCustomOff) "Cuti Aktif" else if (holidayNameToday != null) "Tanggal Merah" else "Cuti Hari Ini",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (offActive) SemanticSound else palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (offActive) "Kantor bunyi" else "Liburkan hari ini",
                        fontSize = 11.sp,
                        color = palette.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleTabContent(
    schedules: List<SilentSchedule>,
    activeSession: ActiveSessionInfo?,
    customOffDays: Set<String>,
    onToggleSchedule: (String, Boolean) -> Unit,
    onEditSchedule: (SilentSchedule) -> Unit,
    onAddSchedule: () -> Unit,
    onApplyOfficeTemplate: () -> Unit,
    onToggleCustomOffDate: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = SenyapColors.current
    val upcomingHolidays = remember {
        HolidayCalendar.upcomingHolidays(System.currentTimeMillis(), limit = 3)
    }
    val sortedCustomOffDays = remember(customOffDays) { customOffDays.sorted() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Jadwal Otomatis",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "${schedules.count { it.enabled }} dari ${schedules.size} jadwal aktif",
                        fontSize = 13.sp,
                        color = palette.inkSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                val (addInteract, addScale) = rememberPressScale()
                Row(
                    modifier = Modifier
                        .scale(addScale)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SignalVermilion)
                        .clickable(
                            interactionSource = addInteract,
                            indication = null,
                            onClick = onAddSchedule
                        )
                        .padding(start = 12.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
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
                        text = "Tambah",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        item {
            val (tplInteract, tplScale) = rememberPressScale()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(tplScale)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.surfaceCard)
                    .clickable(
                        interactionSource = tplInteract,
                        indication = null,
                        onClick = onApplyOfficeTemplate
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Template Kantor (08–12 & 13–17)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "Senin–Jumat · Istirahat 12–13 bunyi · Libur tetap bunyi",
                        fontSize = 11.sp,
                        color = palette.inkSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SignalVermilion.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Terapkan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SignalVermilion
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.surfaceCard)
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
                            color = palette.inkPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Ketuk + Tambah untuk menjadwalkan jam kantor, istirahat, dan pulang.",
                            fontSize = 13.sp,
                            color = palette.inkSecondary
                        )
                    }
                } else {
                    schedules.forEachIndexed { index, schedule ->
                        ScheduleTonalRow(
                            schedule = schedule,
                            isActiveNow = activeSession?.scheduleId == schedule.id,
                            onToggle = { enabled -> onToggleSchedule(schedule.id, enabled) },
                            onClick = { onEditSchedule(schedule) }
                        )
                        if (index < schedules.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                thickness = 1.dp,
                                color = palette.divider
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = SemanticSound,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Libur Nasional & Cuti",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.inkSecondary
                        )
                    }

                    val (cutiInteract, cutiScale) = rememberPressScale()
                    Row(
                        modifier = Modifier
                            .scale(cutiScale)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SemanticSound.copy(alpha = 0.14f))
                            .clickable(
                                interactionSource = cutiInteract,
                                indication = null
                            ) {
                                val cal = java.util.Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val key = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                        onToggleCustomOffDate(key)
                                    },
                                    cal.get(java.util.Calendar.YEAR),
                                    cal.get(java.util.Calendar.MONTH),
                                    cal.get(java.util.Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = SemanticSound,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Cuti",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SemanticSound
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surfaceCard)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (sortedCustomOffDays.isNotEmpty()) {
                        Text(
                            text = "Cuti Pribadi (ketuk untuk hapus)",
                            fontSize = 11.sp,
                            color = palette.inkMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sortedCustomOffDays.forEach { key ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SemanticSound.copy(alpha = 0.14f))
                                        .clickable { onToggleCustomOffDate(key) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$key  ×",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SemanticSound,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.divider)
                    }

                    upcomingHolidays.forEach { (dateKey, holidayName) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = holidayName,
                                fontSize = 13.sp,
                                color = palette.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 12.dp)
                            )
                            Text(
                                text = dateKey,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SemanticSound,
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
private fun TonalBottomNav(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val palette = SenyapColors.current
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surfaceCard)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val items = listOf(
            Triple(0, "Kontrol", Icons.Outlined.GraphicEq),
            Triple(1, "Jadwal", Icons.Outlined.Schedule)
        )
        items.forEach { (index, label, icon) ->
            val selected = selectedTab == index
            val (interact, scale) = rememberPressScale()
            val bg by animateColorAsState(
                targetValue = if (selected) palette.surfaceThumb else Color.Transparent,
                animationSpec = tween(durationMillis = 150, easing = BetterUiEaseOut),
                label = "navBg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .scale(scale)
                    .clip(RoundedCornerShape(17.dp))
                    .background(bg)
                    .clickable(
                        interactionSource = interact,
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(index)
                    }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) palette.inkPrimary else palette.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) palette.inkPrimary else palette.inkMuted
                )
            }
        }
    }
}

@Composable
private fun TonalToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = SenyapColors.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) SignalVermilion else palette.surfaceTrack,
        animationSpec = tween(durationMillis = 150, easing = BetterUiEaseOut),
        label = "toggleTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 3.dp,
        animationSpec = tween(durationMillis = 150, easing = BetterUiEaseOut),
        label = "toggleThumb"
    )

    Box(
        modifier = Modifier
            .width(48.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
private fun PermissionSheetRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = SenyapColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceTrack)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.inkPrimary)
            Spacer(Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = palette.inkSecondary)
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
private fun ScheduleTonalRow(
    schedule: SilentSchedule,
    isActiveNow: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val palette = SenyapColors.current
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
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = timeText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (schedule.enabled) palette.inkPrimary else palette.inkSecondary,
                    style = TextStyle(
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-0.5).sp
                    )
                )
                if (isActiveNow) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SignalVermilion.copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Aktif",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SignalVermilion
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitleText,
                fontSize = 13.sp,
                color = if (schedule.enabled) palette.inkSecondary else palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        TonalToggle(
            checked = schedule.enabled,
            onCheckedChange = onToggle
        )
    }
}
