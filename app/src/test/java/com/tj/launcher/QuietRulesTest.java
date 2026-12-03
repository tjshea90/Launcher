package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

/** DL1: quiet while unlocked. The rule is a truth table; the full values are pinned to the service's own XML; every doubt means FULL. */
public class QuietRulesTest {
    private static QuietRules.Facts ok() {
        QuietRules.Facts f = new QuietRules.Facts();
        f.switchOn = true; f.quickstepMode = true; f.screenOn = true;
        return f;   // keyguard not locked, no lock cycle, no handshake, no fail-open, no pause, usage fine, nothing holds it
    }

    @Test public void allQuietConditionsTogetherMeanQuiet() { assertTrue(QuietRules.wanted(ok())); assertEquals("", QuietRules.why(ok())); }

    @Test public void eachConditionAloneKeepsItFullAndSaysWhy() {
        QuietRules.Facts f = ok(); f.switchOn = false; assertEquals("switch off", QuietRules.why(f));
        f = ok(); f.automationOff = true; assertEquals("automation paused", QuietRules.why(f));
        f = ok(); f.failOpen = true; assertEquals("fail-open window", QuietRules.why(f));
        f = ok(); f.screenOn = false; assertEquals("screen off", QuietRules.why(f));
        f = ok(); f.keyguardLocked = true; assertEquals("lock screen", QuietRules.why(f));
        f = ok(); f.quickstepMode = false; assertEquals("custom launcher", QuietRules.why(f));
        f = ok(); f.lockCycleOpen = true; assertEquals("lock cycle still open", QuietRules.why(f));
        f = ok(); f.handshakeArmed = true; assertEquals("unlock handshake armed", QuietRules.why(f));
        f = ok(); f.usageMissing = true; assertTrue(QuietRules.why(f).startsWith("usage access missing"));
        f = ok(); f.holdLeftMs = 1234; assertEquals("settling (1234 ms left)", QuietRules.why(f));
    }

    @Test public void everyCombinationOfTheNineFlagsIsQuietOnlyWhenNoneOfThemKeepsItFull() {
        for (int m = 0; m < (1 << 9); m++) {
            QuietRules.Facts f = new QuietRules.Facts();
            f.switchOn = (m & 1) != 0; f.quickstepMode = (m & 2) != 0; f.screenOn = (m & 4) != 0;
            f.keyguardLocked = (m & 8) != 0; f.lockCycleOpen = (m & 16) != 0; f.handshakeArmed = (m & 32) != 0;
            f.failOpen = (m & 64) != 0; f.automationOff = (m & 128) != 0; f.usageMissing = (m & 256) != 0;
            boolean allGood = f.switchOn && f.quickstepMode && f.screenOn && !f.keyguardLocked && !f.lockCycleOpen && !f.handshakeArmed && !f.failOpen && !f.automationOff && !f.usageMissing;
            assertEquals("mask " + m, allGood, QuietRules.wanted(f));
            assertEquals("mask " + m, allGood, QuietRules.why(f).isEmpty());
            f.holdLeftMs = 1;
            assertFalse("a hold always keeps it full (mask " + m + ")", QuietRules.wanted(f));
        }
    }

    @Test public void theCustomLauncherAndTheLockScreenNeverGoQuiet() {
        QuietRules.Facts f = ok(); f.quickstepMode = false; assertFalse(QuietRules.wanted(f));
        f = ok(); f.keyguardLocked = true; assertFalse(QuietRules.wanted(f));
        f = ok(); f.screenOn = false; assertFalse(QuietRules.wanted(f));
    }

    @Test public void onlyTheReasonsThatPassByThemselvesAreLookedAtAgain() {
        QuietRules.Facts f = ok(); f.lockCycleOpen = true; assertTrue(QuietRules.passesBySelf(f));
        f = ok(); f.handshakeArmed = true; assertTrue(QuietRules.passesBySelf(f));
        f = ok(); f.holdLeftMs = 900; assertTrue(QuietRules.passesBySelf(f));
        f = ok(); f.usageMissing = true; f.holdLeftMs = 900; assertFalse("usage access is steady: no looks", QuietRules.passesBySelf(f));
        f = ok(); f.keyguardLocked = true; f.holdLeftMs = 900; assertFalse(QuietRules.passesBySelf(f));
        f = ok(); f.switchOn = false; f.lockCycleOpen = true; assertFalse(QuietRules.passesBySelf(f));
        f = ok(); f.quickstepMode = false; f.holdLeftMs = 900; assertFalse(QuietRules.passesBySelf(f));
        assertFalse("nothing keeps it full: nothing to look at again", QuietRules.passesBySelf(ok()));
        assertEquals(5, QuietRules.RETRY_MAX); assertEquals(2_000L, QuietRules.RETRY_MS);
    }

    @Test public void theHoldLengthensButNeverShortens() {
        assertEquals(15_000, QuietRules.holdUntil(10_000, 9_000, 6_000));
        assertEquals(20_000, QuietRules.holdUntil(20_000, 9_000, 6_000));
        assertEquals(9_000, QuietRules.holdUntil(0, 9_000, 0));
        assertEquals(9_000, QuietRules.holdUntil(0, 9_000, -5));
    }

    @Test public void theHoldLeftIsZeroWhenOverOrWhenTheClockIsNonsense() {
        assertEquals(500, QuietRules.holdLeft(10_000, 9_500));
        assertEquals(0, QuietRules.holdLeft(10_000, 10_000));
        assertEquals(0, QuietRules.holdLeft(10_000, 12_000));
        assertEquals("a hold of an hour is not a hold (uptime went backwards)", 0, QuietRules.holdLeft(3_600_000, 0));
    }

    @Test public void lookingAgainIsNeverSoonerThan250msAndPastTheHold() {
        assertEquals(250, QuietRules.lookAgainInMs(0));
        assertEquals(250, QuietRules.lookAgainInMs(100));
        assertEquals(5_050, QuietRules.lookAgainInMs(5_000));
    }

    @Test public void theKeyReasonsThatNeedEvents() {
        assertTrue(QuietRules.keyWakes("homekey")); assertTrue(QuietRules.keyWakes("recentapps")); assertTrue(QuietRules.keyWakes("assist")); assertTrue(QuietRules.keyWakes("globalactions"));
        assertFalse(QuietRules.keyWakes(null)); assertFalse(QuietRules.keyWakes("")); assertFalse(QuietRules.keyWakes("lock"));
    }

    @Test public void theReadBackComparesWhatTheSystemHoldsWithWhatWasAsked() {
        assertTrue(QuietRules.readBackOk(true, 0, 0));
        assertFalse(QuietRules.readBackOk(true, QuietRules.FULL_EVENT_TYPES, QuietRules.FULL_FEEDBACK));
        assertFalse(QuietRules.readBackOk(true, 0, 16));
        assertTrue(QuietRules.readBackOk(false, QuietRules.FULL_EVENT_TYPES, QuietRules.FULL_FEEDBACK));
        assertFalse(QuietRules.readBackOk(false, 0, 0));
        assertFalse(QuietRules.readBackOk(false, QuietRules.FULL_EVENT_TYPES, 0));
    }

    @Test public void theDefaultIsOnInTheReleaseAndOffInADebugBuild() {
        assertTrue(QuietRules.defaultOn(false)); assertFalse(QuietRules.defaultOn(true));
        assertEquals("quiet_unlocked", QuietRules.KEY);
    }

    /** The full values the service puts back are the ones its XML declares: a change of the XML that forgets this class fails here, not on the tablet. */
    @Test public void theFullValuesAreThoseOfTheServiceXml() throws Exception {
        File f = new File("src/main/res/xml/tj_accessibility.xml");
        if (!f.exists()) f = new File("app/src/main/res/xml/tj_accessibility.xml");
        assertTrue("tj_accessibility.xml not found from " + new File(".").getAbsolutePath(), f.exists());
        String x = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).replaceAll("(?s)<!--.*?-->", "");
        Map<String, Integer> events = new HashMap<>();
        events.put("typeViewClicked", 1); events.put("typeWindowStateChanged", 32); events.put("typeNotificationStateChanged", 64);
        events.put("typeWindowContentChanged", 2048); events.put("typeWindowsChanged", 4194304);
        String ev = attr(x, "accessibilityEventTypes");
        int mask = 0;
        for (String t : ev.split("\\|")) { Integer v = events.get(t.trim()); assertTrue("unknown event type token " + t + ": add it to QuietRules.FULL_EVENT_TYPES and to this test", v != null); mask |= v; }
        assertEquals(mask, QuietRules.FULL_EVENT_TYPES);
        assertEquals("feedbackGeneric", attr(x, "accessibilityFeedbackType"));
        assertEquals(16, QuietRules.FULL_FEEDBACK);
    }

    private static String attr(String xml, String name) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("android:" + name + "=\"([^\"]*)\"").matcher(xml);
        assertTrue("attribute " + name + " missing", m.find());
        return m.group(1);
    }

    @Test public void theReportLineSaysWhatItDid() {
        String s = QuietRules.reportLine(true, false, "settling (900 ms left)", 90_000, 10_000, 4, 5, 0, 3, 1);
        assertTrue(s, s.startsWith("Quiet while unlocked: on, now full (settling (900 ms left))"));
        assertTrue(s, s.contains("quiet 90 s of 100 s (90 %)"));
        assertTrue(s, s.contains("4 entries, 5 wakes, 0 read-back repairs, remembered-app lookups 3 (1 failed)"));
        assertTrue(QuietRules.reportLine(false, true, "", 0, 0, 0, 0, 0, 0, 0).contains("off, now QUIET"));
    }
}
