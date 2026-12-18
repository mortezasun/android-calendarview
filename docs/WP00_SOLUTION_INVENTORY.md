# WP00 — Calendar solution inventory

Baseline: `master` at `70ae36148e8c2ec3fb1dd2cd45dc498b3fbb6ccc`. This is a static inventory, not a runtime verification report.

## Existing capabilities

| Area | Existing implementation or reference |
| --- | --- |
| Month rendering and navigation | `CalendarMonthGrid.kt`, `CalendarMonthContainers.kt`, `CalendarMonthHeader.kt`, `CalendarMonthPicker.kt` |
| Week and agenda | `CalendarWeekGrid.kt`, `CalendarAgenda.kt` |
| Shared day identity and selection | Epoch-day month data and cells, `CalendarMonthData.kt`, `CalendarMonthCells.kt`, `CalendarSelectionState.kt`; availability and range policy are separate from booking data |
| Appearance and caller data | `CalendarStyle.kt`, `CalendarDayAppearance.kt`, `CalendarDayView.kt`, `CalendarMarkers.kt`, `CalendarHeatmap.kt` |
| Locale and layout | Separate calendar engines; existing adaptive layout, first-day-of-week and platform guides under `docs/` |
| Accessibility and keyboard | Existing day rendering and adaptive UI test documentation are starting points; end-to-end keyboard and assistive-technology behavior is not established by this inventory |

The shared Compose files above are under `library/src/commonMain/kotlin/com/develotter/calendarview/compose/`. Gregorian, Hijri, Solar Hijri and Chinese functionality is split across engine and UI modules; Glance and the BOM have separate roles.

## Samples and verification entry points

- Android: `:calendarviewsample`, with `LauncherActivity` and `HeatMapViewActivity`.
- Multiplatform: `:kmp-sample` and its `:kmp-sample-android` host; confirm the target-specific entry points during WP01.
- Wear: `:calendarwearsample` is separate and owned by the parallel workstream.
- Performance: `:benchmarks` is the existing JVM baseline; use `BENCHMARKS.md` before proposing a UI harness.
- Consumers and CI: start with the published-artifact consumer instructions in `SETUP.md`, the Android verification workflow, `CI.md`, and `scripts/check-docs.py`.

## Roadmap mapping

- WP03–07: reuse the existing epoch-day models, selection policies and view primitives. Verify focus, selection and viewport ownership across view and calendar switches; add only missing workflow coverage.
- WP08–11: use the existing samples to prove the booking flow, adaptive layout, keyboard and accessibility behavior, and caller-owned unavailable-date explanations.
- WP12–15: a consolidated scaffold and visible/prefetch date-window reporting are proposals, not established requirements. Audit existing callbacks and sample wiring before proposing public APIs.
- WP16–19: reuse existing benchmarks, consumer instructions and demo infrastructure; UI performance and published-artifact adoption still need direct evidence for the reference journey.

No Gradle tasks, emulator checks or benchmarks were run for WP00. WP01 owns the verification baseline and WP02 owns the acceptance matrix. No production, Wear or Apple changes are in scope.
