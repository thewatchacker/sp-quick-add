package io.github.thewatchacker.spquickadd

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

/** The launcher screen, also opened by long-pressing the tile. */
class SettingsActivity : Activity() {

    private lateinit var settings: Settings
    private lateinit var projectInput: EditText
    private lateinit var projectChoice: RadioGroup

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

        projectInput = findViewById(R.id.project_input)
        projectChoice = findViewById(R.id.project_choice)
        if (!settings.isInbox) projectInput.setText(settings.projectId)
        projectChoice.setOnCheckedChangeListener { _, checkedId ->
            projectInput.visibility = if (checkedId == R.id.project_other) View.VISIBLE else View.GONE
        }
        projectChoice.check(if (settings.isInbox) R.id.project_inbox else R.id.project_other)

        findViewById<Button>(R.id.add_tile).setOnClickListener { requestTile() }
        findViewById<Button>(R.id.try_it).setOnClickListener {
            saveProject()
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
    }

    override fun onPause() {
        super.onPause()
        saveProject()
    }

    // "Another project" with no ID typed falls back to the Inbox (see Settings.projectId).
    private fun saveProject() {
        settings.projectId = if (projectChoice.checkedRadioButtonId == R.id.project_other) {
            projectInput.text.toString()
        } else {
            TaskLink.INBOX_PROJECT_ID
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
