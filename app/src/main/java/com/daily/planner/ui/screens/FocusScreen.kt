package com.daily.planner.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.FocusMode
import com.daily.planner.model.WhiteNoiseType
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel
import java.util.Locale

@Composable
fun FocusScreen(
    viewModel: PlannerViewModel,
    bottomPadding: PaddingValues
) {
    var showTaskDropdown by remember { mutableStateOf(false) }
    var showAbandonConfirm by remember { mutableStateOf(false) }

    val displaySeconds = if (viewModel.focusMode == FocusMode.COUNT_UP) {
        viewModel.elapsedSeconds
    } else {
        viewModel.remainingSeconds
    }

    val totalTargetSeconds = when (viewModel.focusMode) {
        FocusMode.POMODORO -> (viewModel.customPomodoroMinutes * 60).coerceAtLeast(1)
        FocusMode.COUNT_UP -> (60 * 60)
        FocusMode.SHORT_BREAK -> 5 * 60
        FocusMode.LONG_BREAK -> 15 * 60
    }

    val rawProgress = if (viewModel.focusMode == FocusMode.COUNT_UP) {
        (viewModel.elapsedSeconds % 3600) / 3600f
    } else {
        viewModel.remainingSeconds.toFloat() / totalTargetSeconds.toFloat()
    }
    val animatedProgress by animateFloatAsState(targetValue = rawProgress.coerceIn(0f, 1f), label = "ArcProgress")

    val minutesText = String.format(Locale.US, "%02d", displaySeconds / 60)
    val secondsText = String.format(Locale.US, "%02d", displaySeconds % 60)

    val ringAccent = when (viewModel.focusMode) {
        FocusMode.POMODORO -> DesignTokens.ColorPrimary
        FocusMode.COUNT_UP -> DesignTokens.ColorSecondary
        FocusMode.SHORT_BREAK, FocusMode.LONG_BREAK -> DesignTokens.ColorSuccess
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DesignTokens.ColorBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = bottomPadding.calculateBottomPadding() + 24.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header + Strict Mode Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "沉浸式番茄钟",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = DesignTokens.ColorTextSecondary
                )
                Text(
                    text = "深度专注",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DesignTokens.ColorTextPrimary
                )
            }

            // Strict / 学霸防分心模式 pill
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (viewModel.strictMode) DesignTokens.ColorPrimary else DesignTokens.ColorSurface)
                    .border(
                        1.dp,
                        if (viewModel.strictMode) DesignTokens.ColorPrimary else DesignTokens.ColorBorder,
                        CircleShape
                    )
                    .clickable { viewModel.strictMode = !viewModel.strictMode }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (viewModel.strictMode) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = "学霸模式",
                        tint = if (viewModel.strictMode) Color.White else DesignTokens.ColorTextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (viewModel.strictMode) "学霸模式已开" else "学霸模式",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (viewModel.strictMode) Color.White else DesignTokens.ColorTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Task Binding Selector Pill
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DesignTokens.ColorSurface)
                    .border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(16.dp))
                    .clickable(enabled = !viewModel.isTimerRunning) { showTaskDropdown = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(viewModel.activeTask?.category?.color ?: ringAccent)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = viewModel.activeTask?.title ?: "自由专注模式（点击绑定今日待办）",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DesignTokens.ColorTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!viewModel.isTimerRunning) {
                    Text(
                        text = "切换",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DesignTokens.ColorPrimary
                    )
                }
            }

            DropdownMenu(
                expanded = showTaskDropdown,
                onDismissRequest = { showTaskDropdown = false }
            ) {
                DropdownMenuItem(
                    text = { Text("自由专注（不绑定具体任务）") },
                    onClick = {
                        viewModel.selectTaskForFocus(null)
                        showTaskDropdown = false
                    }
                )
                viewModel.todos.filter { !it.isCompleted }.forEach { task ->
                    DropdownMenuItem(
                        text = { Text("${task.title} (${task.durationMinutes}m)") },
                        onClick = {
                            viewModel.selectTaskForFocus(task)
                            showTaskDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mode Tabs (番茄倒计时 / 正向计时 / 短休 / 长休)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(DesignTokens.ColorSurface)
                .border(1.dp, DesignTokens.ColorBorder, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FocusMode.entries.forEach { mode ->
                val isSelected = viewModel.focusMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (isSelected) ringAccent else Color.Transparent)
                        .clickable(enabled = !viewModel.isTimerRunning) {
                            viewModel.switchFocusMode(mode)
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else DesignTokens.ColorTextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Flip-Clock + Circular Arc Dial (Inspired by 番茄ToDo FlipClock)
        Box(
            modifier = Modifier.size(268.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                drawArc(
                    color = ringAccent.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringAccent,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // Dual Flip Clock Cards
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlipDigitCard(digits = minutesText)
                Text(
                    text = ":",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = DesignTokens.ColorClockCard
                )
                FlipDigitCard(digits = secondsText)
            }
        }

        // Quick duration presets when in Pomodoro idle state
        if (viewModel.focusMode == FocusMode.POMODORO && !viewModel.isTimerRunning) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 25, 35, 45, 60).forEach { mins ->
                    val isSelected = viewModel.customPomodoroMinutes == mins
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) ringAccent.copy(alpha = 0.15f) else DesignTokens.ColorSurface)
                            .border(
                                1.dp,
                                if (isSelected) ringAccent else DesignTokens.ColorBorder,
                                CircleShape
                            )
                            .clickable { viewModel.setPomodoroDuration(mins) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${mins}分钟",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) ringAccent else DesignTokens.ColorTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Main Action Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Reset / Abandon Button
            IconButton(
                onClick = {
                    if (viewModel.isTimerRunning && viewModel.strictMode) {
                        showAbandonConfirm = true
                    } else {
                        viewModel.resetTimer()
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(DesignTokens.ColorSurface)
                    .border(1.dp, DesignTokens.ColorBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "重置",
                    tint = DesignTokens.ColorTextSecondary
                )
            }

            // Primary Start / Pause Button
            Button(
                onClick = {
                    if (viewModel.isTimerRunning) viewModel.pauseTimer() else viewModel.startTimer()
                },
                modifier = Modifier
                    .height(58.dp)
                    .width(156.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ringAccent,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (viewModel.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (viewModel.isTimerRunning) "暂停专注" else "开始专注",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Finish Early & Record Button
            IconButton(
                onClick = { viewModel.finishEarly() },
                enabled = viewModel.elapsedSeconds >= 10,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(DesignTokens.ColorSurface)
                    .border(1.dp, DesignTokens.ColorBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "提前完成",
                    tint = if (viewModel.elapsedSeconds >= 10) DesignTokens.ColorSuccess else DesignTokens.ColorTextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Ambient White Noise Soundscape Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.RadiusCard))
                .background(DesignTokens.ColorSurface)
                .border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = DesignTokens.ColorPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "沉浸白噪音场景",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DesignTokens.ColorTextPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WhiteNoiseType.entries) { noise ->
                    val isSelected = viewModel.selectedWhiteNoise == noise
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isSelected) DesignTokens.ColorPrimarySoft
                                else DesignTokens.ColorSurfaceSubtle
                            )
                            .border(
                                1.dp,
                                if (isSelected) DesignTokens.ColorPrimary else DesignTokens.ColorBorder,
                                CircleShape
                            )
                            .clickable { viewModel.setWhiteNoise(noise) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = noise.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DesignTokens.ColorPrimary else DesignTokens.ColorTextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showAbandonConfirm) {
        AlertDialog(
            onDismissRequest = { showAbandonConfirm = false },
            title = { Text("学霸模式提醒") },
            text = { Text("当前正处于严格专注状态，确定要放弃本次番茄钟并清零进度吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbandonConfirm = false
                        viewModel.resetTimer()
                    }
                ) {
                    Text("确定放弃", color = DesignTokens.ColorPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonConfirm = false }) {
                    Text("继续专注")
                }
            }
        )
    }

    viewModel.lastCompletedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.lastCompletedMessage = null },
            title = { Text("专注达成 🎉") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { viewModel.lastCompletedMessage = null }) {
                    Text("太棒了", color = DesignTokens.ColorPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun FlipDigitCard(digits: String) {
    Box(
        modifier = Modifier
            .size(width = 86.dp, height = 104.dp)
            .shadow(10.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DesignTokens.ColorClockCard,
                        DesignTokens.ColorClockCardBottom
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digits,
            fontSize = 46.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            color = DesignTokens.ColorClockDigit
        )
        // Classic flip-clock center hinge line
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.5.dp,
            color = Color(0x66000000)
        )
    }
}
