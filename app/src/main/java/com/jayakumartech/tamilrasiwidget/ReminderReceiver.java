package com.jayakumartech.tamilrasiwidget;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "tamil_calendar_reminders";
    public static final String EXTRA_ID = "reminder_id";
    public static final String EXTRA_TITLE = "reminder_title";
    public static final String EXTRA_DATE_LABEL = "reminder_date_label";

    @Override
    public void onReceive(Context context, Intent intent) {
        int id = intent.getIntExtra(EXTRA_ID, 100);
        String title = intent.getStringExtra(EXTRA_TITLE);
        String dateLabel = intent.getStringExtra(EXTRA_DATE_LABEL);
        if (title == null || title.trim().isEmpty()) {
            title = "தமிழ் காலண்டர் ரிமைண்டர்";
        }
        String body = (dateLabel != null && !dateLabel.isEmpty())
                ? (dateLabel + " — " + title)
                : title;

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "காலண்டர் ரிமைண்டர்கள்",
                    NotificationManager.IMPORTANCE_HIGH
            );
            ch.setDescription("தமிழ் காலண்டர் முக்கிய நிகழ்வு ரிமைண்டர்கள்");
            nm.createNotificationChannel(ch);
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        openIntent.putExtra("open_tab", 4);
        PendingIntent pi = PendingIntent.getActivity(
                context, id, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);

        builder.setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle("🔔 " + title)
                .setContentText(body)
                .setContentIntent(pi)
                .setAutoCancel(true);

        try {
            nm.notify(id, builder.build());
        } catch (SecurityException ignored) {
            // POST_NOTIFICATIONS not granted yet on Android 13+
        }
    }
}
