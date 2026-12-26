package com.jayakumartech.tamilrasiwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class MuhurthamCalendarWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_PREV_MONTH = "com.jayakumartech.tamilrasiwidget.ACTION_MUH_PREV";
    public static final String ACTION_NEXT_MONTH = "com.jayakumartech.tamilrasiwidget.ACTION_MUH_NEXT";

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
        if (ACTION_PREV_MONTH.equals(action)) {
            int cur = WidgetPrefs.getMuhurthamMonth(context);
            WidgetPrefs.setMuhurthamMonth(context, (cur + 11) % 12);
            updateAllWidgets(context);
        } else if (ACTION_NEXT_MONTH.equals(action)) {
            int cur = WidgetPrefs.getMuhurthamMonth(context);
            WidgetPrefs.setMuhurthamMonth(context, (cur + 1) % 12);
            updateAllWidgets(context);
        }
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, MuhurthamCalendarWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(component);
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    public static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_muhurtham_2027);

        int monthIndex = WidgetPrefs.getMuhurthamMonth(context);
        Muhurtham2027Data.MonthInfo m = Muhurtham2027Data.getMonth(monthIndex);
        boolean en = WidgetPrefs.isEnglish(context);
        String theme = WidgetPrefs.getEffectiveTheme(context);

        views.setInt(R.id.muh_widget_root, "setBackgroundResource", WidgetPrefs.getThemeBackgroundRes(theme));

        if (en) {
            views.setTextViewText(R.id.muh_title, "2027 Suba Muhurtham");
            views.setTextViewText(R.id.muh_month_name, m.enName + " 2027");
            views.setTextViewText(R.id.muh_count_total, "Total: " + m.getTotal());
            views.setTextViewText(R.id.muh_count_valar, "Valar: " + m.getValarCount());
            views.setTextViewText(R.id.muh_count_thei, "Thei: " + m.getTheiCount());
            views.setTextViewText(R.id.muh_valar_dates, "🌕 Valarpirai: " + m.formatDays(m.valarpiraiDays));
            views.setTextViewText(R.id.muh_thei_dates, "🌑 Theipirai: " + m.formatDays(m.theipiraiDays));
        } else {
            views.setTextViewText(R.id.muh_title, "2027 சுபமுகூர்த்தம்");
            views.setTextViewText(R.id.muh_month_name, m.taName + " 2027");
            views.setTextViewText(R.id.muh_count_total, "மொத்தம்: " + m.getTotal());
            views.setTextViewText(R.id.muh_count_valar, "வளர்: " + m.getValarCount());
            views.setTextViewText(R.id.muh_count_thei, "தேய்: " + m.getTheiCount());
            views.setTextViewText(R.id.muh_valar_dates, "🌕 வளர்பிறை: " + m.formatDays(m.valarpiraiDays));
            views.setTextViewText(R.id.muh_thei_dates, "🌑 தேய்பிறை: " + m.formatDays(m.theipiraiDays));
        }

        // Prev month button
        Intent prevIntent = new Intent(context, MuhurthamCalendarWidgetProvider.class);
        prevIntent.setAction(ACTION_PREV_MONTH);
        PendingIntent prevPending = PendingIntent.getBroadcast(
                context, 2000 + appWidgetId, prevIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.muh_btn_prev, prevPending);

        // Next month button
        Intent nextIntent = new Intent(context, MuhurthamCalendarWidgetProvider.class);
        nextIntent.setAction(ACTION_NEXT_MONTH);
        PendingIntent nextPending = PendingIntent.getBroadcast(
                context, 3000 + appWidgetId, nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.muh_btn_next, nextPending);

        // Tap center -> open MainActivity
        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent launchPending = PendingIntent.getActivity(
                context, 4000 + appWidgetId, launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.muh_header_area, launchPending);

        manager.updateAppWidget(appWidgetId, views);
    }
}
