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
    }
}
