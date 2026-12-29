package com.jayakumartech.tamilrasiwidget;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Offline loader for 2027 factual reference extras (Vastu, Mythra Muhurtham,
 * Srardham, Muhurtham time windows, Amavasai/Pournami windows, Traditional Yoga).
 * Loaded lazily once from assets/calendar_2027_ref.json.
 * Unverified/undecoded numeric source IDs are intentionally excluded.
 */
public final class Calendar2027RefData {

    public static final class DayRef {
        public final String traditionalYoga;
        public final String muhurthamTime;
        public final String vastuTime;
        public final String mythraTime;
        public final String srardhamThinam;
        public final String amavPournWindow;

        public DayRef(String traditionalYoga, String muhurthamTime, String vastuTime,
                      String mythraTime, String srardhamThinam, String amavPournWindow) {
            this.traditionalYoga = traditionalYoga;
            this.muhurthamTime = muhurthamTime;
            this.vastuTime = vastuTime;
            this.mythraTime = mythraTime;
            this.srardhamThinam = srardhamThinam;
            this.amavPournWindow = amavPournWindow;
        }
    }

    public static final class ListEntry {
        public final String dateIso;
        public final String tamilDate;
        public final String weekday;
        public final String detail;

        public ListEntry(String dateIso, String tamilDate, String weekday, String detail) {
            this.dateIso = dateIso;
            this.tamilDate = tamilDate;
            this.weekday = weekday;
            this.detail = detail;
        }
    }

    private static volatile boolean loaded = false;
    private static final Map<String, DayRef> DAY_MAP = new HashMap<>();
    private static final List<ListEntry> VASTU_LIST = new ArrayList<>();
    private static final List<ListEntry> MYTHRA_LIST = new ArrayList<>();
    private static final List<ListEntry> SRARDHAM_LIST = new ArrayList<>();

    private Calendar2027RefData() {}

    public static synchronized void ensureLoaded(Context context) {
        if (loaded || context == null) return;
        loaded = true;
        try (InputStream is = context.getApplicationContext().getAssets().open("calendar_2027_ref.json");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) out.write(buf, 0, n);
            JSONObject root = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));

            JSONObject daysObj = root.optJSONObject("days");
            if (daysObj != null) {
                Iterator<String> keys = daysObj.keys();
                while (keys.hasNext()) {
                    String iso = keys.next();
                    JSONObject o = daysObj.optJSONObject(iso);
                    if (o == null) continue;
                    DAY_MAP.put(iso, new DayRef(
                            o.optString("ty", null),
                            o.optString("mt", null),
                            o.optString("va", null),
                            o.optString("my", null),
                            o.optString("sr", null),
                            o.optString("ap", null)
                    ));
                }
            }
            parseList(root.optJSONArray("vastu"), VASTU_LIST);
            parseList(root.optJSONArray("mythra"), MYTHRA_LIST);
            parseList(root.optJSONArray("srardham"), SRARDHAM_LIST);
        } catch (Exception ignored) {
            // Safe fallback if asset unavailable
        }
    }

    private static void parseList(JSONArray arr, List<ListEntry> target) {
        if (arr == null) return;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            target.add(new ListEntry(
                    o.optString("d", ""),
                    o.optString("td", ""),
                    o.optString("w", ""),
                    o.optString("t", "")
            ));
        }
    }

    public static DayRef getDay(Context context, int year, int monthIndex0, int day) {
        ensureLoaded(context);
        if (year != 2027) return null;
        String iso = String.format(Locale.US, "%04d-%02d-%02d", year, monthIndex0 + 1, day);
        return DAY_MAP.get(iso);
    }

    public static List<ListEntry> getVastuList(Context context) {
        ensureLoaded(context);
        return VASTU_LIST;
    }

    public static List<ListEntry> getMythraList(Context context) {
        ensureLoaded(context);
        return MYTHRA_LIST;
    }

    public static List<ListEntry> getSrardhamList(Context context) {
        ensureLoaded(context);
        return SRARDHAM_LIST;
    }

    public static String formatDayExtras(DayRef ref) {
        if (ref == null) return "";
        StringBuilder sb = new StringBuilder();
        if (ref.muhurthamTime != null && !ref.muhurthamTime.isEmpty()) {
            sb.append("💍 முகூர்த்த நேரம் (Ref): ").append(ref.muhurthamTime).append('\n');
        }
        if (ref.vastuTime != null && !ref.vastuTime.isEmpty()) {
            sb.append("🏠 வாஸ்து நாள் (Ref): ").append(ref.vastuTime).append('\n');
        }
        if (ref.mythraTime != null && !ref.mythraTime.isEmpty()) {
            sb.append("✨ மைத்ர முகூர்த்தம்: ").append(ref.mythraTime).append('\n');
        }
        if (ref.amavPournWindow != null && !ref.amavPournWindow.isEmpty()) {
            sb.append("🌑 ").append(ref.amavPournWindow).append('\n');
        }
        if (ref.srardhamThinam != null && !ref.srardhamThinam.isEmpty()) {
            sb.append("🙏 சிரார்த்தம் / திதி: ").append(ref.srardhamThinam).append('\n');
        }
        if (ref.traditionalYoga != null && !ref.traditionalYoga.isEmpty()) {
            sb.append("🕉️ யோகம்: ").append(ref.traditionalYoga).append('\n');
        }
        return sb.toString().trim();
    }
}
