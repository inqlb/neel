package app.neel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.localizedStringForLanguageCode
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

private const val APPLE_LANGUAGES = "AppleLanguages"

private val Chosen = staticCompositionLocalOf<String?> { null }

/**
 * Sets AppleLanguages for this app, which Compose resources reads its language from. System removes
 * it again, so the phone's languages apply and no preference stays behind, unless the phone's
 * language isn't one Neel ships: then it is set to the one shown.
 */
@Composable
internal actual fun appLanguage(code: String?): ProvidedValue<*> {
    val defaults = NSUserDefaults.standardUserDefaults
    defaults.removeObjectForKey(APPLE_LANGUAGES)
    phone = NSLocale.preferredLanguages.map { it as String }
    val shown = shownLanguage(code, phone)
    if (code != null || phone.firstOrNull()?.substringBefore('-') != shown) defaults.setObject(listOf(shown), APPLE_LANGUAGES)
    return Chosen provides shown
}

internal actual fun nameOf(code: String, inLanguage: String): String {
    val name = NSLocale(localeIdentifier = inLanguage).localizedStringForLanguageCode(code) ?: code
    return name.replaceFirstChar { it.uppercase() }
}

internal actual fun phoneLanguages(): List<String> = phone

/** The phone's languages as last read, before AppleLanguages was set again. */
private var phone: List<String> = NSLocale.preferredLanguages.map { it as String }
