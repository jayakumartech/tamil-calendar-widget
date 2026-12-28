# Changelog

## v7.1 (2026-12-28) — `versionCode = 19`

### Bug Fixes
- **2027 Festival Date Fixes** (verified against Tamil Nadu Government Gazette Extraordinary No. 437 / G.O. Ms. No. 613 dated 6 Oct 2026, DrikPanchang Chennai 2027, and Vedic Ephemeris 2027):
  - **ஆடிப் பெருக்கு (Aadi Perukku):** `17 Aug 2027` → **`03 Aug 2027` (`ஆடி 18`)**
  - **ஆயுத பூஜை (Ayutha Pooja):** `10 Oct 2027` → **`08 Oct 2027` (TN Govt Holiday)**; notes Chennai Panchangam observance on `09 Oct 2027`
  - **விஜயதசமி (Vijayadashami):** `11 Oct 2027` → **`09 Oct 2027`**
  - **தீபாவளி (Deepavali):** `29 Oct 2027` → **`28 Oct 2027` (`ஐப்பசி 11`)**
- Added all **22 official TN G.O. Ms. No. 613 public holidays** for 2027 plus **1 Apr bank-only annual closing** note.
- Preserved previously correct dates (`தைப் பொங்கல்` 15 Jan 2027, `தைப்பூசம்` 22 Jan 2027).
- **Strict Year Separation:** `FestivalData.getAllEvents2027()` no longer mixes 2028 records into 2027; `2028` per-date lookups remain available separately.
- **Multi-event support:** `FestivalData.getEventsForDate()` returns all events sharing a date (e.g., 14 Apr 2027 Tamil New Year + Dr. Ambedkar Jayanti; 15 Aug 2027 Independence Day + Milad-un-Nabi).
- **Single Source of Truth:** Removed duplicate outdated `FESTIVAL_DATES` and `MUHURTHAM_DATES` arrays from `PanchangamData.java` and removed synthetic fallback dates for upcoming festivals/Muhurthams.
- **Honest Approximations:** Sunrise/sunset, lunar paksham, viratham lunar days, and Nokku Naal cycle are explicitly labeled approximate offline references.

### New Features
- **Accurate 2027 Tamil Solar Date Engine (`TamilDateEngine.java`):** Verified Tamil month boundaries (16 Dec 2026 – 31 Dec 2027, Lahiri ayanamsa, Chennai sunset rule, IST), Tamil year (`பராபவ` / `பிலவங்க`), Thiruvalluvar year (`2057` / `2058`), and explicit unsupported-year handling (never silently repeats 2027).
- **Dual English + Tamil Primary Monthly Calendar:** Each cell displays Gregorian day + Tamil month/day beneath it + distinct accessible markers (`●` festival/holiday, `★` Valarpirai, `◇` Theipirai, `✎` note) + TalkBack descriptions.
- **Calendar Navigation Bar:** `இன்று` (Today), `📅 தேதி` (Go-to-date picker), `தமிழ் மாதம்` (jump to any of the 12 Tamil months in 2027), `இருமொழி / தமிழ் / Eng` display mode toggle, and `12 / ௧௨` Tamil numerals toggle.
- **Per-Date Personal Notes (`NotesHelper.java`):** Add notes/tasks directly from the selected-day detail card; `✎` indicator appears in the monthly grid.
- **Festival & Holiday Search:** Added `🏛️ அரசு விடுமுறை` filter and live text search (`et_event_search`), rendering actual event years and holiday vs observance notes.
- **Expense Tracker & Local Backup (`BackupHelper.java`):** Added monthly budget progress, SAF CSV Export, and versioned local JSON Backup/Restore with unencrypted warning and restore preview confirmation.
- **City Presets:** Added `கள்ளக்குறிச்சி` (Kallakurichi) and `பெரம்பலூர்` (Perambalur).
- **Reboot / Update Resilience (`BootReceiver.java`):** Restores daily morning alert and refreshes all home screen widgets after reboot or app update (`DATE_CHANGED` & `TIMEZONE_CHANGED` added to countdown widget).

## v7.0 (2026-12-26) — `versionCode = 18`
- 10-Porutham checker, monthly Expense Tracker, 2028 festival reference records, and 3rd Countdown Widget (2×1).
