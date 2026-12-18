package com.example.ratewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Locale

/**
 * 桌面小组件：显示用户关注的 1~2 种汇率。
 * 点击小组件会打开设置界面。
 */
class RateWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            renderWidget(context, appWidgetManager, id)
        }
    }

    /** 用户第一次把小组件加到桌面时，安排每日更新并马上抓一次 */
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        RateWorker.schedule(context)
        RateWorker.runOnce(context)
    }

    private fun renderWidget(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        val prefs = RatePrefs(context)
        val base = prefs.baseCurrency
        val watched = prefs.watchedCurrencies.toList()
        val rateMap = prefs.rates
        val date = prefs.updateDate.ifEmpty { "尚未更新" }

        views.setTextViewText(R.id.widget_date, "更新：$date    基准：$base")
        fillLine(views, R.id.widget_line1, watched.getOrNull(0), base, rateMap)
        fillLine(views, R.id.widget_line2, watched.getOrNull(1), base, rateMap)

        val openApp = Intent(context, MainActivity::class.java)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        views.setOnClickPendingIntent(
            R.id.widget_root,
            PendingIntent.getActivity(context, 0, openApp, flags)
        )

        manager.updateAppWidget(id, views)
    }

    private fun fillLine(
        views: RemoteViews,
        viewId: Int,
        target: String?,
        base: String,
        rates: Map<String, Double>
    ) {
        if (target == null) {
            views.setTextViewText(viewId, "（在 App 里勾选关注的货币）")
            return
        }
        val rate = rates[target]
        val text = if (rate == null) {
            "$target / $base   等待更新…"
        } else {
            "1 $target = ${"%.4f".format(Locale.US, rate)} $base"
        }
        views.setTextViewText(viewId, text)
    }

    companion object {
        /** 通知系统重新渲染所有本应用的小组件（数据已在本地缓存里） */
        fun refreshWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, RateWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            val intent = Intent(context, RateWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }
}
