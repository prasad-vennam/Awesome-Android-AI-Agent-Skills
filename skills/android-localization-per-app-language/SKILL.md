---
name: android-localization-per-app-language
description: "Use when adding translations to an Android app, including string resources, plurals, RTL layouts, per-app language selection with AppCompatDelegate, and the locale config for Android 13 and later."
category: ui-ux
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@localization"
    - "per-app-language"
    - "localeConfig"
    - "rtl"
    - "pluralStringResource"
---

# Android Localization and Per-App Language Excellence 🌍

Patterns for translating an app and letting users pick its language without changing the device language. Keep text in resources, keep layouts direction-neutral, and let the framework choose the locale.

## ⚡ When to Use

- **Translations**: Adding a language or moving hardcoded strings into resources.
- **Per-app language**: Letting the user choose the app's language in the app's settings.
- **RTL**: Supporting Arabic, Hebrew, and other right-to-left languages.
- **Formatting**: Showing dates, numbers, and plurals correctly in each language.

## 🏗️ Core Rules / Pillars

### 1. Strings, Plurals, and Placeholders

- **Pattern**: Put all user-facing text in `res/values/strings.xml` and translate it into `values-<lang>/`. Use `<plurals>` for counts and placeholders for values.
- **Anti-Pattern**: NEVER build sentences by joining strings in code, such as `"Hello " + name`. Word order changes between languages. NEVER hardcode text in Compose.
- **Implementation**:
  ```xml
  <plurals name="items_count">
      <item quantity="one">%d item</item>
      <item quantity="other">%d items</item>
  </plurals>
  <string name="greeting">Hello, %1$s</string>
  <string name="app_brand" translatable="false">Acme</string>
  ```
  ```kotlin
  Text(pluralStringResource(R.plurals.items_count, count, count))
  Text(stringResource(R.string.greeting, name))
  ```
- **Guiderail**: Mark brand names and technical identifiers `translatable="false"` so translators don't change them.

### 2. Per-App Language

- **Pattern**: Set the language with `AppCompatDelegate.setApplicationLocales`. Read the current choice with `AppCompatDelegate.getApplicationLocales()`. Use an `AppCompatActivity` so the choice also works below Android 13. These APIs need `androidx.appcompat:appcompat` 1.6.0 or later.
- **Anti-Pattern**: NEVER change `Configuration` or call `Locale.setDefault` yourself to switch languages. The change isn't saved, and resources and formatters disagree.
- **Implementation**:
  ```kotlin
  class MainActivity : AppCompatActivity() {
      // ...
  }

  fun setAppLanguage(tag: String) {
      AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
  }
  ```
- **Rule**: The language picker should list the languages you ship, with each name written in its own language.

### 3. Locale Config (Android 13+)

- **Pattern**: Declare the languages the app supports in `res/xml/locales_config.xml` and reference it from the application element. The system then shows the app in the per-app language settings list.
- **Implementation**:
  ```xml
  <!-- res/xml/locales_config.xml -->
  <locale-config xmlns:android="http://schemas.android.com/apk/res/android">
      <locale android:name="en" />
      <locale android:name="fr" />
  </locale-config>

  <!-- AndroidManifest.xml -->
  <application android:localeConfig="@xml/locales_config" ... />
  ```
- **Guiderail**: The Android Gradle Plugin can generate this file from your resource folders. Check the AGP docs for the `androidResources` option.

### 4. RTL and Direction-Neutral Layouts

- **Pattern**: Set `android:supportsRtl="true"` and use `start` and `end` in XML (`paddingStart`, `layout_marginEnd`). Compose follows the layout direction automatically.
- **Anti-Pattern**: NEVER use `left` or `right` in layouts. NEVER flip icons by hand. Use the auto-mirrored icons, such as `Icons.AutoMirrored.Filled.ArrowBack`.
- **Guiderail**: Test each screen in an RTL locale. Check text alignment, icon direction, and the order of rows in a list.

### 5. Dates, Numbers, and Currency

- **Pattern**: Format with the current locale, such as `DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)` and `NumberFormat.getCurrencyInstance()`. Don't write date or number patterns yourself.
- **Anti-Pattern**: NEVER hardcode `"dd/MM/yyyy"` or a currency symbol.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `LocaleManager.getApplicationLocales()` exists only on Android 13 and later. Use `AppCompatDelegate` for the same behavior on older versions.
- **Trap**: `AppCompatDelegate.setApplicationLocales` needs an `AppCompatActivity` so the activity can recreate for the new locale below Android 13. A `ComponentActivity` without AppCompat doesn't update on older versions.
- **Trap**: `stringResource` reads from the current `Configuration`. After a language change, the composition has to recompose, which the recreate on language change handles.
- **Trap**: Pseudolocales in Developer options (for example `en-XA` and `ar-XB`) test string expansion and RTL. A layout that looks right in English can clip in German.

## 🧪 Verification

- Turn on pseudolocales in Developer options and check truncated text and overlapping labels.
- Switch the app language in its settings and confirm the screen updates without restarting the app.
- Test one RTL language and one language with long plurals.

## 🔗 Related Resources

- [Localization overview](https://developer.android.com/guide/topics/resources/localization)
- [Per-app language preferences](https://developer.android.com/guide/topics/resources/app-languages)
- [Design System M3 Skill](../android-design-system-m3/SKILL.md)
- [Accessibility Skill](../android-accessibility/SKILL.md)
