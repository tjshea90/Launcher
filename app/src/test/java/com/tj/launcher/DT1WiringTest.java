package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/**
 * DT1 (Tj, 2026-12-11: two v0.9.31 audits, research/DT1_VERDICT_2026-12-11.md): source pins for the fixes in Android-only code. The pure parts are tested for real (StockForceStopTest
 * askingTheHelperLazilyChangesNoOutcome, AppVisibilityTest showAll*, tools/test_lint_newapi.sh); the behaviour is judged by the emulator gate and the tablet.
 */
public class DT1WiringTest {
    private static String read(String rel) throws Exception {
        File f = new File("src/main/java/com/tj/launcher/" + rel);
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/" + rel);
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static int at(String s, String needle) { return at(s, needle, 0); }
    private static int at(String s, String needle, int from) { int i = s.indexOf(needle, from); assertTrue("missing in source: " + needle, i >= 0); return i; }

    /** The text from {@code signature} up to the next member at the same indentation. */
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

    @Test public void thePickerRefreshNeverRunsOnTheMainThread() throws Exception {
        String g = read("PickerGuard.java");
        String ev = method(g, "void onEvent(AccessibilityEvent e) {");
        assertTrue("F1: the event path only starts the refresh", ev.contains("refreshPackageSoon(now)"));
        assertFalse("F1: no package-manager work on the event path", ev.contains("WallpaperPickerChoice") || ev.contains("themeBackground") || ev.contains("resolve("));
        assertFalse("F1: the old main-thread refresh is gone", g.contains("void refreshPackage(long now)"));
        String soon = method(g, "private void refreshPackageSoon(long now) {");
        int ttl = at(soon, "pkgAt = now"), bg = at(soon, "BG.execute("), post = at(soon, "handler.post(");
        assertTrue("F1: pkgAt first (one refresh per TTL), then the worker, then the hand-off to the handler", ttl < bg && bg < post);
        at(g, "IdleExecutor.single(\"tj-picker-pkg\")");
        String res = method(g, "static Resolved resolve(Context c) {");
        assertTrue("F1: the worker does the whole old refresh", res.contains("WallpaperPickerChoice.resolve(c)") && res.contains("themeBackground(c, comp)") && res.contains("picker_test_comp"));
        String ap = method(g, "private void apply(Resolved r) {");
        assertTrue("F1: the colour only changes when a picker was found (as before)", ap.contains("if (r.comp != null) color = r.color;"));
        assertTrue("review: the first refresh looks at a picker already in front", at(ap, "boolean first = pickerPkg.isEmpty();") < at(ap, "if (inFront) pickerSeen("));
        assertTrue("the event path and the first look share one rule", ev.contains("pickerSeen(now);") && method(g, "private void pickerSeen(long now) {").contains("if (!wanted(Mode.isCustom(svc)"));
    }

    @Test public void theStockRestartAsksTheHelperOnlyWhenItMatters() throws Exception {
        String m = method(read("StockForceStop.java"), "static void consider(Context app, String why) {");
        assertTrue("F2", m.contains("helperAskWanted(on, fails, debt, minDebt) && ShellHelper.running()"));
        assertEquals("F2: one PING at most", 1, count(m, "ShellHelper.running()"));
        assertTrue("F2: the lazy answer goes into blocker", m.contains("blocker(on, fails, helper, debt, minDebt,"));
    }

    @Test public void displayOnlyTextIsWrittenWithoutAnFsync() throws Exception {
        String p = read("ProfileSession.java");
        assertEquals("F3/H1: no commit of failsafe_last", 0, count(p, "Features.setString(app, FailsafeKeys.LAST_KEY"));
        assertEquals("F3/H1", 2, count(p, "Features.setStringAsync(app, FailsafeKeys.LAST_KEY"));
        assertEquals("F3: boot report", 0, count(p, "Features.setString(c, PREARM_REPORT_KEY"));
        String ret = method(p, "public static Return beginReturn(Context c, String why, String pocketVia) {");
        assertTrue("the mode itself stays a commit, before the display text", at(ret, "Mode.set(app, Mode.CUSTOM)") < at(ret, "Features.setStringAsync(app, FailsafeKeys.LAST_KEY"));
        String rt = method(p, "public static void returnToCustom(Context c, String why, String pocketVia) {");
        assertTrue("beginReturn (the commit) comes before the HOME start", at(rt, "beginReturn(app") < at(rt, "app.startActivity(") && at(rt, "app.startActivity(") < at(rt, "finishReturn("));
        assertTrue(method(p, "public static void goToQuickstep(Context c, String why) {").contains("Mode.set(app, Mode.QUICKSTEP)"));
        String t = method(read("TjAccessibilityService.java"), "private void probeFlush(boolean force) {");
        assertTrue("F3: probe report", t.contains("Features.setStringAsync(this, FailsafeKeys.PROBE_REPORT_KEY"));
    }

    @Test public void aFailedPatchShotWriteNeverBecomesTheCrop() throws Exception {
        String m = method(read("PatchShot.java"), "public static boolean save(Context c, int rot, Bitmap crop, String signature, int left, int top) {");
        int w = at(m, "written = crop.compress("), chk = at(m, "if (!written || tmp.length() <= 0) { tmp.delete();"), mv = at(m, "if (!tmp.renameTo(f)) { tmp.delete(); return false; }"), meta = at(m, "Features.setString(c, metaKey(rot)");
        assertTrue("F5: check, then rename, then the meta key", w < chk && chk < mv && mv < meta);
        assertTrue("F5: the .tmp goes on an exception too", m.contains("catch (Throwable t) { if (tmp != null) tmp.delete();"));
    }

    @Test public void theHelpersTaskServiceIsVolatile() throws Exception {
        String s = read("ShellServer.java");
        assertTrue("F6a", s.contains("private static volatile Object atmService;"));
        assertTrue("F6a", s.contains("private static volatile boolean atmFailedOnce = false;"));
        assertFalse("F6a: not synchronized (that monitor is held through a whole dumpsys)", s.contains("synchronized boolean removeTask("));
    }

    @Test public void aTidyReturnWithoutTheServiceReadsNoNamesAndDropsTheSightings() throws Exception {
        String m = method(read("ReturnReset.java"), "private static void runOnScreen(final Context app, final boolean pocket, final String tidyVia) {");   // SO1: the body of run(...) moved there, line for line
        assertTrue("F6b", m.contains("labelsTask = !tidy || TjAccessibilityService.get() == null ? null : startLabels(app);"));
        assertTrue("F6b", m.contains("if (tidy) { NotifSightings.takeSince(app); String nl = TidyRules.noHelperLine(tidyVia, false);"));
        assertTrue("review: a service that came up in between still gets the names", m.contains("runTidyNoHelper(app, svc, tidyVia, recents, labelsTask != null ? labelsTask : startLabels(app), sol)"));
        assertTrue(read("ReturnReset.java").contains("Thread lt = new Thread(t, \"tj-tidy-labels\"); lt.setPriority(Thread.MIN_PRIORITY); lt.start();"));
    }

    @Test public void showAllUsesThePureFold() throws Exception {
        String h = method(read("HiddenApps.java"), "public static void setShownAll(");
        assertTrue("H2", h.contains("AppVisibility.handSetAll(now, pkgs, shown,"));
        assertFalse("H2: no second loop beside the fold", h.contains("for (String pkg : pkgs)"));
        assertEquals("one commit", 1, count(h, ".commit()"));
        assertTrue("AUTO_DONE only when it changed", h.contains("if (next.done != now.done) e.putStringSet(AUTO_DONE, next.done);"));
    }

    @Test public void theReleaseRefusesAStaleTagAndTheLintGateIsStrict() throws Exception {
        File f = new File("../.github/workflows/android.yml");
        if (!f.exists()) f = new File(".github/workflows/android.yml");
        assertTrue(f.exists());
        String y = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        int guard = at(y, "if TAGSHA=\"$(gh api \"repos/${GITHUB_REPOSITORY}/commits/$TAG\" --jq .sha 2>/dev/null)\"; then");
        assertTrue("H3 review: only GitHub's not-found answer means a new tag", at(y, "grep -Eq '\"status\": ?\"(404|422)\"|No commit found|\"message\": ?\"Not Found\"'", guard) > guard);
        int create = at(y, "gh release create \"$TAG\"");
        assertTrue("H3: the tag check comes before create", guard < create);
        at(y, ":app:lintDebug :eleven:lintDebug :phoneguide:lintDebug");
        at(y, "bash tools/lint-newapi.sh --strict app/build/reports/lint-results-debug.xml eleven/build/reports/lint-results-debug.xml phoneguide/build/reports/lint-results-debug.xml");
    }
}
