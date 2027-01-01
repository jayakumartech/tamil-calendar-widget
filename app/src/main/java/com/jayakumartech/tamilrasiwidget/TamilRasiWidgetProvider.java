package com.jayakumartech.tamilrasiwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;

public class TamilRasiWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.jayakumartech.tamilrasiwidget.ACTION_REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_POWER_CONNECTED.equals(action)
                || Intent.ACTION_POWER_DISCONNECTED.equals(action)
                || Intent.ACTION_BATTERY_LOW.equals(action)
                || Intent.ACTION_BATTERY_OKAY.equals(action)) {
            updateAllWidgets(context);
            if (ACTION_REFRESH.equals(action)) {
                WeatherHelper.refreshAsync(context, null);
            }
        }
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, TamilRasiWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(component);
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
        if (ids.length > 0) {
            Intent updateIntent = new Intent(context, TamilRasiWidgetProvider.class);
            updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            context.sendBroadcast(updateIntent);
        }
    }

    public static int getBatteryPercent(Context context) {
        try {
            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int cap = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (cap >= 0 && cap <= 100) {
                    return cap;
                }
            }
        } catch (Exception ignored) {}
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent status = context.getApplicationContext().registerReceiver(null, filter);
            if (status != null) {
                int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                if (level >= 0 && scale > 0) {
                    return (level * 100) / scale;
                }
            }
        } catch (Exception ignored) {}
        return -1;
    }

    public static String getBatteryBadgeText(Context context) {
        int pct = getBatteryPercent(context);
        if (pct < 0) return "🔋 --";
        boolean charging = false;
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent status = context.getApplicationContext().registerReceiver(null, filter);
            if (status != null) {
                int st = status.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                charging = (st == BatteryManager.BATTERY_STATUS_CHARGING
                        || st == BatteryManager.BATTERY_STATUS_FULL);
            }
        } catch (Exception ignored) {}
        return (charging ? "⚡ " : "🔋 ") + pct + "%";
    }

    public static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_tamil_rasi);

        Calendar cal = Calendar.getInstance();
        boolean en = WidgetPrefs.isEnglish(context);
        boolean use24h = WidgetPrefs.isUse24Hour(context);

        String dayName = en ? RasiData.getEnglishDayShort(cal) : RasiData.getTamilDayShort(cal);
        String monthName = en ? RasiData.getEnglishMonthShort(cal) : RasiData.getTamilMonthShort(cal);
        int dayNum = cal.get(Calendar.DAY_OF_MONTH);

        PanchangamData.DayInfo dayInfo = PanchangamData.getDayInfo(cal);

        views.setCharSequence(R.id.widget_clock, "setFormat12Hour", use24h ? "HH:mm" : "h:mm");
        views.setCharSequence(R.id.widget_clock, "setFormat24Hour", use24h ? "HH:mm" : "h:mm");
        views.setCharSequence(R.id.widget_period, "setFormat12Hour", use24h ? "" : "a");
        views.setCharSequence(R.id.widget_period, "setFormat24Hour", use24h ? "" : "a");

        String dateLine = dayName + " • " + dayNum + " " + monthName + " • " + dayInfo.tamilMonthDate;
        views.setTextViewText(R.id.widget_date_line, dateLine);
        views.setTextViewText(R.id.widget_cal_month, monthName);
        views.setTextViewText(R.id.widget_cal_day, String.format(Locale.US, "%02d", dayNum));

        String shortNokku = dayInfo.nokkuNaal
                .replace(" (தோராயமாக)", "")
                .replace(" நாள்", "")
                .trim();
        views.setTextViewText(R.id.widget_nokku_badge, shortNokku);

        views.setTextViewText(R.id.widget_battery_badge, getBatteryBadgeText(context));
        views.setTextViewText(R.id.widget_weather_badge, WidgetPrefs.getWeatherCache(context));

        if (en) {
            views.setTextViewText(R.id.widget_nalla_neram, "Good: " + dayInfo.nallaNeram);
            views.setTextViewText(R.id.widget_ketta_neram, "Rahu: " + dayInfo.kettaNeram);
            String todayPirai = FestivalData.getMuhurthamType(
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), dayNum);
            String todayTag = "valarpirai".equals(todayPirai) ? "Valarpirai "
                    : ("theipirai".equals(todayPirai) ? "Theipirai " : "");
            String nextTag = "valarpirai".equals(dayInfo.nextMuhurthamPirai) ? "Valar, "
                    : ("theipirai".equals(dayInfo.nextMuhurthamPirai) ? "Thei, " : "");
            String muh;
            if (!dayInfo.hasMuhurthamData) {
                muh = dayInfo.isMuhurthamToday ? (todayTag + "Muhurtham Today ✓") : "No verified Muhurtham data";
            } else if (dayInfo.isMuhurthamToday) {
                muh = todayTag + "Muhurtham ✓ • Next: " + dayInfo.nextMuhurthamDateEn + " (" + nextTag + dayInfo.daysToNextMuhurtham + "d)";
            } else {
                muh = "No Muhurtham • Next: " + dayInfo.nextMuhurthamDateEn + " (" + nextTag + dayInfo.daysToNextMuhurtham + "d)";
            }
            views.setTextViewText(R.id.widget_muhurtham_status, muh);
        } else {
            views.setTextViewText(R.id.widget_nalla_neram, "நல்ல: " + dayInfo.nallaNeram);
            views.setTextViewText(R.id.widget_ketta_neram, "கெட்ட: " + dayInfo.kettaNeram);
            views.setTextViewText(R.id.widget_muhurtham_status, dayInfo.muhurthamShortText);
        }

        String defaultKey = WidgetPrefs.getDefaultRasi(context);
        String theme = WidgetPrefs.getEffectiveTheme(context);
        RasiData.Rasi rasi = RasiData.getByKey(defaultKey);

        int idx = RasiData.getDailyIndex(cal, rasi.messages.length);
        int trendIdx = RasiData.getDailyIndex(cal, rasi.trends.length);
        int luckyNum = RasiData.getDailyLuckyNumber(rasi, cal);

        views.setInt(R.id.widget_root, "setBackgroundResource", WidgetPrefs.getThemeBackgroundRes(theme));
        views.setTextViewText(R.id.widget_rasi_icon, rasi.icon);
        String rasiLabel = en ? RasiData.getEnglishRasiName(rasi.key) : rasi.name;
        views.setTextViewText(R.id.widget_rasi_name, rasiLabel + " ★");
        views.setTextViewText(R.id.widget_lucky_chip, (en ? "No. " : "எண் ") + luckyNum);
        views.setTextViewText(R.id.widget_rasi_trend, rasi.trends[trendIdx]);
        views.setTextViewText(R.id.widget_rasi_text, rasi.messages[idx]);

        // Configurable font scale (0=small, 1=normal, 2=large)
        int fScale = WidgetPrefs.getWidgetFontScale(context);
        float mult = fScale == 0 ? 0.88f : (fScale == 2 ? 1.14f : 1.0f);
        views.setTextViewTextSize(R.id.widget_date_line, android.util.TypedValue.COMPLEX_UNIT_SP, 11.5f * mult);
        views.setTextViewTextSize(R.id.widget_nalla_neram, android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f * mult);
        views.setTextViewTextSize(R.id.widget_ketta_neram, android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f * mult);
        views.setTextViewTextSize(R.id.widget_muhurtham_status, android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f * mult);
        views.setTextViewTextSize(R.id.widget_rasi_name, android.util.TypedValue.COMPLEX_UNIT_SP, 11.5f * mult);
        views.setTextViewTextSize(R.id.widget_rasi_text, android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f * mult);

        // Tap anywhere on widget -> open MainActivity
        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent launchPending = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_root, launchPending);

        // Tap calendar leaf -> instant refresh (battery %, date, theme, Rasi)
        Intent refreshIntent = new Intent(context, TamilRasiWidgetProvider.class);
        refreshIntent.setAction(ACTION_REFRESH);
        PendingIntent refreshPending = PendingIntent.getBroadcast(
                context,
                1000 + appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_cal_leaf, refreshPending);
        views.setOnClickPendingIntent(R.id.widget_battery_badge, refreshPending);
        views.setOnClickPendingIntent(R.id.widget_weather_badge, refreshPending);

        manager.updateAppWidget(appWidgetId, views);
    }
}
