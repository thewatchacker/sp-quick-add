package io.github.thewatchacker.spquickadd

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager

/**
 * Project icons pinned to the home screen. Each opens the add box with its project already
 * chosen, and starts the way its owner chose when pinning it: following "Start with voice",
 * always listening or always typing (CaptureStart). A project can have one icon of each
 * kind. The icon shows what it does (a plus, a microphone or a pencil); launchers add the
 * app's logo in its corner. It is drawn on the project's color and labelled with the project's name alone, so a large font
 * still shows where it goes. Each icon has its own ID (ProjectShortcutId), so
 * taking one off the home screen leaves the others; renaming a project relabels all its
 * icons and removing one greys them all out instead of leaving icons that would send tasks
 * to a project the user has dropped.
 */
object ProjectShortcuts {
    /** Intent extra naming the project the add box should start on. */
    const val EXTRA_PROJECT = "io.github.thewatchacker.spquickadd.PROJECT"

    /** False when the launcher cannot pin shortcuts; the request then does nothing. */
    fun canPin(context: Context): Boolean = manager(context).isRequestPinShortcutSupported

    /** Asks the launcher to place an icon; the launcher shows its own confirmation. */
    fun requestPin(context: Context, project: Project, choice: String): Boolean {
        val id = ProjectShortcutId.of(project.id, choice, System.currentTimeMillis().toString(36))
        return manager(context).requestPinShortcut(info(context, id, project, choice), null)
    }

    /** Redraws any pinned icons for [project], after a rename, a new color or an app update. */
    fun update(context: Context, project: Project) {
        val mine = pinnedFor(context, project.id)
        if (mine.isNotEmpty()) manager(context).updateShortcuts(mine.map { info(context, it.first, project, it.second) })
    }

    /** Greys out any pinned icons for a project that left the list (or changed its ID). */
    fun disable(context: Context, projectId: String) {
        val ids = pinnedFor(context, projectId).map { it.first }
        if (ids.isNotEmpty()) manager(context).disableShortcuts(ids, context.getString(R.string.shortcut_project_removed))
    }

    /** Re-enables icons for a project that is back in the list under the same ID. */
    fun enable(context: Context, projectId: String) {
        val ids = manager(context).pinnedShortcuts
            .filter { !it.isEnabled && ProjectShortcutId.parse(it.id)?.first == projectId }
            .map { it.id }
        if (ids.isNotEmpty()) manager(context).enableShortcuts(ids)
    }

    /** Each pinned icon for a project: its ID and how it starts. */
    private fun pinnedFor(context: Context, projectId: String): List<Pair<String, String>> =
        manager(context).pinnedShortcuts.mapNotNull { shortcut ->
            ProjectShortcutId.parse(shortcut.id)?.takeIf { it.first == projectId }?.let { shortcut.id to it.second }
        }

    private fun info(context: Context, id: String, project: Project, choice: String): ShortcutInfo {
        val intent = Intent(context, CaptureActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .putExtra(EXTRA_PROJECT, project.id)
        CaptureStart.extraFor(choice)?.let { intent.putExtra(CaptureStart.EXTRA, it) }
        val (longLabel, glyph) = when (choice) {
            CaptureStart.VOICE -> R.string.shortcut_project_voice to R.drawable.ic_glyph_speak
            CaptureStart.TYPE -> R.string.shortcut_project_type to R.drawable.ic_glyph_type
            else -> R.string.shortcut_project to R.drawable.ic_glyph_add
        }
        return ShortcutInfo.Builder(context, id)
            .setShortLabel(project.name)
            .setLongLabel(context.getString(longLabel, project.name))
            .setIcon(project.color.icon(context, glyph))
            .setIntent(intent)
            .build()
    }

    private fun manager(context: Context): ShortcutManager =
        context.getSystemService(ShortcutManager::class.java)
}
