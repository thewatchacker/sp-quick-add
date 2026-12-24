package io.github.thewatchacker.spquickadd

import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner

/**
 * Asked by the home screen when a widget is placed, and again from its long-press menu:
 * where this widget sends tasks and how it starts, the same two choices as pinning a
 * project. Both start on "follow the settings" for a new widget. A question with nothing
 * to choose (only the Inbox, or no speech recognizer) is left out; with neither, the
 * widget is placed at once.
 */
class WidgetSetupActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val manager = AppWidgetManager.getInstance(this)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID ||
            manager.getAppWidgetInfo(widgetId)?.provider != ComponentName(this, QuickAddWidget::class.java)
        ) {
            finish()
            return
        }
        QuickAddWidget.markOldWidgets(this, except = widgetId) // this one is new, not old
        val settings = Settings(this)
        val projects = settings.projects
        val askProject = projects.size > 1
        val askStart = Device.canRecognizeSpeech(this)
        if (!askProject && !askStart) return done(settings, widgetId, null, CaptureStart.SETTING)

        // A widget being changed starts on its current choices; a new one, with none, on the settings.
        val currentStart = settings.widgetStart(widgetId)?.let { CaptureStart.forWidget(it) } ?: CaptureStart.SETTING

        val view = layoutInflater.inflate(R.layout.widget_setup, null)
        val choices: List<Project?> = listOf(null) + projects
        val projectPicker = view.findViewById<Spinner>(R.id.widget_setup_project)
        projectPicker.adapter = adapter(choices.map { it?.name ?: getString(R.string.widget_setup_default) })
        projectPicker.setSelection(choices.indexOfFirst { it?.id == settings.widgetProjectId(widgetId) }.coerceAtLeast(0))
        val startPicker = view.findViewById<Spinner>(R.id.widget_setup_start)
        startPicker.adapter = adapter(startChoiceLabels(this).toList())
        startPicker.setSelection(CaptureStart.CHOICES.indexOf(currentStart))
        if (!askProject) view.findViewById<View>(R.id.widget_setup_project_group).visibility = View.GONE
        if (!askStart) view.findViewById<View>(R.id.widget_setup_start_group).visibility = View.GONE

        AlertDialog.Builder(this)
            .setTitle(R.string.widget_setup_title)
            .setView(view)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val start = if (askStart) CaptureStart.CHOICES[startPicker.selectedItemPosition] else CaptureStart.SETTING
                done(settings, widgetId, choices[projectPicker.selectedItemPosition], start)
            }
            .setNegativeButton(android.R.string.cancel) { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .show()
    }

    private fun adapter(labels: List<String>) =
        ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

    private fun done(settings: Settings, widgetId: Int, project: Project?, start: String) {
        settings.setWidget(widgetId, project?.id, start)
        QuickAddWidget.refreshAll(this)
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        finish()
    }
}
