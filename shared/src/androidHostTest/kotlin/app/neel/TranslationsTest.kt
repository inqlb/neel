package app.neel

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Every translation fits the English strings (FR-12, ADR-0009): no names English doesn't have, and
 * the same arguments, so no screen breaks. A translation may be incomplete: missing strings show in
 * English. Clipping and rendering are checked by hand on phones.
 */
class TranslationsTest {
    private val shared = File("src/commonMain/composeResources")
    private val android = File("../androidApp/src/main/res")

    /** Each string's text, and each plural's items as "name/quantity", in [file]. */
    private fun strings(file: File): Map<String, String> {
        val text = file.readText()
        val plain = Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(text).associate { it.groupValues[1] to it.groupValues[2] }
        val plurals = Regex("""<plurals name="([^"]+)">(.*?)</plurals>""", RegexOption.DOT_MATCHES_ALL).findAll(text).flatMap { plural ->
            Regex("""<item quantity="([^"]+)">(.*?)</item>""", RegexOption.DOT_MATCHES_ALL).findAll(plural.groupValues[2])
                .map { "${plural.groupValues[1]}/${it.groupValues[1]}" to it.groupValues[2] }
        }
        return plain + plurals
    }

    private fun arguments(text: String) = Regex("""%\d\$[ds]""").findAll(text).map { it.value }.toSortedSet()

    /** The translations under [res], each values-xx folder's strings.xml. */
    private fun translations(res: File) =
        res.listFiles { dir -> dir.name.startsWith("values-") }.orEmpty().map { File(it, "strings.xml") }.filter { it.exists() }

    private fun checkAgainstEnglish(res: File) {
        val english = strings(File(res, "values/strings.xml"))
        val englishNames = english.keys.map { it.substringBefore('/') }.toSet()
        for (file in translations(res)) {
            for ((name, text) in strings(file)) {
                val base = name.substringBefore('/')
                assertTrue(base in englishNames, "$file has $base, which English doesn't")
                // A plural item may leave out the count ("one" in some languages), never add one.
                val englishText = english[name] ?: english.getValue("$base/other")
                if ('/' in name) {
                    assertTrue(arguments(englishText).containsAll(arguments(text)), "arguments of $name in $file")
                } else {
                    assertEquals(arguments(englishText), arguments(text), "arguments of $name in $file")
                }
            }
        }
    }

    @Test
    fun everySharedTranslationFitsEnglish() = checkAgainstEnglish(shared)

    @Test
    fun everyAndroidTranslationFitsEnglish() = checkAgainstEnglish(android)

    @Test
    fun everyLanguageTurnedOnHasATranslation() {
        assertEquals("en", LANGUAGES.first())
        for (code in LANGUAGES.drop(1)) {
            val file = File(shared, "values-$code/strings.xml")
            assertTrue(file.exists(), "$code is turned on but $file is missing")
        }
    }
}
