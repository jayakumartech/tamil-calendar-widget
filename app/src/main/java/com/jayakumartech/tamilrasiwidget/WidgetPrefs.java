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

    public static final String LANG_TA = "ta";
    public static final String LANG_EN = "en";

    private static final String PREFS_NAME = "tamil_rasi_widget_prefs";
    private static final String KEY_DEFAULT_RASI = "default_rasi";
    private static final String KEY_THEME = "widget_theme";
    private static final String KEY_AUTO_NIGHT = "auto_night_mode";
    private static final String KEY_USER_NOTE = "user_note";
    private static final String KEY_LANGUAGE = "app_language";
    private static final String KEY_USE_24H = "use_24h_clock";
    private static final String KEY_MUHURTHAM_MONTH = "muhurtham_2027_month";

    private WidgetPrefs() {}

    public static String getDefaultRasi(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_DEFAULT_RASI, "mesham");
    }

    public static void setDefaultRasi(Context context, String rasiKey) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_DEFAULT_RASI, rasiKey).apply();
    }

    public static String getTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_THEME, THEME_ROYAL);
    }

    public static void setTheme(Context context, String theme) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    public static boolean isAutoNightMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_AUTO_NIGHT, false);
    }

    public static void setAutoNightMode(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_AUTO_NIGHT, enabled).apply();
    }

    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANG_TA);
    }

    public static boolean isEnglish(Context context) {
        return LANG_EN.equals(getLanguage(context));
    }

    public static void setLanguage(Context context, String lang) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, LANG_EN.equals(lang) ? LANG_EN : LANG_TA).apply();
    }

    public static boolean isUse24Hour(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_USE_24H, false);
    }

    public static void setUse24Hour(Context context, boolean use24h) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_USE_24H, use24h).apply();
    }

    public static String getUserNote(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_NOTE, "");
    }

    public static void setUserNote(Context context, String note) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_USER_NOTE, note == null ? "" : note.trim()).apply();
    }

    public static int getMuhurthamMonth(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_MUHURTHAM_MONTH, Muhurtham2027Data.getDefaultMonthIndex());
    }

    public static void setMuhurthamMonth(Context context, int monthIndex) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int safe = ((monthIndex % 12) + 12) % 12;
        prefs.edit().putInt(KEY_MUHURTHAM_MONTH, safe).apply();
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

    public static int getThemeBackgroundRes(String theme) {
        if (THEME_SUNSET.equals(theme)) {
            return R.drawable.bg_widget_sunset;
        }
        if (THEME_OCEAN.equals(theme)) {
            return R.drawable.bg_widget_ocean;
        }
        if (THEME_GLASS.equals(theme)) {
            return R.drawable.bg_widget_glass;
        }
        if (THEME_GOLD.equals(theme)) {
            return R.drawable.bg_widget_gold;
        }
        return R.drawable.bg_widget_royal;
    }
}
