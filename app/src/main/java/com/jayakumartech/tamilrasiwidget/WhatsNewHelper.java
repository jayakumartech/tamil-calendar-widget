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
        String ver = (versionName == null || versionName.isEmpty()) ? "8.8" : versionName;
        String body =
                "• 🕰️ புதிய 5வது விட்ஜெட்: தமிழ் கடிகாரம் (Analog + Digital)\n"
                + "• 📅 இடதுபுறம்: ஆங்கில தேதி, தமிழ் மாதம், கிழமை & வளர்பிறை/தேய்பிறை முகூர்த்தம்\n"
                + "• ⏱️ வலதுபுறம்: Analog கடிகாரம் (நொடி முள்ளுடன்) + கீழே Gold Digital கடிகாரம்\n"
                + "• ⭕ அனைத்து விட்ஜெட்களிலும் முகூர்த்த நாள் வளர்பிறையா / தேய்பிறையா எனத் தெளிவாகக் காட்டும்!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
