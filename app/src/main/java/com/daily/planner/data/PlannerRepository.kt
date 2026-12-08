package com.daily.planner.data

import android.content.Context
import com.daily.planner.model.FocusRecord
import com.daily.planner.model.TaskCategory
import com.daily.planner.model.TaskQuadrant
import com.daily.planner.model.TodoItem
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PlannerRepository(context: Context) {

    private val prefs = context.getSharedPreferences("daily_planner_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_INITIALIZED = "initialized_v2"
        private const val KEY_TODOS = "todos_json"
        private const val KEY_RECORDS = "records_json"

        fun todayDateKey(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }
    }

    fun loadTodos(): List<TodoItem> {
        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            val defaults = createSampleTodos()
            saveTodos(defaults)
            val sampleRecords = createSampleRecords()
            saveRecords(sampleRecords)
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            return defaults
        }
        val raw = prefs.getString(KEY_TODOS, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { idx ->
                val obj = array.getJSONObject(idx)
                TodoItem(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    note = obj.optString("note", ""),
                    category = TaskCategory.fromName(obj.optString("category", "STUDY")),
                    quadrant = TaskQuadrant.fromName(obj.optString("quadrant", "URGENT_IMPORTANT")),
                    estimatedPomodoros = obj.optInt("estimatedPomodoros", 2),
                    completedPomodoros = obj.optInt("completedPomodoros", 0),
                    durationMinutes = obj.optInt("durationMinutes", 25),
                    isCompleted = obj.optBoolean("isCompleted", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveTodos(todos: List<TodoItem>) {
        val array = JSONArray()
        todos.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("note", item.note)
                put("category", item.category.name)
                put("quadrant", item.quadrant.name)
                put("estimatedPomodoros", item.estimatedPomodoros)
                put("completedPomodoros", item.completedPomodoros)
                put("durationMinutes", item.durationMinutes)
                put("isCompleted", item.isCompleted)
                put("createdAt", item.createdAt)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TODOS, array.toString()).apply()
    }

    fun loadRecords(): List<FocusRecord> {
        val raw = prefs.getString(KEY_RECORDS, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { idx ->
                val obj = array.getJSONObject(idx)
                FocusRecord(
                    id = obj.getString("id"),
                    taskId = if (obj.isNull("taskId")) null else obj.optString("taskId"),
                    taskTitle = obj.getString("taskTitle"),
                    category = TaskCategory.fromName(obj.optString("category", "STUDY")),
                    durationMinutes = obj.optInt("durationMinutes", 25),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    dateKey = obj.optString("dateKey", todayDateKey())
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveRecords(records: List<FocusRecord>) {
        val array = JSONArray()
        records.forEach { rec ->
            val obj = JSONObject().apply {
                put("id", rec.id)
                put("taskId", rec.taskId ?: JSONObject.NULL)
                put("taskTitle", rec.taskTitle)
                put("category", rec.category.name)
                put("durationMinutes", rec.durationMinutes)
                put("timestamp", rec.timestamp)
                put("dateKey", rec.dateKey)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_RECORDS, array.toString()).apply()
    }

    private fun createSampleTodos(): List<TodoItem> = listOf(
        TodoItem(
            title = "MySQL 数据更新与多表联查专项训练",
            note = "重点复习 UPDATE 语法与条件过滤，整理易错 SQL 语句",
            category = TaskCategory.CODING,
            quadrant = TaskQuadrant.URGENT_IMPORTANT,
            estimatedPomodoros = 3,
            completedPomodoros = 1,
            durationMinutes = 25
        ),
        TodoItem(
            title = "英语高频核心词汇记忆与阅读真题精练",
            note = "完成 1 篇阅读理解并标注长难句结构",
            category = TaskCategory.ENGLISH,
            quadrant = TaskQuadrant.NOT_URGENT_IMPORTANT,
            estimatedPomodoros = 2,
            completedPomodoros = 1,
            durationMinutes = 25
        ),
        TodoItem(
            title = "数学函数与数列综合模拟卷订正",
            note = "重做错题本第 3 单元典型大题",
            category = TaskCategory.EXAM,
            quadrant = TaskQuadrant.URGENT_IMPORTANT,
            estimatedPomodoros = 2,
            completedPomodoros = 0,
            durationMinutes = 30
        ),
        TodoItem(
            title = "整理本周专业课思维导图笔记",
            note = "归纳数据结构与数据库核心考点",
            category = TaskCategory.STUDY,
            quadrant = TaskQuadrant.NOT_URGENT_IMPORTANT,
            estimatedPomodoros = 2,
            completedPomodoros = 2,
            durationMinutes = 25,
            isCompleted = true
        )
    )

    private fun createSampleRecords(): List<FocusRecord> {
        val today = todayDateKey()
        val now = System.currentTimeMillis()
        return listOf(
            FocusRecord(
                taskTitle = "MySQL 数据更新与多表联查专项训练",
                category = TaskCategory.CODING,
                durationMinutes = 25,
                timestamp = now - 3600_000L * 2,
                dateKey = today
            ),
            FocusRecord(
                taskTitle = "英语高频核心词汇记忆与阅读真题精练",
                category = TaskCategory.ENGLISH,
                durationMinutes = 25,
                timestamp = now - 3600_000L,
                dateKey = today
            )
        )
    }
}
