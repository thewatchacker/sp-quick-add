package io.github.thewatchacker.spquickadd

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast

/**
 * The add-task box: a dialog over a transparent activity. With "start with voice" on, or
 * when opened by the "Speak a task" shortcut or the widget (CaptureStart), the
 * speech recognizer opens straight away and what it hears lands in the box, so it can be
 * corrected before it is sent, unless "add as soon as I stop speaking" is on, which sends
 * it unchecked. Sending hands the link to Super Productivity and closes.
 */
class CaptureActivity : Activity() {

    private lateinit var input: EditText
    private lateinit var dialog: AlertDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val canListen = Device.canRecognizeSpeech(this)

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
            // Only the Inbox has a name the app knows; another project is just an ID.
            .setTitle(if (Settings(this).isInbox) R.string.capture_title_inbox else R.string.capture_title)
            .setView(view)
            .setPositiveButton(R.string.capture_add, null)
            .setNegativeButton(android.R.string.cancel, null)
            .setOnDismissListener { finish() }
        if (canListen) builder.setNeutralButton(R.string.capture_speak, null)

        dialog = builder.create()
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
        if (savedInstanceState == null && CaptureStart.shouldListen(start, Settings(this).startWithVoice, canListen)) listen()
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
        val link = TaskLink.build(input.text.toString(), Settings(this).projectId)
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
    }
}
