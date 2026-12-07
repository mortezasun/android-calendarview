# Security policy

## Supported versions

| Version | Supported |
|---------|-----------|
| `3.1.x` | Yes; `3.1.1` is the latest release |
| `3.0.x` and earlier | No |

The supported line is the current `3.1.x` release of the published modules (`:library`, the calendar
engines, `:calendar-chinese-native`, `:calendar-chinese-compose` and `:calendar-bom`). Security fixes
are released on the current line; older lines are not backported unless a maintainer explicitly
announces otherwise.

## Reporting a vulnerability

Please report security issues **privately** through GitHub Security Advisories:

<https://github.com/mortezasun/android-calendarview/security/advisories/new>

Do not open a public issue, discussion or pull request for a vulnerability. Do not include secrets,
credentials or personal data in a report; use the private advisory channel.

A useful report includes:

- the affected module, version and target (Android, JVM, Apple, JS, Wasm, Linux or Windows);
- the Kotlin and Compose Multiplatform versions;
- a minimal reproduction or proof of concept;
- the expected and actual behavior, and the security impact you believe it has.

## Scope

In scope:

- the published library and engine code under `:library`, `:calendar-gregorian`,
  `:calendar-hijri`, `:calendar-solarHijri`, `:calendar-solarHijri-native`,
  `:calendar-chinese-native` and `:calendar-chinese-compose`;
- date conversion, range and selection logic, locale/label formatting, and accessibility
  descriptions that could produce a security-relevant incorrect result;
- build or publication metadata that could make consumers resolve the wrong artifact.

Out of scope:

- the Android demo app in `:calendarviewsample` and the KMP sample UI, when the issue is demo-only;
- CI workflows, runner configuration and repository settings;
- vulnerabilities in third-party dependencies; report those to the upstream project (we still
  welcome a note so the dependency can be updated);
- social engineering and denial-of-service reports that require control of the user's device.

## Disclosure process

Maintainers will acknowledge the private advisory, reproduce the issue and agree on a fix and
disclosure timeline with the reporter. Please keep the report private until a fixed release is
available and the advisory is published. Credit is given in the advisory unless the reporter asks
to remain anonymous. There is no bug bounty program.
