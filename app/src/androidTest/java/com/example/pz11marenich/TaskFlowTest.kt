package com.example.pz11marenich

import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class TaskFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun screenshot(name: String) {
        rule.waitForIdle()
        SystemClock.sleep(600)
        val bitmap: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null),
            "shots"
        ).apply { mkdirs() }
        FileOutputStream(File(dir, name)).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun clickAdd() {
        rule.onNodeWithText("Добавить задачу").performSemanticsAction(SemanticsActions.OnClick)
        rule.waitForIdle()
    }

    @Test
    fun fullFlow() {
        val dark = (rule.activity.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val prefix = if (dark) "dark" else "light"

        rule.waitForIdle()

        // Очищаем задачи, оставшиеся от прошлого запуска
        while (rule.onAllNodesWithContentDescription("Удалить задачу").fetchSemanticsNodes().isNotEmpty()) {
            rule.onAllNodesWithContentDescription("Удалить задачу")[0]
                .performSemanticsAction(SemanticsActions.OnClick)
            rule.waitForIdle()
        }

        // 1. Пустая задача -> сообщение
        clickAdd()
        rule.waitUntil(5000) {
            rule.onAllNodesWithText("Введите название задачи").fetchSemanticsNodes().isNotEmpty()
        }
        screenshot("${prefix}_01_empty_message.png")
        rule.waitUntil(10000) {
            rule.onAllNodesWithText("Введите название задачи").fetchSemanticsNodes().isEmpty()
        }

        // 2. Ввод текста
        val field = rule.onNode(hasSetTextAction())
        field.performTextInput("Купить продукты")
        rule.waitForIdle()
        screenshot("${prefix}_02_typing.png")
        clickAdd()

        // 3. Ещё две задачи
        field.performTextInput("Позвонить маме")
        rule.waitForIdle()
        clickAdd()
        field.performTextInput("Сдать практическую №11")
        rule.waitForIdle()
        clickAdd()

        Espresso.closeSoftKeyboard()
        SystemClock.sleep(700)
        rule.waitForIdle()

        rule.onNodeWithText("Купить продукты").assertExists()
        rule.onNodeWithText("Позвонить маме").assertExists()
        screenshot("${prefix}_03_tasks.png")

        // 4. Отмечаем вторую задачу выполненной
        rule.onAllNodes(isToggleable())[1].performClick()
        SystemClock.sleep(800)
        rule.waitForIdle()
        screenshot("${prefix}_04_completed.png")

        // 5. Удаляем первую задачу
        rule.onAllNodesWithContentDescription("Удалить задачу")[0].performClick()
        SystemClock.sleep(800)
        rule.waitForIdle()
        rule.onNodeWithText("Купить продукты").assertDoesNotExist()
        screenshot("${prefix}_05_after_delete.png")
    }
}
