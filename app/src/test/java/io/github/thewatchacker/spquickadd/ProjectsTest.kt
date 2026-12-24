package io.github.thewatchacker.spquickadd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProjectsTest {

    private val shopping = Project("abc123", "Shopping")
    private val work = Project("Xh7mR2kq9VbN4tYc1LpZs", "Work")

    @Test
    fun encodeThenDecodeKeepsOrderAndNames() {
        val list = listOf(shopping, work)
        assertEquals(list, Projects.decode(Projects.encode(list)))
    }

    @Test
    fun namesWithTabsLineBreaksAndPercentSignsSurvive() {
        val odd = Project("p1", "Home\tand\nGarden 100%")
        assertEquals(listOf(odd), Projects.decode(Projects.encode(listOf(odd))))
    }

    @Test
    fun everyColorSurvives() {
        for (color in ProjectColor.entries) {
            val list = listOf(shopping.copy(color = color), work)
            assertEquals(list, Projects.decode(Projects.encode(list)))
        }
    }

    @Test
    fun aListSavedBeforeColorsHasTheDefault() {
        assertEquals(listOf(shopping, work), Projects.decode("abc123\tShopping\nXh7mR2kq9VbN4tYc1LpZs\tWork"))
    }

    @Test
    fun anUnknownColorKeepsTheProject() {
        assertEquals(listOf(shopping), Projects.decode("abc123\tShopping\tmauve"))
    }

    @Test
    fun theInboxIsNeverStored() {
        assertEquals("", Projects.encode(listOf(Projects.INBOX)))
        assertEquals(emptyList<Project>(), Projects.decode("INBOX_PROJECT\tInbox"))
    }

    @Test
    fun nothingStoredIsAnEmptyList() {
        assertEquals(emptyList<Project>(), Projects.decode(null))
        assertEquals(emptyList<Project>(), Projects.decode(""))
    }

    @Test
    fun damagedLinesAreSkipped() {
        val stored = "abc123\tShopping\nno-tab-here\n\tNo id\nbad%zz\tName\n" + Projects.encode(listOf(work))
        assertEquals(listOf(shopping, work), Projects.decode(stored))
    }

    @Test
    fun aRepeatedIdKeepsTheFirst() {
        assertEquals(listOf(shopping), Projects.decode("abc123\tShopping\nabc123\tAgain"))
    }

    @Test
    fun aBlankNameShowsTheId() {
        assertEquals(listOf(Project("abc123", "abc123")), Projects.decode("abc123\t"))
    }

    @Test
    fun theFullListStartsWithTheInbox() {
        assertEquals(listOf(Projects.INBOX, shopping), Projects.withInbox(listOf(Projects.INBOX, shopping)))
    }

    @Test
    fun aLegacyProjectIdBecomesMyProject() {
        assertEquals(Project("abc123", "My project"), Projects.fromLegacy(" abc123 "))
    }

    @Test
    fun aLegacyInboxOrEmptyValueAddsNothing() {
        assertNull(Projects.fromLegacy(null))
        assertNull(Projects.fromLegacy(""))
        assertNull(Projects.fromLegacy(TaskLink.INBOX_PROJECT_ID))
    }

    @Test
    fun theBoxStartsOnTheShortcutsProject() {
        val list = Projects.withInbox(listOf(shopping, work))
        assertEquals(work, Projects.initial("Xh7mR2kq9VbN4tYc1LpZs", "abc123", list))
    }

    @Test
    fun withoutAShortcutTheBoxStartsOnTheDefault() {
        val list = Projects.withInbox(listOf(shopping, work))
        assertEquals(shopping, Projects.initial(null, "abc123", list))
    }

    @Test
    fun aShortcutForARemovedProjectFallsBackToTheDefault() {
        val list = Projects.withInbox(listOf(shopping))
        assertEquals(shopping, Projects.initial("gone", "abc123", list))
    }

    @Test
    fun aMissingDefaultFallsBackToTheInbox() {
        assertEquals(Projects.INBOX, Projects.initial(null, "gone", Projects.withInbox(emptyList())))
    }
}

class ProjectAddressTest {

    @Test
    fun aBareIdIsAccepted() {
        assertEquals(ProjectAddress.Result.Id("Xh7mR2kq9VbN4tYc1LpZs"), ProjectAddress.parse(" Xh7mR2kq9VbN4tYc1LpZs "))
    }

    @Test
    fun theIdIsTakenFromAPastedWebAppAddress() {
        assertEquals(
            ProjectAddress.Result.Id("abc-1_2"),
            ProjectAddress.parse("https://app.super-productivity.com/#/project/abc-1_2/tasks"),
        )
    }

    @Test
    fun anAddressWithoutTheTasksPartStillWorks() {
        assertEquals(
            ProjectAddress.Result.Id("abc123"),
            ProjectAddress.parse("https://app.super-productivity.com/#/project/abc123"),
        )
    }

    @Test
    fun aTagAddressIsRefusedAsATag() {
        assertEquals(
            ProjectAddress.Result.Tag,
            ProjectAddress.parse("https://app.super-productivity.com/#/tag/TODAY/tasks"),
        )
    }

    @Test
    fun emptyInputIsEmpty() {
        assertEquals(ProjectAddress.Result.Empty, ProjectAddress.parse("   "))
    }

    @Test
    fun aProjectNameOrOtherTextIsNotRecognized() {
        assertEquals(ProjectAddress.Result.NotRecognized, ProjectAddress.parse("My Project"))
        assertEquals(ProjectAddress.Result.NotRecognized, ProjectAddress.parse("https://example.com/page"))
    }
}
