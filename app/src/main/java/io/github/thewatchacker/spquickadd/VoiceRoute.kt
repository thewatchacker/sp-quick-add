package io.github.thewatchacker.spquickadd

import java.text.Normalizer

/**
 * "Send to a project by voice": a spoken task that starts with the word "project" and then
 * the name of a project in the list goes to that project, with both taken off the title.
 * Anything else is left exactly as heard, so a sentence that merely starts with a word
 * that is also a project's name can never be misfiled.
 *
 * Words are compared without case, accents or punctuation, since the recognizer adds
 * capitals and commas of its own ("Project: fin de semaine, croissants"). When names
 * overlap ("Home", "Home repair") the longest that fits wins.
 *
 * Plain Kotlin with no Android imports, so the unit tests run on any JVM.
 */
object VoiceRoute {
    const val TRIGGER = "project"

    data class Match(val project: Project, val rest: String)

    private val WORD = Regex("""[\p{L}\p{N}]+""")
    private val LEADING_SEPARATORS = Regex("""^[\s\p{P}]+""")

    fun match(heard: String, projects: List<Project>): Match? {
        val words = WORD.findAll(heard).toList()
        if (words.isEmpty() || fold(words[0].value) != TRIGGER) return null
        val spoken = words.drop(1)
        val candidates = projects
            .map { it to WORD.findAll(it.name).map { w -> fold(w.value) }.toList() }
            .filter { (_, nameWords) -> nameWords.isNotEmpty() && nameWords.size <= spoken.size }
            .sortedByDescending { (_, nameWords) -> nameWords.size } // stable: list order breaks ties
        for ((project, nameWords) in candidates) {
            if (nameWords.indices.all { fold(spoken[it].value) == nameWords[it] }) {
                val end = spoken[nameWords.size - 1].range.last + 1
                return Match(project, heard.substring(end).replace(LEADING_SEPARATORS, "").trimEnd())
            }
        }
        return null
    }

    /** Lower case without accents, so "Été" and "ete" are the same word. */
    private fun fold(word: String): String =
        Normalizer.normalize(word.lowercase(), Normalizer.Form.NFD).replace(Regex("""\p{M}+"""), "")
}
