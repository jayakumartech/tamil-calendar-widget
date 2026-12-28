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
                "• 📐 2வது முகூர்த்த விட்ஜெட் 5×2 layout (எந்த மாதமும் cut ஆகாது!)\n"
                + "• 🌐 Online Verified Data Auto-Sync (calendar_2027.json)\n"
                + "• 🏷️ சுத்தமான தமிழ் கிழமைகள் (ஞா, தி, செ, பு, வி, வெ, ச)\n"
                + "• ⚙️ Settings-ல் 'Online டேட்டா Sync' ஆப்ஷன் & Revision தேதி\n"
                + "• ⏰ Live Time Status & இன்றைய ஹோரை (Hora)\n"
                + "• 📝 முழு Notes & Tasks Manager (Search, Pin, Done, Delete)\n"
                + "• 🔔 Update Push Notification + Post-Update What's New!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
