package com.jayakumartech.tamilrasiwidget;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Interactive offline browser dialogs for 2027 annual calendar features:
 * Vastu (8), Mythra Muhurtham (29), Srardham (56), Long Weekends (TN Govt 2027),
 * and Global Search across festivals, holidays, Vastu, Mythra & Srardham.
 */
public final class AnnualBrowserHelper {

    private AnnualBrowserHelper() {}

    public static void showVastuDialog(Activity activity) {
        List<Calendar2027RefData.ListEntry> list = Calendar2027RefData.getVastuList(activity);
        StringBuilder sb = new StringBuilder();
        for (Calendar2027RefData.ListEntry e : list) {
            sb.append("• ").append(e.dateIso).append(" (").append(e.weekday).append(")\n")
                    .append("   ").append(e.tamilDate).append(" • ").append(e.detail).append("\n\n");
        }
        sb.append("குறிப்பு: இவை பாரம்பரிய வாஸ்து நேரங்கள் (reference). கட்டுமானப் பாதுகாப்பு / பொறியியல் ஆலோசனையாகக் கருத வேண்டாம்.");
        showShareableDialog(activity, "🏠 2027 வாஸ்து நாட்கள் (" + list.size() + ")", sb.toString().trim());
    }

    public static void showMythraDialog(Activity activity) {
        List<Calendar2027RefData.ListEntry> list = Calendar2027RefData.getMythraList(activity);
        StringBuilder sb = new StringBuilder();
        for (Calendar2027RefData.ListEntry e : list) {
            sb.append("• ").append(e.dateIso).append(" (").append(e.weekday).append(") — ").append(e.tamilDate).append("\n")
                    .append("   ").append(e.detail).append("\n\n");
        }
        sb.append("குறிப்பு: கடன் தீர்க்க / நல்ல தொடக்கத்திற்குப் பயன்படுத்தப்படும் பாரம்பரிய மைத்ர முகூர்த்த நேரங்கள் (reference).");
        showShareableDialog(activity, "✨ 2027 மைத்ர முகூர்த்தம் (" + list.size() + ")", sb.toString().trim());
    }

    public static void showSrardhamDialog(Activity activity) {
        List<Calendar2027RefData.ListEntry> list = Calendar2027RefData.getSrardhamList(activity);
        StringBuilder sb = new StringBuilder();
        for (Calendar2027RefData.ListEntry e : list) {
            sb.append("• ").append(e.dateIso).append(" (").append(e.weekday).append(") — ").append(e.tamilDate)
                    .append(" • ").append(e.detail).append("\n");
        }
        showShareableDialog(activity, "🙏 2027 சிரார்த்தம் / திதி (" + list.size() + ")", sb.toString().trim());
    }

    public static void showLongWeekendsDialog(Activity activity) {
        List<FestivalData.EventItem> events = FestivalData.getAllEvents2027("holiday");
        StringBuilder sb = new StringBuilder();
        int count = 0;
        Calendar c = Calendar.getInstance();
        for (FestivalData.EventItem ev : events) {
            if (ev.year != 2027) continue;
            c.clear();
            c.set(ev.year, ev.monthIndex, ev.day);
            int dow = c.get(Calendar.DAY_OF_WEEK);
            String label = null;
            if (dow == Calendar.FRIDAY) label = "வெள்ளி–சனி–ஞாயிறு (3 நாள் விடுமுறை)";
            else if (dow == Calendar.MONDAY) label = "சனி–ஞாயிறு–திங்கள் (3 நாள் விடுமுறை)";
            else if (dow == Calendar.THURSDAY) label = "வியாழன் (வெள்ளி விடுப்பு எடுத்தால் 4 நாள்!)";
            else if (dow == Calendar.TUESDAY) label = "செவ்வாய் (திங்கள் விடுப்பு எடுத்தால் 4 நாள்!)";

            if (label != null) {
                count++;
                String iso = String.format(Locale.US, "%04d-%02d-%02d", ev.year, ev.monthIndex + 1, ev.day);
                sb.append("• ").append(iso).append(" — ").append(ev.title).append("\n")
                        .append("   ➜ ").append(label).append("\n\n");
            }
        }
        if (count == 0) {
            sb.append("நீண்ட வார இறுதி விடுமுறைகள் கிடைக்கவில்லை.");
        }
        sb.append("ஆதாரம்: TN G.O. Ms. No. 613 (06 Oct 2026).");
        showShareableDialog(activity, "🎉 2027 நீண்ட வார இறுதி (" + count + ")", sb.toString().trim());
    }

    public static void showGlobalSearchDialog(Activity activity) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, pad / 2);

        EditText input = new EditText(activity);
        input.setHint("விழா, விடுமுறை, வாஸ்து, தேதி தேடு...");
        input.setSingleLine(true);
        container.addView(input);

        ScrollView scroll = new ScrollView(activity);
        TextView results = new TextView(activity);
        results.setTextSize(13f);
        results.setPadding(0, pad / 2, 0, pad / 2);
        scroll.addView(results);
        container.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                Math.round(320 * activity.getResources().getDisplayMetrics().density)
        ));

        Runnable doSearch = () -> {
            String q = input.getText().toString().trim().toLowerCase(Locale.ROOT);
            StringBuilder sb = new StringBuilder();
            int hits = 0;

            for (FestivalData.EventItem e : FestivalData.getAllEvents2027("all")) {
                String iso = String.format(Locale.US, "%04d-%02d-%02d", e.year, e.monthIndex + 1, e.day);
                String hay = (e.title + " " + e.titleEn + " " + iso + " " + e.note).toLowerCase(Locale.ROOT);
                if (q.isEmpty() || hay.contains(q)) {
                    if (hits < 40) {
                        sb.append(e.icon).append(" ").append(iso).append(" — ").append(e.title).append("\n");
                    }
                    hits++;
                }
            }
            for (Calendar2027RefData.ListEntry v : Calendar2027RefData.getVastuList(activity)) {
                String hay = ("வாஸ்து vastu " + v.dateIso + " " + v.tamilDate + " " + v.detail).toLowerCase(Locale.ROOT);
                if (!q.isEmpty() && hay.contains(q)) {
                    sb.append("🏠 ").append(v.dateIso).append(" — வாஸ்து: ").append(v.detail).append("\n");
                    hits++;
                }
            }
            for (Calendar2027RefData.ListEntry m : Calendar2027RefData.getMythraList(activity)) {
                String hay = ("மைத்ர mythra " + m.dateIso + " " + m.tamilDate + " " + m.detail).toLowerCase(Locale.ROOT);
                if (!q.isEmpty() && hay.contains(q)) {
                    sb.append("✨ ").append(m.dateIso).append(" — மைத்ரம்: ").append(m.detail).append("\n");
                    hits++;
                }
            }
            for (Calendar2027RefData.ListEntry s : Calendar2027RefData.getSrardhamList(activity)) {
                String hay = ("சிரார்த்தம் srardham " + s.dateIso + " " + s.tamilDate + " " + s.detail).toLowerCase(Locale.ROOT);
                if (!q.isEmpty() && hay.contains(q)) {
                    sb.append("🙏 ").append(s.dateIso).append(" — ").append(s.detail).append("\n");
                    hits++;
                }
            }
            if (hits == 0) {
                results.setText("முடிவுகள் இல்லை. வேறு சொல் கொண்டு தேடுங்கள்.");
            } else {
                String head = q.isEmpty()
                        ? "அனைத்து 2027 முக்கிய நாட்கள் (முதல் 40 / " + hits + "):\n\n"
                        : "தேடல் முடிவுகள் (" + hits + "):\n\n";
                results.setText(head + sb.toString().trim());
            }
        };

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { doSearch.run(); }
        });
        doSearch.run();

        new AlertDialog.Builder(activity)
                .setTitle("🔍 2027 உலகளாவிய தேடல்")
                .setView(container)
                .setPositiveButton("மூடு", null)
                .show();
    }

    private static void showShareableDialog(Activity activity, String title, String content) {
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(content)
                .setPositiveButton("சரி", null)
                .setNeutralButton("பகிர்", (d, w) -> {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, title + "\n\n" + content + "\n\n— தமிழ் நாட்காட்டி & ராசி விட்ஜெட்");
                    activity.startActivity(Intent.createChooser(send, "பகிர்"));
                })
                .show();
    }
}
