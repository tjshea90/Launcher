package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/**
 * DS1 (Tj, 2026-12-11: two v0.9.30 audits, research/DS1_VERDICT_2026-12-11.md): source pins for the fixes in Android-only code. The behaviour is judged by the emulator gate and the tablet; these pins
 * keep each fix (and its ORDER, where it matters) from being edited away by accident.
 */
public class DS1WiringTest {
    private static String read(String rel) throws Exception {
        File f = new File("src/main/java/com/tj/launcher/" + rel);
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/" + rel);
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static int at(String s, String needle) { return at(s, needle, 0); }
    private static int at(String s, String needle, int from) { int i = s.indexOf(needle, from); assertTrue("missing in source: " + needle, i >= 0); return i; }

    /** The text from {@code signature} up to the next method at the same indentation. */
    private static String method(String s, String signature) {
        int a = at(s, signature);
        int end = s.length();
        for (String next : new String[] { "\n    private ", "\n    public ", "\n    static ", "\n    @Override", "\n    /**" }) {
            int b = s.indexOf(next, a + signature.length());
            if (b >= 0 && b < end) end = b;
        }
        return s.substring(a, end);
    }

    private static int count(String s, String needle) { int n = 0, i = -1; while ((i = s.indexOf(needle, i + 1)) >= 0) n++; return n; }

    @Test public void aRefusedPortDoesNotEndTheScan() throws Exception {
        String m = method(read("ShellHelper.java"), "static String ask(");
        assertFalse("L-03: the helper may sit on a later port of the range", m.contains("ConnectException) break"));
    }

    @Test public void statusTextIsNotFsyncedOnTheMainThread() throws Exception {
        String b = read("BatterySaverGuard.java");
        assertEquals("L-06: only the one-time unstick note (once ever, after an update) still commits", 1, count(b, "Features.setString(c, BatterySaverPolicy.LAST_KEY"));
        assertEquals("L-06", 4, count(b, "Features.setStringAsync(c, BatterySaverPolicy.LAST_KEY"));
        assertFalse("L-06", b.contains("Features.setInt(c, BatterySaverPolicy.HEALS_KEY"));
        assertFalse("L-06", read("RecentsFilter.java").contains("Features.setString(svc, STATUS_KEY"));
    }

    @Test public void theKeepOffRunsOnTheChangeThreadItself() throws Exception {
        String b = read("BatterySaverGuard.java");
        assertFalse("L-10", b.contains("tj-bs-keepoff"));
        at(method(b, "private static void onSettingChanged("), "switchOffForLock(app, \"something turned it on while the lock screen is up\", true)");
    }

    @Test public void showAllAndHideAllCommitOnce() throws Exception {
        String a = method(read("HiddenAppsActivity.java"), "private void setAll(");
        assertFalse("G2: no per-app commit", a.contains("HiddenApps.setShown("));
        assertEquals("G2: one call for the list", 1, count(a, "HiddenApps.setShownAll("));
        assertTrue("G2: the reload stays", a.contains("reloadLauncherIfPresent"));
        String h = method(read("HiddenApps.java"), "public static void setShownAll(");
        assertEquals("G2: one commit", 1, count(h, ".commit()"));
        assertTrue("G2: the same rule as setShown (DT1 H2: the pure fold, tested in AppVisibilityTest)", h.contains("AppVisibility.handSetAll(now, pkgs, shown"));
    }

    @Test public void theControlPageReadsTheLockLogOnce() throws Exception {
        assertEquals("G6", 1, count(read("ControlActivity.java"), "LockLog.tail(this, 8)"));
    }

    @Test public void markCustomCopiesOnlyOnAChange() throws Exception {
        String m = method(read("AppOrigin.java"), "public static void markCustom(");
        assertFalse("G7: no copy before the check", m.contains("get(c, \"custom\")"));
        assertTrue("G7: the early return", at(m, "return;", at(m, "contains(pkg)")) < at(m, "new HashSet<>(cuIn)"));
    }

    @Test public void everyPatchWatchReceiverIsGuarded() throws Exception {
        String m = method(read("TjAccessibilityService.java"), "private void startPatchWatch(");
        assertTrue("G11", m.contains("try { registerReceiver(wallpaperReceiver"));
        assertTrue("G11: the flag still comes after the registrations", at(m, "patchWatching = true") > at(m, "closeDialogsReceiver"));
    }

    @Test public void crashBreakerChangesAreOneCommitAndTrippedComesBeforeTheModeChange() throws Exception {
        String s = read("CrashGuard.java");
        String c = method(s, "public static void clearIfNewer(");
        assertEquals("G13b: one commit", 1, count(c, ".commit()"));
        assertFalse("G13b: clearTripped's separate commit is not used here", c.contains("clearTripped(app)"));
        assertTrue("G13b: the notification apply comes after the commit", at(c, "applyNotificationsAsync") > at(c, ".commit()"));
        assertTrue("AC1: still paused", c.contains("putBoolean(PAUSED_KEY, true)"));
        String r = method(s, "static void record(");
        assertEquals("G13b: one commit", 1, count(r, ".commit()"));
        assertTrue("v0.7.6: tripped is written before Mode.set", at(r, ".commit()") < at(r, "Mode.set(app, Mode.QUICKSTEP)"));
        assertTrue(at(r, "putBoolean(\"tripped\", true)") < at(r, ".commit()"));
    }

    @Test public void motionEvaluationStopsAtOnceWithoutAPeak() throws Exception {
        String m = method(read("MotionDetector.java"), "private Kind evaluate(");
        assertTrue("L-08", at(m, "if (peaks.isEmpty()) return Kind.NONE;") < at(m, "new ArrayList"));
    }
}
