package com.jayakumartech.tamilrasiwidget;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public final class FestivalData {

    public static final class EventItem {
        public final int year;
        public final int monthIndex; // 0 = Jan .. 11 = Dec
        public final int day;
        public final String title;
        public final String category; // "festival" | "viratham"
        public final String icon;

        public EventItem(int year, int monthIndex, int day, String title, String category, String icon) {
            this.year = year;
            this.monthIndex = monthIndex;
            this.day = day;
            this.title = title;
            this.category = category;
            this.icon = icon;
        }
    }

    private static final EventItem[] FESTIVALS_2027 = new EventItem[]{
        new EventItem(2027, 0, 1, "ஆங்கிலப் புத்தாண்டு", "festival", "🎊"),
        new EventItem(2027, 0, 14, "போகிப் பண்டிகை", "festival", "🔥"),
        new EventItem(2027, 0, 15, "தைப் பொங்கல்", "festival", "🌾"),
        new EventItem(2027, 0, 16, "மாட்டுப் பொங்கல்", "festival", "🐄"),
        new EventItem(2027, 0, 17, "காணும் பொங்கல்", "festival", "👨‍👩‍👧‍👦"),
        new EventItem(2027, 0, 22, "தைப்பூசம்", "festival", "🦚"),
        new EventItem(2027, 0, 26, "குடியரசு தினம்", "festival", "🇮🇳"),
        new EventItem(2027, 2, 6, "மகா சிவராத்திரி", "festival", "🕉️"),
        new EventItem(2027, 2, 23, "பங்குனி உத்திரம்", "festival", "🙏"),
        new EventItem(2027, 3, 14, "தமிழ் புத்தாண்டு / சித்திரை 1", "festival", "🌸"),
        new EventItem(2027, 3, 21, "சித்ரா பௌர்ணமி", "festival", "🌕"),
        new EventItem(2027, 4, 1, "மே தினம்", "festival", "⭐"),
        new EventItem(2027, 7, 15, "சுதந்திர தினம்", "festival", "🇮🇳"),
        new EventItem(2027, 7, 17, "ஆடிப் பெருக்கு", "festival", "💧"),
        new EventItem(2027, 8, 4, "விநாயகர் சதுர்த்தி", "festival", "🐘"),
        new EventItem(2027, 9, 2, "காந்தி ஜெயந்தி", "festival", "🕊️"),
        new EventItem(2027, 9, 10, "ஆயுத பூஜை", "festival", "🛠️"),
        new EventItem(2027, 9, 11, "விஜயதசமி", "festival", "📚"),
        new EventItem(2027, 9, 29, "தீபாவளி", "festival", "🪔"),
        new EventItem(2027, 10, 13, "கந்த சஷ்டி", "festival", "🦚"),
        new EventItem(2027, 11, 13, "திருக்கார்த்திகை தீபம்", "festival", "🪔"),
        new EventItem(2027, 11, 25, "கிறிஸ்துமஸ்", "festival", "🎄"),
        new EventItem(2028, 0, 1, "ஆங்கிலப் புத்தாண்டு", "festival", "🎊"),
        new EventItem(2028, 0, 15, "தைப் பொங்கல்", "festival", "🌾"),
        new EventItem(2028, 0, 16, "மாட்டுப் பொங்கல்", "festival", "🐄"),
        new EventItem(2028, 0, 26, "குடியரசு தினம்", "festival", "🇮🇳"),
        new EventItem(2028, 1, 23, "மகா சிவராத்திரி", "festival", "🕉️"),
        new EventItem(2028, 3, 14, "தமிழ் புத்தாண்டு", "festival", "🌸"),
        new EventItem(2028, 7, 15, "சுதந்திர தினம்", "festival", "🇮🇳"),
        new EventItem(2028, 7, 23, "விநாயகர் சதுர்த்தி", "festival", "🐘"),
        new EventItem(2028, 8, 28, "ஆயுத பூஜை", "festival", "🛠️"),
        new EventItem(2028, 9, 17, "தீபாவளி", "festival", "🪔"),
        new EventItem(2028, 11, 25, "கிறிஸ்துமஸ்", "festival", "🎄")
    };

    private FestivalData() {}

    public static List<EventItem> getAllEvents2027(String filter) {
        List<EventItem> list = new ArrayList<>();
        boolean includeFest = "all".equals(filter) || "festival".equals(filter);
        boolean includeVir = "all".equals(filter) || "viratham".equals(filter);

        if (includeFest) {
            for (EventItem f : FESTIVALS_2027) {
                list.add(f);
            }
        }
        if (includeVir) {
            Calendar c = Calendar.getInstance();
            c.set(2027, Calendar.JANUARY, 1, 0, 0, 0);
            c.set(Calendar.MILLISECOND, 0);
            for (int d = 0; d < 365; d++) {
                double phase = getLunarPhase(c);
                int lunarDay = (int) Math.floor(phase) + 1; // 1..30
                int y = c.get(Calendar.YEAR);
                int m = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                if (lunarDay == 15) {
                    list.add(new EventItem(y, m, day, "பௌர்ணமி விரதம்", "viratham", "🌕"));
                } else if (lunarDay == 30) {
                    list.add(new EventItem(y, m, day, "அமாவாசை", "viratham", "🌑"));
                } else if (lunarDay == 11 || lunarDay == 26) {
                    list.add(new EventItem(y, m, day, "ஏகாதசி விரதம்", "viratham", "🙏"));
                } else if (lunarDay == 13 || lunarDay == 28) {
                    list.add(new EventItem(y, m, day, "பிரதோஷம்", "viratham", "🕉️"));
                } else if (lunarDay == 6) {
                    list.add(new EventItem(y, m, day, "வளர்பிறை சஷ்டி", "viratham", "🦚"));
                }
                c.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        list.sort((a, b) -> {
            if (a.monthIndex != b.monthIndex) return Integer.compare(a.monthIndex, b.monthIndex);
            return Integer.compare(a.day, b.day);
        });
        return list;
    }

    public static EventItem getFestivalForDate(int year, int monthIndex, int day) {
        for (EventItem f : FESTIVALS_2027) {
            if (f.year == year && f.monthIndex == monthIndex && f.day == day) {
                return f;
            }
        }
        return null;
    }

    public static boolean isMuhurthamDay(int year, int monthIndex, int day) {
        if (year == 2027) {
            Muhurtham2027Data.MonthInfo m = Muhurtham2027Data.getMonth(monthIndex);
            for (int v : m.valarpiraiDays) if (v == day) return true;
            for (int t : m.theipiraiDays) if (t == day) return true;
        } else if (year == 2026 && monthIndex == 11) {
            return day == 28 || day == 31;
        }
        return false;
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

    private static double getLunarPhase(Calendar cal) {
        Calendar ref = Calendar.getInstance();
        ref.set(2026, Calendar.DECEMBER, 9, 0, 0, 0);
        ref.set(Calendar.MILLISECOND, 0);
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
