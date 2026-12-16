package io.github.thewatchacker.spquickadd

import java.net.URLEncoder

/**
 * Builds Super Productivity's create-task link: the documented URL scheme action in
 * docs/wiki/3.01-API.md §4 of super-productivity/super-productivity. That page is the
 * contract; re-read it before changing anything here.
 *
 * Plain Kotlin with no Android imports, so the unit tests run on any JVM.
 */
object TaskLink {
    const val SP_PACKAGE = "com.superproductivity.superproductivity"

    /** The Inbox's fixed project id. Without a projectId the task goes to whatever is open. */
    const val INBOX_PROJECT_ID = "INBOX_PROJECT"

    /** Super Productivity rejects a longer title outright (no task is added). */
    const val MAX_TITLE = 300

    // Android matches the host case-sensitively, so it must stay lowercase.
    private const val BASE = "com.super-productivity.app://create-task"

    /** Returns null when [text] holds nothing to add. */
    fun build(text: String, projectId: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        val (title, notes) = split(trimmed)
        val params = buildList {
            add("title" to title)
            if (notes != null) add("notes" to notes)
            if (projectId.isNotBlank()) add("projectId" to projectId.trim())
        }
        return BASE + "?" + params.joinToString("&") { (key, value) -> "$key=${encode(value)}" }
    }

    /**
     * Keeps a long dictation instead of failing: the title is cut at a word boundary to
     * fit [MAX_TITLE] and marked with an ellipsis, and the full text goes into notes.
     */
    fun split(text: String): Pair<String, String?> {
        if (text.length <= MAX_TITLE) return text to null
        val limit = MAX_TITLE - 1 // room for the ellipsis
        var cut = text.lastIndexOf(' ', limit).takeIf { it > limit / 2 } ?: limit
        // Never split an emoji or other surrogate pair in half.
        if (Character.isHighSurrogate(text[cut - 1])) cut--
        return text.substring(0, cut).trimEnd() + "…" to text
    }

    // URLEncoder does form encoding (space becomes '+'). Percent-encode spaces instead so
    // the link reads the same to any decoder; a literal '+' is already %2B by this point.
    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8).replace("+", "%20")
}
