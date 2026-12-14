package app.neel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import neel.shared.generated.resources.Res
import neel.shared.generated.resources.ic_check
import neel.shared.generated.resources.language_system
import neel.shared.generated.resources.language_system_body
import neel.shared.generated.resources.settings_language
import org.jetbrains.compose.resources.stringResource

/**
 * Settings → Language (#141): System, then one row per language Neel ships, so any number fit. Each
 * is named in its own script, with its name in the language shown now under it (हिन्दी, Hindi).
 */
@Composable
fun LanguageScreen(language: String?, onBack: () -> Unit, onLanguage: (String?) -> Unit) {
    val phone = phoneLanguages()
    val shown = shownLanguage(language, phone)
    val chosen = language?.takeIf { it in LANGUAGES }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BackBar(stringResource(Res.string.settings_language), onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = if (isIos) 14.dp else 8.dp, bottom = 24.dp)) {
            LanguageRow(
                stringResource(Res.string.language_system),
                stringResource(Res.string.language_system_body, nameOf(shownLanguage(null, phone), shown)),
                chosen == null,
            ) { onLanguage(null) }
            Spacer(Modifier.height(if (isIos) 24.dp else 16.dp))
            LANGUAGES.forEachIndexed { i, code ->
                val own = nameOf(code)
                LanguageRow(own, nameOf(code, shown).takeIf { it != own }, chosen == code, first = i == 0, last = i == LANGUAGES.lastIndex) { onLanguage(code) }
            }
        }
    }
}

/** iOS: a checkmark at the end of the chosen row; Android: a radio button leading every row. */
@Composable
private fun LanguageRow(name: String, subtitle: String?, selected: Boolean, first: Boolean = true, last: Boolean = true, onClick: () -> Unit) {
    ListRow(
        name,
        subtitle = subtitle,
        first = first,
        last = last,
        onClick = onClick,
        lead = if (isIos) null else ({ RadioButton(selected, onClick = null) }),
    ) {
        if (isIos && selected) NeelIcon(Res.drawable.ic_check, MaterialTheme.colorScheme.primary, 20.dp)
    }
}
