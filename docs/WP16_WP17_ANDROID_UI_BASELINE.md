# WP16 / WP17 — Android UI baseline and measured optimization decision

## WP16 — Repeatable Android UI baseline

Existing JVM benchmarks were inspected first: [BENCHMARKS.md](BENCHMARKS.md) documents the
standalone `:benchmarks` module (kotlinx-benchmark/JMH) covering Gregorian/Hijri month calculation
and heatmap adapters. Those are engine/JVM measurements, not Compose UI timings, so the UI
baseline is kept separate in an instrumented test rather than in `:benchmarks`.

### Harness

`calendarviewsample/src/androidTest/java/com/develotter/calendarviewsample/CalendarPerformanceBaselineTest.kt`
is a recording harness with no timing threshold assertions. It writes
`ui-baseline-<workload>.csv` under the target app's files directory during the run and logs the
same summary with the `CalendarUiBaseline` logcat tag. Each workload has one unmeasured warm-up
and five measured runs.

| Item | Recorded value |
| --- | --- |
| Device / emulator | `Pixel_10a` AVD, model `sdk_gphone16k_x86_64`, API 37 / Android 17, 1080x2424 at 420 dpi |
| Build | Debug app and debug instrumentation APK (`:calendarviewsample:connectedDebugAndroidTest`) |
| Fingerprint | `google/sdk_gphone16k_x86_64/emu64xa16k:17/CP41.260831.015/16516427:user/dev-keys` |
| Clock / locale | Fixed today `20530` (2026-03-18), English labels, LTR |
| Dataset | Calendar grid for March 2026 and 24 Gregorian months from 2026-03; every second day (15 days/month) has 1–3 markers (30 markers/month: five days with 3, five with 2, five with 1) with `Standup`, `Review`, `Dinner` descriptions; selection is range `20533..20535` |
| Measurement | Warm app process, fresh `ComponentActivity` for first-month mounts; `System.nanoTime()` from `setContent`/page-change dispatch until Compose idle plus `waitForIdle()`; Android `CalendarMonthPager.scrollToPage` for paging; secondary label switches via state updates on the mounted grid |

### Workloads and repeated results

Recorded baseline run (2026-12-18 UTC, command below; milliseconds):

| Workload | Method | Five measured runs (ms) | Median / range |
| --- | --- | --- | --- |
| Time to first visible month | Fresh `ComponentActivity` mounting `CalendarMonthGrid` with March 2026 data, 30 markers and selection until first idle frame | 46, 45, 45, 45, 49 | 45 / 45–49 |
| Rapid paging with markers | 24-month `CalendarMonthPager`; 12 consecutive `scrollToPage` advances per burst with realistic markers on every page | 350, 333, 249, 266, 232 | 266 / 232–350 |
| Secondary-calendar switching | March 2026 grid; 12 consecutive switches cycling `None`/`Gregorian`/`Hijri`/`SolarHijriNative`/`Chinese` | 682, 666, 633, 649, 635 | 649 / 633–682 |

Earlier runs of the same harness recorded first-month ranges of 43–48 ms, rapid paging of
249–483 ms, and secondary switching of 599–717 ms. Paging and switch times drifted with
emulator/warm-up noise; no regression threshold is derived from any run.
The first-month figure is warm-process time to first composed grid frame, not cold app-process
startup.

Run the baseline alone with:

```bash
./gradlew :calendarviewsample:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.develotter.calendarviewsample.CalendarPerformanceBaselineTest
```

The harness records results; it does not fail on timing, and it is not a CI performance gate.

## WP17 — Investigation and optimization decision

The secondary-switch workload was the slowest end-to-end operation. To check whether snapshot
creation, marker lookup or label formatting was the bottleneck, the harness also measured warm
component costs on the same device (200 iterations per figure, average milliseconds per month):

| Component | Average per month |
| --- | --- |
| `sampleMonthData` snapshot creation | 0.323 ms |
| Marker map construction | 0.029 ms |
| Secondary label + accessibility formatting, 31 days: Gregorian | 0.190 ms |
| Secondary label + accessibility formatting, 31 days: Hijri | 0.370 ms |
| Secondary label + accessibility formatting, 31 days: Solar Hijri native | 0.428 ms |
| Secondary label + accessibility formatting, 31 days: Chinese | 0.169 ms |

These component costs are below one millisecond per month, and label formatting accounts for
only a few milliseconds across a 12-switch run. The remaining measured time is Compose
recomposition/layout/draw and test synchronization/frame scheduling, not a demonstrated
snapshot, marker-lookup or label-formatting bottleneck. No production optimization was made:
changing the library composition path without a profiling-backed bottleneck would violate the
"optimize only measured bottlenecks" rule and risk behavior changes. No cache was added, so
there is no new unbounded cache or cache-key risk. The baseline harness remains for future
before/after comparisons, and engine JVM results remain in [BENCHMARKS.md](BENCHMARKS.md).
