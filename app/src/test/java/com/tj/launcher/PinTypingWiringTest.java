package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/** DM1b / DM1c: source pins for where the PIN-typing counters and the quiet PIN entry rules are wired into the service (the behaviour itself: EventNoiseTest, PinTypingStatsTest, the emulator gate). */
public class PinTypingWiringTest {
    private static String service() throws Exception {
        File f = new File("src/main/java/com/tj/launcher/TjAccessibilityService.java");
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/TjAccessibilityService.java");
        assertTrue("TjAccessibilityService.java not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static int at(String s, String needle) { int i = s.indexOf(needle); assertTrue("missing in source: " + needle, i >= 0); return i; }

    private static int count(String s, String needle) { int n = 0, i = 0; while ((i = s.indexOf(needle, i)) >= 0) { n++; i += needle.length(); } return n; }

    @Test public void theClickIsCountedBeforeAnyOtherWorkOfTheEvent() throws Exception {
        String s = service();
        int click = at(s, "pinStatsClick(event);"), diag = at(s, "try { diagEvent(event); }");
        assertTrue("the age of the click is what it was when the thread got to it: counted before the event's own work", click < diag);
        assertEquals("one call site (the definition is a different text)", 1, count(s, "pinStatsClick(event);"));
    }

    @Test public void aKeyClickOfThePadStartsNoPadConfirmation() throws Exception {
        String s = service();
        int rule = at(s, "EventNoise.padConfirmOnEvent("), update = at(s, "scheduleLockUpdate();   // DM1c");
        assertTrue("the rule decides whether scheduleLockUpdate runs for the event", rule < update);
        assertEquals("the per-event path asks the rule once (the other scheduleLockUpdate call is the follow-up of a window burst, not a click)", 1, count(s, "EventNoise.padConfirmOnEvent("));
    }

    @Test public void everyCallIntoSystemUiTheReportTalksAboutIsTimed() throws Exception {
        String s = service();
        assertEquals(1, count(s, "pinStats.onCall(PinTypingStats.PAD"));
        assertEquals(1, count(s, "pinStats.onCall(PinTypingStats.PENCIL"));
        assertEquals(1, count(s, "pinStats.onCall(PinTypingStats.SCAN"));
        int pencil = at(s, "pinStats.onCall(PinTypingStats.PENCIL");
        assertTrue("the pencil call is timed inside findPencil (review: penSearched is also true for the one-node refresh)", pencil > at(s, "private Rect findPencil(boolean allowFull)") && pencil < at(s, "private Rect findPencilFull()"));
        assertTrue("... next to the whole-tree search's own counter, so a one-node refresh is never counted as a search", s.indexOf("penFull++", pencil) - pencil < 120);
        assertTrue("... and not in updatePencil any more", !s.contains("if (penSearched) pinStats.onCall"));
    }

    @Test public void theReportLineAndTheFilterFlagAreWired() throws Exception {
        String s = service();
        assertTrue(s.contains("pinStats.line(keyFilter)"));
        assertEquals("keyFilter follows the system's flag (read) ...", 1, count(s, "keyFilter = has ? PinTypingStats.FILTER_ON : PinTypingStats.FILTER_OFF;"));
        assertEquals("... and what was asked (set)", 1, count(s, "keyFilter = want ? PinTypingStats.FILTER_ON : PinTypingStats.FILTER_OFF;"));
        assertEquals("the counters start over when the helper connects (the report's other numbers do)", 1, count(s, "pinStats.reset();"));
        assertTrue("... before the key filter is read again", at(s, "pinStats.reset();") < at(s, "try { updateKeyFilter(); }"));
    }
}
