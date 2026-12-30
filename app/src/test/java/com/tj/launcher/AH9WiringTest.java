package com.tj.launcher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/** AH9 (v0.9.49, audit of 0.9.48): source pins for the Android-only repairs F1 to F15. The pure rules are tested in QuickReturnRulesTest and RecentsFilterTest, the behaviour on the emulator. */
public class AH9WiringTest {
    private static String java(String name) throws Exception {
        File f = new File("src/main/java/com/tj/launcher/" + name);
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/" + name);
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }
    private static int at(String s, String needle) { int i = s.indexOf(needle); assertTrue("missing in source: " + needle, i >= 0); return i; }
    private static String from(String s, String a, String b) { int i = at(s, a), j = s.indexOf(b, i + a.length()); assertTrue("missing after " + a + ": " + b, j > i); return s.substring(i, j); }

    @Test public void f1TheLateTidyLeavesANewerReturnsCardsAlone() throws Exception {
        at(java("ReturnReset.java"), "if (cards) { android.os.SystemClock.sleep(400); if (me == quickRun.get()) RecentsPush.tidy(app); }");
    }
    @Test public void f2APushWhoseCardsWereHeldBackIsNotCounted() throws Exception {
        String w = from(java("RecentsPush.java"), "static synchronized boolean worked(Context c) {", "private static void result(");
        at(w, "boolean counts = ok || !looked || Exp.has(\"failpush\") || QuickReturnRules.conclusive(canaries, cards, max);");
        at(w, "if (counts) result(app, ok);");
        assertTrue("the return still falls back when it did not work", at(w, "if (!ok) tidy(app);") < at(w, "return ok;"));
        at(java("RecentsPush.java"), "FAILS = \"push_fails2\"");
    }
    @Test public void f4TheTidyPlanThreadNeverEndsTheProcess() throws Exception {
        String p = from(java("ReturnReset.java"), "// the plan reads the label list", "\"tj-tidy-plan\").start();");
        assertTrue(at(p, "} catch (Throwable t) {   // AH9 F4") < p.lastIndexOf("post(finish);"));
    }
    @Test public void f5AFollowUpErrorIsNotAFailedStart() throws Exception {
        String s = from(java("RouterActivity.java"), "private boolean startOurs(", "private void startStock()");
        int home = at(s, "if (returnedByDoubleHome) try {"), pre = at(s, "if (prearm) try {"), ok = at(s, "return true;"), failOpen = at(s, "Mode.markFailOpen(");
        assertTrue(home < pre && pre < ok && ok < failOpen);
    }
    @Test public void f6TheBreakerPutsTheSettingsBackWhateverModeSetDoes() throws Exception {
        String r = from(java("CrashGuard.java"), "static void record(Context app, Throwable e) {", "private static volatile SharedPreferences readHandle");
        int set = at(r, "try { Mode.set(app, Mode.QUICKSTEP); } catch (Throwable t)"), eol = r.indexOf('\n', set);
        assertTrue("restoreAll stands on its own line after the guarded switch", at(r, "RestoreStore.restoreAll(app);") > eol);
    }
    @Test public void f7ThePocketRunStopsInQuickstep() throws Exception {
        String b = from(java("PocketReturn.java"), "private static void phoneAndWifiBody(", "private static boolean wifiOff(");
        assertTrue(at(b, "if (!Mode.isCustom(app)) {") < at(b, "PocketRules.next("));
        at(b, "if (!wifiOff && Mode.isCustom(app)) wifiOff = wifiOff(app,");
    }
    @Test public void f8NoPencilCoverAfterRestoreEverything() throws Exception {
        String s = java("TjAccessibilityService.java");
        assertTrue(from(s, "private boolean pencilWanted() {", "\n").contains("&& !CrashGuard.automationOff(this)"));
        at(from(s, "private void schedulePencil(boolean sysui, int type) {", "return;"), "|| CrashGuard.automationOff(this)) {");
    }
    @Test public void f9SharedValuesAreGuarded() throws Exception {
        String s = java("TjAccessibilityService.java"), o = java("AppOrigin.java");
        at(s, "private final StringBuffer resetReport");
        at(s, "private volatile int solCalGen");
        assertFalse("every check-and-set of lastShotId holds the lock", s.contains("                if (id == lastShotId) return;"));
        assertTrue("the three workers", s.split("synchronized \\(solIngestLock\\)", -1).length - 1 == 3);
        for (String m : new String[] { "public static void markCustom(", "public static void markQuickstep(", "public static void clearQuickstep(" }) at(from(o, m, ".apply();"), "synchronized (AppOrigin.class)");
        at(from(java("NotifSightings.java"), "public static void takeSince(", "\n"), "synchronized (NotifSightings.class)");
    }
    @Test public void f10AnEmptyHostGoes() throws Exception {
        at(from(java("SolHostActivity.java"), "private void checkStayed()", "private void nameTaskAfter("), "if (!stayed) { finishAndRemoveTask();");
    }
    @Test public void f11WaitingForTheNameCostsNoLookAndAFailedReadIsNotKept() throws Exception {
        String s = java("RecentsFilter.java");
        at(s, "if (solWaits++ < 6)");
        at(s, "solLooks = 0; solRounds = 0; solWaits = 0;");
        at(s, "solBuilding = false; if (result != null) { solSet = result;");
    }
    @Test public void f12TheTileChooserShowsWhatIsStored() throws Exception {
        String t = from(java("ControlActivity.java"), "private void tileChooser(", "box.addView(wrap);");
        assertTrue(at(t, "TileProfile.apply(") < at(t, "if (out.isEmpty()) rebuild();"));
    }
    @Test public void f15APageThatMayNotShowStartsNothing() throws Exception {
        String s = java("SsPageActivity.java"), on = from(s, "protected void onStart() {", "protected void onStop()");
        assertTrue(at(on, "if (!SettingsSpoof.pageAllowed(this)) { finish(); return; }") < at(on, "l.start()"));
        at(s, "if (liveOn) { liveOn = false; for (SsPages.Live l : live) l.stop(); }");
        at(s, "d.setOnDismissListener(x -> list.remove(d));");
    }
}
