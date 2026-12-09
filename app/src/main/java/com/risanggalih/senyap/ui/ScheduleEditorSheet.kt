package com.risanggalih.senyap.ui

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risanggalih.senyap.model.RingerTarget
import com.risanggalih.senyap.model.ScheduleActionType
import com.risanggalih.senyap.model.SilentSchedule
import com.risanggalih.senyap.ui.theme.SemanticSound
import com.risanggalih.senyap.ui.theme.SenyapColors
import com.risanggalih.senyap.ui.theme.SignalVermilion
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleEditorSheet(
    initialSchedule: SilentSchedule?,
    onDismiss: () -> Unit,
    onSave: (SilentSchedule) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val palette = SenyapColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val weekdays = remember {
        setOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY
        )
    }

    var name by remember { mutableStateOf(initialSchedule?.name ?: "") }
    var actionType by remember {
        mutableStateOf(initialSchedule?.actionType ?: ScheduleActionType.RANGE_SILENT_TO_SOUND)
    }
    var silentTarget by remember {
        mutableStateOf(initialSchedule?.silentTarget ?: RingerTarget.SILENT)
    }
    var startHour by remember { mutableIntStateOf(initialSchedule?.startHour ?: 8) }
    var startMinute by remember { mutableIntStateOf(initialSchedule?.startMinute ?: 0) }
    var endHour by remember { mutableIntStateOf(initialSchedule?.endHour ?: 17) }
    var endMinute by remember { mutableIntStateOf(initialSchedule?.endMinute ?: 0) }
    var hasBreak by remember { mutableStateOf(initialSchedule?.hasBreak ?: false) }
    var breakStartHour by remember { mutableIntStateOf(initialSchedule?.breakStartHour ?: 12) }
    var breakStartMinute by remember { mutableIntStateOf(initialSchedule?.breakStartMinute ?: 0) }
    var breakEndHour by remember { mutableIntStateOf(initialSchedule?.breakEndHour ?: 13) }
    var breakEndMinute by remember { mutableIntStateOf(initialSchedule?.breakEndMinute ?: 0) }
    var skipHolidays by remember { mutableStateOf(initialSchedule?.skipHolidays ?: true) }
    var selectedDays by remember {
        mutableStateOf(initialSchedule?.daysOfWeek ?: weekdays)
    }

    val quickNames = listOf("Jam Kerja Kantor", "Tidur Malam", "Rapat", "Ibadah", "Belajar")
    val dayItems = listOf(
        Calendar.MONDAY to "Sen",
        Calendar.TUESDAY to "Sel",
        Calendar.WEDNESDAY to "Rab",
        Calendar.THURSDAY to "Kam",
        Calendar.FRIDAY to "Jum",
        Calendar.SATURDAY to "Sab",
        Calendar.SUNDAY to "Min"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceElevated,
        contentColor = palette.inkPrimary,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialSchedule == null) "Jadwal Baru" else "Edit Jadwal",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.inkPrimary
                )
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Hapus", fontSize = 13.sp, color = SignalVermilion)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Jadwal", fontSize = 12.sp) },
                placeholder = { Text("Misal: Jam Kerja Kantor") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SignalVermilion,
                    unfocusedBorderColor = palette.hairlineStrong,
                    focusedTextColor = palette.inkPrimary,
                    unfocusedTextColor = palette.inkPrimary,
                    focusedContainerColor = palette.canvas,
                    unfocusedContainerColor = palette.canvas
                )
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickNames.forEach { preset ->
                    val selected = name == preset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) SignalVermilion.copy(alpha = 0.18f) else palette.surfaceSubtle)
                            .border(
                                BorderStroke(1.dp, if (selected) SignalVermilion else palette.hairline),
                                RoundedCornerShape(6.dp)
                            )
                            .clickable {
                                name = preset
                                if (preset == "Jam Kerja Kantor" && initialSchedule == null) {
                                    actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND
                                    startHour = 8; startMinute = 0
                                    endHour = 17; endMinute = 0
                                    hasBreak = true
                                    breakStartHour = 12; breakStartMinute = 0
                                    breakEndHour = 13; breakEndMinute = 0
                                    skipHolidays = true
                                    selectedDays = weekdays
                                } else if (preset == "Tidur Malam" && initialSchedule == null) {
                                    actionType = ScheduleActionType.RANGE_SILENT_TO_SOUND
                                    startHour = 22; startMinute = 0
                                    endHour = 6; endMinute = 0
                                    hasBreak = false
                                    skipHolidays = false
                                    selectedDays = dayItems.map { it.first }.toSet()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = preset,
                            fontSize = 12.sp,
                            color = if (selected) SignalVermilion else palette.inkSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            Spacer(Modifier.height(16.dp))

            Text(
                text = "TIPE JADWAL",
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.canvas)
                    .border(BorderStroke(1.dp, palette.hairlineStrong), RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    ScheduleActionType.RANGE_SILENT_TO_SOUND to "Rentang",
                    ScheduleActionType.SILENT_ONLY to "Silent",
                    ScheduleActionType.SOUND_ONLY to "Bunyi"
                ).forEach { (type, shortLabel) ->
                    val selected = actionType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) palette.surfaceSubtle else Color.Transparent)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        BorderStroke(1.dp, palette.hairlineStrong),
                                        RoundedCornerShape(6.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { actionType = type }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shortLabel,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) palette.inkPrimary else palette.inkSecondary
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = actionType.description,
                fontSize = 12.sp,
                color = palette.inkSecondary
            )

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimeBlockButton(
                    label = when (actionType) {
                        ScheduleActionType.RANGE_SILENT_TO_SOUND -> "MULAI SILENT"
                        ScheduleActionType.SILENT_ONLY -> "JAM SILENT"
                        ScheduleActionType.SOUND_ONLY -> "JAM BUNYI"
                    },
                    hour = startHour,
                    minute = startMinute,
                    labelColor = palette.inkSecondary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m ->
                                startHour = h
                                startMinute = m
                            },
                            startHour,
                            startMinute,
                            true
                        ).show()
                    }
                )

                if (actionType == ScheduleActionType.RANGE_SILENT_TO_SOUND) {
                    TimeBlockButton(
                        label = "PULANG / BUNYI",
                        hour = endHour,
                        minute = endMinute,
                        labelColor = SemanticSound,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    endHour = h
                                    endMinute = m
                                },
                                endHour,
                                endMinute,
                                true
                            ).show()
                        }
                    )
                }
            }

            if (actionType == ScheduleActionType.RANGE_SILENT_TO_SOUND) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Jam Istirahat (Otomatis Bunyi)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "HP berdering saat istirahat, lalu silent lagi saat masuk",
                            fontSize = 11.sp,
                            color = palette.inkSecondary
                        )
                    }
                    Switch(
                        checked = hasBreak,
                        onCheckedChange = { hasBreak = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SignalVermilion,
                            uncheckedThumbColor = palette.inkSecondary,
                            uncheckedTrackColor = palette.canvas,
                            uncheckedBorderColor = palette.hairlineStrong
                        )
                    )
                }

                if (hasBreak) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TimeBlockButton(
                            label = "MULAI ISTIRAHAT",
                            hour = breakStartHour,
                            minute = breakStartMinute,
                            labelColor = SemanticSound,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        breakStartHour = h
                                        breakStartMinute = m
                                    },
                                    breakStartHour,
                                    breakStartMinute,
                                    true
                                ).show()
                            }
                        )
                        TimeBlockButton(
                            label = "MASUK LAGI (SILENT)",
                            hour = breakEndHour,
                            minute = breakEndMinute,
                            labelColor = SignalVermilion,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        breakEndHour = h
                                        breakEndMinute = m
                                    },
                                    breakEndHour,
                                    breakEndMinute,
                                    true
                                ).show()
                            }
                        )
                    }
                }
            }

            if (actionType != ScheduleActionType.SOUND_ONLY) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "MODE HENING",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        RingerTarget.SILENT to "Senyap Total",
                        RingerTarget.VIBRATE to "Getar Saja"
                    ).forEach { (target, label) ->
                        val selected = silentTarget == target
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) SignalVermilion.copy(alpha = 0.14f) else palette.canvas
                                )
                                .border(
                                    BorderStroke(1.dp, if (selected) SignalVermilion else palette.hairlineStrong),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { silentTarget = target }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selected) SignalVermilion else palette.inkSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Tetap Bunyi saat Tanggal Merah",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "Otomatis lewati silent pada hari libur nasional & cuti",
                            fontSize = 11.sp,
                            color = palette.inkSecondary
                        )
                    }
                    Switch(
                        checked = skipHolidays,
                        onCheckedChange = { skipHolidays = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SignalVermilion,
                            uncheckedThumbColor = palette.inkSecondary,
                            uncheckedTrackColor = palette.canvas,
                            uncheckedBorderColor = palette.hairlineStrong
                        )
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HARI AKTIF",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Sen–Jum",
                        fontSize = 12.sp,
                        color = SignalVermilion,
                        modifier = Modifier.clickable { selectedDays = weekdays }
                    )
                    Text(
                        text = "Setiap hari",
                        fontSize = 12.sp,
                        color = palette.inkSecondary,
                        modifier = Modifier.clickable {
                            selectedDays = dayItems.map { it.first }.toSet()
                        }
                    )
                    Text(
                        text = "Sekali",
                        fontSize = 12.sp,
                        color = palette.inkSecondary,
                        modifier = Modifier.clickable { selectedDays = emptySet() }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                dayItems.forEach { (dayConst, label) ->
                    val active = selectedDays.contains(dayConst)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) SignalVermilion else palette.canvas)
                            .border(
                                BorderStroke(1.dp, if (active) SignalVermilion else palette.hairlineStrong),
                                RoundedCornerShape(6.dp)
                            )
                            .clickable {
                                selectedDays =
                                    if (active) selectedDays - dayConst else selectedDays + dayConst
                            }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) Color.White else palette.inkSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.canvas)
                        .border(BorderStroke(1.dp, palette.hairlineStrong), RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Batal", fontSize = 14.sp, color = palette.inkSecondary)
                }
                Button(
                    onClick = {
                        val finalName = name.trim().ifEmpty {
                            when (actionType) {
                                ScheduleActionType.RANGE_SILENT_TO_SOUND -> "Jadwal Kantor"
                                ScheduleActionType.SILENT_ONLY -> "Silent Terjadwal"
                                ScheduleActionType.SOUND_ONLY -> "Bunyi Terjadwal"
                            }
                        }
                        onSave(
                            SilentSchedule(
                                id = initialSchedule?.id ?: UUID.randomUUID().toString(),
                                name = finalName,
                                actionType = actionType,
                                silentTarget = silentTarget,
                                startHour = startHour,
                                startMinute = startMinute,
                                endHour = endHour,
                                endMinute = endMinute,
                                hasBreak = actionType == ScheduleActionType.RANGE_SILENT_TO_SOUND && hasBreak,
                                breakStartHour = breakStartHour,
                                breakStartMinute = breakStartMinute,
                                breakEndHour = breakEndHour,
                                breakEndMinute = breakEndMinute,
                                skipHolidays = actionType != ScheduleActionType.SOUND_ONLY && skipHolidays,
                                daysOfWeek = selectedDays,
                                enabled = initialSchedule?.enabled ?: true
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SignalVermilion,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Simpan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeBlockButton(
    label: String,
    hour: Int,
    minute: Int,
    labelColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = SenyapColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.canvas)
            .border(BorderStroke(1.dp, palette.hairlineStrong), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.0.sp,
            color = labelColor
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = String.format("%02d:%02d", hour, minute),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = palette.inkPrimary,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}
