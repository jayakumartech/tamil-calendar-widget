package com.jayakumartech.tamilrasiwidget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public final class ExpenseHelper {

    public static final class Entry {
        public final int id;
        public final boolean isIncome;
        public final int amount;
        public final String note;
        public final int year;
        public final int month; // 0..11

        public Entry(int id, boolean isIncome, int amount, String note, int year, int month) {
            this.id = id;
            this.isIncome = isIncome;
            this.amount = amount;
            this.note = note;
            this.year = year;
            this.month = month;
        }
    }

    private static final String PREFS = "tamil_calendar_expenses_prefs";
    private static final String KEY_LIST = "expenses_json";
    private static final String KEY_NEXT_ID = "next_expense_id";

    private ExpenseHelper() {}

    public static List<Entry> loadAll(Context context) {
        List<Entry> list = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_LIST, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Entry(
                        o.getInt("id"),
                        o.getBoolean("income"),
                        o.getInt("amount"),
                        o.getString("note"),
                        o.getInt("year"),
                        o.getInt("month")
                ));
            }
        } catch (Exception ignored) {}
        return list;
    }

    public static void addEntry(Context context, boolean isIncome, int amount, String note) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int id = prefs.getInt(KEY_NEXT_ID, 1);
        prefs.edit().putInt(KEY_NEXT_ID, id + 1).commit();

        Calendar now = Calendar.getInstance();
        List<Entry> list = loadAll(context);
        list.add(0, new Entry(id, isIncome, amount, note.trim(), now.get(Calendar.YEAR), now.get(Calendar.MONTH)));
        saveAll(context, list);
    }

    public static void deleteEntry(Context context, int id) {
        List<Entry> list = loadAll(context);
        List<Entry> updated = new ArrayList<>();
        for (Entry e : list) {
            if (e.id != id) updated.add(e);
        }
        saveAll(context, updated);
    }

    private static void saveAll(Context context, List<Entry> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Entry e : list) {
                JSONObject o = new JSONObject();
                o.put("id", e.id);
                o.put("income", e.isIncome);
                o.put("amount", e.amount);
                o.put("note", e.note);
                o.put("year", e.year);
                o.put("month", e.month);
                arr.put(o);
            }
        } catch (Exception ignored) {}
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_LIST, arr.toString()).commit();
    }
}
