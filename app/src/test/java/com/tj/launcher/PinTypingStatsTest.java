package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** DM1b: the counters behind the report line "PIN typing". */
public class PinTypingStatsTest {
    @Test public void noClickSaysSoAndStillReportsTheFilter() {
        String s = new PinTypingStats().line(true);
        assertTrue(s, s.startsWith("PIN typing (DM1b): no key click seen with the PIN pad up yet"));
        assertTrue(s, s.contains("input filter ON"));
        assertTrue(new PinTypingStats().line(false).contains("input filter off"));
    }

    @Test public void theLowestClockIsJudgedAgainstTheLowestOneTheCpuHas() {
        assertTrue(PinTypingStats.atLowest(500_000, 500_000));
        assertTrue(PinTypingStats.atLowest(540_000, 500_000));
        assertFalse(PinTypingStats.atLowest(1_000_000, 500_000));
        assertFalse("unreadable is never lowest", PinTypingStats.atLowest(-1, 500_000));
        assertFalse(PinTypingStats.atLowest(500_000, -1));
        assertFalse(PinTypingStats.atLowest(0, 0));
    }

    @Test public void clicksCountAgeLateAndTheClock() {
        PinTypingStats p = new PinTypingStats();
        p.onClick(1_000, 1_010, 500_000, 500_000);     // age 10, lowest clock
        p.onClick(2_000, 2_250, 1_500_000, 500_000);   // age 250: late
        p.onClick(3_000, 2_990, -1, 500_000);          // clock unreadable, negative age counts as 0
        String s = p.line(false);
        assertTrue(s, s.contains("3 key clicks; event age avg 86 ms, max 250 ms, 1 later than 100 ms"));
        assertTrue(s, s.contains("lowest in 1 of 2 (500-1500 MHz seen), 1 unreadable"));
        assertTrue(s, s.contains("our calls into SystemUI around a tap (running at it 0, started within 150 ms after 0): 0"));
    }

    @Test public void aCallThatStartsWithinTheWindowAfterAClickCounts() {
        PinTypingStats p = new PinTypingStats();
        p.onClick(10_000, 10_005, 1_000_000, 500_000);
        p.onCall(PinTypingStats.PAD, 10_040, 10_070);        // 40 ms after: counts (30 ms)
        p.onCall(PinTypingStats.PENCIL, 10_150, 10_320);     // exactly 150 ms after: counts (170 ms)
        p.onCall(PinTypingStats.SCAN, 10_151, 10_160);       // 151 ms after: does not
        p.onCall(PinTypingStats.PAD, 9_000, 9_010);          // before the click and over before it: does not (and is not "running at it" either)
        String s = p.line(false);
        assertTrue(s, s.contains("started within 150 ms after 2): 2 (pad checks 1, pencil searches 1, power-menu scans 0; 200 ms in all, longest 170 ms)"));
    }

    @Test public void aCallStillRunningWhenTheFingerCameDownCountsAsOverlapped() {
        PinTypingStats p = new PinTypingStats();
        p.onCall(PinTypingStats.SCAN, 4_900, 5_060);         // the main thread was inside a scan when the tap happened at 5000, so the click is handled after it
        p.onClick(5_000, 5_061, 500_000, 500_000);
        String s = p.line(true);
        assertTrue(s, s.contains("running at it 1, started within 150 ms after 0): 1 (pad checks 0, pencil searches 0, power-menu scans 1; 160 ms in all, longest 160 ms)"));
    }

    @Test public void aUnknownKindOfCallIsIgnored() {
        PinTypingStats p = new PinTypingStats();
        p.onClick(100, 101, 1, 1);
        p.onCall(7, 110, 120);
        p.onCall(-1, 110, 120);
        assertTrue(p.line(false), p.line(false).contains(": 0"));
    }
}
