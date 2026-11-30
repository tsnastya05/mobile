package com.example.lab8

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText

/**
 * The configuration screen for the [NewAppWidget] AppWidget.
 */
class NewAppWidgetConfigureActivity : Activity() {

    private var context: NewAppWidgetConfigureActivity? = null
    private var widgetID = 0

    public override fun onCreate(icicle: Bundle?) {
        super.onCreate(icicle)

        // Устанавливаем результат по умолчанию - отмена (если пользователь нажмет "Назад")
        setResult(RESULT_CANCELED)

        // Устанавливаем разметку окна настроек
        setContentView(R.layout.new_app_widget_configure)
        context = this

        // Получаем ID виджета из интента
        val extras = intent.extras
        if (extras != null) {
            widgetID = extras.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )

            val widgetManager = AppWidgetManager.getInstance(context)

            // Находим элементы интерфейса из файла new_app_widget_configure.xml
            val editText = findViewById<EditText>(R.id.appwidget_text)
            val button = findViewById<Button>(R.id.add_button)

            // Обработчик нажатия на кнопку "ADD WIDGET"
            button.setOnClickListener {
                // Получаем ссылку из текстового поля
                val url = editText.text.toString()

                // Передаем введенный URL в метод обновления виджета
                // (Метод updateAppWidget находится в companion object класса NewAppWidget)
                NewAppWidget.updateAppWidget(context!!, widgetManager, widgetID, url)

                // Возвращаем результат, что настройка прошла успешно
                val resultValue = Intent()
                resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetID)
                setResult(RESULT_OK, resultValue)

                // Закрываем окно настроек и возвращаемся на рабочий стол
                finish()
            }
        }
    }
}