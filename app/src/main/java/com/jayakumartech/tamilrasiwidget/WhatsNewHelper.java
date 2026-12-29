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
        String ver = (versionName == null || versionName.isEmpty()) ? "8.7" : versionName;
        String body =
                "• 🕉️ துல்லிய வானியல் பஞ்சாங்கம் (NOAA Sunrise/Sunset + Meeus/Lahiri Tithi, Nakshatra, Yoga, Karana, Chandrashtamam)\n"
                + "• ⏱️ Live ராகு / எமகண்டம் / குளிகை மீதமுள்ள நேரம் + பிரம்ம/அபிஜித் முகூர்த்தம் + சூலம்/பரிகாரம்\n"
                + "• 🌆 8 தமிழ்நாடு நகரங்களுக்குத் தனித்தனி சூரிய உதயம்/அஸ்தமனம்\n"
                + "• 🌙 2027 முழு விரத நாட்கள் பட்டியல் (அமாவாசை, பௌர்ணமி, ஏகாதசி, பிரதோஷம், சஷ்டி, கிருத்திகை, சிவராத்திரி, திருவோணம்)\n"
                + "• 📅 One-click .ICS Calendar Export (Google / Phone Calendar import)";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
