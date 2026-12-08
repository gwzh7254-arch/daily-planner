package com.daily.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.TaskQuadrant
import com.daily.planner.model.TodoItem
import com.daily.planner.ui.components.TaskEditorSheet
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel

@Composable
fun QuadrantScreen(
    viewModel: PlannerViewModel,
    bottomPadding: PaddingValues
) {
    var addingToQuadrant by remember { mutableStateOf<TaskQuadrant?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DesignTokens.ColorBackground)
            .statusBarsPadding()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomPadding.calculateBottomPadding() + 8.dp
            )
    ) {
        Text(
            text = "艾森豪威尔矩阵",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = DesignTokens.ColorTextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "四象限时间管理",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DesignTokens.ColorTextPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        val rows = TaskQuadrant.entries.chunked(2)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { quadrant ->
                        val itemsInQuad = viewModel.todos.filter { it.quadrant == quadrant }
                        QuadrantBox(
                            quadrant = quadrant,
                            tasks = itemsInQuad,
                            onAddClick = { addingToQuadrant = quadrant },
                            onToggleTask = { viewModel.toggleTodoCompleted(it.id) },
                            onFocusTask = { viewModel.startFocusForTask(it) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }

    addingToQuadrant?.let { targetQuad ->
        TaskEditorSheet(
            defaultQuadrant = targetQuad,
            onDismiss = { addingToQuadrant = null },
            onSave = { title, note, cat, quad, pomodoros, duration ->
                viewModel.addTodo(title, note, cat, quad, pomodoros, duration)
            }
        )
    }
}

@Composable
private fun QuadrantBox(
    quadrant: TaskQuadrant,
    tasks: List<TodoItem>,
    onAddClick: () -> Unit,
    onToggleTask: (TodoItem) -> Unit,
    onFocusTask: (TodoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(DesignTokens.RadiusCard))
            .background(DesignTokens.ColorSurface)
            .border(1.dp, quadrant.color.copy(alpha = 0.28f), RoundedCornerShape(DesignTokens.RadiusCard))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(quadrant.color)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = quadrant.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = quadrant.color
                )
            }

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(quadrant.color.copy(alpha = 0.12f))
                    .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "新增",
                    tint = quadrant.color,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "暂无事项",
                    fontSize = 12.sp,
                    color = DesignTokens.ColorTextMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DesignTokens.ColorSurfaceSubtle)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (task.isCompleted) DesignTokens.ColorSuccess else DesignTokens.ColorTextMuted,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onToggleTask(task) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = task.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (task.isCompleted) DesignTokens.ColorTextMuted else DesignTokens.ColorTextPrimary,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (!task.isCompleted) {
                            IconButton(
                                onClick = { onFocusTask(task) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "专注",
                                    tint = quadrant.color,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
