# Hijri conventions

The Hijri engine separates **rendering** from the **date method**. `HijriDateProvider` maps an
absolute epoch day to a `HijriDate` and back, so a host can choose a convention without changing the
month grid, selection or navigation code.

## The three built-in options

| Provider | Convention | Use it when |
|----------|-----------|-------------|
| `UmmAlQuraHijriDateProvider` (default) | The platform Umm al-Qura chronology on Android and iOS | You want the calendar most Saudi/Gulf users see and the platform's official dates |
| `OffsetHijriDateProvider(offsetDays)` | Umm al-Qura shifted by a whole number of days | A community has declared a monthly adjustment relative to Umm al-Qura |
| `TabularHijriDateProvider` | Deterministic arithmetic (tabular) Islamic calendar | You need repeatable dates independent of the platform, or a civil-calendar baseline |

All three round-trip their own dates. The provider is passed through month data, week data,
`HijriCalendarMonth`, and the provider-aware `HijriMonthState` / `rememberHijriMonthState`.

## Tabular Hijri

`TabularHijriDateProvider` implements the 16-based 30-year cycle associated with al-Fazari and
al-Khwarizmi, the convention also used by CLDR's `islamic-civil` calendar type:

- epoch: 1 Muharram 1 AH = 19 July 622, proleptic Gregorian (16 July 622 Julian, JDN 1948440);
- leap years in each 30-year cycle: 2, 5, 7, 10, 13, 16, 18, 21, 24, 26 and 29;
- leap years have 355 days, other years 354; months alternate 30 and 29 days, and Dhu al-Hijjah has
  30 days in a leap year.

`isLeapYear(year)` and `lengthOfMonth(year, month)` expose the rule, and `epochDayFor` rejects a day
that does not exist in the requested month.

This is a **convention, not moon sighting and not Umm al-Qura**. It can differ by one day. For
example, 1 Muharram 1446 is 2024-07-08 in the tabular calendar, while Umm al-Qura places it on
2024-07-07. 1 Ramadan 1445 is 2024-03-11 in both this convention and Umm al-Qura, but that agreement
is not guaranteed.

## Choosing and plugging a provider

```kotlin
val provider = TabularHijriDateProvider

val state = rememberHijriMonthState(
    initialMonth = HijriDate(1445, 9, 1),
    dateProvider = provider,
)

HijriCalendarMonth(
    month = state.visibleMonth,
    selection = selection,
    onDateClick = state::onDayClick,
    dateProvider = provider,
)
```

For a community that follows a published sighting table, implement `HijriDateProvider` directly and
forward the table's month starts. Keep the provider deterministic and round-trip its own dates; the
engine assumes `dateForEpochDay(epochDayFor(date)) == date`.

## What the library does not claim

- No provider is a religious authority or a substitute for a local announcement.
- The tabular provider is not a country's official calendar and does not model time zones; an epoch
  day is a civil-date identity, and the host decides how a local timestamp maps to a civil day.
- The default provider is platform-defined; it can change with the platform's calendar data. Pin a
  custom provider if your product needs a stable date across OS updates.
