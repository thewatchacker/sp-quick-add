package io.github.thewatchacker.spquickadd

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast

/**
 * The add-task box: a dialog over a transparent activity. With "start with voice" on, or
 * when opened by the "Speak a task" shortcut or the widget (CaptureStart), the
 * speech recognizer opens straight away and what it hears lands in the box, so it can be
 * corrected before it is sent, unless "add as soon as I stop speaking" is on, which sends
 * it unchecked. With projects besides the Inbox, a dropdown picks where this one task
 * goes; it starts on the project a home-screen shortcut asked for, or else the default.
 * Sending hands the link to Super Productivity and closes.
 */
class CaptureActivity : Activity() {

    private lateinit var input: EditText
    private lateinit var dialog: AlertDialog
    private lateinit var projects: List<Project>
    private lateinit var project: Project

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val canListen = Device.canRecognizeSpeech(this)
        val settings = Settings(this)
        projects = settings.projects
        val requested = savedInstanceState?.getString(STATE_PROJECT)
            ?: intent.getStringExtra(ProjectShortcuts.EXTRA_PROJECT)
        project = Projects.initial(requested, settings.defaultProjectId, projects)

        val view = layoutInflater.inflate(R.layout.capture, null)
        input = view.findViewById(R.id.task_input)
        input.setOnEditorActionListener { _, actionId, event ->
            val enterPressed = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_DONE || enterPressed) {
                send()
                true
            } else {
                false
            }
        }

        val builder = AlertDialog.Builder(this)
            .setTitle(title(project))
            .setView(view)
            .setPositiveButton(R.string.capture_add, null)
            .setNegativeButton(android.R.string.cancel, null)
            .setOnDismissListener { finish() }
        if (canListen) builder.setNeutralButton(R.string.capture_speak, null)

        dialog = builder.create()
        setUpPicker(view.findViewById(R.id.project_picker))
        // A stray tap outside should not throw away a dictated task; Cancel and Back still close.
        dialog.setCanceledOnTouchOutside(false)
        dialog.setOnShowListener {
            // Set here rather than in the builder so these buttons do not close the dialog.
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { send() }
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener { listen() }
        }
        dialog.show()
        input.requestFocus()

        val start = intent.getStringExtra(CaptureStart.EXTRA)
        if (savedInstanceState == null && CaptureStart.shouldListen(start, settings.startWithVoice, canListen)) listen()
    }

    // Kept across a rotation, so a changed choice is not reset to the default.
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_PROJECT, project.id)
    }

    private fun title(project: Project): String = getString(R.string.capture_title_project, project.name)

    private fun setUpPicker(picker: Spinner) {
        if (projects.size < 2) return // only the Inbox: the box stays as it always was
        picker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, projects.map { it.name })
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        picker.setSelection(projects.indexOf(project))
        picker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                project = projects[position]
                dialog.setTitle(title(project))
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        picker.visibility = View.VISIBLE
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.speech_prompt))
        try {
            startActivityForResult(intent, REQUEST_SPEECH)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.speech_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    // The framework result API, since the app uses no AndroidX.
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_SPEECH || resultCode != RESULT_OK) return
        val heard = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
        if (heard.isNullOrEmpty()) return
        // Speaking again adds to what is already there rather than replacing it.
        val current = input.text.toString().trimEnd()
        val text = if (current.isEmpty()) heard.replaceFirstChar { it.titlecase() } else "$current $heard"
        input.setText(text)
        input.setSelection(text.length)
        // An empty or cancelled recognition returned above, so this never sends nothing.
        if (Settings(this).addAfterVoice) send()
    }

    private fun send() {
        val link = TaskLink.build(input.text.toString(), project.id)
        if (link == null) {
            input.error = getString(R.string.capture_empty)
            return
        }
        try {
            // Addressed to Super Productivity by package, so the task text reaches no other app.
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage(TaskLink.SP_PACKAGE))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.sp_missing, Toast.LENGTH_LONG).show()
            return
        }
        dialog.dismiss() // finishes the activity
    }

    private companion object {
        const val REQUEST_SPEECH = 1
        const val STATE_PROJECT = "project"
    }
}
