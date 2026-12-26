package com.jayakumartech.tamilrasiwidget;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.OutputStream;
import java.util.Calendar;
import java.util.Locale;

/**
 * Generates a crisp shareable PNG image card of today's Tamil Calendar,
 * Panchangam, Suba Muhurtham status, Rasi Palan & Thirukkural.
 */
public final class CardShareHelper {

    private CardShareHelper() {}

    public static void shareTodayCard(Context context, String rasiKey) {
        try {
            Bitmap bmp = buildTodayCardBitmap(context, rasiKey);
            Uri uri = saveToMediaStore(context, bmp);
            if (uri == null) {
                Toast.makeText(context, "படம் சேமிக்க முடியவில்லை.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/png");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(share, "இன்றைய காலண்டர் அட்டையைப் பகிரவும்"));
        } catch (Exception e) {
            Toast.makeText(context, "படமாக பகிர முடியவில்லை. Text share முயற்சிக்கவும்.", Toast.LENGTH_SHORT).show();
        }
    }

    private static Bitmap buildTodayCardBitmap(Context context, String rasiKey) {
        int w = 900;
        int h = 1120;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        // Warm ivory background
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(Color.parseColor("#FAF5ED"));
        canvas.drawRect(0, 0, w, h, bg);

        // Maroon header banner
        Paint header = new Paint(Paint.ANTI_ALIAS_FLAG);
        header.setShader(new LinearGradient(0, 0, w, 220,
                Color.parseColor("#7F1D1D"), Color.parseColor("#B91C1C"),
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, 220, header);

        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setTextAlign(Paint.Align.CENTER);

        Calendar cal = Calendar.getInstance();
        PanchangamData.DayInfo info = PanchangamData.getDayInfo(cal);
        RasiData.Rasi rasi = RasiData.getByKey(rasiKey);
        int rIdx = RasiData.getDailyIndex(cal, rasi.messages.length);

        text.setColor(Color.parseColor("#FDE68A"));
        text.setTextSize(34f);
        text.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("தமிழ் காலண்டர்", w / 2f, 82f, text);

        text.setColor(Color.WHITE);
        text.setTextSize(28f);
        text.setTypeface(Typeface.DEFAULT);
        canvas.drawText(info.tamilMonthDate + " • " + info.paksham, w / 2f, 134f, text);

        text.setColor(Color.parseColor("#FEF3C7"));
        text.setTextSize(24f);
        canvas.drawText(RasiData.getTamilDayShort(cal) + "க்கிழமை • "
                + cal.get(Calendar.DAY_OF_MONTH) + " " + RasiData.getTamilMonthShort(cal)
                + " " + cal.get(Calendar.YEAR), w / 2f, 182f, text);

        // White rounded tear-sheet card
        Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
        card.setColor(Color.WHITE);
        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(4f);
        border.setColor(Color.parseColor("#E5C07B"));

        RectF sheetRect = new RectF(56, 256, w - 56, 980);
        canvas.drawRoundRect(sheetRect, 36, 36, card);
        canvas.drawRoundRect(sheetRect, 36, 36, border);

        // Huge date number
        text.setColor(Color.parseColor("#7F1D1D"));
        text.setTextSize(148f);
        text.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH)), w / 2f, 415f, text);

        // Nokku + Sunrise/Sunset
        text.setColor(Color.parseColor("#B45309"));
        text.setTextSize(26f);
        text.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(info.nokkuNaal + "  •  " + info.sunrise + " / " + info.sunset, w / 2f, 472f, text);

        // Nalla Neram pill
        Paint emeraldBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        emeraldBg.setColor(Color.parseColor("#ECFDF5"));
        RectF leftPill = new RectF(96, 510, w / 2f - 14, 610);
        canvas.drawRoundRect(leftPill, 22, 22, emeraldBg);

        text.setColor(Color.parseColor("#047857"));
        text.setTextSize(24f);
        canvas.drawText("நல்ல நேரம்", leftPill.centerX(), 548f, text);
        text.setTextSize(28f);
        canvas.drawText(info.nallaNeram, leftPill.centerX(), 590f, text);

        // Rahu Kaalam pill
        Paint roseBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        roseBg.setColor(Color.parseColor("#FEF2F2"));
        RectF rightPill = new RectF(w / 2f + 14, 510, w - 96, 610);
        canvas.drawRoundRect(rightPill, 22, 22, roseBg);

        text.setColor(Color.parseColor("#B91C1C"));
        text.setTextSize(24f);
        canvas.drawText("ராகு காலம்", rightPill.centerX(), 548f, text);
        text.setTextSize(28f);
        canvas.drawText(info.kettaNeram, rightPill.centerX(), 590f, text);

        // Gowri & Muhurtham
        text.setColor(Color.parseColor("#065F46"));
        text.setTextSize(24f);
        text.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("கௌரி: காலை " + info.gowriMorning + " • மாலை " + info.gowriEvening, w / 2f, 668f, text);

        Paint goldBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        goldBg.setColor(Color.parseColor("#FEF3C7"));
        RectF muhPill = new RectF(96, 696, w - 96, 758);
        canvas.drawRoundRect(muhPill, 20, 20, goldBg);
        text.setColor(Color.parseColor("#92400E"));
        text.setTextSize(24f);
        canvas.drawText(info.muhurthamShortText, w / 2f, 736f, text);

        // Rasi Palan
        text.setColor(Color.parseColor("#9A1B32"));
        text.setTextSize(26f);
        canvas.drawText(rasi.icon + " " + rasi.name + " இன்றைய பலன்", w / 2f, 818f, text);

        text.setColor(Color.parseColor("#1F2937"));
        text.setTextSize(23f);
        text.setTypeface(Typeface.DEFAULT);
        drawCenteredWrapped(canvas, rasi.messages[rIdx], w / 2f, 860f, w - 180, 32f, text);

        // Footer
        text.setColor(Color.parseColor("#6B7280"));
        text.setTextSize(22f);
        text.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("தமிழ் காலண்டர் & ராசி விட்ஜெட் v6.5", w / 2f, 1052f, text);

        return bmp;
    }

    private static void drawCenteredWrapped(Canvas canvas, String str, float cx, float startY,
                                            float maxWidth, float lineHeight, Paint paint) {
        String[] words = str.split(" ");
        StringBuilder line = new StringBuilder();
        float y = startY;
        for (String word : words) {
            String candidate = line.length() == 0 ? word : (line + " " + word);
            if (paint.measureText(candidate) > maxWidth && line.length() > 0) {
                canvas.drawText(line.toString(), cx, y, paint);
                line = new StringBuilder(word);
                y += lineHeight;
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            canvas.drawText(line.toString(), cx, y, paint);
        }
    }

    private static Uri saveToMediaStore(Context context, Bitmap bmp) throws Exception {
        String fileName = "TamilCalendar_" + System.currentTimeMillis() + ".png";
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/TamilCalendar");
        }
        Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) return null;
        try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
            if (out == null) return null;
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out);
        }
        return uri;
    }
}
