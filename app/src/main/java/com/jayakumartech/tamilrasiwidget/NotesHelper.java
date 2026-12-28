package com.jayakumartech.tamilrasiwidget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Local per-date personal notes and tasks helper (search, pin, mark complete).
 */
public final class NotesHelper {

    public static final class NoteItem {
        public final int id;
        public final String dateKey; // "YYYY-MM-DD"
        public final String text;
        public final boolean pinned;
        public final boolean completed;

        public NoteItem(int id, String dateKey, String text, boolean pinned, boolean completed) {
            this.id = id;
            this.dateKey = dateKey;
            this.text = text;
            this.pinned = pinned;
            this.completed = completed;
        }
    }

    private static final String PREFS = "tamil_calendar_notes_prefs";
    private static final String KEY_LIST = "notes_json";
    private static final String KEY_NEXT_ID = "next_note_id";

    private NotesHelper() {}

    public static String makeDateKey(int year, int monthIndex, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthIndex + 1, day);
    }

    public static List<NoteItem> loadAll(Context context) {
        List<NoteItem> list = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_LIST, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new NoteItem(
                        o.getInt("id"),
                        o.optString("date", ""),
                        o.optString("text", ""),
                        o.optBoolean("pinned", false),
                        o.optBoolean("done", false)
                ));
            }
        } catch (Exception ignored) {}
        Collections.sort(list, (a, b) -> {
            if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
            return Integer.compare(b.id, a.id);
        });
        return list;
    }

    public static List<NoteItem> getForDate(Context context, int year, int monthIndex, int day) {
        String key = makeDateKey(year, monthIndex, day);
        List<NoteItem> out = new ArrayList<>();
        for (NoteItem n : loadAll(context)) {
            if (key.equals(n.dateKey)) out.add(n);
        }
        return out;
    }

    public static boolean hasNoteOnDate(Context context, int year, int monthIndex, int day) {
        return !getForDate(context, year, monthIndex, day).isEmpty();
    }

    public static void addNote(Context context, int year, int monthIndex, int day, String text) {
        if (text == null || text.trim().isEmpty()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int id = prefs.getInt(KEY_NEXT_ID, 1);
        prefs.edit().putInt(KEY_NEXT_ID, id + 1).commit();

        List<NoteItem> list = loadAll(context);
        list.add(0, new NoteItem(id, makeDateKey(year, monthIndex, day), text.trim(), false, false));
        saveAll(context, list);
    }

    public static void toggleDone(Context context, int id) {
        List<NoteItem> list = loadAll(context);
        List<NoteItem> out = new ArrayList<>();
        for (NoteItem n : list) {
            if (n.id == id) out.add(new NoteItem(n.id, n.dateKey, n.text, n.pinned, !n.completed));
            else out.add(n);
        }
        saveAll(context, out);
    }

    public static void togglePin(Context context, int id) {
        List<NoteItem> list = loadAll(context);
        List<NoteItem> out = new ArrayList<>();
        for (NoteItem n : list) {
            if (n.id == id) out.add(new NoteItem(n.id, n.dateKey, n.text, !n.pinned, n.completed));
            else out.add(n);
        }
        saveAll(context, out);
    }

    public static void deleteNote(Context context, int id) {
        List<NoteItem> list = loadAll(context);
        List<NoteItem> out = new ArrayList<>();
        for (NoteItem n : list) {
            if (n.id != id) out.add(n);
        }
        saveAll(context, out);
    }

    public static String exportJson(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LIST, "[]");
    }

    public static void importJson(Context context, String jsonStr) {
        try {
            JSONArray arr = new JSONArray(jsonStr);
            int maxId = 0;
            for (int i = 0; i < arr.length(); i++) {
                maxId = Math.max(maxId, arr.getJSONObject(i).optInt("id", 0));
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString(KEY_LIST, arr.toString())
                    .putInt(KEY_NEXT_ID, maxId + 1)
                    .commit();
        } catch (Exception ignored) {}
    }

    private static void saveAll(Context context, List<NoteItem> list) {
        JSONArray arr = new JSONArray();
        try {
            for (NoteItem n : list) {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("date", n.dateKey);
                o.put("text", n.text);
                o.put("pinned", n.pinned);
                o.put("done", n.completed);
                arr.put(o);
            }
        } catch (Exception ignored) {}
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_LIST, arr.toString()).commit();
    }
}
