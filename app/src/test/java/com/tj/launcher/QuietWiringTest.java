package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/**
 * DL1: source pins for the places where "quiet while unlocked" is wired into the service. The behaviour is judged by the emulator section qu and by the tablet; these pins only keep the ORDER that matters
 * (full before anything else at the screen off, before the early return at a key, before the guests at a connect) and the absence of polling from being edited away by accident.
 */
public class QuietWiringTest {
    private static String read(String rel) throws Exception {
        File f = new File("src/main/java/com/tj/launcher/" + rel);
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/" + rel);
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static int at(String s, String needle) { int i = s.indexOf(needle); assertTrue("missing in source: " + needle, i >= 0); return i; }

    private static int count(String s, String needle) { int n = 0, i = 0; while ((i = s.indexOf(needle, i)) >= 0) { n++; i += needle.length(); } return n; }

    @Test public void theScreenOffKeepsTheAnimationSyncFirstThenIsFullBeforeThePatchAndLockWork() throws Exception {
        String s = read("TjAccessibilityService.java");
        int sync = at(s, "AnimationSpeedup.onScreenOff(getApplicationContext())"), hold = at(s, "quietHold(\"screen off\"");
        assertTrue("review of DL1: the animation restore (BF1) stays the first work of the screen-off broadcast; the quiet hold with its usage query comes right after it", sync < hold);
        assertTrue("... and before the patch window and the lock-screen preparation of the same broadcast", hold < at(s, "handler.post(layerRefresh);   // BE1"));
        assertTrue(at(s, "quietHold(\"screen on\"") > 0);
        assertTrue(at(s, "quietHold(\"unlocked\"") > 0);
    }

    @Test public void theHomeAndRecentsKeysWakeBeforeTheEarlyReturn() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertTrue(at(s, "QuietRules.keyWakes(reason)") < at(s, "if (\"recentapps\".equals(reason) || \"globalactions\".equals(reason)) return;"));
    }

    @Test public void aConnectPutsTheFullValuesBeforeTheGuestsStart() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertTrue(at(s, "quietHold(\"connected\"") < at(s, "try { warmUp(); }"));
        assertTrue(at(s, "quietHold(\"connected\"") < at(s, "try { startLockNumber(); }"));
    }

    @Test public void aModeChangeIsFullInsideTheListenerBeforeAnyPostedWork() throws Exception {
        String s = read("TjAccessibilityService.java");
        int listener = at(s, "public void onSharedPreferenceChanged(android.content.SharedPreferences sp, String key)");
        int hold = at(s, "quietHold(\"mode changed\"");
        int posted = at(s, "handler.post(layerRefresh); handler.post(lockEval); }");
        assertTrue(listener < hold && hold < posted);
    }

    @Test public void nothingPollsAndTheLookIsStoppedWhenTheServiceGoes() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertEquals("the look is re-posted in exactly two places: after a hold and for a reason that passes by itself (bounded by RETRY_MAX)", 2, count(s, "handler.postDelayed(quietLook"));
        assertTrue(at(s, "QuietRules.RETRY_MAX") > 0);
        assertTrue("stopped in evaluate, unbind and destroy", count(s, "handler.removeCallbacks(quietLook)") >= 3);
    }

    @Test public void theQuietValuesAreOnlyEverSetThroughOneMethod() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertEquals("setServiceInfo is called by the key filter and by quietSet only", 2, count(s, "setServiceInfo(info)"));
        assertEquals(1, count(s, "info.eventTypes = ev; info.feedbackType = fb;"));
        assertEquals("the fail-open reading of every doubt: an exception in the evaluation leaves the service via quietLeave", 1, count(s, "quietLeave(\"an exception\")"));
    }

    @Test public void theReportAndTheSwitchAreWired() throws Exception {
        assertTrue(read("ReportState.java").contains("s.quietLine()"));
        assertTrue(read("ControlActivity.java").contains("QuietRules.KEY"));
        assertTrue("the remembered app is brought up to date from the usage events when a quiet stretch ends", read("TjAccessibilityService.java").contains("ResumeTarget.foldQuiet("));
    }
}
