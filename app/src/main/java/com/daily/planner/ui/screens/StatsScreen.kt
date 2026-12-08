package com.daily.planner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.data.PlannerRepository
import com.daily.planner.model.TaskCategory
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    viewModel: PlannerViewModel,
    bottomPadding: PaddingValues
) {
    val todayKey = PlannerRepository.todayDateKey()
    val records = viewModel.focusRecords
    val todos = viewModel.todos

    val todayMinutes = records.filter { it.dateKey == todayKey }.sumOf { it.durationMinutes }
    val todayPomodoros = records.count { it.dateKey == todayKey }
    val totalMinutes = records.sumOf { it.durationMinutes }
    val completionRate = if (todos.isEmpty()) 0 else {
        (todos.count { it.isCompleted } * 100) / todos.size
    }

    // Build last 7 days dataset
    val last7Days = remember(records.size, todayMinutes) {
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val labelFormat = SimpleDateFormat("M/d", Locale.getDefault())
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = keyFormat.format(cal.time)
            val label = if (offset == 0) "今天" else labelFormat.format(cal.time)
            val mins = records.filter { it.dateKey == key }.sumOf { it.durationMinutes }
            Triple(key, label, mins)
        }
    }

    val maxDailyMinutes = (last7Days.maxOfOrNull { it.third } ?: 60).coerceAtLeast(30)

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
            )
    ) {
        Text(
            text = "学习与效率复盘",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = DesignTokens.ColorTextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "专注数据统计",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DesignTokens.ColorTextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3 KPI Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiStatCard(
                title = "今日专注",
                value = "${todayMinutes}m",
                subtitle = "$todayPomodoros 个番茄",
                accent = DesignTokens.ColorPrimary,
                modifier = Modifier.weight(1f)
            )
            KpiStatCard(
                title = "累计专注",
                value = String.format(Locale.US, "%.1fh", totalMinutes / 60f),
                subtitle = "共 ${records.size} 次",
                accent = DesignTokens.ColorSecondary,
                modifier = Modifier.weight(1f)
            )
            KpiStatCard(
                title = "任务完成率",
                value = "$completionRate%",
                subtitle = "${todos.count { it.isCompleted }}/${todos.size} 项",
                accent = DesignTokens.ColorSuccess,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 7-Day Focus Bar Chart
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.RadiusCard))
                .background(DesignTokens.ColorSurface)
                .border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard))
                .padding(16.dp)
        ) {
            Text(
                text = "近 7 日专注时长趋势（分钟）",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DesignTokens.ColorTextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val barCount = last7Days.size
                val slotWidth = size.width / barCount
                val barWidth = slotWidth * 0.44f

                last7Days.forEachIndexed { index, (_, _, mins) ->
                    val ratio = mins.toFloat() / maxDailyMinutes.toFloat()
                    val barHeight = (size.height * ratio).coerceAtLeast(if (mins > 0) 10.dp.toPx() else 4.dp.toPx())
                    val left = index * slotWidth + (slotWidth - barWidth) / 2f
                    val top = size.height - barHeight

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (mins > 0) {
                                listOf(DesignTokens.ColorPrimary, Color(0xFFFF8A7A))
                            } else {
                                listOf(DesignTokens.ColorBorder, DesignTokens.ColorBorder)
                            }
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                last7Days.forEach { (_, label, mins) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${mins}m",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mins > 0) DesignTokens.ColorPrimary else DesignTokens.ColorTextMuted
                        )
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            color = DesignTokens.ColorTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Category Distribution
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.RadiusCard))
                .background(DesignTokens.ColorSurface)
                .border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard))
                .padding(16.dp)
        ) {
            Text(
                text = "各科目 / 领域时间分布",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DesignTokens.ColorTextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            val safeTotal = totalMinutes.coerceAtLeast(1)
            TaskCategory.entries.forEach { cat ->
                val catMins = records.filter { it.category == cat }.sumOf { it.durationMinutes }
                val ratio = catMins.toFloat() / safeTotal.toFloat()
                Column(modifier = Modifier.padding(vertical = 5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = cat.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DesignTokens.ColorTextPrimary
                        )
                        Text(
                            text = "${catMins} 分钟 (${(ratio * 100).toInt()}%)",
                            fontSize = 12.sp,
                            color = DesignTokens.ColorTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = cat.color,
                        trackColor = cat.color.copy(alpha = 0.14f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recent Focus Timeline
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.RadiusCard))
                .background(DesignTokens.ColorSurface)
                .border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard))
                .padding(16.dp)
        ) {
            Text(
                text = "最近专注记录",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DesignTokens.ColorTextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (records.isEmpty()) {
                Text(
                    text = "暂无专注记录，去「专注」页面开启你的第一个番茄钟吧！",
                    fontSize = 13.sp,
                    color = DesignTokens.ColorTextMuted
                )
            } else {
                val timeFormat = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
                records.take(8).forEach { rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(rec.category.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = rec.taskTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DesignTokens.ColorTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = timeFormat.format(Date(rec.timestamp)),
                                    fontSize = 11.sp,
                                    color = DesignTokens.ColorTextMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+${rec.durationMinutes}m",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DesignTokens.ColorPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(DesignTokens.RadiusCard))
            .background(DesignTokens.ColorSurface)
            .border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DesignTokens.ColorTextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 11.sp,
            color = DesignTokens.ColorTextMuted
        )
    }
}
