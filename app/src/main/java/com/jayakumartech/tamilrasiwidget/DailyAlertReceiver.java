package com.jayakumartech.tamilrasiwidget;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

public class DailyAlertReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "daily_tamil_morning_alert";
    private static final int REQUEST_CODE = 7001;
    private static final int NOTIFICATION_ID = 7002;

    @Override
    public void onReceive(Context context, Intent intent) {
        showMorningNotification(context);
        if (WidgetPrefs.isDailyAlertEnabled(context)) {
            scheduleNext(context);
        }
    }

    public static void showMorningNotification(Context context) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "காலை பஞ்சாங்கம் & ராசி",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            ch.setDescription("தினமும் காலை நல்ல நேரம், முகூர்த்தம் மற்றும் ராசி பலன்");
            nm.createNotificationChannel(ch);
        }

        Calendar cal = Calendar.getInstance();
        PanchangamData.DayInfo info = PanchangamData.getDayInfo(cal);
        RasiData.Rasi rasi = RasiData.getByKey(WidgetPrefs.getDefaultRasi(context));
        int idx = RasiData.getDailyIndex(cal, rasi.messages.length);

        String title = "🌅 காலை வணக்கம் • " + info.tamilMonthDate + " (" + RasiData.getTamilDayShort(cal) + ")";
        String shortBody = "நல்ல: " + info.nallaNeram + " • " + rasi.name + ": " + rasi.messages[idx];
        String bigBody = "🟢 நல்ல நேரம்: " + info.nallaNeram
                + "\n🔴 ராகு காலம்: " + info.kettaNeram
                + "\n🟡 " + info.muhurthamShortText
                + "\n" + rasi.icon + " " + rasi.name + ": " + rasi.messages[idx];

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        openIntent.putExtra("open_tab", 0);
        PendingIntent pi = PendingIntent.getActivity(
                context, NOTIFICATION_ID, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);

        builder.setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(title)
                .setContentText(shortBody)
                .setStyle(new Notification.BigTextStyle().bigText(bigBody))
                .setContentIntent(pi)
                .setAutoCancel(true);

        try {
            nm.notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException ignored) {}
    }

    public static void scheduleNext(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        int hour = WidgetPrefs.getDailyAlertHour(context);
        int minute = WidgetPrefs.getDailyAlertMinute(context);

        Calendar target = Calendar.getInstance();
        target.set(Calendar.HOUR_OF_DAY, hour);
        target.set(Calendar.MINUTE, minute);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);
        if (target.getTimeInMillis() <= System.currentTimeMillis() + 5000L) {
            target.add(Calendar.DAY_OF_MONTH, 1);
        }

        Intent intent = new Intent(context, DailyAlertReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        try {
            am.set(AlarmManager.RTC_WAKEUP, target.getTimeInMillis(), pi);
        } catch (SecurityException ignored) {}
    }

    public static void cancel(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent intent = new Intent(context, DailyAlertReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        am.cancel(pi);
    }
}
