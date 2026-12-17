package com.example.pz11marenich.data

import android.content.Intent
import android.provider.CalendarContract
import com.example.pz11marenich.model.Task
import java.util.Calendar
import java.util.TimeZone

/**
 * Формирует намерение для добавления задачи в календарь телефона.
 *
 * Создан: 17-12-2026
 * Автор: Участник №1
 */
object CalendarInteractor {

    /**
     * Создает Intent открытия системного редактора календаря с заполненным событием.
     * Событие начинается в ближайший следующий час и длится один час.
     *
     * @param task задача, которую нужно добавить в календарь
     */
    fun createInsertIntent(task: Task): Result<Intent> = runCatching {
        val start = Calendar.getInstance().apply {
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.HOUR_OF_DAY, 1)
        }
        val end = (start.clone() as Calendar).apply {
            add(Calendar.HOUR_OF_DAY, 1)
        }
        Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, task.title)
            .putExtra(CalendarContract.Events.DESCRIPTION, "Задача из приложения «Мои задачи»")
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start.timeInMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end.timeInMillis)
            .putExtra(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            .putExtra(CalendarContract.Events.HAS_ALARM, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
