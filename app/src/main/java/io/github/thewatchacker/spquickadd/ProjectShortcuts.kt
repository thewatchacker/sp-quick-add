package io.github.thewatchacker.spquickadd

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon

/**
 * "Add to <project>" icons pinned to the home screen. Each opens the add box with its
 * project already chosen. A shortcut's ID is built from the project ID, so renaming a
 * project relabels its icons and removing one greys them out instead of leaving icons that
 * would send tasks to a project the user has dropped.
 */
object ProjectShortcuts {
    /** Intent extra naming the project the add box should start on. */
    const val EXTRA_PROJECT = "io.github.thewatchacker.spquickadd.PROJECT"

    private const val PREFIX = "project:"

    /** False when the launcher cannot pin shortcuts; the request then does nothing. */
    fun canPin(context: Context): Boolean = manager(context).isRequestPinShortcutSupported

    /** Asks the launcher to place an icon; the launcher shows its own confirmation. */
    fun requestPin(context: Context, project: Project): Boolean =
        manager(context).requestPinShortcut(info(context, project), null)

    /** Relabels any pinned icons for [project] after a rename. */
    fun update(context: Context, project: Project) {
        val id = PREFIX + project.id
        if (manager(context).pinnedShortcuts.any { it.id == id }) {
            manager(context).updateShortcuts(listOf(info(context, project)))
        }
    }

    /** Greys out any pinned icons for a project that left the list (or changed its ID). */
    fun disable(context: Context, projectId: String) {
        val id = PREFIX + projectId
        if (manager(context).pinnedShortcuts.any { it.id == id }) {
            manager(context).disableShortcuts(listOf(id), context.getString(R.string.shortcut_project_removed))
        }
    }

    /** Re-enables icons for a project that is back in the list under the same ID. */
    fun enable(context: Context, projectId: String) {
        val id = PREFIX + projectId
        if (manager(context).pinnedShortcuts.any { it.id == id && !it.isEnabled }) {
            manager(context).enableShortcuts(listOf(id))
        }
    }

    private fun info(context: Context, project: Project): ShortcutInfo {
        val intent = Intent(context, CaptureActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .putExtra(EXTRA_PROJECT, project.id)
        val label = context.getString(R.string.shortcut_project, project.name)
        return ShortcutInfo.Builder(context, PREFIX + project.id)
            .setShortLabel(label)
            .setLongLabel(label)
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_project))
            .setIntent(intent)
            .build()
    }

    private fun manager(context: Context): ShortcutManager =
        context.getSystemService(ShortcutManager::class.java)
}
