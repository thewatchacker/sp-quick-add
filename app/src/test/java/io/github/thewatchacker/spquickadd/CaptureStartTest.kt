package io.github.thewatchacker.spquickadd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptureStartTest {

    @Test
    fun voiceRequestListensEvenWithTheSettingOff() {
        assertTrue(CaptureStart.shouldListen(CaptureStart.VOICE, startWithVoice = false, canListen = true))
    }

    @Test
    fun typeRequestNeverListensEvenWithTheSettingOn() {
        assertFalse(CaptureStart.shouldListen(CaptureStart.TYPE, startWithVoice = true, canListen = true))
    }

    @Test
    fun noRequestFollowsTheSetting() {
        assertTrue(CaptureStart.shouldListen(null, startWithVoice = true, canListen = true))
        assertFalse(CaptureStart.shouldListen(null, startWithVoice = false, canListen = true))
    }

    @Test
    fun unknownRequestFollowsTheSetting() {
        assertTrue(CaptureStart.shouldListen("shout", startWithVoice = true, canListen = true))
        assertFalse(CaptureStart.shouldListen("shout", startWithVoice = false, canListen = true))
    }

    @Test
    fun nothingListensWithoutARecognizer() {
        assertFalse(CaptureStart.shouldListen(CaptureStart.VOICE, startWithVoice = true, canListen = false))
        assertFalse(CaptureStart.shouldListen(null, startWithVoice = true, canListen = false))
    }
}

class WidgetStartTest {

    @Test
    fun aWidgetFromBefore030KeepsListening() {
        assertEquals(CaptureStart.VOICE, CaptureStart.forWidget(null))
    }

    @Test
    fun aStoredChoiceIsKept() {
        for (choice in CaptureStart.CHOICES) assertEquals(choice, CaptureStart.forWidget(choice))
    }

    @Test
    fun aDamagedChoiceFollowsTheSetting() {
        assertEquals(CaptureStart.SETTING, CaptureStart.forWidget("shout"))
    }

    @Test
    fun followingTheSettingSendsNoExtra() {
        assertNull(CaptureStart.extraFor(CaptureStart.SETTING))
        assertEquals(CaptureStart.VOICE, CaptureStart.extraFor(CaptureStart.VOICE))
        assertEquals(CaptureStart.TYPE, CaptureStart.extraFor(CaptureStart.TYPE))
    }
}

class ProjectShortcutIdTest {

    @Test
    fun eachChoiceReadsBack() {
        for (choice in CaptureStart.CHOICES) {
            assertEquals("Xh7-m_2" to choice, ProjectShortcutId.parse(ProjectShortcutId.of("Xh7-m_2", choice, "k3")))
        }
    }

    @Test
    fun twoIconsOfTheSameKindGetDifferentIds() {
        assertNotEquals(
            ProjectShortcutId.of("abc", CaptureStart.VOICE, "k3"),
            ProjectShortcutId.of("abc", CaptureStart.VOICE, "k4"),
        )
    }

    @Test
    fun previewIdsStillRead() {
        assertEquals("abc" to CaptureStart.SETTING, ProjectShortcutId.parse("project:abc"))
        assertEquals("abc" to CaptureStart.VOICE, ProjectShortcutId.parse("project:abc:voice"))
    }

    @Test
    fun otherIdsAreNotOurs() {
        assertNull(ProjectShortcutId.parse("speak"))
        assertNull(ProjectShortcutId.parse("project:"))
        assertNull(ProjectShortcutId.parse("project:abc:shout"))
        assertNull(ProjectShortcutId.parse("project:abc:voice:"))
        assertNull(ProjectShortcutId.parse("project:abc:voice:k3:x"))
    }
}
