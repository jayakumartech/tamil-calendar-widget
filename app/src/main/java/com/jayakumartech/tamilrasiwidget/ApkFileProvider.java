package com.jayakumartech.tamilrasiwidget;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Minimal read-only ContentProvider that serves ONLY the downloaded in-app update APK
 * to the Android Package Installer (no external browser needed, zero third-party deps).
 */
public class ApkFileProvider extends ContentProvider {

    public static Uri getApkUri(Context context) {
        return Uri.parse("content://" + context.getPackageName() + ".apkprovider/update.apk");
    }

    public static File getApkFile(Context context) {
        File dir = new File(context.getFilesDir(), "updates");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "tamil-calendar-update.apk");
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        Context ctx = getContext();
        if (ctx == null || uri == null || !"/update.apk".equals(uri.getPath())) {
            throw new FileNotFoundException("Invalid APK URI");
        }
        File f = getApkFile(ctx);
        if (!f.exists()) {
            throw new FileNotFoundException("Update APK not found");
        }
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return "application/vnd.android.package-archive";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        Context ctx = getContext();
        if (ctx == null) return null;
        File f = getApkFile(ctx);
        String[] cols = {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor cursor = new MatrixCursor(cols, 1);
        cursor.addRow(new Object[]{"tamil-calendar-update.apk", f.exists() ? f.length() : 0L});
        return cursor;
    }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
