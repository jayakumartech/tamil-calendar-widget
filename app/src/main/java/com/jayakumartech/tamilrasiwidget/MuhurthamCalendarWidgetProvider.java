package com.jayakumartech.tamilrasiwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class MuhurthamCalendarWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_PREV_MONTH = "com.jayakumartech.tamilrasiwidget.ACTION_MUH_PREV";
    public static final String ACTION_NEXT_MONTH = "com.jayakumartech.tamilrasiwidget.ACTION_MUH_NEXT";

    public static final class DayEntry implements Comparable<DayEntry> {
        public final int day;
        public final boolean isValarpirai;
        public final String taDowShort;
        public final String enDow;
        public final String taDateShort;
        public final String enDateShort;

        public DayEntry(int day, boolean isValarpirai, String taDowShort, String enDow,
                        String taDateShort, String enDateShort) {
            this.day = day;
            this.isValarpirai = isValarpirai;
            this.taDowShort = taDowShort;
            this.enDow = enDow;
            this.taDateShort = taDateShort;
            this.enDateShort = enDateShort;
        }

        @Override
        public int compareTo(DayEntry o) {
            return Integer.compare(this.day, o.day);
        }
    }

    private static final String[] TA_DOW_COMPACT = {"ஞா", "தி", "செ", "பு", "வி", "வெ", "ச"};

    private static final int[] SLOT_IDS = {
        R.id.md_slot_0, R.id.md_slot_1, R.id.md_slot_2, R.id.md_slot_3, R.id.md_slot_4, R.id.md_slot_5,
        R.id.md_slot_6, R.id.md_slot_7, R.id.md_slot_8, R.id.md_slot_9, R.id.md_slot_10, R.id.md_slot_11
    };
    private static final int[] NUM_IDS = {
        R.id.md_num_0, R.id.md_num_1, R.id.md_num_2, R.id.md_num_3, R.id.md_num_4, R.id.md_num_5,
        R.id.md_num_6, R.id.md_num_7, R.id.md_num_8, R.id.md_num_9, R.id.md_num_10, R.id.md_num_11
    };
    private static final int[] DOW_IDS = {
        R.id.md_dow_0, R.id.md_dow_1, R.id.md_dow_2, R.id.md_dow_3, R.id.md_dow_4, R.id.md_dow_5,
        R.id.md_dow_6, R.id.md_dow_7, R.id.md_dow_8, R.id.md_dow_9, R.id.md_dow_10, R.id.md_dow_11
    };

    public static List<DayEntry> getSortedEntries(int monthIndex) {
        Muhurtham2027Data.MonthInfo m = Muhurtham2027Data.getMonth(monthIndex);
        List<DayEntry> entries = new ArrayList<>();
        Calendar c = Calendar.getInstance();

        for (int d : m.valarpiraiDays) {
            c.clear();
            c.set(2027, m.monthIndex, d);
            int dowIdx = Math.max(0, Math.min(6, c.get(Calendar.DAY_OF_WEEK) - 1));
            TamilDateEngine.TamilDate td = TamilDateEngine.fromYmd(2027, m.monthIndex, d);
            entries.add(new DayEntry(
                    d, true, TA_DOW_COMPACT[dowIdx], RasiData.getEnglishDayShort(c),
                    td.verified ? td.formatShort(false, false) : "",
                    td.verified ? td.formatShort(true, false) : ""
            ));
        }
        for (int d : m.theipiraiDays) {
            c.clear();
            c.set(2027, m.monthIndex, d);
            int dowIdx = Math.max(0, Math.min(6, c.get(Calendar.DAY_OF_WEEK) - 1));
            TamilDateEngine.TamilDate td = TamilDateEngine.fromYmd(2027, m.monthIndex, d);
            entries.add(new DayEntry(
                    d, false, TA_DOW_COMPACT[dowIdx], RasiData.getEnglishDayShort(c),
                    td.verified ? td.formatShort(false, false) : "",
                    td.verified ? td.formatShort(true, false) : ""
            ));
        }
        Collections.sort(entries);
        return entries;
    }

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
        if (ids.length > 0) {
            Intent updateIntent = new Intent(context, MuhurthamCalendarWidgetProvider.class);
            updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            context.sendBroadcast(updateIntent);
        }
    }

    public static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_muhurtham_2027);

        int monthIndex = WidgetPrefs.getMuhurthamMonth(context);
        Muhurtham2027Data.MonthInfo m = Muhurtham2027Data.getMonth(monthIndex);
        boolean en = WidgetPrefs.isMuhEnglish(context);
        boolean showLegend = WidgetPrefs.isMuhShowLegend(context);
        String theme = WidgetPrefs.getMuhTheme(context);

        views.setInt(R.id.muh_widget_root, "setBackgroundResource", WidgetPrefs.getThemeBackgroundRes(theme));

        String tamilSpan = TamilDateEngine.getTamilMonthRangeLabel(2027, monthIndex, en);
        if (en) {
            views.setTextViewText(R.id.muh_month_name, m.enName + " 2027 • " + tamilSpan);
            views.setTextViewText(R.id.muh_summary_line,
                    "Muhurtham: " + m.getTotal() + "  •  Valar: " + m.getValarCount() + "  •  Thei: " + m.getTheiCount());
            views.setTextViewText(R.id.muh_legend_line, "⭕ Valarpirai    ▫ Theipirai");
        } else {
            views.setTextViewText(R.id.muh_month_name, m.taName + " 2027 • " + tamilSpan);
            views.setTextViewText(R.id.muh_summary_line,
                    "முகூர்த்தம்: " + m.getTotal() + "  •  வளர்: " + m.getValarCount() + "  •  தேய்: " + m.getTheiCount());
            views.setTextViewText(R.id.muh_legend_line, "⭕ வளர்பிறை    ▫ தேய்பிறை");
        }
        views.setViewVisibility(R.id.muh_legend_line, showLegend ? View.VISIBLE : View.GONE);

        List<DayEntry> entries = getSortedEntries(monthIndex);
        views.setViewVisibility(R.id.md_row_1, entries.size() > 6 ? View.VISIBLE : View.GONE);

        for (int i = 0; i < SLOT_IDS.length; i++) {
            if (i < entries.size()) {
                DayEntry e = entries.get(i);
                views.setViewVisibility(SLOT_IDS[i], View.VISIBLE);
                views.setTextViewText(NUM_IDS[i], String.valueOf(e.day));
                String dow = en ? e.enDow : e.taDowShort;
                String tDate = en ? e.enDateShort : e.taDateShort;
                views.setTextViewText(DOW_IDS[i], tDate.isEmpty() ? dow : (tDate + " • " + dow));

                if (e.isValarpirai) {
                    views.setInt(NUM_IDS[i], "setBackgroundResource", R.drawable.bg_muh_circle_valar);
                    views.setTextColor(NUM_IDS[i], Color.parseColor("#FEF08A"));
                    views.setTextColor(DOW_IDS[i], Color.parseColor("#FEF08A"));
                } else {
                    views.setInt(NUM_IDS[i], "setBackgroundResource", R.drawable.bg_muh_plain_thei);
                    views.setTextColor(NUM_IDS[i], Color.parseColor("#F1F5F9"));
                    views.setTextColor(DOW_IDS[i], Color.parseColor("#CBD5E1"));
                }
            } else {
                views.setViewVisibility(SLOT_IDS[i], View.GONE);
            }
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

        // Tap center -> open MainActivity directly on Month tab
        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.putExtra("open_tab", 1);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent launchPending = PendingIntent.getActivity(
                context, 4000 + appWidgetId, launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.muh_header_area, launchPending);

        manager.updateAppWidget(appWidgetId, views);
    }
}
