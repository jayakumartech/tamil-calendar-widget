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
        String ver = (versionName == null || versionName.isEmpty()) ? "7.3" : versionName;
        String body =
                "• ⏰ Live Time Status & இன்றைய ஹோரை (Hora)\n"
                + "• 📝 முழு Notes & Tasks Manager (Search, Pin, Edit, Done)\n"
                + "• 🎂 Yearly Repeating Birthdays & Anniversaries (1-day alert)\n"
                + "• ⭐ திருக்குறள் Bookmark & விரிவாக்கப்பட்ட தொகுப்பு\n"
                + "• 🏠 புதிய 4×3 Dual English+Tamil மாதாந்திர விட்ஜெட்\n"
                + "• 📏 Widget Font Size & Transparency Settings\n"
                + "• ⚙️ Organized Settings (Language, Theme, Clock, Week Start)\n"
                + "• 🔔 Update Push Notification + Post-Update What's New!\n"
                + "• 📅 முந்தைய v7.2: 63 சரிபார்க்கப்பட்ட 2027 முகூர்த்த தேதிகள் & தமிழ் தேதி!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
