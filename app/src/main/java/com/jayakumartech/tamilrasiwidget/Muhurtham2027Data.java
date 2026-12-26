package com.jayakumartech.tamilrasiwidget;

import java.util.Calendar;

public final class Muhurtham2027Data {

    public static final class MonthInfo {
        public final int monthIndex; // 0 = Jan .. 11 = Dec
        public final String taName;
        public final String enName;
        public final int[] valarpiraiDays;
        public final int[] theipiraiDays;

        public MonthInfo(int monthIndex, String taName, String enName,
                         int[] valarpiraiDays, int[] theipiraiDays) {
            this.monthIndex = monthIndex;
            this.taName = taName;
            this.enName = enName;
            this.valarpiraiDays = valarpiraiDays;
            this.theipiraiDays = theipiraiDays;
        }

        public int getTotal() {
            return valarpiraiDays.length + theipiraiDays.length;
        }

        public int getValarCount() {
            return valarpiraiDays.length;
        }

        public int getTheiCount() {
            return theipiraiDays.length;
        }

        public String formatDays(int[] days) {
            if (days == null || days.length == 0) {
                return "—";
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < days.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(days[i]);
            }
            return sb.toString();
        }
    }

    // 2027 Suba Muhurtham reference calendar classified by Valarpirai & Theipirai
    // (Offline reference aligned with lunar synodic phases; verify important events with local Panchangam.)
    public static final MonthInfo[] MONTHS_2027 = new MonthInfo[]{
        new MonthInfo(0, "ஜனவரி", "Jan", new int[]{18, 22}, new int[]{25, 28}),
        new MonthInfo(1, "பிப்ரவரி", "Feb", new int[]{10, 14, 18}, new int[]{1, 4, 24}),
        new MonthInfo(2, "மார்ச்", "Mar", new int[]{11, 15, 21}, new int[]{3, 7, 25}),
        new MonthInfo(3, "ஏப்ரல்", "Apr", new int[]{16, 19}, new int[]{22, 26, 29}),
        new MonthInfo(4, "மே", "May", new int[]{7, 12, 16}, new int[]{3, 21, 27}),
        new MonthInfo(5, "ஜூன்", "Jun", new int[]{6, 10, 16}, new int[]{2, 23}),
        new MonthInfo(6, "ஜூலை", "Jul", new int[]{8, 14}, new int[]{4}),
        new MonthInfo(7, "ஆகஸ்ட்", "Aug", new int[]{}, new int[]{19, 23, 27, 30}),
        new MonthInfo(8, "செப்டம்பர்", "Sep", new int[]{3, 8, 12}, new int[]{19, 24}),
        new MonthInfo(9, "அக்டோபர்", "Oct", new int[]{}, new int[]{20, 24, 28}),
        new MonthInfo(10, "நவம்பர்", "Nov", new int[]{3, 7, 11}, new int[]{18, 24, 28}),
        new MonthInfo(11, "டிசம்பர்", "Dec", new int[]{2, 6, 10}, new int[]{15})
    };

    private Muhurtham2027Data() {}

    public static MonthInfo getMonth(int index) {
        int safe = ((index % 12) + 12) % 12;
        return MONTHS_2027[safe];
    }

    public static int getDefaultMonthIndex() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        if (year == 2027) {
            return cal.get(Calendar.MONTH);
        }
        return 0; // January 2027
    }

    public static int getTotalYearCount() {
        int sum = 0;
        for (MonthInfo m : MONTHS_2027) sum += m.getTotal();
        return sum;
    }

    public static int getTotalValarCount() {
        int sum = 0;
        for (MonthInfo m : MONTHS_2027) sum += m.getValarCount();
        return sum;
    }

    public static int getTotalTheiCount() {
        int sum = 0;
        for (MonthInfo m : MONTHS_2027) sum += m.getTheiCount();
        return sum;
    }
}
