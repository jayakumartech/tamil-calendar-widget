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
        String ver = (versionName == null || versionName.isEmpty()) ? "8.5" : versionName;
        String body =
                "• 🏠 வாஸ்து நாட்கள் (8) — நேர விவரங்களுடன் தனிப் பட்டியல் & பகிர்வு\n"
                + "• ✨ மைத்ர முகூர்த்தம் (29) — லக்ன நேரங்களுடன் தனிப் பட்டியல்\n"
                + "• 🙏 சிரார்த்தம் / திதி நாட்கள் (56) முழுப் பட்டியல்\n"
                + "• 🎉 2027 நீண்ட வார இறுதி விடுமுறைகள் (Long Weekend Finder)\n"
                + "• 🔍 2027 உலகளாவிய தேடல் (விழா, விடுமுறை, வாஸ்து, மைத்ரம், திதி)\n"
                + "• 🎨 புதிய Tamil Heritage (Forest Emerald + Temple Gold) வடிவமைப்பு!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
