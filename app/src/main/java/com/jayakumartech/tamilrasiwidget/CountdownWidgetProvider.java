package com.jayakumartech.tamilrasiwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.util.Calendar;

public class CountdownWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, CountdownWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(component);
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
        if (ids.length > 0) {
            Intent updateIntent = new Intent(context, CountdownWidgetProvider.class);
            updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            context.sendBroadcast(updateIntent);
        }
    }

    public static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_countdown_2x1);

        String theme = WidgetPrefs.getEffectiveTheme(context);
        views.setInt(R.id.cd_widget_root, "setBackgroundResource", WidgetPrefs.getThemeBackgroundRes(theme));

        String title = WidgetPrefs.getCountdownTitle(context);
        long ms = WidgetPrefs.getCountdownMillis(context);

        if (title.isEmpty() || ms <= 0) {
            views.setTextViewText(R.id.cd_widget_title, "🎂 Countdown");
            views.setTextViewText(R.id.cd_widget_days, "Tap to Set");
        } else {
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            long diff = Math.round((ms - today.getTimeInMillis()) / 86400000.0);
            views.setTextViewText(R.id.cd_widget_title, "🎂 " + title);
            if (diff == 0) {
                views.setTextViewText(R.id.cd_widget_days, "இன்று! 🎉");
            } else if (diff > 0) {
                views.setTextViewText(R.id.cd_widget_days, diff + " நாளில்");
            } else {
                views.setTextViewText(R.id.cd_widget_days, Math.abs(diff) + " நாள் ஆச்சு");
            }
        }

        Intent launch = new Intent(context, MainActivity.class);
        launch.putExtra("open_tab", 4);
        launch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
                context, 5000 + appWidgetId, launch,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.cd_widget_root, pi);
        manager.updateAppWidget(appWidgetId, views);
    }
}
