package com.jayakumartech.tamilrasiwidget;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Play-Protect-safe update checker using GitHub Releases API.
 * - No REQUEST_INSTALL_PACKAGES permission or custom APK dropper.
 * - 1 version behind: Soft update (Update / Ignore).
 * - 2+ versions behind: Forced update (Update / Exit App).
 * - Tapping Update opens the official GitHub release download URL in the browser.
 */
public final class AppUpdater {

    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/jayakumartech/tamil-calendar-widget/releases/latest";

    private static long lastAutoCheckMs = 0L;
    private static boolean dialogShowing = false;
    private static final long AUTO_CHECK_COOLDOWN_MS = 60_000L;

    private AppUpdater() {}

    public static void checkForUpdate(final Activity activity, final boolean manual) {
        long now = System.currentTimeMillis();
        if (!manual && (dialogShowing || (now - lastAutoCheckMs < AUTO_CHECK_COOLDOWN_MS))) {
            return;
        }
        lastAutoCheckMs = now;

        final Handler mainHandler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(LATEST_RELEASE_API);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "TamilCalendar-Android");

                int code = conn.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    if (manual) {
                        mainHandler.post(() -> Toast.makeText(
                                activity,
                                code == 404 ? "புது அப்டேட் எதுவும் இல்லை." : "அப்டேட் செக் செய்ய முடியவில்லை (" + code + ")",
                                Toast.LENGTH_SHORT
                        ).show());
                    }
                    return;
                }

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                JSONObject json = new JSONObject(sb.toString());
                String tagName = json.optString("tag_name", "").trim();
                String htmlUrl = json.optString("html_url", "https://github.com/jayakumartech/tamil-calendar-widget/releases/latest");
                String releaseNotes = json.optString("body", "புதிய மாற்றங்கள் மற்றும் மேம்பாடுகள்.").trim();
                if (releaseNotes.isEmpty()) releaseNotes = "புதிய மாற்றங்கள் மற்றும் மேம்பாடுகள்.";

                String downloadUrl = htmlUrl;
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.getJSONObject(i);
                        if (asset.optString("name", "").toLowerCase().endsWith(".apk")) {
                            downloadUrl = asset.optString("browser_download_url", htmlUrl);
                            break;
                        }
                    }
                }

                PackageInfo pInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
                String currentVersion = pInfo.versionName == null ? "0" : pInfo.versionName;
                final int behindSteps = getVersionDiffSteps(tagName, currentVersion);

                if (behindSteps <= 0) {
                    if (manual) {
                        mainHandler.post(() -> Toast.makeText(
                                activity,
                                "லேட்டஸ்ட் version (v" + currentVersion + ") ஏற்கனவே உள்ளது ✓",
                                Toast.LENGTH_SHORT
                        ).show());
                    }
                    return;
                }

                final boolean forceUpdate = behindSteps >= 2;
                String ignoredTag = WidgetPrefs.getIgnoredUpdateTag(activity);
                if (!manual && !forceUpdate && tagName.equalsIgnoreCase(ignoredTag)) {
                    return;
                }

                final String finalTag = tagName;
                final String finalNotes = releaseNotes;
                final String finalDownloadUrl = downloadUrl;

                mainHandler.post(() -> {
                    showUpdateNotification(activity, finalTag, finalNotes, finalDownloadUrl);
                    if (!activity.isFinishing() && !dialogShowing) {
                        showUpdateDialog(activity, finalTag, currentVersion, finalNotes, finalDownloadUrl, forceUpdate);
                    }
                });
            } catch (Exception e) {
                if (manual) {
                    mainHandler.post(() -> Toast.makeText(
                            activity, "இன்டர்நெட் கனெக்ஷனை சரிபாருங்க.", Toast.LENGTH_SHORT
                    ).show());
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private static int getVersionDiffSteps(String remoteTag, String localVersion) {
        String r = remoteTag.replaceFirst("^[vV]", "").trim();
        String l = localVersion.replaceFirst("^[vV]", "").trim();
        String[] rp = r.split("\\.");
        String[] lp = l.split("\\.");

        int rMaj = rp.length > 0 ? parseIntSafe(rp[0]) : 0;
        int lMaj = lp.length > 0 ? parseIntSafe(lp[0]) : 0;
        if (rMaj > lMaj) return Math.max(2, (rMaj - lMaj) * 10);
        if (rMaj < lMaj) return 0;

        int rMin = rp.length > 1 ? parseIntSafe(rp[1]) : 0;
        int lMin = lp.length > 1 ? parseIntSafe(lp[1]) : 0;
        if (rMin > lMin) return rMin - lMin;
        if (rMin < lMin) return 0;

        int rPatch = rp.length > 2 ? parseIntSafe(rp[2]) : 0;
        int lPatch = lp.length > 2 ? parseIntSafe(lp[2]) : 0;
        return Math.max(0, rPatch - lPatch);
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private static void showUpdateDialog(final Activity activity, final String newTag, String currentVer,
                                         String notes, final String downloadUrl, final boolean forceUpdate) {
        dialogShowing = true;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setCancelable(!forceUpdate);

        if (forceUpdate) {
            builder.setTitle("கட்டாய அப்டேட் (" + newTag + ")")
                    .setMessage("உங்கள் version: v" + currentVer + "\nபுதிய version: " + newTag
                            + "\n\nதொடர உடனே அப்டேட் செய்யவும்.\n\n" + notes)
                    .setPositiveButton("அப்டேட் செய்", (dialog, which) -> {
                        dialogShowing = false;
                        openDownload(activity, downloadUrl);
                    })
                    .setNegativeButton("வெளியேறு", (dialog, which) -> {
                        dialogShowing = false;
                        activity.finishAffinity();
                    });
        } else {
            builder.setTitle("புதிய அப்டேட் (" + newTag + ")")
                    .setMessage("உங்கள் version: v" + currentVer + "\nபுதிய version: " + newTag + "\n\n" + notes)
                    .setPositiveButton("அப்டேட் செய்", (dialog, which) -> {
                        dialogShowing = false;
                        WidgetPrefs.setIgnoredUpdateTag(activity, "");
                        openDownload(activity, downloadUrl);
                    })
                    .setNegativeButton("இக்னோர்", (dialog, which) -> {
                        dialogShowing = false;
                        WidgetPrefs.setIgnoredUpdateTag(activity, newTag);
                    })
                    .setOnCancelListener(d -> dialogShowing = false);
        }

        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(!forceUpdate);
        dialog.show();
    }

    private static void showUpdateNotification(Activity activity, String newTag, String notes, String downloadUrl) {
        try {
            if (Build.VERSION.SDK_INT >= 33
                    && activity.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            NotificationManager nm = (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            String chId = "tamil_app_updates";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel ch = new NotificationChannel(chId, "ஆப் அப்டேட்கள்", NotificationManager.IMPORTANCE_DEFAULT);
                ch.setDescription("புதிய version அப்டேட் மற்றும் மாற்றங்கள்");
                nm.createNotificationChannel(ch);
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl));
            PendingIntent pi = PendingIntent.getActivity(
                    activity, 9501, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            String cleanNotes = notes.replace("\r", "").trim();
            String shortNotes = cleanNotes.length() > 140 ? cleanNotes.substring(0, 140) + "..." : cleanNotes;

            Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? new Notification.Builder(activity, chId)
                    : new Notification.Builder(activity);
            b.setSmallIcon(R.drawable.ic_launcher)
                    .setContentTitle("🔔 புதிய அப்டேட் " + newTag + " தயார்!")
                    .setContentText(shortNotes)
                    .setStyle(new Notification.BigTextStyle().bigText(cleanNotes))
                    .setAutoCancel(true)
                    .setContentIntent(pi);
            nm.notify(9501, b.build());
        } catch (Exception ignored) {}
    }

    private static void openDownload(Activity activity, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            activity.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(activity, "டவுன்லோட் பக்கம் திறக்க முடியவில்லை.", Toast.LENGTH_SHORT).show();
        }
    }
}
