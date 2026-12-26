package com.jayakumartech.tamilrasiwidget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ReminderHelper {

    public static final class Reminder implements Comparable<Reminder> {
        public final int id;
        public final String title;
        public final long triggerAtMillis;

        public Reminder(int id, String title, long triggerAtMillis) {
            this.id = id;
            this.title = title;
            this.triggerAtMillis = triggerAtMillis;
        }

        public String getFormattedDateTime() {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(triggerAtMillis);
            int d = c.get(Calendar.DAY_OF_MONTH);
            int m = c.get(Calendar.MONTH) + 1;
            int y = c.get(Calendar.YEAR);
            int h = c.get(Calendar.HOUR_OF_DAY);
            int min = c.get(Calendar.MINUTE);
            String ampm = h >= 12 ? "PM" : "AM";
            int h12 = h % 12 == 0 ? 12 : h % 12;
            return String.format(Locale.US, "%02d/%02d/%04d • %d:%02d %s", d, m, y, h12, min, ampm);
        }

        @Override
        public int compareTo(Reminder o) {
            return Long.compare(this.triggerAtMillis, o.triggerAtMillis);
        }
    }

    private static final String PREFS = "tamil_calendar_reminders_prefs";
    private static final String KEY_LIST = "reminders_json";
    private static final String KEY_NEXT_ID = "next_reminder_id";

    private ReminderHelper() {}

    public static List<Reminder> loadReminders(Context context) {
        List<Reminder> list = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_LIST, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Reminder(
                        o.getInt("id"),
                        o.getString("title"),
                        o.getLong("time")
                ));
            }
        } catch (Exception ignored) {}
        Collections.sort(list);
        return list;
    }

    public static Reminder addReminder(Context context, String title, Calendar when) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int id = prefs.getInt(KEY_NEXT_ID, 100);
        prefs.edit().putInt(KEY_NEXT_ID, id + 1).commit();

        Reminder r = new Reminder(id, title.trim(), when.getTimeInMillis());
        List<Reminder> list = loadReminders(context);
        list.add(r);
        saveList(context, list);
        scheduleAlarm(context, r);
        return r;
    }

    public static void deleteReminder(Context context, int id) {
        cancelAlarm(context, id);
        List<Reminder> list = loadReminders(context);
        List<Reminder> updated = new ArrayList<>();
        for (Reminder r : list) {
            if (r.id != id) updated.add(r);
        }
        saveList(context, updated);
    }

    private static void saveList(Context context, List<Reminder> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Reminder r : list) {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("title", r.title);
                o.put("time", r.triggerAtMillis);
                arr.put(o);
            }
        } catch (Exception ignored) {}
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_LIST, arr.toString()).commit();
    }

    private static void scheduleAlarm(Context context, Reminder r) {
        if (r.triggerAtMillis <= System.currentTimeMillis()) return;
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(ReminderReceiver.EXTRA_ID, r.id);
        intent.putExtra(ReminderReceiver.EXTRA_TITLE, r.title);
        intent.putExtra(ReminderReceiver.EXTRA_DATE_LABEL, r.getFormattedDateTime());

        PendingIntent pi = PendingIntent.getBroadcast(
                context, r.id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        try {
            am.set(AlarmManager.RTC_WAKEUP, r.triggerAtMillis, pi);
        } catch (SecurityException ignored) {}
    }

    private static void cancelAlarm(Context context, int id) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        am.cancel(pi);
    }
}
