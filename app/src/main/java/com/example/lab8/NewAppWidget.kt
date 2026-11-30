package com.example.lab8

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews

class NewAppWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        internal fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            url: String = "https://google.com"
        ) {
            val views = RemoteViews(context.packageName, R.layout.new_app_widget)

            // 1. Устанавливаем текст ссылки
            views.setTextViewText(R.id.appwidget_text, url)

            // 2. Интент для открытия браузера (при клике на текст)
            val intentBrowser = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            val pendingBrowser = PendingIntent.getActivity(
                context, 0, intentBrowser,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            views.setOnClickPendingIntent(R.id.appwidget_text, pendingBrowser)

            // 3. Интент для открытия настроек (при клике на кнопку "карандаш")
            val intentEdit = Intent(context, NewAppWidgetConfigureActivity::class.java)
            // Передаем ID виджета, чтобы настройки знали, какой именно виджет менять
            intentEdit.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            // Флаг, чтобы при повторном открытии не создавался новый экран
            intentEdit.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP

            val pendingEdit = PendingIntent.getActivity(
                context, appWidgetId, intentEdit,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            views.setOnClickPendingIntent(R.id.btn_edit, pendingEdit)

            // Обновляем виджет
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}