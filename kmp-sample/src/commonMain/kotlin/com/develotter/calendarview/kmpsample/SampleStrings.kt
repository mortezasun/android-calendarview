package com.develotter.calendarview.kmpsample

import com.develotter.calendarview.enums.TypeSelectDay
import com.develotter.calendarview.locale.CalendarLocale

/**
 * Localized labels of the sample shell. Screen contents come from the library engines, which
 * receive the same [CalendarLocale]. Every label has an English, German, Persian and Arabic
 * variant; `SampleStringsParityTest` checks that the four catalogs stay in sync.
 */
internal object SampleStrings {
    fun appTitle(language: CalendarLocale): String = "CalendarView"

    fun menu(language: CalendarLocale): String =
        pick(language, en = "Menu", de = "Menü", fa = "منو", ar = "القائمة")

    fun close(language: CalendarLocale): String =
        pick(language, en = "Close", de = "Schließen", fa = "بستن", ar = "إغلاق")

    fun jumpToMonth(language: CalendarLocale): String =
        pick(language, en = "Jump to month", de = "Zum Monat springen", fa = "پرش به ماه", ar = "الانتقال إلى الشهر")

    fun previousYear(language: CalendarLocale): String =
        pick(language, en = "Previous year", de = "Vorheriges Jahr", fa = "سال قبل", ar = "السنة السابقة")

    fun nextYear(language: CalendarLocale): String =
        pick(language, en = "Next year", de = "Nächstes Jahr", fa = "سال بعد", ar = "السنة التالية")

    fun previousMonth(language: CalendarLocale): String =
        pick(language, en = "Previous month", de = "Vorheriger Monat", fa = "ماه قبل", ar = "الشهر السابق")

    fun nextMonth(language: CalendarLocale): String =
        pick(language, en = "Next month", de = "Nächster Monat", fa = "ماه بعد", ar = "الشهر التالي")

    fun heatmapLevel(language: CalendarLocale, level: Int): String = pick(
        language,
        en = "Level $level",
        de = "Stufe $level",
        fa = "سطح $level",
        ar = "المستوى $level",
    )

    fun pageTitle(page: DemoPage, language: CalendarLocale): String = when (page) {
        DemoPage.Home -> pick(language, "Home", "Start", "خانه", "الرئيسية")
        DemoPage.Booking -> pick(language, "Booking", "Buchung", "رزرو", "الحجز")
        DemoPage.Calendars -> pick(language, "Calendars", "Kalender", "تقویم‌ها", "التقاويم")
        DemoPage.Playground -> pick(language, "Playground", "Spielwiese", "زمین بازی", "الملعب")
        DemoPage.Heatmaps -> pick(language, "Heatmaps", "Heatmaps", "نقشه حرارتی", "الخرائط الحرارية")
        DemoPage.Settings -> pick(language, "Settings", "Einstellungen", "تنظیمات", "الإعدادات")
    }

    fun languageLabel(language: CalendarLocale): String =
        pick(language, en = "Language", de = "Sprache", fa = "زبان", ar = "اللغة")

    /** Endonym of [value]; the same in every UI language. */
    fun languageName(value: CalendarLocale): String = when (value.language) {
        "de" -> "Deutsch"
        "fa" -> "فارسی"
        "ar" -> "العربية"
        else -> "English"
    }

    fun themeLabel(language: CalendarLocale): String =
        pick(language, en = "Theme", de = "Design", fa = "پوسته", ar = "المظهر")

    fun themeModeName(mode: AppThemeMode, language: CalendarLocale): String = when (mode) {
        AppThemeMode.System -> pick(language, "System", "System", "سیستم", "النظام")
        AppThemeMode.Light -> pick(language, "Light", "Hell", "روشن", "فاتح")
        AppThemeMode.Dark -> pick(language, "Dark", "Dunkel", "تیره", "داكن")
    }

    fun paletteLabel(language: CalendarLocale): String =
        pick(language, en = "Accent", de = "Akzentfarbe", fa = "رنگ تأکیدی", ar = "لون التمييز")

    fun paletteName(palette: AppThemePalette, language: CalendarLocale): String = when (palette) {
        AppThemePalette.Blue -> pick(language, "Blue", "Blau", "آبی", "أزرق")
        AppThemePalette.Green -> pick(language, "Green", "Grün", "سبز", "أخضر")
        AppThemePalette.Amber -> pick(language, "Amber", "Bernstein", "کهربایی", "كهرماني")
    }

    fun todayAcrossCalendars(language: CalendarLocale): String = pick(
        language,
        en = "Today across all calendars",
        de = "Heute in allen Kalendern",
        fa = "امروز در همه تقویم‌ها",
        ar = "اليوم في جميع التقاويم",
    )

    fun homeTagline(language: CalendarLocale): String = pick(
        language,
        en = "Gregorian, Hijri, Solar Hijri and Chinese calendars in one shared Compose demo.",
        de = "Gregorianische, Hidschri-, Solar-Hidschri- und chinesische Kalender in einer gemeinsamen Compose-Demo.",
        fa = "تقویم‌های میلادی، هجری قمری، هجری شمسی و چینی در یک دموی مشترک کامپوز.",
        ar = "تقاويم ميلادية وهجرية وشمسية وصينية في عرض تجريبي مشترك واحد.",
    )

    fun exploreLibrary(language: CalendarLocale): String = pick(
        language,
        en = "Explore the library",
        de = "Die Bibliothek erkunden",
        fa = "کاوش در کتابخانه",
        ar = "استكشاف المكتبة",
    )

    fun exploreLibraryBody(language: CalendarLocale): String = pick(
        language,
        en = "Compare calendar systems, try date selection and explore activity heatmaps.",
        de = "Vergleiche Kalendersysteme, teste die Datumsauswahl und sieh dir Aktivitäts-Heatmaps an.",
        fa = "تقویم‌ها را مقایسه کنید، انتخاب تاریخ را امتحان کنید و نقشه‌های فعالیت را ببینید.",
        ar = "قارن بين أنظمة التقويم، وجرّب اختيار التاريخ، واستكشف خرائط النشاط.",
    )

    fun calendarName(calendar: DemoCalendar, language: CalendarLocale): String = when (calendar) {
        DemoCalendar.Gregorian -> pick(language, "Gregorian", "Gregorianisch", "میلادی", "الميلادي")
        DemoCalendar.Hijri -> pick(language, "Hijri", "Hidschri", "هجری قمری", "الهجري القمري")
        DemoCalendar.SolarHijri ->
            pick(language, "Solar Hijri", "Solarer Hidschri", "هجری شمسی", "الهجري الشمسي")

        DemoCalendar.SolarHijriNative -> pick(
            language,
            en = "Solar Hijri Native",
            de = "Solarer Hidschri (nativ)",
            fa = "هجری شمسی بومی",
            ar = "الهجري الشمسي الأصلي",
        )

        DemoCalendar.Chinese -> pick(language, "Chinese", "Chinesisch", "چینی", "الصيني")
    }

    fun calendarLabel(language: CalendarLocale): String =
        pick(language, en = "Calendar", de = "Kalender", fa = "تقویم", ar = "التقويم")

    fun primaryCalendar(language: CalendarLocale): String =
        pick(language, en = "Primary calendar", de = "Primärer Kalender", fa = "تقویم اصلی", ar = "التقويم الأساسي")

    fun secondaryCalendar(language: CalendarLocale): String =
        pick(language, en = "Secondary calendar", de = "Sekundärer Kalender", fa = "تقویم دوم", ar = "التقويم الثانوي")

    fun none(language: CalendarLocale): String =
        pick(language, en = "None", de = "Keine", fa = "هیچ‌کدام", ar = "لا شيء")

    fun view(language: CalendarLocale): String =
        pick(language, en = "View", de = "Ansicht", fa = "نما", ar = "العرض")

    fun firstDay(language: CalendarLocale): String =
        pick(language, en = "First day", de = "Erster Wochentag", fa = "روز اول هفته", ar = "أول يوم في الأسبوع")

    fun firstDayHint(language: CalendarLocale): String = pick(
        language,
        en = "Each calendar uses its own default first day",
        de = "Jeder Kalender nutzt seinen eigenen ersten Wochentag",
        fa = "هر تقویم روز اول هفته خود را دارد",
        ar = "يستخدم كل تقويم أول يوم افتراضي خاص به",
    )

    fun firstDayName(day: DemoFirstDayOfWeek, language: CalendarLocale): String = when (day) {
        DemoFirstDayOfWeek.CalendarDefault ->
            pick(language, "Calendar default", "Kalenderstandard", "پیش‌فرض تقویم", "الافتراضي في التقويم")

        DemoFirstDayOfWeek.Monday -> pick(language, "Monday", "Montag", "دوشنبه", "الاثنين")
        DemoFirstDayOfWeek.Tuesday -> pick(language, "Tuesday", "Dienstag", "سه‌شنبه", "الثلاثاء")
        DemoFirstDayOfWeek.Wednesday -> pick(language, "Wednesday", "Mittwoch", "چهارشنبه", "الأربعاء")
        DemoFirstDayOfWeek.Thursday -> pick(language, "Thursday", "Donnerstag", "پنجشنبه", "الخميس")
        DemoFirstDayOfWeek.Friday -> pick(language, "Friday", "Freitag", "جمعه", "الجمعة")
        DemoFirstDayOfWeek.Saturday -> pick(language, "Saturday", "Samstag", "شنبه", "السبت")
        DemoFirstDayOfWeek.Sunday -> pick(language, "Sunday", "Sonntag", "یکشنبه", "الأحد")
    }

    fun hijriDayOffset(language: CalendarLocale): String = pick(
        language,
        en = "Hijri day offset",
        de = "Hidschri-Tagesversatz",
        fa = "اختلاف روز هجری قمری",
        ar = "إزاحة أيام الهجري القمري",
    )

    fun chineseScript(language: CalendarLocale): String = pick(
        language,
        en = "Chinese script",
        de = "Chinesische Schrift",
        fa = "خط چینی",
        ar = "النص الصيني",
    )

    fun showLeapMonth(language: CalendarLocale): String = pick(
        language,
        en = "Show leap month 2 of 2023",
        de = "Schaltmonat 2 im Jahr 2023 zeigen",
        fa = "نمایش ماه کبیسه ۲ سال ۲۰۲۳",
        ar = "عرض الشهر الكبيس ٢ لعام ٢٠٢٣",
    )

    fun selectedDate(language: CalendarLocale): String =
        pick(language, en = "Selected date", de = "Ausgewähltes Datum", fa = "تاریخ انتخاب‌شده", ar = "التاريخ المحدد")

    fun outOfRange(language: CalendarLocale): String =
        pick(language, en = "Out of range", de = "Außerhalb des Bereichs", fa = "خارج از محدوده", ar = "خارج النطاق")

    fun calendarViewName(view: DemoCalendarView, language: CalendarLocale): String = when (view) {
        DemoCalendarView.Month -> pick(language, "Month", "Monat", "ماه", "شهر")
        DemoCalendarView.Week -> pick(language, "Week", "Woche", "هفته", "أسبوع")
        DemoCalendarView.Agenda -> pick(language, "Agenda", "Terminliste", "برنامه", "جدول الأعمال")
    }

    fun chineseScriptName(script: DemoChineseScript, language: CalendarLocale): String = when (script) {
        DemoChineseScript.Simplified -> pick(language, "Simplified", "Vereinfacht", "ساده‌شده", "مبسط")
        DemoChineseScript.Traditional -> pick(language, "Traditional", "Traditionell", "سنتی", "تقليدي")
        DemoChineseScript.Pinyin -> pick(language, "Pinyin", "Pinyin-Lautschrift", "پینیین", "بينيين")
        DemoChineseScript.Numeric -> pick(language, "Numeric", "Numerisch", "عددی", "رقمي")
    }

    fun layout(language: CalendarLocale): String =
        pick(language, en = "Layout", de = "Anordnung", fa = "چیدمان", ar = "التخطيط")

    fun selection(language: CalendarLocale): String =
        pick(language, en = "Selection", de = "Auswahl", fa = "حالت انتخاب", ar = "وضع الاختيار")

    fun selectionModeName(mode: TypeSelectDay, language: CalendarLocale): String = when (mode) {
        TypeSelectDay.None -> none(language)
        TypeSelectDay.Single -> pick(language, "Single", "Einzeln", "تکی", "مفرد")
        TypeSelectDay.Multiple -> pick(language, "Multiple", "Mehrfach", "چندگانه", "متعدد")
        TypeSelectDay.Range -> pick(language, "Range", "Bereich", "بازه", "نطاق")
    }

    fun rtl(language: CalendarLocale): String =
        pick(language, en = "RTL", de = "Rechts nach links", fa = "راست‌به‌چپ", ar = "من اليمين إلى اليسار")

    fun markers(language: CalendarLocale): String =
        pick(language, en = "Markers", de = "Markierungen", fa = "نشانه‌ها", ar = "العلامات")

    fun customStyle(language: CalendarLocale): String =
        pick(language, en = "Custom style", de = "Eigener Stil", fa = "سبک سفارشی", ar = "نمط مخصص")

    fun restrictDates(language: CalendarLocale): String =
        pick(language, en = "Restrict dates", de = "Daten einschränken", fa = "محدود کردن تاریخ‌ها", ar = "تقييد التواريخ")

    fun previewDialog(language: CalendarLocale): String =
        pick(language, en = "Preview dialog", de = "Dialogvorschau", fa = "پیش‌نمایش پنجره", ar = "معاينة النافذة")

    fun calendarPreview(language: CalendarLocale): String =
        pick(language, en = "Calendar preview", de = "Kalendervorschau", fa = "پیش‌نمایش تقویم", ar = "معاينة التقويم")

    fun monthLayoutName(layout: DemoMonthLayout, language: CalendarLocale): String = when (layout) {
        DemoMonthLayout.Single -> pick(language, "Single month", "Einzelner Monat", "یک ماه", "شهر واحد")
        DemoMonthLayout.VerticalList ->
            pick(language, "Vertical list", "Vertikale Liste", "فهرست عمودی", "قائمة رأسية")

        DemoMonthLayout.HorizontalList ->
            pick(language, "Horizontal list", "Horizontale Liste", "فهرست افقی", "قائمة أفقية")

        DemoMonthLayout.HorizontalPager ->
            pick(language, "Horizontal pager", "Horizontaler Pager", "صفحه‌گرد افقی", "متصفح أفقي")

        DemoMonthLayout.VerticalPager ->
            pick(language, "Vertical pager", "Vertikaler Pager", "صفحه‌گرد عمودی", "متصفح رأسي")

        DemoMonthLayout.AdaptiveColumns ->
            pick(language, "Adaptive columns", "Adaptive Spalten", "ستون‌های سازگار", "أعمدة متكيفة")
    }

    fun dataset(language: CalendarLocale): String =
        pick(language, en = "Dataset", de = "Datensatz", fa = "مجموعه داده", ar = "مجموعة البيانات")

    fun orientation(language: CalendarLocale): String =
        pick(language, en = "Orientation", de = "Ausrichtung", fa = "جهت", ar = "الاتجاه")

    fun palette(language: CalendarLocale): String =
        pick(language, en = "Palette", de = "Farbschema", fa = "رنگ‌ها", ar = "لوحة الألوان")

    fun cells(language: CalendarLocale): String =
        pick(language, en = "Cells", de = "Zellen", fa = "خانه‌ها", ar = "الخلايا")

    fun heatmapOrientationName(
        orientation: DemoHeatmapOrientation,
        language: CalendarLocale,
    ): String = when (orientation) {
        DemoHeatmapOrientation.WeeksAsColumns -> pick(
            language,
            en = "Weeks as columns",
            de = "Wochen als Spalten",
            fa = "هفته‌ها به‌صورت ستون",
            ar = "الأسابيع كأعمدة",
        )

        DemoHeatmapOrientation.WeeksAsRows -> pick(
            language,
            en = "Weeks as rows",
            de = "Wochen als Zeilen",
            fa = "هفته‌ها به‌صورت سطر",
            ar = "الأسابيع كصفوف",
        )
    }

    fun heatmapCellName(cells: DemoHeatmapCells, language: CalendarLocale): String = when (cells) {
        DemoHeatmapCells.Square -> pick(language, "Square", "Eckig", "مربع", "مربع")
        DemoHeatmapCells.Rounded -> pick(language, "Rounded", "Abgerundet", "گرد", "دائري")
    }

    fun selectCellHint(language: CalendarLocale): String = pick(
        language,
        en = "Select a cell to inspect its activity.",
        de = "Zelle auswählen, um die Aktivität zu sehen.",
        fa = "برای دیدن فعالیت، یک خانه را انتخاب کنید.",
        ar = "حدد خلية لعرض النشاط.",
    )

    fun activityDetails(label: String, percent: Int, language: CalendarLocale): String = when (language.language) {
        "de" -> "$label · $percent % Aktivität"
        "fa" -> "$label · $percent٪ فعالیت"
        "ar" -> "$label · نشاط $percent٪"
        else -> "$label · $percent% activity"
    }

    fun reminder(language: CalendarLocale): String =
        pick(language, en = "Reminder", de = "Erinnerung", fa = "یادآور", ar = "تذكير")

    fun unsupportedMonth(calendar: String, language: CalendarLocale): String = pick(
        language,
        en = "Unsupported month: $calendar",
        de = "Nicht unterstützter Monat: $calendar",
        fa = "ماه پشتیبانی‌نشده: $calendar",
        ar = "شهر غير مدعوم: $calendar",
    )

    fun weekOutOfRange(calendar: String, language: CalendarLocale): String = pick(
        language,
        en = "This week is outside the supported range ($calendar).",
        de = "Diese Woche liegt außerhalb des unterstützten Bereichs ($calendar).",
        fa = "این هفته خارج از محدوده پشتیبانی‌شده ($calendar) است.",
        ar = "هذا الأسبوع خارج النطاق المدعوم ($calendar).",
    )

    fun monthOutOfRange(calendar: String, language: CalendarLocale): String = pick(
        language,
        en = "This month is outside the supported range ($calendar).",
        de = "Dieser Monat liegt außerhalb des unterstützten Bereichs ($calendar).",
        fa = "این ماه خارج از محدوده پشتیبانی‌شده ($calendar) است.",
        ar = "هذا الشهر خارج النطاق المدعوم ($calendar).",
    )

    fun yearOutOfRange(calendar: String, language: CalendarLocale): String = pick(
        language,
        en = "The heatmap year is outside the supported range ($calendar).",
        de = "Das Heatmap-Jahr liegt außerhalb des unterstützten Bereichs ($calendar).",
        fa = "سال نقشه حرارتی خارج از محدوده پشتیبانی‌شده ($calendar) است.",
        ar = "سنة الخريطة الحرارية خارج النطاق المدعوم ($calendar).",
    )

    fun bookingTitle(language: CalendarLocale): String = pick(
        language,
        en = "Booking reference",
        de = "Buchungsreferenz",
        fa = "مرجع رزرو",
        ar = "مرجع الحجز",
    )

    fun bookingOpen(language: CalendarLocale): String = pick(
        language,
        en = "Open booking reference",
        de = "Buchungsreferenz öffnen",
        fa = "باز کردن مرجع رزرو",
        ar = "فتح مرجع الحجز",
    )

    fun bookingHomeBody(language: CalendarLocale): String = pick(
        language,
        en = "Pick a stay range, open the check-in entry and switch to Solar Hijri while keeping your dates.",
        de = "Wähle einen Aufenthaltszeitraum, öffne den Anreise-Eintrag und wechsle zu Solar Hijri, ohne deine Daten zu verlieren.",
        fa = "یک بازه اقامت انتخاب کنید، ورودی ورود را باز کنید و تقویم را به هجری شمسی تغییر دهید بدون از دست دادن تاریخ‌ها.",
        ar = "اختر فترة إقامة، وافتح بند تسجيل الوصول، وبدّل إلى الهجري الشمسي مع الحفاظ على تواريخك.",
    )

    fun bookingReferenceDate(language: CalendarLocale): String = pick(
        language,
        en = "Reference date",
        de = "Referenzdatum",
        fa = "تاریخ مرجع",
        ar = "تاريخ المرجع",
    )

    fun bookingToday(language: CalendarLocale): String = pick(
        language,
        en = "Today",
        de = "Heute",
        fa = "امروز",
        ar = "اليوم",
    )

    fun bookingSelected(language: CalendarLocale): String = pick(
        language,
        en = "Selected",
        de = "Ausgewählt",
        fa = "انتخاب‌شده",
        ar = "المحدد",
    )

    fun bookingAnchor(language: CalendarLocale): String = pick(
        language,
        en = "Anchor",
        de = "Anker",
        fa = "لنگر",
        ar = "المرساة",
    )

    fun bookingVisibleWindow(language: CalendarLocale): String = pick(
        language,
        en = "Visible window",
        de = "Sichtbares Fenster",
        fa = "پنجره نمایان",
        ar = "النافذة المرئية",
    )

    fun bookingPrefetched(language: CalendarLocale): String = pick(
        language,
        en = "Prefetched window",
        de = "Vorab geladenes Fenster",
        fa = "پنجره پیش‌واکشی‌شده",
        ar = "النافذة المحمّلة مسبقًا",
    )

    fun bookingLoading(language: CalendarLocale): String = pick(
        language,
        en = "Loading",
        de = "Wird geladen",
        fa = "در حال بارگذاری",
        ar = "جارٍ التحميل",
    )

    fun bookingRangeRuleLabel(language: CalendarLocale): String = pick(
        language,
        en = "Range rule",
        de = "Bereichsregel",
        fa = "قاعده بازه",
        ar = "قاعدة النطاق",
    )

    fun bookingRangeRule(language: CalendarLocale): String = pick(
        language,
        en = "Minimum stay: two nights.",
        de = "Mindestaufenthalt: zwei Nächte.",
        fa = "حداقل اقامت: دو شب.",
        ar = "الحد الأدنى للإقامة: ليلتان.",
    )

    fun bookingSoldOut(language: CalendarLocale): String = pick(
        language,
        en = "Sold out",
        de = "Ausverkauft",
        fa = "فروش رفته",
        ar = "نفدت التذاكر",
    )

    fun bookingCheckIn(language: CalendarLocale): String = pick(
        language,
        en = "Check-in",
        de = "Anreise",
        fa = "ورود",
        ar = "تسجيل الوصول",
    )

    fun bookingNoAgenda(language: CalendarLocale): String = pick(
        language,
        en = "No agenda entries for this month.",
        de = "Keine Termine in diesem Monat.",
        fa = "برای این ماه موردی در برنامه نیست.",
        ar = "لا توجد بنود في جدول أعمال هذا الشهر.",
    )

    private fun pick(
        language: CalendarLocale,
        en: String,
        de: String,
        fa: String,
        ar: String,
    ): String = when (language.language) {
        "de" -> de
        "fa" -> fa
        "ar" -> ar
        else -> en
    }
}
