package com.jayakumartech.tamilrasiwidget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Restores scheduled reminders and daily morning alerts after reboot or app update,
 * and refreshes home screen widgets.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            if (WidgetPrefs.isDailyAlertEnabled(context)) {
                DailyAlertReceiver.scheduleNext(context);
            }
            TamilRasiWidgetProvider.updateAllWidgets(context);
            MuhurthamCalendarWidgetProvider.updateAllWidgets(context);
            CountdownWidgetProvider.updateAllWidgets(context);
            MonthDualWidgetProvider.updateAllWidgets(context);
            TamilClockWidgetProvider.updateAllWidgets(context);
        }
    }
}
