# Release acceptance

Status: `3.1.0` is the current Kotlin Multiplatform release distributed via JitPack and GitHub Releases; `3.0.0` was the previous KMP release.

> Historical sections below the current `3.1.0` block are retained for audit. Unchecked boxes in
them describe past release work and are not current `3.1.0` blockers.

## 0. Current release: 3.1.0 (Kotlin Multiplatform, 2026-12-03)

- [x] Root version `3.1.0`; sample `versionCode 30100` (monotonic after `30000`) and `versionName "3.1.0"`.
- [x] Toolchain updated to stable Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, AGP `9.5.3`, Compose BOM `2026.12.00`, and Gradle `9.9.3`.
- [x] Multiplatform target expansion (`jvm`, `macosArm64`, `js`, `wasmJs`, plus `linuxArm64`/`mingwX64`/`iosX64` on `:calendar-chinese-native`) with shared `appleMain` and `webMain` adapters.
- [x] `Android verification` (including `assemble`, `unit-tests`, `native-engine`, `lint`, `api-check`, `klib-api`, `commonMain` purity), `Android publishing verification` (60 publication directories + isolated JVM and minified Android consumers), and `API documentation` (Dokka) passed on GitHub Actions (`d50e571`).
- [x] GitHub Actions workflows cleaned up (removed obsolete `archive/` and `publish-3-0-0.yml`, added Gradle caching, removed redundant `update` trigger).
- [x] Brief, neutral release notes prepared in `docs/releases/3.1.0-changelog.md` and `CHANGELOG.md`; README and Getting Started updated to `3.1.0` (JitPack distribution; Maven Central removed for now).
- [ ] All 5 GitHub Actions workflows (including API 29 phone & tablet instrumentation) green on the final `3.1.0` release commit, followed by tag `3.1.0`, GitHub Release `3.1.0`, merge to `master`, and JitPack build verification.
- [ ] Apple (`ios*`, `macosArm64`), `linuxArm64`, and Windows (`mingwX64`) native hardware runtime execution (cross-compiled and KLIB-ABI-checked only on Linux).

## 0.1 Historical release: 3.0.0 (Kotlin Multiplatform, 2026-11-16)

- [x] Root version `3.0.0`; sample `versionCode 30000` (monotonic after `20400`) and `versionName "3.0.0"`.
- [x] KMP sources, iOS platform actuals, iOS klib publication and the seven-module BOM are in place.
- [x] JVM API dumps unchanged; seven iOS klib ABI snapshots added under `api/klib/`; `commonMain` purity guard added.
- [x] 165 JVM, 148 Android-host, 62 sample and 16 Kotlin/Native tests passed locally for the release; lint, sample release, device-test compilation, isolated publication verification, and JVM plus minified Android consumers passed.
- [x] Release notes and short changelog for `3.0.0` prepared with the 16 Kotlin/Native tests in this branch source.
- [ ] The published GitHub Release still carries the old 14-test note; after this branch is merged, update it with `gh release edit 3.0.0 --notes-file docs/releases/3.0.0-changelog.md` (requires GitHub authentication).
- [x] Remote CI green for `a0c686e` (verification including `klib-api`, publishing, phone and tablet instrumentation).
- [x] Release workflow `publish-3-0-0.yml` (run `43854431009`) created tag `3.0.0` at `a0c686e` and the GitHub Release.
- [x] JitPack `3.0.0` build passed with all seven modules and the BOM; JitPack-only JVM and minified Android BOM consumers passed without `mavenLocal`/`includeBuild` on 2026-11-16.
- [ ] iOS runtime/simulator tests and an `iosApp` sample (macOS/Xcode required).
- [ ] Maven Central signing, namespace verification and credentials.
- [ ] Real process-death and physical-device/fold/TalkBack acceptance.

## 1. Historical release: 2.4.0 (released, 2026-11-14)

- [x] `:calendar-chinese-native` and `:calendar-chinese-compose` implemented, integrated and documented.
- [x] Root version `2.4.0`; sample `versionCode 20400` (monotonic after `20300`) and `versionName "2.4.0"`.
- [x] BOM, `jitpack.yml`, API guard, verification/publishing workflows and sample updated for seven artifacts.
- [x] `api/calendar-chinese-native.api` and `api/calendar-chinese-compose.api` generated; existing five dumps unchanged (`0` diff).
- [x] Local JVM/Native tests, sample build, lint, release AARs, isolated publishing, POM checks, standalone JVM consumer and independent Android BOM consumer passed.
- [x] Evidence tree `1ab841e70b6fb7ab35b16e970715b500b91f95a2` (including the KMP publishing lookup fix) pushed to `origin/update`; local and remote checks passed.
- [x] Short release changelog `docs/releases/2.4.0-changelog.md` prepared for the GitHub Release.
- [x] Remote CI green for `1ab841e70b6fb7ab35b16e970715b500b91f95a2`:
  - `Android verification`: Run 43401491446 (success)
  - `Android publishing verification`: Run 43401491433 (success)
  - `Android instrumentation`: Run 43401491452 (success)
  - `Android tablet verification`: Run 43401491675 (success).
- [ ] Historical open item (not a 3.0.0 blocker): Remote JitPack `2.4.0` build and JitPack-only consumer without `mavenLocal`/`includeBuild`. Verified: `2.3.0` build + Android BOM consumer; commit `7a51e24` build + direct engine JVM consumer. The `2.4.0` tag exists; the JitPack build endpoint still returned `HTTP 404 Tag or commit not found` immediately after publication, so the build/consumer verification remains pending.
- [ ] Instrumentation and device/fold/TalkBack checks listed as open in `CHINESE_CALENDAR_QUALITY.md`. JVM benchmarks and the OSV runtime scan were executed; physical-device benchmark acceptance and buildscript advisory acceptance remain open.
- [x] Separate explicit approval for merge, tag `2.4.0` and GitHub Release was given on 2026-11-14; the open external gates are documented rather than marked complete.
- [x] Automated tag/GitHub Release workflow completed: run `43537597202`; tag `291275b9e01da11a9b009f9ad77f05a5ef89a05e`; GitHub Release published with the short changelog.
- [x] `update` fast-forwarded into `master` on 2026-11-14 (`a9642f1..d655959`).
- [ ] Historical open item (not a 3.0.0 blocker): `2.4.0` tag/BOM JitPack consumer verified without `mavenLocal`/`includeBuild`.

## 2. Historical release: 2.3.0 (2026-11-12)

- [x] Root version set to `2.3.0` in root `build.gradle.kts`, sample `versionCode` `20300` / `versionName` `"2.3.0"`.
- [x] New `:calendar-solarHijri-native` module implemented (`SolarHijriEngine`, `SolarHijriDate`, `SolarHijriLocale`, Compose parity, boundary guards, `Clock` injection).
- [x] `:calendar-solarHijri-native` added to `settings.gradle.kts`, `calendar-bom`, `jitpack.yml`, `scripts/api-check.sh`, CI workflows, and `calendarviewsample`.
- [x] `api/calendar-solarHijri-native.api` generated; existing `api/*.api` dumps unchanged (`0` diff).
- [x] All required CI checks passed for the release tree (`8b7bea42e888785752fff199b2d53c04ab9888e4`):
  - `Android verification`: Run 43375002038 (success)
  - `Android publishing verification`: Run 43375002125 (success)
  - `Android instrumentation`: Run 43375002077 (success)
  - `Android tablet verification`: Run 43375002074 (success)
- [x] Release commit `8b7bea4` (`release: 2.3.0`) is tagged `2.3.0`; GitHub Release `2.3.0` is published via `publish-2-3-0.yml` (Run 43375002033).
- [x] JitPack `2.3.0` build verified (all 5 modules + BOM): buildlog HTTP 200; JitPack-only Android BOM consumer compiled successfully without `mavenLocal`/`includeBuild` or `ir.huri:jalalicalendar`.

## 3. Historical release: 2.2.1 (2026-11-12)

- [x] Root version set to `2.2.1` in root `build.gradle.kts`.
- [x] Sample `versionCode` set to `20201` and `versionName` set to `2.2.1`.
- [x] Release commit `dd20e49` is tagged `2.2.1`; GitHub Release `2.2.1` is published via `publish-2-2-1.yml` (run 43268408129).
- [x] Minimum month width touch target enforcement (336 dp without week numbers, 376 dp with 40 dp week numbers) implemented and tested.
- [x] Adaptive pane and secondary viewport height bounds implemented and tested.
- [x] RTL and insets-aware fold geometry handling implemented and tested.
- [x] Continuous layout & fold transition tests passing.
- [x] Genuine `SavedInstanceState` restoration suite (`StateRestorationTester`) passing.
- [x] Tablet CI emulator workflow (`android-tablet.yml`, 1600x2560 240 dpi) operational and passing.
- [x] All required CI checks passed for the release tree:
  - `Android verification`: Run 43268408115 (success)
  - `Android publishing verification`: Run 43268408103 (success)
  - `Android instrumentation`: Run 43268408390 (success)
  - `Android tablet verification`: Run 43268408198 (success)
- [x] Documentation, CHANGELOG, ARCHITECTURE, README and release notes (`docs/releases/2.2.1.md`) updated.
- [x] 100% binary compatible with `2.2.0`, `2.1.0` and `2.0.1`.

## 4. Historical release: 2.2.0 (2026-11-12)

- [x] Root version set to `2.2.0` in root `build.gradle.kts`.
- [x] Sample `versionCode` set to `20200` and `versionName` set to `2.2.0`.
- [x] Release commit `f5dd967` is tagged `2.2.0`; GitHub Release `2.2.0` is published.
- [x] Adaptive multi-month columns contract and constraint tests implemented.
- [x] Two-pane adaptive layout (`CalendarSampleAdaptiveLayout`) implemented for wide screens (>= 840 dp).
- [x] Fold and posture awareness implemented via `androidx.window:window:1.5.1`.
- [x] Adaptive dialog viewport heights and adaptive heatmap demo implemented.
- [x] State preservation and recreation verified with unit and UI tests.
- [x] All required CI checks passed for the release tree:
  - `Android verification`: Run 43176664468 (success)
  - `Android publishing verification`: Run 43176664370 (success)
  - `Android instrumentation`: Run 43176664365 (success)
- [x] Documentation, CHANGELOG, ARCHITECTURE, README and release notes (`docs/releases/2.2.0.md`) updated.
- [x] 100% binary compatible with `2.1.0`.

## 5. Historical release: 2.1.0 (2026-11-11)

- [x] Root version and sample version set to `2.1.0`.
- [x] Release commit `bd046a188d9a661e657affe580c7a7fa1a3e98ba` is tagged `2.1.0`;
  the published `2.0.1` tag was not moved.
- [x] GitHub Release `2.1.0` is published.
- [x] Published `2.0.1` AARs compared with the release; all 248 public/protected JVM
  members retain identical descriptors.
- [x] Hidden delegation overloads preserve the changed selection state, month grid and
  three engine month composable signatures.
- [x] Remote verification, JVM tests, lint, publishing verification and public API guard
  passed for the release commit.
- [x] Two complete API 29 instrumentation runs passed on the identical release tree:
  `2eb0fdbc5c1ec9d5cfbeae1570eddd7e9bf37a41` (run 43081287870) and
  `bd046a188d9a661e657affe580c7a7fa1a3e98ba` (run 43082385555).
- [x] JitPack built tag `2.1.0`; its log lists AAR, POM, module metadata and sources for
  all four modules, plus the BOM POM/module metadata.
- [x] JitPack-only consumer resolved the BOM and all four constrained modules at `2.1.0`;
  `mavenLocal()` is absent from the consumer build.
- [x] README installation coordinates, CHANGELOG, PROJECT_STATUS, ARCHITECTURE, SETUP and
  [release notes](releases/2.1.0.md) updated for `2.1.0`.
- [x] GitHub Release body updated from the source release notes by the release-notes
  workflow (run `43086799069`).

## 6. Historical release: 2.0.1 (2026-11-11)

- [x] Release commit `068c57ff90bd8a7e503788a7d951dca65f8f3953` is tagged `2.0.1`.
  The published tag was not moved.
- [x] GitHub Release `2.0.1` is published.
- [x] JitPack build for `2.0.1` succeeded. Build log:
  `https://jitpack.io/com/github/mortezasun/android-calendarview/2.0.1/build.log`
  (`BUILD SUCCESSFUL in 1m`; AAR, POM, module metadata and sources listed for all four
  modules).
- [x] Consumer: Gregorian only built from JitPack.
- [x] Consumer: Hijri only built from JitPack.
- [x] Consumer: Solar Hijri only built from JitPack; `library` and
  `ir.huri:jalalicalendar:2.0.0` resolved transitively.
- [x] Consumer: all three engines built together; no dependency conflict and one shared
  `library:2.0.1`.
- [x] `mavenLocal()` excluded and `~/.m2` absent for all four builds; JitPack download
  URLs and resolved artifacts recorded.
- [x] Runtime smoke test on an API 29 emulator: all three calendars rendered, one day
  selected in each, `OK (1 test)`.
- [x] README installation coordinates, CHANGELOG and PROJECT_STATUS updated for `2.0.1`.

Residual limitation: the runtime test used a software-emulated x86_64 image and covered
one API level, default locale and one selection per calendar. It does not replace the
full manual acceptance matrix.

## 7. Historical 2.0.0 acceptance record

Checkbox states in this section are the states recorded at the end of the 2.0.0 session.
The 2.1.0 section above is the current status; the 2.0.1 section is the previous release.

### 7.1 Candidate and CI evidence

The previous version of this checklist and PROJECT_STATUS.md used the incorrect full
SHA `d552dec886daea64fe23c347b97364b63ee2d770`. The actual commit in the repository
with the short name `d552dec` is `d552decb8f7382e883e705533079664e76ab1158`.
This correction does not independently establish the head SHA of the historical CI runs;
that mapping still needs direct verification. The reference in PROJECT_STATUS.md is
historical and must not be used as an exact verification target without this correction.

PROJECT_STATUS.md records the following results for candidate `d552dec`:

- [x] Verification Run 42911012589 recorded as successful.
- [x] Instrumentation Run 42911012594 recorded as successful on API 29.
- [x] Recorded reports: 19 instrumented tests, 12 in the core and 7 in the sample.
- [x] Recorded release AAR builds for all four modules and sample debug APK.
- [x] Recorded JVM tests: 70 passed; lint: 0 errors across five modules.
- [ ] Independently verify those run head SHAs against the corrected full candidate SHA.
- [ ] Confirm verification and instrumentation outcomes for the actual release SHA
  `9e521a67fde6316e4672d239a40797a2a9609518`.

The release SHA includes a publishing configuration change after the recorded candidate.
Historical success is not automatically proof for this later configuration.

### 7.2 Publishing and JitPack (2.0.0 session)

- [x] Local publishing and independent consumer builds in four configurations are recorded
  in PROJECT_STATUS.md (Maven Local baseline only).
- [ ] Obtain the failing JitPack build log and identify the first actionable error.
- [ ] Confirm the new Android publishing verification workflow succeeds for the fix commit.
- [ ] Confirm a JitPack build succeeds for a fixed commit containing the fix.
- [ ] Build Gregorian-only, Hijri-only, Solar-Hijri-only and all-three consumer configurations
  against JitPack with Maven Local disabled and no project/includeBuild substitutions.
- [ ] Inspect resolved dependencies and the four artifacts and publication metadata.
- [ ] Record build version, commit SHA, log and consumer results.

The earlier Cloudflare/HTTP failure was a failed availability check, not a passed
JitPack preflight. At that time the user reported that JitPack was not green. The log and
status could not be retrieved during that follow-up, so a specific JitPack failure cause
is not confirmed.

The follow-up changes invoke Gradle through Bash and explicitly publish all four library
modules. This removes reliance on the wrapper executable bit; it does not prove that
permissions were the observed JitPack failure. A separate CI workflow validates the
publication tasks and generated AAR/POM/module/sources files in an isolated Maven repository.
That CI job is not a substitute for a JitPack consumer build.

The items in this subsection were closed by the 2.0.1 release section above: the tag
build log was retrieved, and all four consumer configurations were built from JitPack.

### 7.3 Manual acceptance (2.0.0)

- [x] API 29 instrumentation results are recorded for selection, navigation, dialogs,
  heatmaps, RTL and activity recreation. Exact coverage is determined by the test reports;
  a passing suite is not exhaustive verification of every locale, font scale or runtime.
- [x] Physical device testing was waived with documented residual risk in PROJECT_STATUS.md.

### 7.4 Documentation (2.0.0 session)

- [x] Changelog and migration guide exist.
- [x] Historical status files are retained.
- [ ] Correct historical run-to-SHA references after inspecting the run metadata.
- [ ] Record final remote-consumer evidence; do not equate Maven Local success with JitPack success.

### 7.5 Publication (2.0.0)

- [x] Tag `2.0.0` exists.
- [x] GitHub Release `2.0.0` is published.
- [ ] Confirm consumption of the released tag from JitPack, or document that it remains unavailable.
- [ ] If a source/configuration fix is required, verify it on a new commit first and obtain
  separate approval for a patch release such as `2.0.1`. Do not rewrite `2.0.0`.

The 2.0.0 follow-up targeted `update` only. No change to `master`, release tag or GitHub
Release was authorized by that document. No fresh build, consumer run or device test is
claimed there.
