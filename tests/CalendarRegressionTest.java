import com.jayakumartech.tamilrasiwidget.FestivalData;
import com.jayakumartech.tamilrasiwidget.Muhurtham2027Data;
import com.jayakumartech.tamilrasiwidget.SunMoonCalc;
import com.jayakumartech.tamilrasiwidget.TamilDateEngine;

import java.util.List;

/**
 * Standalone regression test suite for TamilDateEngine and FestivalData (zero external deps).
 */
public class CalendarRegressionTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void assertEq(String name, Object expected, Object actual) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + name + " | expected=" + expected + " | actual=" + actual);
        }
    }

    private static void assertTrue(String name, boolean cond) {
        if (cond) passed++;
        else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    public static void main(String[] args) {
        // 1. Tamil Date Engine 2027 key dates & all 12 month boundaries
        TamilDateEngine.TamilDate jan1 = TamilDateEngine.fromYmd(2027, 0, 1);
        assertTrue("2027-01-01 verified", jan1.verified);
        assertEq("2027-01-01 month", "மார்கழி", jan1.monthTa);
        assertEq("2027-01-01 day", 17, jan1.day);
        assertEq("2027-01-01 TV year", 2057, jan1.thiruvalluvarYear);

        TamilDateEngine.TamilDate pongal = TamilDateEngine.fromYmd(2027, 0, 15);
        assertEq("2027-01-15 Thai 1", "தை 1", pongal.formatCompact(false, false));
        assertEq("2027-01-15 TV year", 2058, pongal.thiruvalluvarYear);

        TamilDateEngine.TamilDate masi1 = TamilDateEngine.fromYmd(2027, 1, 13);
        assertEq("2027-02-13 Maasi 1", "மாசி 1", masi1.formatCompact(false, false));

        TamilDateEngine.TamilDate panguni1 = TamilDateEngine.fromYmd(2027, 2, 15);
        assertEq("2027-03-15 Panguni 1", "பங்குனி 1", panguni1.formatCompact(false, false));

        TamilDateEngine.TamilDate puthandu = TamilDateEngine.fromYmd(2027, 3, 14);
        assertEq("2027-04-14 Chithirai 1", "சித்திரை 1", puthandu.formatCompact(false, false));
        assertEq("2027-04-14 Tamil year Plavanga", "பிலவங்க", puthandu.tamilYearTa);

        TamilDateEngine.TamilDate vaikasi1 = TamilDateEngine.fromYmd(2027, 4, 15);
        assertEq("2027-05-15 Vaikasi 1", "வைகாசி 1", vaikasi1.formatCompact(false, false));

        TamilDateEngine.TamilDate aani1 = TamilDateEngine.fromYmd(2027, 5, 16);
        assertEq("2027-06-16 Aani 1", "ஆனி 1", aani1.formatCompact(false, false));

        TamilDateEngine.TamilDate aadi1 = TamilDateEngine.fromYmd(2027, 6, 17);
        assertEq("2027-07-17 Aadi 1", "ஆடி 1", aadi1.formatCompact(false, false));

        // KEY TEST: 03 Aug 2027 = Aadi 18 (Aadi Perukku)
        TamilDateEngine.TamilDate aadi18 = TamilDateEngine.fromYmd(2027, 7, 3);
        assertEq("2027-08-03 Aadi 18", "ஆடி 18", aadi18.formatCompact(false, false));

        TamilDateEngine.TamilDate avani1 = TamilDateEngine.fromYmd(2027, 7, 17);
        assertEq("2027-08-17 Avani 1", "ஆவணி 1", avani1.formatCompact(false, false));

        TamilDateEngine.TamilDate pur1 = TamilDateEngine.fromYmd(2027, 8, 17);
        assertEq("2027-09-17 Purattasi 1", "புரட்டாசி 1", pur1.formatCompact(false, false));

        TamilDateEngine.TamilDate aip1 = TamilDateEngine.fromYmd(2027, 9, 18);
        assertEq("2027-10-18 Aippasi 1", "ஐப்பசி 1", aip1.formatCompact(false, false));

        TamilDateEngine.TamilDate kar1 = TamilDateEngine.fromYmd(2027, 10, 17);
        assertEq("2027-11-17 Karthigai 1", "கார்த்திகை 1", kar1.formatCompact(false, false));

        TamilDateEngine.TamilDate mar1 = TamilDateEngine.fromYmd(2027, 11, 16);
        assertEq("2027-12-16 Margazhi 1", "மார்கழி 1", mar1.formatCompact(false, false));

        // 2. Unsupported years must NOT silently repeat 2027
        TamilDateEngine.TamilDate y2029 = TamilDateEngine.fromYmd(2029, 0, 15);
        assertTrue("2029 is unverified", !y2029.verified);

        // 3. Tamil numerals
        assertEq("Tamil numerals 18", "௧௮", TamilDateEngine.toTamilNumerals(18));

        // 4. All 4 corrected 2027 festival dates + existing correct dates
        assertTrue("Aadi Perukku 03 Aug 2027", containsTitle(FestivalData.getEventsForDate(2027, 7, 3), "ஆடிப் பெருக்கு"));
        assertTrue("Aadi Perukku NOT 17 Aug 2027", !containsTitle(FestivalData.getEventsForDate(2027, 7, 17), "ஆடிப் பெருக்கு"));
        assertTrue("Ayutha Pooja TN holiday 08 Oct 2027", containsTitle(FestivalData.getEventsForDate(2027, 9, 8), "ஆயுத பூஜை"));
        assertTrue("Vijayadashami 09 Oct 2027", containsTitle(FestivalData.getEventsForDate(2027, 9, 9), "விஜயதசமி"));
        assertTrue("Deepavali 28 Oct 2027", containsTitle(FestivalData.getEventsForDate(2027, 9, 28), "தீபாவளி"));
        assertTrue("Deepavali NOT 29 Oct 2027", !containsTitle(FestivalData.getEventsForDate(2027, 9, 29), "தீபாவளி"));
        assertTrue("Pongal 15 Jan 2027 preserved", containsTitle(FestivalData.getEventsForDate(2027, 0, 15), "தைப் பொங்கல்"));
        assertTrue("Thaipusam 22 Jan 2027 preserved", containsTitle(FestivalData.getEventsForDate(2027, 0, 22), "தைப்பூசம்"));

        // 5. Multi-event support (14 Apr 2027 has Tamil New Year + Ambedkar Jayanti)
        assertEq("2027-04-14 has 2 events", 2, FestivalData.getEventsForDate(2027, 3, 14).size());
        assertEq("2027-08-15 has 2 events", 2, FestivalData.getEventsForDate(2027, 7, 15).size());

        // 6. Strict year separation: NO 2028 records in getAllEvents2027()
        List<FestivalData.EventItem> list2027 = FestivalData.getAllEvents2027("all");
        boolean any2028 = false;
        for (FestivalData.EventItem e : list2027) {
            if (e.year != 2027) any2028 = true;
        }
        assertTrue("getAllEvents2027 contains NO 2028 records", !any2028);

        // 7. 2028 per-date lookup still works
        assertTrue("2028 Pongal lookup works", containsTitle(FestivalData.getEventsForDate(2028, 0, 15), "தைப் பொங்கல்"));

        // 8. Check Muhurtham single source sanity (exact Nithra Calendar 2027 dataset)
        assertEq("2027 Muhurtham total = 93", 93, Muhurtham2027Data.getTotalYearCount());
        assertEq("2027 Valarpirai count = 57", 57, Muhurtham2027Data.getTotalValarCount());
        assertEq("2027 Theipirai count = 36", 36, Muhurtham2027Data.getTotalTheiCount());
        assertTrue("04 Jan 2027 IS Muhurtham", FestivalData.isMuhurthamDay(2027, 0, 4));
        assertTrue("20 Jan 2027 IS Muhurtham", FestivalData.isMuhurthamDay(2027, 0, 20));
        assertTrue("16 Aug 2027 IS Muhurtham", FestivalData.isMuhurthamDay(2027, 7, 16));
        assertTrue("17 Sep 2027 IS Muhurtham", FestivalData.isMuhurthamDay(2027, 8, 17));
        assertTrue("28 Oct 2027 IS Muhurtham", FestivalData.isMuhurthamDay(2027, 9, 28));
        assertTrue("16 Dec 2027 IS Muhurtham", FestivalData.isMuhurthamDay(2027, 11, 16));
        assertTrue("10 Dec 2027 IS Muhurtham", FestivalData.isMuhurthamDay(2027, 11, 10));
        assertTrue("05 Dec 2027 NOT Muhurtham", !FestivalData.isMuhurthamDay(2027, 11, 5));
        for (int m = 0; m < 12; m++) {
            assertTrue("Month " + m + " fits in 6x2 widget (<=12)", Muhurtham2027Data.getMonth(m).getTotal() <= 12);
        }

        // 9. Check real astronomical engine (SunMoonCalc)
        assertTrue("2024 leap year", SunMoonCalc.isLeapYear(2024));
        assertTrue("2027 not leap year", !SunMoonCalc.isLeapYear(2027));
        assertTrue("2028 leap year", SunMoonCalc.isLeapYear(2028));
        SunMoonCalc.AstroDay jan15 = SunMoonCalc.compute(2027, 0, 15, SunMoonCalc.CITIES[0]);
        assertTrue("Chennai Jan 15 sunrise around 6:35 AM", jan15.sunrise12.startsWith("6:3"));
        assertTrue("Chennai Jan 15 sunset around 6:01 PM", jan15.sunset12.startsWith("6:0"));
        SunMoonCalc.AstroDay apr20 = SunMoonCalc.compute(2027, 3, 20, SunMoonCalc.CITIES[0]);
        assertEq("Apr 20 2027 is Pournami (idx 14)", 14, apr20.tithiIdx);
        SunMoonCalc.AstroDay aug02 = SunMoonCalc.compute(2027, 7, 2, SunMoonCalc.CITIES[0]);
        assertEq("Aug 02 2027 is Amavasai (idx 29)", 29, aug02.tithiIdx);

        System.out.println("RESULTS: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    private static boolean containsTitle(List<FestivalData.EventItem> list, String sub) {
        for (FestivalData.EventItem e : list) {
            if (e.title.contains(sub)) return true;
        }
        return false;
    }
}
