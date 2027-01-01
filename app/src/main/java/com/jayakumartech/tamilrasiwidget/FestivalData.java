package com.jayakumartech.tamilrasiwidget;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/**
 * Single year-aware source of truth for Tamil Nadu public holidays, Tamil festivals, and observances.
 *
 * Verified Sources for 2027:
 * - Tamil Nadu Government Gazette Extraordinary No. 437, G.O. Ms. No. 613 (6 Oct 2026) — 22 public holidays + 1 Apr bank closing.
 * - DrikPanchang Chennai Tamil Calendar 2027 (geoname-id=1264527)
 * - Vedic Ephemeris 2027 Tamil Calendar (Lahiri / Chennai sunset rule)
 *
 * Revision date: 2026-12-28
 */
public final class FestivalData {

    public static final String CAT_HOLIDAY = "holiday";
    public static final String CAT_FESTIVAL = "festival";
    public static final String CAT_VIRATHAM = "viratham";

    public static final class EventItem {
        public final int year;
        public final int monthIndex; // 0 = Jan .. 11 = Dec
        public final int day;
        public final String title;
        public final String titleEn;
        public final String category; // "holiday" | "festival" | "viratham"
        public final String icon;
        public final String note;     // Optional note distinguishing govt holiday vs observance

        public EventItem(int year, int monthIndex, int day, String title, String category, String icon) {
            this(year, monthIndex, day, title, title, category, icon, "");
        }

        public EventItem(int year, int monthIndex, int day, String title, String titleEn,
                         String category, String icon, String note) {
            this.year = year;
            this.monthIndex = monthIndex;
            this.day = day;
            this.title = title;
            this.titleEn = titleEn;
            this.category = category;
            this.icon = icon;
            this.note = note == null ? "" : note;
        }

        public String getDisplayTitle(boolean english) {
            return english && titleEn != null && !titleEn.isEmpty() ? titleEn : title;
        }
    }

    // Verified 2027 events ONLY (no 2028 records mixed in!)
    private static final EventItem[] EVENTS_2027 = new EventItem[]{
        // January 2027
        new EventItem(2027, 0, 1,  "ஆங்கிலப் புத்தாண்டு", "New Year's Day", CAT_HOLIDAY, "🎊", "TN Govt Holiday"),
        new EventItem(2027, 0, 7,  "ஹனுமான் ஜெயந்தி (தமிழ்)", "Hanumath Jayanthi (Tamil)", CAT_FESTIVAL, "🙏", ""),
        new EventItem(2027, 0, 14, "போகிப் பண்டிகை", "Bhogi Pandigai", CAT_FESTIVAL, "🔥", ""),
        new EventItem(2027, 0, 15, "தைப் பொங்கல் (தை 1)", "Thai Pongal (Thai 1)", CAT_HOLIDAY, "🌾", "TN Govt Holiday"),
        new EventItem(2027, 0, 16, "மாட்டுப் பொங்கல் / திருவள்ளுவர் தினம்", "Mattu Pongal / Thiruvalluvar Day", CAT_HOLIDAY, "🐄", "TN Govt Holiday"),
        new EventItem(2027, 0, 17, "காணும் பொங்கல் / உழவர் திருநாள்", "Kaanum Pongal / Uzhavar Thirunal", CAT_HOLIDAY, "👨‍👩‍👧‍👦", "TN Govt Holiday"),
        new EventItem(2027, 0, 22, "தைப்பூசம்", "Thaipusam", CAT_HOLIDAY, "🦚", "TN Govt Holiday"),
        new EventItem(2027, 0, 26, "குடியரசு தினம்", "Republic Day", CAT_HOLIDAY, "🇮🇳", "TN Govt Holiday"),
        // February 2027
        new EventItem(2027, 1, 6,  "தை அமாவாசை", "Thai Amavasai", CAT_VIRATHAM, "🌑", "Verify local tithi timing"),
        new EventItem(2027, 1, 20, "மாசி மகம்", "Masi Magam", CAT_FESTIVAL, "🌊", "Some panchangams list 21 Feb"),
        // March 2027
        new EventItem(2027, 2, 6,  "மகா சிவராத்திரி", "Maha Shivaratri", CAT_FESTIVAL, "🕉️", ""),
        new EventItem(2027, 2, 10, "ரம்ஜான் (ஈத்-உல்-ஃபித்ர்)", "Ramzan (Eid-ul-Fitr)", CAT_HOLIDAY, "🌙", "TN Govt Holiday (subject to moon sighting)"),
        new EventItem(2027, 2, 15, "காரடையான் நோன்பு", "Karadaiyan Nombu", CAT_FESTIVAL, "🙏", ""),
        new EventItem(2027, 2, 22, "பங்குனி உத்திரம்", "Panguni Uthiram", CAT_FESTIVAL, "🙏", "Check local temple date"),
        new EventItem(2027, 2, 26, "புனித வெள்ளி", "Good Friday", CAT_HOLIDAY, "✝️", "TN Govt Holiday"),
        // April 2027
        new EventItem(2027, 3, 1,  "வங்கிகள் ஆண்டு கணக்கு முடிவு", "Bank Annual Closing", CAT_HOLIDAY, "🏦", "Banks only — Govt offices open"),
        new EventItem(2027, 3, 7,  "யுகாதி (தெலுங்கு புத்தாண்டு)", "Ugadi", CAT_HOLIDAY, "🌸", "TN Govt Holiday"),
        new EventItem(2027, 3, 14, "தமிழ் புத்தாண்டு (பிலவங்க / சித்திரை 1)", "Tamil New Year (Plavanga)", CAT_HOLIDAY, "🌸", "TN Govt Holiday"),
        new EventItem(2027, 3, 14, "அம்பேத்கர் ஜெயந்தி", "Dr. Ambedkar Jayanti", CAT_HOLIDAY, "📘", "TN Govt Holiday"),
        new EventItem(2027, 3, 19, "மகாவீர் ஜெயந்தி", "Mahavir Jayanti", CAT_HOLIDAY, "🕊️", "TN Govt Holiday"),
        new EventItem(2027, 3, 20, "சித்ரா பௌர்ணமி", "Chitra Pournami", CAT_FESTIVAL, "🌕", ""),
        // May 2027
        new EventItem(2027, 4, 1,  "மே தினம்", "May Day", CAT_HOLIDAY, "⭐", "TN Govt Holiday"),
        new EventItem(2027, 4, 4,  "அக்னி நட்சத்திரம் தொடக்கம்", "Agni Nakshatram Begins", CAT_FESTIVAL, "☀️", ""),
        new EventItem(2027, 4, 9,  "அட்சய திரிதியை", "Akshaya Tritiya", CAT_FESTIVAL, "✨", ""),
        new EventItem(2027, 4, 17, "பக்ரீத் (ஈத்-உல்-அதா)", "Bakrid (Eid-ul-Adha)", CAT_HOLIDAY, "🌙", "TN Govt Holiday (subject to moon sighting)"),
        new EventItem(2027, 4, 20, "வைகாசி விசாகம்", "Vaikasi Visakam", CAT_FESTIVAL, "🦚", ""),
        // June 2027
        new EventItem(2027, 5, 15, "மொஹரம்", "Muharram", CAT_HOLIDAY, "🌙", "TN Govt Holiday (subject to moon sighting)"),
        // August 2027 — CORRECTED Aadi Perukku = 03 Aug 2027 (Aadi 18)!
        new EventItem(2027, 7, 3,  "ஆடிப் பெருக்கு (ஆடி 18)", "Aadi Perukku (Aadi 18)", CAT_FESTIVAL, "💧", "Verified: 03 Aug 2027 = Aadi 18"),
        new EventItem(2027, 7, 15, "சுதந்திர தினம்", "Independence Day", CAT_HOLIDAY, "🇮🇳", "TN Govt Holiday"),
        new EventItem(2027, 7, 15, "மீலாது நபி", "Milad-un-Nabi", CAT_HOLIDAY, "🌙", "TN Govt Holiday (subject to moon sighting)"),
        new EventItem(2027, 7, 17, "ஆவணி அவிட்டம்", "Avani Avittam", CAT_FESTIVAL, "🙏", "Check Veda sakha date"),
        new EventItem(2027, 7, 25, "கோகுலாஷ்டமி / கிருஷ்ண ஜெயந்தி", "Krishna Jayanti / Gokulashtami", CAT_HOLIDAY, "🪈", "TN Govt Holiday"),
        // September 2027
        new EventItem(2027, 8, 4,  "விநாயகர் சதுர்த்தி", "Vinayakar Chathurthi", CAT_HOLIDAY, "🐘", "TN Govt Holiday"),
        // October 2027 — CORRECTED Ayutha Pooja, Vijayadashami & Deepavali!
        new EventItem(2027, 9, 2,  "காந்தி ஜெயந்தி", "Gandhi Jayanti", CAT_HOLIDAY, "🕊️", "TN Govt Holiday"),
        new EventItem(2027, 9, 8,  "ஆயுத பூஜை (அரசு விடுமுறை)", "Ayutha Pooja (TN Govt Holiday)", CAT_HOLIDAY, "🛠️", "G.O. Ms. No. 613 holiday. Chennai Panchangam lists observance on 09 Oct."),
        new EventItem(2027, 9, 9,  "விஜயதசமி", "Vijayadashami", CAT_HOLIDAY, "📚", "TN Govt Holiday. Chennai Panchangam also observes Ayutha Pooja on 09 Oct."),
        new EventItem(2027, 9, 28, "தீபாவளி", "Deepavali", CAT_HOLIDAY, "🪔", "TN Govt Holiday (Aippasi 11)"),
        new EventItem(2027, 9, 29, "கேதார கௌரி விரதம்", "Kedara Gowri Vratham", CAT_VIRATHAM, "🙏", ""),
        // November 2027
        new EventItem(2027, 10, 4, "சூரசம்ஹாரம் (கந்த சஷ்டி)", "Soorasamharam (Kanda Sashti)", CAT_FESTIVAL, "🦚", "Aippasi 18"),
        // December 2027
        new EventItem(2027, 11, 11, "திருக்கார்த்திகை தீபம்", "Karthigai Deepam", CAT_FESTIVAL, "🪔", "Check local panchagam evening deepam timing"),
        new EventItem(2027, 11, 25, "கிறிஸ்துமஸ்", "Christmas", CAT_HOLIDAY, "🎄", "TN Govt Holiday"),
        new EventItem(2027, 11, 27, "ஹனுமான் ஜெயந்தி (தமிழ்)", "Hanumath Jayanthi (Tamil)", CAT_FESTIVAL, "🙏", "")
    };

    // Separate 2028 reference records (NEVER mixed into 2027 lists!)
    private static final EventItem[] EVENTS_2028 = new EventItem[]{
        new EventItem(2028, 0, 1,  "ஆங்கிலப் புத்தாண்டு", "New Year's Day", CAT_HOLIDAY, "🎊", "Reference date"),
        new EventItem(2028, 0, 15, "தைப் பொங்கல்", "Thai Pongal", CAT_FESTIVAL, "🌾", "Reference date"),
        new EventItem(2028, 0, 16, "மாட்டுப் பொங்கல்", "Mattu Pongal", CAT_FESTIVAL, "🐄", "Reference date"),
        new EventItem(2028, 0, 26, "குடியரசு தினம்", "Republic Day", CAT_HOLIDAY, "🇮🇳", "Reference date"),
        new EventItem(2028, 1, 23, "மகா சிவராத்திரி", "Maha Shivaratri", CAT_FESTIVAL, "🕉️", "Verify with 2028 panchangam"),
        new EventItem(2028, 3, 14, "தமிழ் புத்தாண்டு", "Tamil New Year", CAT_FESTIVAL, "🌸", "Reference date"),
        new EventItem(2028, 7, 15, "சுதந்திர தினம்", "Independence Day", CAT_HOLIDAY, "🇮🇳", "Reference date"),
        new EventItem(2028, 7, 23, "விநாயகர் சதுர்த்தி", "Vinayakar Chathurthi", CAT_FESTIVAL, "🐘", "Verify with 2028 panchangam"),
        new EventItem(2028, 8, 28, "ஆயுத பூஜை", "Ayutha Pooja", CAT_FESTIVAL, "🛠️", "Verify with 2028 panchangam"),
        new EventItem(2028, 9, 17, "தீபாவளி", "Deepavali", CAT_FESTIVAL, "🪔", "Verify with 2028 panchangam"),
        new EventItem(2028, 11, 25, "கிறிஸ்துமஸ்", "Christmas", CAT_HOLIDAY, "🎄", "Reference date")
    };

    private FestivalData() {}

    /** Backward-compatible helper that strictly returns ONLY 2027 events. */
    public static List<EventItem> getAllEvents2027(String filter) {
        return getEventsForYear(2027, filter);
    }

    public static List<EventItem> getEventsForYear(int year, String filter) {
        List<EventItem> list = new ArrayList<>();
        boolean all = "all".equals(filter);
        boolean includeHol = all || CAT_HOLIDAY.equals(filter);
        boolean includeFest = all || CAT_FESTIVAL.equals(filter) || "festival".equals(filter);
        boolean includeVir = all || CAT_VIRATHAM.equals(filter);

        EventItem[] src = (year == 2027) ? EVENTS_2027 : (year == 2028 ? EVENTS_2028 : new EventItem[0]);
        for (EventItem e : src) {
            if (CAT_HOLIDAY.equals(e.category) && includeHol) list.add(e);
            else if (CAT_FESTIVAL.equals(e.category) && includeFest) list.add(e);
            else if (CAT_VIRATHAM.equals(e.category) && includeVir) list.add(e);
        }

        if (includeVir && year == 2027) {
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(2027, Calendar.JANUARY, 1);
            int daysInYear = c.getActualMaximum(Calendar.DAY_OF_YEAR);
            for (int d = 0; d < daysInYear; d++) {
                double phase = getLunarPhase(c);
                int lunarDay = (int) Math.floor(phase) + 1; // 1..30 (approx. synodic)
                int y = c.get(Calendar.YEAR);
                int m = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);
                String approxNote = "தோராயமான சந்திர நிலை (உள்ளூர் பஞ்சாங்கத்துடன் சரிபார்க்கவும்)";

                if (lunarDay == 15) {
                    list.add(new EventItem(y, m, day, "பௌர்ணமி (தோராயமாக)", "Pournami (approx.)", CAT_VIRATHAM, "🌕", approxNote));
                } else if (lunarDay == 30) {
                    list.add(new EventItem(y, m, day, "அமாவாசை (தோராயமாக)", "Amavasai (approx.)", CAT_VIRATHAM, "🌑", approxNote));
                } else if (lunarDay == 11 || lunarDay == 26) {
                    list.add(new EventItem(y, m, day, "ஏகாதசி (தோராயமாக)", "Ekadashi (approx.)", CAT_VIRATHAM, "🙏", approxNote));
                } else if (lunarDay == 13 || lunarDay == 28) {
                    list.add(new EventItem(y, m, day, "பிரதோஷம் (தோராயமாக)", "Pradosham (approx.)", CAT_VIRATHAM, "🕉️", approxNote));
                } else if (lunarDay == 6) {
                    list.add(new EventItem(y, m, day, "வளர்பிறை சஷ்டி (தோராயமாக)", "Sashti (approx.)", CAT_VIRATHAM, "🦚", approxNote));
                }
                c.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        Collections.sort(list, (a, b) -> {
            if (a.year != b.year) return Integer.compare(a.year, b.year);
            if (a.monthIndex != b.monthIndex) return Integer.compare(a.monthIndex, b.monthIndex);
            if (a.day != b.day) return Integer.compare(a.day, b.day);
            return a.category.compareTo(b.category);
        });
        return list;
    }

    /** Returns ALL events on the given Gregorian date (supports multiple events on one day). */
    public static List<EventItem> getEventsForDate(int year, int monthIndex, int day) {
        List<EventItem> out = new ArrayList<>();
        EventItem[] src = (year == 2027) ? EVENTS_2027 : (year == 2028 ? EVENTS_2028 : new EventItem[0]);
        for (EventItem e : src) {
            if (e.year == year && e.monthIndex == monthIndex && e.day == day) {
                out.add(e);
            }
        }
        return out;
    }

    /** Returns the first/primary event for a date, or null. */
    public static EventItem getFestivalForDate(int year, int monthIndex, int day) {
        List<EventItem> list = getEventsForDate(year, monthIndex, day);
        return list.isEmpty() ? null : list.get(0);
    }

    public static boolean hasHolidayOnDate(int year, int monthIndex, int day) {
        for (EventItem e : getEventsForDate(year, monthIndex, day)) {
            if (CAT_HOLIDAY.equals(e.category)) return true;
        }
        return false;
    }

    /**
     * Finds the next verified festival/holiday on or after the given calendar day.
     * Never fabricates a fallback date when data is unavailable.
     */
    public static EventItem findNextFestival(Calendar fromCal) {
        int startYmd = fromCal.get(Calendar.YEAR) * 10000
                + (fromCal.get(Calendar.MONTH) + 1) * 100
                + fromCal.get(Calendar.DAY_OF_MONTH);

        EventItem[] candidates = (fromCal.get(Calendar.YEAR) <= 2027) ? EVENTS_2027 : EVENTS_2028;
        for (EventItem e : candidates) {
            int ymd = e.year * 10000 + (e.monthIndex + 1) * 100 + e.day;
            if (ymd >= startYmd && !CAT_VIRATHAM.equals(e.category)) {
                return e;
            }
        }
        if (fromCal.get(Calendar.YEAR) <= 2027) {
            for (EventItem e : EVENTS_2028) {
                int ymd = e.year * 10000 + (e.monthIndex + 1) * 100 + e.day;
                if (ymd >= startYmd && !CAT_VIRATHAM.equals(e.category)) {
                    return e;
                }
            }
        }
        return null;
    }

    public static boolean isMuhurthamDay(int year, int monthIndex, int day) {
        return getMuhurthamType(year, monthIndex, day) != null;
    }

    public static String getMuhurthamType(int year, int monthIndex, int day) {
        if (year == 2027) {
            Muhurtham2027Data.MonthInfo m = Muhurtham2027Data.getMonth(monthIndex);
            for (int v : m.valarpiraiDays) if (v == day) return "valarpirai";
            for (int t : m.theipiraiDays) if (t == day) return "theipirai";
        } else if (year == 2026 && monthIndex == 11) {
            if (day == 28 || day == 31) return "theipirai";
        }
        return null;
    }

    public static int getLunarDay(Calendar cal) {
        return (int) Math.floor(getLunarPhase(cal)) + 1;
    }

    public static boolean isPournamiDay(Calendar cal) {
        return getLunarDay(cal) == 15;
    }

    public static boolean isAmavasaiDay(Calendar cal) {
        return getLunarDay(cal) == 30;
    }

    public static double getLunarPhase(Calendar cal) {
        Calendar ref = Calendar.getInstance();
        ref.clear();
        ref.set(2026, Calendar.DECEMBER, 9, 0, 0, 0);
        double synodic = 29.530588;
        double daysSince = (cal.getTimeInMillis() - ref.getTimeInMillis()) / 86400000.0;
        return ((daysSince % synodic) + synodic) % synodic;
    }

    public static final String[] PALLI_PALAN = {
        "தலை: கலகம் / சிறு சஞ்சலம்",
        "நெற்றி: புகழ் & வெற்றி",
        "வலது கண்: நன்மை & லாபம்",
        "வலது தோள்: சுபம் & ஆரோக்கியம்",
        "இடது கை: மனக்கவலை நீங்கும்",
        "வலது கை: பண வரவு / பரிசு",
        "வலது கால்: பயணம் / மாற்றம்"
    };

    public static final String[] KANAVU_PALAN = {
        "தண்ணீர் / நதி: மன அமைதி & செல்வ வளம்",
        "தங்கம் / நகை: புதிய வாய்ப்பு & மகிழ்ச்சி",
        "கோயில் / பூஜை: இறையருள் & காரிய வெற்றி",
        "மழை: எதிர்பாராத நல்ல செய்தி வரும்",
        "பறவை / வானம்: உயர்வு & சுதந்திரம்"
    };
}
