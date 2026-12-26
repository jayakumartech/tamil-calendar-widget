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

import java.util.Calendar;

public class MuhurthamCalendarWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_PREV_MONTH = "com.jayakumartech.tamilrasiwidget.ACTION_MUH_PREV";
    public static final String ACTION_NEXT_MONTH = "com.jayakumartech.tamilrasiwidget.ACTION_MUH_NEXT";

    private static final int[] CELL_IDS = {
        R.id.mc_0,  R.id.mc_1,  R.id.mc_2,  R.id.mc_3,  R.id.mc_4,  R.id.mc_5,  R.id.mc_6,
        R.id.mc_7,  R.id.mc_8,  R.id.mc_9,  R.id.mc_10, R.id.mc_11, R.id.mc_12, R.id.mc_13,
        R.id.mc_14, R.id.mc_15, R.id.mc_16, R.id.mc_17, R.id.mc_18, R.id.mc_19, R.id.mc_20,
        R.id.mc_21, R.id.mc_22, R.id.mc_23, R.id.mc_24, R.id.mc_25, R.id.mc_26, R.id.mc_27,
        R.id.mc_28, R.id.mc_29, R.id.mc_30, R.id.mc_31, R.id.mc_32, R.id.mc_33, R.id.mc_34,
        R.id.mc_35, R.id.mc_36, R.id.mc_37, R.id.mc_38, R.id.mc_39, R.id.mc_40, R.id.mc_41
    };

    private static final int[] ROW_IDS = {
        R.id.mc_row_0, R.id.mc_row_1, R.id.mc_row_2,
        R.id.mc_row_3, R.id.mc_row_4, R.id.mc_row_5
    };

    private static final int[] DOW_IDS = {
        R.id.muh_dow_0, R.id.muh_dow_1, R.id.muh_dow_2,
        R.id.muh_dow_3, R.id.muh_dow_4, R.id.muh_dow_5, R.id.muh_dow_6
    };

    private static final String[] DOW_TA = {"ஞா", "தி", "செ", "பு", "வி", "வெ", "ச"};
    private static final String[] DOW_EN = {"S", "M", "T", "W", "T", "F", "S"};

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

        if (en) {
            views.setTextViewText(R.id.muh_month_name, m.enName + " 2027");
            views.setTextViewText(R.id.muh_summary_line,
                    "Total: " + m.getTotal() + "  •  Valar: " + m.getValarCount() + "  •  Thei: " + m.getTheiCount());
            views.setTextViewText(R.id.muh_legend_line, "🟡 Valarpirai    🔵 Theipirai");
            for (int i = 0; i < 7; i++) views.setTextViewText(DOW_IDS[i], DOW_EN[i]);
        } else {
            views.setTextViewText(R.id.muh_month_name, m.taName + " 2027");
            views.setTextViewText(R.id.muh_summary_line,
                    "மொத்தம்: " + m.getTotal() + "  •  வளர்: " + m.getValarCount() + "  •  தேய்: " + m.getTheiCount());
            views.setTextViewText(R.id.muh_legend_line, "🟡 வளர்பிறை    🔵 தேய்பிறை");
            for (int i = 0; i < 7; i++) views.setTextViewText(DOW_IDS[i], DOW_TA[i]);
        }

        views.setViewVisibility(R.id.muh_legend_line, showLegend ? View.VISIBLE : View.GONE);

        // Populate 7-column calendar grid for 2027 month
        Calendar cal = Calendar.getInstance();
        cal.set(2027, monthIndex, 1, 0, 0, 0);
        int firstDow = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun..6=Sat
        int maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        boolean needRow5 = (firstDow + maxDays) > 35;
        views.setViewVisibility(ROW_IDS[5], needRow5 ? View.VISIBLE : View.GONE);

        for (int i = 0; i < 42; i++) {
            int day = i - firstDow + 1;
            if (day < 1 || day > maxDays) {
                views.setTextViewText(CELL_IDS[i], "");
                views.setInt(CELL_IDS[i], "setBackgroundResource", android.R.color.transparent);
            } else {
                views.setTextViewText(CELL_IDS[i], String.valueOf(day));
                boolean isValar = containsDay(m.valarpiraiDays, day);
                boolean isThei = containsDay(m.theipiraiDays, day);

                if (isValar) {
                    views.setInt(CELL_IDS[i], "setBackgroundResource", R.drawable.bg_cal_cell_muhurtham);
                    views.setTextColor(CELL_IDS[i], Color.parseColor("#FEF08A"));
                } else if (isThei) {
                    views.setInt(CELL_IDS[i], "setBackgroundResource", R.drawable.bg_cal_cell_thei);
                    views.setTextColor(CELL_IDS[i], Color.parseColor("#BAE6FD"));
                } else {
                    views.setInt(CELL_IDS[i], "setBackgroundResource", android.R.color.transparent);
                    int col = i % 7;
                    int color = col == 0 ? Color.parseColor("#FDA4AF") : Color.parseColor("#D9FFFFFF");
                    views.setTextColor(CELL_IDS[i], color);
                }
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

    private static boolean containsDay(int[] arr, int target) {
        if (arr == null) return false;
        for (int v : arr) {
            if (v == target) return true;
        }
        return false;
    }
}
