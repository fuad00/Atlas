# Translate Atlas

Atlas ships with English and Russian. Android selects the best available translation for the device, with English as the fallback. The in-app picker and Android 13+ language settings share one [locale registry](../app/src/main/res/xml/locales_config.xml).

## Files to translate

| Content | English source | Russian example |
| --- | --- | --- |
| Navigation, search, dates and value formats | [strings.xml](../app/src/main/res/values/strings.xml) | [strings.xml](../app/src/main/res/values-ru/strings.xml) |
| Setting titles, descriptions and categories | [catalog.xml](../app/src/main/res/values/catalog.xml) | [catalog.xml](../app/src/main/res/values-ru/catalog.xml) |
| Permissions, snapshots, ADB and root prompts | [access.xml](../app/src/main/res/values/access.xml) | [access.xml](../app/src/main/res/values-ru/access.xml) |

## Add a locale

1. Copy the three files from `app/src/main/res/values/` into a new Android resources directory. For example, French uses `values-fr/`, Brazilian Portuguese uses `values-pt-rBR/`, and Traditional Chinese uses `values-b+zh+Hant/`.
2. In the new `strings.xml`, set `language_tag` to the canonical BCP 47 tag. The examples above use `fr`, `pt-BR` and `zh-Hant`. Atlas uses the tag to display the active language and format dates.
3. Translate the text inside each string. Keep every resource name and formatting argument. For example, the French value for `show_count` could be `Afficher · %1$d`.
4. Add one entry inside `locale-config` in [locales_config.xml](../app/src/main/res/xml/locales_config.xml). For French, add `<locale android:name="fr" />`. Atlas obtains each language name from Android in that language. No Kotlin or Gradle edits are required.

## Translation rules

- Keep Android identifiers such as `WRITE_SECURE_SETTINGS`, `Secure` and `getprop` recognizable. The app displays raw keys alongside translated labels.
- Use a short title in `label_*`. Put explanations in the matching `detail_*` entry when it exists. The two pieces can be translated independently.
- Preserve positional placeholders such as `%1$s` for a string and `%1$d` for a number. Reorder complete arguments when grammar requires it.
- Escape XML characters and follow [Android string resource escaping](https://developer.android.com/guide/topics/resources/string-resource#escaping_quotes). Keep commands and permission names intact.
- Describe the difference between reading and changing a setting precisely. A snapshot may be older than the current device state.

## Verify

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

[Translation tests](../app/src/test/java/app/atlas/settings/TranslationTest.kt) compare each file against English, including keys, blank strings, format arguments, duplicates and registered locales. They also check that the label and description resources match the catalog.

On a device, change the language from the header. Open a setting, search for its translated title, then search for the original key. Check long labels, the access sheet and the restore button with a larger system font. Finally select **Use device language** and check that the labels refresh.

[Back to Atlas](../README.md)
