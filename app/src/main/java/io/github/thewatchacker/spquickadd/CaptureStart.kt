package io.github.thewatchacker.spquickadd

/**
 * How the add-task box was asked to open. One rule for every way in: follow the
 * "Start with voice" setting unless the way in was made to always listen or always type.
 * The tile follows the setting; "Speak a task" and "Type a task" are fixed; a pinned
 * project icon or a widget is whichever its owner chose when making it. Kept free of
 * Android imports so its tests run anywhere.
 */
object CaptureStart {
    /** Intent extra naming how to open; absent means "follow the setting". */
    const val EXTRA = "io.github.thewatchacker.spquickadd.START"
    const val VOICE = "voice"
    const val TYPE = "type"

    /** Stored for a widget that follows the setting (an intent just leaves the extra out). */
    const val SETTING = "setting"

    /** The three choices offered when pinning or placing, in the order shown. */
    val CHOICES = listOf(SETTING, VOICE, TYPE)

    /** Whether the box opens the speech recognizer straight away. */
    fun shouldListen(start: String?, startWithVoice: Boolean, canListen: Boolean): Boolean =
        canListen && when (start) {
            VOICE -> true
            TYPE -> false
            else -> startWithVoice
        }

    /**
     * A widget's stored choice. Widgets placed before 0.3.0 stored none, and they always
     * listened, so they still do; only a widget placed or changed since can follow the setting.
     */
    fun forWidget(stored: String?): String = when (stored) {
        null -> VOICE
        in CHOICES -> stored
        else -> SETTING
    }

    /** The intent extra for a choice: none for the setting, so the box decides as for the tile. */
    fun extraFor(choice: String): String? = choice.takeIf { it == VOICE || it == TYPE }
}

/**
 * IDs of pinned project icons. Each icon gets its own, `project:<id>:<choice>:<serial>`,
 * so taking one icon off the home screen leaves its twins alone. IDs from the 0.3.0
 * previews, `project:<id>` (follow the setting) and `project:<id>:<choice>`, still read.
 * Project IDs hold no ':' (see [ProjectAddress]), so the parts read back unambiguously.
 */
object ProjectShortcutId {
    private const val PREFIX = "project:"

    fun of(projectId: String, choice: String, serial: String): String = "$PREFIX$projectId:$choice:$serial"

    /** The project ID and choice in an icon's ID, or null for an ID that isn't one of ours. */
    fun parse(shortcutId: String): Pair<String, String>? {
        if (!shortcutId.startsWith(PREFIX)) return null
        val parts = shortcutId.removePrefix(PREFIX).split(':')
        val projectId = parts[0].ifEmpty { return null }
        return when (parts.size) {
            1 -> projectId to CaptureStart.SETTING
            2, 3 -> parts[1].takeIf { it in CaptureStart.CHOICES && (parts.size == 2 || parts[2].isNotEmpty()) }
                ?.let { projectId to it }
            else -> null
        }
    }
}
