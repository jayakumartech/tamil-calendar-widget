package com.jayakumartech.tamilrasiwidget;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public final class PanchangamData {

    public static final class DayInfo {
        public final String tamilMonthDate;
        public final String paksham;
        public final String nallaNeram;
        public final String kettaNeram;
        public final String yamagandam;
        public final String guligai;
        public final String gowriMorning;
        public final String gowriEvening;
        public final String sunrise;
        public final String sunset;
        public final String nokkuNaal;
        public final boolean isMuhurthamToday;
        public final int daysToNextMuhurtham;
        public final String muhurthamShortText;
        public final String muhurthamDetailText;
        public final List<String> upcomingMuhurthams;
        public final String nextFestivalText;
        public final String lunarText;
        public final String kuralLine;
        public final String kuralMeaning;
        public final String proverb;

        public DayInfo(String tamilMonthDate, String paksham,
                       String nallaNeram, String kettaNeram, String yamagandam,
                       String guligai, String gowriMorning, String gowriEvening,
                       String sunrise, String sunset, String nokkuNaal,
                       boolean isMuhurthamToday, int daysToNextMuhurtham,
                       String muhurthamShortText, String muhurthamDetailText,
                       List<String> upcomingMuhurthams, String nextFestivalText,
                       String lunarText, String kuralLine, String kuralMeaning,
                       String proverb) {
            this.tamilMonthDate = tamilMonthDate;
            this.paksham = paksham;
            this.nallaNeram = nallaNeram;
            this.kettaNeram = kettaNeram;
            this.yamagandam = yamagandam;
            this.guligai = guligai;
            this.gowriMorning = gowriMorning;
            this.gowriEvening = gowriEvening;
            this.sunrise = sunrise;
            this.sunset = sunset;
            this.nokkuNaal = nokkuNaal;
            this.isMuhurthamToday = isMuhurthamToday;
            this.daysToNextMuhurtham = daysToNextMuhurtham;
            this.muhurthamShortText = muhurthamShortText;
            this.muhurthamDetailText = muhurthamDetailText;
            this.upcomingMuhurthams = upcomingMuhurthams;
            this.nextFestivalText = nextFestivalText;
            this.lunarText = lunarText;
            this.kuralLine = kuralLine;
            this.kuralMeaning = kuralMeaning;
            this.proverb = proverb;
        }
    }

    // Index 0 = Sunday .. 6 = Saturday
    private static final String[] NALLA_NERAM = {
        "07:45 - 08:45", // ஞாயிறு
        "06:15 - 07:15", // திங்கள்
        "07:45 - 08:45", // செவ்வாய்
        "09:15 - 10:15", // புதன்
        "10:45 - 11:45", // வியாழன்
        "09:15 - 10:15", // வெள்ளி
        "07:45 - 08:45"  // சனி
    };

    private static final String[] RAHU_KAALAM = {
        "04:30 - 06:00", // ஞாயிறு
        "07:30 - 09:00", // திங்கள்
        "03:00 - 04:30", // செவ்வாய்
        "12:00 - 01:30", // புதன்
        "01:30 - 03:00", // வியாழன்
        "10:30 - 12:00", // வெள்ளி
        "09:00 - 10:30"  // சனி
    };

    private static final String[] YAMAGANDAM = {
        "12:00 - 01:30",
        "10:30 - 12:00",
        "09:00 - 10:30",
        "07:30 - 09:00",
        "06:00 - 07:30",
        "03:00 - 04:30",
        "01:30 - 03:00"
    };

    private static final String[] GULIGAI = {
        "03:00 - 04:30", // ஞாயிறு
        "01:30 - 03:00", // திங்கள்
        "12:00 - 01:30", // செவ்வாய்
        "10:30 - 12:00", // புதன்
        "09:00 - 10:30", // வியாழன்
        "07:30 - 09:00", // வெள்ளி
        "06:00 - 07:30"  // சனி
    };

    private static final String[] GOWRI_MORNING = {
        "10:45 - 11:45", // ஞாயிறு
        "09:15 - 10:15", // திங்கள்
        "10:45 - 11:45", // செவ்வாய்
        "06:15 - 07:15", // புதன்
        "07:45 - 08:45", // வியாழன்
        "06:15 - 07:15", // வெள்ளி
        "10:45 - 11:45"  // சனி
    };

    private static final String[] GOWRI_EVENING = {
        "01:30 - 02:30", // ஞாயிறு
        "06:30 - 07:30", // திங்கள்
        "04:30 - 05:30", // செவ்வாய்
        "06:30 - 07:30", // புதன்
        "06:30 - 07:30", // வியாழன்
        "06:30 - 07:30", // வெள்ளி
        "04:30 - 05:30"  // சனி
    };

    // Approximate Tamil Nadu sunrise/sunset by month (Jan..Dec)
    private static final String[] SUNRISE_BY_MONTH = {
        "06:35 AM", "06:31 AM", "06:17 AM", "05:57 AM", "05:45 AM", "05:44 AM",
        "05:51 AM", "05:56 AM", "05:56 AM", "05:57 AM", "06:08 AM", "06:24 AM"
    };
    private static final String[] SUNSET_BY_MONTH = {
        "06:03 PM", "06:18 PM", "06:21 PM", "06:21 PM", "06:28 PM", "06:38 PM",
        "06:40 PM", "06:29 PM", "06:09 PM", "05:49 PM", "05:41 PM", "05:48 PM"
    };

    private static final String[] NOKKU_CYCLE = {
        "மேல்நோக்கு நாள்", "மேல்நோக்கு நாள்", "சமநோக்கு நாள்",
        "கீழ்நோக்கு நாள்", "சமநோக்கு நாள்", "கீழ்நோக்கு நாள்",
        "சமநோக்கு நாள்", "மேல்நோக்கு நாள்", "கீழ்நோக்கு நாள்",
        "கீழ்நோக்கு நாள்", "மேல்நோக்கு நாள்", "மேல்நோக்கு நாள்",
        "சமநோக்கு நாள்", "சமநோக்கு நாள்", "சமநோக்கு நாள்",
        "கீழ்நோக்கு நாள்", "சமநோக்கு நாள்", "கீழ்நோக்கு நாள்",
        "கீழ்நோக்கு நாள்", "மேல்நோக்கு நாள்", "மேல்நோக்கு நாள்",
        "மேல்நோக்கு நாள்", "மேல்நோக்கு நாள்", "மேல்நோக்கு நாள்",
        "சமநோக்கு நாள்", "மேல்நோக்கு நாள்", "சமநோக்கு நாள்"
    };

    private static final int[] TA_START_DAY = {14, 13, 14, 14, 15, 15, 17, 17, 17, 18, 17, 16};
    private static final String[] TA_MONTH_NAMES = {
        "தை", "மாசி", "பங்குனி", "சித்திரை", "வைகாசி", "ஆனி",
        "ஆடி", "ஆவணி", "புரட்டாசி", "ஐப்பசி", "கார்த்திகை", "மார்கழி"
    };

    // Suba Muhurtham reference dates (YYYYMMDD) for 2026 - 2027
    private static final int[] MUHURTHAM_DATES = {
        20261228, 20261231,
        20270118, 20270122, 20270125, 20270128,
        20270201, 20270204, 20270210, 20270214, 20270218, 20270224,
        20270303, 20270307, 20270311, 20270315, 20270321, 20270325,
        20270416, 20270419, 20270422, 20270426, 20270429,
        20270503, 20270507, 20270512, 20270516, 20270521, 20270527,
        20270602, 20270606, 20270610, 20270616, 20270623,
        20270704, 20270708, 20270714,
        20270819, 20270823, 20270827, 20270830,
        20270903, 20270908, 20270912, 20270919, 20270924,
        20271020, 20271024, 20271028,
        20271103, 20271107, 20271111, 20271118, 20271124, 20271128,
        20271202, 20271206, 20271210, 20271215
    };

    private static final int[] FESTIVAL_DATES = {
        20270101, 20270115, 20270116, 20270122, 20270306,
        20270414, 20270815, 20270904, 20271010, 20271029, 20271225
    };
    private static final String[] FESTIVAL_NAMES = {
        "ஆங்கிலப் புத்தாண்டு", "தைப் பொங்கல்", "மாட்டுப் பொங்கல்", "தைப்பூசம்", "மகா சிவராத்திரி",
        "தமிழ் புத்தாண்டு", "சுதந்திர தினம்", "விநாயகர் சதுர்த்தி", "ஆயுத பூஜை", "தீபாவளி", "கிறிஸ்துமஸ்"
    };

    private static final String[] KURAL_LINES = {
        "எண்ணிய எண்ணியாங்கு எய்துப எண்ணியார் திண்ணியர் ஆகப் பெறின்.",
        "தெய்வத்தான் ஆகாது எனினும் முயற்சிதன் மெய்வருத்தக் கூலி தரும்.",
        "கற்க கசடறக் கற்பவை கற்றபின் நிற்க அதற்குத் தக.",
        "அன்பும் அறனும் உடைத்தாயின் இல்வாழ்க்கை பண்பும் பயனும் அது.",
        "இனிய உளவாக இன்னாத கூறல் கனியிருப்பக் காய்கவர்ந் தற்று."
    };
    private static final String[] KURAL_MEANINGS = {
        "உறுதியான மனதுடன் செயல்பட்டால் நினைத்த காரியம் நிச்சயம் நிறைவேறும்.",
        "விடாமுயற்சியும் உழைப்பும் எப்போதும் நல்ல பலனைத் தரும்.",
        "கல்வியை நன்கு கற்று, அதன்படி நேர்மையாக வாழ வேண்டும்.",
        "அன்பும் நல்லறமும் கொண்ட குடும்ப வாழ்க்கையே சிறந்தது.",
        "இனிய சொற்கள் இருக்கும்போது கடுஞ்சொல் பேசுவதைத் தவிர்க்க வேண்டும்."
    };

    private static final String[] PROVERBS = {
        "முயற்சி திருவினையாக்கும்.",
        "அகத்தின் அழகு முகத்தில் தெரியும்.",
        "ஆழம் தெரியாமல் காலை விடாதே.",
        "சிறு துரும்பும் பல் குத்த உதவும்.",
        "நேரம் பொன் போன்றது; அதைச் சரியாகப் பயன்படுத்து.",
        "காலம் அறிந்து செயல்பட்டால் வெற்றி நிச்சயம்.",
        "அறிவே ஆற்றல்; பணிவே பெருமை."
    };

    private PanchangamData() {}

    public static DayInfo getDayInfo(Calendar cal) {
        int dowIdx = Math.max(0, Math.min(6, cal.get(Calendar.DAY_OF_WEEK) - 1));
        int monthIdx = Math.max(0, Math.min(11, cal.get(Calendar.MONTH)));

        String nalla = NALLA_NERAM[dowIdx];
        String ketta = RAHU_KAALAM[dowIdx];
        String yama = YAMAGANDAM[dowIdx];
        String guligai = GULIGAI[dowIdx];
        String gowriM = GOWRI_MORNING[dowIdx];
        String gowriE = GOWRI_EVENING[dowIdx];
        String sunrise = SUNRISE_BY_MONTH[monthIdx];
        String sunset = SUNSET_BY_MONTH[monthIdx];

        int cycleDay = Math.abs(cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)) % NOKKU_CYCLE.length;
        String nokku = NOKKU_CYCLE[cycleDay];

        String tamilMonthDate = getTamilMonthDate(cal);
        String paksham = getApproximatePaksham(cal);

        Calendar today = zeroTime(cal);
        long todayMillis = today.getTimeInMillis();

        boolean isToday = false;
        Calendar nextMuh = null;
        int daysToNext = -1;
        List<String> upcoming = new ArrayList<>();

        for (int ymd : MUHURTHAM_DATES) {
            Calendar mCal = fromYmd(ymd);
            int diffDays = (int) Math.round((mCal.getTimeInMillis() - todayMillis) / 86400000.0);
            if (diffDays == 0) {
                isToday = true;
            } else if (diffDays > 0) {
                if (nextMuh == null) {
                    nextMuh = mCal;
                    daysToNext = diffDays;
                }
                if (upcoming.size() < 5) {
                    String label = mCal.get(Calendar.DAY_OF_MONTH) + " "
                            + RasiData.getTamilMonthShort(mCal)
                            + " (" + RasiData.getTamilDayShort(mCal) + ") — "
                            + diffDays + " நாளில்";
                    upcoming.add(label);
                }
            }
        }

        if (nextMuh == null) {
            daysToNext = 5;
            nextMuh = (Calendar) today.clone();
            nextMuh.add(Calendar.DAY_OF_MONTH, daysToNext);
            upcoming.add(nextMuh.get(Calendar.DAY_OF_MONTH) + " "
                    + RasiData.getTamilMonthShort(nextMuh) + " — " + daysToNext + " நாளில்");
        }

        String nextDateLabel = nextMuh.get(Calendar.DAY_OF_MONTH) + " "
                + RasiData.getTamilMonthShort(nextMuh);

        String shortText;
        String detailText;
        if (isToday) {
            shortText = "இன்று சுபமுகூர்த்தம் ✓ • அடுத்தது " + daysToNext + " நாளில்";
            detailText = "இன்று சுபமுகூர்த்த நாள்! அடுத்தது: "
                    + nextDateLabel + " (" + daysToNext + " நாட்கள்)";
        } else {
            shortText = "முகூர்த்தம் இல்லை • இன்னும் " + daysToNext + " நாளில்";
            detailText = "இன்று சுபமுகூர்த்தம் இல்லை. அடுத்தது: "
                    + nextDateLabel + " (இன்னும் " + daysToNext + " நாட்கள்)";
        }

        String nextFestival = getNextFestivalText(todayMillis);
        String lunarText = getLunarCountdownText(cal);
        int kIdx = Math.abs(cal.get(Calendar.DAY_OF_YEAR)) % KURAL_LINES.length;
        int pIdx = Math.abs(cal.get(Calendar.DAY_OF_YEAR)) % PROVERBS.length;

        return new DayInfo(
                tamilMonthDate, paksham, nalla, ketta, yama, guligai, gowriM, gowriE,
                sunrise, sunset, nokku, isToday, daysToNext, shortText, detailText,
                upcoming, nextFestival, lunarText, KURAL_LINES[kIdx], KURAL_MEANINGS[kIdx],
                PROVERBS[pIdx]
        );
    }

    private static String getLunarCountdownText(Calendar cal) {
        Calendar ref = Calendar.getInstance();
        ref.set(2026, Calendar.DECEMBER, 9, 0, 0, 0);
        ref.set(Calendar.MILLISECOND, 0);
        double synodic = 29.530588;
        double daysSince = (cal.getTimeInMillis() - ref.getTimeInMillis()) / 86400000.0;
        double phase = ((daysSince % synodic) + synodic) % synodic;

        int daysToAmavasai = (int) Math.round(synodic - phase) % 30;
        double half = synodic / 2.0;
        int daysToPournami = (int) Math.round(phase <= half ? (half - phase) : (synodic + half - phase)) % 30;

        String pStr = daysToPournami == 0 ? "இன்று" : (daysToPournami + " நாளில்");
        String aStr = daysToAmavasai == 0 ? "இன்று" : (daysToAmavasai + " நாளில்");
        return "🌕 பௌர்ணமி: " + pStr + "  •  🌑 அமாவாசை: " + aStr;
    }

    private static String getTamilMonthDate(Calendar cal) {
        int m = cal.get(Calendar.MONTH) + 1;
        int d = cal.get(Calendar.DAY_OF_MONTH);
        int idx = m - 1;
        int startDay = TA_START_DAY[idx];

        if (d >= startDay) {
            int taDay = (d - startDay) + 1;
            return TA_MONTH_NAMES[idx] + " " + taDay;
        } else {
            int prevIdx = (idx + 11) % 12;
            Calendar prevEnd = (Calendar) cal.clone();
            prevEnd.add(Calendar.MONTH, -1);
            int daysInPrevMonth = prevEnd.getActualMaximum(Calendar.DAY_OF_MONTH);
            int taDay = (daysInPrevMonth - TA_START_DAY[prevIdx]) + 1 + d;
            return TA_MONTH_NAMES[prevIdx] + " " + taDay;
        }
    }

    private static String getApproximatePaksham(Calendar cal) {
        Calendar ref = Calendar.getInstance();
        ref.set(2026, Calendar.DECEMBER, 9, 0, 0, 0);
        ref.set(Calendar.MILLISECOND, 0);
        double daysSince = (cal.getTimeInMillis() - ref.getTimeInMillis()) / 86400000.0;
        double phase = ((daysSince % 29.530588) + 29.530588) % 29.530588;
        return phase < 14.765 ? "வளர்பிறை" : "தேய்பிறை";
    }

    private static String getNextFestivalText(long todayMillis) {
        for (int i = 0; i < FESTIVAL_DATES.length; i++) {
            Calendar fCal = fromYmd(FESTIVAL_DATES[i]);
            int diffDays = (int) Math.round((fCal.getTimeInMillis() - todayMillis) / 86400000.0);
            if (diffDays == 0) {
                return "🎉 இன்று: " + FESTIVAL_NAMES[i];
            } else if (diffDays > 0) {
                String dateStr = fCal.get(Calendar.DAY_OF_MONTH) + " " + RasiData.getTamilMonthShort(fCal);
                return "🎉 அடுத்து: " + FESTIVAL_NAMES[i] + " (" + dateStr + " • " + diffDays + " நாளில்)";
            }
        }
        return "🎉 அடுத்து: பொங்கல் பண்டிகை";
    }

    private static Calendar zeroTime(Calendar src) {
        Calendar c = (Calendar) src.clone();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    private static Calendar fromYmd(int ymd) {
        int year = ymd / 10000;
        int month = (ymd / 100) % 100;
        int day = ymd % 100;
        Calendar c = Calendar.getInstance();
        c.set(year, month - 1, day, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }
}
