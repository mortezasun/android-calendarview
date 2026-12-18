# 0010: Android-only Glance widget module

## Context

The library renders calendar months and heatmaps with Jetpack Compose. Android Home Screen
widgets cannot host a Compose UI tree; they need Jetpack Glance or classic RemoteViews. The
existing KMP modules target Android, JVM, Apple, JS and Wasm, so adding Glance to `:library`
would add an Android-only dependency to every target.

## Decision

Add `:calendar-glance` as a separate Android-only Kotlin Multiplatform module.

1. **Dependency direction.** `:calendar-glance` depends on `:library` for `CalendarMonthData`,
   `CalendarDayCell`, `HeatmapMonthData` and `HeatmapDayData`, and on Jetpack Glance for widget
   primitives. `:library` does not depend on Glance.
2. **Stateless renderers.** `GlanceCalendarWidget` wraps content in `GlanceTheme`.
   `GlanceCalendarMonthGrid` and `GlanceCalendarHeatmap` take caller-owned data and report taps
   through actions. The module owns no selection or visible-month state.
3. **Accessibility and touch targets.** Day cells keep their full cell clickable. Heatmap cells
   use a 48dp slot by default and keep the click on the slot, not the visual square. Today's
   accessibility label can append a caller-localized `todayDescription`.
4. **Distribution.** The module is in the BOM, JitPack/publishing lists, API guard, Dokka set and
   docs guard. It publishes root metadata plus an `-android` AAR.
5. **Wear.** The Wear OS sample app lives in `:calendarwearsample` using Remote Compose; the library
   module does not depend on Wear.

## Consequences

- Android widget hosts get a small, stateless Glance surface without adding Glance to the KMP
  modules.
- The module is Android-only, so it is not part of the JVM/JS/Wasm test matrix. Its host tests
  run in `:calendar-glance:testAndroidHostTest`.
- The Home Screen widget needs a visual check on a phone emulator; the Wear widget needs a
  physical-watch check.
