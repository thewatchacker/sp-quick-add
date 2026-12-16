package io.github.thewatchacker.spquickadd

/**
 * How the add-task box was asked to open. The tile and the plain box follow the
 * "Start with voice" setting; the "Speak a task" shortcut and the widget ask for voice
 * outright, and the "Type a task" shortcut asks for the keyboard. Kept free of Android
 * imports so its tests run anywhere.
 */
object CaptureStart {
    /** Intent extra naming how to open; absent means "follow the setting". */
    const val EXTRA = "io.github.thewatchacker.spquickadd.START"
    const val VOICE = "voice"
    const val TYPE = "type"

    /** Whether the box opens the speech recognizer straight away. */
    fun shouldListen(start: String?, startWithVoice: Boolean, canListen: Boolean): Boolean =
        canListen && when (start) {
            VOICE -> true
            TYPE -> false
            else -> startWithVoice
        }
}
