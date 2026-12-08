package com.daily.planner.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.daily.planner.data.AmbientSoundEngine
import com.daily.planner.data.PlannerRepository
import com.daily.planner.model.FocusMode
import com.daily.planner.model.FocusRecord
import com.daily.planner.model.TaskCategory
import com.daily.planner.model.TaskQuadrant
import com.daily.planner.model.TodoItem
import com.daily.planner.model.WhiteNoiseType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PlannerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlannerRepository(application.applicationContext)
    private val soundEngine = AmbientSoundEngine()

    val todos = mutableStateListOf<TodoItem>()
    val focusRecords = mutableStateListOf<FocusRecord>()

    var selectedTab by mutableIntStateOf(0)

    // Focus Timer State
    var activeTaskId by mutableStateOf<String?>(null)
    var focusMode by mutableStateOf(FocusMode.POMODORO)
    var customPomodoroMinutes by mutableIntStateOf(25)
    var remainingSeconds by mutableIntStateOf(25 * 60)
    var elapsedSeconds by mutableIntStateOf(0)
    var isTimerRunning by mutableStateOf(false)
    var strictMode by mutableStateOf(false)
    var selectedWhiteNoise by mutableStateOf(WhiteNoiseType.NONE)
    var lastCompletedMessage by mutableStateOf<String?>(null)

    private var timerJob: Job? = null

    init {
        todos.addAll(repository.loadTodos())
        focusRecords.addAll(repository.loadRecords())
        activeTaskId = todos.firstOrNull { !it.isCompleted }?.id
    }

    val activeTask: TodoItem?
        get() = todos.firstOrNull { it.id == activeTaskId }

    fun addTodo(
        title: String,
        note: String,
        category: TaskCategory,
        quadrant: TaskQuadrant,
        estimatedPomodoros: Int,
        durationMinutes: Int
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val newItem = TodoItem(
            title = cleanTitle,
            note = note.trim(),
            category = category,
            quadrant = quadrant,
            estimatedPomodoros = estimatedPomodoros.coerceIn(1, 12),
            durationMinutes = durationMinutes.coerceIn(5, 120)
        )
        todos.add(0, newItem)
        if (activeTaskId == null) {
            activeTaskId = newItem.id
            if (!isTimerRunning && focusMode == FocusMode.POMODORO) {
                customPomodoroMinutes = newItem.durationMinutes
                remainingSeconds = newItem.durationMinutes * 60
            }
        }
        repository.saveTodos(todos)
    }

    fun updateTodo(updated: TodoItem) {
        val idx = todos.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            todos[idx] = updated
            repository.saveTodos(todos)
        }
    }

    fun toggleTodoCompleted(id: String) {
        val idx = todos.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val current = todos[idx]
            todos[idx] = current.copy(isCompleted = !current.isCompleted)
            repository.saveTodos(todos)
        }
    }

    fun deleteTodo(id: String): TodoItem? {
        val idx = todos.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val removed = todos.removeAt(idx)
        if (activeTaskId == id) {
            activeTaskId = todos.firstOrNull { !it.isCompleted }?.id
        }
        repository.saveTodos(todos)
        return removed
    }

    fun restoreTodo(item: TodoItem) {
        todos.add(0, item)
        repository.saveTodos(todos)
    }

    fun startFocusForTask(task: TodoItem) {
        pauseTimer()
        activeTaskId = task.id
        focusMode = FocusMode.POMODORO
        customPomodoroMinutes = task.durationMinutes
        remainingSeconds = task.durationMinutes * 60
        elapsedSeconds = 0
        selectedTab = 2
        startTimer()
    }

    fun selectTaskForFocus(task: TodoItem?) {
        if (isTimerRunning) return
        activeTaskId = task?.id
        if (task != null && focusMode == FocusMode.POMODORO) {
            customPomodoroMinutes = task.durationMinutes
            remainingSeconds = task.durationMinutes * 60
            elapsedSeconds = 0
        }
    }

    fun switchFocusMode(mode: FocusMode) {
        if (isTimerRunning) return
        focusMode = mode
        elapsedSeconds = 0
        remainingSeconds = when (mode) {
            FocusMode.POMODORO -> customPomodoroMinutes * 60
            FocusMode.COUNT_UP -> 0
            FocusMode.SHORT_BREAK -> 5 * 60
            FocusMode.LONG_BREAK -> 15 * 60
        }
    }

    fun setPomodoroDuration(minutes: Int) {
        if (isTimerRunning) return
        customPomodoroMinutes = minutes
        if (focusMode == FocusMode.POMODORO) {
            remainingSeconds = minutes * 60
            elapsedSeconds = 0
        }
    }

    fun setWhiteNoise(type: WhiteNoiseType) {
        selectedWhiteNoise = type
        if (isTimerRunning) {
            soundEngine.play(type)
        }
    }

    fun startTimer() {
        if (isTimerRunning) return
        isTimerRunning = true
        soundEngine.play(selectedWhiteNoise)

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isTimerRunning) {
                delay(1000L)
                if (!isTimerRunning) break
                if (focusMode == FocusMode.COUNT_UP) {
                    elapsedSeconds += 1
                } else {
                    if (remainingSeconds > 0) {
                        remainingSeconds -= 1
                        elapsedSeconds += 1
                    } else {
                        completeSessionInternal()
                        break
                    }
                }
            }
        }
    }

    fun pauseTimer() {
        isTimerRunning = false
        timerJob?.cancel()
        soundEngine.stop()
    }

    fun resetTimer() {
        pauseTimer()
        elapsedSeconds = 0
        remainingSeconds = when (focusMode) {
            FocusMode.POMODORO -> customPomodoroMinutes * 60
            FocusMode.COUNT_UP -> 0
            FocusMode.SHORT_BREAK -> 5 * 60
            FocusMode.LONG_BREAK -> 15 * 60
        }
    }

    fun finishEarly() {
        if (elapsedSeconds < 60 && focusMode == FocusMode.COUNT_UP) {
            resetTimer()
            return
        }
        completeSessionInternal()
    }

    private fun completeSessionInternal() {
        pauseTimer()
        val completedMins = when (focusMode) {
            FocusMode.POMODORO -> (elapsedSeconds / 60).coerceAtLeast(1)
            FocusMode.COUNT_UP -> (elapsedSeconds / 60).coerceAtLeast(1)
            FocusMode.SHORT_BREAK -> 5
            FocusMode.LONG_BREAK -> 15
        }

        if (focusMode == FocusMode.POMODORO || focusMode == FocusMode.COUNT_UP) {
            val task = activeTask
            val record = FocusRecord(
                taskId = task?.id,
                taskTitle = task?.title ?: "自由专注时光",
                category = task?.category ?: TaskCategory.STUDY,
                durationMinutes = completedMins,
                dateKey = PlannerRepository.todayDateKey()
            )
            focusRecords.add(0, record)
            repository.saveRecords(focusRecords)

            if (task != null) {
                val idx = todos.indexOfFirst { it.id == task.id }
                if (idx >= 0) {
                    val newCount = todos[idx].completedPomodoros + 1
                    todos[idx] = todos[idx].copy(
                        completedPomodoros = newCount,
                        isCompleted = newCount >= todos[idx].estimatedPomodoros || todos[idx].isCompleted
                    )
                    repository.saveTodos(todos)
                }
            }
            lastCompletedMessage = "完成一次专注！累计专注 +${completedMins} 分钟"
        } else {
            lastCompletedMessage = "休息结束，准备好开启下一轮番茄钟了吗？"
        }

        elapsedSeconds = 0
        remainingSeconds = when (focusMode) {
            FocusMode.POMODORO -> customPomodoroMinutes * 60
            FocusMode.COUNT_UP -> 0
            FocusMode.SHORT_BREAK -> 5 * 60
            FocusMode.LONG_BREAK -> 15 * 60
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stop()
    }
}
