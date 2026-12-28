package com.jayakumartech.tamilrasiwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;

/**
 * 4x3 Home Screen Month Calendar Widget displaying the current month grid,
 * Tamil month span, today's highlight, and upcoming festival/Muhurtham footer.
 */
public class MonthDualWidgetProvider extends AppWidgetProvider {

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
        int firstDow = c.get(Calendar.DAY_OF_WEEK) - 1;
        int maxDays = c.getActualMaximum(Calendar.DAY_OF_MONTH);

        StringBuilder grid = new StringBuilder();
        int col = 0;
        for (int i = 0; i < firstDow; i++) {
            grid.append("    ");
            col++;
        }
        for (int d = 1; d <= maxDays; d++) {
            boolean isToday = (d == today);
            boolean isMuh = FestivalData.isMuhurthamDay(year, month, d);
            boolean isFest = FestivalData.getFestivalForDate(year, month, d) != null;
            String mark = isToday ? "*" : (isMuh ? "·" : (isFest ? "°" : " "));
            grid.append(String.format(Locale.US, "%2d%s ", d, mark));
            col++;
            if (col == 7 && d < maxDays) {
                grid.append('\n');
                col = 0;
            }
        }
        views.setTextViewText(R.id.mdw_grid_text, grid.toString().trim());

        TamilDateEngine.TamilDate td = TamilDateEngine.fromCalendar(now);
        String footer = "* Today" + (td.verified ? (" (" + td.formatCompact(en, false) + ")") : "")
                + "   · Muhurtham   ° Festival";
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
