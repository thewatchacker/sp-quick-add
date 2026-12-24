package io.github.thewatchacker.spquickadd

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * A place tasks can go: a Super Productivity project ID and the name the user gave it here.
 * The name and color live only in this app; Super Productivity never sees them.
 */
data class Project(val id: String, val name: String, val color: ProjectColor = ProjectColor.APP) {
    val isInbox: Boolean get() = id == TaskLink.INBOX_PROJECT_ID
}

/**
 * The project list everything else reads: settings, the add box's dropdown and the
 * home-screen shortcuts. None of them cares where an entry came from. Today every entry
 * but the Inbox is typed in by the user, because Super Productivity offers other apps no
 * way to read its projects on Android. If it ever does, that source only has to produce
 * the same [Project] values (keyed by ID, so pinned shortcuts keep working); nothing that
 * reads the list changes.
 *
 * Plain Kotlin with no Android imports, so the unit tests run on any JVM.
 */
object Projects {
    /** Always first, never stored, never removable. */
    val INBOX = Project(TaskLink.INBOX_PROJECT_ID, "Inbox")

    /** The name given to a project carried over from 0.2.0, which stored only an ID. */
    const val UPGRADED_NAME = "My project"

    /** The full list: the Inbox, then the user's projects in the order they were added. */
    fun withInbox(userProjects: List<Project>): List<Project> =
        listOf(INBOX) + userProjects.filterNot { it.isInbox }

    /**
     * One line per project, ID and name separated by a tab, each percent-encoded so a tab
     * or line break typed into a name cannot break the format. A color other than the
     * default adds a third field; lists saved before colors existed have none.
     */
    fun encode(userProjects: List<Project>): String =
        userProjects.filterNot { it.isInbox }.joinToString("\n") {
            val color = if (it.color == ProjectColor.APP) "" else "\t${it.color.key}"
            "${enc(it.id)}\t${enc(it.name)}$color"
        }

    /** Reads [encode]'s format; a damaged line is skipped rather than failing the list. */
    fun decode(stored: String?): List<Project> {
        if (stored.isNullOrBlank()) return emptyList()
        return stored.lines().mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size !in 2..3) return@mapNotNull null
            val id = dec(parts[0])?.trim().orEmpty()
            val name = dec(parts[1])?.trim().orEmpty()
            if (id.isEmpty() || id == TaskLink.INBOX_PROJECT_ID) null
            else Project(id, name.ifEmpty { id }, ProjectColor.of(parts.getOrNull(2)))
        }.distinctBy { it.id }
    }

    /**
     * 0.2.0 stored a single project ID. A real one becomes a list entry and stays the
     * default, so an upgrade never changes where the tile sends tasks.
     */
    fun fromLegacy(storedId: String?): Project? {
        val id = storedId?.trim().orEmpty()
        return if (id.isEmpty() || id == TaskLink.INBOX_PROJECT_ID) null else Project(id, UPGRADED_NAME)
    }

    /**
     * Which project the add box starts on: the one a home-screen shortcut asked for, if it
     * is still in the list, otherwise the default, otherwise the Inbox.
     */
    fun initial(requestedId: String?, defaultId: String, projects: List<Project>): Project =
        projects.firstOrNull { it.id == requestedId }
            ?: projects.firstOrNull { it.id == defaultId }
            ?: INBOX

    private fun enc(value: String): String = URLEncoder.encode(value, Charsets.UTF_8)

    private fun dec(value: String): String? =
        try {
            URLDecoder.decode(value, Charsets.UTF_8)
        } catch (e: IllegalArgumentException) {
            null
        }
}

/**
 * Reads what the user put in the "Project ID" field. Super Productivity shows project IDs
 * nowhere in its interface; the easiest place to find one is the web app's address bar,
 * so the whole address can be pasted and the ID is taken from it.
 */
object ProjectAddress {
    sealed interface Result {
        data class Id(val id: String) : Result
        /** A tag's address. Super Productivity refuses a tag ID as a project. */
        data object Tag : Result
        data object Empty : Result
        data object NotRecognized : Result
    }

    // The web app uses hash routing: …/#/project/<ID>/tasks and …/#/tag/<ID>/tasks.
    private val PROJECT_IN_ADDRESS = Regex("""#/project/([^/?#\s]+)""")
    private val TAG_IN_ADDRESS = Regex("""#/tag/""")

    // Super Productivity's IDs are nanoid-style: letters, digits, '_' and '-'.
    private val BARE_ID = Regex("""[A-Za-z0-9_-]+""")

    fun parse(input: String): Result {
        val text = input.trim()
        if (text.isEmpty()) return Result.Empty
        if (TAG_IN_ADDRESS.containsMatchIn(text)) return Result.Tag
        PROJECT_IN_ADDRESS.find(text)?.let { match ->
            val id = try {
                URLDecoder.decode(match.groupValues[1], Charsets.UTF_8)
            } catch (e: IllegalArgumentException) {
                return Result.NotRecognized
            }
            return if (BARE_ID.matches(id)) Result.Id(id) else Result.NotRecognized
        }
        return if (BARE_ID.matches(text)) Result.Id(text) else Result.NotRecognized
    }
}
