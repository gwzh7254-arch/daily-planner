package com.daily.planner.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.TaskCategory
import com.daily.planner.model.TaskQuadrant
import com.daily.planner.model.TodoItem
import com.daily.planner.ui.theme.DesignTokens

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    initialTask: TodoItem? = null,
    defaultQuadrant: TaskQuadrant = TaskQuadrant.URGENT_IMPORTANT,
    onDismiss: () -> Unit,
    onSave: (title: String, note: String, category: TaskCategory, quadrant: TaskQuadrant, pomodoros: Int, duration: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var note by remember { mutableStateOf(initialTask?.note ?: "") }
    var selectedCategory by remember { mutableStateOf(initialTask?.category ?: TaskCategory.STUDY) }
    var selectedQuadrant by remember { mutableStateOf(initialTask?.quadrant ?: defaultQuadrant) }
    var estimatedPomodoros by remember { mutableIntStateOf(initialTask?.estimatedPomodoros ?: 2) }
    var durationMinutes by remember { mutableIntStateOf(initialTask?.durationMinutes ?: 25) }

    val durationPresets = listOf(15, 25, 35, 45, 60)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DesignTokens.ColorSurface,
        shape = RoundedCornerShape(topStart = DesignTokens.RadiusSheet, topEnd = DesignTokens.RadiusSheet)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DesignTokens.SpacingLarge, vertical = DesignTokens.SpacingSmall)
        ) {
            Text(
                text = if (initialTask == null) "新建每日规划" else "编辑规划任务",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DesignTokens.ColorTextPrimary
            )

            Spacer(modifier = Modifier.height(DesignTokens.SpacingMedium))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("任务名称（必填）") },
                placeholder = { Text("例如：完成 MySQL 更新语句专项练习") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(DesignTokens.RadiusSmall),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DesignTokens.ColorPrimary,
                    focusedLabelColor = DesignTokens.ColorPrimary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("备注 / 执行细节（可选）") },
                placeholder = { Text("补充重点章节、错题页码或注意事项") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(DesignTokens.RadiusSmall),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DesignTokens.ColorPrimary,
                    focusedLabelColor = DesignTokens.ColorPrimary
                )
            )

            Spacer(modifier = Modifier.height(DesignTokens.SpacingMedium))

            Text(
                text = "任务标签",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DesignTokens.ColorTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskCategory.entries.forEach { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) cat.color else DesignTokens.ColorSurfaceSubtle)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) cat.color else DesignTokens.ColorBorder,
                                shape = CircleShape
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat.label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else DesignTokens.ColorTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingMedium))

            Text(
                text = "四象限优先级",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DesignTokens.ColorTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskQuadrant.entries.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { quad ->
                            val isSelected = quad == selectedQuadrant
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(DesignTokens.RadiusSmall))
                                    .background(
                                        if (isSelected) quad.color.copy(alpha = 0.14f)
                                        else DesignTokens.ColorSurfaceSubtle
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) quad.color else DesignTokens.ColorBorder,
                                        shape = RoundedCornerShape(DesignTokens.RadiusSmall)
                                    )
                                    .clickable { selectedQuadrant = quad }
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = quad.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) quad.color else DesignTokens.ColorTextPrimary
                                )
                                Text(
                                    text = quad.subtitle,
                                    fontSize = 11.sp,
                                    color = DesignTokens.ColorTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingMedium))

            // Estimated Pomodoros & Single Duration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "预计番茄数",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DesignTokens.ColorTextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (estimatedPomodoros > 1) estimatedPomodoros-- },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DesignTokens.ColorSurfaceSubtle)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "减少", tint = DesignTokens.ColorTextPrimary)
                    }
                    Text(
                        text = "$estimatedPomodoros 个",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DesignTokens.ColorPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    IconButton(
                        onClick = { if (estimatedPomodoros < 10) estimatedPomodoros++ },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DesignTokens.ColorSurfaceSubtle)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "增加", tint = DesignTokens.ColorTextPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "单个番茄时长（分钟）",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DesignTokens.ColorTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationPresets.forEach { mins ->
                    val isSelected = mins == durationMinutes
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) DesignTokens.ColorPrimary else DesignTokens.ColorSurfaceSubtle)
                            .clickable { durationMinutes = mins }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mins}m",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else DesignTokens.ColorTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingLarge))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, note, selectedCategory, selectedQuadrant, estimatedPomodoros, durationMinutes)
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DesignTokens.ColorPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (initialTask == null) "添加到今日规划" else "保存修改",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(DesignTokens.SpacingLarge))
        }
    }
}
