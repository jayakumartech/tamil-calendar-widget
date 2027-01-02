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
        String ver = (versionName == null || versionName.isEmpty()) ? "9.1" : versionName;
        String body =
                "• 🛠️ விட்ஜெட் பேஜ் Scroll & Alignment முழுமையாக சரிசெய்யப்பட்டது!\n"
                + "• ⏱️ 3 Analog கடிகார Style-கள்: Classic Round, Square Dial & Minimal Dark\n"
                + "• 🔢 3 Digital கடிகார Style-கள்: Big Bold, Flip Cards & Hero Digital\n"
                + "• ⬇️ இனி வரும் அனைத்து அப்டேட்களும் ஆப்புக்குள்ளேயே நேரடியாக இன்ஸ்டால் ஆகும்!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
