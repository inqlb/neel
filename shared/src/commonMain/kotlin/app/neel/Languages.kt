package app.neel

/**
 * The UI languages Neel ships, by code, English first (FR-12, ADR-0009). A translation in
 * `composeResources/values-xx` shows only once the maintainer adds its code here: see TRANSLATING.md.
 */
val LANGUAGES = listOf("en", "hi")

/**
 * The language to show: [chosen] if it ships, else the first of the phone's [preferred] languages
 * ("hi-IN") that ships, else English. A translation that isn't turned on never shows.
 */
internal fun shownLanguage(chosen: String?, preferred: List<String>): String =
    (listOfNotNull(chosen) + preferred).map { it.substringBefore('-').substringBefore('_') }.firstOrNull { it in LANGUAGES }
        ?: LANGUAGES.first()

/**
 * The language with [code] named in [inLanguage], from the phone's locale data: ("hi", "en") is
 * "Hindi", ("hi", "hi") "हिन्दी".
 */
internal expect fun nameOf(code: String, inLanguage: String = code): String

/** The phone's own languages, most preferred first ("hi-IN"), whatever Neel has set for itself. */
internal expect fun phoneLanguages(): List<String>
