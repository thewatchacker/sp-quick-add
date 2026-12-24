package io.github.thewatchacker.spquickadd

import android.content.Context

/**
 * The words for CaptureStart.CHOICES, in the same order, used when pinning a project and
 * when setting up a widget.
 */
fun startChoiceLabels(context: Context): Array<String> {
    return arrayOf(
        context.getString(R.string.start_choice_setting),
        context.getString(R.string.start_choice_voice),
        context.getString(R.string.start_choice_type),
    )
}
