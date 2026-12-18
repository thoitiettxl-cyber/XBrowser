package com.xbrowser.turbo

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * #11 Widget Thanh Tìm Kiếm Kính Lỏng ngoài màn hình chính Android (Google + Mic + Quét QR + AI Gemini).
 */
class XBrowserSearchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_xbrowser_search)

            views.setOnClickPendingIntent(
                R.id.widget_search_bar,
                buildActionPendingIntent(context, ACTION_WIDGET_SEARCH, 101)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_voice,
                buildActionPendingIntent(context, ACTION_SHORTCUT_VOICE, 102)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_qr,
                buildActionPendingIntent(context, ACTION_SHORTCUT_QR, 103)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_gemini,
                buildActionPendingIntent(context, ACTION_WIDGET_GEMINI, 104)
            )

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun buildActionPendingIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            this.action = action
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_WIDGET_SEARCH = "com.xbrowser.turbo.ACTION_WIDGET_SEARCH"
        const val ACTION_WIDGET_GEMINI = "com.xbrowser.turbo.ACTION_WIDGET_GEMINI"
        const val ACTION_SHORTCUT_INCOGNITO = "com.xbrowser.turbo.ACTION_SHORTCUT_INCOGNITO"
        const val ACTION_SHORTCUT_QR = "com.xbrowser.turbo.ACTION_SHORTCUT_QR"
        const val ACTION_SHORTCUT_VOICE = "com.xbrowser.turbo.ACTION_SHORTCUT_VOICE"
        const val ACTION_SHORTCUT_VAULT = "com.xbrowser.turbo.ACTION_SHORTCUT_VAULT"
    }
}
