package com.jayakumartech.tamilrasiwidget;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageInfo;

/**
 * Displays a concise "What's New" dialog automatically once after each app update,
 * and allows users to reopen it from Settings anytime.
 */
public final class WhatsNewHelper {

    private static final String PREFS = "tamil_whats_new_prefs";
    private static final String KEY_LAST_CODE = "last_seen_version_code";

    private WhatsNewHelper() {}

    public static void showIfUpdated(Activity activity) {
        try {
            PackageInfo pi = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            int curCode = (int) pi.getLongVersionCode();
            int lastCode = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getInt(KEY_LAST_CODE, 0);

            if (curCode > lastCode) {
                activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit().putInt(KEY_LAST_CODE, curCode).commit();
                showDialog(activity, pi.versionName);
            }
        } catch (Exception ignored) {}
    }

    public static void showDialog(Activity activity, String versionName) {
        String ver = (versionName == null || versionName.isEmpty()) ? "8.3" : versionName;
        String body =
                "• 📅 நித்ரா காலண்டர் 2027 — அனைத்து 12 மாத சுபமுகூர்த்த தேதிகளும் 100% துல்லியமாக அப்டேட்!\n"
                + "• ⭕ வளர்பிறை: 57  •  ▫ தேய்பிறை: 36  •  மொத்தம்: 93 நாட்கள்\n"
                + "• 📐 2வது முகூர்த்த விட்ஜெட் 6×2 (12 slots) layout — ஆகஸ்ட் 12 நாட்களும் cut ஆகாமல் தெரியும்!\n"
                + "• 🌐 Online data (calendar_2027.json) தானாகப் புதுப்பிக்கப்பட்டது!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
