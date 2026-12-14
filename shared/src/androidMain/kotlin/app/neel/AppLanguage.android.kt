package app.neel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** The phone's own locale, as it was before the app changed it. */
private var phone: Locale? = null

/** Sets the locale on the configuration, which Compose resources reads its language from. */
@Composable
internal actual fun appLanguage(code: String?): ProvidedValue<*> {
    val configuration = LocalConfiguration.current
    val default = phone ?: Locale.getDefault().also { phone = it }
    val shown = shownLanguage(code, listOf(default.toLanguageTag()))
    val locale = if (shown == default.language) default else Locale.forLanguageTag(shown)
    Locale.setDefault(locale)
    configuration.setLocale(locale)
    val resources = LocalContext.current.resources
    @Suppress("DEPRECATION") // still the way to change an Activity's resources without recreating it
    resources.updateConfiguration(configuration, resources.displayMetrics)
    return LocalConfiguration provides configuration
}

internal actual fun nameOf(code: String, inLanguage: String): String {
    val locale = Locale.forLanguageTag(inLanguage)
    return Locale.forLanguageTag(code).getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
}

internal actual fun phoneLanguages(): List<String> = listOf((phone ?: Locale.getDefault()).toLanguageTag())
