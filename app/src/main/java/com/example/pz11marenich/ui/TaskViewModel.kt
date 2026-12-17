package com.example.pz11marenich.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.pz11marenich.data.TaskRepository
import com.example.pz11marenich.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel списка задач: добавление, переключение статуса, удаление и подсчет.
 *
 * Создан: 17-12-2026
 * Автор: Участник №1
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository(application)

    private val _tasks = MutableStateFlow(repository.load())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    /**
     * Добавляет задачу, если название корректно.
     *
     * @param rawTitle введенный пользователем текст
     * @return true, если задача создана
     */
    fun addTask(rawTitle: String): Boolean {
        val title = rawTitle.trim()
        return when {
            title.isEmpty() -> {
                _message.value = "Введите название задачи"
                false
            }

            title.length > MAX_TITLE -> {
                _message.value = "Название не должно превышать $MAX_TITLE символов"
                false
            }

            else -> {
                val updated = _tasks.value + Task(id = nextId(), title = title)
                update(updated)
                true
            }
        }
    }

    /**
     * Меняет состояние задачи «новая / выполнено».
     *
     * @param id идентификатор задачи
     */
    fun toggleTask(id: Int) {
        update(
            _tasks.value.map { task ->
                if (task.id == id) task.copy(completed = !task.completed) else task
            }
        )
    }

    /**
     * Удаляет задачу.
     *
     * @param id идентификатор задачи
     */
    fun deleteTask(id: Int) {
        update(_tasks.value.filterNot { it.id == id })
    }

    /** Сбрасывает показанное сообщение. */
    fun consumeMessage() {
        _message.value = null
    }

    private fun update(list: List<Task>) {
        _tasks.value = list
        repository.save(list)
    }

    private fun nextId(): Int = (_tasks.value.maxOfOrNull { it.id } ?: 0) + 1

    companion object {
        const val MAX_TITLE = 80
    }
}
