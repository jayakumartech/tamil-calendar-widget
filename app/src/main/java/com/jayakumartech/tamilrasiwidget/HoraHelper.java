package com.jayakumartech.tamilrasiwidget;

import java.util.Calendar;

/**
 * Traditional Hora (planetary hour) & live Nalla Neram / Rahu / Yamagandam / Guligai status helper.
 * Uses approximate 6:00 AM sunrise baseline for offline display.
 */
public final class HoraHelper {

    // Chaldean order descending speed: Saturn, Jupiter, Mars, Sun, Venus, Mercury, Moon
    private static final String[] PLANETS_TA = {
        "சனி", "குரு", "செவ்வாய்", "சூரியன்", "சுக்கிரன்", "புதன்", "சந்திரன்"
    };
    private static final String[] PLANETS_EN = {
        "Saturn", "Jupiter", "Mars", "Sun", "Venus", "Mercury", "Moon"
    };
    private static final String[] PLANET_GOOD_TA = {
        "மந்தம் (எச்சரிக்கை)", "மிக சுபம் ★", "சிறு எச்சரிக்கை", "சுபம் (அரசு/தலைமை)",
        "மிக சுபம் ★", "சுபம் (கல்வி/வணிகம்)", "சுபம் (பயணம்/மனஅமைதி)"
    };
    // Day lord index in PLANETS array for Sunday(0)..Saturday(6)
    private static final int[] DAY_LORD_IDX = {3, 6, 2, 5, 1, 4, 0};

    private static final int[][] NALLA_RANGE = {
        {465, 525}, {375, 435}, {465, 525}, {555, 615}, {645, 705}, {555, 615}, {465, 525}
    };
    private static final int[][] RAHU_RANGE = {
        {990, 1080}, {450, 540}, {900, 990}, {720, 810}, {810, 900}, {630, 720}, {540, 630}
    };
    private static final int[][] YAMA_RANGE = {
        {720, 810}, {630, 720}, {540, 630}, {450, 540}, {360, 450}, {900, 990}, {810, 900}
    };
    private static final int[][] GULIGAI_RANGE = {
        {900, 990}, {810, 900}, {720, 810}, {630, 720}, {540, 630}, {450, 540}, {360, 450}
    };

    private HoraHelper() {}

    public static String getCurrentTimeStatus(Calendar now, boolean english) {
        int dow = Math.max(0, Math.min(6, now.get(Calendar.DAY_OF_WEEK) - 1));
        int mins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);

        if (inRange(mins, NALLA_RANGE[dow])) {
            return english ? "🟢 Good Time (Nalla Neram) NOW" : "🟢 இப்போது: நல்ல நேரம்";
        }
        if (inRange(mins, RAHU_RANGE[dow])) {
            return english ? "🔴 Rahu Kaalam NOW" : "🔴 இப்போது: ராகு காலம்";
        }
        if (inRange(mins, YAMA_RANGE[dow])) {
            return english ? "🟠 Yamagandam NOW" : "🟠 இப்போது: எமகண்டம்";
        }
        if (inRange(mins, GULIGAI_RANGE[dow])) {
            return english ? "🟡 Guligai Kaalam NOW" : "🟡 இப்போது: குளிகை காலம்";
        }
        return english ? "⚪ Normal Time" : "⚪ இப்போது: சாதாரண நேரம்";
    }

    public static String getCurrentHoraLine(Calendar now, boolean english) {
        int dow = Math.max(0, Math.min(6, now.get(Calendar.DAY_OF_WEEK) - 1));
        int hour24 = now.get(Calendar.HOUR_OF_DAY);
        // Hours since 6:00 AM baseline
        int offsetHours = (hour24 - 6 + 24) % 24;
        int planetIdx = (DAY_LORD_IDX[dow] + offsetHours) % 7;

        int startH = hour24;
        int endH = (hour24 + 1) % 24;
        String span = String.format("%02d:00–%02d:00", startH, endH);
        if (english) {
            return "⏰ Current Hora: " + PLANETS_EN[planetIdx] + " (" + span + ")";
        }
        return "⏰ தற்போதைய ஹோரை: " + PLANETS_TA[planetIdx] + " (" + span + ") • " + PLANET_GOOD_TA[planetIdx];
    }

    public static String buildDayHoraSchedule(Calendar cal) {
        int dow = Math.max(0, Math.min(6, cal.get(Calendar.DAY_OF_WEEK) - 1));
        int lord = DAY_LORD_IDX[dow];
        StringBuilder sb = new StringBuilder();
        sb.append("இன்றைய பகல் ஹோரை (தோராயமாக — 6 AM அடிப்படை):\n\n");
        for (int i = 0; i < 12; i++) {
            int p = (lord + i) % 7;
            int sh = 6 + i;
            int eh = sh + 1;
            String sStr = formatHour12(sh);
            String eStr = formatHour12(eh);
            sb.append(sStr).append(" – ").append(eStr)
              .append(" : ").append(PLANETS_TA[p])
              .append(" (").append(PLANET_GOOD_TA[p]).append(")\n");
        }
        return sb.toString().trim();
    }

    private static String formatHour12(int h24) {
        int h = h24 % 24;
        String ap = h >= 12 ? "PM" : "AM";
        int h12 = h % 12 == 0 ? 12 : h % 12;
        return h12 + " " + ap;
    }

    private static boolean inRange(int m, int[] range) {
        return m >= range[0] && m < range[1];
    }
}
