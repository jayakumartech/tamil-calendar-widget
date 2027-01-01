package com.jayakumartech.tamilrasiwidget;

import java.util.Calendar;

public final class RasiData {

    public static final class Rasi {
        public final String key;
        public final String icon;
        public final String name;
        public final String luckyColor;
        public final int baseLuckyNumber;
        public final String[] trends;
        public final String[] messages;

        public Rasi(String key, String icon, String name, String luckyColor, int baseLuckyNumber,
                    String[] trends, String[] messages) {
            this.key = key;
            this.icon = icon;
            this.name = name;
            this.luckyColor = luckyColor;
            this.baseLuckyNumber = baseLuckyNumber;
            this.trends = trends;
            this.messages = messages;
        }
    }

    public static final String[] TA_DAYS_SHORT = {
        "ஞாயிறு", "திங்கள்", "செவ்வாய்", "புதன்", "வியாழன்", "வெள்ளி", "சனி"
    };

    public static final String[] TA_MONTHS_SHORT = {
        "ஜன", "பிப்", "மார்", "ஏப்", "மே", "ஜூன்",
        "ஜூலை", "ஆக", "செப்", "அக்", "நவ", "டிச"
    };

    public static final Rasi[] ALL_RASIS = new Rasi[]{
        new Rasi("mesham", "♈", "மேஷம்", "சிவப்பு", 9,
            new String[]{"சுபம்", "வெற்றி", "நன்று"},
            new String[]{
                "புதிய முயற்சிகளில் வெற்றி கிடைக்கும். குடும்பத்தில் மகிழ்ச்சி.",
                "பணிச்சுமை குறையும். நண்பர்களின் உதவி நேரத்திற்கு கிடைக்கும்.",
                "நம்பிக்கையோடு செயல்பட்டால் நல்ல முன்னேற்றம் உண்டு."
            }),
        new Rasi("rishabam", "♉", "ரிஷபம்", "வெள்ளை", 6,
            new String[]{"நன்று", "லாபம்", "அமைதி"},
            new String[]{
                "பண வரவு திருப்திகரமாக இருக்கும். வேலையில் பொறுமை தேவை.",
                "குடும்பத்துடன் மகிழ்ச்சியான நேரத்தை செலவிடுவீர்கள்.",
                "பழைய பாக்கிகள் வசூலாகும். மனதில் அமைதி நிலவும்."
            }),
        new Rasi("mithunam", "♊", "மிதுனம்", "பச்சை", 5,
            new String[]{"வளர்ச்சி", "சுபம்", "நன்று"},
            new String[]{
                "நண்பர்களின் ஆதரவு கிடைக்கும். பேச்சில் கவனம் அவசியம்.",
                "புதிய யோசனைகளுக்கு நல்ல வரவேற்பு கிடைக்கும்.",
                "பயணங்கள் மூலம் எதிர்பார்த்த நன்மைகள் உண்டாகும்."
            }),
        new Rasi("kadagam", "♋", "கடகம்", "வெள்ளி", 2,
            new String[]{"அமைதி", "நன்று", "சுபம்"},
            new String[]{
                "மனதில் தெளிவு பிறக்கும். ஆலோசித்து முடிவு எடுக்கவும்.",
                "உழைப்புக்கு ஏற்ற பாராட்டு கிடைக்கும். குடும்ப ஒற்றுமை கூடும்.",
                "எதிர்பாராத நல்ல செய்தி மகிழ்ச்சி தரும்."
            }),
        new Rasi("simmam", "♌", "சிம்மம்", "தங்கம்", 1,
            new String[]{"சிறப்பு", "வெற்றி", "உயர்வு"},
            new String[]{
                "தன்னம்பிக்கை அதிகரிக்கும். திட்டமிட்ட பணிகள் முடியும்.",
                "மேலதிகாரிகளின் ஆதரவு கிடைக்கும். புதிய பொறுப்புகள் வரும்.",
                "தொழிலில் நல்ல லாபமும் புகழும் கிடைக்கும் நாள்."
            }),
        new Rasi("kanni", "♍", "கன்னி", "பச்சை", 5,
            new String[]{"நன்று", "கவனம்", "சமநிலை"},
            new String[]{
                "செலவுகள் கட்டுக்குள் இருக்கும். உடல் நலனில் கவனம்.",
                "முக்கிய பணிகளைத் திட்டமிட்டு முடிப்பீர்கள்.",
                "பெரியவர்களின் ஆலோசனை நல்ல வழி காட்டும்."
            }),
        new Rasi("thulam", "♎", "துலாம்", "நீலம்", 6,
            new String[]{"சுபம்", "மகிழ்ச்சி", "வளர்ச்சி"},
            new String[]{
                "கலை மற்றும் படைப்புத் துறைகளில் முன்னேற்றம் உண்டு.",
                "இனிய சந்திப்புகள் மனதை உற்சாகப்படுத்தும்.",
                "தொழில் மற்றும் வியாபாரத்தில் புதிய வாய்ப்புகள் கிடைக்கும்."
            }),
        new Rasi("viruchigam", "♏", "விருச்சிகம்", "அரக்கு", 9,
            new String[]{"கவனம்", "நன்று", "பொறுமை"},
            new String[]{
                "வேலைப் பளு அதிகமாகலாம். சிறிது ஓய்வு எடுத்துக் கொள்ளவும்.",
                "அவசர முடிவுகளைத் தவிர்ப்பது நல்லது. அமைதி காக்கவும்.",
                "விடாமுயற்சியால் தடைகளைத் தாண்டி வெற்றி பெறுவீர்கள்."
            }),
        new Rasi("dhanusu", "♐", "தனுசு", "மஞ்சள்", 3,
            new String[]{"வெற்றி", "சுபம்", "உற்சாகம்"},
            new String[]{
                "பயணங்களால் நன்மை. புதிய வாய்ப்புகள் தேடி வரும்.",
                "கல்வி மற்றும் தொழில் முயற்சிகளில் நல்ல பலன் கிடைக்கும்.",
                "நண்பர்கள் மூலம் மகிழ்ச்சியான தகவல் வந்து சேரும்."
            }),
        new Rasi("makaram", "♑", "மகரம்", "நீலம்", 8,
            new String[]{"முன்னேற்றம்", "நன்று", "வெற்றி"},
            new String[]{
                "உழைப்புக்கு ஏற்ற பலன் கிடைக்கும். பெரியோர் ஆசி உண்டு.",
                "நிதி நிலையில் படிப்படியான உயர்வு காணப்படும்.",
                "பொறுப்போடு செயல்பட்டு பாராட்டுகளைப் பெறுவீர்கள்."
            }),
        new Rasi("kumbam", "♒", "கும்பம்", "கருநீலம்", 4,
            new String[]{"நன்று", "சுபம்", "வளர்ச்சி"},
            new String[]{
                "புதிய நட்புகள் உருவாகும். நிதி நிலையில் முன்னேற்றம்.",
                "வீட்டில் சுப நிகழ்ச்சிகள் குறித்த பேச்சு வார்த்தை நடக்கும்.",
                "சிந்தித்து செயல்பட்டால் நினைத்த காரியம் நிறைவேறும்."
            }),
        new Rasi("meenam", "♓", "மீனம்", "மஞ்சள்", 3,
            new String[]{"சுபம்", "அமைதி", "சிறப்பு"},
            new String[]{
                "ஆன்மிக சிந்தனை மேலோங்கும். நல்ல செய்தி வரும்.",
                "குடும்பத்தினரின் அன்பும் ஆதரவும் மனநிறைவு தரும்.",
                "தாமதமான பணிகள் இன்று வேகம் எடுக்கும்."
            })
    };

    private RasiData() {}

    public static Rasi getByKey(String key) {
        if (key != null) {
            for (Rasi r : ALL_RASIS) {
                if (r.key.equals(key)) {
                    return r;
                }
            }
        }
        return ALL_RASIS[0];
    }

    public static int getDailyIndex(Calendar cal, int size) {
        int seed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR);
        return Math.abs(seed) % Math.max(1, size);
    }

    public static int getDailyLuckyNumber(Rasi rasi, Calendar cal) {
        int shift = cal.get(Calendar.DAY_OF_YEAR) % 3;
        int n = rasi.baseLuckyNumber + shift;
        return n > 9 ? (n - 9) : n;
    }

    public static String getTamilDayShort(Calendar cal) {
        int dow = cal.get(Calendar.DAY_OF_WEEK); // 1=Sun .. 7=Sat
        return TA_DAYS_SHORT[Math.max(0, Math.min(6, dow - 1))];
    }

    public static final String[] TA_DAYS_FULL = {
        "ஞாயிறு", "திங்கள்", "செவ்வாய்", "புதன்", "வியாழன்", "வெள்ளி", "சனி"
    };

    public static String getTamilDayFull(Calendar cal) {
        int dow = cal.get(Calendar.DAY_OF_WEEK); // 1=Sun .. 7=Sat
        return TA_DAYS_FULL[Math.max(0, Math.min(6, dow - 1))];
    }

    public static final String[] EN_DAYS_SHORT = {
        "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
    };

    public static final String[] EN_MONTHS_SHORT = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    public static String getEnglishDayShort(Calendar cal) {
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        return EN_DAYS_SHORT[Math.max(0, Math.min(6, dow - 1))];
    }

    public static String getEnglishMonthShort(Calendar cal) {
        int month = cal.get(Calendar.MONTH);
        return EN_MONTHS_SHORT[Math.max(0, Math.min(11, month))];
    }

    public static String getEnglishRasiName(String key) {
        switch (key) {
            case "mesham": return "Mesham (Aries)";
            case "rishabam": return "Rishabam (Taurus)";
            case "mithunam": return "Mithunam (Gemini)";
            case "kadagam": return "Kadagam (Cancer)";
            case "simmam": return "Simmam (Leo)";
            case "kanni": return "Kanni (Virgo)";
            case "thulam": return "Thulam (Libra)";
            case "viruchigam": return "Viruchigam (Scorpio)";
            case "dhanusu": return "Dhanusu (Sagittarius)";
            case "makaram": return "Makaram (Capricorn)";
            case "kumbam": return "Kumbam (Aquarius)";
            case "meenam": return "Meenam (Pisces)";
            default: return "Mesham (Aries)";
        }
    }

    public static String getTamilMonthShort(Calendar cal) {
        int month = cal.get(Calendar.MONTH); // 0=Jan .. 11=Dec
        return TA_MONTHS_SHORT[Math.max(0, Math.min(11, month))];
    }
}
