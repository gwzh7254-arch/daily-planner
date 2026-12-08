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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.daily.planner.data.PlannerRepository
import com.daily.planner.model.TaskCategory
import com.daily.planner.model.TodoItem
import com.daily.planner.ui.components.TaskEditorSheet
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodoScreen(
    viewModel: PlannerViewModel,
    bottomPadding: PaddingValues
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TodoItem?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf<TaskCategory?>(null) }
    var hideCompleted by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val allTodos = viewModel.todos
    val completedCount = allTodos.count { it.isCompleted }
    val totalCount = allTodos.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    val todayKey = PlannerRepository.todayDateKey()
    val todayFocusMinutes = viewModel.focusRecords
        .filter { it.dateKey == todayKey }
        .sumOf { it.durationMinutes }

    val filteredTodos = allTodos.filter { item ->
        val catMatch = selectedCategoryFilter == null || item.category == selectedCategoryFilter
        val statusMatch = !hideCompleted || !item.isCompleted
        catMatch && statusMatch
    }

    val dateHeader = remember {
        SimpleDateFormat("M月d日 · EEEE", Locale.CHINA).format(Date())
    }

    Scaffold(
        containerColor = DesignTokens.ColorBackground,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 88.dp)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = DesignTokens.ColorPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 84.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "添加待办")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("新建规划", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 12.dp)
        ) {
            // Top Header & Daily Summary Card
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = dateHeader,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = DesignTokens.ColorTextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "每日规划",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DesignTokens.ColorTextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DesignTokens.ColorSurface)
                            .border(1.dp, DesignTokens.ColorBorder, CircleShape)
                            .clickable { hideCompleted = !hideCompleted }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (hideCompleted) "显示已完成" else "隐藏已完成",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DesignTokens.ColorTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Overview Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DesignTokens.RadiusCard))
                        .background(DesignTokens.ColorSurface)
                        .border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "今日完成进度",
                                fontSize = 12.sp,
                                color = DesignTokens.ColorTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$completedCount / $totalCount 项任务",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DesignTokens.ColorTextPrimary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "今日已专注",
                                fontSize = 12.sp,
                                color = DesignTokens.ColorTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${todayFocusMinutes} 分钟",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DesignTokens.ColorPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = DesignTokens.ColorPrimary,
                        trackColor = DesignTokens.ColorPrimarySoft
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChipPill(
                        label = "全部 (${allTodos.size})",
                        selected = selectedCategoryFilter == null,
                        accentColor = DesignTokens.ColorTextPrimary,
                        onClick = { selectedCategoryFilter = null }
                    )
                }
                items(TaskCategory.entries) { category ->
                    val count = allTodos.count { it.category == category }
                    FilterChipPill(
                        label = "${category.label} ($count)",
                        selected = selectedCategoryFilter == category,
                        accentColor = category.color,
                        onClick = {
                            selectedCategoryFilter = if (selectedCategoryFilter == category) null else category
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredTodos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.TaskAlt,
                            contentDescription = null,
                            tint = DesignTokens.ColorTextMuted,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "当前筛选下暂无待办任务",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DesignTokens.ColorTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "点击右下角「新建规划」开启高效一天",
                            fontSize = 13.sp,
                            color = DesignTokens.ColorTextMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = bottomPadding.calculateBottomPadding() + 80.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTodos, key = { it.id }) { task ->
                        TodoTaskCard(
                            task = task,
                            onToggleComplete = { viewModel.toggleTodoCompleted(task.id) },
                            onStartFocus = { viewModel.startFocusForTask(task) },
                            onEdit = { editingTask = task },
                            onDelete = {
                                val removed = viewModel.deleteTodo(task.id)
                                if (removed != null) {
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "已删除「${removed.title}」",
                                            actionLabel = "撤销",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreTodo(removed)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        TaskEditorSheet(
            onDismiss = { showCreateSheet = false },
            onSave = { title, note, cat, quad, pomodoros, duration ->
                viewModel.addTodo(title, note, cat, quad, pomodoros, duration)
            }
        )
    }

    editingTask?.let { target ->
        TaskEditorSheet(
            initialTask = target,
            onDismiss = { editingTask = null },
            onSave = { title, note, cat, quad, pomodoros, duration ->
                viewModel.updateTodo(
                    target.copy(
                        title = title,
                        note = note,
                        category = cat,
                        quadrant = quad,
                        estimatedPomodoros = pomodoros,
                        durationMinutes = duration
                    )
                )
            }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) accentColor else DesignTokens.ColorSurface)
            .border(
                width = 1.dp,
                color = if (selected) accentColor else DesignTokens.ColorBorder,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else DesignTokens.ColorTextSecondary
        )
    }
}

@Composable
private fun TodoTaskCard(
    task: TodoItem,
    onToggleComplete: () -> Unit,
    onStartFocus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.RadiusCard))
            .background(DesignTokens.ColorSurface)
            .border(
                width = 1.dp,
                color = if (task.isCompleted) DesignTokens.ColorBorder else task.category.color.copy(alpha = 0.25f),
                shape = RoundedCornerShape(DesignTokens.RadiusCard)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = "完成状态",
                    tint = if (task.isCompleted) DesignTokens.ColorSuccess else DesignTokens.ColorTextMuted,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isCompleted) DesignTokens.ColorTextMuted else DesignTokens.ColorTextPrimary,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.note,
                        fontSize = 13.sp,
                        color = DesignTokens.ColorTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Category badge
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(task.category.color.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = task.category.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = task.category.color
                        )
                    }

                    // Quadrant badge
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(task.quadrant.color.copy(alpha = 0.10f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = task.quadrant.shortTitle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = task.quadrant.color
                        )
                    }

                    // Pomodoro counter
                    Text(
                        text = "🍅 ${task.completedPomodoros}/${task.estimatedPomodoros} · ${task.durationMinutes}m",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = DesignTokens.ColorTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "编辑",
                        tint = DesignTokens.ColorTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "删除",
                        tint = DesignTokens.ColorTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (!task.isCompleted) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(DesignTokens.ColorPrimary)
                        .clickable(onClick = onStartFocus)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "开始专注",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "开始专注",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
