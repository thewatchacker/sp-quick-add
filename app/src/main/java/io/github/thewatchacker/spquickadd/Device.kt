package io.github.thewatchacker.spquickadd

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent

/** What this phone can do. Both answers rely on the <queries> block in the manifest. */
object Device {
    fun hasSuperProductivity(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(TaskLink.SP_PACKAGE, PackageManager.PackageInfoFlags.of(0))
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    /** False on phones with no recognizer installed (common on de-Googled ROMs). */
    fun canRecognizeSpeech(context: Context): Boolean =
        context.packageManager.queryIntentActivities(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH),
            PackageManager.ResolveInfoFlags.of(0),
        ).isNotEmpty()
}
