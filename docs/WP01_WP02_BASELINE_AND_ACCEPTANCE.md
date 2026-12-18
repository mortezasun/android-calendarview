# WP01 / WP02 — Verification baseline and booking acceptance

## WP01 — Baseline status

GitHub reported `master` at `3fd17e1cb4d0c5c5679b8254a8c7022451f03cbc` before this documentation change. See [WP00](WP00_SOLUTION_INVENTORY.md) for the inventory. No local working tree, Gradle execution, emulator execution, or CI result for this exact revision was verified. WP01 remains open; earlier runs are not evidence for this SHA.

Run the following on the recorded SHA in an Android/JDK environment. Commands are drawn from the existing repository verification documentation; task execution is pending.

| Check | Command | Result |
| --- | --- | --- |
| Shared JVM | `./gradlew :library:jvmTest` | Not run |
| Android sample | `./gradlew :calendarviewsample:assembleDebug :calendarviewsample:testDebugUnitTest` | Not run |
| Docs guard | `python3 scripts/check-docs.py` | Not run |
| Desktop, if available | `./gradlew :kmp-sample:desktopTest` | Not run |
| Web, if available | `./gradlew :library:wasmJsBrowserTest` | Not run |

Record the exact SHA, Java and SDK versions, exit status, and first actionable failure or missing prerequisite for each check. Do not repair unrelated failures in this package.

## WP02 — Deterministic booking reference

Freeze the sample clock to 2026-03-18. Start in Gregorian March 2026. Select an inclusive March 21–23 range; mark March 24 unavailable with the caller-provided reason `Sold out`. Show one fixture agenda entry on March 21. Use March 21 as the navigation anchor when switching the primary calendar to Solar Hijri. Assert date identity by epoch day, not by localized labels. Use English and Persian locales with deterministic data and no network.

| Surface | Scenario | Expected result |
| --- | --- | --- |
| Android touch | Navigate February → March; select March 21–23; open the agenda at March 21; switch the primary calendar; return to month | Same selected epoch days and March 21 anchor; the target month contains the anchor and the agenda entry remains associated with it |
| Android touch and TalkBack | Inspect March 24 and attempt to activate it | Localized date and unavailable state are discoverable; the reason is available; selection is unchanged |
| Desktop keyboard | Reach the grid by keyboard; move to an enabled date and activate it; attempt to activate March 24 | Visible focus, enabled date activates, unavailable date does not; no pointer required |
| Persian RTL | Repeat day navigation and calendar switching with Persian locale | Visual order and keyboard movement agree; date identity and selection do not change merely because the locale changes |
| Android large text | Repeat the booking flow at 200% font scale | Date, selection, and unavailable state remain readable or reachable without losing the anchor |
| Web, optional | Repeat selection and primary-calendar switch in the existing browser sample when the reference flow is available | Same epoch-day selection and anchor; otherwise record as not verified |

These are acceptance targets, not claims about current behavior. No production code, Wear work, or Apple configuration changes belong in WP01–02.
