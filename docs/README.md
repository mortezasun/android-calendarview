# Documentation index

Start with the root [README](../README.md). This page groups the rest of the documentation by what
you are trying to do; the current verified state is always [PROJECT_STATUS.md](PROJECT_STATUS.md).

## Using the library

| Document | Content |
|----------|---------|
| [Getting Started](GETTING_STARTED.md) | JitPack setup, coordinates, BOM, examples, upgrading, building from source |
| [Usage Guide](USAGE_GUIDE.md) | Compose examples for all five calendars, selection, navigation, week/agenda, markers, heatmaps and custom grids |
| [Platform Guides](PLATFORM_GUIDES.md) | Android, JVM/Desktop, iOS, JS, Wasm and the Linux/Windows engine targets |
| [Headless Engines](HEADLESS_ENGINES.md) | Using the Chinese engine without Compose on the JVM and Node.js |
| [Hijri Conventions](HIJRI_CONVENTIONS.md) | Umm al-Qura, day offsets and the deterministic tabular provider |
| [Compatibility](COMPATIBILITY.md) | SemVer, supported toolchain, target matrix and deprecation policy |
| [Adaptive Layout](ADAPTIVE_LAYOUT.md) | Width-based columns, 48 dp month-width contract, active month and state rules |
| [Compose Month Containers](COMPOSE_MONTH_CONTAINERS.md) | Lazy list and pager contracts |
| [Adjacent Month Days](ADJACENT_MONTH_DAYS.md) | Visibility, identity and click rules for leading/trailing days |

## Architecture and development

| Document | Content |
|----------|---------|
| [Architecture](ARCHITECTURE.md) | Module graph, rendering pipeline, epoch-day state and distribution layout |
| [Decisions (ADRs)](decisions) | Structural decisions, including the KMP API (0006), locale (0007), month picker (0008), week start (0009) and Glance widgets (0010) |
| [Development](DEVELOPMENT.md) | Recurring implementation patterns and guard details |
| [Setup](SETUP.md) | Local SDK, Node/Chrome and build environment |
| [Contributing](../CONTRIBUTING.md) · [Security](../SECURITY.md) | Contribution workflow and private vulnerability reporting |
| [CI Workflows](CI.md) | Verification, publishing, docs, native-runtime and release jobs |
| [Benchmarks](BENCHMARKS.md) | JVM performance baseline and how to run it |
| [Android UI baseline (WP16–17)](WP16_WP17_ANDROID_UI_BASELINE.md) | Repeatable Compose baseline and measured optimization decision |
| [Integration recipe (WP18)](INTEGRATION_RECIPE.md) | Minimal month view, `CalendarScaffold` booking example, visible-window usage and ownership |
| [Booking and acceptance (WP08–11)](WP08_WP11_BOOKING_AND_ACCEPTANCE.md) | Reference booking screen and WP02 surface results |
| [Visible windows (WP14–15)](WP14_WP15_VISIBLE_WINDOW.md) | Public `CalendarVisibleDateWindow` helpers, grid callback and sample async-provider checks |
| [Scaffold extraction (WP12–13)](WP12_WP13_SCAFFOLD_DECISION.md) | Final controlled `CalendarScaffold` API, ownership and sample/consumer simplification |
| [Discoverability and verification (WP19)](WP19_DISCOVERABILITY_AND_VERIFICATION.md) | Booking journey discoverability, local Pages/Wasm checks, Android results and open manual gates |

## Calendar specifications

| Document | Content |
|----------|---------|
| [Chinese Calendar Spec](CHINESE_CALENDAR_SPEC.md) | Data provenance, range, API contract and reference policy |
| [Chinese Calendar Quality](CHINESE_CALENDAR_QUALITY.md) | Verification matrix and known risks |
| [Compose Tests](COMPOSE_TESTS.md) · [Sample UI Tests](SAMPLE_UI_TESTS.md) · [Instrumentation Results](INSTRUMENTATION_RESULTS.md) | Test coverage and emulator results |

## Releases and history

| Document | Content |
|----------|---------|
| [Project Status](PROJECT_STATUS.md) | Current verified state; the top section is authoritative |
| [Project Status history](history/PROJECT_STATUS-2026-11.md) | Sessions through 2026-11-24, split out of the active log |
| [Changelog](../CHANGELOG.md) | Release notes from `2.0.0` onward |
| [3.2.0](releases/3.2.0-changelog.md) · [3.1.1](releases/3.1.1-changelog.md) · [3.0.0](releases/3.0.0.md) · [2.4.0](releases/2.4.0.md) | Detailed release records |
| [Release Checklist](RELEASE_CHECKLIST.md) | Manual gates that are not covered by CI |
| [Maven Central](MAVEN_CENTRAL.md) | Why Central is not configured yet and what enabling it requires |
| [V2 Migration Mapping](V2_MIGRATION_MAPPING.md) | 1.x View API to 2.0.0 Compose mapping |

The `ADAPTIVE_*`, `INSTRUMENTATION_RESULTS`, `COMPOSE_TESTS` and `SAMPLE_UI_TESTS` documents record
implementation history; where they disagree with [PROJECT_STATUS.md](PROJECT_STATUS.md), the status
file wins.
