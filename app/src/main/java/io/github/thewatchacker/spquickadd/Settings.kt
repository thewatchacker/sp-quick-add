package io.github.thewatchacker.spquickadd

import android.content.Context
import android.content.SharedPreferences

/** The app's settings, stored on the device only. */
class Settings(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(context.getSharedPreferences("settings", Context.MODE_PRIVATE))

    init {
        upgradeFromSingleProject()
    }

    /** Open the speech recognizer as soon as the tile is tapped. */
    var startWithVoice: Boolean
        get() = prefs.getBoolean(KEY_VOICE, false)
        set(value) = prefs.edit().putBoolean(KEY_VOICE, value).apply()

    /** Send what the recognizer heard straight away, without waiting for Add. */
    var addAfterVoice: Boolean
        get() = prefs.getBoolean(KEY_AUTO_ADD, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_ADD, value).apply()

    /** Route a spoken "project <name> …" to that project (see [VoiceRoute]). Off by default. */
    var voiceToProject: Boolean
        get() = prefs.getBoolean(KEY_VOICE_ROUTE, false)
        set(value) = prefs.edit().putBoolean(KEY_VOICE_ROUTE, value).apply()

    /**
     * The project one home-screen widget sends to, or null for the default project.
     * Widgets placed before 0.3.0 have none and keep following the default.
     */
    fun widgetProjectId(widgetId: Int): String? = prefs.getString(KEY_WIDGET + widgetId, null)

    /** How one widget starts, as stored; read it through CaptureStart.forWidget. */
    fun widgetStart(widgetId: Int): String? = prefs.getString(KEY_WIDGET_START + widgetId, null)

    /** Saves one widget's choices; a null project means the default project. */
    fun setWidget(widgetId: Int, projectId: String?, start: String) {
        val edit = prefs.edit().putString(KEY_WIDGET_START + widgetId, start)
        if (projectId == null) edit.remove(KEY_WIDGET + widgetId) else edit.putString(KEY_WIDGET + widgetId, projectId)
        edit.apply()
    }

    /** Whether widgets from before 0.3.0 have been marked as always listening (QuickAddWidget). */
    var oldWidgetsMarked: Boolean
        get() = prefs.getBoolean(KEY_OLD_WIDGETS_MARKED, false)
        set(value) = prefs.edit().putBoolean(KEY_OLD_WIDGETS_MARKED, value).apply()

    /** Forgets a widget the user took off the home screen. */
    fun removeWidget(widgetId: Int) {
        prefs.edit().remove(KEY_WIDGET + widgetId).remove(KEY_WIDGET_START + widgetId).apply()
    }

    /** After a project's ID is changed, its widgets keep sending to it under the new ID. */
    fun moveWidgets(oldId: String, newId: String) {
        val edit = prefs.edit()
        for ((key, value) in prefs.all) {
            if (key.startsWith(KEY_WIDGET) && value == oldId) edit.putString(key, newId)
        }
        edit.apply()
    }

    /** Every project tasks can go to: the Inbox first, then the user's own (see [Projects]). */
    var projects: List<Project>
        get() = Projects.withInbox(Projects.decode(prefs.getString(KEY_PROJECTS, null)))
        set(value) = prefs.edit().putString(KEY_PROJECTS, Projects.encode(value)).apply()

    /**
     * Where the tile, the widget and the long-press shortcuts send tasks. A default that is
     * no longer in the list reads as the Inbox.
     */
    var defaultProjectId: String
        get() {
            val id = prefs.getString(KEY_DEFAULT, null)
            return projects.firstOrNull { it.id == id }?.id ?: TaskLink.INBOX_PROJECT_ID
        }
        set(value) = prefs.edit().putString(KEY_DEFAULT, value).apply()

    /**
     * Up to 0.2.0 the app stored one project ID (empty or the Inbox meaning the Inbox).
     * A real ID becomes the first list entry and stays the default, then the old key goes.
     */
    private fun upgradeFromSingleProject() {
        if (!prefs.contains(KEY_LEGACY_PROJECT)) return
        val legacy = Projects.fromLegacy(prefs.getString(KEY_LEGACY_PROJECT, null))
        val edit = prefs.edit().remove(KEY_LEGACY_PROJECT)
        if (legacy != null && !prefs.contains(KEY_PROJECTS)) {
            edit.putString(KEY_PROJECTS, Projects.encode(listOf(legacy)))
            edit.putString(KEY_DEFAULT, legacy.id)
        }
        edit.apply()
    }

    private companion object {
        const val KEY_VOICE = "start_with_voice"
        const val KEY_AUTO_ADD = "add_after_voice"
        const val KEY_LEGACY_PROJECT = "project_id"
        const val KEY_PROJECTS = "projects"
        const val KEY_DEFAULT = "default_project_id"
        const val KEY_VOICE_ROUTE = "voice_to_project"
        const val KEY_WIDGET = "widget_project_"
        const val KEY_WIDGET_START = "widget_start_"
        const val KEY_OLD_WIDGETS_MARKED = "old_widgets_marked"
    }
}
