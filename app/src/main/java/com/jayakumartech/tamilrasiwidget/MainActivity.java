package com.jayakumartech.tamilrasiwidget;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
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

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int MIN_YEAR = 2024;
    private static final int MAX_YEAR = 2030;

    private View rootLayout;
    private TextView btnDarkMode;
    private ScrollView mainScroll;
    private View panelToday, panelMonth, panelViratham, panelRasi, panelTools, panelWidgets;
    private Button tabToday, tabMonth, tabViratham, tabRasi, tabTools, tabWidgets;
    private android.widget.FrameLayout previewClockContainer;
    private final Button[] clockStyleButtons = new Button[6];

    // Daily tear-sheet hero
    private TextView tvHeroMonth, tvHeroDay, tvHeroYear, tvHeroWeekday, tvHeroCountdown;

    // Live 1st widget preview views
    private View previewRoot;
    private TextClock previewClock, previewPeriod;
    private TextView previewDateLine, previewCalMonth, previewCalDay;
    private TextView previewNokkuBadge, previewBatteryBadge, previewWeatherBadge;
    private TextView previewNallaNeram, previewKettaNeram, previewMuhurthamStatus;
    private TextView previewRasiIcon, previewRasiName, previewLuckyChip, previewRasiTrend, previewRasiText;

    // Today Panchangam views
    private TextView tvPanchangTamilDate, tvPanchangNokku, tvPanchangSun;
    private TextView tvPanchangNalla, tvPanchangGowri, tvPanchangKetta, tvPanchangYama;
    private TextView tvPanchangMuhurtham, tvLunarCountdown;
    private TextView tvKuralLine, tvKuralMeaning, tvProverb, tvLuckyInfo;
    private CheckBox chkAutoNight, chkUse24h;

    // Main widget 8 theme buttons & language
    private Button[] mainThemeButtons;
    private Button btnLangTa, btnLangEn;

    // Month tab (multi-year 2024-2030) & 2nd widget independent controls + live preview
    private View muhPreviewRoot, muhPreviewRow1, muhPreviewRow2, muhPreviewPrev, muhPreviewNext;
    private TextView muhPreviewMonth, muhPreviewSummary, muhPreviewLegend;
    private View[] muhPreviewSlots;
    private TextView[] muhPreviewNums, muhPreviewDows;
    private TextView tvCalYear, tvCalTitle, tvCalTamilRange, tvSelectedDayTitle, tvSelectedDayDetails, tvMuh2027Summary;
    private Button btnCalMode, btnCalNumerals;
    private LinearLayout llCalendarGrid;
    private Button[] muhThemeButtons;
    private CheckBox chkMuhLegend;
    private Button btnMuhLangTa, btnMuhLangEn;
    private int calYear;
    private int calMonth;
    private int selectedDay;

    // Viratham tab views
    private TextView tvNextFestival, tvUpcomingMuhurthams;
    private LinearLayout llEventsList;
    private Button btnFilterAll, btnFilterFest, btnFilterVir, btnFilterHol;
    private EditText etEventSearch;
    private String eventFilter = "all";
    private String eventSearchQuery = "";

    private static final int REQ_EXPORT_CSV = 9101;
    private static final int REQ_EXPORT_BACKUP = 9102;
    private static final int REQ_IMPORT_BACKUP = 9103;

    // Rasi tab views
    private LinearLayout llAllRasis;
    private Button btnRasiDaily, btnRasiWeekly, btnRasiMonthly;
    private String rasiPeriod = "daily";

    // Reminders & Tools tab views
    private EditText etCountdownTitle;
    private Button btnCountdownDate;
    private TextView tvCountdownStatus;
    private Calendar pendingCountdownCal;
    private CheckBox chkDailyAlert;
    private Button btnAlertTime;
    private EditText etReminderTitle;
    private Button btnRemDate, btnRemTime;
    private LinearLayout llRemindersList;
    private Calendar pendingReminderCal;

    private Button btnPickDob, btnDate1, btnDate2;
    private TextView tvAgeResult, tvDiffResult, tvPalliPalan, tvKanavuPalan;
    private Calendar diffDate1, diffDate2;

    // v7.0 Porutham & Expense Tracker views
    private Spinner spinnerBrideStar, spinnerGroomStar;
    private TextView tvPoruthamResult, tvExpenseSummary;
    private EditText etExpenseAmount, etExpenseNote;
    private LinearLayout llExpenseList;

    private String selectedRasiKey;
    private String selectedTheme;
    private String selectedMuhTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        selectedRasiKey = WidgetPrefs.getDefaultRasi(this);
        selectedTheme = WidgetPrefs.getTheme(this);
        selectedMuhTheme = WidgetPrefs.getMuhTheme(this);

        Calendar now = Calendar.getInstance();
        calYear = Math.max(MIN_YEAR, Math.min(MAX_YEAR, now.get(Calendar.YEAR)));
        calMonth = now.get(Calendar.MONTH);
        selectedDay = now.get(Calendar.DAY_OF_MONTH);

        pendingReminderCal = Calendar.getInstance();
        pendingReminderCal.add(Calendar.HOUR_OF_DAY, 1);
        pendingReminderCal.set(Calendar.MINUTE, 0);
        pendingReminderCal.set(Calendar.SECOND, 0);

        pendingCountdownCal = Calendar.getInstance();
        pendingCountdownCal.add(Calendar.DAY_OF_MONTH, 10);
        pendingCountdownCal.set(Calendar.HOUR_OF_DAY, 0);
        pendingCountdownCal.set(Calendar.MINUTE, 0);
        pendingCountdownCal.set(Calendar.SECOND, 0);
        pendingCountdownCal.set(Calendar.MILLISECOND, 0);

        bindViews();
        setupDarkModeToggle();
        setupTabs();
        setupRasiSpinner();
        setupCitySpinner();
        setupMainWidgetSettings();
        setupAddWidgetButton();
        setupShareButton();
        setupMonthlyCalendar();
        setupSecondWidgetSettings();
        setupVirathamFilters();
        setupRasiFilters();
        setupCountdownSection();
        setupRemindersSection();
        setupPoruthamSection();
        setupExpenseSection();
        setupToolsTab();

        renderPreview();
        renderCalendarGrid();
        renderEventsList();
        renderAllRasis();
        renderRemindersList();

        setupClockWidgetCard();
        int openTab = getIntent().getIntExtra("open_tab", 0);
        showTab(Math.max(0, Math.min(5, openTab)));

        View versionBadge = findViewById(R.id.tv_version_badge);
        if (versionBadge != null) {
            versionBadge.setOnClickListener(v -> AppUpdater.checkForUpdate(this, true));
        }
        RemoteCalendarSync.applyCachedIfPresent(this);
        setupV73Features();
        WhatsNewHelper.showIfUpdated(this);
        RemoteCalendarSync.syncAsync(this, false, (updated, msg) -> {
            if (updated) {
                renderMuhPreview();
                renderPreview();
                renderCalendarGrid();
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });
        AppUpdater.checkForUpdate(this, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUpdater.checkForUpdate(this, false);
    }

    private void bindViews() {
        rootLayout = findViewById(R.id.root_layout);
        btnDarkMode = findViewById(R.id.btn_dark_mode);
        mainScroll = findViewById(R.id.main_scroll);
        panelToday = findViewById(R.id.panel_today);
        panelMonth = findViewById(R.id.panel_month);
        panelViratham = findViewById(R.id.panel_viratham);
        panelRasi = findViewById(R.id.panel_rasi);
        panelTools = findViewById(R.id.panel_tools);
        panelWidgets = findViewById(R.id.panel_widgets);

        tabToday = findViewById(R.id.tab_today);
        tabMonth = findViewById(R.id.tab_month);
        tabViratham = findViewById(R.id.tab_viratham);
        tabRasi = findViewById(R.id.tab_rasi);
        tabTools = findViewById(R.id.tab_tools);
        tabWidgets = findViewById(R.id.tab_widgets);
        previewClockContainer = findViewById(R.id.preview_clock_container);

        tvHeroMonth = findViewById(R.id.tv_hero_month);
        tvHeroDay = findViewById(R.id.tv_hero_day);
        tvHeroYear = findViewById(R.id.tv_hero_year);
        tvHeroWeekday = findViewById(R.id.tv_hero_weekday);
        tvHeroCountdown = findViewById(R.id.tv_hero_countdown);

        View preview = findViewById(R.id.preview_widget);
        previewRoot = preview;
        previewClock = preview.findViewById(R.id.widget_clock);
        previewPeriod = preview.findViewById(R.id.widget_period);
        previewDateLine = preview.findViewById(R.id.widget_date_line);
        previewCalMonth = preview.findViewById(R.id.widget_cal_month);
        previewCalDay = preview.findViewById(R.id.widget_cal_day);
        previewNokkuBadge = preview.findViewById(R.id.widget_nokku_badge);
        previewBatteryBadge = preview.findViewById(R.id.widget_battery_badge);
        previewWeatherBadge = preview.findViewById(R.id.widget_weather_badge);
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
        tvLunarCountdown = findViewById(R.id.tv_lunar_countdown);
        tvKuralLine = findViewById(R.id.tv_kural_line);
        tvKuralMeaning = findViewById(R.id.tv_kural_meaning);
        tvProverb = findViewById(R.id.tv_proverb);
        tvLuckyInfo = findViewById(R.id.tv_lucky_info);
        chkAutoNight = findViewById(R.id.chk_auto_night);
        chkUse24h = findViewById(R.id.chk_use_24h);

        mainThemeButtons = new Button[]{
            findViewById(R.id.btn_theme_royal), findViewById(R.id.btn_theme_sunset),
            findViewById(R.id.btn_theme_ocean), findViewById(R.id.btn_theme_emerald),
            findViewById(R.id.btn_theme_crimson), findViewById(R.id.btn_theme_midnight),
            findViewById(R.id.btn_theme_glass), findViewById(R.id.btn_theme_gold)
        };
        btnLangTa = findViewById(R.id.btn_lang_ta);
        btnLangEn = findViewById(R.id.btn_lang_en);

        View muhPreview = findViewById(R.id.preview_muh_widget);
        muhPreviewRoot = muhPreview;
        muhPreviewPrev = muhPreview.findViewById(R.id.muh_btn_prev);
        muhPreviewNext = muhPreview.findViewById(R.id.muh_btn_next);
        muhPreviewMonth = muhPreview.findViewById(R.id.muh_month_name);
        muhPreviewSummary = muhPreview.findViewById(R.id.muh_summary_line);
        muhPreviewLegend = muhPreview.findViewById(R.id.muh_legend_line);
        muhPreviewRow1 = muhPreview.findViewById(R.id.md_row_1);
        muhPreviewSlots = new View[]{
            muhPreview.findViewById(R.id.md_slot_0), muhPreview.findViewById(R.id.md_slot_1),
            muhPreview.findViewById(R.id.md_slot_2), muhPreview.findViewById(R.id.md_slot_3),
            muhPreview.findViewById(R.id.md_slot_4), muhPreview.findViewById(R.id.md_slot_5),
            muhPreview.findViewById(R.id.md_slot_6), muhPreview.findViewById(R.id.md_slot_7),
            muhPreview.findViewById(R.id.md_slot_8), muhPreview.findViewById(R.id.md_slot_9)
        };
        muhPreviewNums = new TextView[]{
            muhPreview.findViewById(R.id.md_num_0), muhPreview.findViewById(R.id.md_num_1),
            muhPreview.findViewById(R.id.md_num_2), muhPreview.findViewById(R.id.md_num_3),
            muhPreview.findViewById(R.id.md_num_4), muhPreview.findViewById(R.id.md_num_5),
            muhPreview.findViewById(R.id.md_num_6), muhPreview.findViewById(R.id.md_num_7),
            muhPreview.findViewById(R.id.md_num_8), muhPreview.findViewById(R.id.md_num_9)
        };
        muhPreviewDows = new TextView[]{
            muhPreview.findViewById(R.id.md_dow_0), muhPreview.findViewById(R.id.md_dow_1),
            muhPreview.findViewById(R.id.md_dow_2), muhPreview.findViewById(R.id.md_dow_3),
            muhPreview.findViewById(R.id.md_dow_4), muhPreview.findViewById(R.id.md_dow_5),
            muhPreview.findViewById(R.id.md_dow_6), muhPreview.findViewById(R.id.md_dow_7),
            muhPreview.findViewById(R.id.md_dow_8), muhPreview.findViewById(R.id.md_dow_9)
        };

        tvCalYear = findViewById(R.id.tv_cal_year);
        tvCalTitle = findViewById(R.id.tv_cal_title);
        tvSelectedDayTitle = findViewById(R.id.tv_selected_day_title);
        tvSelectedDayDetails = findViewById(R.id.tv_selected_day_details);
        tvMuh2027Summary = findViewById(R.id.tv_muh_2027_summary);
        llCalendarGrid = findViewById(R.id.ll_calendar_grid);

        muhThemeButtons = new Button[]{
            findViewById(R.id.btn_muh_royal), findViewById(R.id.btn_muh_sunset),
            findViewById(R.id.btn_muh_ocean), findViewById(R.id.btn_muh_emerald),
            findViewById(R.id.btn_muh_crimson), findViewById(R.id.btn_muh_midnight),
            findViewById(R.id.btn_muh_glass), findViewById(R.id.btn_muh_gold)
        };
        chkMuhLegend = findViewById(R.id.chk_muh_legend);
        btnMuhLangTa = findViewById(R.id.btn_muh_lang_ta);
        btnMuhLangEn = findViewById(R.id.btn_muh_lang_en);

        tvNextFestival = findViewById(R.id.tv_next_festival);
        tvUpcomingMuhurthams = findViewById(R.id.tv_upcoming_muhurthams);
        llEventsList = findViewById(R.id.ll_events_list);
        btnFilterAll = findViewById(R.id.btn_filter_all);
        btnFilterFest = findViewById(R.id.btn_filter_fest);
        btnFilterVir = findViewById(R.id.btn_filter_vir);

        llAllRasis = findViewById(R.id.ll_all_rasis);
        btnRasiDaily = findViewById(R.id.btn_rasi_daily);
        btnRasiWeekly = findViewById(R.id.btn_rasi_weekly);
        btnRasiMonthly = findViewById(R.id.btn_rasi_monthly);

        etCountdownTitle = findViewById(R.id.et_countdown_title);
        btnCountdownDate = findViewById(R.id.btn_countdown_date);
        tvCountdownStatus = findViewById(R.id.tv_countdown_status);
        chkDailyAlert = findViewById(R.id.chk_daily_alert);
        btnAlertTime = findViewById(R.id.btn_alert_time);
        etReminderTitle = findViewById(R.id.et_reminder_title);
        btnRemDate = findViewById(R.id.btn_rem_date);
        btnRemTime = findViewById(R.id.btn_rem_time);
        llRemindersList = findViewById(R.id.ll_reminders_list);

        btnPickDob = findViewById(R.id.btn_pick_dob);
        btnDate1 = findViewById(R.id.btn_date1);
        btnDate2 = findViewById(R.id.btn_date2);
        tvAgeResult = findViewById(R.id.tv_age_result);
        tvDiffResult = findViewById(R.id.tv_diff_result);
        tvPalliPalan = findViewById(R.id.tv_palli_palan);
        tvKanavuPalan = findViewById(R.id.tv_kanavu_palan);

        spinnerBrideStar = findViewById(R.id.spinner_bride_star);
        spinnerGroomStar = findViewById(R.id.spinner_groom_star);
        tvPoruthamResult = findViewById(R.id.tv_porutham_result);
        tvExpenseSummary = findViewById(R.id.tv_expense_summary);
        etExpenseAmount = findViewById(R.id.et_expense_amount);
        etExpenseNote = findViewById(R.id.et_expense_note);
        llExpenseList = findViewById(R.id.ll_expense_list);
    }

    private void setupDarkModeToggle() {
        applyAppDarkMode(WidgetPrefs.isAppDarkMode(this));
        btnDarkMode.setOnClickListener(v -> {
            boolean next = !WidgetPrefs.isAppDarkMode(this);
            WidgetPrefs.setAppDarkMode(this, next);
            applyAppDarkMode(next);
            Toast.makeText(this, next ? "🌙 Dark Mode ஆன்" : "☀️ Light Mode ஆன்", Toast.LENGTH_SHORT).show();
        });
    }

    private void applyAppDarkMode(boolean dark) {
        btnDarkMode.setText(dark ? "☀️" : "🌙");
        rootLayout.setBackgroundColor(dark ? Color.parseColor("#181316") : Color.parseColor("#FAF5ED"));
        mainScroll.setAlpha(dark ? 0.94f : 1.0f);
    }

    private void setupTabs() {
        tabToday.setOnClickListener(v -> showTab(0));
        tabMonth.setOnClickListener(v -> showTab(1));
        tabViratham.setOnClickListener(v -> showTab(2));
        tabRasi.setOnClickListener(v -> showTab(3));
        tabTools.setOnClickListener(v -> showTab(4));
        if (tabWidgets != null) tabWidgets.setOnClickListener(v -> showTab(5));
    }

    private void showTab(int index) {
        panelToday.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        panelMonth.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        panelViratham.setVisibility(index == 2 ? View.VISIBLE : View.GONE);
        panelRasi.setVisibility(index == 3 ? View.VISIBLE : View.GONE);
        panelTools.setVisibility(index == 4 ? View.VISIBLE : View.GONE);
        if (panelWidgets != null) panelWidgets.setVisibility(index == 5 ? View.VISIBLE : View.GONE);

        Button[] tabs = {tabToday, tabMonth, tabViratham, tabRasi, tabTools, tabWidgets};
        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i] == null) continue;
            boolean active = (i == index);
            tabs[i].setBackgroundResource(active ? R.drawable.bg_nav_active : android.R.color.transparent);
            tabs[i].setTextColor(active ? Color.WHITE : Color.parseColor("#6B7280"));
        }
        if (mainScroll != null) mainScroll.scrollTo(0, 0);
    }

    private void setupClockWidgetCard() {
        int[] btnIds = {
            R.id.btn_clock_style_0, R.id.btn_clock_style_1, R.id.btn_clock_style_2,
            R.id.btn_clock_style_3, R.id.btn_clock_style_4, R.id.btn_clock_style_5
        };
        for (int i = 0; i < btnIds.length; i++) {
            final int styleIdx = i;
            clockStyleButtons[i] = findViewById(btnIds[i]);
            if (clockStyleButtons[i] != null) {
                clockStyleButtons[i].setOnClickListener(v -> {
                    WidgetPrefs.setClockStyle(this, styleIdx);
                    renderClockPreview();
                    TamilClockWidgetProvider.updateAllWidgets(this);
                });
            }
        }
        View btnAddClock = findViewById(R.id.btn_add_clock_widget);
        if (btnAddClock != null) {
            btnAddClock.setOnClickListener(v -> {
                AppWidgetManager mgr = AppWidgetManager.getInstance(this);
                ComponentName provider = new ComponentName(this, TamilClockWidgetProvider.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && mgr.isRequestPinAppWidgetSupported()) {
                    mgr.requestPinAppWidget(provider, null, null);
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle("🕰️ தமிழ் கடிகாரம் சேர்க்க")
                            .setMessage("உங்கள் ஹோம் ஸ்கிரீனை அழுத்திப் பிடித்து → Widgets → \"தமிழ் கடிகாரம் (Analog + Digital)\" என்பதைத் தேர்ந்தெடுக்கவும்.")
                            .setPositiveButton("சரி", null)
                            .show();
                }
            });
        }
        renderClockPreview();
    }

    private void renderClockPreview() {
        int style = WidgetPrefs.getClockStyle(this);
        for (int i = 0; i < clockStyleButtons.length; i++) {
            if (clockStyleButtons[i] != null) {
                clockStyleButtons[i].setAlpha(i == style ? 1.0f : 0.48f);
            }
        }
        if (previewClockContainer == null) return;
        previewClockContainer.removeAllViews();
        View v = getLayoutInflater().inflate(TamilClockWidgetProvider.getClockLayoutRes(style), previewClockContainer, false);
        previewClockContainer.addView(v);

        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        boolean en = WidgetPrefs.isEnglish(this);
        boolean use24h = WidgetPrefs.isUse24Hour(this);

        TextView tvGreg = v.findViewById(R.id.tcw_greg_date);
        TextView tvTa = v.findViewById(R.id.tcw_tamil_date);
        TextView tvDow = v.findViewById(R.id.tcw_weekday);
        TextView tvMuh = v.findViewById(R.id.tcw_muhurtham);
        TextView tvBrand = v.findViewById(R.id.tcw_brand_label);
        TextClock tc = v.findViewById(R.id.tcw_digital_clock);

        if (tvGreg != null) tvGreg.setText(String.format(Locale.US, "%02d-%02d-%04d", day, month + 1, year));
        TamilDateEngine.TamilDate td = TamilDateEngine.fromCalendar(cal);
        if (tvTa != null) {
            tvTa.setText(td.verified ? ((en ? td.monthEn : td.monthTa) + " - " + td.day) : "தமிழ் நாட்காட்டி");
        }
        if (tvDow != null) tvDow.setText(en ? RasiData.getEnglishDayShort(cal) : RasiData.getTamilDayFull(cal));
        if (tvBrand != null) tvBrand.setText(en ? "Tamil Calendar" : "தமிழ் நாட்காட்டி");
        if (tc != null) {
            String fmt = (style == 3 || style == 4)
                    ? (use24h ? "ss" : "ss a")
                    : (use24h ? "HH:mm:ss" : "hh:mm:ss a");
            tc.setFormat12Hour(fmt);
            tc.setFormat24Hour(fmt);
        }
        TextClock tcBigHm = v.findViewById(R.id.tcw_big_hm);
        if (tcBigHm != null) {
            String hm = use24h ? "HH:mm" : "hh:mm";
            tcBigHm.setFormat12Hour(hm);
            tcBigHm.setFormat24Hour(hm);
        }
        TextClock tcFlipHr = v.findViewById(R.id.tcw_flip_hour);
        if (tcFlipHr != null) {
            String hf = use24h ? "HH" : "hh";
            tcFlipHr.setFormat12Hour(hf);
            tcFlipHr.setFormat24Hour(hf);
        }
        if (tvMuh != null) {
            PanchangamData.DayInfo info = PanchangamData.getDayInfo(cal);
            String todayPirai = FestivalData.getMuhurthamType(year, month, day);
            if (todayPirai != null) {
                boolean isValar = "valarpirai".equals(todayPirai);
                tvMuh.setText(isValar ? "⭕ வளர்பிறை முகூர்த்தம் ✓" : "▫ தேய்பிறை முகூர்த்தம் ✓");
                tvMuh.setTextColor(isValar ? Color.parseColor("#047857") : Color.parseColor("#334155"));
            } else if (info.hasMuhurthamData) {
                String pTag = "valarpirai".equals(info.nextMuhurthamPirai) ? "வளர்பிறை"
                        : ("theipirai".equals(info.nextMuhurthamPirai) ? "தேய்பிறை" : "");
                tvMuh.setText("அடுத்து: " + info.nextMuhurthamDateTa + (pTag.isEmpty() ? "" : " (" + pTag + ")"));
                tvMuh.setTextColor(Color.parseColor("#92400E"));
            } else {
                tvMuh.setText("இன்று முகூர்த்தம் இல்லை");
                tvMuh.setTextColor(Color.parseColor("#64748B"));
            }
        }
    }

    private void setupShareButton() {
        findViewById(R.id.btn_share_today).setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            PanchangamData.DayInfo info = PanchangamData.getDayInfo(cal);
            RasiData.Rasi rasi = RasiData.getByKey(selectedRasiKey);
            int idx = RasiData.getDailyIndex(cal, rasi.messages.length);

            String shareText = "📅 தமிழ் காலண்டர்\n"
                    + cal.get(Calendar.DAY_OF_MONTH) + " " + RasiData.getTamilMonthShort(cal) + " " + cal.get(Calendar.YEAR)
                    + " (" + RasiData.getTamilDayShort(cal) + ") • " + info.tamilMonthDate + " (" + info.paksham + ")\n\n"
                    + "🟢 நல்ல நேரம்: " + info.nallaNeram + "\n"
                    + "🔴 ராகு காலம்: " + info.kettaNeram + "\n"
                    + "✨ கௌரி நல்ல நேரம்: காலை " + info.gowriMorning + " | மாலை " + info.gowriEvening + "\n"
                    + "🟡 " + info.muhurthamDetailText + "\n\n"
                    + rasi.icon + " " + rasi.name + " பலன்: " + rasi.messages[idx] + "\n\n"
                    + "📜 குறள்: “" + info.kuralLine + "”";

            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(send, "பஞ்சாங்கத்தைப் பகிரவும்"));
        });

        findViewById(R.id.btn_share_image).setOnClickListener(v ->
                CardShareHelper.shareTodayCard(this, selectedRasiKey)
        );
    }

    private void setupMainWidgetSettings() {
        for (int i = 0; i < WidgetPrefs.ALL_THEME_KEYS.length; i++) {
            final String key = WidgetPrefs.ALL_THEME_KEYS[i];
            final String label = mainThemeButtons[i].getText().toString();
            mainThemeButtons[i].setOnClickListener(v -> {
                selectedTheme = key;
                WidgetPrefs.setTheme(this, key);
                chkAutoNight.setChecked(false);
                renderPreview();
                TamilRasiWidgetProvider.updateAllWidgets(this);
                CountdownWidgetProvider.updateAllWidgets(this);
                Toast.makeText(this, "Main Widget: " + label + " அப்டேட் ஆயிடுச்சு!", Toast.LENGTH_SHORT).show();
            });
        }

        chkAutoNight.setChecked(WidgetPrefs.isAutoNightMode(this));
        chkAutoNight.setOnCheckedChangeListener((btn, checked) -> {
            WidgetPrefs.setAutoNightMode(this, checked);
            renderPreview();
            TamilRasiWidgetProvider.updateAllWidgets(this);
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
        });
        btnLangEn.setOnClickListener(v -> {
            WidgetPrefs.setLanguage(this, WidgetPrefs.LANG_EN);
            renderPreview();
            TamilRasiWidgetProvider.updateAllWidgets(this);
        });
    }

    private void setupSecondWidgetSettings() {
        tvMuh2027Summary.setText("2027 மொத்தம்: " + Muhurtham2027Data.getTotalYearCount()
                + "  •  ⭕ வளர்: " + Muhurtham2027Data.getTotalValarCount()
                + "  •  ▫ தேய்: " + Muhurtham2027Data.getTotalTheiCount()
                + "\n🏠 வாஸ்து: " + Calendar2027RefData.getVastuList(this).size()
                + "  •  ✨ மைத்ரம்: " + Calendar2027RefData.getMythraList(this).size()
                + "  •  🙏 சிரார்த்தம்: " + Calendar2027RefData.getSrardhamList(this).size());

        android.view.View bVastu = findViewById(R.id.btn_browse_vastu);
        if (bVastu != null) bVastu.setOnClickListener(v -> AnnualBrowserHelper.showVastuDialog(this));
        android.view.View bMythra = findViewById(R.id.btn_browse_mythra);
        if (bMythra != null) bMythra.setOnClickListener(v -> AnnualBrowserHelper.showMythraDialog(this));
        android.view.View bSrardham = findViewById(R.id.btn_browse_srardham);
        if (bSrardham != null) bSrardham.setOnClickListener(v -> AnnualBrowserHelper.showSrardhamDialog(this));
        android.view.View bLong = findViewById(R.id.btn_browse_longwknd);
        if (bLong != null) bLong.setOnClickListener(v -> AnnualBrowserHelper.showLongWeekendsDialog(this));
        android.view.View bSearch = findViewById(R.id.btn_global_search);
        if (bSearch != null) bSearch.setOnClickListener(v -> AnnualBrowserHelper.showGlobalSearchDialog(this));
        android.view.View bVir = findViewById(R.id.btn_browse_viratham);
        if (bVir != null) bVir.setOnClickListener(v -> VirathamAndIcsHelper.showVirathamMenu(this));
        android.view.View bPanch = findViewById(R.id.btn_live_panchangam);
        if (bPanch != null) bPanch.setOnClickListener(v -> VirathamAndIcsHelper.showLivePanchangamDialog(this, calYear, calMonth, selectedDay));
        android.view.View bIcs = findViewById(R.id.btn_export_ics);
        if (bIcs != null) bIcs.setOnClickListener(v -> VirathamAndIcsHelper.export2027Ics(this));

        muhPreviewPrev.setOnClickListener(v -> {
            int cur = WidgetPrefs.getMuhurthamMonth(this);
            WidgetPrefs.setMuhurthamMonth(this, (cur + 11) % 12);
            renderMuhPreview();
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });
        muhPreviewNext.setOnClickListener(v -> {
            int cur = WidgetPrefs.getMuhurthamMonth(this);
            WidgetPrefs.setMuhurthamMonth(this, (cur + 1) % 12);
            renderMuhPreview();
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });

        for (int i = 0; i < WidgetPrefs.ALL_THEME_KEYS.length; i++) {
            final String key = WidgetPrefs.ALL_THEME_KEYS[i];
            final String label = muhThemeButtons[i].getText().toString();
            muhThemeButtons[i].setOnClickListener(v -> {
                selectedMuhTheme = key;
                WidgetPrefs.setMuhTheme(this, key);
                updateMuhThemeAlpha();
                renderMuhPreview();
                MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
                Toast.makeText(this, "2nd Widget: " + label + " அப்டேட் ஆயிடுச்சு!", Toast.LENGTH_SHORT).show();
            });
        }

        chkMuhLegend.setChecked(WidgetPrefs.isMuhShowLegend(this));
        chkMuhLegend.setOnCheckedChangeListener((btn, checked) -> {
            WidgetPrefs.setMuhShowLegend(this, checked);
            renderMuhPreview();
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });

        btnMuhLangTa.setOnClickListener(v -> {
            WidgetPrefs.setMuhLanguage(this, WidgetPrefs.LANG_TA);
            updateMuhLangAlpha();
            renderMuhPreview();
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });
        btnMuhLangEn.setOnClickListener(v -> {
            WidgetPrefs.setMuhLanguage(this, WidgetPrefs.LANG_EN);
            updateMuhLangAlpha();
            renderMuhPreview();
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
        });

        findViewById(R.id.btn_add_muh_widget).setOnClickListener(v -> {
            MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            ComponentName provider = new ComponentName(this, MuhurthamCalendarWidgetProvider.class);
            if (manager.isRequestPinAppWidgetSupported()) {
                manager.requestPinAppWidget(provider, null, null);
            } else {
                Toast.makeText(this, "Widgets-ல '2027 சுபமுகூர்த்த கேலண்டர்' சேருங்க!", Toast.LENGTH_LONG).show();
            }
        });

        updateMuhThemeAlpha();
        updateMuhLangAlpha();
        renderMuhPreview();
    }

    private void renderMuhPreview() {
        int monthIndex = WidgetPrefs.getMuhurthamMonth(this);
        Muhurtham2027Data.MonthInfo m = Muhurtham2027Data.getMonth(monthIndex);
        boolean en = WidgetPrefs.isMuhEnglish(this);
        boolean showLegend = WidgetPrefs.isMuhShowLegend(this);

        if (muhPreviewRoot != null) {
            muhPreviewRoot.setBackgroundResource(WidgetPrefs.getThemeBackgroundRes(selectedMuhTheme));
        }
        String tamilSpan = TamilDateEngine.getTamilMonthRangeLabel(2027, monthIndex, en);
        if (en) {
            muhPreviewMonth.setText(m.enName + " 2027 • " + tamilSpan);
            muhPreviewSummary.setText("Muhurtham: " + m.getTotal() + "  •  Valar: " + m.getValarCount() + "  •  Thei: " + m.getTheiCount());
            muhPreviewLegend.setText("⭕ Valarpirai (Circled)    ▫ Theipirai (Plain)");
        } else {
            muhPreviewMonth.setText(m.taName + " 2027 • " + tamilSpan);
            muhPreviewSummary.setText("முகூர்த்தம்: " + m.getTotal() + "  •  வளர்: " + m.getValarCount() + "  •  தேய்: " + m.getTheiCount());
            muhPreviewLegend.setText("⭕ வளர்பிறை (ரவுண்ட்)    ▫ தேய்பிறை (சாதாரணம்)");
        }
        muhPreviewLegend.setVisibility(showLegend ? View.VISIBLE : View.GONE);

        List<MuhurthamCalendarWidgetProvider.DayEntry> entries =
                MuhurthamCalendarWidgetProvider.getSortedEntries(monthIndex);
        muhPreviewRow1.setVisibility(entries.size() > 5 ? View.VISIBLE : View.GONE);

        for (int i = 0; i < muhPreviewSlots.length; i++) {
            if (i < entries.size()) {
                MuhurthamCalendarWidgetProvider.DayEntry e = entries.get(i);
                muhPreviewSlots[i].setVisibility(View.VISIBLE);
                muhPreviewNums[i].setText(String.valueOf(e.day));
                String dow = en ? e.enDow : e.taDowShort;
                String tDate = en ? e.enDateShort : e.taDateShort;
                muhPreviewDows[i].setText(tDate.isEmpty() ? dow : (tDate + " • " + dow));
                if (e.isValarpirai) {
                    muhPreviewNums[i].setBackgroundResource(R.drawable.bg_muh_circle_valar);
                    muhPreviewNums[i].setTextColor(Color.parseColor("#FEF08A"));
                    muhPreviewDows[i].setTextColor(Color.parseColor("#FEF08A"));
                } else {
                    muhPreviewNums[i].setBackgroundResource(R.drawable.bg_muh_plain_thei);
                    muhPreviewNums[i].setTextColor(Color.parseColor("#F1F5F9"));
                    muhPreviewDows[i].setTextColor(Color.parseColor("#CBD5E1"));
                }
            } else {
                muhPreviewSlots[i].setVisibility(View.GONE);
            }
        }
    }

    private void updateMuhThemeAlpha() {
        for (int i = 0; i < WidgetPrefs.ALL_THEME_KEYS.length; i++) {
            muhThemeButtons[i].setAlpha(WidgetPrefs.ALL_THEME_KEYS[i].equals(selectedMuhTheme) ? 1.0f : 0.45f);
        }
    }

    private void updateMuhLangAlpha() {
        boolean en = WidgetPrefs.isMuhEnglish(this);
        btnMuhLangTa.setAlpha(en ? 0.5f : 1.0f);
        btnMuhLangEn.setAlpha(en ? 1.0f : 0.5f);
    }

    private void setupMonthlyCalendar() {
        findViewById(R.id.btn_year_prev).setOnClickListener(v -> {
            if (calYear > MIN_YEAR) {
                calYear--;
                renderCalendarGrid();
                renderEventsList();
            }
        });
        findViewById(R.id.btn_year_next).setOnClickListener(v -> {
            if (calYear < MAX_YEAR) {
                calYear++;
                renderCalendarGrid();
                renderEventsList();
            }
        });
        findViewById(R.id.btn_cal_prev).setOnClickListener(v -> {
            if (calMonth == 0) {
                if (calYear > MIN_YEAR) {
                    calYear--;
                    calMonth = 11;
                }
            } else {
                calMonth--;
            }
            selectedDay = 1;
            renderCalendarGrid();
        });
        findViewById(R.id.btn_cal_next).setOnClickListener(v -> {
            if (calMonth == 11) {
                if (calYear < MAX_YEAR) {
                    calYear++;
                    calMonth = 0;
                }
            } else {
                calMonth++;
            }
            selectedDay = 1;
            renderCalendarGrid();
        });
        findViewById(R.id.btn_cal_today).setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            calYear = Math.max(MIN_YEAR, Math.min(MAX_YEAR, now.get(Calendar.YEAR)));
            calMonth = now.get(Calendar.MONTH);
            selectedDay = now.get(Calendar.DAY_OF_MONTH);
            renderCalendarGrid();
        });
        findViewById(R.id.btn_cal_goto).setOnClickListener(v -> {
            new DatePickerDialog(this, (view, y, m, d) -> {
                calYear = Math.max(MIN_YEAR, Math.min(MAX_YEAR, y));
                calMonth = m;
                selectedDay = d;
                renderCalendarGrid();
                renderEventsList();
            }, calYear, calMonth, selectedDay).show();
        });
        findViewById(R.id.btn_cal_ta_month).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("தமிழ் மாதம் தேர்வு (2027)")
                    .setItems(TamilDateEngine.MONTH_NAMES_TA, (dlg, which) -> {
                        int[] ymd = TamilDateEngine.getStartDateForTamilMonth2027(which);
                        calYear = ymd[0];
                        calMonth = ymd[1];
                        selectedDay = ymd[2];
                        renderCalendarGrid();
                        renderEventsList();
                    }).show();
        });
        if (btnCalMode != null) {
            btnCalMode.setOnClickListener(v -> {
                String cur = WidgetPrefs.getCalDisplayMode(this);
                String next = WidgetPrefs.CAL_MODE_DUAL.equals(cur) ? WidgetPrefs.CAL_MODE_TA
                        : (WidgetPrefs.CAL_MODE_TA.equals(cur) ? WidgetPrefs.CAL_MODE_EN : WidgetPrefs.CAL_MODE_DUAL);
                WidgetPrefs.setCalDisplayMode(this, next);
                renderCalendarGrid();
            });
        }
        if (btnCalNumerals != null) {
            btnCalNumerals.setOnClickListener(v -> {
                boolean next = !WidgetPrefs.isCalTamilNumerals(this);
                WidgetPrefs.setCalTamilNumerals(this, next);
                renderCalendarGrid();
            });
        }
        findViewById(R.id.btn_quick_remind_date).setOnClickListener(v -> {
            pendingReminderCal.set(calYear, calMonth, selectedDay, 9, 0, 0);
            updateReminderButtons();
            showTab(4);
            Toast.makeText(this, "தேதி செட் ஆயிடுச்சு! தலைப்பு எழுதி Save பண்ணுங்க.", Toast.LENGTH_SHORT).show();
        });
        View btnQuickNote = findViewById(R.id.btn_quick_note_date);
        if (btnQuickNote != null) {
            btnQuickNote.setOnClickListener(v -> showAddNoteDialog());
        }
    }

    private void showAddNoteDialog() {
        final EditText input = new EditText(this);
        input.setHint("குறிப்பு / பிறந்தநாள் / வேலை...");
        input.setPadding(36, 28, 36, 28);
        new AlertDialog.Builder(this)
                .setTitle("✎ " + selectedDay + "/" + (calMonth + 1) + "/" + calYear + " குறிப்பு")
                .setView(input)
                .setPositiveButton("சேமி", (d, w) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        NotesHelper.addNote(this, calYear, calMonth, selectedDay, text);
                        renderCalendarGrid();
                        renderNotesManager();
                        Toast.makeText(this, "குறிப்பு சேமிக்கப்பட்டது!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("ரத்து", null)
                .show();
    }

    private void renderCalendarGrid() {
        Muhurtham2027Data.MonthInfo mInfo = Muhurtham2027Data.getMonth(calMonth);
        boolean en = WidgetPrefs.isEnglish(this);
        String mode = WidgetPrefs.getCalDisplayMode(this);
        boolean taNum = WidgetPrefs.isCalTamilNumerals(this);

        tvCalYear.setText(String.valueOf(calYear));
        tvCalTitle.setText(mInfo.taName + " " + calYear + " / " + mInfo.enName);
        if (tvCalTamilRange != null) {
            tvCalTamilRange.setText(TamilDateEngine.getTamilMonthRangeLabel(calYear, calMonth, en));
        }
        if (btnCalMode != null) {
            btnCalMode.setText(WidgetPrefs.CAL_MODE_DUAL.equals(mode) ? "இருமொழி"
                    : (WidgetPrefs.CAL_MODE_TA.equals(mode) ? "தமிழ்" : "Eng"));
        }
        if (btnCalNumerals != null) {
            btnCalNumerals.setText(taNum ? "௧௨" : "12");
        }

        llCalendarGrid.removeAllViews();
        Calendar now = Calendar.getInstance();
        int todayY = now.get(Calendar.YEAR), todayM = now.get(Calendar.MONTH), todayD = now.get(Calendar.DAY_OF_MONTH);

        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(calYear, calMonth, 1);

        int firstDow = c.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun..6=Sat
        int maxDays = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        if (selectedDay > maxDays) selectedDay = maxDays;

        int dayCounter = 1;
        for (int row = 0; row < 6 && dayCounter <= maxDays; row++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, 5);
            rowLayout.setLayoutParams(rlp);

            for (int col = 0; col < 7; col++) {
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(48), 1f);
                clp.setMargins(2, 0, 2, 0);
                cell.setLayoutParams(clp);
                cell.setPadding(1, 2, 1, 2);

                if ((row == 0 && col < firstDow) || dayCounter > maxDays) {
                    cell.setVisibility(View.INVISIBLE);
                } else {
                    final int d = dayCounter;
                    boolean isValar = calYear == 2027 && containsDay(mInfo.valarpiraiDays, d);
                    boolean isThei = calYear == 2027 && containsDay(mInfo.theipiraiDays, d);
                    List<FestivalData.EventItem> dayEvents = FestivalData.getEventsForDate(calYear, calMonth, d);
                    boolean hasHol = FestivalData.hasHolidayOnDate(calYear, calMonth, d);
                    boolean hasFest = !dayEvents.isEmpty();
                    boolean hasNote = NotesHelper.hasNoteOnDate(this, calYear, calMonth, d);
                    boolean isTodayCell = (calYear == todayY && calMonth == todayM && d == todayD);
                    boolean isSelected = (d == selectedDay);

                    TamilDateEngine.TamilDate td = TamilDateEngine.fromYmd(calYear, calMonth, d);

                    String gLabel = taNum ? TamilDateEngine.toTamilNumerals(d) : String.valueOf(d);
                    String taSub = td.verified ? td.formatShort(en, taNum) : "";

                    TextView tvMain = new TextView(this);
                    tvMain.setGravity(Gravity.CENTER);
                    tvMain.setIncludeFontPadding(false);
                    tvMain.setTypeface(null, Typeface.BOLD);

                    TextView tvSub = new TextView(this);
                    tvSub.setGravity(Gravity.CENTER);
                    tvSub.setIncludeFontPadding(false);
                    tvSub.setSingleLine(true);

                    if (WidgetPrefs.CAL_MODE_TA.equals(mode) && td.verified) {
                        tvMain.setText(taNum ? TamilDateEngine.toTamilNumerals(td.day) : String.valueOf(td.day));
                        tvMain.setTextSize(12.5f);
                        tvSub.setText(td.monthShortTa);
                        tvSub.setTextSize(7.5f);
                    } else if (WidgetPrefs.CAL_MODE_EN.equals(mode)) {
                        tvMain.setText(gLabel);
                        tvMain.setTextSize(13f);
                        tvSub.setVisibility(View.GONE);
                    } else {
                        tvMain.setText(gLabel);
                        tvMain.setTextSize(12f);
                        tvSub.setText(taSub);
                        tvSub.setTextSize(7f);
                    }

                    // Distinct accessible markers (never colour alone)
                    StringBuilder marks = new StringBuilder();
                    if (hasHol || hasFest) marks.append("●");
                    if (isValar) marks.append("★");
                    else if (isThei) marks.append("◇");
                    if (hasNote) marks.append("✎");

                    TextView tvMarks = new TextView(this);
                    tvMarks.setGravity(Gravity.CENTER);
                    tvMarks.setIncludeFontPadding(false);
                    tvMarks.setTextSize(6.5f);
                    tvMarks.setText(marks.toString());

                    int mainColor;
                    int subColor;
                    if (isSelected) {
                        cell.setBackgroundResource(R.drawable.bg_cal_cell_selected);
                        mainColor = Color.WHITE;
                        subColor = Color.parseColor("#FDE68A");
                    } else if (isValar) {
                        cell.setBackgroundResource(R.drawable.bg_cal_cell_muhurtham);
                        mainColor = Color.parseColor("#92400E");
                        subColor = Color.parseColor("#B45309");
                    } else if (isThei) {
                        cell.setBackgroundResource(R.drawable.bg_cal_cell_thei);
                        mainColor = Color.parseColor("#1D4ED8");
                        subColor = Color.parseColor("#2563EB");
                    } else if (hasHol || hasFest) {
                        cell.setBackgroundResource(R.drawable.bg_cal_cell_festival);
                        mainColor = Color.parseColor("#9D174D");
                        subColor = Color.parseColor("#BE185D");
                    } else {
                        cell.setBackgroundResource(R.drawable.bg_cal_cell_normal);
                        mainColor = (col == 0) ? Color.parseColor("#B91C1C")
                                : (isTodayCell ? Color.parseColor("#9A1B32") : Color.parseColor("#1F2937"));
                        subColor = Color.parseColor("#6B7280");
                    }

                    tvMain.setTextColor(mainColor);
                    tvSub.setTextColor(subColor);
                    tvMarks.setTextColor(isSelected ? Color.parseColor("#FDE68A") : mainColor);

                    cell.addView(tvMain);
                    cell.addView(tvSub);
                    cell.addView(tvMarks);

                    // TalkBack accessibility description
                    StringBuilder desc = new StringBuilder();
                    desc.append(d).append(" ").append(mInfo.enName).append(" ").append(calYear);
                    if (td.verified) desc.append(", ").append(td.monthEn).append(" ").append(td.day);
                    if (isTodayCell) desc.append(", Today");
                    if (hasFest) desc.append(", ").append(dayEvents.get(0).title);
                    if (isValar) desc.append(", Valarpirai Muhurtham");
                    if (isThei) desc.append(", Theipirai Muhurtham");
                    if (hasNote) desc.append(", has personal note");
                    cell.setContentDescription(desc.toString());

                    cell.setOnClickListener(v -> {
                        selectedDay = d;
                        renderCalendarGrid();
                    });
                    dayCounter++;
                }
                rowLayout.addView(cell);
            }
            llCalendarGrid.addView(rowLayout);
        }

        renderSelectedDayDetails();
    }

    private void renderSelectedDayDetails() {
        Muhurtham2027Data.MonthInfo mInfo = Muhurtham2027Data.getMonth(calMonth);
        boolean en = WidgetPrefs.isEnglish(this);
        boolean taNum = WidgetPrefs.isCalTamilNumerals(this);

        Calendar sel = Calendar.getInstance();
        sel.clear();
        sel.set(calYear, calMonth, selectedDay);

        PanchangamData.DayInfo info = PanchangamData.getDayInfo(sel);
        List<FestivalData.EventItem> events = FestivalData.getEventsForDate(calYear, calMonth, selectedDay);
        List<NotesHelper.NoteItem> notes = NotesHelper.getForDate(this, calYear, calMonth, selectedDay);
        boolean isValar = calYear == 2027 && containsDay(mInfo.valarpiraiDays, selectedDay);
        boolean isThei = calYear == 2027 && containsDay(mInfo.theipiraiDays, selectedDay);

        tvSelectedDayTitle.setText(selectedDay + " " + mInfo.taName + " " + calYear
                + " • " + RasiData.getTamilDayShort(sel));

        StringBuilder sb = new StringBuilder();
        sb.append("🗓️ ").append(info.tamilDate.formatFull(en, taNum)).append("\n");
        sb.append("பட்சம்: ").append(info.paksham).append("\n");
        sb.append("நோக்கு: ").append(info.nokkuNaal).append("\n");
        sb.append("🟢 நல்ல நேரம்: ").append(info.nallaNeram).append("  •  🔴 ராகு: ").append(info.kettaNeram).append("\n");
        sb.append("எமகண்டம்: ").append(info.yamagandam).append("  •  குளிகை: ").append(info.guligai).append("\n");
        sb.append("கௌரி: காலை ").append(info.gowriMorning).append(" • மாலை ").append(info.gowriEvening).append("\n");
        sb.append("🌅 உதயம்: ").append(info.sunrise).append("  •  🌇 அஸ்தமனம்: ").append(info.sunset);
        if (isValar) sb.append("\n★ வளர்பிறை சுபமுகூர்த்த நாள் (reference)");
        if (isThei) sb.append("\n◇ தேய்பிறை சுபமுகூர்த்த நாள் (reference)");
        SunMoonCalc.City astroCity = VirathamAndIcsHelper.resolveCity(this);
        SunMoonCalc.AstroDay ad = SunMoonCalc.compute(calYear, calMonth, selectedDay, astroCity);
        sb.append("\n\n🕉️ ").append(ad.cityNameTa).append(" • திதி: ").append(ad.tithiTa)
                .append(" → ").append(ad.tithiEnd12).append(ad.tithiOvernight ? " (+1d)" : "")
                .append("\n⭐ நட்சத்திரம்: ").append(ad.nakshatraTa).append(" (பாதம் ").append(ad.pada).append(")")
                .append("  •  சந்திராஷ்டமம்: ").append(ad.chandrashtamamTa)
                .append("\n🌟 பிரம்ம: ").append(ad.brahma12).append("  •  சூலம்: ").append(ad.soolamTa).append(" (").append(ad.parikaramTa).append(")");
        Calendar2027RefData.DayRef dayRef = Calendar2027RefData.getDay(this, calYear, calMonth, selectedDay);
        String refExtras = Calendar2027RefData.formatDayExtras(dayRef);
        if (!refExtras.isEmpty()) {
            sb.append("\n").append(refExtras);
        }
        for (FestivalData.EventItem ev : events) {
            sb.append("\n").append(ev.icon).append(" ").append(ev.getDisplayTitle(en));
            if (!ev.note.isEmpty()) {
                sb.append("\n   ↳ ").append(ev.note);
            }
        }
        if (!notes.isEmpty()) {
            sb.append("\n\n✎ குறிப்புகள்:");
            for (NotesHelper.NoteItem n : notes) {
                sb.append("\n  • ").append(n.completed ? "✓ " : "").append(n.text);
            }
        }
        tvSelectedDayDetails.setText(sb.toString());
    }

    private void setupCountdownSection() {
        String existingTitle = WidgetPrefs.getCountdownTitle(this);
        long existingMs = WidgetPrefs.getCountdownMillis(this);
        if (!existingTitle.isEmpty() && existingMs > 0) {
            etCountdownTitle.setText(existingTitle);
            pendingCountdownCal.setTimeInMillis(existingMs);
        }
        updateCountdownDateButton();
        renderCountdown();

        btnCountdownDate.setOnClickListener(v -> new DatePickerDialog(this, (p, y, m, d) -> {
            pendingCountdownCal.set(y, m, d, 0, 0, 0);
            pendingCountdownCal.set(Calendar.MILLISECOND, 0);
            updateCountdownDateButton();
        }, pendingCountdownCal.get(Calendar.YEAR),
                pendingCountdownCal.get(Calendar.MONTH),
                pendingCountdownCal.get(Calendar.DAY_OF_MONTH)).show());

        findViewById(R.id.btn_countdown_save).setOnClickListener(v -> {
            String title = etCountdownTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "நிகழ்வின் பெயரை எழுதுங்க.", Toast.LENGTH_SHORT).show();
                return;
            }
            WidgetPrefs.setCountdown(this, title, pendingCountdownCal.getTimeInMillis());
            renderCountdown();
            CountdownWidgetProvider.updateAllWidgets(this);
            Toast.makeText(this, "🎂 Countdown சேவ் ஆயிடுச்சு!", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_countdown_clear).setOnClickListener(v -> {
            WidgetPrefs.clearCountdown(this);
            etCountdownTitle.setText("");
            renderCountdown();
            CountdownWidgetProvider.updateAllWidgets(this);
            Toast.makeText(this, "Countdown நீக்கப்பட்டது.", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_add_cd_widget).setOnClickListener(v -> {
            CountdownWidgetProvider.updateAllWidgets(this);
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            ComponentName provider = new ComponentName(this, CountdownWidgetProvider.class);
            if (manager.isRequestPinAppWidgetSupported()) {
                manager.requestPinAppWidget(provider, null, null);
            } else {
                Toast.makeText(this, "Widgets-ல 'சிறப்பு நாள் Countdown (2×1)' சேருங்க!", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateCountdownDateButton() {
        int d = pendingCountdownCal.get(Calendar.DAY_OF_MONTH);
        int m = pendingCountdownCal.get(Calendar.MONTH) + 1;
        int y = pendingCountdownCal.get(Calendar.YEAR);
        btnCountdownDate.setText(String.format(Locale.US, "📅 %02d/%02d/%04d", d, m, y));
    }

    private void renderCountdown() {
        String title = WidgetPrefs.getCountdownTitle(this);
        long ms = WidgetPrefs.getCountdownMillis(this);
        if (title.isEmpty() || ms <= 0) {
            tvCountdownStatus.setText("இன்னும் சிறப்பு நாள் சேர்க்கவில்லை.");
            tvHeroCountdown.setVisibility(View.GONE);
            return;
        }
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        long diffDays = Math.round((ms - today.getTimeInMillis()) / 86400000.0);
        String msg;
        if (diffDays == 0) {
            msg = "🎉 இன்று: " + title + "!";
        } else if (diffDays > 0) {
            msg = "🎂 " + title + " — இன்னும் " + diffDays + " நாளில்";
        } else {
            msg = "📌 " + title + " — " + Math.abs(diffDays) + " நாள் முடிந்தது";
        }
        tvCountdownStatus.setText(msg);
        tvHeroCountdown.setText(msg);
        tvHeroCountdown.setVisibility(View.VISIBLE);
    }

    private void setupRemindersSection() {
        updateAlertTimeButton();
        chkDailyAlert.setChecked(WidgetPrefs.isDailyAlertEnabled(this));
        chkDailyAlert.setOnCheckedChangeListener((btn, checked) -> {
            if (checked && Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 202);
            }
            WidgetPrefs.setDailyAlertEnabled(this, checked);
            if (checked) {
                DailyAlertReceiver.scheduleNext(this);
                Toast.makeText(this, "🌅 காலை Alert ஆன் ஆயிடுச்சு!", Toast.LENGTH_SHORT).show();
            } else {
                DailyAlertReceiver.cancel(this);
                Toast.makeText(this, "காலை Alert ஆஃப் செய்யப்பட்டது.", Toast.LENGTH_SHORT).show();
            }
        });
        btnAlertTime.setOnClickListener(v -> new TimePickerDialog(this, (p, h, min) -> {
            WidgetPrefs.setDailyAlertTime(this, h, min);
            updateAlertTimeButton();
            if (WidgetPrefs.isDailyAlertEnabled(this)) {
                DailyAlertReceiver.scheduleNext(this);
            }
        }, WidgetPrefs.getDailyAlertHour(this), WidgetPrefs.getDailyAlertMinute(this), false).show());
        findViewById(R.id.btn_alert_test).setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 203);
            }
            DailyAlertReceiver.showMorningNotification(this);
            Toast.makeText(this, "Test notification அனுப்பப்பட்டது!", Toast.LENGTH_SHORT).show();
        });

        updateReminderButtons();

        btnRemDate.setOnClickListener(v -> new DatePickerDialog(this, (p, y, m, d) -> {
            pendingReminderCal.set(Calendar.YEAR, y);
            pendingReminderCal.set(Calendar.MONTH, m);
            pendingReminderCal.set(Calendar.DAY_OF_MONTH, d);
            updateReminderButtons();
        }, pendingReminderCal.get(Calendar.YEAR),
                pendingReminderCal.get(Calendar.MONTH),
                pendingReminderCal.get(Calendar.DAY_OF_MONTH)).show());

        btnRemTime.setOnClickListener(v -> new TimePickerDialog(this, (p, h, min) -> {
            pendingReminderCal.set(Calendar.HOUR_OF_DAY, h);
            pendingReminderCal.set(Calendar.MINUTE, min);
            pendingReminderCal.set(Calendar.SECOND, 0);
            updateReminderButtons();
        }, pendingReminderCal.get(Calendar.HOUR_OF_DAY),
                pendingReminderCal.get(Calendar.MINUTE), false).show());

        findViewById(R.id.btn_add_reminder).setOnClickListener(v -> {
            String title = etReminderTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "ரிமைண்டர் தலைப்பை எழுதுங்க.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 201);
            }
            ReminderHelper.addReminder(this, title, pendingReminderCal);
            etReminderTitle.setText("");
            renderRemindersList();
            Toast.makeText(this, "🔔 ரிமைண்டர் சேவ் ஆயிடுச்சு!", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateAlertTimeButton() {
        int h = WidgetPrefs.getDailyAlertHour(this);
        int min = WidgetPrefs.getDailyAlertMinute(this);
        String ampm = h >= 12 ? "PM" : "AM";
        int h12 = h % 12 == 0 ? 12 : h % 12;
        btnAlertTime.setText(String.format(Locale.US, "⏰ %d:%02d %s", h12, min, ampm));
    }

    private void updateReminderButtons() {
        int d = pendingReminderCal.get(Calendar.DAY_OF_MONTH);
        int m = pendingReminderCal.get(Calendar.MONTH) + 1;
        int y = pendingReminderCal.get(Calendar.YEAR);
        int h = pendingReminderCal.get(Calendar.HOUR_OF_DAY);
        int min = pendingReminderCal.get(Calendar.MINUTE);
        String ampm = h >= 12 ? "PM" : "AM";
        int h12 = h % 12 == 0 ? 12 : h % 12;
        btnRemDate.setText(String.format(Locale.US, "📅 %02d/%02d/%04d", d, m, y));
        btnRemTime.setText(String.format(Locale.US, "⏰ %d:%02d %s", h12, min, ampm));
    }

    private void renderRemindersList() {
        llRemindersList.removeAllViews();
        List<ReminderHelper.Reminder> list = ReminderHelper.loadReminders(this);
        if (list.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("இன்னும் ரிமைண்டர்கள் சேர்க்கவில்லை.");
            empty.setTextColor(Color.parseColor("#6B7280"));
            empty.setTextSize(11.5f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(8, 12, 8, 4);
            llRemindersList.addView(empty);
            return;
        }
        for (ReminderHelper.Reminder r : list) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(R.drawable.bg_row_item);
            row.setPadding(20, 12, 12, 12);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, 7);
            row.setLayoutParams(rlp);

            TextView info = new TextView(this);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            info.setText("🔔 " + r.title + "\n" + r.getFormattedDateTime());
            info.setTextColor(Color.parseColor("#1F2937"));
            info.setTextSize(11.5f);
            info.setLineSpacing(3f, 1.0f);

            Button del = new Button(this);
            del.setText("✕");
            del.setTextColor(Color.parseColor("#B91C1C"));
            del.setTextSize(12f);
            del.setBackgroundColor(Color.TRANSPARENT);
            del.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
            final int id = r.id;
            del.setOnClickListener(v -> {
                ReminderHelper.deleteReminder(this, id);
                renderRemindersList();
                Toast.makeText(this, "ரிமைண்டர் நீக்கப்பட்டது.", Toast.LENGTH_SHORT).show();
            });

            row.addView(info);
            row.addView(del);
            llRemindersList.addView(row);
        }
    }

    private void setupVirathamFilters() {
        btnFilterAll.setOnClickListener(v -> { eventFilter = "all"; renderEventsList(); });
        btnFilterFest.setOnClickListener(v -> { eventFilter = "festival"; renderEventsList(); });
        btnFilterVir.setOnClickListener(v -> { eventFilter = "viratham"; renderEventsList(); });
        if (btnFilterHol != null) {
            btnFilterHol.setOnClickListener(v -> { eventFilter = FestivalData.CAT_HOLIDAY; renderEventsList(); });
        }
        if (etEventSearch != null) {
            etEventSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    eventSearchQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                    renderEventsList();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void renderEventsList() {
        boolean all = "all".equals(eventFilter);
        boolean fest = "festival".equals(eventFilter);
        boolean vir = "viratham".equals(eventFilter);
        boolean hol = FestivalData.CAT_HOLIDAY.equals(eventFilter);
        boolean en = WidgetPrefs.isEnglish(this);

        btnFilterAll.setBackgroundResource(all ? R.drawable.bg_nav_active : R.drawable.bg_row_item);
        btnFilterAll.setTextColor(all ? Color.WHITE : Color.parseColor("#1F2937"));
        btnFilterFest.setBackgroundResource(fest ? R.drawable.bg_nav_active : R.drawable.bg_row_item);
        btnFilterFest.setTextColor(fest ? Color.WHITE : Color.parseColor("#1F2937"));
        btnFilterVir.setBackgroundResource(vir ? R.drawable.bg_nav_active : R.drawable.bg_row_item);
        btnFilterVir.setTextColor(vir ? Color.WHITE : Color.parseColor("#1F2937"));
        if (btnFilterHol != null) {
            btnFilterHol.setBackgroundResource(hol ? R.drawable.bg_nav_active : R.drawable.bg_row_item);
            btnFilterHol.setTextColor(hol ? Color.WHITE : Color.parseColor("#1F2937"));
        }

        llEventsList.removeAllViews();
        int targetYear = (calYear == 2028) ? 2028 : 2027;
        List<FestivalData.EventItem> items = FestivalData.getEventsForYear(targetYear, eventFilter);

        int shown = 0;
        for (FestivalData.EventItem item : items) {
            String dispTitle = item.getDisplayTitle(en);
            if (!eventSearchQuery.isEmpty()) {
                String hay = (item.title + " " + item.titleEn + " " + item.note).toLowerCase(Locale.ROOT);
                if (!hay.contains(eventSearchQuery)) continue;
            }
            if (shown >= 80) break;

            String mName = en ? Muhurtham2027Data.getMonth(item.monthIndex).enName
                    : Muhurtham2027Data.getMonth(item.monthIndex).taName;
            TextView row = new TextView(this);
            StringBuilder text = new StringBuilder();
            text.append(item.icon).append("  ").append(item.day).append(" ")
                .append(mName).append(" ").append(item.year).append(" — ").append(dispTitle);
            if (FestivalData.CAT_HOLIDAY.equals(item.category)) {
                text.append(" [விடுமுறை]");
            }
            if (!item.note.isEmpty()) {
                text.append("\n     ").append(item.note);
            }
            row.setText(text.toString());
            row.setTextColor(FestivalData.CAT_HOLIDAY.equals(item.category) ? Color.parseColor("#9A1B32")
                    : ("festival".equals(item.category) ? Color.parseColor("#9D174D") : Color.parseColor("#1F2937")));
            row.setTextSize(12f);
            row.setPadding(24, 15, 24, 15);
            row.setBackgroundResource(R.drawable.bg_row_item);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 7);
            row.setLayoutParams(lp);
            llEventsList.addView(row);
            shown++;
        }

        if (shown == 0) {
            TextView empty = new TextView(this);
            empty.setText(en ? "No matching events for " + targetYear
                    : targetYear + " ஆண்டிற்குப் பொருந்தும் நிகழ்வுகள் இல்லை");
            empty.setTextColor(Color.parseColor("#6B7280"));
            empty.setTextSize(12f);
            empty.setPadding(16, 20, 16, 20);
            llEventsList.addView(empty);
        }
    }

    private void setupRasiFilters() {
        btnRasiDaily.setOnClickListener(v -> { rasiPeriod = "daily"; renderAllRasis(); });
        btnRasiWeekly.setOnClickListener(v -> { rasiPeriod = "weekly"; renderAllRasis(); });
        btnRasiMonthly.setOnClickListener(v -> { rasiPeriod = "monthly"; renderAllRasis(); });
    }

    private void renderAllRasis() {
        boolean d = "daily".equals(rasiPeriod);
        boolean w = "weekly".equals(rasiPeriod);
        boolean m = "monthly".equals(rasiPeriod);

        btnRasiDaily.setBackgroundResource(d ? R.drawable.bg_nav_active : R.drawable.bg_row_item);
        btnRasiDaily.setTextColor(d ? Color.WHITE : Color.parseColor("#1F2937"));
        btnRasiWeekly.setBackgroundResource(w ? R.drawable.bg_nav_active : R.drawable.bg_row_item);
        btnRasiWeekly.setTextColor(w ? Color.WHITE : Color.parseColor("#1F2937"));
        btnRasiMonthly.setBackgroundResource(m ? R.drawable.bg_nav_active : R.drawable.bg_row_item);
        btnRasiMonthly.setTextColor(m ? Color.WHITE : Color.parseColor("#1F2937"));

        llAllRasis.removeAllViews();
        Calendar cal = Calendar.getInstance();
        int shift = w ? 1 : (m ? 2 : 0);
        String tag = w ? "வார பலன்" : (m ? "மாத பலன்" : "இன்று");

        for (RasiData.Rasi r : RasiData.ALL_RASIS) {
            int idx = (RasiData.getDailyIndex(cal, r.messages.length) + shift) % r.messages.length;
            int trendIdx = (RasiData.getDailyIndex(cal, r.trends.length) + shift) % r.trends.length;
            int luckyNum = RasiData.getDailyLuckyNumber(r, cal);

            TextView row = new TextView(this);
            row.setText(r.icon + "  " + r.name + "  •  " + tag + " (" + r.trends[trendIdx] + " | எண் " + luckyNum + ")\n" + r.messages[idx]);
            row.setTextColor(Color.parseColor("#1F2937"));
            row.setTextSize(12f);
            row.setLineSpacing(4f, 1.0f);
            row.setPadding(24, 15, 24, 15);
            row.setBackgroundResource(R.drawable.bg_row_item);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 8);
            row.setLayoutParams(lp);
            llAllRasis.addView(row);
        }
    }

    private void setupPoruthamSection() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, PoruthamHelper.NAKSHATRAS
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#1F2937"));
                tv.setTextSize(13f);
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#1F2937"));
                tv.setBackgroundColor(Color.WHITE);
                tv.setPadding(28, 22, 28, 22);
                tv.setTextSize(14f);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBrideStar.setAdapter(adapter);
        spinnerGroomStar.setAdapter(adapter);
        spinnerBrideStar.setPrompt("பெண் நட்சத்திரம்");
        spinnerGroomStar.setPrompt("ஆண் நட்சத்திரம்");

        findViewById(R.id.btn_check_porutham).setOnClickListener(v -> {
            int b = spinnerBrideStar.getSelectedItemPosition();
            int g = spinnerGroomStar.getSelectedItemPosition();
            tvPoruthamResult.setText(PoruthamHelper.check(b, g));
        });
    }

    private void setupExpenseSection() {
        findViewById(R.id.btn_add_income).setOnClickListener(v -> addExpenseItem(true));
        findViewById(R.id.btn_add_expense).setOnClickListener(v -> addExpenseItem(false));
        View btnBudget = findViewById(R.id.btn_set_budget);
        if (btnBudget != null) {
            btnBudget.setOnClickListener(v -> {
                final EditText input = new EditText(this);
                input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                int cur = WidgetPrefs.getMonthlyBudget(this);
                if (cur > 0) input.setText(String.valueOf(cur));
                input.setHint("மாதாந்திர பட்ஜெட் ₹");
                input.setPadding(36, 28, 36, 28);
                new AlertDialog.Builder(this)
                        .setTitle("🎯 மாதாந்திர செலவு பட்ஜெட்")
                        .setView(input)
                        .setPositiveButton("சேமி", (d, w) -> {
                            try {
                                String s = input.getText().toString().trim();
                                int b = s.isEmpty() ? 0 : Integer.parseInt(s);
                                WidgetPrefs.setMonthlyBudget(this, b);
                                renderExpensesList();
                            } catch (Exception ignored) {}
                        })
                        .setNegativeButton("ரத்து", null)
                        .show();
            });
        }
        View btnCsv = findViewById(R.id.btn_export_csv);
        if (btnCsv != null) {
            btnCsv.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("📤 CSV Export")
                        .setMessage("வரவு/செலவு தரவு unencrypted CSV கோப்பாக உங்கள் சாதனத்தில் சேமிக்கப்படும். தொடரலாமா?")
                        .setPositiveButton("Save CSV", (d, w) -> {
                            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                            intent.addCategory(Intent.CATEGORY_OPENABLE);
                            intent.setType("text/csv");
                            intent.putExtra(Intent.EXTRA_TITLE, "tamil_calendar_expenses.csv");
                            startActivityForResult(intent, REQ_EXPORT_CSV);
                        })
                        .setNegativeButton("ரத்து", null)
                        .show();
            });
        }
        View btnExpBackup = findViewById(R.id.btn_backup_export);
        if (btnExpBackup != null) {
            btnExpBackup.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("⚠️ Unencrypted Local Backup")
                        .setMessage("இந்த backup கோப்பு (குறிப்புகள், வரவு/செலவு, ரிமைண்டர்) unencrypted JSON ஆக சேமிக்கப்படும். பாதுகாப்பான இடத்தில் வைக்கவும். தொடரலாமா?")
                        .setPositiveButton("Export", (d, w) -> {
                            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                            intent.addCategory(Intent.CATEGORY_OPENABLE);
                            intent.setType("application/json");
                            intent.putExtra(Intent.EXTRA_TITLE, "tamil_calendar_backup_v1.json");
                            startActivityForResult(intent, REQ_EXPORT_BACKUP);
                        })
                        .setNegativeButton("ரத்து", null)
                        .show();
            });
        }
        View btnImpBackup = findViewById(R.id.btn_backup_import);
        if (btnImpBackup != null) {
            btnImpBackup.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                startActivityForResult(intent, REQ_IMPORT_BACKUP);
            });
        }
        renderExpensesList();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT_CSV) {
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                os.write(BackupHelper.buildExpensesCsv(this).getBytes("UTF-8"));
                Toast.makeText(this, "CSV Export முடிந்தது!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "CSV Export தோல்வி: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == REQ_EXPORT_BACKUP) {
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                os.write(BackupHelper.buildBackupJson(this).getBytes("UTF-8"));
                Toast.makeText(this, "Backup சேமிக்கப்பட்டது!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Backup தோல்வி: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == REQ_IMPORT_BACKUP) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(uri), "UTF-8"))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                final String jsonStr = sb.toString();
                String summary = BackupHelper.getBackupSummary(jsonStr);
                new AlertDialog.Builder(this)
                        .setTitle("📥 Backup மீட்டமைக்கவா?")
                        .setMessage("கண்டறியப்பட்ட தரவு:\n" + summary + "\n\nதற்போது உள்ள தரவுகள் இந்த backup மூலம் புதுப்பிக்கப்படும். தொடரலாமா?")
                        .setPositiveButton("Restore", (d, w) -> {
                            try {
                                BackupHelper.restoreBackupJson(this, jsonStr);
                                renderExpensesList();
                                renderRemindersList();
                                renderCalendarGrid();
                                renderPreview();
                                TamilRasiWidgetProvider.updateAllWidgets(this);
                                MuhurthamCalendarWidgetProvider.updateAllWidgets(this);
                                CountdownWidgetProvider.updateAllWidgets(this);
                                Toast.makeText(this, "Backup வெற்றிகரமாக மீட்டமைக்கப்பட்டது!", Toast.LENGTH_LONG).show();
                            } catch (Exception ex) {
                                Toast.makeText(this, "Restore தோல்வி: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        })
                        .setNegativeButton("ரத்து", null)
                        .show();
            } catch (Exception e) {
                Toast.makeText(this, "தவறான backup கோப்பு: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void addExpenseItem(boolean isIncome) {
        String amtStr = etExpenseAmount.getText().toString().trim();
        if (amtStr.isEmpty()) {
            Toast.makeText(this, "தொகையை உள்ளிடவும்.", Toast.LENGTH_SHORT).show();
            return;
        }
        int amount;
        try {
            amount = Integer.parseInt(amtStr);
        } catch (Exception e) {
            Toast.makeText(this, "சரியான தொகையை உள்ளிடவும்.", Toast.LENGTH_SHORT).show();
            return;
        }
        String note = etExpenseNote.getText().toString().trim();
        if (note.isEmpty()) note = isIncome ? "வரவு" : "செலவு";
        ExpenseHelper.addEntry(this, isIncome, amount, note);
        etExpenseAmount.setText("");
        etExpenseNote.setText("");
        renderExpensesList();
    }

    private void renderExpensesList() {
        llExpenseList.removeAllViews();
        Calendar now = Calendar.getInstance();
        int curY = now.get(Calendar.YEAR);
        int curM = now.get(Calendar.MONTH);
        int incomeTotal = 0;
        int expenseTotal = 0;

        List<ExpenseHelper.Entry> all = ExpenseHelper.loadAll(this);
        int shown = 0;
        for (ExpenseHelper.Entry e : all) {
            if (e.year == curY && e.month == curM) {
                if (e.isIncome) incomeTotal += e.amount;
                else expenseTotal += e.amount;
            }
            if (shown < 10) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackgroundResource(R.drawable.bg_row_item);
                row.setPadding(18, 10, 10, 10);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.setMargins(0, 0, 0, 6);
                row.setLayoutParams(rlp);

                TextView tv = new TextView(this);
                tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                tv.setText((e.isIncome ? "+ ₹" : "- ₹") + e.amount + "  •  " + e.note);
                tv.setTextColor(Color.parseColor(e.isIncome ? "#047857" : "#B91C1C"));
                tv.setTextSize(12f);

                Button del = new Button(this);
                del.setText("✕");
                del.setTextColor(Color.parseColor("#6B7280"));
                del.setBackgroundColor(Color.TRANSPARENT);
                del.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
                final int id = e.id;
                del.setOnClickListener(v -> {
                    ExpenseHelper.deleteEntry(this, id);
                    renderExpensesList();
                });

                row.addView(tv);
                row.addView(del);
                llExpenseList.addView(row);
                shown++;
            }
        }
        int balance = incomeTotal - expenseTotal;
        int budget = WidgetPrefs.getMonthlyBudget(this);
        String summary = "வரவு: ₹" + incomeTotal + "  •  செலவு: ₹" + expenseTotal + "  •  இருப்பு: ₹" + balance;
        if (budget > 0) {
            int pct = Math.min(999, (expenseTotal * 100) / budget);
            summary += "\n🎯 பட்ஜெட்: ₹" + expenseTotal + " / ₹" + budget + " (" + pct + "%)";
        }
        tvExpenseSummary.setText(summary);
    }

    private void setupToolsTab() {
        btnPickDob.setOnClickListener(v -> {
            Calendar init = Calendar.getInstance();
            init.set(2000, Calendar.JANUARY, 1);
            new DatePickerDialog(this, (picker, y, m, d) -> calculateAge(y, m, d),
                    init.get(Calendar.YEAR), init.get(Calendar.MONTH), init.get(Calendar.DAY_OF_MONTH)).show();
        });

        diffDate1 = Calendar.getInstance();
        diffDate2 = Calendar.getInstance();
        diffDate2.add(Calendar.DAY_OF_MONTH, 30);

        btnDate1.setOnClickListener(v -> new DatePickerDialog(this, (p, y, m, d) -> {
            diffDate1.set(y, m, d, 0, 0, 0);
            btnDate1.setText(d + "/" + (m + 1) + "/" + y);
            updateDateDiff();
        }, diffDate1.get(Calendar.YEAR), diffDate1.get(Calendar.MONTH), diffDate1.get(Calendar.DAY_OF_MONTH)).show());

        btnDate2.setOnClickListener(v -> new DatePickerDialog(this, (p, y, m, d) -> {
            diffDate2.set(y, m, d, 0, 0, 0);
            btnDate2.setText(d + "/" + (m + 1) + "/" + y);
            updateDateDiff();
        }, diffDate2.get(Calendar.YEAR), diffDate2.get(Calendar.MONTH), diffDate2.get(Calendar.DAY_OF_MONTH)).show());

        StringBuilder palli = new StringBuilder();
        for (int i = 0; i < FestivalData.PALLI_PALAN.length; i++) {
            if (i > 0) palli.append("\n");
            palli.append("• ").append(FestivalData.PALLI_PALAN[i]);
        }
        tvPalliPalan.setText(palli.toString());

        StringBuilder kanavu = new StringBuilder();
        for (int i = 0; i < FestivalData.KANAVU_PALAN.length; i++) {
            if (i > 0) kanavu.append("\n");
            kanavu.append("• ").append(FestivalData.KANAVU_PALAN[i]);
        }
        tvKanavuPalan.setText(kanavu.toString());
    }

    private void calculateAge(int y, int m, int d) {
        Calendar today = Calendar.getInstance();
        int years = today.get(Calendar.YEAR) - y;
        int months = today.get(Calendar.MONTH) - m;
        int days = today.get(Calendar.DAY_OF_MONTH) - d;
        if (days < 0) {
            months--;
            Calendar prev = (Calendar) today.clone();
            prev.add(Calendar.MONTH, -1);
            days += prev.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (months < 0) {
            years--;
            months += 12;
        }
        Calendar nextBday = Calendar.getInstance();
        nextBday.set(today.get(Calendar.YEAR), m, d, 0, 0, 0);
        if (nextBday.before(today)) nextBday.add(Calendar.YEAR, 1);
        long daysToBday = Math.round((nextBday.getTimeInMillis() - today.getTimeInMillis()) / 86400000.0);

        btnPickDob.setText("பிறந்த தேதி: " + d + "/" + (m + 1) + "/" + y);
        tvAgeResult.setText("வயது: " + years + " வருடம், " + months + " மாதம், " + days + " நாள்\n🎂 அடுத்த பிறந்தநாள்: " + daysToBday + " நாளில்");
    }

    private void updateDateDiff() {
        long ms = Math.abs(diffDate2.getTimeInMillis() - diffDate1.getTimeInMillis());
        long days = Math.round(ms / 86400000.0);
        tvDiffResult.setText("வித்தியாசம்: " + days + " நாட்கள் (" + (days / 7) + " வாரம், " + (days % 7) + " நாள்)");
    }

    private void setupRasiSpinner() {
        Spinner spinner = findViewById(R.id.spinner_rasi);
        spinner.setPrompt("உங்கள் ராசியைத் தேர்வு செய்க");

        String[] labels = new String[RasiData.ALL_RASIS.length];
        int initialIndex = 0;
        for (int i = 0; i < RasiData.ALL_RASIS.length; i++) {
            RasiData.Rasi r = RasiData.ALL_RASIS[i];
            labels[i] = r.icon + "  " + r.name;
            if (r.key.equals(selectedRasiKey)) initialIndex = i;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, labels
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#1F2937"));
                tv.setTextSize(14f);
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#1F2937"));
                tv.setBackgroundColor(Color.WHITE);
                tv.setPadding(32, 28, 32, 28);
                tv.setTextSize(15f);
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

    private void setupCitySpinner() {
        Spinner citySpinner = findViewById(R.id.spinner_city);
        citySpinner.setPrompt("வானிலை ஊரைத் தேர்வு செய்க");

        String[] names = new String[WeatherHelper.CITIES.length];
        for (int i = 0; i < WeatherHelper.CITIES.length; i++) {
            names[i] = "📍 " + WeatherHelper.CITIES[i].taName + " (" + WeatherHelper.CITIES[i].enName + ")";
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, names
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#1F2937"));
                tv.setTextSize(12.5f);
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#1F2937"));
                tv.setBackgroundColor(Color.WHITE);
                tv.setPadding(28, 24, 28, 24);
                tv.setTextSize(14f);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        citySpinner.setAdapter(adapter);
        citySpinner.setSelection(WidgetPrefs.getWeatherCityIndex(this), false);

        citySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                WidgetPrefs.setWeatherCityIndex(MainActivity.this, position);
                WeatherHelper.refreshAsync(MainActivity.this, badge -> {
                    previewWeatherBadge.setText(badge);
                    Toast.makeText(MainActivity.this, "வானிலை: " + badge, Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.btn_refresh_weather).setOnClickListener(v ->
                WeatherHelper.refreshAsync(this, badge -> {
                    previewWeatherBadge.setText(badge);
                    Toast.makeText(this, "வானிலை அப்டேட்: " + badge, Toast.LENGTH_SHORT).show();
                })
        );

        // Silent refresh on app launch
        WeatherHelper.refreshAsync(this, badge -> previewWeatherBadge.setText(badge));
    }

    private void setupAddWidgetButton() {
        findViewById(R.id.btn_add_widget).setOnClickListener(v -> {
            WidgetPrefs.setDefaultRasi(this, selectedRasiKey);
            TamilRasiWidgetProvider.updateAllWidgets(this);
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            ComponentName provider = new ComponentName(this, TamilRasiWidgetProvider.class);
            if (manager.isRequestPinAppWidgetSupported()) {
                manager.requestPinAppWidget(provider, null, null);
            } else {
                Toast.makeText(this, "ஹோம் ஸ்கிரீனை நீண்ட நேரம் அழுத்தி Widgets-ல சேருங்க.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderPreview() {
        Calendar cal = Calendar.getInstance();
        boolean en = WidgetPrefs.isEnglish(this);
        boolean use24h = WidgetPrefs.isUse24Hour(this);

        String dayName = en ? RasiData.getEnglishDayShort(cal) : RasiData.getTamilDayShort(cal);
        String monthName = en ? RasiData.getEnglishMonthShort(cal) : RasiData.getTamilMonthShort(cal);
        int dayNum = cal.get(Calendar.DAY_OF_MONTH);
        int year = cal.get(Calendar.YEAR);

        PanchangamData.DayInfo dayInfo = PanchangamData.getDayInfo(cal);
        String shortNokku = dayInfo.nokkuNaal
                .replace(" (தோராயமாக)", "")
                .replace(" நாள்", "")
                .trim();
        String effectiveTheme = WidgetPrefs.getEffectiveTheme(this);

        // Daily tear-sheet hero
        tvHeroMonth.setText(RasiData.getTamilMonthShort(cal));
        tvHeroDay.setText(String.format(Locale.US, "%02d", dayNum));
        tvHeroYear.setText(String.valueOf(year));
        tvHeroWeekday.setText(RasiData.getTamilDayShort(cal) + "க்கிழமை");

        // 1st widget live preview
        if (previewRoot != null) previewRoot.setBackgroundResource(WidgetPrefs.getThemeBackgroundRes(effectiveTheme));
        previewClock.setFormat12Hour(use24h ? "HH:mm" : "h:mm");
        previewClock.setFormat24Hour(use24h ? "HH:mm" : "h:mm");
        previewPeriod.setFormat12Hour(use24h ? "" : "a");
        previewPeriod.setFormat24Hour(use24h ? "" : "a");

        previewDateLine.setText(dayName + " • " + dayNum + " " + monthName + " • " + dayInfo.tamilMonthDate);
        previewCalMonth.setText(monthName);
        previewCalDay.setText(String.format(Locale.US, "%02d", dayNum));
        previewNokkuBadge.setText(shortNokku);
        previewBatteryBadge.setText(TamilRasiWidgetProvider.getBatteryBadgeText(this));
        previewWeatherBadge.setText(WidgetPrefs.getWeatherCache(this));

        if (en) {
            previewNallaNeram.setText("Good: " + dayInfo.nallaNeram);
            previewKettaNeram.setText("Rahu: " + dayInfo.kettaNeram);
            String muh;
            if (!dayInfo.hasMuhurthamData) {
                muh = dayInfo.isMuhurthamToday ? "Muhurtham Today ✓" : "No verified Muhurtham data";
            } else if (dayInfo.isMuhurthamToday) {
                muh = "Muhurtham Today ✓ • Next: " + dayInfo.nextMuhurthamDateEn + " (" + dayInfo.daysToNextMuhurtham + "d)";
            } else {
                muh = "No Muhurtham • Next: " + dayInfo.nextMuhurthamDateEn + " (" + dayInfo.daysToNextMuhurtham + "d)";
            }
            previewMuhurthamStatus.setText(muh);
        } else {
            previewNallaNeram.setText("நல்ல: " + dayInfo.nallaNeram);
            previewKettaNeram.setText("கெட்ட: " + dayInfo.kettaNeram);
            previewMuhurthamStatus.setText(dayInfo.muhurthamShortText);
        }

        tvPanchangTamilDate.setText(dayInfo.tamilMonthDate + " • " + dayInfo.paksham);
        tvPanchangNokku.setText("நோக்கு நாள்: " + dayInfo.nokkuNaal);
        tvPanchangSun.setText("🌅 " + dayInfo.sunrise + "  •  🌇 " + dayInfo.sunset);
        tvPanchangNalla.setText("நல்ல நேரம்\n" + dayInfo.nallaNeram);
        tvPanchangKetta.setText("ராகு காலம்\n" + dayInfo.kettaNeram);
        tvPanchangGowri.setText("கௌரி நல்ல நேரம்: காலை " + dayInfo.gowriMorning + " • மாலை " + dayInfo.gowriEvening);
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
        previewRasiName.setText((en ? RasiData.getEnglishRasiName(rasi.key) : rasi.name) + " ★");
        previewLuckyChip.setText((en ? "No. " : "எண் ") + luckyNum);
        previewRasiTrend.setText(rasi.trends[trendIdx]);
        previewRasiText.setText(rasi.messages[idx]);

        tvLuckyInfo.setText("அதிர்ஷ்ட நிறம்: " + rasi.luckyColor + " • அதிர்ஷ்ட எண்: " + luckyNum);

        for (int i = 0; i < WidgetPrefs.ALL_THEME_KEYS.length; i++) {
            mainThemeButtons[i].setAlpha(WidgetPrefs.ALL_THEME_KEYS[i].equals(selectedTheme) ? 1.0f : 0.45f);
        }
        btnLangTa.setAlpha(en ? 0.5f : 1.0f);
        btnLangEn.setAlpha(en ? 1.0f : 0.5f);
    }

    private static boolean containsDay(int[] arr, int target) {
        if (arr == null) return false;
        for (int v : arr) {
            if (v == target) return true;
        }
        return false;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ==================== v7.3 Features ====================
    private String notesSearchQuery = "";

    private void setupV73Features() {
        View btnSettings = findViewById(R.id.btn_settings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> showSettingsDialog());
        }

        updateHoraStrip();
        View horaView = findViewById(R.id.tv_live_hora_status);
        if (horaView != null) {
            horaView.setOnClickListener(v -> {
                String sched = HoraHelper.buildDayHoraSchedule(Calendar.getInstance());
                new AlertDialog.Builder(this)
                        .setTitle("⏰ இன்றைய ஹோரை அட்டவணை")
                        .setMessage(sched)
                        .setPositiveButton("சரி", null)
                        .show();
            });
        }

        // Expanded Thirukkural & Bookmark / Share
        final Calendar today = Calendar.getInstance();
        final DailyContentHelper.Kural dailyKural = DailyContentHelper.getDailyKural(today);
        if (tvKuralLine != null) {
            tvKuralLine.setText("குறள் " + dailyKural.number + ": " + dailyKural.line);
        }
        if (tvKuralMeaning != null) {
            tvKuralMeaning.setText(dailyKural.meaning);
        }
        if (tvProverb != null) {
            tvProverb.setText("💡 " + DailyContentHelper.getDailyProverb(today));
        }

        final Button btnBm = findViewById(R.id.btn_kural_bookmark);
        if (btnBm != null) {
            updateKuralBmLabel(btnBm, dailyKural.number);
            btnBm.setOnClickListener(v -> {
                boolean added = DailyContentHelper.toggleBookmark(this, dailyKural.number);
                updateKuralBmLabel(btnBm, dailyKural.number);
                Toast.makeText(this, added ? "குறள் சேமிக்கப்பட்டது ★" : "Bookmark நீக்கப்பட்டது", Toast.LENGTH_SHORT).show();
            });
        }
        View btnSaved = findViewById(R.id.btn_kural_saved);
        if (btnSaved != null) {
            btnSaved.setOnClickListener(v -> showSavedKuralsDialog());
        }
        View btnKShare = findViewById(R.id.btn_kural_share);
        if (btnKShare != null) {
            btnKShare.setOnClickListener(v -> {
                String msg = "📜 திருக்குறள் (" + dailyKural.number + ")\n"
                        + dailyKural.line + "\n\nபொருள்: " + dailyKural.meaning
                        + "\n\n💡 " + DailyContentHelper.getDailyProverb(today);
                Intent si = new Intent(Intent.ACTION_SEND);
                si.setType("text/plain");
                si.putExtra(Intent.EXTRA_TEXT, msg);
                startActivity(Intent.createChooser(si, "திருக்குறள் பகிர்க"));
            });
        }

        // Full Notes & Tasks Manager
        EditText etNotesSearch = findViewById(R.id.et_notes_search);
        if (etNotesSearch != null) {
            etNotesSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    notesSearchQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                    renderNotesManager();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
        renderNotesManager();

        // Pin 4x3 Dual Month Calendar Widget
        View btnAddMonth = findViewById(R.id.btn_add_month_widget);
        if (btnAddMonth != null) {
            btnAddMonth.setOnClickListener(v -> pinMonthWidget());
        }
    }

    private void updateHoraStrip() {
        TextView tv = findViewById(R.id.tv_live_hora_status);
        if (tv == null) return;
        Calendar now = Calendar.getInstance();
        boolean en = WidgetPrefs.isEnglish(this);
        tv.setText(HoraHelper.getCurrentTimeStatus(now, en) + "  •  " + HoraHelper.getCurrentHoraLine(now, en));
    }

    private void updateKuralBmLabel(Button btn, int kuralNum) {
        boolean saved = DailyContentHelper.isBookmarked(this, kuralNum);
        btn.setText(saved ? "★ சேமிக்கப்பட்டது" : "☆ Bookmark");
    }

    private void showSavedKuralsDialog() {
        List<DailyContentHelper.Kural> saved = DailyContentHelper.getBookmarkedKurals(this);
        if (saved.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("📚 சேமித்த திருக்குறள்கள்")
                    .setMessage("இன்னும் எந்தக் குறளையும் சேமிக்கவில்லை. '☆ Bookmark' பட்டனைத் தட்டவும்.")
                    .setPositiveButton("சரி", null)
                    .show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (DailyContentHelper.Kural k : saved) {
            sb.append("★ குறள் ").append(k.number).append("\n")
              .append(k.line).append("\n")
              .append("→ ").append(k.meaning).append("\n\n");
        }
        new AlertDialog.Builder(this)
                .setTitle("📚 சேமித்த திருக்குறள்கள் (" + saved.size() + ")")
                .setMessage(sb.toString().trim())
                .setPositiveButton("சரி", null)
                .show();
    }

    private void renderNotesManager() {
        LinearLayout box = findViewById(R.id.ll_notes_manager);
        if (box == null) return;
        box.removeAllViews();

        List<NotesHelper.NoteItem> all = NotesHelper.loadAll(this);
        int shown = 0;
        for (NotesHelper.NoteItem n : all) {
            if (!notesSearchQuery.isEmpty()
                    && !(n.text + " " + n.dateKey).toLowerCase(Locale.ROOT).contains(notesSearchQuery)) {
                continue;
            }
            if (shown >= 20) break;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(R.drawable.bg_row_item);
            row.setPadding(16, 10, 8, 10);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, 6);
            row.setLayoutParams(rlp);

            TextView tv = new TextView(this);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            String prefix = (n.pinned ? "📌 " : "") + (n.completed ? "✓ " : "");
            tv.setText(prefix + n.text + "\n   📅 " + n.dateKey);
            tv.setTextColor(Color.parseColor(n.completed ? "#6B7280" : "#1F2937"));
            tv.setTextSize(11.5f);

            Button bDone = new Button(this);
            bDone.setText(n.completed ? "↩" : "✓");
            bDone.setTextSize(11f);
            bDone.setBackgroundColor(Color.TRANSPARENT);
            bDone.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
            final int id = n.id;
            bDone.setOnClickListener(v -> {
                NotesHelper.toggleDone(this, id);
                renderNotesManager();
                renderCalendarGrid();
            });

            Button bPin = new Button(this);
            bPin.setText("📌");
            bPin.setAlpha(n.pinned ? 1.0f : 0.4f);
            bPin.setTextSize(11f);
            bPin.setBackgroundColor(Color.TRANSPARENT);
            bPin.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
            bPin.setOnClickListener(v -> {
                NotesHelper.togglePin(this, id);
                renderNotesManager();
            });

            Button bDel = new Button(this);
            bDel.setText("✕");
            bDel.setTextColor(Color.parseColor("#B91C1C"));
            bDel.setTextSize(11f);
            bDel.setBackgroundColor(Color.TRANSPARENT);
            bDel.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
            bDel.setOnClickListener(v -> {
                NotesHelper.deleteNote(this, id);
                renderNotesManager();
                renderCalendarGrid();
            });

            row.addView(tv);
            row.addView(bDone);
            row.addView(bPin);
            row.addView(bDel);
            box.addView(row);
            shown++;
        }

        if (shown == 0) {
            TextView empty = new TextView(this);
            empty.setText("குறிப்புகள் எதுவும் இல்லை. 'மாதம்' டேப்பில் தேதியைத் தட்டி '✎ குறிப்பு சேர்' அழுத்தவும்.");
            empty.setTextColor(Color.parseColor("#6B7280"));
            empty.setTextSize(11f);
            empty.setPadding(10, 12, 10, 12);
            box.addView(empty);
        }
    }

    private void showSettingsDialog() {
        boolean en = WidgetPrefs.isEnglish(this);
        int fScale = WidgetPrefs.getWidgetFontScale(this);
        String scaleLabel = fScale == 0 ? "சிறியது (Small)" : (fScale == 2 ? "பெரியது (Large)" : "நடுத்தரம் (Normal)");
        String langLabel = en ? "English" : "தமிழ்";
        boolean use24h = WidgetPrefs.isUse24Hour(this);
        boolean dark = WidgetPrefs.isAppDarkMode(this);

        String revInfo = RemoteCalendarSync.getRevisionInfo(this);
        String[] options = new String[]{
            "🌐 மொழி / Language: " + langLabel,
            "📏 விட்ஜெட் எழுத்து அளவு: " + scaleLabel,
            "🌙 Dark Mode: " + (dark ? "ON" : "OFF"),
            "⏰ 24-Hour Clock: " + (use24h ? "ON" : "OFF"),
            "🏠 4×3 மாதாந்திர காலண்டர் விட்ஜெட் சேர்",
            "📚 சேமித்த திருக்குறள்கள்",
            "🔄 Online டேட்டா Sync (" + revInfo + ")",
            "🎉 புதிய மாற்றங்கள் (What's New)",
            "↻ அப்டேட் சரிபார் (Check Update)"
        };

        new AlertDialog.Builder(this)
                .setTitle("⚙️ அமைப்புகள் (Settings)")
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        WidgetPrefs.setLanguage(this, en ? WidgetPrefs.LANG_TA : WidgetPrefs.LANG_EN);
                        renderPreview();
                        renderCalendarGrid();
                        renderEventsList();
                        updateHoraStrip();
                        TamilRasiWidgetProvider.updateAllWidgets(this);
                        MonthDualWidgetProvider.updateAllWidgets(this);
                        TamilClockWidgetProvider.updateAllWidgets(this);
                        Toast.makeText(this, en ? "தமிழ் தேர்ந்தெடுக்கப்பட்டது" : "English selected", Toast.LENGTH_SHORT).show();
                    } else if (which == 1) {
                        String[] scales = {"சிறியது (Small)", "நடுத்தரம் (Normal)", "பெரியது (Large)"};
                        new AlertDialog.Builder(this)
                                .setTitle("📏 விட்ஜெட் எழுத்து அளவு")
                                .setSingleChoiceItems(scales, fScale, (dlg, idx) -> {
                                    WidgetPrefs.setWidgetFontScale(this, idx);
                                    TamilRasiWidgetProvider.updateAllWidgets(this);
                                    dlg.dismiss();
                                    Toast.makeText(this, "எழுத்து அளவு: " + scales[idx], Toast.LENGTH_SHORT).show();
                                }).show();
                    } else if (which == 2) {
                        boolean next = !dark;
                        WidgetPrefs.setAppDarkMode(this, next);
                        applyAppDarkMode(next);
                    } else if (which == 3) {
                        boolean next = !use24h;
                        WidgetPrefs.setUse24Hour(this, next);
                        if (chkUse24h != null) chkUse24h.setChecked(next);
                        renderPreview();
                        TamilRasiWidgetProvider.updateAllWidgets(this);
                    } else if (which == 4) {
                        pinMonthWidget();
                    } else if (which == 5) {
                        showSavedKuralsDialog();
                    } else if (which == 6) {
                        Toast.makeText(this, "Online டேட்டா செக் செய்கிறது...", Toast.LENGTH_SHORT).show();
                        RemoteCalendarSync.syncAsync(this, true, (updated, msg) -> {
                            renderMuhPreview();
                            renderPreview();
                            renderCalendarGrid();
                            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        });
                    } else if (which == 7) {
                        WhatsNewHelper.showDialog(this, "7.4");
                    } else if (which == 8) {
                        AppUpdater.checkForUpdate(this, true);
                    }
                })
                .setNegativeButton("மூடு", null)
                .show();
    }

    private void pinMonthWidget() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AppWidgetManager mgr = getSystemService(AppWidgetManager.class);
            ComponentName provider = new ComponentName(this, MonthDualWidgetProvider.class);
            if (mgr != null && mgr.isRequestPinAppWidgetSupported()) {
                mgr.requestPinAppWidget(provider, null, null);
                return;
            }
        }
        Toast.makeText(this, "Home Screen long-press → Widgets → தமிழ் மாத காலண்டர் (4×3)", Toast.LENGTH_LONG).show();
    }
}
