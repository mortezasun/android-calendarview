# Headless engines

The Chinese lunisolar engine is a pure Kotlin library that works without Compose, Android or a
platform date API. It is the module to use for server-side conversion, month tables and formatting
in a console, backend or Node.js process.

The module is `:calendar-chinese-native`, published as
`com.github.mortezasun.android-calendarview:calendar-chinese-native`. Add JitPack as described in
[Platform integration guides](PLATFORM_GUIDES.md), then depend on the engine (and the BOM if you use
more than one module):

```kotlin
dependencies {
    implementation(platform("com.github.mortezasun.android-calendarview:calendar-bom:3.1.1"))
    implementation("com.github.mortezasun.android-calendarview:calendar-chinese-native")
}
```

## The epoch-day model

Every date is anchored to an **epoch day** (`Long`): the number of days since 1970-01-01. `ChineseDate`
converts to and from that identity with `toEpochDay()` and `ChineseDate.fromEpochDay(epochDay)`. The
identity is calendar-independent, so a host can store one `Long` and render the Chinese, Gregorian or
Hijri view from it without reparsing formatted dates.

The month table covers Chinese years **1901..2099**. `ChineseCalendarEngine.MIN_YEAR` and
`MAX_YEAR` expose the bounds, `isSupported(epochDay)` answers the range question, and a conversion
outside the range fails with the public `ChineseDateOutOfRangeException` instead of returning a
plausible but wrong date. The supported range is deliberate; do not extend it without a second
reference dataset.

## JVM example

The repository's tracked JVM consumer is
[`tools/consumer-check/jvm-consumer`](../tools/consumer-check/jvm-consumer/src/main/kotlin/consumer/Main.kt).
It uses only the BOM and the engine and exercises the same API a server would use:

```kotlin
import com.develotter.calendarview.calendars.chineseNative.ChineseCalendarEngine
import com.develotter.calendarview.calendars.chineseNative.ChineseDate
import com.develotter.calendarview.calendars.chineseNative.ChineseFormat
import com.develotter.calendarview.calendars.chineseNative.ChineseTextStyle

fun main() {
    val newYear = ChineseDate.of(2024, monthNumber = 1, isLeapMonth = false, dayOfMonth = 1)
    val epochDay = newYear.toEpochDay()
    check(epochDay == 19763L)
    check(ChineseDate.fromEpochDay(epochDay) == newYear)

    val months = ChineseCalendarEngine.monthsInYear(2023)
    check(months.size == 13) // 2023 has a leap month

    val leapMonth = ChineseCalendarEngine.leapMonth(2023)
        ?: error("2023 must expose leap month 2L")
    println(ChineseFormat.monthTitle(leapMonth, ChineseTextStyle.English))
    println(ChineseFormat.dateLabel(newYear, ChineseTextStyle.English))
}
```

Run the tracked example from the repository root:

```bash
bash ./gradlew :calendar-chinese-native:publishToMavenLocal :calendar-bom:publishToMavenLocal
bash ./gradlew -p tools/consumer-check :jvm-consumer:run
```

The engine exposes the dataset version (`ChineseCalendarEngine.DATASET_VERSION`), year lengths,
month lengths, leap-month lookup and weekday offsets. `ChineseFormat` renders month titles, day
labels and full dates for `ChineseTextStyle.English` or the Chinese styles; the engine itself has no
platform locale dependency.

## Node.js example

A Kotlin/JS consumer declares a Node.js target and an executable binary:

```kotlin
plugins {
    kotlin("multiplatform") version "2.5.0"
}

kotlin {
    js {
        nodejs()
        binaries.executable()
    }
    sourceSets {
        jsMain.dependencies {
            implementation(platform("com.github.mortezasun.android-calendarview:calendar-bom:3.1.1"))
            implementation("com.github.mortezasun.android-calendarview:calendar-chinese-native")
        }
    }
}
```

The same engine calls run under Node.js:

```kotlin
fun main() {
    val date = ChineseDate.of(2024, monthNumber = 1, isLeapMonth = false, dayOfMonth = 1)
    println(date.toEpochDay()) // 19763
    println(ChineseFormat.dateLabel(date, ChineseTextStyle.English))
    println(ChineseCalendarEngine.monthsInYear(2023).size) // 13
}
```

Use the consumer project's own `jsNodeProductionRun` task (it exists once the module declares
`binaries.executable()`). The tracked
[`tools/consumer-check/js-consumer`](../tools/consumer-check/js-consumer/src/jsMain/kotlin/consumer/JsMain.kt)
is the checked-in version of this setup; the publishing workflow resolves it from an isolated Maven
repository, not from project dependencies. The engine artifact is pure Kotlin; it does not load
Compose or a browser DOM under Node.js.

## Solar Hijri and the other engines

`:calendar-solarHijri-native` contains a dependency-free Solar Hijri engine, but the published module
also exposes the Compose-facing `SolarHijriNativeCalendarMonth` and depends on `:library`. Treat it
as a Compose module, not as a headless-only artifact. The Gregorian and Hijri modules are likewise
Compose-facing.

For a background job that needs only Gregorian arithmetic, use the platform's date API directly. The
Chinese engine is the headless product because its table, conversion and formatting code has no
Compose or platform-calendar dependency.

## Limits

- The data range is 1901..2099; outside it the engine throws rather than extrapolating.
- The month table is a development-time generated dataset, not a runtime astronomical calculation.
  Read [the Chinese calendar spec](CHINESE_CALENDAR_SPEC.md) for provenance and the reference policy.
- The engine has no time-zone parameter: an epoch day is a civil-date identity, and the host decides
  how a local timestamp maps to a civil day.
- Apple, Windows and Linux ARM runtime execution is not implied by a JVM or Node test; see
  [COMPATIBILITY.md](COMPATIBILITY.md).
