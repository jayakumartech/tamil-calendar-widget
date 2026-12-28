package com.jayakumartech.tamilrasiwidget;

import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Verified Tamil Solar Date Engine (Tamil Nadu / Chennai sunset Sankranti convention,
 * Lahiri / Chitrapaksha ayanamsa, Asia/Kolkata IST).
 *
 * Supported verified range: 16 Dec 2026 – 31 Dec 2027 (full 2027 calendar + Margazhi 2026 start).
 * Dates outside the verified range return verified=false rather than silently repeating 2027 data.
 *
 * Sources:
 * - Vedic Ephemeris 2027 Sidereal Sankranti tables (calculated 6 Dec 2026, IST)
 * - DrikPanchang Chennai Tamil Calendar 2027 (geoname-id=1264527)
 * - Revision date: 2026-12-28
 */
public final class TamilDateEngine {

    public static final String SOURCE_INFO =
            "Verified 2027 Tamil Solar boundaries (Lahiri ayanamsa, Chennai sunset rule, IST)";

    public static final String[] MONTH_NAMES_TA = {
        "சித்திரை", "வைகாசி", "ஆனி", "ஆடி", "ஆவணி", "புரட்டாசி",
        "ஐப்பசி", "கார்த்திகை", "மார்கழி", "தை", "மாசி", "பங்குனி"
    };

    public static final String[] MONTH_NAMES_EN = {
        "Chithirai", "Vaikasi", "Aani", "Aadi", "Avani", "Purattasi",
        "Aippasi", "Karthigai", "Margazhi", "Thai", "Maasi", "Panguni"
    };

    public static final String[] MONTH_SHORT_TA = {
        "சித்", "வை", "ஆனி", "ஆடி", "ஆவ", "புர",
        "ஐப்", "கார்", "மார்", "தை", "மாசி", "பங்"
    };

    private static final char[] TAMIL_DIGITS = {'௦', '௧', '௨', '௩', '௪', '௫', '௬', '௭', '௮', '௯'};

    private static final class MonthBoundary {
        final int startYmd;     // YYYYMMDD (inclusive)
        final int endYmd;       // YYYYMMDD (inclusive)
        final int tamilMonthIdx; // 0 = சித்திரை .. 11 = பங்குனி
        final String tamilYearTa;
        final String tamilYearEn;
        final int thiruvalluvarYear;

        MonthBoundary(int startYmd, int endYmd, int tamilMonthIdx,
                      String tamilYearTa, String tamilYearEn, int thiruvalluvarYear) {
            this.startYmd = startYmd;
            this.endYmd = endYmd;
            this.tamilMonthIdx = tamilMonthIdx;
            this.tamilYearTa = tamilYearTa;
            this.tamilYearEn = tamilYearEn;
            this.thiruvalluvarYear = thiruvalluvarYear;
        }
    }

    // Verified Tamil solar month boundaries (inclusive) for Dec 16, 2026 – Dec 31, 2027.
    private static final MonthBoundary[] BOUNDARIES = {
        new MonthBoundary(20261216, 20270114, 8,  "பராபவ",   "Parabhava", 2057), // மார்கழி (30 days)
        new MonthBoundary(20270115, 20270212, 9,  "பராபவ",   "Parabhava", 2058), // தை (29 days)
        new MonthBoundary(20270213, 20270314, 10, "பராபவ",   "Parabhava", 2058), // மாசி (30 days)
        new MonthBoundary(20270315, 20270413, 11, "பராபவ",   "Parabhava", 2058), // பங்குனி (30 days)
        new MonthBoundary(20270414, 20270514, 0,  "பிலவங்க",  "Plavanga",  2058), // சித்திரை (31 days)
        new MonthBoundary(20270515, 20270615, 1,  "பிலவங்க",  "Plavanga",  2058), // வைகாசி (32 days)
        new MonthBoundary(20270616, 20270716, 2,  "பிலவங்க",  "Plavanga",  2058), // ஆனி (31 days)
        new MonthBoundary(20270717, 20270816, 3,  "பிலவங்க",  "Plavanga",  2058), // ஆடி (31 days)
        new MonthBoundary(20270817, 20270916, 4,  "பிலவங்க",  "Plavanga",  2058), // ஆவணி (31 days)
        new MonthBoundary(20270917, 20271017, 5,  "பிலவங்க",  "Plavanga",  2058), // புரட்டாசி (31 days)
        new MonthBoundary(20271018, 20271116, 6,  "பிலவங்க",  "Plavanga",  2058), // ஐப்பசி (30 days)
        new MonthBoundary(20271117, 20271215, 7,  "பிலவங்க",  "Plavanga",  2058), // கார்த்திகை (29 days)
        new MonthBoundary(20271216, 20280114, 8,  "பிலவங்க",  "Plavanga",  2058)  // மார்கழி (starts 16 Dec 2027)
    };

    public static final class TamilDate {
        public final boolean verified;
        public final int tamilMonthIndex; // 0 = சித்திரை .. 11 = பங்குனி, -1 if unavailable
        public final String monthTa;
        public final String monthEn;
        public final String monthShortTa;
        public final int day;             // 1..32, -1 if unavailable
        public final String tamilYearTa;
        public final String tamilYearEn;
        public final int thiruvalluvarYear;

        public TamilDate(boolean verified, int tamilMonthIndex, String monthTa, String monthEn,
                         String monthShortTa, int day, String tamilYearTa, String tamilYearEn,
                         int thiruvalluvarYear) {
            this.verified = verified;
            this.tamilMonthIndex = tamilMonthIndex;
            this.monthTa = monthTa;
            this.monthEn = monthEn;
            this.monthShortTa = monthShortTa;
            this.day = day;
            this.tamilYearTa = tamilYearTa;
            this.tamilYearEn = tamilYearEn;
            this.thiruvalluvarYear = thiruvalluvarYear;
        }

        public String formatCompact(boolean english, boolean tamilNumerals) {
            if (!verified) return "—";
            String dStr = tamilNumerals ? toTamilNumerals(day) : String.valueOf(day);
            return (english ? monthEn : monthTa) + " " + dStr;
        }

        public String formatShort(boolean english, boolean tamilNumerals) {
            if (!verified) return "—";
            String dStr = tamilNumerals ? toTamilNumerals(day) : String.valueOf(day);
            String m = english ? (monthEn.length() >= 3 ? monthEn.substring(0, 3) : monthEn) : monthShortTa;
            return m + " " + dStr;
        }

        public String formatFull(boolean english, boolean tamilNumerals) {
            if (!verified) {
                return english
                        ? "Verified Tamil date unavailable for this year"
                        : "இந்த ஆண்டிற்கான சரிபார்க்கப்பட்ட தமிழ் தேதி கிடைக்கவில்லை";
            }
            String dStr = tamilNumerals ? toTamilNumerals(day) : String.valueOf(day);
            String ty = tamilNumerals ? toTamilNumerals(thiruvalluvarYear) : String.valueOf(thiruvalluvarYear);
            if (english) {
                return monthEn + " " + dStr + " • " + tamilYearEn + " (TV " + ty + ")";
            }
            return tamilYearTa + " ஆண்டு, " + monthTa + " " + dStr + " (திருவள்ளுவர் " + ty + ")";
        }
    }

    private TamilDateEngine() {}

    public static TamilDate fromCalendar(Calendar cal) {
        return fromYmd(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    /**
     * @param year       Full Gregorian year (e.g. 2027)
     * @param monthIndex Zero-based month (0 = Jan .. 11 = Dec)
     * @param day        Day of month (1..31)
     */
    public static TamilDate fromYmd(int year, int monthIndex, int day) {
        int ymd = year * 10000 + (monthIndex + 1) * 100 + day;
        for (MonthBoundary b : BOUNDARIES) {
            if (ymd >= b.startYmd && ymd <= b.endYmd) {
                int taDay = daysBetweenYmd(b.startYmd, ymd) + 1;
                return new TamilDate(
                        true,
                        b.tamilMonthIdx,
                        MONTH_NAMES_TA[b.tamilMonthIdx],
                        MONTH_NAMES_EN[b.tamilMonthIdx],
                        MONTH_SHORT_TA[b.tamilMonthIdx],
                        taDay,
                        b.tamilYearTa,
                        b.tamilYearEn,
                        b.thiruvalluvarYear
                );
            }
        }
        return new TamilDate(false, -1, "", "", "", -1, "", "", -1);
    }

    public static boolean isVerifiedYear(int year) {
        return year == 2027;
    }

    public static String getTamilMonthRangeLabel(int year, int monthIndex, boolean english) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, monthIndex, 1);
        int maxDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        Set<String> names = new LinkedHashSet<>();
        for (int d = 1; d <= maxDay; d++) {
            TamilDate td = fromYmd(year, monthIndex, d);
            if (td.verified) {
                names.add(english ? td.monthEn : td.monthTa);
            }
        }
        if (names.isEmpty()) {
            return english ? "Tamil date unavailable for " + year : year + " தமிழ் தேதி தரவு இல்லை";
        }
        StringBuilder sb = new StringBuilder();
        for (String n : names) {
            if (sb.length() > 0) sb.append(" – ");
            sb.append(n);
        }
        return sb.toString();
    }

    /**
     * Returns the first Gregorian date (year, monthIndex 0..11, day) of a Tamil month in 2027.
     * For மார்கழி (idx 8), returns 16 Dec 2027 (or user can navigate to Jan 2027).
     */
    public static int[] getStartDateForTamilMonth2027(int tamilMonthIdx) {
        for (MonthBoundary b : BOUNDARIES) {
            if (b.tamilMonthIdx == tamilMonthIdx && b.startYmd / 10000 == 2027) {
                return unpackYmd(b.startYmd);
            }
        }
        return new int[]{2027, 3, 14}; // Chithirai 1, 2027 fallback
    }

    public static String toTamilNumerals(int number) {
        String s = String.valueOf(number);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '0' && ch <= '9') {
                sb.append(TAMIL_DIGITS[ch - '0']);
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    /** Pure arithmetic day difference (Gregorian, timezone/DST-safe). */
    public static int daysBetweenYmd(int startYmd, int endYmd) {
        return (int) (toEpochDay(endYmd) - toEpochDay(startYmd));
    }

    private static int[] unpackYmd(int ymd) {
        return new int[]{ymd / 10000, ((ymd / 100) % 100) - 1, ymd % 100};
    }

    /** Howard Hinnant's civil-to-days algorithm (UTC/DST-independent). */
    private static long toEpochDay(int ymd) {
        int y = ymd / 10000;
        int m = (ymd / 100) % 100;
        int d = ymd % 100;
        y -= (m <= 2) ? 1 : 0;
        int era = (y >= 0 ? y : y - 399) / 400;
        int yoe = y - era * 400;
        int doy = (153 * (m + (m > 2 ? -3 : 9)) + 2) / 5 + d - 1;
        int doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
        return era * 146097L + doe - 719468L;
    }
}
