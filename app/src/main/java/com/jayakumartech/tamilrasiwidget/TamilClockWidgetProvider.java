package com.jayakumartech.tamilrasiwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;

/**
 * 5th Home Screen Widget: Tamil Analog + Digital Clock with Date Card & Valarpirai/Theipirai Muhurtham status.
 */
public class TamilClockWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_REFRESH_CLOCK = "com.jayakumartech.tamilrasiwidget.ACTION_CLOCK_REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH_CLOCK.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            updateAllWidgets(context);
        }
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, TamilClockWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(component);
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
        if (ids.length > 0) {
            Intent updateIntent = new Intent(context, TamilClockWidgetProvider.class);
            updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            context.sendBroadcast(updateIntent);
        }
    }

    public static int getClockLayoutRes(int style) {
        if (style == 1) return R.layout.widget_tamil_clock_1;
        if (style == 2) return R.layout.widget_tamil_clock_2;
        if (style == 3) return R.layout.widget_tamil_clock_3;
        if (style == 4) return R.layout.widget_tamil_clock_4;
        if (style == 5) return R.layout.widget_tamil_clock_5;
        return R.layout.widget_tamil_clock;
    }

    public static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        int style = WidgetPrefs.getClockStyle(context);
        RemoteViews views = new RemoteViews(context.getPackageName(), getClockLayoutRes(style));

        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        boolean en = WidgetPrefs.isEnglish(context);
        boolean use24h = WidgetPrefs.isUse24Hour(context);

        String gregStr = String.format(Locale.US, "%02d-%02d-%04d", day, month + 1, year);
        views.setTextViewText(R.id.tcw_greg_date, gregStr);

        TamilDateEngine.TamilDate td = TamilDateEngine.fromCalendar(cal);
        if (td.verified) {
            String tStr = (en ? td.monthEn : td.monthTa) + " - " + td.day;
            views.setTextViewText(R.id.tcw_tamil_date, tStr);
        } else {
            views.setTextViewText(R.id.tcw_tamil_date, en ? "Tamil Calendar" : "தமிழ் நாட்காட்டி");
        }

        String dowStr = en ? RasiData.getEnglishDayShort(cal) : RasiData.getTamilDayFull(cal);
        views.setTextViewText(R.id.tcw_weekday, dowStr);

        // Muhurtham with explicit Valarpirai / Theipirai label
        PanchangamData.DayInfo dayInfo = PanchangamData.getDayInfo(cal);
        String todayPirai = FestivalData.getMuhurthamType(year, month, day);
        String muhText;
        int muhColor;
        if (todayPirai != null) {
            boolean isValar = "valarpirai".equals(todayPirai);
            if (en) {
                muhText = isValar ? "⭕ Valarpirai Muhurtham ✓" : "▫ Theipirai Muhurtham ✓";
            } else {
                muhText = isValar ? "⭕ வளர்பிறை முகூர்த்தம் ✓" : "▫ தேய்பிறை முகூர்த்தம் ✓";
            }
            muhColor = isValar ? Color.parseColor("#047857") : Color.parseColor("#334155");
        } else if (dayInfo.hasMuhurthamData) {
            String nextPirai = dayInfo.nextMuhurthamPirai;
            if (en) {
                String pTag = "valarpirai".equals(nextPirai) ? "Valarpirai" : ("theipirai".equals(nextPirai) ? "Theipirai" : "");
                muhText = "Next: " + dayInfo.nextMuhurthamDateEn + (pTag.isEmpty() ? "" : " (" + pTag + ")");
            } else {
                String pTag = "valarpirai".equals(nextPirai) ? "வளர்பிறை" : ("theipirai".equals(nextPirai) ? "தேய்பிறை" : "");
                muhText = "அடுத்து: " + dayInfo.nextMuhurthamDateTa + (pTag.isEmpty() ? "" : " (" + pTag + ")");
            }
            muhColor = Color.parseColor("#92400E");
        } else {
            muhText = en ? "No Muhurtham today" : "இன்று முகூர்த்தம் இல்லை";
            muhColor = Color.parseColor("#64748B");
        }
        views.setTextViewText(R.id.tcw_muhurtham, muhText);
        views.setTextColor(R.id.tcw_muhurtham, muhColor);

        views.setTextViewText(R.id.tcw_brand_label, en ? "Tamil Calendar" : "தமிழ் நாட்காட்டி");

        String fmt = (style == 3 || style == 4)
                ? (use24h ? "ss" : "ss a")
                : (use24h ? "HH:mm:ss" : "hh:mm:ss a");
        views.setCharSequence(R.id.tcw_digital_clock, "setFormat12Hour", fmt);
        views.setCharSequence(R.id.tcw_digital_clock, "setFormat24Hour", fmt);
        if (style == 3) {
            String hm = use24h ? "HH:mm" : "hh:mm";
            views.setCharSequence(R.id.tcw_big_hm, "setFormat12Hour", hm);
            views.setCharSequence(R.id.tcw_big_hm, "setFormat24Hour", hm);
        } else if (style == 4) {
            String hf = use24h ? "HH" : "hh";
            views.setCharSequence(R.id.tcw_flip_hour, "setFormat12Hour", hf);
            views.setCharSequence(R.id.tcw_flip_hour, "setFormat24Hour", hf);
        }

        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent launchPending = PendingIntent.getActivity(
                context,
                5000 + appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.tcw_root, launchPending);

        Intent refreshIntent = new Intent(context, TamilClockWidgetProvider.class);
        refreshIntent.setAction(ACTION_REFRESH_CLOCK);
        PendingIntent refreshPending = PendingIntent.getBroadcast(
                context,
                5500 + appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.tcw_date_card, refreshPending);

        manager.updateAppWidget(appWidgetId, views);
    }
}
