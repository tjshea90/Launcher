package com.tj.launcher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/**
 * SO1 (Tj, 2026-12-23: "as fast as possible without breaking anything"): source pins for the Android-only part of "Solitaire first". The pure rules are tested in QuickReturnRulesTest, the behaviour on the emulator (section so) and
 * the tablet; here stands what a later edit must not lose.
 */
public class QuickReturnWiringTest {
    private static String read(String rel) throws Exception {
        File f = new File("src/main/" + rel);
        if (!f.exists()) f = new File("app/src/main/" + rel);
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }
    private static String java(String name) throws Exception { return read("java/com/tj/launcher/" + name); }
    private static int at(String s, String needle) { int i = s.indexOf(needle); assertTrue("missing in source: " + needle, i >= 0); return i; }
    private static String method(String s, String signature) {
        int a = at(s, signature), end = s.length();
        for (String next : new String[] { "\n    private ", "\n    public ", "\n    static ", "\n    @Override", "\n    /**" }) { int b = s.indexOf(next, a + signature.length()); if (b >= 0 && b < end) end = b; }
        return s.substring(a, end);
    }

    @Test public void theQuickReturnNeedsEverythingItRestsOn() throws Exception {
        String m = method(java("ReturnReset.java"), "static boolean solitaireFirst(Context app) {");
        for (String s : new String[] { "QuickReturnRules.KEY", "enabled(app)", "SolitaireMode.on(app)", "clearRecents(app)", "TjAccessibilityService.get() != null", "RecentsPush.usable(app)", "targetPackage(app) != null" }) at(m, s);
        String u = method(java("RecentsPush.java"), "static boolean usable(Context c) {");
        at(u, "RouterActivity.HOME_TYPE_KEY");   // without the hidden home the canary goes and the apps stay
        at(u, "QuickReturnRules.gaveUp(");
    }

    @Test public void aFailedPushCleansUpOnScreenInTheSameReturn() throws Exception {
        String r = java("ReturnReset.java"), w = method(r, "private static void quickWorker(");
        int push = at(w, "if (!RecentsPush.push(app)) {"), back = at(w, "runOnScreen(app, pocket, via)"), marks = at(w, "markRecentsClean(app)");
        assertTrue("the fallback runs before anything is marked as clean", push < back && back < marks);
        assertTrue("an app that came in front meanwhile keeps the marks", w.contains("if (svc.peekLastApp(targetPackage(app)) == null) markRecentsClean(app);"));
        assertTrue("an exception ends in the clean-up on screen too", method(r, "private static void runQuick(").contains("runOnScreen(app, pocket, via)"));
        assertTrue("nothing is closed once the session is Quickstep's again", w.indexOf("if (!Mode.isCustom(app))") >= 0 && w.indexOf("if (!Mode.isCustom(app))") < push);
    }

    @Test public void noBackPressReachesTheGameUnderTheShade() throws Exception {
        String t = java("TjAccessibilityService.java");
        String d = method(t, "private void shadeDone(");
        assertTrue("the shade over the game is closed without a Back press", at(d, "ReturnReset.gameUnderneath") < at(d, "GLOBAL_ACTION_BACK"));
        String q = method(java("ReturnReset.java"), "private static void quickShade(");
        assertTrue("the flag is set before the shade opens and cleared at the end, whatever happened", at(q, "gameUnderneath = true;") < at(q, "tidyTail(") && at(q, "gameUnderneath = false;") > 0 && q.contains("catch (Throwable t) { Log.e(TAG, \"shade step failed\", t); finish.run(); }"));
    }

    @Test public void theHomeIsStartedItselfNotThroughTheRouter() throws Exception {
        String p = java("ProfileSession.java"), h = method(p, "static void startCustomHome(Context app, String why) {");
        at(h, "CATEGORY_SECONDARY_HOME");
        at(h, "KeepAliveService.ensure(app)");   // the router's side duties
        at(h, "DemoModeProfile.cleanupOnce(app)");
        assertTrue("with the clean-up switched off the router stays (only it starts Solitaire then)", h.contains("if (!ReturnReset.enabled(app)) throw"));
        String t = java("TjAccessibilityService.java");
        assertTrue(t.contains("else if (!gameStands) ProfileSession.startCustomHome(app, \"plain PIN\")"));
        assertTrue(t.contains("ProfileSession.startCustomHome(app, \"reconcile\")"));
        assertTrue("just after such a start 'Solitaire is already on screen' is not believed", java("ReturnReset.java").contains("ProfileSession.homeJustStarted()"));
    }

    @Test public void theBlankCardStaysInvisibleAndPrivate() throws Exception {
        String m = read("AndroidManifest.xml");
        int i = at(m, "android:name=\"com.tj.launcher.BlankCardActivity\"");
        String e = m.substring(i, m.indexOf("/>", i));
        at(e, "android:exported=\"false\""); at(e, "Theme.NoDisplay"); at(e, "persistNever"); at(e, "android:taskAffinity=\"com.tj.launcher.blankcard\"");
        assertFalse("flagged so, Android would trim each card when the next one comes and push nothing out", e.contains("excludeFromRecents"));
        assertTrue("cards of a killed process are taken away when the service connects", java("TjAccessibilityService.java").contains("RecentsPush.tidy(getApplicationContext())"));
    }

    @Test public void theResearchSwitchesAreDeadInARelease() throws Exception {
        assertTrue(method(java("Exp.java"), "static void init(Context c) {").contains("if (!ReturnReset.isDebuggable(c)) return;"));
        String b = java("BackToCustomActivity.java");
        assertTrue(at(b, "if (ReturnReset.isDebuggable(this))") < at(b, "Exp.cur ="));
    }
}
