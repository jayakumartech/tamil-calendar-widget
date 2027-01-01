package com.jayakumartech.tamilrasiwidget;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/**
 * Daily Panchangam data helper.
 *
 * Uses:
 * - TamilDateEngine for verified 2027 Tamil solar dates (Chennai sunset rule, Lahiri ayanamsa, IST).
 * - FestivalData for single source of truth on holidays & festivals.
 * - Muhurtham2027Data for single source of truth on 2027 Suba Muhurtham reference dates.
 *
 * Note: Rahu Kalam, Yamagandam, Guligai, Nalla Neram, and Gowri Nalla Neram follow standard
 * traditional Tamil Nadu weekday tables. Sunrise/sunset, paksham, and Nokku Naal are
 * approximate offline reference values — verify auspicious ceremonies with a local Panchangam.
 */
public final class PanchangamData {

    public static final class DayInfo {
        public final TamilDateEngine.TamilDate tamilDate;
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
        public final boolean hasMuhurthamData;
        public final int daysToNextMuhurtham;
        public final String nextMuhurthamDateTa;
        public final String nextMuhurthamDateEn;
        public final String nextMuhurthamPirai;
        public final String muhurthamShortText;
        public final String muhurthamDetailText;
        public final List<String> upcomingMuhurthams;
        public final String nextFestivalText;
        public final String lunarText;
        public final String approxNote;
        public final String kuralLine;
        public final String kuralMeaning;
        public final String proverb;

        public DayInfo(TamilDateEngine.TamilDate tamilDate, String tamilMonthDate, String paksham,
                       String nallaNeram, String kettaNeram, String yamagandam,
                       String guligai, String gowriMorning, String gowriEvening,
                       String sunrise, String sunset, String nokkuNaal,
                       boolean isMuhurthamToday, boolean hasMuhurthamData, int daysToNextMuhurtham,
                       String nextMuhurthamDateTa, String nextMuhurthamDateEn, String nextMuhurthamPirai,
                       String muhurthamShortText, String muhurthamDetailText,
                       List<String> upcomingMuhurthams, String nextFestivalText,
                       String lunarText, String approxNote, String kuralLine,
                       String kuralMeaning, String proverb) {
            this.tamilDate = tamilDate;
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
            this.hasMuhurthamData = hasMuhurthamData;
            this.daysToNextMuhurtham = daysToNextMuhurtham;
            this.nextMuhurthamDateTa = nextMuhurthamDateTa;
            this.nextMuhurthamDateEn = nextMuhurthamDateEn;
            this.nextMuhurthamPirai = nextMuhurthamPirai;
            this.muhurthamShortText = muhurthamShortText;
            this.muhurthamDetailText = muhurthamDetailText;
            this.upcomingMuhurthams = upcomingMuhurthams;
            this.nextFestivalText = nextFestivalText;
            this.lunarText = lunarText;
            this.approxNote = approxNote;
            this.kuralLine = kuralLine;
            this.kuralMeaning = kuralMeaning;
            this.proverb = proverb;
        }
    }

    // Standard Tamil Nadu traditional weekday tables (0 = Sunday .. 6 = Saturday)
    private static final String[] NALLA_NERAM = {
        "07:45 - 08:45", "06:15 - 07:15", "07:45 - 08:45", "09:15 - 10:15",
        "10:45 - 11:45", "09:15 - 10:15", "07:45 - 08:45"
    };

    private static final String[] RAHU_KAALAM = {
        "04:30 - 06:00", "07:30 - 09:00", "03:00 - 04:30", "12:00 - 01:30",
        "01:30 - 03:00", "10:30 - 12:00", "09:00 - 10:30"
    };

    private static final String[] YAMAGANDAM = {
        "12:00 - 01:30", "10:30 - 12:00", "09:00 - 10:30", "07:30 - 09:00",
        "06:00 - 07:30", "03:00 - 04:30", "01:30 - 03:00"
    };

    private static final String[] GULIGAI = {
        "03:00 - 04:30", "01:30 - 03:00", "12:00 - 01:30", "10:30 - 12:00",
        "09:00 - 10:30", "07:30 - 09:00", "06:00 - 07:30"
    };

    private static final String[] GOWRI_MORNING = {
        "10:45 - 11:45", "09:15 - 10:15", "10:45 - 11:45", "06:15 - 07:15",
        "07:45 - 08:45", "06:15 - 07:15", "10:45 - 11:45"
    };

    private static final String[] GOWRI_EVENING = {
        "01:30 - 02:30", "06:30 - 07:30", "04:30 - 05:30", "06:30 - 07:30",
        "06:30 - 07:30", "06:30 - 07:30", "04:30 - 05:30"
    };

    // Approximate monthly sunrise/sunset for Tamil Nadu (Jan..Dec)
    private static final String[] SUNRISE_BY_MONTH = {
        "06:35 AM", "06:31 AM", "06:17 AM", "05:57 AM", "05:45 AM", "05:44 AM",
        "05:51 AM", "05:56 AM", "05:56 AM", "05:57 AM", "06:08 AM", "06:24 AM"
    };
    private static final String[] SUNSET_BY_MONTH = {
        "06:03 PM", "06:18 PM", "06:21 PM", "06:21 PM", "06:28 PM", "06:38 PM",
        "06:40 PM", "06:29 PM", "06:09 PM", "05:49 PM", "05:41 PM", "05:48 PM"
    };

    // Approximate 27-day Nokku Naal reference cycle (NOT an exact astronomical nakshatra calculation)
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

    /** Builds a sorted YYYYMMDD list from the single Muhurtham2027Data source + Dec 2026 tail. */
    private static List<Integer> getAllMuhurthamYmds() {
        List<Integer> list = new ArrayList<>();
        list.add(20261228);
        list.add(20261231);
        for (int m = 0; m < 12; m++) {
            Muhurtham2027Data.MonthInfo info = Muhurtham2027Data.getMonth(m);
            for (int d : info.valarpiraiDays) list.add(20270000 + (m + 1) * 100 + d);
            for (int d : info.theipiraiDays) list.add(20270000 + (m + 1) * 100 + d);
        }
        Collections.sort(list);
        return list;
    }

    public static DayInfo getDayInfo(Calendar cal) {
        int dowIdx = Math.max(0, Math.min(6, cal.get(Calendar.DAY_OF_WEEK) - 1));
        int monthIdx = Math.max(0, Math.min(11, cal.get(Calendar.MONTH)));

        String nalla = NALLA_NERAM[dowIdx];
        String ketta = RAHU_KAALAM[dowIdx];
        String yama = YAMAGANDAM[dowIdx];
        String guligai = GULIGAI[dowIdx];
        String gowriM = GOWRI_MORNING[dowIdx];
        String gowriE = GOWRI_EVENING[dowIdx];
        String sunrise = SUNRISE_BY_MONTH[monthIdx] + " (தோராயமாக)";
        String sunset = SUNSET_BY_MONTH[monthIdx] + " (தோராயமாக)";

        int cycleDay = Math.abs(cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)) % NOKKU_CYCLE.length;
        String nokku = NOKKU_CYCLE[cycleDay] + " (தோராயமாக)";

        TamilDateEngine.TamilDate td = TamilDateEngine.fromCalendar(cal);
        String tamilMonthDate = td.verified ? td.formatCompact(false, false) : "தமிழ் தேதி தரவு இல்லை";
        String paksham = getApproximatePaksham(cal);

        int todayYmd = cal.get(Calendar.YEAR) * 10000
                + (cal.get(Calendar.MONTH) + 1) * 100
                + cal.get(Calendar.DAY_OF_MONTH);

        boolean isToday = false;
        int nextMuhYmd = -1;
        int daysToNext = -1;
        List<String> upcoming = new ArrayList<>();

        for (int ymd : getAllMuhurthamYmds()) {
            int diffDays = TamilDateEngine.daysBetweenYmd(todayYmd, ymd);
            if (diffDays == 0) {
                isToday = true;
            } else if (diffDays > 0) {
                if (nextMuhYmd < 0) {
                    nextMuhYmd = ymd;
                    daysToNext = diffDays;
                }
                if (upcoming.size() < 5) {
                    Calendar mCal = fromYmd(ymd);
                    String pType = FestivalData.getMuhurthamType(
                            mCal.get(Calendar.YEAR), mCal.get(Calendar.MONTH), mCal.get(Calendar.DAY_OF_MONTH));
                    String pTag = "valarpirai".equals(pType) ? " • வளர்பிறை" : ("theipirai".equals(pType) ? " • தேய்பிறை" : "");
                    String label = mCal.get(Calendar.DAY_OF_MONTH) + " "
                            + RasiData.getTamilMonthShort(mCal)
                            + " (" + RasiData.getTamilDayShort(mCal) + pTag + ") — "
                            + diffDays + " நாளில்";
                    upcoming.add(label);
                }
            }
        }

        boolean hasMuhurthamData = (nextMuhYmd > 0);
        String nextDateTa = "";
        String nextDateEn = "";
        String nextPirai = "";
        String shortText;
        String detailText;

        String todayPirai = FestivalData.getMuhurthamType(
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        String todayPiraiTa = "valarpirai".equals(todayPirai) ? "வளர்பிறை "
                : ("theipirai".equals(todayPirai) ? "தேய்பிறை " : "");

        if (hasMuhurthamData) {
            Calendar nextMuh = fromYmd(nextMuhYmd);
            nextDateTa = nextMuh.get(Calendar.DAY_OF_MONTH) + " " + RasiData.getTamilMonthShort(nextMuh);
            nextDateEn = nextMuh.get(Calendar.DAY_OF_MONTH) + " " + RasiData.getEnglishMonthShort(nextMuh);
            nextPirai = FestivalData.getMuhurthamType(
                    nextMuh.get(Calendar.YEAR), nextMuh.get(Calendar.MONTH), nextMuh.get(Calendar.DAY_OF_MONTH));
        }
        String nextPiraiShortTa = "valarpirai".equals(nextPirai) ? "வளர், "
                : ("theipirai".equals(nextPirai) ? "தேய், " : "");
        String nextPiraiFullTa = "valarpirai".equals(nextPirai) ? "வளர்பிறை, "
                : ("theipirai".equals(nextPirai) ? "தேய்பிறை, " : "");

        if (isToday && hasMuhurthamData) {
            shortText = "இன்று " + todayPiraiTa + "முகூர்த்தம் ✓ • அடுத்து: " + nextDateTa + " (" + nextPiraiShortTa + daysToNext + " நா)";
            detailText = "இன்று " + todayPiraiTa + "சுபமுகூர்த்த நாள்! அடுத்தது: "
                    + nextDateTa + " (" + nextPiraiFullTa + daysToNext + " நாட்கள்)";
        } else if (isToday) {
            shortText = "இன்று " + todayPiraiTa + "சுபமுகூர்த்தம் ✓";
            detailText = "இன்று " + todayPiraiTa + "சுபமுகூர்த்த நாள்! (அடுத்த முகூர்த்த தரவு இல்லை)";
        } else if (hasMuhurthamData) {
            shortText = "முகூர்த்தம் இல்லை • அடுத்து: " + nextDateTa + " (" + nextPiraiShortTa + daysToNext + " நா)";
            detailText = "இன்று சுபமுகூர்த்தம் இல்லை. அடுத்தது: "
                    + nextDateTa + " (" + nextPiraiFullTa + "இன்னும் " + daysToNext + " நாட்கள்)";
        } else {
            // Never fabricate a synthetic upcoming Muhurtham date!
            shortText = "சரிபார்க்கப்பட்ட முகூர்த்த தரவு இல்லை";
            detailText = "இந்த தேதிக்குப் பிறகு சரிபார்க்கப்பட்ட சுபமுகூர்த்த தரவு சேர்க்கப்படவில்லை.";
        }

        String nextFestival = getNextFestivalText(cal, todayYmd);
        String lunarText = getLunarCountdownText(cal);
        String approxNote = "குறிப்பு: திதி/பிறை/நோக்கு நாள்/சூரிய உதயம் ஆகியவை தோராயமான offline குறிப்பு மட்டுமே; முக்கிய நிகழ்வுகளுக்கு உள்ளூர் பஞ்சாங்கத்தைப் பார்க்கவும்.";

        int kIdx = Math.abs(cal.get(Calendar.DAY_OF_YEAR)) % KURAL_LINES.length;
        int pIdx = Math.abs(cal.get(Calendar.DAY_OF_YEAR)) % PROVERBS.length;

        return new DayInfo(
                td, tamilMonthDate, paksham, nalla, ketta, yama, guligai, gowriM, gowriE,
                sunrise, sunset, nokku, isToday, hasMuhurthamData, daysToNext,
                nextDateTa, nextDateEn, nextPirai,
                shortText, detailText, upcoming, nextFestival, lunarText, approxNote,
                KURAL_LINES[kIdx], KURAL_MEANINGS[kIdx], PROVERBS[pIdx]
        );
    }

    private static String getLunarCountdownText(Calendar cal) {
        double synodic = 29.530588;
        double phase = FestivalData.getLunarPhase(cal);

        int daysToAmavasai = (int) Math.round(synodic - phase) % 30;
        double half = synodic / 2.0;
        int daysToPournami = (int) Math.round(phase <= half ? (half - phase) : (synodic + half - phase)) % 30;

        String pStr = daysToPournami == 0 ? "இன்று" : (daysToPournami + " நாளில்");
        String aStr = daysToAmavasai == 0 ? "இன்று" : (daysToAmavasai + " நாளில்");
        return "🌕 பௌர்ணமி: " + pStr + "  •  🌑 அமாவாசை: " + aStr + " (தோராயமாக)";
    }

    private static String getApproximatePaksham(Calendar cal) {
        double phase = FestivalData.getLunarPhase(cal);
        return (phase < 14.765 ? "வளர்பிறை" : "தேய்பிறை") + " (தோராயமாக)";
    }

    private static String getNextFestivalText(Calendar fromCal, int todayYmd) {
        FestivalData.EventItem next = FestivalData.findNextFestival(fromCal);
        if (next == null) {
            // Never fabricate a synthetic festival name!
            return "🎉 அடுத்த பண்டிகை தரவு இல்லை";
        }
        int nextYmd = next.year * 10000 + (next.monthIndex + 1) * 100 + next.day;
        int diffDays = TamilDateEngine.daysBetweenYmd(todayYmd, nextYmd);
        Calendar fCal = fromYmd(nextYmd);
        if (diffDays == 0) {
            return "🎉 இன்று: " + next.title;
        }
        String dateStr = next.day + " " + RasiData.getTamilMonthShort(fCal) + " " + next.year;
        return "🎉 அடுத்து: " + next.title + " (" + dateStr + " • " + diffDays + " நாளில்)";
    }

    private static Calendar fromYmd(int ymd) {
        int year = ymd / 10000;
        int month = (ymd / 100) % 100;
        int day = ymd % 100;
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month - 1, day, 0, 0, 0);
        return c;
    }
}
