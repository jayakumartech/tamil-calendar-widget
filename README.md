# Tamil Calendar Widget (`com.jayakumartech.tamilrasiwidget`)

Offline-first native Android (Java/XML, zero third-party dependencies) Tamil Calendar, Panchangam, Rasi Palan, Suba Muhurtham, and Personal Utility app with 3 home screen widgets.

## Current Local Version
- **Version:** `v7.1` (`versionCode = 19`)
- **Package ID:** `com.jayakumartech.tamilrasiwidget`
- **minSdk / targetSdk / compileSdk:** `26 / 35 / 35`

## Key Features
- **Dual English + Tamil Primary Monthly Calendar** powered by `TamilDateEngine` (verified 2027 Tamil solar boundaries, Lahiri ayanamsa, Chennai sunset rule, IST).
  - Supports `Dual`, `Tamil-focused`, and `Gregorian-focused` display modes.
  - Optional Tamil numerals (`௧௨௩`).
  - Today, Go-to-Date, and Tamil-month-jump navigation.
  - Distinct accessible markers (`●`, `★`, `◇`, `✎`) and TalkBack descriptions.
- **Verified 2027 Holidays & Festivals (`FestivalData.java`)**
  - All 22 official Tamil Nadu Government holidays (G.O. Ms. No. 613, Gazette Extraordinary No. 437, 6 Oct 2026) + 1 Apr bank-only annual closing note.
  - Distinguishes official holidays from Panchangam observance dates (e.g., Ayutha Pooja 08 Oct holiday vs 09 Oct observance).
  - Strict year separation (2027 vs 2028), multi-event date support, live search, and holiday category filter.
- **3 Home Screen Widgets** (component IDs preserved for in-place updates):
  1. `TamilRasiWidgetProvider` — Daily Tamil Calendar, live clock, Panchangam, battery %, weather badge & Rasi Palan.
  2. `MuhurthamCalendarWidgetProvider` — 2027 Suba Muhurtham calendar (circled Valarpirai & plain Theipirai) with independent theme/language.
  3. `CountdownWidgetProvider` — Compact 2×1 custom countdown widget.
- **Everyday Utilities**
  - Per-date Personal Notes (`NotesHelper`), Reminders (`ReminderHelper`), Daily Morning Alert (`DailyAlertReceiver`), Reboot/Update receiver (`BootReceiver`).
  - 10-Porutham Checker, Age & Date-Difference Calculators, Expense Tracker with monthly budget & SAF CSV export.
  - Versioned Local JSON Backup & Restore (`BackupHelper`) with unencrypted export warning & preview confirmation.

## Data Sources & Limitations
- **Tamil Solar Boundaries (16 Dec 2026 – 31 Dec 2027):** Vedic Ephemeris 2027 sidereal Sankranti tables (Lahiri ayanamsa, Chennai sunset rule, IST) & DrikPanchang Chennai 2027. Years outside this verified range return `verified = false` instead of repeating 2027 data.
- **2027 Public Holidays:** Tamil Nadu Government Gazette Extraordinary No. 437 (G.O. Ms. No. 613, 6 Oct 2026).
- **Approximations:** Sunrise/sunset, lunar paksham, viratham lunar days, and Nokku Naal cycle are offline approximate reference values — verify auspicious ceremonies with a local Panchangam.

## Build & Verify
```bash
# Run pure-Java regression tests
mkdir -p /tmp/ytc_test
javac -encoding UTF-8 -d /tmp/ytc_test \
  app/src/main/java/com/jayakumartech/tamilrasiwidget/TamilDateEngine.java \
  app/src/main/java/com/jayakumartech/tamilrasiwidget/Muhurtham2027Data.java \
  app/src/main/java/com/jayakumartech/tamilrasiwidget/FestivalData.java \
  tests/CalendarRegressionTest.java
java -cp /tmp/ytc_test CalendarRegressionTest

# Build signed Release APK
gradle assembleRelease --no-daemon
```
