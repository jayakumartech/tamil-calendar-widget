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
        String ver = (versionName == null || versionName.isEmpty()) ? "8.9" : versionName;
        String body =
                "• 🧩 புதிய தனி \"விட்ஜெட்\" பிரிவு (Widgets Hub) — 5 விட்ஜெட்களும் ஒரே இடத்தில்!\n"
                + "• 👁️ அனைத்து 5 விட்ஜெட்களுக்கும் Live Preview + \"➕ ஹோம் ஸ்கிரீனில் சேர்\" பட்டன்\n"
                + "• 🕰️ தமிழ் கடிகாரத்தில் 5 விதமான Style-கள்: Gold, Emerald, Crimson, Neon & Ivory!\n"
                + "• ✨ இன்று / மாதம் / Tools பிரிவுகள் இனி மிகவும் சுத்தமாக இருக்கும்!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
