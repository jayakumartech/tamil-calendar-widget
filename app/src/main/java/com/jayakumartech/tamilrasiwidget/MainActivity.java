package com.jayakumartech.tamilrasiwidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {

    private ScrollView mainScroll;
    private View panelToday;
    private View panelMonth;
    private View panelViratham;
    private View panelRasi;
    private View panelTools;

    private Button tabToday;
    private Button tabMonth;
    private Button tabViratham;
    private Button tabRasi;
    private Button tabTools;

    private View previewRoot;
    private TextClock previewClock;
    private TextClock previewPeriod;
    private TextView previewDateLine;
    private TextView previewCalMonth;
    private TextView previewCalDay;
    private TextView previewNokkuBadge;
    private TextView previewBatteryBadge;
    private TextView previewNallaNeram;
    private TextView previewKettaNeram;
    private TextView previewMuhurthamStatus;
    private TextView previewRasiIcon;
    private TextView previewRasiName;
    private TextView previewLuckyChip;
    private TextView previewRasiTrend;
    private TextView previewRasiText;

    private TextView tvPanchangTamilDate;
    private TextView tvPanchangNokku;
    private TextView tvPanchangSun;
    private TextView tvPanchangNalla;
    private TextView tvPanchangGowri;
    private TextView tvPanchangKetta;
    private TextView tvPanchangYama;
    private TextView tvPanchangMuhurtham;
    private TextView tvNextFestival;
    private TextView tvLunarCountdown;
    private TextView tvUpcomingMuhurthams;
    private TextView tvMuh2027Summary;
    private LinearLayout llMuh2027Months;
    private TextView tvKuralLine;
    private TextView tvKuralMeaning;
    private TextView tvProverb;
    private TextView tvLuckyInfo;
    private LinearLayout llAllRasis;
    private EditText etUserNote;
    private CheckBox chkAutoNight;
    private CheckBox chkUse24h;

    private Button btnThemeRoyal;
    private Button btnThemeSunset;
    private Button btnThemeOcean;
    private Button btnThemeGlass;
    private Button btnThemeGold;
    private Button btnLangTa;
    private Button btnLangEn;

    private String selectedRasiKey;
    private String selectedTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        selectedRasiKey = WidgetPrefs.getDefaultRasi(this);
        selectedTheme = WidgetPrefs.getTheme(this);

        mainScroll = findViewById(R.id.main_scroll);
        panelToday = findViewById(R.id.panel_today);
        panelMonth = findViewById(R.id.panel_month);
        panelViratham = findViewById(R.id.panel_viratham);
        panelRasi = findViewById(R.id.panel_rasi);
        panelTools = findViewById(R.id.panel_tools);

        tabToday = findViewById(R.id.tab_today);
        tabMonth = findViewById(R.id.tab_month);
        tabViratham = findViewById(R.id.tab_viratham);
        tabRasi = findViewById(R.id.tab_rasi);
        tabTools = findViewById(R.id.tab_tools);

        // <include android:id="@+id/preview_widget"/> overrides included root id
        View preview = findViewById(R.id.preview_widget);
        previewRoot = preview;
        previewClock = preview.findViewById(R.id.widget_clock);
        previewPeriod = preview.findViewById(R.id.widget_period);
        previewDateLine = preview.findViewById(R.id.widget_date_line);
        previewCalMonth = preview.findViewById(R.id.widget_cal_month);
        previewCalDay = preview.findViewById(R.id.widget_cal_day);
        previewNokkuBadge = preview.findViewById(R.id.widget_nokku_badge);
        previewBatteryBadge = preview.findViewById(R.id.widget_battery_badge);
        previewNallaNeram = preview.findViewById(R.id.widget_nalla_neram);
        previewKettaNeram = preview.findViewById(R.id.widget_ketta_neram);
        previewMuhurthamStatus = preview.findViewById(R.id.widget_muhurtham_status);
        previewRasiIcon = preview.findViewById(R.id.widget_rasi_icon);
        previewRasiName = preview.findViewById(R.id.widget_rasi_name);
        previewLuckyChip = preview.findViewById(R.id.widget_lucky_chip);
        previewRasiTrend = preview.findViewById(R.id.widget_rasi_trend);
        previewRasiText = preview.findViewById(R.id.widget_rasi_text);

        tvPanchangTamilDate = findViewById(R.id.tv_panchang_tamil_date);
        tvPanchangNokku = findViewById(R.id.tv_panchang_nokku);
        tvPanchangSun = findViewById(R.id.tv_panchang_sun);
        tvPanchangNalla = findViewById(R.id.tv_panchang_nalla);
        tvPanchangGowri = findViewById(R.id.tv_panchang_gowri);
        tvPanchangKetta = findViewById(R.id.tv_panchang_ketta);
        tvPanchangYama = findViewById(R.id.tv_panchang_yama);
        tvPanchangMuhurtham = findViewById(R.id.tv_panchang_muhurtham);
        tvNextFestival = findViewById(R.id.tv_next_festival);
        tvLunarCountdown = findViewById(R.id.tv_lunar_countdown);
        tvUpcomingMuhurthams = findViewById(R.id.tv_upcoming_muhurthams);
        tvMuh2027Summary = findViewById(R.id.tv_muh_2027_summary);
        llMuh2027Months = findViewById(R.id.ll_muh_2027_months);
        tvKuralLine = findViewById(R.id.tv_kural_line);
        tvKuralMeaning = findViewById(R.id.tv_kural_meaning);
        tvProverb = findViewById(R.id.tv_proverb);
        tvLuckyInfo = findViewById(R.id.tv_lucky_info);
        llAllRasis = findViewById(R.id.ll_all_rasis);
        etUserNote = findViewById(R.id.et_user_note);
        chkAutoNight = findViewById(R.id.chk_auto_night);
        chkUse24h = findViewById(R.id.chk_use_24h);

        btnThemeRoyal = findViewById(R.id.btn_theme_royal);
        btnThemeSunset = findViewById(R.id.btn_theme_sunset);
        btnThemeOcean = findViewById(R.id.btn_theme_ocean);
        btnThemeGlass = findViewById(R.id.btn_theme_glass);
        btnThemeGold = findViewById(R.id.btn_theme_gold);
        btnLangTa = findViewById(R.id.btn_lang_ta);
        btnLangEn = findViewById(R.id.btn_lang_en);

        setupTabs();
        setupRasiSpinner();
        setupThemeButtons();
        setupNoteBox();
        setupAddWidgetButton();
        setupMuhurtham2027Card();
        renderAllRasis();
        renderPreview();
    }

    private void setupTabs() {
        tabToday.setOnClickListener(v -> showTab(0));
        tabMonth.setOnClickListener(v -> showTab(1));
        tabViratham.setOnClickListener(v -> showTab(2));
        tabRasi.setOnClickListener(v -> showTab(3));
        tabTools.setOnClickListener(v -> showTab(4));
        showTab(0);
    }

    private void showTab(int index) {
        panelToday.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        panelMonth.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        panelViratham.setVisibility(index == 2 ? View.VISIBLE : View.GONE);
        panelRasi.setVisibility(index == 3 ? View.VISIBLE : View.GONE);
        panelTools.setVisibility(index == 4 ? View.VISIBLE : View.GONE);

        int active = Color.parseColor("#FDE68A");
        int inactive = Color.parseColor("#94A3B8");
        tabToday.setTextColor(index == 0 ? active : inactive);
        tabMonth.setTextColor(index == 1 ? active : inactive);
        tabViratham.setTextColor(index == 2 ? active : inactive);
        tabRasi.setTextColor(index == 3 ? active : inactive);
        tabTools.setTextColor(index == 4 ? active : inactive);

        if (mainScroll != null) {
            mainScroll.scrollTo(0, 0);
        }
    }

    private void setupRasiSpinner() {
        Spinner spinner = findViewById(R.id.spinner_rasi);
        spinner.setPrompt("உங்கள் ராசியைத் தேர்வு செய்க");

        String[] labels = new String[RasiData.ALL_RASIS.length];
        int initialIndex = 0;
        for (int i = 0; i < RasiData.ALL_RASIS.length; i++) {
            RasiData.Rasi r = RasiData.ALL_RASIS[i];
            labels[i] = r.icon + "  " + r.name;
            if (r.key.equals(selectedRasiKey)) {
                initialIndex = i;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, labels
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(15f);
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.WHITE);
                tv.setBackgroundColor(Color.parseColor("#1E1B4B"));
                tv.setPadding(32, 30, 32, 30);
                tv.setTextSize(16f);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(initialIndex, false);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedRasiKey = RasiData.ALL_RASIS[position].key;
                WidgetPrefs.setDefaultRasi(MainActivity.this, selectedRasiKey);
                renderPreview();
                TamilRasiWidgetProvider.updateAllWidgets(MainActivity.this);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupThemeButtons() {
        btnThemeRoyal.setOnClickListener(v -> applyTheme(WidgetPrefs.THEME_ROYAL));
        btnThemeSunset.setOnClickListener(v -> applyTheme(WidgetPrefs.THEME_SUNSET));
        btnThemeOcean.setOnClickListener(v -> applyTheme(WidgetPrefs.THEME_OCEAN));
        btnThemeGlass.setOnClickListener(v -> applyTheme(WidgetPrefs.THEME_GLASS));
        btnThemeGold.setOnClickListener(v -> applyTheme(WidgetPrefs.THEME_GOLD));

        chkAutoNight.setChecked(WidgetPrefs.isAutoNightMode(this));
        chkAutoNight.setOnCheckedChangeListener((btn, checked) -> {
            WidgetPrefs.setAutoNightMode(this, checked);
            renderPreview();
            TamilRasiWidgetProvider.updateAllWidgets(this);
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });

        chkUse24h.setChecked(WidgetPrefs.isUse24Hour(this));
        chkUse24h.setOnCheckedChangeListener((btn, checked) -> {
            WidgetPrefs.setUse24Hour(this, checked);
            renderPreview();
            TamilRasiWidgetProvider.updateAllWidgets(this);
        });

        btnLangTa.setOnClickListener(v -> {
            WidgetPrefs.setLanguage(this, WidgetPrefs.LANG_TA);
            renderPreview();
            TamilRasiWidgetProvider.updateAllWidgets(this);
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });
        btnLangEn.setOnClickListener(v -> {
            WidgetPrefs.setLanguage(this, WidgetPrefs.LANG_EN);
            renderPreview();
            TamilRasiWidgetProvider.updateAllWidgets(this);
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });
    }

    private void setupNoteBox() {
        etUserNote.setText(WidgetPrefs.getUserNote(this));
        findViewById(R.id.btn_save_note).setOnClickListener(v -> {
            String note = etUserNote.getText().toString();
            WidgetPrefs.setUserNote(this, note);
            Toast.makeText(this, "குறிப்பு சேவ் ஆயிடுச்சு!", Toast.LENGTH_SHORT).show();
        });
    }

    private void applyTheme(String theme) {
        selectedTheme = theme;
        WidgetPrefs.setTheme(this, theme);
        renderPreview();
        TamilRasiWidgetProvider.updateAllWidgets(this);
        MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
    }

    private void setupAddWidgetButton() {
        findViewById(R.id.btn_add_widget).setOnClickListener(v -> {
            WidgetPrefs.setDefaultRasi(this, selectedRasiKey);
            WidgetPrefs.setTheme(this, selectedTheme);
            TamilRasiWidgetProvider.updateAllWidgets(this);

            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            ComponentName provider = new ComponentName(this, TamilRasiWidgetProvider.class);

            if (manager.isRequestPinAppWidgetSupported()) {
                manager.requestPinAppWidget(provider, null, null);
            } else {
                Toast.makeText(
                        this,
                        "சேவ் ஆயிடுச்சு! ஹோம் ஸ்கிரீனை நீண்ட நேரம் அழுத்தி Widgets-ல சேருங்க.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void setupMuhurtham2027Card() {
        int totalYear = Muhurtham2027Data.getTotalYearCount();
        int totalValar = Muhurtham2027Data.getTotalValarCount();
        int totalThei = Muhurtham2027Data.getTotalTheiCount();
        tvMuh2027Summary.setText(
                "2027 மொத்தம்: " + totalYear + " நாட்கள்  •  🌕 வளர்பிறை: " + totalValar
                        + "  •  🌑 தேய்பிறை: " + totalThei
        );

        findViewById(R.id.btn_add_muh_widget).setOnClickListener(v -> {
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            ComponentName provider = new ComponentName(this, MuhurthamCalendarWidgetProvider.class);
            if (manager.isRequestPinAppWidgetSupported()) {
                manager.requestPinAppWidget(provider, null, null);
            } else {
                Toast.makeText(
                        this,
                        "ஹோம் ஸ்கிரீனை நீண்ட நேரம் அழுத்தி '2027 சுபமுகூர்த்த கேலண்டர்' widget-ஐ சேருங்க!",
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        llMuh2027Months.removeAllViews();
        for (Muhurtham2027Data.MonthInfo m : Muhurtham2027Data.MONTHS_2027) {
            TextView row = new TextView(this);
            row.setText(
                    m.taName + " 2027 — மொத்தம்: " + m.getTotal()
                            + " (வளர்: " + m.getValarCount() + ", தேய்: " + m.getTheiCount() + ")\n"
                            + "🌕 வளர்பிறை: " + m.formatDays(m.valarpiraiDays)
                            + "   •   🌑 தேய்பிறை: " + m.formatDays(m.theipiraiDays)
            );
            row.setTextColor(Color.parseColor("#E2E8F0"));
            row.setTextSize(11.5f);
            row.setLineSpacing(4f, 1.0f);
            row.setPadding(16, 10, 16, 10);
            row.setBackgroundColor(Color.parseColor("#252252"));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 0, 7);
            row.setLayoutParams(lp);

            final int targetMonth = m.monthIndex;
            row.setOnClickListener(v -> {
                WidgetPrefs.setMuhurthamMonth(this, targetMonth);
                MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
                Toast.makeText(this, m.taName + " 2027 விட்ஜெட்ல செட் ஆயிடுச்சு!", Toast.LENGTH_SHORT).show();
            });
            llMuh2027Months.addView(row);
        }
    }

    private void renderAllRasis() {
        llAllRasis.removeAllViews();
        Calendar cal = Calendar.getInstance();

        for (RasiData.Rasi r : RasiData.ALL_RASIS) {
            int idx = RasiData.getDailyIndex(cal, r.messages.length);
            int trendIdx = RasiData.getDailyIndex(cal, r.trends.length);
            int luckyNum = RasiData.getDailyLuckyNumber(r, cal);

            TextView row = new TextView(this);
            row.setText(r.icon + " " + r.name + " (" + r.trends[trendIdx] + " • எண் " + luckyNum + ")\n" + r.messages[idx]);
            row.setTextColor(Color.parseColor("#E2E8F0"));
            row.setTextSize(12f);
            row.setLineSpacing(4f, 1.0f);
            row.setPadding(16, 12, 16, 12);
            row.setBackgroundColor(Color.parseColor("#252252"));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 0, 8);
            row.setLayoutParams(lp);
            llAllRasis.addView(row);
        }
    }

    private void renderPreview() {
        Calendar cal = Calendar.getInstance();
        boolean en = WidgetPrefs.isEnglish(this);
        boolean use24h = WidgetPrefs.isUse24Hour(this);

        String dayName = en ? RasiData.getEnglishDayShort(cal) : RasiData.getTamilDayShort(cal);
        String monthName = en ? RasiData.getEnglishMonthShort(cal) : RasiData.getTamilMonthShort(cal);
        int dayNum = cal.get(Calendar.DAY_OF_MONTH);

        PanchangamData.DayInfo dayInfo = PanchangamData.getDayInfo(cal);
        String shortNokku = dayInfo.nokkuNaal.replace(" நாள்", "");
        int batt = TamilRasiWidgetProvider.getBatteryPercent(this);
        String effectiveTheme = WidgetPrefs.getEffectiveTheme(this);

        if (previewRoot != null) {
            previewRoot.setBackgroundResource(WidgetPrefs.getThemeBackgroundRes(effectiveTheme));
        }
        previewClock.setFormat12Hour(use24h ? "HH:mm" : "h:mm");
        previewClock.setFormat24Hour(use24h ? "HH:mm" : "h:mm");
        previewPeriod.setFormat12Hour(use24h ? "" : "a");
        previewPeriod.setFormat24Hour(use24h ? "" : "a");

        previewDateLine.setText(dayName + " • " + dayNum + " " + monthName + " • " + dayInfo.tamilMonthDate);
        previewCalMonth.setText(monthName);
        previewCalDay.setText(String.format(Locale.US, "%02d", dayNum));
        previewNokkuBadge.setText(shortNokku);
        previewBatteryBadge.setText(batt >= 0 ? ("🔋 " + batt + "%") : "🔋 --");

        if (en) {
            previewNallaNeram.setText("Good: " + dayInfo.nallaNeram);
            previewKettaNeram.setText("Rahu: " + dayInfo.kettaNeram);
            String muh = dayInfo.isMuhurthamToday
                    ? ("Muhurtham Today ✓ • Next in " + dayInfo.daysToNextMuhurtham + "d")
                    : ("No Muhurtham • Next in " + dayInfo.daysToNextMuhurtham + "d");
            previewMuhurthamStatus.setText(muh);
        } else {
            previewNallaNeram.setText("நல்ல: " + dayInfo.nallaNeram);
            previewKettaNeram.setText("கெட்ட: " + dayInfo.kettaNeram);
            previewMuhurthamStatus.setText(dayInfo.muhurthamShortText);
        }

        tvPanchangTamilDate.setText("தமிழ் தேதி: " + dayInfo.tamilMonthDate + " • " + dayInfo.paksham);
        tvPanchangNokku.setText("நோக்கு நாள்: " + dayInfo.nokkuNaal);
        tvPanchangSun.setText("🌅 உதயம்: " + dayInfo.sunrise + "  •  🌇 அஸ்தமனம்: " + dayInfo.sunset);
        tvPanchangNalla.setText("நல்ல நேரம்: " + dayInfo.nallaNeram);
        tvPanchangGowri.setText("கௌரி நல்ல நேரம்: காலை " + dayInfo.gowriMorning + " • மாலை " + dayInfo.gowriEvening);
        tvPanchangKetta.setText("ராகு காலம் (கெட்ட): " + dayInfo.kettaNeram);
        tvPanchangYama.setText("எமகண்டம்: " + dayInfo.yamagandam + "  •  குளிகை: " + dayInfo.guligai);
        tvPanchangMuhurtham.setText(dayInfo.muhurthamDetailText);
        tvNextFestival.setText(dayInfo.nextFestivalText);
        tvLunarCountdown.setText(dayInfo.lunarText);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dayInfo.upcomingMuhurthams.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append("• ").append(dayInfo.upcomingMuhurthams.get(i));
        }
        tvUpcomingMuhurthams.setText(sb.toString());

        tvKuralLine.setText("“" + dayInfo.kuralLine + "”");
        tvKuralMeaning.setText("பொருள்: " + dayInfo.kuralMeaning);
        tvProverb.setText("💡 பழமொழி: " + dayInfo.proverb);

        RasiData.Rasi rasi = RasiData.getByKey(selectedRasiKey);
        int idx = RasiData.getDailyIndex(cal, rasi.messages.length);
        int trendIdx = RasiData.getDailyIndex(cal, rasi.trends.length);
        int luckyNum = RasiData.getDailyLuckyNumber(rasi, cal);

        previewRasiIcon.setText(rasi.icon);
        String rasiLabel = en ? RasiData.getEnglishRasiName(rasi.key) : rasi.name;
        previewRasiName.setText(rasiLabel + " ★");
        previewLuckyChip.setText((en ? "No. " : "எண் ") + luckyNum);
        previewRasiTrend.setText(rasi.trends[trendIdx]);
        previewRasiText.setText(rasi.messages[idx]);

        tvLuckyInfo.setText("அதிர்ஷ்ட நிறம்: " + rasi.luckyColor + " • அதிர்ஷ்ட எண்: " + luckyNum);

        btnThemeRoyal.setAlpha(WidgetPrefs.THEME_ROYAL.equals(selectedTheme) ? 1.0f : 0.55f);
        btnThemeSunset.setAlpha(WidgetPrefs.THEME_SUNSET.equals(selectedTheme) ? 1.0f : 0.55f);
        btnThemeOcean.setAlpha(WidgetPrefs.THEME_OCEAN.equals(selectedTheme) ? 1.0f : 0.55f);
        btnThemeGlass.setAlpha(WidgetPrefs.THEME_GLASS.equals(selectedTheme) ? 1.0f : 0.55f);
        btnThemeGold.setAlpha(WidgetPrefs.THEME_GOLD.equals(selectedTheme) ? 1.0f : 0.55f);
        btnLangTa.setAlpha(en ? 0.5f : 1.0f);
        btnLangEn.setAlpha(en ? 1.0f : 0.5f);
    }
}
