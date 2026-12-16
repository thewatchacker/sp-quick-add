package io.github.thewatchacker.spquickadd

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * The 1x1 home-screen widget: one button that opens the add-task box already listening.
 * It holds no state and never refreshes; the box does the rest, as it does for the tile.
 */
class QuickAddWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        val intent = Intent(context, CaptureActivity::class.java)
            .putExtra(CaptureStart.EXTRA, CaptureStart.VOICE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // Its own request code, so it never shares a PendingIntent with the tile's (no extra).
        val pending = PendingIntent.getActivity(
            context,
            REQUEST_WIDGET,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val views = RemoteViews(context.packageName, R.layout.widget_quick_add)
        views.setOnClickPendingIntent(R.id.widget_button, pending)
        manager.updateAppWidget(widgetIds, views)
    }

    private companion object {
        const val REQUEST_WIDGET = 1
    }
}
