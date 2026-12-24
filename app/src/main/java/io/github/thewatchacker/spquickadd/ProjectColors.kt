package io.github.thewatchacker.spquickadd

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Icon

/** The Android side of [ProjectColor]: its shade, its name, and an icon drawn on it. */
val ProjectColor.shade: Int
    get() = when (this) {
        ProjectColor.APP -> R.color.ic_launcher_background
        ProjectColor.OLIVE -> R.color.project_olive
        ProjectColor.PLUM -> R.color.project_plum
        ProjectColor.BURGUNDY -> R.color.project_burgundy
        ProjectColor.TEAL -> R.color.project_teal
        ProjectColor.ROSE -> R.color.project_rose
        ProjectColor.BROWN -> R.color.project_brown
        ProjectColor.CHARCOAL -> R.color.project_charcoal
    }

val ProjectColor.label: Int
    get() = when (this) {
        ProjectColor.APP -> R.string.color_app
        ProjectColor.OLIVE -> R.string.color_olive
        ProjectColor.PLUM -> R.string.color_plum
        ProjectColor.BURGUNDY -> R.string.color_burgundy
        ProjectColor.TEAL -> R.string.color_teal
        ProjectColor.ROSE -> R.string.color_rose
        ProjectColor.BROWN -> R.string.color_brown
        ProjectColor.CHARCOAL -> R.string.color_charcoal
    }

/** A home-screen icon: [glyph], drawn on the 108dp adaptive canvas, on this color. */
fun ProjectColor.icon(context: Context, glyph: Int): Icon {
    val size = (108 * context.resources.displayMetrics.density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(context.getColor(shade))
    context.getDrawable(glyph)?.apply {
        setBounds(0, 0, size, size)
        draw(canvas)
    }
    return Icon.createWithAdaptiveBitmap(bitmap)
}
