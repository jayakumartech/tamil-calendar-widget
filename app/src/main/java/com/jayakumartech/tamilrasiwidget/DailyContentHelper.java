package com.jayakumartech.tamilrasiwidget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Curated daily Thirukkural & Tamil proverb helper with persistent bookmarks (public domain classics).
 */
public final class DailyContentHelper {

    public static final class Kural {
        public final int number;
        public final String line;
        public final String meaning;

        public Kural(int number, String line, String meaning) {
            this.number = number;
            this.line = line;
            this.meaning = meaning;
        }
    }

    private static final Kural[] KURALS = {
        new Kural(1,   "அகர முதல எழுத்தெல்லாம் ஆதி பகவன் முதற்றே உலகு.", "எழுத்துக்களுக்கெல்லாம் 'அ' முதல்; அதுபோல உலகிற்கு இறைவனே முதல்."),
        new Kural(391, "கற்க கசடறக் கற்பவை கற்றபின் நிற்க அதற்குத் தக.", "கல்வியைப் பிழையின்றி நன்கு கற்று, அதன்படி வாழ வேண்டும்."),
        new Kural(666, "எண்ணிய எண்ணியாங்கு எய்துப எண்ணியார் திண்ணியர் ஆகப் பெறின்.", "உறுதியான மனதுடன் முயன்றால் நினைத்த காரியம் நிறைவேறும்."),
        new Kural(619, "தெய்வத்தான் ஆகாது எனினும் முயற்சிதன் மெய்வருத்தக் கூலி தரும்.", "விடாமுயற்சியும் உழைப்பும் எப்போதும் நல்ல பலனைத் தரும்."),
        new Kural(45,  "அன்பும் அறனும் உடைத்தாயின் இல்வாழ்க்கை பண்பும் பயனும் அது.", "அன்பும் நல்லறமும் கொண்ட குடும்ப வாழ்க்கையே சிறந்தது."),
        new Kural(100, "இனிய உளவாக இன்னாத கூறல் கனியிருப்பக் காய்கவர்ந் தற்று.", "இனிய சொற்கள் இருக்கும்போது கடுஞ்சொல் பேசுவதைத் தவிர்க்க வேண்டும்."),
        new Kural(392, "எண்என்ப ஏனை எழுத்தென்ப இவ்விரண்டும் கண்என்ப வாழும் உயிர்க்கு.", "எண்ணும் எழுத்தும் மனிதனுக்கு இரு கண்கள் போன்றவை."),
        new Kural(484, "ஞாலம் கருதினும் கைகூடும் காலம் கருதி இடத்தான் செயின்.", "சரியான நேரத்தையும் இடத்தையும் அறிந்து செயல்பட்டால் எதையும் சாதிக்கலாம்."),
        new Kural(314, "இன்னாசெய் தாரை ஒறுத்தல் அவர்நாண நன்னயம் செய்து விடல்.", "தீமை செய்தவருக்கு நன்மை செய்வதே சிறந்த பதில்."),
        new Kural(423, "எப்பொருள் யார்யார்வாய்க் கேட்பினும் அப்பொருள் மெய்ப்பொருள் காண்பது அறிவு.", "எதையும் கேட்டவுடன் நம்பாமல் உண்மையை ஆராய்வதே அறிவு.")
    };

    private static final String[] PROVERBS = {
        "முயற்சி திருவினையாக்கும்.",
        "அகத்தின் அழகு முகத்தில் தெரியும்.",
        "ஆழம் தெரியாமல் காலை விடாதே.",
        "சிறு துரும்பும் பல் குத்த உதவும்.",
        "நேரம் பொன் போன்றது; அதைச் சரியாகப் பயன்படுத்து.",
        "காலம் அறிந்து செயல்பட்டால் வெற்றி நிச்சயம்.",
        "அறிவே ஆற்றல்; பணிவே பெருமை.",
        "அளவுக்கு மிஞ்சினால் அமிர்தமும் நஞ்சு.",
        "ஒற்றுமையே பலம்."
    };

    private static final String PREFS = "tamil_daily_bookmarks_prefs";
    private static final String KEY_BOOKMARKS = "saved_kurals_json";

    private DailyContentHelper() {}

    public static Kural getDailyKural(Calendar cal) {
        int idx = Math.abs(cal.get(Calendar.DAY_OF_YEAR)) % KURALS.length;
        return KURALS[idx];
    }

    public static String getDailyProverb(Calendar cal) {
        int idx = Math.abs(cal.get(Calendar.DAY_OF_YEAR)) % PROVERBS.length;
        return PROVERBS[idx];
    }

    public static boolean isBookmarked(Context context, int kuralNumber) {
        return getBookmarkedNumbers(context).contains(kuralNumber);
    }

    public static boolean toggleBookmark(Context context, int kuralNumber) {
        List<Integer> list = getBookmarkedNumbers(context);
        boolean added;
        if (list.contains(kuralNumber)) {
            list.remove(Integer.valueOf(kuralNumber));
            added = false;
        } else {
            list.add(kuralNumber);
            added = true;
        }
        JSONArray arr = new JSONArray();
        for (int n : list) arr.put(n);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_BOOKMARKS, arr.toString()).commit();
        return added;
    }

    public static List<Kural> getBookmarkedKurals(Context context) {
        List<Integer> nums = getBookmarkedNumbers(context);
        List<Kural> out = new ArrayList<>();
        for (Kural k : KURALS) {
            if (nums.contains(k.number)) out.add(k);
        }
        return out;
    }

    private static List<Integer> getBookmarkedNumbers(Context context) {
        List<Integer> out = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_BOOKMARKS, "[]"));
            for (int i = 0; i < arr.length(); i++) out.add(arr.getInt(i));
        } catch (Exception ignored) {}
        return out;
    }
}
