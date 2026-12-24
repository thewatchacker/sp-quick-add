package io.github.thewatchacker.spquickadd

/**
 * The colors a project can have on its pinned icons and widgets (record D22). A color says
 * which project, the symbol on it says how it starts. Every one is dark enough for the
 * white symbol. [APP] is the app's own color, blue, and the default; the orange Debug copy
 * shows orange there, so orange is not offered as a project color.
 *
 * Plain Kotlin with no Android imports; the shades themselves are in values/colors.xml.
 */
enum class ProjectColor(val key: String) {
    APP("app"),
    OLIVE("olive"),
    PLUM("plum"),
    BURGUNDY("burgundy"),
    TEAL("teal"),
    ROSE("rose"),
    BROWN("brown"),
    CHARCOAL("charcoal");

    companion object {
        /** A stored key's color; one this version doesn't know reads as the app's own. */
        fun of(key: String?): ProjectColor = entries.firstOrNull { it.key == key } ?: APP
    }
}
