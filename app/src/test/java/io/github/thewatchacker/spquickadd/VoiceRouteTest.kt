package io.github.thewatchacker.spquickadd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceRouteTest {

    private val shopping = Project("abc123", "Shopping")
    private val home = Project("h1", "Home")
    private val homeRepair = Project("h2", "Home repair")
    private val weekend = Project("w1", "Fin de semaine")
    private val list = listOf(Projects.INBOX, shopping, home, homeRepair, weekend)

    @Test
    fun triggerAndNameRouteAndAreTakenOffTheTitle() {
        assertEquals(VoiceRoute.Match(shopping, "milk"), VoiceRoute.match("project shopping milk", list))
    }

    @Test
    fun capitalsPunctuationAndAccentsDoNotMatter() {
        assertEquals(
            VoiceRoute.Match(weekend, "croissants"),
            VoiceRoute.match("Project: Fín de Semaine, croissants", list),
        )
    }

    @Test
    fun theLongestNameThatFitsWins() {
        assertEquals(VoiceRoute.Match(homeRepair, "fix the gate"), VoiceRoute.match("project home repair fix the gate", list))
        assertEquals(VoiceRoute.Match(home, "call the plumber"), VoiceRoute.match("project home call the plumber", list))
    }

    @Test
    fun theInboxCanBeNamed() {
        assertEquals(VoiceRoute.Match(Projects.INBOX, "sort photos"), VoiceRoute.match("project inbox sort photos", list))
    }

    @Test
    fun aNameWithoutTheTriggerWordIsLeftAlone() {
        assertNull(VoiceRoute.match("shopping list for the party", list))
        assertNull(VoiceRoute.match("home by six", list))
    }

    @Test
    fun theTriggerMustComeFirst() {
        assertNull(VoiceRoute.match("finish project shopping milk", list))
    }

    @Test
    fun anUnknownNameIsLeftAlone() {
        assertNull(VoiceRoute.match("project garden plant tulips", list))
        assertNull(VoiceRoute.match("project plan for next year", list))
    }

    @Test
    fun theTriggerAloneIsLeftAlone() {
        assertNull(VoiceRoute.match("project", list))
        assertNull(VoiceRoute.match("", list))
    }

    @Test
    fun aNameWithNothingAfterItRoutesWithAnEmptyTitle() {
        assertEquals(VoiceRoute.Match(shopping, ""), VoiceRoute.match("project shopping.", list))
    }

    @Test
    fun partOfAWordIsNotAName() {
        assertNull(VoiceRoute.match("project shoppingcart milk", list))
        assertNull(VoiceRoute.match("projects shopping milk", list))
    }

    @Test
    fun theRestKeepsItsOwnWording() {
        assertEquals(
            VoiceRoute.Match(shopping, "Eggs, 2 dozen (free-range)"),
            VoiceRoute.match("project shopping - Eggs, 2 dozen (free-range)", list),
        )
    }
}
