---
status: accepted
date: 2026-12-13
---

# Community translations, turned on by the maintainer

Anyone can translate Neel without touching code, and the maintainer ships a translation by adding its language code to one list. Translations live in Compose Multiplatform resources as now (`values-xx/strings.xml`); contributors edit them directly or through Hosted Weblate, which opens pull requests. The Settings picker lists exactly the languages in that list (`LANGUAGES` in `Languages.kt`), each named in its own script from the phone's locale data, so translators add no name for it. A translation can be merged while incomplete: missing strings show in English, and the language stays hidden until the maintainer turns it on. Right-to-left languages are left for later. This replaces "English and Hindi" in FR-12 and C-4 and extends the language row in [../stack.md](../stack.md).

Issue: #135

**Requirements**: FR-12 (UI languages), NFR-1 (privacy and security) (see [architecture.md](../architecture.md#requirements))

## Considered Options

- **Translations by contributors, turned on with a one-line maintainer change**: chosen. This is how most open-source apps work, Weblate users such as Element and Tusky among them. Translators need no Kotlin, git or build setup. The maintainer decides when a translation is ready to ship, which matters because Panic Wipe and Verify text must be exactly right in a safety app (NFR-1).
- **Any translation folder ships automatically**: rejected; a 10% translation would ship with Panic Wipe or verification wording half in English or wrong, and nobody would have reviewed it.
- **Each new language needs code changes, as now (the `Language` enum)**: rejected; every language needs a Kotlin change to the enum, its label and the platform lists, which shuts out translators who don't write code.
- **A localisation library (moko-resources, Lyricist)**: rejected; Compose Multiplatform resources already handle per-language strings, plurals and English fallback, and another library would add a dependency for nothing.
- **Crowdin or a self-hosted Tolgee instead of Hosted Weblate**: rejected for now. Weblate is open source, free for libre projects and reads Android `strings.xml` as is. Crowdin is closed source; Tolgee needs a server we would run. The strings files work with any of them, so this is easy to change.

## Consequences

- `Language` becomes a language code (`null` for System). Settings saved by earlier builds hold the enum names `System`, `English` and `Hindi`, and must still load.
- Count strings move to `<plurals>`, since many languages have more than two plural forms.
- Screens must take long text: text wraps instead of being cut off, with no fixed-width buttons. `design/BRIEF.md`'s "Hindi runs about 30% longer" becomes "allow at least 50% longer than English".
- `HindiStringsTest` becomes a test over every translation: each listed code has a folder, and each translation keeps English's placeholders and has no unknown keys. It no longer requires every string.
- Phones set to a language that isn't turned on show English, even if its translation is merged.
- The phone's own per-app language menus (Android's `localeConfig`, iOS's `CFBundleLocalizations`) are left for later: Neel switches language itself, through the same iOS setting (`AppleLanguages`) that iOS's menu writes, so the two would undo each other.
- The Language picker is a segmented control, which fits about three choices; it becomes a list when a third language is turned on.
- `TRANSLATING.md` explains how to add a language and marks the safety-critical strings, and sets the bar for turning a language on: those strings reviewed by a second native speaker, and most of the rest translated.
- Trade-off accepted: platform fonts only, as now; scripts missing on some low-end Android phones (for example Burmese) may show boxes until fonts are bundled for them.
- Right-to-left layout (mirrored icons and bubbles, layout direction following the chosen language) is not built; Arabic, Urdu, Persian and Hebrew wait for their own decision.
