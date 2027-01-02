package com.jayakumartech.tamilrasiwidget;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;

public final class WidgetPrefs {

    public static final String THEME_ROYAL = "royal";
    public static final String THEME_SUNSET = "sunset";
    public static final String THEME_OCEAN = "ocean";
    public static final String THEME_GLASS = "glass";
    public static final String THEME_GOLD = "gold";
    public static final String THEME_EMERALD = "emerald";
    public static final String THEME_CRIMSON = "crimson";
    public static final String THEME_MIDNIGHT = "midnight";
    public static final String THEME_HERITAGE = "heritage";

    public static final String[] ALL_THEME_KEYS = {
        THEME_ROYAL, THEME_SUNSET, THEME_OCEAN, THEME_EMERALD,
        THEME_CRIMSON, THEME_MIDNIGHT, THEME_GLASS, THEME_GOLD
    };

    public static final String LANG_TA = "ta";
    public static final String LANG_EN = "en";

    private static final String PREFS_NAME = "tamil_rasi_widget_prefs";

    // Main Widget (1st widget) prefs
    private static final String KEY_DEFAULT_RASI = "default_rasi";
    private static final String KEY_THEME = "widget_theme";
    private static final String KEY_AUTO_NIGHT = "auto_night_mode";
    private static final String KEY_USER_NOTE = "user_note";
    private static final String KEY_LANGUAGE = "app_language";
    private static final String KEY_USE_24H = "use_24h_clock";

    // Secondary Widget (2027 Suba Muhurtham Calendar widget) independent prefs
    private static final String KEY_MUHURTHAM_MONTH = "muhurtham_2027_month";
    private static final String KEY_MUH_THEME = "muh_widget_theme";
    private static final String KEY_MUH_LANGUAGE = "muh_widget_language";
    private static final String KEY_MUH_SHOW_LEGEND = "muh_widget_show_legend";
    private static final String KEY_CLOCK_STYLE = "clock_widget_style";
    private static final String KEY_IGNORED_UPDATE = "ignored_update_tag";
    private static final String KEY_DAILY_ALERT_ENABLED = "daily_alert_enabled";
    private static final String KEY_DAILY_ALERT_HOUR = "daily_alert_hour";
    private static final String KEY_DAILY_ALERT_MIN = "daily_alert_min";
    private static final String KEY_WEATHER_CITY = "weather_city_index";
    private static final String KEY_WEATHER_CACHE = "weather_cache_text";
    private static final String KEY_COUNTDOWN_TITLE = "custom_countdown_title";
    private static final String KEY_COUNTDOWN_MILLIS = "custom_countdown_millis";
    private static final String KEY_APP_DARK_MODE = "app_dark_mode";

    // v7.1 Dual Calendar & Everyday Utility prefs (additive, preserves all existing data)
    public static final String CAL_MODE_DUAL = "dual";
    public static final String CAL_MODE_TA = "ta";
    public static final String CAL_MODE_EN = "en";
    private static final String KEY_CAL_DISPLAY_MODE = "cal_display_mode";
    private static final String KEY_CAL_TAMIL_NUMERALS = "cal_tamil_numerals";
    private static final String KEY_CAL_FIRST_DAY = "cal_first_day_of_week";
    private static final String KEY_MONTHLY_BUDGET = "expense_monthly_budget";
    private static final String KEY_WIDGET_FONT_SCALE = "widget_font_scale"; // 0=small, 1=normal, 2=large
    private static final String KEY_WIDGET_BG_ALPHA = "widget_bg_alpha";     // 100, 80, 60

    private WidgetPrefs() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ---------- Main Widget ----------
    public static String getDefaultRasi(Context context) {
        return prefs(context).getString(KEY_DEFAULT_RASI, "mesham");
    }

    public static void setDefaultRasi(Context context, String rasiKey) {
        prefs(context).edit().putString(KEY_DEFAULT_RASI, rasiKey).commit();
    }

    public static String getTheme(Context context) {
        return prefs(context).getString(KEY_THEME, THEME_ROYAL);
    }

    public static void setTheme(Context context, String theme) {
        // Use commit() so home screen widget immediately reads the new theme synchronously.
        // Also disable auto-night override when the user explicitly picks a color.
        prefs(context).edit()
                .putString(KEY_THEME, theme)
                .putBoolean(KEY_AUTO_NIGHT, false)
                .commit();
    }

    public static boolean isAutoNightMode(Context context) {
        return prefs(context).getBoolean(KEY_AUTO_NIGHT, false);
    }

    public static void setAutoNightMode(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_AUTO_NIGHT, enabled).commit();
    }

    public static String getLanguage(Context context) {
        return prefs(context).getString(KEY_LANGUAGE, LANG_TA);
    }

    public static boolean isEnglish(Context context) {
        return LANG_EN.equals(getLanguage(context));
    }

    public static void setLanguage(Context context, String lang) {
        prefs(context).edit().putString(KEY_LANGUAGE, LANG_EN.equals(lang) ? LANG_EN : LANG_TA).commit();
    }

    public static boolean isUse24Hour(Context context) {
        return prefs(context).getBoolean(KEY_USE_24H, false);
    }

    public static void setUse24Hour(Context context, boolean use24h) {
        prefs(context).edit().putBoolean(KEY_USE_24H, use24h).commit();
    }

    public static String getUserNote(Context context) {
        return prefs(context).getString(KEY_USER_NOTE, "");
    }

    public static void setUserNote(Context context, String note) {
        prefs(context).edit().putString(KEY_USER_NOTE, note == null ? "" : note.trim()).commit();
    }

    public static String getEffectiveTheme(Context context) {
        if (isAutoNightMode(context)) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            if (hour >= 18 || hour < 6) {
                return THEME_GLASS;
            }
        }
        return getTheme(context);
    }

    // ---------- Secondary Widget (2027 Suba Muhurtham Calendar) ----------
    public static int getMuhurthamMonth(Context context) {
        return prefs(context).getInt(KEY_MUHURTHAM_MONTH, Muhurtham2027Data.getDefaultMonthIndex());
    }

    public static void setMuhurthamMonth(Context context, int monthIndex) {
        int safe = ((monthIndex % 12) + 12) % 12;
        prefs(context).edit().putInt(KEY_MUHURTHAM_MONTH, safe).commit();
    }

    public static String getMuhTheme(Context context) {
        return prefs(context).getString(KEY_MUH_THEME, THEME_MIDNIGHT);
    }

    public static void setMuhTheme(Context context, String theme) {
        prefs(context).edit().putString(KEY_MUH_THEME, theme).commit();
    }

    public static String getMuhLanguage(Context context) {
        return prefs(context).getString(KEY_MUH_LANGUAGE, LANG_TA);
    }

    public static boolean isMuhEnglish(Context context) {
        return LANG_EN.equals(getMuhLanguage(context));
    }

    public static void setMuhLanguage(Context context, String lang) {
        prefs(context).edit().putString(KEY_MUH_LANGUAGE, LANG_EN.equals(lang) ? LANG_EN : LANG_TA).commit();
    }

    public static boolean isMuhShowLegend(Context context) {
        return prefs(context).getBoolean(KEY_MUH_SHOW_LEGEND, true);
    }

    public static void setMuhShowLegend(Context context, boolean show) {
        prefs(context).edit().putBoolean(KEY_MUH_SHOW_LEGEND, show).commit();
    }

    public static int getClockStyle(Context context) {
        return Math.max(0, Math.min(5, prefs(context).getInt(KEY_CLOCK_STYLE, 0)));
    }

    public static void setClockStyle(Context context, int style) {
        int safe = Math.max(0, Math.min(5, style));
        prefs(context).edit().putInt(KEY_CLOCK_STYLE, safe).commit();
    }

    public static String getIgnoredUpdateTag(Context context) {
        return prefs(context).getString(KEY_IGNORED_UPDATE, "");
    }

    public static void setIgnoredUpdateTag(Context context, String tag) {
        prefs(context).edit().putString(KEY_IGNORED_UPDATE, tag == null ? "" : tag).commit();
    }

    public static boolean isDailyAlertEnabled(Context context) {
        return prefs(context).getBoolean(KEY_DAILY_ALERT_ENABLED, false);
    }

    public static void setDailyAlertEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_DAILY_ALERT_ENABLED, enabled).commit();
    }

    public static int getDailyAlertHour(Context context) {
        return prefs(context).getInt(KEY_DAILY_ALERT_HOUR, 7);
    }

    public static int getDailyAlertMinute(Context context) {
        return prefs(context).getInt(KEY_DAILY_ALERT_MIN, 0);
    }

    public static void setDailyAlertTime(Context context, int hour, int minute) {
        prefs(context).edit()
                .putInt(KEY_DAILY_ALERT_HOUR, hour)
                .putInt(KEY_DAILY_ALERT_MIN, minute)
                .commit();
    }

    public static int getWeatherCityIndex(Context context) {
        return prefs(context).getInt(KEY_WEATHER_CITY, 0);
    }

    public static void setWeatherCityIndex(Context context, int index) {
        prefs(context).edit().putInt(KEY_WEATHER_CITY, index).commit();
    }

    public static String getWeatherCache(Context context) {
        return prefs(context).getString(KEY_WEATHER_CACHE, "☀️ --°");
    }

    public static void setWeatherCache(Context context, String text) {
        prefs(context).edit().putString(KEY_WEATHER_CACHE, text).commit();
    }

    public static String getCountdownTitle(Context context) {
        return prefs(context).getString(KEY_COUNTDOWN_TITLE, "");
    }

    public static long getCountdownMillis(Context context) {
        return prefs(context).getLong(KEY_COUNTDOWN_MILLIS, 0L);
    }

    public static void setCountdown(Context context, String title, long millis) {
        prefs(context).edit()
                .putString(KEY_COUNTDOWN_TITLE, title == null ? "" : title.trim())
                .putLong(KEY_COUNTDOWN_MILLIS, millis)
                .commit();
    }

    public static void clearCountdown(Context context) {
        prefs(context).edit()
                .remove(KEY_COUNTDOWN_TITLE)
                .remove(KEY_COUNTDOWN_MILLIS)
                .commit();
    }

    public static boolean isAppDarkMode(Context context) {
        return prefs(context).getBoolean(KEY_APP_DARK_MODE, false);
    }

    public static void setAppDarkMode(Context context, boolean dark) {
        prefs(context).edit().putBoolean(KEY_APP_DARK_MODE, dark).commit();
    }

    public static String getCalDisplayMode(Context context) {
        return prefs(context).getString(KEY_CAL_DISPLAY_MODE, CAL_MODE_DUAL);
    }

    public static void setCalDisplayMode(Context context, String mode) {
        prefs(context).edit().putString(KEY_CAL_DISPLAY_MODE, mode).commit();
    }

    public static boolean isCalTamilNumerals(Context context) {
        return prefs(context).getBoolean(KEY_CAL_TAMIL_NUMERALS, false);
    }

    public static void setCalTamilNumerals(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_CAL_TAMIL_NUMERALS, enabled).commit();
    }

    public static int getCalFirstDayOfWeek(Context context) {
        return prefs(context).getInt(KEY_CAL_FIRST_DAY, Calendar.SUNDAY);
    }

    public static void setCalFirstDayOfWeek(Context context, int dow) {
        prefs(context).edit().putInt(KEY_CAL_FIRST_DAY, dow == Calendar.MONDAY ? Calendar.MONDAY : Calendar.SUNDAY).commit();
    }

    public static int getMonthlyBudget(Context context) {
        return prefs(context).getInt(KEY_MONTHLY_BUDGET, 0);
    }

    public static void setMonthlyBudget(Context context, int budget) {
        prefs(context).edit().putInt(KEY_MONTHLY_BUDGET, Math.max(0, budget)).commit();
    }

    public static int getWidgetFontScale(Context context) {
        return prefs(context).getInt(KEY_WIDGET_FONT_SCALE, 1); // 0=small, 1=normal, 2=large
    }

    public static void setWidgetFontScale(Context context, int scale) {
        int safe = Math.max(0, Math.min(2, scale));
        prefs(context).edit().putInt(KEY_WIDGET_FONT_SCALE, safe).commit();
    }

    public static int getWidgetBgAlpha(Context context) {
        return prefs(context).getInt(KEY_WIDGET_BG_ALPHA, 100);
    }

    public static void setWidgetBgAlpha(Context context, int alpha) {
        prefs(context).edit().putInt(KEY_WIDGET_BG_ALPHA, Math.max(40, Math.min(100, alpha))).commit();
    }

    public static int getThemeBackgroundRes(String theme) {
        if (THEME_SUNSET.equals(theme)) return R.drawable.bg_widget_sunset;
        if (THEME_OCEAN.equals(theme)) return R.drawable.bg_widget_ocean;
        if (THEME_GLASS.equals(theme)) return R.drawable.bg_widget_glass;
        if (THEME_GOLD.equals(theme)) return R.drawable.bg_widget_gold;
        if (THEME_EMERALD.equals(theme)) return R.drawable.bg_widget_emerald;
        if (THEME_CRIMSON.equals(theme)) return R.drawable.bg_widget_crimson;
        if (THEME_MIDNIGHT.equals(theme)) return R.drawable.bg_widget_midnight;
        if (THEME_HERITAGE.equals(theme)) return R.drawable.bg_widget_heritage;
        return R.drawable.bg_widget_royal;
    }
}
