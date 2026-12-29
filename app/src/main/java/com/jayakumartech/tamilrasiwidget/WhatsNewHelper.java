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
        String ver = (versionName == null || versionName.isEmpty()) ? "8.2" : versionName;
        String body =
                "• 📅 2027 சுபமுகூர்த்த நாட்கள் சரிபார்ப்பு & திருத்தம் (60 நாட்கள்: 35 வளர்பிறை, 25 தேய்பிறை)\n"
                + "• ✅ புரட்டாசி 1 (Sep 17), தீபாவளி (Oct 28), மார்கழி 1 (Dec 16) நீக்கப்பட்டது\n"
                + "• 🌙 அனைத்து வளர்பிறை / தேய்பிறை வகைகளும் 2027 அமாவாசை & பௌர்ணமி படி சரிபார்க்கப்பட்டது\n"
                + "• 🗓️ 4வது Dual English+Tamil மாத விட்ஜெட் 6×7 aligned grid\n"
                + "• 🌐 Online data (calendar_2027.json) தானாகப் புதுப்பிக்கப்பட்டது!";

        new AlertDialog.Builder(activity)
                .setTitle("🎉 புதிய அப்டேட் (v" + ver + ")")
                .setMessage(body)
                .setPositiveButton("சரி", null)
                .show();
    }
}
