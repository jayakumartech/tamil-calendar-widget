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
 * Checks GitHub Releases API automatically when the app opens.
 * - 1 version behind: Soft update dialog (Update / Ignore).
 * - 2+ versions behind (or newer major version): Forced update dialog (Update / Exit App).
 */
public final class AppUpdater {

    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/jayakumartech/tamil-calendar-widget/releases/latest";

    private static long lastAutoCheckMs = 0L;
    private static boolean dialogShowing = false;
    private static final long AUTO_CHECK_COOLDOWN_MS = 60_000L; // 1 minute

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
                final int behindSteps = getVersionDiffSteps(tagName, currentVersion);

                if (behindSteps <= 0) {
                    if (manual) {
                        mainHandler.post(() -> Toast.makeText(
                                activity,
                                "நீங்க ஏற்கனவே லேட்டஸ்ட் version (v" + currentVersion + ") பயன்படுத்துறீங்க ✓",
                                Toast.LENGTH_SHORT
                        ).show());
                    }
                    return;
                }

                final boolean forceUpdate = behindSteps >= 2;
                String ignoredTag = WidgetPrefs.getIgnoredUpdateTag(activity);
                if (!manual && !forceUpdate && tagName.equalsIgnoreCase(ignoredTag)) {
                    // User already ignored this minor release; wait for next version or forced threshold.
                    return;
                }

                final String finalTag = tagName;
                final String finalNotes = releaseNotes;
                final String finalApkUrl = apkUrl;

                mainHandler.post(() -> {
                    if (!activity.isFinishing() && !dialogShowing) {
                        showUpdateDialog(activity, finalTag, currentVersion, finalNotes, finalApkUrl, forceUpdate);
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

    /**
     * Returns positive step count if remote is newer than local:
     * - Major version jump -> returns at least 2 (triggers forced update).
     * - Minor version diff -> returns (remoteMinor - localMinor).
     * - Patch diff -> returns (remotePatch - localPatch).
     * - Same or older -> returns 0.
     */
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
                                         String notes, final String apkUrl, final boolean forceUpdate) {
        dialogShowing = true;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setCancelable(!forceUpdate);

        if (forceUpdate) {
            builder.setTitle("⚠️ கட்டாய அப்டேட் (" + newTag + ")")
                    .setMessage("நீங்கள் பழைய version (v" + currentVer + ") பயன்படுத்துகிறீர்கள்.\n"
                            + "புதிய version: " + newTag + "\n\n"
                            + "ஆப்பைத் தொடர்ந்து பயன்படுத்த உடனே அப்டேட் செய்யவும்.\n\n"
                            + notes)
                    .setPositiveButton("இப்பவே அப்டேட் செய்", (dialog, which) -> {
                        dialogShowing = false;
                        downloadAndInstall(activity, apkUrl, true);
                    })
                    .setNegativeButton("வெளியேறு (Exit)", (dialog, which) -> {
                        dialogShowing = false;
                        activity.finishAffinity();
                    });
        } else {
            builder.setTitle("🚀 புதிய அப்டேட் இருக்கு! (" + newTag + ")")
                    .setMessage("உங்கள் version: v" + currentVer + "\nபுதிய version: " + newTag + "\n\n" + notes)
                    .setPositiveButton("இப்பவே அப்டேட் செய்", (dialog, which) -> {
                        dialogShowing = false;
                        WidgetPrefs.setIgnoredUpdateTag(activity, "");
                        downloadAndInstall(activity, apkUrl, false);
                    })
                    .setNegativeButton("இக்னோர் (Ignore)", (dialog, which) -> {
                        dialogShowing = false;
                        WidgetPrefs.setIgnoredUpdateTag(activity, newTag);
                        Toast.makeText(activity, newTag + " இக்னோர் செய்யப்பட்டது.", Toast.LENGTH_SHORT).show();
                    })
                    .setOnCancelListener(d -> dialogShowing = false);
        }

        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(!forceUpdate);
        dialog.show();
    }

    @SuppressWarnings("deprecation")
    private static void downloadAndInstall(final Activity activity, final String apkUrl, final boolean forceUpdate) {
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
            if (forceUpdate) {
                lastAutoCheckMs = 0L; // Re-prompt cleanly when returning from Settings
            }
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
                    if (forceUpdate) {
                        lastAutoCheckMs = 0L;
                    }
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
