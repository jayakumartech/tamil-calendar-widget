package com.jayakumartech.tamilrasiwidget;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Live online sync for verified Tamil Calendar & Muhurtham JSON data.
 * Fetches directly from GitHub raw JSON (free, zero API key, zero ads),
 * caches locally for instant offline use, and lets data stay 100% up-to-date
 * even without installing a new APK.
 */
public final class RemoteCalendarSync {

    private static final String REMOTE_JSON_URL =
            "https://raw.githubusercontent.com/jayakumartech/tamil-calendar-widget/main/data/calendar_2027.json";

    private static final String PREFS = "tamil_remote_data_prefs";
    private static final String KEY_JSON = "cached_calendar_json";
    private static final String KEY_REV = "cached_revision_date";
    private static final String KEY_LAST_SYNC_MS = "last_sync_ms";
    private static final long AUTO_COOLDOWN_MS = 6 * 60 * 60 * 1000L; // 6 hours

    public interface Callback {
        void onResult(boolean updated, String message);
    }

    private RemoteCalendarSync() {}

    public static String getRevisionInfo(Context context) {
        String rev = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_REV, "");
        return rev.isEmpty() ? "Bundled (2026-12-28)" : ("Online Synced (" + rev + ")");
    }

    public static void applyCachedIfPresent(Context context) {
        String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_JSON, "");
        if (!raw.isEmpty()) {
            try {
                applyJsonToMemory(raw);
            } catch (Exception ignored) {}
        }
    }

    public static void syncAsync(final Context context, final boolean force, final Callback cb) {
        final Context appCtx = context.getApplicationContext();
        SharedPreferences prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long last = prefs.getLong(KEY_LAST_SYNC_MS, 0L);
        if (!force && (now - last < AUTO_COOLDOWN_MS)) {
            return;
        }

        final Handler mainHandler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(REMOTE_JSON_URL).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(9000);
                conn.setReadTimeout(9000);
                if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    if (cb != null) mainHandler.post(() -> cb.onResult(false, "Online sync தோல்வி (" + "HTTP" + ")"));
                    return;
                }
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                String body = sb.toString();
                JSONObject root = new JSONObject(body);
                if (root.optInt("schema_version", -1) != 1) {
                    if (cb != null) mainHandler.post(() -> cb.onResult(false, "Invalid remote dataset schema"));
                    return;
                }
                String rev = root.optString("revision_date", "unknown");
                applyJsonToMemory(body);

                prefs.edit()
                        .putString(KEY_JSON, body)
                        .putString(KEY_REV, rev)
                        .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
                        .commit();

                TamilRasiWidgetProvider.updateAllWidgets(appCtx);
                MuhurthamCalendarWidgetProvider.updateAllWidgets(appCtx);
                MonthDualWidgetProvider.updateAllWidgets(appCtx);
                TamilClockWidgetProvider.updateAllWidgets(appCtx);

                if (cb != null) {
                    mainHandler.post(() -> cb.onResult(true, "✓ Online டேட்டா அப்டேட் ஆனது (" + rev + ")"));
                }
            } catch (Exception e) {
                if (cb != null) {
                    mainHandler.post(() -> cb.onResult(false, "ஆஃப்லைன் — கடைசி cache டேட்டா பயன்பாட்டில் உள்ளது."));
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private static void applyJsonToMemory(String jsonStr) throws Exception {
        JSONObject root = new JSONObject(jsonStr);
        JSONArray muhArr = root.optJSONArray("muhurtham_2027");
        if (muhArr != null && muhArr.length() == 12) {
            for (int i = 0; i < 12; i++) {
                JSONObject mo = muhArr.getJSONObject(i);
                int idx = mo.optInt("month", i);
                if (idx >= 0 && idx < 12) {
                    int[] v = toIntArray(mo.optJSONArray("valarpirai"));
                    int[] t = toIntArray(mo.optJSONArray("theipirai"));
                    Muhurtham2027Data.MonthInfo cur = Muhurtham2027Data.MONTHS_2027[idx];
                    Muhurtham2027Data.MONTHS_2027[idx] = new Muhurtham2027Data.MonthInfo(
                            cur.monthIndex, cur.taName, cur.enName, v, t
                    );
                }
            }
        }
    }

    private static int[] toIntArray(JSONArray arr) {
        if (arr == null || arr.length() == 0) return new int[0];
        int[] out = new int[arr.length()];
        for (int i = 0; i < arr.length(); i++) {
            out[i] = arr.optInt(i, 0);
        }
        return out;
    }
}
