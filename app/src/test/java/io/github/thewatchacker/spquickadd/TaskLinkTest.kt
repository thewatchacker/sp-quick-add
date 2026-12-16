package io.github.thewatchacker.spquickadd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI
import java.net.URLDecoder

class TaskLinkTest {

    @Test
    fun buildsInboxLink() {
        assertEquals(
            "com.super-productivity.app://create-task?title=Buy%20milk&projectId=INBOX_PROJECT",
            TaskLink.build("Buy milk", TaskLink.INBOX_PROJECT_ID),
        )
    }

    @Test
    fun trimsSurroundingWhitespace() {
        assertEquals(
            "com.super-productivity.app://create-task?title=Buy%20milk&projectId=INBOX_PROJECT",
            TaskLink.build("  Buy milk \n", " INBOX_PROJECT "),
        )
    }

    @Test
    fun blankTextIsNothingToAdd() {
        assertNull(TaskLink.build("", TaskLink.INBOX_PROJECT_ID))
        assertNull(TaskLink.build("   \t ", TaskLink.INBOX_PROJECT_ID))
    }

    @Test
    fun emptyProjectIdIsLeftOut() {
        assertEquals(
            "com.super-productivity.app://create-task?title=Call%20Sam",
            TaskLink.build("Call Sam", ""),
        )
    }

    // The case MacroDroid's unencoded {lv=task} would have cut off at the '&'.
    @Test
    fun encodesCharactersThatWouldBreakTheLink() {
        val link = TaskLink.build("salt & pepper #home 100%+ tax=yes?", "")!!
        assertEquals(
            "com.super-productivity.app://create-task?title=salt%20%26%20pepper%20%23home%20100%25%2B%20tax%3Dyes%3F",
            link,
        )
        assertEquals("salt & pepper #home 100%+ tax=yes?", queryParam(link, "title"))
    }

    @Test
    fun keepsNonAsciiText() {
        val link = TaskLink.build("Café ☕ 日本", "")!!
        assertEquals("Café ☕ 日本", queryParam(link, "title"))
    }

    @Test
    fun shortTextHasNoNotes() {
        assertEquals("Short" to null, TaskLink.split("Short"))
        val exact = "x".repeat(TaskLink.MAX_TITLE)
        assertEquals(exact to null, TaskLink.split(exact))
    }

    @Test
    fun longTextIsCutAtAWordAndKeptInNotes() {
        val text = (1..80).joinToString(" ") { "word$it" }
        val (title, notes) = TaskLink.split(text)
        assertTrue(title.length <= TaskLink.MAX_TITLE)
        assertTrue(title.endsWith("…"))
        assertTrue(text.startsWith(title.dropLast(1)))
        assertTrue(text[title.length - 1] == ' ') // cut fell on a space
        assertEquals(text, notes)

        val link = TaskLink.build(text, "")!!
        assertEquals(text, queryParam(link, "notes"))
    }

    @Test
    fun longTextWithoutSpacesIsCutHard() {
        val text = "a".repeat(400)
        val (title, notes) = TaskLink.split(text)
        assertEquals(TaskLink.MAX_TITLE, title.length)
        assertEquals(text, notes)
    }

    @Test
    fun neverSplitsASurrogatePair() {
        // 298 letters then emoji: an unguarded hard cut at 299 would leave half of it.
        val text = "a".repeat(298) + "😀".repeat(10)
        val (title, _) = TaskLink.split(text)
        assertTrue(title.length <= TaskLink.MAX_TITLE)
        val body = title.dropLast(1)
        assertTrue(!Character.isHighSurrogate(body.last()))
    }

    private fun queryParam(link: String, name: String): String? =
        URI(link).rawQuery.split("&")
            .map { it.substringBefore("=") to it.substringAfter("=") }
            .firstOrNull { it.first == name }
            ?.let { URLDecoder.decode(it.second.replace("+", "%2B"), Charsets.UTF_8) }
}
