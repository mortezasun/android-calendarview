# WP19 — Discoverability, local Pages build and observed verification

Recorded on 2026-12-19 on Windows (Git Bash, Android Studio JBR, Android SDK 37.1, WSL Python
3.14). No deployment, Pages settings change, Maven Central change or publishing configuration
change was made.

## Discoverability changes

- **Android sample Home (`:calendarviewsample`).** The Home hero now shows the booking journey
  hint: `Booking journey: select March 21–23, open the Check-in agenda entry, switch to Solar Hijri
  and return to Month.` The existing `Open Booking Reference` button remains. The feature list
  adds a `Booking Reference & Calendar Switch` card describing the deterministic fixture, agenda,
  calendar switch and visible date-window reporting.
- **KMP sample Home (`:kmp-sample`).** A `Booking reference` card with a short body and an
  `Open booking reference` button now appears at the top of Home. New strings `bookingOpen` and
  `bookingHomeBody` exist in English, German, Persian and Arabic; `SampleStringsParityTest`
  covers the keys.
- **Landing page (`site/index.html`).** The Wasm demo card now reads: `Run the sample calendar and
  the booking reference journey in this browser. No installation.`

## Local Pages build (no deployment)

The GitHub Pages workflow was reproduced locally without its upload or deploy steps:

| Step | Result |
| --- | --- |
| `./gradlew :dokkaGenerate --console=plain` | **Passed** — `BUILD SUCCESSFUL` (1m 19s on the final rerun), output in `build/dokka/html` |
| `./gradlew :kmp-sample:wasmJsBrowserDistribution --console=plain` | **Passed** — `BUILD SUCCESSFUL` (1m 28s on the final rerun), output in `kmp-sample/build/dist/wasmJs/productionExecutable` |
| Assemble `build/pages` (`api/` from Dokka, `demo/` from the Wasm distribution, `index.html` from `site/index.html`) | **Passed** — 24 MB; `index.html`, `api/index.html`, `demo/index.html` and `demo/kmp-sample.js` exist |
| Serve `build/pages` locally (`wsl.exe -d Ubuntu -- python3 -m http.server 4173 --bind 127.0.0.1 --directory .../build/pages`) | **Passed** — HTTP 200 for `/`, `/api/index.html`, `/demo/index.html` and `/demo/kmp-sample.js` |

### Browser observations (local Chromium preview, `http://127.0.0.1:4173/`)

- The landing page showed the updated Wasm demo card text and the Dokka/API links. Opening the
  linked `/api/index.html` showed the Dokka `All modules` page listing all eight published modules.
- Clicking **Open the Wasm demo** opened `/demo/`; the title was `CalendarView KMP Sample`, the
  Compose accessibility/semantics tree loaded, and the Home page showed the `Booking reference`
  card with its `Open booking reference` button and the five calendar cards.
- **Booking journey in the Wasm demo — Passed.**
  1. Activating `Open booking reference` opened the Booking screen at `Reference date: 2026-03-18
     (#20530)` with `Selected: None`, `Anchor: 2026-03-18 (#20530)`, `Visible window: 20513–20543`,
     `Prefetched window: 20513–20543 (#31) · Sold out` and the March 2026 grid.
  2. Selecting March 21 then March 23 showed `Selected: 2026-03-21 (#20533), 2026-03-23 (#20535)`.
     The range rule `Minimum stay: two nights.` stayed visible.
  3. Switching to the `Agenda` view showed `March 2026` and the single `Saturday, 21 March 2026`
     entry labeled `Check-in`. Opening it changed `Anchor` to `2026-03-21 (#20533)` while the
     selection stayed `2026-03-21 (#20533), 2026-03-23 (#20535)`.
  4. Switching the primary calendar to `Solar Hijri Native` showed `Farvardin 1405` with the
     anchor and selection unchanged and the visible/prefetched window updated to
     `20533–20563 (#31) · Sold out`.
  5. Returning to `Month` showed the Farvardin 1405 grid with days `1`, `2` and `3` selected and
     `4` marked `Sold out`; the anchor and selection summaries stayed unchanged.
- Browser console logs were empty; network requests for the landing page, demo script, Wasm
  binaries and font returned 200/304.

## Android verification (headless `Pixel_10a` AVD, API 37 / Android 17)

`./gradlew :library:connectedAndroidDeviceTest :calendarviewsample:connectedDebugAndroidTest --continue`
passed (`BUILD SUCCESSFUL` in 3m 10s on the final rerun): **33 library tests and 49 sample tests, 0
failures/errors/skipped (82/82)**. This includes the 3 new `CalendarScaffoldComposeTest` tests and
the 6 `CalendarBookingUiTest` tests. `CalendarBookingUiTest` re-ran the booking reference flow
(paging, March 21–23, agenda, Solar Hijri switch, return to Month), unavailable-day rejection,
Persian RTL, keyboard focus/RTL, adaptive pane bounds and 200% font-scale reachability.

- **Accessibility observed (automated):** selected/disabled day semantics, localized `Sold out`
  and range-rule text, today description, keyboard focus/activation and RTL arrow order passed
  through the instrumentation suites. The Android Home screen was also launched on the emulator
  and visually showed the booking journey hint, `Open Booking Reference` button and Booking
  navigation tab. **Manual TalkBack and manual 200% font passes were not run**, and focus-border
  colours were not manually inspected; no manual accessibility completion is claimed.
- **Performance observed:** the connected run re-executed `CalendarPerformanceBaselineTest`
  (recording only, no thresholds) on `Google sdk_gphone16k_x86_64`, API 37, fingerprint
  `google/sdk_gphone16k_x86_64/emu64xa16k:17/CE4A.260930.018/17096306`. Five measured runs:
  - first visible month: `[61, 44, 42, 38, 30] ms` — median 42 ms (range 30–61; an earlier
    same-day run recorded median 30 ms);
  - rapid paging (12 page advances with markers): `[317, 299, 315, 247, 234] ms` — median
    299 ms (range 234–317; earlier run 251 ms);
  - secondary-calendar switching (12 switches): `[762, 730, 785, 743, 757] ms` — median
    757 ms (range 730–785; earlier run 615 ms);
  - component costs per month: month data `0.230 ms`, markers `0.025 ms`, label/accessibility
    formatting Gregorian `0.172 ms`, Hijri `0.333 ms`, Solar Hijri Native `0.309 ms`, Chinese
    `0.117 ms`.

  Emulator timing varies between runs and is not a pass/fail gate; no production optimization or
  cache was added in WP17 or WP19.
- **Integration observed:**
  - Public API and samples compile and run together: `:library:jvmTest` (122 tests),
    `:calendarviewsample:testDebugUnitTest` (89 tests) and `:kmp-sample:desktopTest` (16 tests)
    all passed with 0 failures/errors/skipped; `:kmp-sample:compileKotlinWasmJs`,
    `:library:compileAndroidDeviceTest`, `:calendarviewsample:compileDebugAndroidTestKotlin`,
    `assembleAndroidMain`, `:calendar-chinese-native:jvmJar` and `iosArm64MainKlibrary` passed.
  - Both booking screens seed the first frame/Agenda-only view from `calendarVisibleDateWindow`
    and replace their displayed/prefetched window from `onVisibleWindowChange` when
    `CalendarScaffold` renders the grid. `CalendarBookingUiTest` asserts the displayed window as
    the booking flow moves March → February → March and switches to Solar Hijri Native
    (`20513–20543`, `20485–20512`, then `20533–20563`).
  - Dokka and the Wasm production distribution passed as listed above.
  - All published modules and the BOM were installed to a temporary local Maven repository, then
    `./gradlew -p tools/consumer-check :android-consumer:assembleRelease` passed (`BUILD
    SUCCESSFUL`), compiling `BookingExampleScreen` with `CalendarScaffold` and the public
    visible-window helper and completing R8/minification and release packaging.
  - `scripts/api-check.sh` passed with the additive `api/library.api` dump; the regenerated
    `api/klib/library.abi` matched with LF line endings. The Windows KLIB script continues to
    report CRLF-only diffs on the untouched modules.
  - `wsl.exe -d Ubuntu -- python3 scripts/check-docs.py` passes on the final tree.
- **Not run:** manual TalkBack, manual device 200% font scaling, desktop keyboard interaction,
  hosted Pages deployment, physical devices, native Apple/Linux ARM runtime tests and the three
  engine `ExampleInstrumentedTest` templates (compile-checked only).

## WP02 surface results after WP19

| Surface | Scenario | Result |
| --- | --- | --- |
| Android touch | Booking flow with agenda, Solar Hijri switch and preserved range | **Passed (automated)** — `CalendarBookingUiTest.bookingReferenceFlowPreservesAnchorAndSelectionAcrossAgendaAndSolarSwitch` in the 49/49 sample run; public scaffold adaptive test also passed. |
| Android touch + TalkBack | Unavailable March 24 semantics and activation | **Partial** — automated disabled/localized tests passed; manual TalkBack **Not run**. |
| Android large text | Booking flow at 200% font scale | **Partial** — automated `fontScale = 2f` test passed; manual device font-scale pass **Not run**. |
| Persian RTL | Day navigation and calendar switch in Persian | **Passed (automated)** — `CalendarBookingUiTest.persianRtlKeepsContextAndLocalizesUnavailableAndRangeReasons` and keyboard RTL assertion passed. |
| Web (Wasm demo) | Booking card, select March 21–23, Check-in agenda entry, Solar Hijri Native switch, return to Month | **Passed** — observed in the locally served Pages build on 2026-12-19 as detailed above. |
| Desktop keyboard | Keyboard journey on the desktop app | **Not run** on desktop; shared KMP fixture/controller tests and Android keyboard tests passed. |
| Published consumer | Release build of booking example using published AARs | **Passed** — 2026-12-19 local Maven publish plus `:android-consumer:assembleRelease`; packaging verified, not runtime on a device. |

Maven Central assessment remains separate and was not touched; it is not a prerequisite for WP19.
