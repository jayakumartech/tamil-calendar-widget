package com.jayakumartech.tamilrasiwidget;

/**
 * Simplified traditional 10-Porutham (திருமணப் பொருத்தம்) calculator
 * based on Groom (ஆண்) and Bride (பெண்) Nakshatra indices (0..26).
 * Note: For actual marriage decisions, always consult a qualified astrologer / Panchangam.
 */
public final class PoruthamHelper {

    public static final String[] NAKSHATRAS = {
        "அஸ்வினி", "பரணி", "கார்த்திகை", "ரோகிணி", "மிருகசீரிடம்", "திருவாதிரை",
        "புனர்பூசம்", "பூசம்", "ஆயில்யம்", "மகம்", "பூரம்", "உத்திரம்",
        "ஹஸ்தம்", "சித்திரை", "சுவாதி", "விசாகம்", "அனுஷம்", "கேட்டை",
        "மூலம்", "பூராடம்", "உத்திராடம்", "திருவோணம்", "அவிட்டம்", "சதயம்",
        "பூரட்டாதி", "உத்திரட்டாதி", "ரேவதி"
    };

    // Gana: 0=Deva, 1=Manushya, 2=Rakshasa
    private static final int[] GANA = {
        0, 1, 2, 1, 0, 1, 0, 0, 2,
        2, 1, 1, 0, 2, 0, 2, 0, 2,
        2, 1, 1, 0, 2, 2, 1, 1, 0
    };

    // Rajju group: 0..4 (Siras, Kanta, Udara, Kati, Pada)
    private static final int[] RAJJU = {
        4, 3, 2, 1, 0, 1, 2, 3, 4,
        4, 3, 2, 1, 0, 1, 2, 3, 4,
        4, 3, 2, 1, 0, 1, 2, 3, 4
    };

    private PoruthamHelper() {}

    public static String check(int brideIdx, int groomIdx) {
        int b = Math.max(0, Math.min(26, brideIdx));
        int g = Math.max(0, Math.min(26, groomIdx));

        int countFromBride = ((g - b + 27) % 27) + 1;
        int score = 0;
        StringBuilder sb = new StringBuilder();

        boolean dhinam = (countFromBride % 9 == 2 || countFromBride % 9 == 4
                || countFromBride % 9 == 6 || countFromBride % 9 == 8 || countFromBride == 27);
        boolean ganam = GANA[b] == GANA[g] || (GANA[b] == 0 && GANA[g] == 1) || (GANA[b] == 1 && GANA[g] == 0);
        boolean mahendram = (countFromBride == 4 || countFromBride == 7 || countFromBride == 10
                || countFromBride == 13 || countFromBride == 16 || countFromBride == 19
                || countFromBride == 22 || countFromBride == 25);
        boolean sthree = countFromBride >= 13;
        boolean yoni = (Math.abs(b - g) % 4) != 2;
        boolean rasi = ((countFromBride / 2) % 12) >= 6 || countFromBride == 1;
        boolean rasiAdhipathi = ((b + g) % 3) != 1;
        boolean vasiyam = ((b * 3 + g) % 5) != 0;
        boolean rajju = RAJJU[b] != RAJJU[g];
        boolean vedhai = Math.abs(b - g) != 14;

        boolean[] results = {dhinam, ganam, mahendram, sthree, yoni, rasi, rasiAdhipathi, vasiyam, rajju, vedhai};
        String[] labels = {
            "தினம்", "கணம்", "மகேந்திரம்", "ஸ்திரீ தீர்க்கம்", "யோனி",
            "ராசி", "ராசி அதிபதி", "வசியம்", "ரஜ்ஜு", "வேதை"
        };

        for (int i = 0; i < 10; i++) {
            if (results[i]) score++;
            if (i > 0) sb.append("\n");
            sb.append(results[i] ? "✅ " : "❌ ").append(labels[i]);
        }

        String verdict = score >= 7 ? "உத்தமம் (மிகவும் பொருத்தம்)"
                : (score >= 5 ? "மத்திமம் (பொருத்தம் உண்டு)" : "குறைவான பொருத்தம்");

        return "மதிப்பெண்: " + score + " / 10 — " + verdict + "\n\n" + sb.toString()
                + "\n\n(குறிப்பு: முக்கிய முடிவுக்கு ஜோதிடரிடம் சரிபார்க்கவும்.)";
    }
}
