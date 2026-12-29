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

/**
 * 4x3 Home Screen Dual Month Calendar Widget with a real 6x7 aligned cell grid.
 * Each cell shows the Gregorian day, actual Tamil date (when verified), and
 * crisp visual markers for Today, Festivals/Holidays, and Suba Muhurtham days.
 */
public class MonthDualWidgetProvider extends AppWidgetProvider {

    private static final int[] ROW_IDS = {
        R.id.mc_row_0, R.id.mc_row_1, R.id.mc_row_2,
        R.id.mc_row_3, R.id.mc_row_4, R.id.mc_row_5
    };

    private static final int[] CELL_IDS = {
        R.id.mc_cell_0,  R.id.mc_cell_1,  R.id.mc_cell_2,  R.id.mc_cell_3,  R.id.mc_cell_4,  R.id.mc_cell_5,  R.id.mc_cell_6,
        R.id.mc_cell_7,  R.id.mc_cell_8,  R.id.mc_cell_9,  R.id.mc_cell_10, R.id.mc_cell_11, R.id.mc_cell_12, R.id.mc_cell_13,
        R.id.mc_cell_14, R.id.mc_cell_15, R.id.mc_cell_16, R.id.mc_cell_17, R.id.mc_cell_18, R.id.mc_cell_19, R.id.mc_cell_20,
        R.id.mc_cell_21, R.id.mc_cell_22, R.id.mc_cell_23, R.id.mc_cell_24, R.id.mc_cell_25, R.id.mc_cell_26, R.id.mc_cell_27,
        R.id.mc_cell_28, R.id.mc_cell_29, R.id.mc_cell_30, R.id.mc_cell_31, R.id.mc_cell_32, R.id.mc_cell_33, R.id.mc_cell_34,
        R.id.mc_cell_35, R.id.mc_cell_36, R.id.mc_cell_37, R.id.mc_cell_38, R.id.mc_cell_39, R.id.mc_cell_40, R.id.mc_cell_41
    };

    private static final int[] G_IDS = {
        R.id.mc_g_0,  R.id.mc_g_1,  R.id.mc_g_2,  R.id.mc_g_3,  R.id.mc_g_4,  R.id.mc_g_5,  R.id.mc_g_6,
        R.id.mc_g_7,  R.id.mc_g_8,  R.id.mc_g_9,  R.id.mc_g_10, R.id.mc_g_11, R.id.mc_g_12, R.id.mc_g_13,
        R.id.mc_g_14, R.id.mc_g_15, R.id.mc_g_16, R.id.mc_g_17, R.id.mc_g_18, R.id.mc_g_19, R.id.mc_g_20,
        R.id.mc_g_21, R.id.mc_g_22, R.id.mc_g_23, R.id.mc_g_24, R.id.mc_g_25, R.id.mc_g_26, R.id.mc_g_27,
        R.id.mc_g_28, R.id.mc_g_29, R.id.mc_g_30, R.id.mc_g_31, R.id.mc_g_32, R.id.mc_g_33, R.id.mc_g_34,
        R.id.mc_g_35, R.id.mc_g_36, R.id.mc_g_37, R.id.mc_g_38, R.id.mc_g_39, R.id.mc_g_40, R.id.mc_g_41
    };

    private static final int[] T_IDS = {
        R.id.mc_t_0,  R.id.mc_t_1,  R.id.mc_t_2,  R.id.mc_t_3,  R.id.mc_t_4,  R.id.mc_t_5,  R.id.mc_t_6,
        R.id.mc_t_7,  R.id.mc_t_8,  R.id.mc_t_9,  R.id.mc_t_10, R.id.mc_t_11, R.id.mc_t_12, R.id.mc_t_13,
        R.id.mc_t_14, R.id.mc_t_15, R.id.mc_t_16, R.id.mc_t_17, R.id.mc_t_18, R.id.mc_t_19, R.id.mc_t_20,
        R.id.mc_t_21, R.id.mc_t_22, R.id.mc_t_23, R.id.mc_t_24, R.id.mc_t_25, R.id.mc_t_26, R.id.mc_t_27,
        R.id.mc_t_28, R.id.mc_t_29, R.id.mc_t_30, R.id.mc_t_31, R.id.mc_t_32, R.id.mc_t_33, R.id.mc_t_34,
        R.id.mc_t_35, R.id.mc_t_36, R.id.mc_t_37, R.id.mc_t_38, R.id.mc_t_39, R.id.mc_t_40, R.id.mc_t_41
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] appWidgetIds) {
        for (int id : appWidgetIds) updateWidget(context, mgr, id);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            updateAllWidgets(context);
        }
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, MonthDualWidgetProvider.class));
        for (int id : ids) updateWidget(context, mgr, id);
    }

    public static void updateWidget(Context context, AppWidgetManager mgr, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_month_dual);

        Calendar now = Calendar.getInstance();
        int year = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH);
        int today = now.get(Calendar.DAY_OF_MONTH);
        boolean en = WidgetPrefs.isEnglish(context);

        String theme = WidgetPrefs.getEffectiveTheme(context);
        views.setInt(R.id.mdw_root, "setBackgroundResource", WidgetPrefs.getThemeBackgroundRes(theme));

        Muhurtham2027Data.MonthInfo mInfo = Muhurtham2027Data.getMonth(month);
        views.setTextViewText(R.id.mdw_title, (en ? mInfo.enName : mInfo.taName) + " " + year);
        views.setTextViewText(R.id.mdw_tamil_span, TamilDateEngine.getTamilMonthRangeLabel(year, month, en));

        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, 1);
        int firstDow = c.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun..6=Sat
        int maxDays = c.getActualMaximum(Calendar.DAY_OF_MONTH);

        int rowsUsed = (firstDow + maxDays + 6) / 7;
        for (int r = 0; r < 6; r++) {
            views.setViewVisibility(ROW_IDS[r], r < rowsUsed ? View.VISIBLE : View.GONE);
        }

        for (int i = 0; i < 42; i++) {
            int day = i - firstDow + 1;
            if (day < 1 || day > maxDays) {
                views.setTextViewText(G_IDS[i], "");
                views.setTextViewText(T_IDS[i], "");
                views.setInt(CELL_IDS[i], "setBackgroundResource", 0);
            } else {
                boolean isToday = (day == today);
                boolean isMuh = FestivalData.isMuhurthamDay(year, month, day);
                boolean isFest = FestivalData.getFestivalForDate(year, month, day) != null;
                int col = i % 7;

                TamilDateEngine.TamilDate td = TamilDateEngine.fromYmd(year, month, day);
                String tSub = td.verified ? td.formatShort(en, false) : "";
                if (isFest) tSub = tSub.isEmpty() ? "●" : (tSub + "●");
                else if (isMuh) tSub = tSub.isEmpty() ? "★" : (tSub + "★");

                views.setTextViewText(G_IDS[i], String.valueOf(day));
                views.setTextViewText(T_IDS[i], tSub);

                if (isToday) {
                    views.setInt(CELL_IDS[i], "setBackgroundResource", R.drawable.bg_cal_cell_selected);
                    views.setTextColor(G_IDS[i], Color.WHITE);
                    views.setTextColor(T_IDS[i], Color.parseColor("#FDE68A"));
                } else if (isMuh) {
                    views.setInt(CELL_IDS[i], "setBackgroundResource", R.drawable.bg_chip_light);
                    views.setTextColor(G_IDS[i], Color.parseColor("#FDE047"));
                    views.setTextColor(T_IDS[i], Color.parseColor("#FEF08A"));
                } else {
                    views.setInt(CELL_IDS[i], "setBackgroundResource", 0);
                    int gColor = col == 0 ? Color.parseColor("#FCA5A5")
                            : (col == 6 ? Color.parseColor("#93C5FD") : Color.WHITE);
                    views.setTextColor(G_IDS[i], gColor);
                    views.setTextColor(T_IDS[i], isFest ? Color.parseColor("#FBCFE8") : Color.parseColor("#CBD5E1"));
                }
            }
        }

        TamilDateEngine.TamilDate todayTd = TamilDateEngine.fromCalendar(now);
        String footer = (en ? "■ Today" : "■ இன்று")
                + (todayTd.verified ? (" (" + todayTd.formatCompact(en, false) + ")") : "")
                + (en ? "   ● Festival   ★ Muhurtham" : "   ● பண்டிகை   ★ முகூர்த்தம்");
        views.setTextViewText(R.id.mdw_footer, footer);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.putExtra("open_tab", 1);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
                context, 6000 + appWidgetId, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.mdw_root, pi);

        mgr.updateAppWidget(appWidgetId, views);
    }
}
