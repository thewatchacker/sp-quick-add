package io.github.thewatchacker.spquickadd

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.Annotation
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.TextView
import android.widget.Toast

/** Shows [text], turning each `<annotation link="…">` in it into a link to that string's address. */
fun TextView.showLinks(text: Int, addresses: Map<String, Int>) {
    val linked = SpannableString(context.getText(text))
    for (mark in linked.getSpans(0, linked.length, Annotation::class.java)) {
        val address = addresses[mark.value] ?: continue
        val span = object : ClickableSpan() {
            override fun onClick(widget: View) = openInBrowser(widget.context, widget.context.getString(address))
        }
        linked.setSpan(span, linked.getSpanStart(mark), linked.getSpanEnd(mark), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    this.text = linked
    movementMethod = LinkMovementMethod.getInstance()
}

/**
 * Opens [address] in the default browser itself. A plain link can open in an installed copy
 * of the website instead, which has no address bar to copy a project's address from. The
 * selector has no host, so only a browser matches it.
 */
private fun openInBrowser(context: Context, address: String) {
    val link = Intent(Intent.ACTION_VIEW, Uri.parse(address))
    val browser = Intent(Intent.ACTION_VIEW, Uri.fromParts("https", "", null))
        .addCategory(Intent.CATEGORY_BROWSABLE)
    try {
        context.startActivity(Intent(link).apply { selector = browser })
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(link)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, address, Toast.LENGTH_LONG).show()
        }
    }
}
