package com.tj.launcher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/**
 * DR1 (Tj, 2026-12-11: the Gemini review and the second v0.9.29 review, research/DR1_VERDICT_2026-12-11.md): source pins for the fixes that live in Android-only code (the accessibility service, the picker
 * guard, the application). The behaviour is judged by the emulator gate and the tablet; these pins keep the ORDER and the thread of each fix from being edited away by accident. The pure part (chunking) is
 * tested for real in ShellProtocolTest.
 */
public class DR1WiringTest {
    private static String read(String rel) throws Exception {
        File f = new File("src/main/java/com/tj/launcher/" + rel);
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/" + rel);
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static int at(String s, String needle) { return at(s, needle, 0); }
    private static int at(String s, String needle, int from) { int i = s.indexOf(needle, from); assertTrue("missing in source: " + needle, i >= 0); return i; }

    /** The text of the method that starts at {@code signature} (up to the next method at the same indentation). */
    private static String method(String s, String signature) {
        int a = at(s, signature);
        int b = s.indexOf("\n    private ", a + signature.length());
        int c = s.indexOf("\n    @Override", a + signature.length());
        int end = b < 0 ? s.length() : b;
        if (c >= 0 && c < end) end = c;
        return s.substring(a, end);
    }

    @Test public void forceStopIsChunkedLikeTaskRemoval() throws Exception {
        String s = read("ShellHelper.java");
        assertTrue("G-F1: forceStop goes through the chunked sender", s.contains("forceStop(Collection<String> pkgs) { return sendInChunks(\"FORCESTOP\", pkgs); }"));
        assertTrue(s.contains("removeTasks(Collection<Integer> ids) { return sendInChunks(\"RMTASKS\", ids); }"));
        assertTrue("code review: de-duplicated before chunking (the helper drops a repeat only within a line)", s.contains("ShellProtocol.chunkLines(verb, new java.util.LinkedHashSet<Object>(items), ShellProtocol.MAX_PACKAGES)"));
        assertFalse("no single unbounded FORCESTOP line any more", s.contains("TextUtils.join(\" \", pkgs)"));
    }

    @Test public void thePickerCoverComesBeforeTheReportDumpAndNothingThereCommits() throws Exception {
        String s = read("PickerGuard.java");
        String run = method(s, "private void run() {");
        assertTrue("G-F4: show / remove first, then the dump", at(run, "if (b != null) show(b); else remove(") < at(run, "dump(root, b != null)"));
        assertFalse("G-F4: the picker's status lines are written with apply(), never commit() on the main thread", s.contains("Features.setString(svc,"));
    }

    @Test public void theStrayHomeIsSentBackWithoutAFsyncFirst() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertFalse("S-F11: no commit() of the stray-home time", s.contains("Features.setString(this, StrayHomeGuard.LAST_KEY"));
        int w = at(s, "Features.setStringAsync(this, StrayHomeGuard.LAST_KEY");
        assertTrue("... and it still comes before the Home press it describes", w < at(s, "performGlobalAction(GLOBAL_ACTION_HOME);   // the router answers with our Launcher", w));
    }

    @Test public void theLockRadioGapIsDecidedOnTheMainThread() throws Exception {
        String m = method(read("TjAccessibilityService.java"), "private void lockRadiosCheck(String why) {");
        int post = at(m, "handler.post(new Runnable()");
        assertTrue("G-F7: retryDelayMs is read where lqLastWrite / lqWrites are written (inside the main-thread post)", at(m, "LockQuiet.retryDelayMs(") > post);
        assertTrue("... after the live-instance / locked / switch / automation re-check", at(m, "if (instance != TjAccessibilityService.this || !keyguardLockedFast() || !LockQuiet.enabled(app) || CrashGuard.automationOff(app)) return;", post) < at(m, "LockQuiet.retryDelayMs("));
        assertTrue(at(m, "lqLastWrite = now; lqWrites++;") > at(m, "LockQuiet.retryDelayMs("));
    }

    @Test public void onlyTheLiveServiceKeepsTheMotionSensorOn() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertTrue("G-F6: a stale call after unbind can only switch the sensor off", method(s, "private void updateMotion() {").contains("boolean want = instance == this && interactive"));
        int d0 = at(s, "@Override public void onDestroy() {");
        String destroy = s.substring(d0, at(s, "super.onDestroy(); }", d0));   // code review: the end is searched FROM the method, not from the top of the file
        assertTrue("G-F6: onDestroy unregisters the sensor as onUnbind does", destroy.contains("unregisterListener(sensorListener)"));
        assertTrue(destroy.startsWith("@Override public void onDestroy() { if (instance == this) instance = null;"));
        assertTrue(s.contains("@Override public boolean onUnbind(android.content.Intent i) { if (instance == this) instance = null;"));
    }

    @Test public void theMainThreadNeverWaitsForTheDumpFile() throws Exception {
        String s = read("PowerMenuDump.java");
        String w = s.substring(at(s, "public static void write(Context c"), at(s, "public static String read(Context c)"));
        assertTrue("code review: due() takes LOCK on the main thread, so the file work holds FILE_LOCK only", at(w, "synchronized (FILE_LOCK)") < at(w, "read(c)"));
        assertTrue(at(w, "synchronized (LOCK) { if (locked) lastWriteLockedMs = now; else lastWriteOpenMs = now; }") < at(w, "synchronized (FILE_LOCK)"));
    }

    @Test public void thePowerMenuDumpIsWrittenOffTheMainThread() throws Exception {
        String m = method(read("TjAccessibilityService.java"), "private void dumpMenu(AccessibilityNodeInfo root, boolean locked, Rect panel) {");
        assertTrue("G-F3: the walk stays on the caller (the root is recycled after the scan), the file work goes to writeAsync", m.contains("PowerMenuDump.writeAsync(this, locked, h.toString(), PowerMenuDump.walk(root));"));
        assertFalse(m.contains("PowerMenuDump.write(this"));
    }

    @Test public void onlyTheLaunchersOwnProcessClearsTheCrashBreaker() throws Exception {
        assertTrue("S-F2", read("TjApplication.java").contains("if (main) CrashGuard.clearIfNewer(this);"));
    }

    @Test public void theSetupPageAsksTheHelperOncePerBuild() throws Exception {
        String b = method(read("SetupActivity.java"), "private void build() {");
        int first = at(b, "ShellHelper.reachable()");
        assertTrue("S-F6: one ping per build", b.indexOf("ShellHelper.reachable()", first + 1) < 0);
        assertTrue(b.contains("done(it, helper)"));
    }
}
