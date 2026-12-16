package io.github.thewatchacker.spquickadd

import org.junit.Assert.assertFalse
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
