# Translating Neel

Neel's screens can be in any language. You don't need to write code to translate them: you only edit text files. A translation can be partly done; any string not translated yet shows in English.

Right-to-left languages (Arabic, Urdu, Persian, Hebrew) can't be added yet, because the screens don't mirror. See [ADR-0009](docs/adr/0009-community-translations.md).

## Where the strings are

Each language has two files, named by its [language code](https://en.wikipedia.org/wiki/List_of_ISO_639_language_codes) (`ta` for Tamil, `bn` for Bengali):

- `shared/src/commonMain/composeResources/values-xx/strings.xml`: every screen.
- `androidApp/src/main/res/values-xx/strings.xml`: Android's notifications.

The English files are [`shared/…/values/strings.xml`](shared/src/commonMain/composeResources/values/strings.xml) and [`androidApp/…/values/strings.xml`](androidApp/src/main/res/values/strings.xml). Hindi ([`values-hi`](shared/src/commonMain/composeResources/values-hi/strings.xml)) is a finished example.

## How to translate

1. Copy the English `strings.xml` into a new `values-xx` folder, or open the existing one for your language.
2. Translate the text between the tags. Leave the `name="..."` part as it is.
3. Keep every placeholder, such as `%1$d` (a number) or `%1$s` (a name or other text). You can move it within the sentence.
4. Counts are `<plurals>`: give each `<item quantity="...">` your language uses (`one`, `few`, `many`, `other` and so on, as listed for your language in the [CLDR plural rules](https://www.unicode.org/cldr/charts/latest/supplemental/language_plural_rules.html)).
5. Leave `app_name` as "Neel".
6. Delete any string you haven't translated rather than leaving it in English. It will still show in English.
7. Translations are often longer than English. That's fine: text wraps onto more lines.

Open a pull request with your files. [`TranslationsTest`](shared/src/androidHostTest/kotlin/app/neel/TranslationsTest.kt) checks that every name exists in English and every placeholder is kept.

## Strings to get exactly right

People rely on these to stay safe. A mistake can make someone erase their phone by accident, trust a stranger, or think Nearby is private:

- **Panic Wipe**: names starting with `panic_` and `settings_panic_wipe`.
- **Verify**: names starting with `verify_` and `settings_verify`, plus `thread_verified`, `thread_unverified`, `thread_unverified_banner`, `thread_verify`, `group_not_all_verified` and `people_verified`.
- **Nearby is public**: `nearby_notice`.

## When a language is turned on

A merged translation stays hidden until the maintainer turns it on, by adding its code to `LANGUAGES` in [`Languages.kt`](shared/src/commonMain/kotlin/app/neel/Languages.kt). That happens when:

- a second native speaker has reviewed the strings above, and
- most of the other strings are translated.

The Language picker in Settings then lists it under its own name, and phones set to that language show it.

## Licence

Translations are part of Neel, so they're under its [Apache-2.0 licence](LICENSE), like code contributions (see [`CONTRIBUTING.md`](CONTRIBUTING.md)). By contributing a translation, you agree to that.
