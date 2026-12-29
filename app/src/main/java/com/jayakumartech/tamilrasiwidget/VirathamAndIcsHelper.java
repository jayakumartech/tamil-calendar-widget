package com.jayakumartech.tamilrasiwidget;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Complete 2027 Viratham Calendar browser (computed from real astronomical Tithi/Nakshatra)
 * plus one-click .ICS Calendar Export (compatible with Google Calendar / Phone Calendar).
 */
public final class VirathamAndIcsHelper {

    private VirathamAndIcsHelper() {}

    public static SunMoonCalc.City resolveCity(Activity activity) {
        int idx = WidgetPrefs.getWeatherCityIndex(activity);
        if (idx >= 0 && idx < WeatherHelper.CITIES.length) {
            return SunMoonCalc.findCity(WeatherHelper.CITIES[idx].enName);
        }
        return SunMoonCalc.CITIES[0];
    }

    public static void showVirathamMenu(Activity activity) {
        String[] labels = {
            "🌑 அமாவாசை (Amavasai)",
            "🌕 பௌர்ணமி (Pournami)",
            "🙏 ஏகாதசி (Ekadashi)",
            "🔱 பிரதோஷம் (Pradosham / சனி / சோம)",
            "🐘 சங்கடஹர சதுர்த்தி",
            "🦚 சஷ்டி விரதம் (Sashti)",
            "⭐ கிருத்திகை / ஆடிக்கிருத்திகை",
            "🪔 மாத சிவராத்திரி",
            "🕉️ திருவோணம் (Thiruvonam)"
        };
        String[] keys = {
            "amavasai", "pournami", "ekadashi", "pradosham",
            "sankatahara", "sashti", "karthigai", "shivaratri", "thiruvonam"
        };
        new AlertDialog.Builder(activity)
                .setTitle("🌙 2027 விரத நாட்கள் (Lahiri IST)")
                .setItems(labels, (d, which) -> showVirathamList(activity, labels[which], keys[which]))
                .setNegativeButton("மூடு", null)
                .show();
    }

    private static void showVirathamList(Activity activity, String title, String key) {
        SunMoonCalc.City city = resolveCity(activity);
        StringBuilder sb = new StringBuilder();
        int count = 0;

        for (int m = 0; m < 12; m++) {
            int dim = SunMoonCalc.daysInMonth(2027, m);
            for (int day = 1; day <= dim; day++) {
                SunMoonCalc.AstroDay a = SunMoonCalc.compute(2027, m, day, city);
                boolean match = false;
                String extra = "";
                int dow = SunMoonCalc.dayOfWeek(2027, m, day);
                if ("amavasai".equals(key) && a.tithiIdx == 29) match = true;
                else if ("pournami".equals(key) && a.tithiIdx == 14) match = true;
                else if ("ekadashi".equals(key) && (a.tithiIdx == 10 || a.tithiIdx == 25)) match = true;
                else if ("pradosham".equals(key) && (a.tithiIdx == 12 || a.tithiIdx == 27)) {
                    match = true;
                    if (dow == 6) extra = " • சனி பிரதோஷம்";
                    else if (dow == 1) extra = " • சோமவார பிரதோஷம்";
                } else if ("sankatahara".equals(key) && a.tithiIdx == 18) match = true;
                else if ("sashti".equals(key) && (a.tithiIdx == 5 || a.tithiIdx == 20)) match = true;
                else if ("karthigai".equals(key) && a.nakshatraIdx == 2) {
                    match = true;
                    TamilDateEngine.TamilDate td = TamilDateEngine.fromYmd(2027, m, day);
                    if (td.verified && td.tamilMonthIndex == 3) extra = " • ஆடிக்கிருத்திகை";
                } else if ("shivaratri".equals(key) && a.tithiIdx == 28) match = true;
                else if ("thiruvonam".equals(key) && a.nakshatraIdx == 21) match = true;

                if (match) {
                    count++;
                    String iso = String.format(Locale.US, "%04d-%02d-%02d", 2027, m + 1, day);
                    TamilDateEngine.TamilDate td = TamilDateEngine.fromYmd(2027, m, day);
                    String taDate = td.verified ? td.formatShort(false, false) : "";
                    sb.append("• ").append(iso).append(" (").append(taDate).append(")")
                            .append(extra)
                            .append("\n   முடிவு: ").append(a.tithiEnd12)
                            .append(a.tithiOvernight ? " (+1 நாள்)" : "")
                            .append("\n");
                }
            }
        }
        sb.append("\nஆதாரம்: NOAA/Meeus Thirukanitha (").append(city.nameTa).append(", IST).\n")
                .append("பாரம்பரிய விரதக் குறிப்பு; வாக்கியப் பஞ்சாங்கத்தில் ±1–2 மணி நேரம் மாறலாம்.");

        new AlertDialog.Builder(activity)
                .setTitle(title + " — " + count)
                .setMessage(sb.toString().trim())
                .setPositiveButton("சரி", null)
                .setNeutralButton("பகிர்", (dialog, w) -> {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, title + " (2027)\n\n" + sb.toString().trim());
                    activity.startActivity(Intent.createChooser(send, "பகிர்"));
                })
                .show();
    }

    public static void showLivePanchangamDialog(Activity activity, int year, int month0, int day) {
        SunMoonCalc.City city = resolveCity(activity);
        SunMoonCalc.AstroDay a = SunMoonCalc.compute(year, month0, day, city);
        int dow = SunMoonCalc.dayOfWeek(year, month0, day);
        String iso = String.format(Locale.US, "%04d-%02d-%02d", year, month0 + 1, day);
        TamilDateEngine.TamilDate td = TamilDateEngine.fromYmd(year, month0, day);

        StringBuilder sb = new StringBuilder();
        sb.append("📍 ").append(city.nameTa).append(" • Thirukanitha (Lahiri, IST)\n");
        if (td.verified) sb.append("🗓️ ").append(td.formatFull(false, false)).append("\n");
        sb.append(SunMoonCalc.getLiveStatusLine(a, dow)).append("\n\n");
        sb.append("• திதி: ").append(a.tithiTa).append(" (").append(a.pakshaTa).append(") → ").append(a.tithiEnd12).append(a.tithiOvernight ? " (+1d)" : "").append("\n");
        sb.append("• நட்சத்திரம்: ").append(a.nakshatraTa).append(" (பாதம் ").append(a.pada).append(") → ").append(a.nakshatraEnd12).append(a.nakshatraOvernight ? " (+1d)" : "").append("\n");
        sb.append("• யோகம்: ").append(a.yogaTa).append("\n");
        sb.append("• கரணம்: ").append(a.karanaTa).append("\n");
        sb.append("• சந்திர ராசி: ").append(a.moonRasiTa).append("  •  நிலவு ஒளி: ").append(a.moonIllumination).append("%\n");
        sb.append("• சந்திராஷ்டமம்: ").append(a.chandrashtamamTa).append("\n\n");
        sb.append("🌅 உதயம்: ").append(a.sunrise12).append("  •  🌇 அஸ்தமனம்: ").append(a.sunset12).append("\n");
        sb.append("⏱️ பகல்: ").append(a.dayDuration).append("  •  இரவு: ").append(a.nightDuration).append("\n");
        sb.append("🌟 பிரம்ம முகூர்த்தம்: ").append(a.brahma12).append("\n");
        sb.append("✨ அபிஜித்: ").append(a.abhijit12).append("\n");
        sb.append("🔴 ராகு: ").append(a.rahu12).append("\n");
        sb.append("🟠 எமகண்டம்: ").append(a.yama12).append("\n");
        sb.append("🟡 குளிகை: ").append(a.guligai12).append("\n");
        sb.append("🧭 சூலம்: ").append(a.soolamTa).append(" (பரிகாரம்: ").append(a.parikaramTa).append(")");

        Calendar2027RefData.DayRef ref = Calendar2027RefData.getDay(activity, year, month0, day);
        String refExtras = Calendar2027RefData.formatDayExtras(ref);
        if (!refExtras.isEmpty()) sb.append("\n\n").append(refExtras);

        final String text = sb.toString();
        new AlertDialog.Builder(activity)
                .setTitle("🕉️ பஞ்சாங்கம் — " + iso)
                .setMessage(text)
                .setPositiveButton("சரி", null)
                .setNeutralButton("பகிர்", (d, w) -> {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, "🕉️ பஞ்சாங்கம் — " + iso + "\n\n" + text);
                    activity.startActivity(Intent.createChooser(send, "பகிர்"));
                })
                .show();
    }

    public static void export2027Ics(Activity activity) {
        try {
            List<FestivalData.EventItem> events = FestivalData.getAllEvents2027("all");
            StringBuilder ics = new StringBuilder();
            ics.append("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//JayakumarTech//Tamil Calendar 2027//TA\r\nCALSCALE:GREGORIAN\r\nMETHOD:PUBLISH\r\n");
            int count = 0;
            for (FestivalData.EventItem e : events) {
                String dt = String.format(Locale.US, "%04d%02d%02d", e.year, e.monthIndex + 1, e.day);
                String sum = (e.title + " / " + e.titleEn).replace(",", " ").replace(";", " ");
                ics.append("BEGIN:VEVENT\r\n")
                        .append("UID:").append(dt).append("-").append(count).append("@tamilcalendar.jayakumartech\r\n")
                        .append("DTSTART;VALUE=DATE:").append(dt).append("\r\n")
                        .append("SUMMARY:").append(sum).append("\r\n")
                        .append("END:VEVENT\r\n");
                count++;
            }
            ics.append("END:VCALENDAR\r\n");

            File dir = activity.getExternalFilesDir(null);
            if (dir == null) dir = activity.getFilesDir();
            File out = new File(dir, "tamil-calendar-2027.ics");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(ics.toString().getBytes(StandardCharsets.UTF_8));
            }
            Toast.makeText(activity, "✅ " + count + " events saved: " + out.getName(), Toast.LENGTH_LONG).show();

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/calendar");
            share.putExtra(Intent.EXTRA_TEXT, ics.toString());
            activity.startActivity(Intent.createChooser(share, "2027 .ICS Calendar பகிர்"));
        } catch (Exception ex) {
            Toast.makeText(activity, "Export failed: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
