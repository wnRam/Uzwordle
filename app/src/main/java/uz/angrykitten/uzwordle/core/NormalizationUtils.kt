package uz.angrykitten.uzwordle.core

/**
 * Simple apostrophe normalization for Uzbek Latin text.
 * Converts all apostrophe variants to standard ASCII apostrophe (').
 * This is the ONLY normalization the app performs.
 */
object NormalizationUtils {

    private val APOSTROPHE_VARIANTS = charArrayOf(
        '\u2018', // '
        '\u2019', // '
        '\u02BB', // ʻ (modifier letter turned comma)
        '\u02BC', // ʼ (modifier letter apostrophe)
        '\u0060', // ` (grave accent)
    )

    /**
     * Normalize a word: trim, lowercase, and convert all apostrophe variants
     * to standard ASCII apostrophe (').
     */
    fun normalize(input: String): String {
        val sb = StringBuilder(input.trim().lowercase())
        for (i in sb.indices) {
            if (sb[i] in APOSTROPHE_VARIANTS) {
                sb.setCharAt(i, '\'')
            }
        }
        return sb.toString()
    }
}
