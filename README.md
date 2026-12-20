<p align="center">
  <img src="docs/images/banner.svg" alt="CalendarView Compose Banner" width="100%"/>
</p>

[![JitPack release](https://jitpack.io/v/mortezasun/android-calendarview.svg)](https://jitpack.io/#mortezasun/android-calendarview)
[![Android verification](https://github.com/mortezasun/android-calendarview/actions/workflows/android-verification.yml/badge.svg?branch=master)](https://github.com/mortezasun/android-calendarview/actions/workflows/android-verification.yml)
[![Android instrumentation](https://github.com/mortezasun/android-calendarview/actions/workflows/android-instrumentation.yml/badge.svg?branch=master)](https://github.com/mortezasun/android-calendarview/actions/workflows/android-instrumentation.yml)
![minSdk 27](https://img.shields.io/badge/minSdk-27-brightgreen.svg)
![Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-orange.svg)

# CalendarView

A Kotlin Multiplatform and Compose calendar library for Gregorian, Islamic Hijri, Solar Hijri (Jalali/Persian), and Chinese lunisolar dates. Use the same calendar UI on Android, desktop, Apple, and web targets, or use the headless engines without the UI.

- **Latest Stable Release (`3.2.0`):** [Release notes](docs/releases/3.2.0-changelog.md) · [Full changelog](CHANGELOG.md)
- **Try it:** [Wasm demo](https://mortezasun.github.io/android-calendarview/demo/) · [API docs](https://mortezasun.github.io/android-calendarview/api/)
- **Start here:** [Getting started](docs/GETTING_STARTED.md) · [Usage guide](docs/USAGE_GUIDE.md) · [Platform guides](docs/PLATFORM_GUIDES.md)

## What's new in 3.2.0

- `CalendarScaffold` pairs a controlled month grid with an optional agenda. The agenda stacks below the grid at widths under 720 dp and sits beside it at wider widths. The host owns selection, the anchor date, and data fetching.
- `CalendarVisibleDateWindow`, `calendarVisibleDateWindow(...)`, and `onVisibleWindowChange` report inclusive rendered date bounds as epoch days. Use the bounds to decide what to prefetch; the library does not fetch or cache the data.
- `calendar-glance` adds Android-only home-screen widget renderers: `GlanceCalendarWidget`, `GlanceCalendarMonthGrid`, and `GlanceCalendarHeatmap`. This module was not included in 3.1.1.
- The booking example demonstrates a two-night range, unavailable dates, an agenda, and switching calendars without losing the selection. Open it from Home in the Android and Multiplatform samples.
- `GregorianChineseCalendarMonth` accepts `isDateEnabled` and `dayContent`; `calendarMonthMinWidth(...)` and `TabularHijriDateProvider` are also new, and arrow keys stay on a disabled day.

See the [3.2.0 release notes](docs/releases/3.2.0-changelog.md), [booking integration recipe](docs/INTEGRATION_RECIPE.md), and [verification record](docs/WP19_DISCOVERABILITY_AND_VERIFICATION.md).

## Quick start

Add the BOM and Gregorian module to an Android app's `build.gradle.kts`. The BOM keeps selected modules on the same release. JitPack builds release tags on demand, so the 3.2.0 coordinates resolve after the tag build has completed successfully. See [Getting started](docs/GETTING_STARTED.md) for JitPack setup and Kotlin Multiplatform dependency declarations.

```kotlin
dependencies {
    implementation(platform("com.github.mortezasun.android-calendarview:calendar-bom:3.2.0"))
    implementation("com.github.mortezasun.android-calendarview:calendar-gregorian")
}
```

```kotlin
@Composable
fun GregorianScreen() {
    val state = rememberCalendarSelectionState(TypeSelectDay.Range)

    GregorianCalendarMonth(
        month = GregorianYearMonth.now(),
        selection = state.selection,
        onDateClick = { epochDay -> state.onDayClick(epochDay) },
        fixedSixRows = true,
    )
}
```

## What you can build

- Month grids, week grids, agendas, day timelines, and month pickers. Compose a vertical or horizontal month list, pager, or adaptive columns.
- Single, multiple, and range selection on a shared epoch-day identity. Add selectable date windows, range policies, calendar presets, day styling, and event markers.
- Primary and secondary calendar labels, caller-selected locales, right-to-left layouts, localized accessibility descriptions, and opt-in keyboard navigation.
- Heatmaps with custom colors, thresholds, and legends.
- Headless date conversion and computation. The pure Kotlin Chinese engine supports 1901–2099 with explicit leap months; see [Headless engines](docs/HEADLESS_ENGINES.md).

## Modules and platforms

| Module | Role | Configured targets |
|---|---|---|
| `library` | Shared Compose UI, selection, and heatmaps | Android, JVM, iOS ARM64 device/simulator, macOS ARM64, JS, Wasm |
| `calendar-gregorian`, `calendar-hijri`, `calendar-solarHijri`, `calendar-solarHijri-native`, `calendar-chinese-compose` | Calendar engines and Compose integrations | Same targets as `library` |
| `calendar-chinese-native` | Pure Kotlin lunisolar engine | JVM, Linux x64/ARM64, Windows x64, iOS x64/ARM64/simulator, macOS ARM64, JS, Wasm |
| `calendar-glance` | Glance home-screen widgets (new in 3.2.0) | Android |
| `calendar-bom` | Version alignment for published modules | Gradle platform |

Configured targets are not a claim of runtime coverage. The 3.2.0 development record includes 82 passing Android instrumentation tests on an API 37 emulator, a local Chromium Wasm walkthrough, and a minified Android consumer build against a temporary Maven repository. Manual TalkBack, desktop keyboard, native Apple/Linux ARM runtime, and JitPack availability for 3.2.0 are not established by those checks. See [Project status](docs/PROJECT_STATUS.md) for the full verification matrix.

## Sample apps

![Android demo app and KMP sample](docs/images/samples/samples-hero.png)

| Android demo | Multiplatform demo |
|:--:|:--:|
| <img src="docs/images/samples/android-calendars.png" width="250" alt="Hijri month with Gregorian labels"/> | <img src="docs/images/samples/kmp-calendars.png" width="250" alt="Gregorian month in the Multiplatform sample"/> |
| <img src="docs/images/samples/android-heatmaps.png" width="250" alt="Android contribution heatmap"/> | <img src="docs/images/samples/kmp-heatmaps.png" width="250" alt="Multiplatform contribution heatmap"/> |

```bash
./gradlew :calendarviewsample:assembleDebug
./gradlew :calendarwearsample:assembleDebug
./gradlew :kmp-sample-android:assembleDebug
```

The phone sample demonstrates calendar and heatmap views. The Wear OS module is a separate, unpublished sample. The Multiplatform sample shares its UI with the Wasm demo.

## Documentation

- Integration: [Getting started](docs/GETTING_STARTED.md) · [Usage guide](docs/USAGE_GUIDE.md) · [Platform guides](docs/PLATFORM_GUIDES.md) · [Headless engines](docs/HEADLESS_ENGINES.md)
- Design: [Architecture](docs/ARCHITECTURE.md) · [Adaptive layout](docs/ADAPTIVE_LAYOUT.md) · [Month containers](docs/COMPOSE_MONTH_CONTAINERS.md) · [Adjacent days](docs/ADJACENT_MONTH_DAYS.md)
- Calendar conventions: [Hijri](docs/HIJRI_CONVENTIONS.md) · [Chinese calendar specification](docs/CHINESE_CALENDAR_SPEC.md)
- Development: [Setup](docs/SETUP.md) · [Development](docs/DEVELOPMENT.md) · [CI](docs/CI.md) · [Documentation index](docs/README.md)
- Project policies: [Compatibility](docs/COMPATIBILITY.md) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md)

## License

Copyright (c) mortezasun. Licensed under the [Apache License 2.0](LICENSE).
