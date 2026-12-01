package app.novelassistant.util

/**
 * Counts words in Markdown prose the way writers expect:
 * Markdown syntax (#, *, _, >, scene-break lines) is ignored,
 * hyphenated and apostrophe words ("well-known", "don't") count once,
 * numbers count as words.
 */
object WordCounter {
    private val sceneBreak = Regex("""^\s*([*\-_#~]\s*){3,}\s*$""", RegexOption.MULTILINE)
    private val linkTarget = Regex("""\]\([^)]*\)""")
    private val word = Regex("""[\p{L}\p{N}]+(?:['’\-][\p{L}\p{N}]+)*""")

    fun count(markdown: String): Int {
        if (markdown.isBlank()) return 0
        val text = markdown
            .replace(sceneBreak, " ")
            .replace(linkTarget, "]")
        return word.findAll(text).count()
    }
}
