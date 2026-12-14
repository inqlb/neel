package app.neel

import kotlin.test.Test
import kotlin.test.assertEquals

/** Which language the UI shows (FR-12, ADR-0009). */
class LanguagesTest {
    @Test
    fun aChosenLanguageWinsOverThePhones() = assertEquals("hi", shownLanguage("hi", listOf("en-GB")))

    @Test
    fun systemFollowsThePhone() = assertEquals("hi", shownLanguage(null, listOf("hi-IN", "en-IN")))

    @Test
    fun aPhoneLanguageNeelDoesNotShipFallsToTheNextThenEnglish() {
        assertEquals("hi", shownLanguage(null, listOf("ta-IN", "hi-IN")))
        assertEquals("en", shownLanguage(null, listOf("ta-IN")))
        assertEquals("en", shownLanguage(null, emptyList()))
    }

    @Test
    fun aChosenLanguageNoLongerShippedFallsToThePhones() = assertEquals("hi", shownLanguage("ta", listOf("hi_IN")))

    @Test
    fun aLanguageIsNamedInTheLanguageAsked() {
        assertEquals("Hindi", nameOf("hi", "en"))
        assertEquals("हिन्दी", nameOf("hi", "hi"))
        assertEquals("English", nameOf("en", "en"))
    }
}
