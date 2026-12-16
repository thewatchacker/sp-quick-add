package io.github.thewatchacker.spquickadd

import android.content.Context

/** The app's three settings, stored on the device only. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Open the speech recognizer as soon as the tile is tapped. */
    var startWithVoice: Boolean
        get() = prefs.getBoolean(KEY_VOICE, false)
        set(value) = prefs.edit().putBoolean(KEY_VOICE, value).apply()

    /** Send what the recognizer heard straight away, without waiting for Add. */
    var addAfterVoice: Boolean
        get() = prefs.getBoolean(KEY_AUTO_ADD, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_ADD, value).apply()

    /**
     * Where tasks go, never empty. Earlier builds stored an empty value to mean "whichever
     * project is open"; that mode is gone, and an empty value now reads as the Inbox.
     */
    var projectId: String
        get() = prefs.getString(KEY_PROJECT, null)?.takeIf { it.isNotBlank() } ?: TaskLink.INBOX_PROJECT_ID
        set(value) = prefs.edit().putString(KEY_PROJECT, value.trim().ifEmpty { TaskLink.INBOX_PROJECT_ID }).apply()

    val isInbox: Boolean
        get() = projectId == TaskLink.INBOX_PROJECT_ID

    private companion object {
        const val KEY_VOICE = "start_with_voice"
        const val KEY_AUTO_ADD = "add_after_voice"
        const val KEY_PROJECT = "project_id"
    }
}
