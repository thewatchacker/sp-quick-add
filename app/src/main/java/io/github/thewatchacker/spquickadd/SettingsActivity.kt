package io.github.thewatchacker.spquickadd

import android.app.Activity
import android.app.AlertDialog
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.drawable.Icon
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

/** The launcher screen, also opened by long-pressing the tile. */
class SettingsActivity : Activity() {

    private lateinit var settings: Settings
    private lateinit var projectList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings)
        settings = Settings(this)
        padForSystemBars(findViewById(R.id.root))

        findViewById<Switch>(R.id.voice_switch).apply {
            isChecked = settings.startWithVoice
            setOnCheckedChangeListener { _, checked -> settings.startWithVoice = checked }
        }

        findViewById<Switch>(R.id.auto_add_switch).apply {
            isChecked = settings.addAfterVoice
            setOnCheckedChangeListener { _, checked -> settings.addAfterVoice = checked }
        }

        findViewById<Switch>(R.id.voice_route_switch).apply {
            isChecked = settings.voiceToProject
            setOnCheckedChangeListener { _, checked -> settings.voiceToProject = checked }
        }

        // An app update can change how pinned icons look; launchers keep the old picture.
        settings.projects.forEach { ProjectShortcuts.update(this, it) }

        projectList = findViewById(R.id.project_list)
        showProjects()
        findViewById<Button>(R.id.add_project).setOnClickListener { editProject(null) }

        // So a tester can say which build they have: 0.3.0, or 0.3.0-debug.N for a preview.
        findViewById<TextView>(R.id.about_version).text =
            getString(R.string.about_version, packageManager.getPackageInfo(packageName, 0).versionName)

        findViewById<Button>(R.id.add_tile).setOnClickListener { requestTile() }
        findViewById<Button>(R.id.try_it).setOnClickListener {
            startActivity(Intent(this, CaptureActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-checked on every visit: Super Productivity may have been installed in between.
        // Nothing is said when all is well; a problem shows with its fix.
        findViewById<TextView>(R.id.status_sp).visibility =
            if (Device.hasSuperProductivity(this)) View.GONE else View.VISIBLE
        val canListen = Device.canRecognizeSpeech(this)
        findViewById<TextView>(R.id.status_voice).visibility = if (canListen) View.GONE else View.VISIBLE
        findViewById<Switch>(R.id.voice_switch).isEnabled = canListen
        findViewById<Switch>(R.id.auto_add_switch).isEnabled = canListen
        findViewById<Switch>(R.id.voice_route_switch).isEnabled = canListen
    }

    /** One row per project: default marker and name, then Edit (not for the Inbox) and Pin. */
    private fun showProjects() {
        projectList.removeAllViews()
        val defaultId = settings.defaultProjectId
        for (project in settings.projects) {
            val row = layoutInflater.inflate(R.layout.project_row, projectList, false)
            row.findViewById<RadioButton>(R.id.project_default).apply {
                isChecked = project.id == defaultId
                text = if (isChecked) getString(R.string.project_default, project.name) else project.name
                setOnClickListener {
                    settings.defaultProjectId = project.id
                    showProjects()
                }
            }
            row.findViewById<Button>(R.id.project_edit).apply {
                visibility = if (project.isInbox) View.GONE else View.VISIBLE
                contentDescription = getString(R.string.project_edit_for, project.name)
                setOnClickListener { editProject(project) }
            }
            row.findViewById<Button>(R.id.project_pin).apply {
                contentDescription = getString(R.string.project_pin_for, project.name)
                setOnClickListener { pin(project) }
            }
            projectList.addView(row)
        }
    }

    /** Adds a project ([existing] null) or edits one; Remove is offered only when editing. */
    private fun editProject(existing: Project?) {
        val view = layoutInflater.inflate(R.layout.project_edit, null)
        val nameInput = view.findViewById<EditText>(R.id.project_name)
        val idInput = view.findViewById<EditText>(R.id.project_id)
        val help = view.findViewById<TextView>(R.id.project_id_help)
        if (existing == null) {
            help.showLinks(
                R.string.project_id_help,
                mapOf("app" to R.string.project_site_url, "help" to R.string.project_help_url),
            )
        } else {
            nameInput.setText(existing.name)
            idInput.setText(existing.id)
            help.visibility = View.GONE // the ID is already there
        }
        var color = existing?.color ?: ProjectColor.APP
        showColors(view.findViewById(R.id.project_colors), color) { color = it }
        val builder = AlertDialog.Builder(this)
            .setTitle(if (existing == null) R.string.add_project else R.string.edit_project)
            .setView(view)
            .setPositiveButton(R.string.project_save, null)
            .setNegativeButton(android.R.string.cancel, null)
        if (existing != null) builder.setNeutralButton(R.string.project_remove) { _, _ -> removeProject(existing) }
        val dialog = builder.create()
        dialog.setOnShowListener {
            // Set here so a refused ID keeps the dialog open with the reason shown.
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val id = when (val result = ProjectAddress.parse(idInput.text.toString())) {
                    is ProjectAddress.Result.Id -> result.id
                    ProjectAddress.Result.Tag -> return@setOnClickListener idInput.refuse(R.string.project_id_is_tag)
                    ProjectAddress.Result.Empty -> return@setOnClickListener idInput.refuse(R.string.project_id_empty)
                    ProjectAddress.Result.NotRecognized ->
                        return@setOnClickListener idInput.refuse(R.string.project_id_not_recognized)
                }
                val others = settings.projects.filter { it.id != existing?.id }
                if (others.any { it.id == id }) return@setOnClickListener idInput.refuse(R.string.project_id_taken)
                saveProject(existing, Project(id, nameInput.text.toString().trim().ifEmpty { id }, color))
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    /** One round swatch per color, the chosen one ticked. */
    private fun showColors(grid: GridLayout, chosen: ProjectColor, onChoose: (ProjectColor) -> Unit) {
        val density = resources.displayMetrics.density
        val swatches = ProjectColor.entries.map { color ->
            ImageView(this).apply {
                setBackgroundResource(R.drawable.color_swatch)
                backgroundTintList = ColorStateList.valueOf(getColor(color.shade))
                scaleType = ImageView.ScaleType.CENTER
                contentDescription = getString(color.label)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = (48 * density).toInt()
                    height = width
                    val gap = (4 * density).toInt()
                    setMargins(gap, gap, gap, gap)
                }
            }
        }
        fun mark(chosenColor: ProjectColor) = swatches.forEachIndexed { i, swatch ->
            swatch.isSelected = ProjectColor.entries[i] == chosenColor
            swatch.setImageResource(if (swatch.isSelected) R.drawable.ic_check else 0)
        }
        swatches.forEachIndexed { i, swatch ->
            swatch.setOnClickListener {
                mark(ProjectColor.entries[i])
                onChoose(ProjectColor.entries[i])
            }
            grid.addView(swatch)
        }
        mark(chosen)
    }

    private fun EditText.refuse(message: Int) {
        error = getString(message)
        requestFocus()
    }

    private fun saveProject(old: Project?, new: Project) {
        // Read before the list changes: once the old ID is gone the default reads as the Inbox.
        val wasDefault = old != null && settings.defaultProjectId == old.id
        val list = settings.projects.toMutableList()
        val index = if (old == null) -1 else list.indexOfFirst { it.id == old.id }
        if (index >= 0) list[index] = new else list.add(new)
        settings.projects = list
        if (old != null && old.id != new.id) {
            ProjectShortcuts.disable(this, old.id) // icons for the old ID would now go nowhere
            if (wasDefault) settings.defaultProjectId = new.id
            settings.moveWidgets(old.id, new.id) // widgets follow the project to its new ID
        }
        ProjectShortcuts.enable(this, new.id) // back under an ID it had before
        ProjectShortcuts.update(this, new)
        QuickAddWidget.refreshAll(this) // widgets show a new name or color
        showProjects()
    }

    private fun removeProject(project: Project) {
        if (settings.defaultProjectId == project.id) settings.defaultProjectId = TaskLink.INBOX_PROJECT_ID
        settings.projects = settings.projects.filter { it.id != project.id }
        ProjectShortcuts.disable(this, project.id)
        QuickAddWidget.refreshAll(this) // its widgets fall back to the default project
        showProjects()
    }

    /** Asks how the icon should start (unless there is no recognizer, so no choice), then pins it. */
    private fun pin(project: Project) {
        if (!ProjectShortcuts.canPin(this)) {
            Toast.makeText(this, R.string.pin_unsupported, Toast.LENGTH_LONG).show()
            return
        }
        if (!Device.canRecognizeSpeech(this)) return requestPin(project, CaptureStart.SETTING)
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.pin_start_title, project.name))
            .setItems(startChoiceLabels(this)) { _, which -> requestPin(project, CaptureStart.CHOICES[which]) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun requestPin(project: Project, choice: String) {
        if (!ProjectShortcuts.requestPin(this, project, choice)) {
            Toast.makeText(this, R.string.pin_unsupported, Toast.LENGTH_LONG).show()
        }
    }

    private fun requestTile() {
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, QuickAddTileService::class.java),
            getString(R.string.tile_label),
            Icon.createWithResource(this, R.drawable.ic_tile),
            mainExecutor,
        ) { result ->
            val message = when (result) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> R.string.tile_added
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> R.string.tile_already_added
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> null // the user said no
                else -> R.string.tile_add_failed
            }
            if (message != null) Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    // Android 15+ draws apps edge to edge, so keep content clear of the bars and keyboard.
    private fun padForSystemBars(root: View) {
        val base = root.paddingTop
        root.setOnApplyWindowInsetsListener { view, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            view.setPadding(base + bars.left, base + bars.top, base + bars.right, base + bars.bottom)
            insets
        }
    }
}
