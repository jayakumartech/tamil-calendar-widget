package com.jayakumartech.tamilrasiwidget;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Checks GitHub Releases API for newer versions of TamilRasiWidget,
 * downloads the APK in-app with a progress indicator, and launches the Android installer.
 */
public final class AppUpdater {

    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/jayakumartech/tamil-calendar-widget/releases/latest";

    private AppUpdater() {}

    public static void checkForUpdate(final Activity activity, final boolean manual) {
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
                conn.setRequestProperty("User-Agent", "TamilRasiWidget-Android");

                int code = conn.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    if (manual) {
                        mainHandler.post(() -> Toast.makeText(
                                activity,
                                code == 404 ? "இப்போ புது அப்டேட் எதுவும் இல்லை." : "அப்டேட் செக் செய்ய முடியவில்லை (" + code + ")",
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
                String releaseNotes = json.optString("body", "புதிய மாற்றங்கள் மற்றும் bug fixes.").trim();
                if (releaseNotes.isEmpty()) releaseNotes = "புதிய மாற்றங்கள் மற்றும் bug fixes.";

                String apkUrl = null;
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.getJSONObject(i);
                        String name = asset.optString("name", "");
                        if (name.toLowerCase().endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url", null);
                            break;
                        }
                    }
                }

                if (apkUrl == null || tagName.isEmpty()) {
                    if (manual) {
                        mainHandler.post(() -> Toast.makeText(
                                activity, "இப்போ புது அப்டேட் APK கிடைக்கவில்லை.", Toast.LENGTH_SHORT
                        ).show());
                    }
                    return;
                }

                PackageInfo pInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
                String currentVersion = pInfo.versionName == null ? "0" : pInfo.versionName;
                final String finalTag = tagName;
                final String finalNotes = releaseNotes;
                final String finalApkUrl = apkUrl;

                if (isNewerVersion(tagName, currentVersion)) {
                    mainHandler.post(() -> {
                        if (!activity.isFinishing()) {
                            showUpdateDialog(activity, finalTag, currentVersion, finalNotes, finalApkUrl);
                        }
                    });
                } else if (manual) {
                    mainHandler.post(() -> Toast.makeText(
                            activity,
                            "நீங்க ஏற்கனவே லேட்டஸ்ட் version (v" + currentVersion + ") பயன்படுத்துறீங்க ✓",
                            Toast.LENGTH_SHORT
                    ).show());
                }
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

    private static boolean isNewerVersion(String remoteTag, String localVersion) {
        String r = remoteTag.replaceFirst("^[vV]", "").trim();
        String l = localVersion.replaceFirst("^[vV]", "").trim();
        String[] rp = r.split("\\.");
        String[] lp = l.split("\\.");
        int len = Math.max(rp.length, lp.length);
        for (int i = 0; i < len; i++) {
            int rv = i < rp.length ? parseIntSafe(rp[i]) : 0;
            int lv = i < lp.length ? parseIntSafe(lp[i]) : 0;
            if (rv != lv) return rv > lv;
        }
        return false;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private static void showUpdateDialog(final Activity activity, String newTag, String currentVer,
                                         String notes, final String apkUrl) {
        new AlertDialog.Builder(activity)
                .setTitle("🚀 புதிய அப்டேட் இருக்கு! (" + newTag + ")")
                .setMessage("உங்கள் version: v" + currentVer + "\nபுதிய version: " + newTag + "\n\n" + notes)
                .setPositiveButton("இப்பவே அப்டேட் செய்", (dialog, which) -> downloadAndInstall(activity, apkUrl))
                .setNegativeButton("பின்னர்", null)
                .show();
    }

    @SuppressWarnings("deprecation")
    private static void downloadAndInstall(final Activity activity, final String apkUrl) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(
                    activity,
                    "முதலில் 'Install unknown apps' அனுமதி கொடுத்துட்டு மீண்டும் அப்டேட் அழுத்துங்க.",
                    Toast.LENGTH_LONG
            ).show();
            Intent permIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(permIntent);
            return;
        }

        final ProgressDialog progress = new ProgressDialog(activity);
        progress.setTitle("அப்டேட் டவுன்லோட் ஆகுது...");
        progress.setMessage("தயவுசெய்து காத்திருக்கவும்");
        progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progress.setIndeterminate(false);
        progress.setMax(100);
        progress.setCancelable(false);
        progress.show();

        final Handler mainHandler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(apkUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.connect();

                int totalSize = conn.getContentLength();
                File outFile = ApkContentProvider.getUpdateFile(activity);
                InputStream in = conn.getInputStream();
                FileOutputStream out = new FileOutputStream(outFile);

                byte[] buffer = new byte[8192];
                int bytesRead;
                long downloaded = 0;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                    downloaded += bytesRead;
                    if (totalSize > 0) {
                        final int pct = (int) ((downloaded * 100) / totalSize);
                        mainHandler.post(() -> progress.setProgress(pct));
                    }
                }
                out.flush();
                out.close();
                in.close();

                mainHandler.post(() -> {
                    progress.dismiss();
                    launchInstaller(activity);
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    progress.dismiss();
                    Toast.makeText(activity, "டவுன்லோட் தோல்வி. மீண்டும் முயற்சிக்கவும்.", Toast.LENGTH_LONG).show();
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private static void launchInstaller(Activity activity) {
        Intent install = new Intent(Intent.ACTION_VIEW);
        install.setDataAndType(ApkContentProvider.getUpdateUri(), "application/vnd.android.package-archive");
        install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            activity.startActivity(install);
        } catch (Exception e) {
            Toast.makeText(activity, "Installer திறக்க முடியவில்லை.", Toast.LENGTH_LONG).show();
        }
    }
}
