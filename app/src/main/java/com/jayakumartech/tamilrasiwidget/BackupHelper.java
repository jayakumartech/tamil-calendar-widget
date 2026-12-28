package com.jayakumartech.tamilrasiwidget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * Versioned local backup & CSV export builder (offline-first, no external upload).
 */
public final class BackupHelper {

    public static final int SCHEMA_VERSION = 1;

    private BackupHelper() {}

    public static String buildBackupJson(Context context) throws Exception {
        JSONObject root = new JSONObject();
        root.put("schema_version", SCHEMA_VERSION);
        root.put("app", "com.jayakumartech.tamilrasiwidget");
        root.put("created_at_ms", System.currentTimeMillis());

        root.put("notes", new JSONArray(NotesHelper.exportJson(context)));

        SharedPreferences expPrefs = context.getSharedPreferences("tamil_calendar_expenses_prefs", Context.MODE_PRIVATE);
        root.put("expenses", new JSONArray(expPrefs.getString("expenses_json", "[]")));

        SharedPreferences remPrefs = context.getSharedPreferences("tamil_calendar_reminders_prefs", Context.MODE_PRIVATE);
        root.put("reminders", new JSONArray(remPrefs.getString("reminders_json", "[]")));

        JSONObject prefsObj = new JSONObject();
        prefsObj.put("default_rasi", WidgetPrefs.getDefaultRasi(context));
        prefsObj.put("theme", WidgetPrefs.getTheme(context));
        prefsObj.put("language", WidgetPrefs.getLanguage(context));
        prefsObj.put("use_24h", WidgetPrefs.isUse24Hour(context));
        prefsObj.put("cal_display_mode", WidgetPrefs.getCalDisplayMode(context));
        prefsObj.put("cal_tamil_numerals", WidgetPrefs.isCalTamilNumerals(context));
        prefsObj.put("cal_first_day", WidgetPrefs.getCalFirstDayOfWeek(context));
        prefsObj.put("monthly_budget", WidgetPrefs.getMonthlyBudget(context));
        prefsObj.put("user_note", WidgetPrefs.getUserNote(context));
        root.put("preferences", prefsObj);

        return root.toString(2);
    }

    public static String getBackupSummary(String jsonStr) throws Exception {
        JSONObject root = new JSONObject(jsonStr);
        int schema = root.optInt("schema_version", -1);
        if (schema != SCHEMA_VERSION || !"com.jayakumartech.tamilrasiwidget".equals(root.optString("app"))) {
            throw new IllegalArgumentException("Invalid or unsupported backup format");
        }
        int notes = root.optJSONArray("notes") != null ? root.getJSONArray("notes").length() : 0;
        int expenses = root.optJSONArray("expenses") != null ? root.getJSONArray("expenses").length() : 0;
        int reminders = root.optJSONArray("reminders") != null ? root.getJSONArray("reminders").length() : 0;
        return "Notes: " + notes + " • Expenses: " + expenses + " • Reminders: " + reminders;
    }

    public static void restoreBackupJson(Context context, String jsonStr) throws Exception {
        JSONObject root = new JSONObject(jsonStr);
        if (root.optInt("schema_version", -1) != SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported backup schema version");
        }

        if (root.has("notes")) {
            NotesHelper.importJson(context, root.getJSONArray("notes").toString());
        }
        if (root.has("expenses")) {
            JSONArray arr = root.getJSONArray("expenses");
            int maxId = 0;
            for (int i = 0; i < arr.length(); i++) {
                maxId = Math.max(maxId, arr.getJSONObject(i).optInt("id", 0));
            }
            context.getSharedPreferences("tamil_calendar_expenses_prefs", Context.MODE_PRIVATE).edit()
                    .putString("expenses_json", arr.toString())
                    .putInt("next_expense_id", maxId + 1)
                    .commit();
        }
        if (root.has("reminders")) {
            JSONArray arr = root.getJSONArray("reminders");
            int maxId = 100;
            for (int i = 0; i < arr.length(); i++) {
                maxId = Math.max(maxId, arr.getJSONObject(i).optInt("id", 100));
            }
            context.getSharedPreferences("tamil_calendar_reminders_prefs", Context.MODE_PRIVATE).edit()
                    .putString("reminders_json", arr.toString())
                    .putInt("next_reminder_id", maxId + 1)
                    .commit();
        }
        if (root.has("preferences")) {
            JSONObject p = root.getJSONObject("preferences");
            if (p.has("default_rasi")) WidgetPrefs.setDefaultRasi(context, p.getString("default_rasi"));
            if (p.has("theme")) WidgetPrefs.setTheme(context, p.getString("theme"));
            if (p.has("language")) WidgetPrefs.setLanguage(context, p.getString("language"));
            if (p.has("use_24h")) WidgetPrefs.setUse24Hour(context, p.getBoolean("use_24h"));
            if (p.has("cal_display_mode")) WidgetPrefs.setCalDisplayMode(context, p.getString("cal_display_mode"));
            if (p.has("cal_tamil_numerals")) WidgetPrefs.setCalTamilNumerals(context, p.getBoolean("cal_tamil_numerals"));
            if (p.has("cal_first_day")) WidgetPrefs.setCalFirstDayOfWeek(context, p.getInt("cal_first_day"));
            if (p.has("monthly_budget")) WidgetPrefs.setMonthlyBudget(context, p.getInt("monthly_budget"));
            if (p.has("user_note")) WidgetPrefs.setUserNote(context, p.getString("user_note"));
        }
    }

    public static String buildExpensesCsv(Context context) {
        List<ExpenseHelper.Entry> list = ExpenseHelper.loadAll(context);
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Type,Amount,Note,Year,Month\n");
        for (ExpenseHelper.Entry e : list) {
            String safeNote = e.note.replace("\"", "\"\"");
            sb.append(e.id).append(',')
              .append(e.isIncome ? "Income" : "Expense").append(',')
              .append(e.amount).append(',')
              .append('"').append(safeNote).append('"').append(',')
              .append(e.year).append(',')
              .append(e.month + 1).append('\n');
        }
        return sb.toString();
    }
}
