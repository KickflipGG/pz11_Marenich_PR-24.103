package com.example.pz11marenich.model

/**
 * Модель задачи списка.
 *
 * Создан: 17-12-2026
 * Автор: Участник №1
 */
data class Task(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)
