package com.example.pz11marenich.data

import android.content.Context
import com.example.pz11marenich.model.Task
import org.json.JSONArray
import org.json.JSONObject

/**
 * Локальное хранилище задач в SharedPreferences (JSON).
 *
 * Создан: 17-12-2026
 * Автор: Участник №1
 */
class TaskRepository(context: Context) {

    private val preferences =
        context.getSharedPreferences("pz11_tasks", Context.MODE_PRIVATE)

    /** Загружает сохраненный список задач. */
    fun load(): List<Task> {
        val raw = preferences.getString(KEY_TASKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                Task(
                    id = item.optInt("id"),
                    title = item.optString("title"),
                    completed = item.optBoolean("completed")
                )
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Сохраняет список задач.
     *
     * @param tasks актуальный список
     */
    fun save(tasks: List<Task>) {
        val array = JSONArray()
        tasks.forEach { task ->
            array.put(
                JSONObject().apply {
                    put("id", task.id)
                    put("title", task.title)
                    put("completed", task.completed)
                }
            )
        }
        preferences.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    private companion object {
        const val KEY_TASKS = "tasks"
    }
}
