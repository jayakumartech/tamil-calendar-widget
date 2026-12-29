package com.jayakumartech.tamilrasiwidget;

import java.util.Calendar;
import java.util.Locale;

/**
 * Real offline astronomical & Thirukanitha Panchangam calculator (NOAA solar + Meeus lunar
 * + Lahiri / Chitrapaksha ayanamsa, Asia/Kolkata IST).
 * Supports 8 Tamil Nadu city presets without requiring GPS.
 */
public final class SunMoonCalc {

    public static final class City {
        public final String id;
        public final String nameTa;
        public final String nameEn;
        public final double lat;
        public final double lon;

        public City(String id, String nameTa, String nameEn, double lat, double lon) {
            this.id = id;
            this.nameTa = nameTa;
            this.nameEn = nameEn;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public static final City[] CITIES = {
        new City("chennai",      "சென்னை",            "Chennai",         13.0827, 80.2707),
        new City("madurai",      "மதுரை",             "Madurai",          9.9252, 78.1198),
        new City("coimbatore",   "கோயம்புத்தூர்",      "Coimbatore",      11.0168, 76.9558),
        new City("trichy",       "திருச்சிராப்பள்ளி", "Tiruchirappalli", 10.7905, 78.7047),
        new City("salem",        "சேலம்",             "Salem",           11.6643, 78.1460),
        new City("kallakurichi", "கள்ளக்குறிச்சி",    "Kallakurichi",    11.7384, 78.9639),
        new City("perambalur",   "பெரம்பலூர்",        "Perambalur",      11.2342, 78.8820),
        new City("tirunelveli",  "திருநெல்வேலி",      "Tirunelveli",      8.7139, 77.7567)
    };

    public static final String[] TITHI_TA = {
        "பிரதமை", "துவிதியை", "திருதியை", "சதுர்த்தி", "பஞ்சமி",
        "சஷ்டி", "சப்தமி", "அஷ்டமி", "நவமி", "தசமி",
        "ஏகாதசி", "துவாதசி", "திரயோதசி", "சதுர்த்தசி", "பௌர்ணமி",
        "பிரதமை", "துவிதியை", "திருதியை", "சதுர்த்தி", "பஞ்சமி",
        "சஷ்டி", "சப்தமி", "அஷ்டமி", "நவமி", "தசமி",
        "ஏகாதசி", "துவாதசி", "திரயோதசி", "சதுர்த்தசி", "அமாவாசை"
    };

    public static final String[] NAKSHATRA_TA = {
        "அசுவினி", "பரணி", "கார்த்திகை", "ரோகிணி", "மிருகசீரிடம்", "திருவாதிரை",
        "புனர்பூசம்", "பூசம்", "ஆயில்யம்", "மகம்", "பூரம்", "உத்திரம்",
        "அஸ்தம்", "சித்திரை", "சுவாதி", "விசாகம்", "அனுஷம்", "கேட்டை",
        "மூலம்", "பூராடம்", "உத்திராடம்", "திருவோணம்", "அவிட்டம்", "சதயம்",
        "பூரட்டாதி", "உத்திரட்டாதி", "ரேவதி"
    };

    public static final String[] YOGA_TA = {
        "விஷ்கம்பம்", "ப்ரீதி", "ஆயுஷ்மான்", "சௌபாக்யம்", "சோபனம்", "அதிகண்டம்",
        "சுகர்மம்", "திருதி", "சூலம்", "கண்டம்", "விருத்தி", "துருவம்",
        "வியாகாதம்", "ஹர்ஷணம்", "வஜ்ரம்", "சித்தி", "வியதீபாதம்", "வரியான்",
        "பரிகம்", "சிவம்", "சித்தம்", "சாத்தியம்", "சுபம்", "சுப்பிரம்",
        "பிராம்யம்", "ஐந்திரம்", "வைதிருதி"
    };

    private static final String[] KARANA_REPEAT = {"பவம்", "பாலவம்", "கௌலவம்", "தைதுலம்", "கரஜை", "வணிஜை", "பத்ரை"};
    public static final String[] RASI_TA = {
        "மேஷம்", "ரிஷபம்", "மிதுனம்", "கடகம்", "சிம்மம்", "கன்னி",
        "துலாம்", "விருச்சிகம்", "தனுசு", "மகரம்", "கும்பம்", "மீனம்"
    };
    private static final String[] SOOLAM_TA = {"மேற்கு", "கிழக்கு", "வடக்கு", "வடக்கு", "தெற்கு", "மேற்கு", "கிழக்கு"};
    private static final String[] PARIKARAM_TA = {"வெல்லம்", "தயிர்", "பால்", "பால்", "தைலம்", "வெல்லம்", "தயிர்"};

    private static final int[] RAHU_SLOT = {7, 1, 6, 4, 5, 3, 2};
    private static final int[] YAMA_SLOT = {4, 3, 2, 1, 0, 6, 5};
    private static final int[] GULIGAI_SLOT = {6, 5, 4, 3, 2, 1, 0};

    private static final double DEG = Math.PI / 180.0;
    private static final double RAD = 180.0 / Math.PI;
    private static final double IST_OFFSET_MIN = 330.0;

    public static final class AstroDay {
        public final String cityNameTa;
        public final int sunriseMin, sunsetMin, noonMin;
        public final String sunrise12, sunset12;
        public final String dayDuration, nightDuration;
        public final String brahma12, abhijit12;
        public final String rahu12, yama12, guligai12;
        public final String soolamTa, parikaramTa;
        public final int tithiIdx, nakshatraIdx, pada, yogaIdx, moonRasiIdx, chandrashtamamRasiIdx;
        public final int moonIllumination;
        public final String tithiTa, tithiEnd12;
        public final String nakshatraTa, nakshatraEnd12;
        public final String yogaTa, karanaTa, pakshaTa;
        public final String moonRasiTa, chandrashtamamTa;
        public final boolean tithiOvernight, nakshatraOvernight;

        public AstroDay(String cityNameTa, int sunriseMin, int sunsetMin, int noonMin,
                        String sunrise12, String sunset12, String dayDuration, String nightDuration,
                        String brahma12, String abhijit12, String rahu12, String yama12, String guligai12,
                        String soolamTa, String parikaramTa,
                        int tithiIdx, int nakshatraIdx, int pada, int yogaIdx,
                        int moonRasiIdx, int chandrashtamamRasiIdx, int moonIllumination,
                        String tithiTa, String tithiEnd12, boolean tithiOvernight,
                        String nakshatraTa, String nakshatraEnd12, boolean nakshatraOvernight,
                        String yogaTa, String karanaTa, String pakshaTa,
                        String moonRasiTa, String chandrashtamamTa) {
            this.cityNameTa = cityNameTa;
            this.sunriseMin = sunriseMin;
            this.sunsetMin = sunsetMin;
            this.noonMin = noonMin;
            this.sunrise12 = sunrise12;
            this.sunset12 = sunset12;
            this.dayDuration = dayDuration;
            this.nightDuration = nightDuration;
            this.brahma12 = brahma12;
            this.abhijit12 = abhijit12;
            this.rahu12 = rahu12;
            this.yama12 = yama12;
            this.guligai12 = guligai12;
            this.soolamTa = soolamTa;
            this.parikaramTa = parikaramTa;
            this.tithiIdx = tithiIdx;
            this.nakshatraIdx = nakshatraIdx;
            this.pada = pada;
            this.yogaIdx = yogaIdx;
            this.moonRasiIdx = moonRasiIdx;
            this.chandrashtamamRasiIdx = chandrashtamamRasiIdx;
            this.moonIllumination = moonIllumination;
            this.tithiTa = tithiTa;
            this.tithiEnd12 = tithiEnd12;
            this.tithiOvernight = tithiOvernight;
            this.nakshatraTa = nakshatraTa;
            this.nakshatraEnd12 = nakshatraEnd12;
            this.nakshatraOvernight = nakshatraOvernight;
            this.yogaTa = yogaTa;
            this.karanaTa = karanaTa;
            this.pakshaTa = pakshaTa;
            this.moonRasiTa = moonRasiTa;
            this.chandrashtamamTa = chandrashtamamTa;
        }
    }

    private SunMoonCalc() {}

    public static City findCity(String nameOrId) {
        if (nameOrId != null) {
            String low = nameOrId.toLowerCase(Locale.ROOT);
            for (City c : CITIES) {
                if (low.contains(c.id) || low.contains(c.nameEn.toLowerCase(Locale.ROOT)) || nameOrId.contains(c.nameTa)) {
                    return c;
                }
            }
        }
        return CITIES[0]; // Chennai default
    }

    private static double norm360(double x) {
        double r = x % 360.0;
        return r < 0 ? r + 360.0 : r;
    }

    /** Julian Day from calendar date (UTC noon reference + minute offset from local midnight). */
    private static double jdFromLocal(int year, int month0, int day, double minuteOfDay) {
        int y = year;
        int m = month0 + 1;
        if (m <= 2) { y -= 1; m += 12; }
        int A = y / 100;
        int B = 2 - A + A / 4;
        double utcHours = (minuteOfDay - IST_OFFSET_MIN) / 60.0;
        double fracDay = day + utcHours / 24.0;
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + fracDay + B - 1524.5;
    }

    private static double sunLonTropical(double jd) {
        double T = (jd - 2451545.0) / 36525.0;
        double L0 = norm360(280.46646 + T * (36000.76983 + 0.0003032 * T));
        double M = norm360(357.52911 + T * (35999.05029 - 0.0001537 * T)) * DEG;
        double C = (1.914602 - T * (0.004817 + 0.000014 * T)) * Math.sin(M)
                + (0.019993 - 0.000101 * T) * Math.sin(2 * M)
                + 0.000289 * Math.sin(3 * M);
        double omega = 125.04 - 1934.136 * T;
        return norm360(L0 + C - 0.00569 - 0.00478 * Math.sin(omega * DEG));
    }

    private static double moonLonTropical(double jd) {
        double T = (jd - 2451545.0) / 36525.0;
        double T2 = T * T, T3 = T2 * T, T4 = T3 * T;
        double Lp = norm360(218.3164477 + 481267.88123421 * T - 0.0015786 * T2 + T3 / 538841.0 - T4 / 65194000.0);
        double D  = norm360(297.8501921 + 445267.1114034 * T - 0.0018819 * T2 + T3 / 545868.0 - T4 / 113065000.0) * DEG;
        double M  = norm360(357.5291092 + 35999.0502909 * T - 0.0001536 * T2 + T3 / 24490000.0) * DEG;
        double Mp = norm360(134.9633964 + 477198.8675055 * T + 0.0087414 * T2 + T3 / 69699.0 - T4 / 14712000.0) * DEG;
        double F  = norm360(93.2720950  + 483202.0175233 * T - 0.0036539 * T2 - T3 / 3526000.0 + T4 / 863310000.0) * DEG;
        double E = 1.0 - 0.002516 * T - 0.0000074 * T2;

        double sl = 6.288774 * Math.sin(Mp)
                + 1.274027 * Math.sin(2 * D - Mp)
                + 0.658314 * Math.sin(2 * D)
                + 0.213618 * Math.sin(2 * Mp)
                - 0.185116 * E * Math.sin(M)
                - 0.114332 * Math.sin(2 * F)
                + 0.058793 * Math.sin(2 * D - 2 * Mp)
                + 0.057066 * E * Math.sin(2 * D - M - Mp)
                + 0.053322 * Math.sin(2 * D + Mp)
                + 0.045758 * E * Math.sin(2 * D - M)
                - 0.040923 * E * Math.sin(M - Mp)
                - 0.034720 * Math.sin(D)
                - 0.030383 * E * Math.sin(M + Mp)
                + 0.015327 * Math.sin(2 * D - 2 * F)
                - 0.012528 * Math.sin(Mp + 2 * F)
                + 0.010980 * Math.sin(Mp - 2 * F);
        return norm360(Lp + sl);
    }

    private static double lahiriAyanamsa(double jd) {
        double T = (jd - 2451545.0) / 36525.0;
        return 23.85305556 + 1.39697128 * T + 0.0003086 * T * T;
    }

    private static int tithiAt(double jd) {
        return (int) Math.floor(norm360(moonLonTropical(jd) - sunLonTropical(jd)) / 12.0) % 30;
    }

    private static int nakAt(double jd) {
        double mSid = norm360(moonLonTropical(jd) - lahiriAyanamsa(jd));
        return (int) Math.floor(mSid / (360.0 / 27.0)) % 27;
    }

    private static String karanaAt(double jd) {
        int k = (int) Math.floor(norm360(moonLonTropical(jd) - sunLonTropical(jd)) / 6.0) % 60;
        if (k == 0) return "கிம்ஸ்துக்னம்";
        if (k == 57) return "சகுனி";
        if (k == 58) return "சதுஷ்பாதம்";
        if (k == 59) return "நாகவம்";
        return KARANA_REPEAT[(k - 1) % 7];
    }

    private static int findEndMinute(int y, int m0, int d, int startMin, boolean isTithi) {
        int cur = isTithi ? tithiAt(jdFromLocal(y, m0, d, startMin)) : nakAt(jdFromLocal(y, m0, d, startMin));
        for (int t = startMin + 30; t <= startMin + 2160; t += 30) {
            int val = isTithi ? tithiAt(jdFromLocal(y, m0, d, t)) : nakAt(jdFromLocal(y, m0, d, t));
            if (val != cur) {
                int lo = t - 30, hi = t;
                while (hi - lo > 1) {
                    int mid = (lo + hi) / 2;
                    int mv = isTithi ? tithiAt(jdFromLocal(y, m0, d, mid)) : nakAt(jdFromLocal(y, m0, d, mid));
                    if (mv == cur) lo = mid; else hi = mid;
                }
                return hi;
            }
        }
        return -1;
    }

    public static String formatMin12(int minRaw) {
        int m = ((minRaw % 1440) + 1440) % 1440;
        int hh = m / 60;
        int mm = m % 60;
        int h12 = (hh % 12 == 0) ? 12 : hh % 12;
        return String.format(Locale.US, "%d:%02d %s", h12, mm, hh < 12 ? "AM" : "PM");
    }

    private static String formatRange12(int a, int b) {
        return formatMin12(a) + "–" + formatMin12(b);
    }

    private static String formatDur(int min) {
        int m = Math.max(0, min);
        return (m / 60) + "h " + String.format(Locale.US, "%02d", m % 60) + "m";
    }

    public static AstroDay compute(int year, int month0, int day, City city) {
        City loc = (city == null) ? CITIES[0] : city;

        // Pure integer day-of-week (0=Sun..6=Sat) via Zeller/Sakamoto (no Android dependency!)
        int dow = dayOfWeek(year, month0, day);

        double jdNoon = jdFromLocal(year, month0, day, 720.0);
        double T = (jdNoon - 2451545.0) / 36525.0;
        double L0 = norm360(280.46646 + T * (36000.76983 + 0.0003032 * T));
        double M = norm360(357.52911 + T * (35999.05029 - 0.0001537 * T)) * DEG;
        double ecc = 0.016708634 - T * (0.000042037 + 0.0000001267 * T);
        double eps = (23.439291 - T * 0.0130042) * DEG;
        double yEq = Math.tan(eps / 2.0) * Math.tan(eps / 2.0);
        double eqTime = 4.0 * RAD * (
                yEq * Math.sin(2 * L0 * DEG)
                - 2 * ecc * Math.sin(M)
                + 4 * ecc * yEq * Math.sin(M) * Math.cos(2 * L0 * DEG)
                - 0.5 * yEq * yEq * Math.sin(4 * L0 * DEG)
                - 1.25 * ecc * ecc * Math.sin(2 * M)
        );
        double sunLon = sunLonTropical(jdNoon) * DEG;
        double decl = Math.asin(Math.sin(eps) * Math.sin(sunLon));
        double latR = loc.lat * DEG;
        double cosH = (Math.cos(90.833 * DEG) / (Math.cos(latR) * Math.cos(decl))) - Math.tan(latR) * Math.tan(decl);
        double H = Math.acos(Math.max(-1.0, Math.min(1.0, cosH))) * RAD;

        int noonMin = (int) Math.round(720.0 - 4.0 * loc.lon - eqTime + IST_OFFSET_MIN);
        int riseMin = (int) Math.round(noonMin - H * 4.0);
        int setMin = (int) Math.round(noonMin + H * 4.0);
        int dayLen = setMin - riseMin;
        int seg = dayLen / 8;

        double jdRise = jdFromLocal(year, month0, day, riseMin);
        double sTrop = sunLonTropical(jdRise);
        double mTrop = moonLonTropical(jdRise);
        double aya = lahiriAyanamsa(jdRise);
        double sSid = norm360(sTrop - aya);
        double mSid = norm360(mTrop - aya);
        double elong = norm360(mTrop - sTrop);

        int tithiIdx = (int) Math.floor(elong / 12.0) % 30;
        double nakFloat = mSid / (360.0 / 27.0);
        int nakIdx = (int) Math.floor(nakFloat) % 27;
        int pada = ((int) Math.floor(nakFloat * 4.0) % 4) + 1;
        int yogaIdx = (int) Math.floor(norm360(sSid + mSid) / (360.0 / 27.0)) % 27;
        int moonRasi = (int) Math.floor(mSid / 30.0) % 12;
        int chandRasi = (moonRasi + 5) % 12;
        int illum = (int) Math.round(((1.0 - Math.cos(elong * DEG)) / 2.0) * 100.0);

        int tEnd = findEndMinute(year, month0, day, riseMin, true);
        int nEnd = findEndMinute(year, month0, day, riseMin, false);

        return new AstroDay(
                loc.nameTa, riseMin, setMin, noonMin,
                formatMin12(riseMin), formatMin12(setMin),
                formatDur(dayLen), formatDur(1440 - dayLen),
                formatRange12(riseMin - 96, riseMin - 48),
                formatRange12(noonMin - 24, noonMin + 24),
                formatRange12(riseMin + RAHU_SLOT[dow] * seg, riseMin + (RAHU_SLOT[dow] + 1) * seg),
                formatRange12(riseMin + YAMA_SLOT[dow] * seg, riseMin + (YAMA_SLOT[dow] + 1) * seg),
                formatRange12(riseMin + GULIGAI_SLOT[dow] * seg, riseMin + (GULIGAI_SLOT[dow] + 1) * seg),
                SOOLAM_TA[dow], PARIKARAM_TA[dow],
                tithiIdx, nakIdx, pada, yogaIdx, moonRasi, chandRasi, illum,
                TITHI_TA[tithiIdx], tEnd >= 0 ? formatMin12(tEnd) : "—", tEnd >= 1440,
                NAKSHATRA_TA[nakIdx], nEnd >= 0 ? formatMin12(nEnd) : "—", nEnd >= 1440,
                YOGA_TA[yogaIdx], karanaAt(jdRise),
                tithiIdx < 15 ? "வளர்பிறை" : "தேய்பிறை",
                RASI_TA[moonRasi], RASI_TA[chandRasi]
        );
    }

    /** Returns live status line for the current local time (Rahu / Yama / Guligai / Normal). */
    public static String getLiveStatusLine(AstroDay d, int dow) {
        Calendar now = Calendar.getInstance();
        int curMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        int seg = (d.sunsetMin - d.sunriseMin) / 8;
        int rStart = d.sunriseMin + RAHU_SLOT[dow] * seg, rEnd = rStart + seg;
        int yStart = d.sunriseMin + YAMA_SLOT[dow] * seg, yEnd = yStart + seg;
        int gStart = d.sunriseMin + GULIGAI_SLOT[dow] * seg, gEnd = gStart + seg;
        if (curMin >= rStart && curMin < rEnd) return "🔴 இப்போது ராகு காலம் (" + (rEnd - curMin) + " நிமிடம் மீதம்)";
        if (curMin >= yStart && curMin < yEnd) return "🟠 இப்போது எமகண்டம் (" + (yEnd - curMin) + " நிமிடம் மீதம்)";
        if (curMin >= gStart && curMin < gEnd) return "🟡 இப்போது குளிகை (" + (gEnd - curMin) + " நிமிடம் மீதம்)";
        if (curMin < rStart) return "🟢 ராகு காலத்திற்கு இன்னும் " + (rStart - curMin) + " நிமிடம் (" + formatMin12(rStart) + ")";
        return "🟢 இன்றைய ராகு / எமகண்டம் முடிந்தது";
    }

    public static int dayOfWeek(int y, int m0, int d) {
        // Sakamoto's algorithm: 0=Sun..6=Sat
        int[] t = {0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4};
        int m = m0 + 1;
        if (m < 3) y -= 1;
        return (y + y / 4 - y / 100 + y / 400 + t[m - 1] + d) % 7;
    }

    public static int daysInMonth(int y, int m0) {
        if (m0 == 1) return isLeapYear(y) ? 29 : 28;
        if (m0 == 3 || m0 == 5 || m0 == 8 || m0 == 10) return 30;
        return 31;
    }

    public static boolean isLeapYear(int y) {
        return (y % 4 == 0 && y % 100 != 0) || (y % 400 == 0);
    }
}
