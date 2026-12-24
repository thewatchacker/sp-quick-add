package io.github.thewatchacker.spquickadd

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews

/**
 * The 1x1 home-screen widget: one button that opens the add-task box. When it is placed
 * (WidgetSetupActivity) its owner chooses where it sends and how it starts, the same two
 * choices a pinned project icon has; out of the box it follows the settings. A widget set
 * to a project shows its name. Widgets placed before 0.3.0 stay on the default project
 * and keep always listening, as they did. It never refreshes on a timer; it is redrawn
 * only when its choices or its project change.
 */
class QuickAddWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        markOldWidgets(context, except = null)
        val settings = Settings(context)
        val projects = settings.projects
        for (widgetId in widgetIds) {
            // A project removed from the list falls back to the default, as a shortcut's would.
            val project = projects.firstOrNull { it.id == settings.widgetProjectId(widgetId) }
            val start = CaptureStart.forWidget(settings.widgetStart(widgetId))
            manager.updateAppWidget(widgetId, views(context, widgetId, project, start))
        }
    }

    override fun onDeleted(context: Context, widgetIds: IntArray) {
        val settings = Settings(context)
        for (widgetId in widgetIds) settings.removeWidget(widgetId)
    }

    private fun views(context: Context, widgetId: Int, project: Project?, start: String): RemoteViews {
        val intent = Intent(context, CaptureActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            // Extras don't tell PendingIntents apart; the identifier does, one per widget,
            // and none of them matches the tile's.
            .setIdentifier("widget:$widgetId")
        CaptureStart.extraFor(start)?.let { intent.putExtra(CaptureStart.EXTRA, it) }
        if (project != null) intent.putExtra(ProjectShortcuts.EXTRA_PROJECT, project.id)
        val pending = PendingIntent.getActivity(
            context,
            REQUEST_WIDGET,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return RemoteViews(context.packageName, R.layout.widget_quick_add).apply {
            setOnClickPendingIntent(R.id.widget_button, pending)
            // The project's color; on the default project, the app's own.
            val color = project?.color ?: ProjectColor.APP
            setInt(R.id.widget_circle, "setColorFilter", context.getColor(color.shade))
            // The same symbols as pinned icons, saying what a tap does.
            setImageViewResource(
                R.id.widget_icon,
                when (start) {
                    CaptureStart.VOICE -> R.drawable.ic_widget_voice
                    CaptureStart.TYPE -> R.drawable.ic_widget_type
                    else -> R.drawable.ic_widget
                },
            )
            setContentDescription(R.id.widget_button, description(context, project, start))
            if (project != null) {
                setTextViewText(R.id.widget_project, project.name)
                setViewVisibility(R.id.widget_project, View.VISIBLE)
            } else {
                setViewVisibility(R.id.widget_project, View.GONE)
            }
        }
    }

    /** What a screen reader says: the same words the matching shortcut uses. */
    private fun description(context: Context, project: Project?, start: String): String {
        val (plain, forProject) = when (start) {
            CaptureStart.VOICE -> R.string.shortcut_speak to R.string.shortcut_project_voice
            CaptureStart.TYPE -> R.string.shortcut_type to R.string.shortcut_project_type
            else -> R.string.widget_label to R.string.shortcut_project
        }
        return if (project == null) context.getString(plain) else context.getString(forProject, project.name)
    }

    companion object {
        private const val REQUEST_WIDGET = 1

        /**
         * Once, on the first run after the update to 0.3.0: widgets already on the home
         * screen are marked "always listen", which is what they did, so their setup shows
         * that if reopened and only widgets placed from now on start out following the
         * settings. Android redraws widgets right after an app update, so this runs then.
         */
        fun markOldWidgets(context: Context, except: Int?) {
            val settings = Settings(context)
            if (settings.oldWidgetsMarked) return
            val ids = AppWidgetManager.getInstance(context)
                .getAppWidgetIds(ComponentName(context, QuickAddWidget::class.java))
            for (id in ids) {
                if (id != except && settings.widgetStart(id) == null) {
                    settings.setWidget(id, settings.widgetProjectId(id), CaptureStart.VOICE)
                }
            }
            settings.oldWidgetsMarked = true
        }

        /** Redraws every widget, after a project is renamed or recolored, has its ID changed or is removed. */
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, QuickAddWidget::class.java))
            if (ids.isNotEmpty()) QuickAddWidget().onUpdate(context, manager, ids)
        }
    }
}
