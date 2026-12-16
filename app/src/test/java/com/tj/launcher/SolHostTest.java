package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.ActivityInfo;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/**
 * HS10: "Keep Solitaire out of the unlocked launcher". The pure rules are tested for real; the Android-only wiring is pinned in the source, above all that the
 * switch is checked FIRST everywhere (Tj: "off should ensure that the launcher functions exactly as it does now without this feature").
 */
public class SolHostTest {
    private static String read(String rel) throws Exception {
        File f = new File(rel);
        if (!f.exists()) f = new File("../" + rel);
        if (!f.exists() && rel.startsWith("app/")) f = new File(rel.substring(4));
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }
    private static String src(String cls) throws Exception { return read("app/src/main/java/com/tj/launcher/" + cls); }

    @Test public void keyAndDefault() throws Exception {
        assertEquals("sol_keep_out", SolHost.KEY);
        assertTrue("default OFF", src("SolHost.java").contains("return Features.get(c, KEY, false);"));
    }

    @Test public void hostableOnlyForOrdinaryLaunchModes() {
        assertTrue(SolHost.hostable(ActivityInfo.LAUNCH_MULTIPLE, ActivityInfo.DOCUMENT_LAUNCH_NONE));
        assertTrue(SolHost.hostable(ActivityInfo.LAUNCH_SINGLE_TOP, ActivityInfo.DOCUMENT_LAUNCH_NONE));
        assertFalse(SolHost.hostable(ActivityInfo.LAUNCH_SINGLE_TASK, ActivityInfo.DOCUMENT_LAUNCH_NONE));
        assertFalse(SolHost.hostable(ActivityInfo.LAUNCH_SINGLE_INSTANCE, ActivityInfo.DOCUMENT_LAUNCH_NONE));
        assertFalse(SolHost.hostable(ActivityInfo.LAUNCH_MULTIPLE, ActivityInfo.DOCUMENT_LAUNCH_INTO_EXISTING));
        assertFalse(SolHost.hostable(ActivityInfo.LAUNCH_MULTIPLE, ActivityInfo.DOCUMENT_LAUNCH_ALWAYS));
    }

    @Test public void routeStartNeedsAllThree() {
        assertTrue(SolHost.routeStart(true, true, true));
        assertFalse("switch OFF", SolHost.routeStart(false, true, true));
        assertFalse("Solitaire mode OFF", SolHost.routeStart(true, false, true));
        assertFalse("not hostable", SolHost.routeStart(true, true, false));
    }

    @Test public void routeDrawerOnlyForSolitaireInCustom() {
        assertTrue(SolHost.routeDrawer(true, true, true, "com.sol", "com.sol", true));
        assertFalse("switch OFF", SolHost.routeDrawer(false, true, true, "com.sol", "com.sol", true));
        assertFalse("in Quickstep", SolHost.routeDrawer(true, true, false, "com.sol", "com.sol", true));
        assertFalse("another app", SolHost.routeDrawer(true, true, true, "com.other", "com.sol", true));
        assertFalse("no target", SolHost.routeDrawer(true, true, true, "com.sol", null, true));
        assertFalse("mode OFF", SolHost.routeDrawer(true, false, true, "com.sol", "com.sol", true));
        assertFalse("not hostable", SolHost.routeDrawer(true, true, true, "com.sol", "com.sol", false));
    }

    @Test public void removeOnlyOutsideCustomWithSwitchOn() {
        assertTrue(SolHost.removeWanted(true, false));
        assertFalse(SolHost.removeWanted(true, true));
        assertFalse(SolHost.removeWanted(false, false));
        assertFalse(SolHost.removeWanted(false, true));
    }

    @Test public void killFallbackOnlyForUnhostableAndNotOnScreen() {
        assertTrue(SolHost.killInstead(true, false, false));
        assertFalse("hostable: the task is removed instead", SolHost.killInstead(true, true, false));
        assertFalse("on screen: never", SolHost.killInstead(true, false, true));
        assertFalse("Solitaire mode OFF", SolHost.killInstead(false, false, false));
    }

    @Test public void killFallbackSitsBehindTheSwitch() throws Exception {
        String s = src("SolHost.java");
        int rq = s.indexOf("public static int removeIfQuickstep(");
        String body = s.substring(rq, s.indexOf("\n    }\n", rq));
        assertTrue(body.indexOf("if (!on(c)) return 0;") < body.indexOf("closeUnhostable(c, why)"));
        assertTrue(body.indexOf("removeWanted(true, Mode.isCustom(c))") < body.indexOf("closeUnhostable(c, why)"));
    }

    @Test public void isHostTaskRejectsNull() { assertFalse(SolHost.isHostTask(null, "com.tj.launcher")); }

    @Test public void sweepWaitsForQuickstep() {
        assertEquals(2, SolHost.SWEEP_DELAYS_MS.length);
        assertTrue("first sweep after Quickstep's home is started", SolHost.SWEEP_DELAYS_MS[0] >= 300);
    }

    // ---------------------------------------------------------------- wiring: OFF returns before anything else

    @Test public void everyEntryChecksTheSwitchFirst() throws Exception {
        String s = src("SolHost.java");
        int hi = s.indexOf("static Intent hostIntent(");
        assertTrue(s.substring(hi, s.indexOf('\n', s.indexOf('{', hi) + 1) + 60).contains("if (!on(c)) return null;"));
        int fd = s.indexOf("public static Intent forDrawer(");
        assertTrue(s.substring(fd, fd + 260).contains("if (!on(c) || launch == null) return null;"));
        int qb = s.indexOf("public static void sweepSoon(");
        assertTrue(s.substring(qb, qb + 200).contains("if (!on(c)) return;"));
        int rq = s.indexOf("public static int removeIfQuickstep(");
        assertTrue(s.substring(rq, rq + 200).contains("if (!on(c)) return 0;"));
    }

    @Test public void launchOnceAsksTheHostFirstAndFallsThrough() throws Exception {
        String s = src("ReturnReset.java");
        int i = s.indexOf("private static void launchOnce(Context c, ResolveInfo ri, int attempt, boolean solitaire) {");
        String body = s.substring(i, s.indexOf("\n    }\n", i));
        assertTrue(body.contains("SolHost.hostIntent(c, ri.activityInfo, solitaire"));
        assertTrue("the normal start is still there, unchanged", body.contains("Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED | (attempt > 0 ? Intent.FLAG_ACTIVITY_REORDER_TO_FRONT : 0)"));
    }

    @Test public void hostIntentHasNoFlagsThatAddASecondHost() throws Exception {
        String s = src("SolHost.java");
        int i = s.indexOf("Intent it = new Intent(c, SolHostActivity.class)");
        String stmt = s.substring(i, s.indexOf(";", i));
        assertFalse(stmt.contains("REORDER_TO_FRONT"));
        assertFalse(stmt.contains("RESET_TASK_IF_NEEDED"));
        assertFalse(stmt.contains("MULTIPLE_TASK"));
        assertFalse(stmt.contains("CLEAR_TASK"));
        assertFalse("no action: the intent must match the task's first intent", stmt.contains("setAction"));
    }

    @Test public void hostStartsSolitaireInsideItsOwnTask() throws Exception {
        String s = src("SolHostActivity.java");
        int i = s.indexOf("Intent sol = new Intent(");
        String stmt = s.substring(i, s.indexOf(";", i));
        assertFalse("no NEW_TASK: Solitaire's screen must go into the host task", stmt.contains("NEW_TASK"));
        assertTrue(s.contains("setTaskDescription("));
        assertTrue("leaving Solitaire closes the empty task", s.contains("protected void onRestart() {\n        super.onRestart();\n        finishAndRemoveTask();"));
    }

    @Test public void manifestGivesTheHostItsOwnTask() throws Exception {
        String m = read("app/src/main/AndroidManifest.xml");
        int i = m.indexOf("android:name=\"com.tj.launcher.SolHostActivity\"");
        assertTrue(i > 0);
        String e = m.substring(i, m.indexOf("/>", i));
        assertTrue(e.contains("android:taskAffinity=\"com.tj.launcher.solhost\""));
        assertTrue(e.contains("android:exported=\"false\""));
        assertFalse("an excluded task is trimmed (Solitaire finished) behind the home screen", e.contains("excludeFromRecents"));
        assertFalse(e.contains("launchMode"));
    }

    @Test public void recentsGuardLeavesTheHostTaskAlone() throws Exception {
        String s = src("RecentsGuard.java");
        int loop = s.indexOf("for (ActivityManager.AppTask t : tasks)");
        int skip = s.indexOf("if (isSolHost(c, info)) continue;", loop);
        int flag = s.indexOf("t.setExcludeFromRecents(true);", loop);
        assertTrue(skip > loop && skip < flag);
    }

    @Test public void removalHooks() throws Exception {
        String mode = src("Mode.java");
        assertTrue(mode.contains("if (quickstepBegins) SolHost.onQuickstepBegins(c);"));
        String svc = src("TjAccessibilityService.java");
        int v = svc.indexOf("private void verifyQuickstepFront(final int attempt) {");
        String vb = svc.substring(v, v + 1200);
        int guard = vb.indexOf("if (Mode.isCustom(app) || keyguardLocked()) return;");
        int rm = vb.indexOf("SolHost.removeIfQuickstep(app,");
        assertTrue("removed only after the custom/keyguard guard", guard > 0 && rm > guard);
        int sa = svc.indexOf("private void secretAccepted(");
        int sw = svc.indexOf("SolHost.sweepSoon(app, \"handshake accepted\");", sa);
        assertTrue("the handshake schedules the sweep (a session that outlived the lock does not flip the mode)", sw > sa && sw < svc.indexOf("private void secretWithdrawn(", sa));
        assertTrue("the host window never counts as the app in front", svc.contains("if (SolHostActivity.class.getName().equals(cls)) return false;"));
    }

    @Test public void drawerHook() throws Exception {
        String s = read("launcher3/src/com/android/launcher3/BaseDraggingActivity.java");
        assertTrue(s.contains("Intent hosted = com.tj.launcher.SolHost.forDrawer(this, intent);"));
        assertTrue(s.contains("startActivity(hosted != null ? hosted : intent, optsBundle);"));
    }

    @Test public void launcherControlRow() throws Exception {
        String s = src("ControlActivity.java");
        assertTrue(s.contains("toggle(\"Keep Solitaire out of the unlocked launcher\""));
        assertTrue(s.contains("SolHost.on(this), new Chg() { public void on(boolean v) { Features.set(ControlActivity.this, SolHost.KEY, v); SolHost.switched(ControlActivity.this, v); } }"));
        assertTrue("the row sits right under the Solitaire mode row", s.indexOf("toggle(\"Keep Solitaire out") > s.indexOf("toggle(\"Solitaire mode"));
    }

    // ---------------------------------------------------------------- HS11: the Solitaire helper (the card reads "Solitaire")

    @Test public void helperNamesMatchTheHelperApp() throws Exception {
        String h = read("solhost/src/main/java/com/tj/solitairehost/Proto.java");
        assertTrue(h.contains("PERM = \"" + SolHost.PERM + "\""));
        assertTrue(h.contains("ACTION_CLOSE = \"" + SolHost.HELPER_CLOSE + "\""));
        assertTrue(h.contains("EXTRA_AT = \"" + SolHost.HELPER_AT + "\""));
        assertTrue(h.contains("EXTRA_PKG = \"" + SolHost.EXTRA_PKG + "\""));
        assertTrue(h.contains("EXTRA_CLS = \"" + SolHost.EXTRA_CLS + "\""));
        assertTrue(h.contains("EXTRA_NO_ANIM = \"" + SolHost.EXTRA_NO_ANIM + "\""));
        assertTrue("the helper's last line comes back as the CLOSE answer's data", read("solhost/src/main/java/com/tj/solitairehost/CloseReceiver.java").contains("setResultData(last);")
                && src("SolHost.java").contains("cleanLine(getResultData())"));
        assertEquals("com.tj.solitairehost", SolHost.HELPER_PKG);
        assertEquals(SolHost.HELPER_PKG + ".HostActivity", SolHost.HELPER_HOST);
        String gradle = read("solhost/build.gradle.kts");
        assertTrue(gradle.contains("applicationId = \"" + SolHost.HELPER_PKG + "\""));
        assertTrue("same signing key as the launcher", gradle.contains("file(\"../app/sideload.jks\")"));
    }

    @Test public void isHelperIsExact() {
        assertTrue(SolHost.isHelper("com.tj.solitairehost"));
        assertFalse(SolHost.isHelper("com.tj.solitairehost2"));
        assertFalse(SolHost.isHelper("com.tj.launcher"));
        assertFalse(SolHost.isHelper(null));
    }

    @Test public void helperOnlyWhenEverythingHolds() {
        assertTrue(SolHost.helperUsable(true, true, true, true));
        assertFalse("another key: could be anyone's app with that name", SolHost.helperUsable(true, true, true, false));
        assertFalse(SolHost.helperUsable(false, true, true, true));
        assertFalse(SolHost.helperUsable(true, false, true, true));
        assertFalse(SolHost.helperUsable(true, true, false, true));
    }

    @Test public void cleanUpsNeverTouchTheHelper() {
        assertFalse(ResetPolicy.shouldKill("com.tj.solitairehost", "com.tj.launcher", "com.android.launcher3", null));
        assertFalse(RecentsDirty.shouldMark("com.tj.solitairehost", "com.tj.launcher", "com.android.launcher3", null, null, true));
        assertTrue("other apps unchanged", ResetPolicy.shouldKill("com.example.app", "com.tj.launcher", "com.android.launcher3", null));
        assertTrue(RecentsDirty.shouldMark("com.example.app", "com.tj.launcher", "com.android.launcher3", null, null, true));
    }

    @Test public void helperIntentIsTheSameEveryTimeAndOnlyBehindTheSwitch() throws Exception {
        String s = src("SolHost.java");
        int i = s.indexOf("Intent h = new Intent().setComponent(helper)");
        assertTrue(i > 0);
        String stmt = s.substring(i, s.indexOf(";", i));
        for (String bad : new String[] {"REORDER_TO_FRONT", "RESET_TASK_IF_NEEDED", "MULTIPLE_TASK", "CLEAR_TASK", "setAction"}) assertFalse(bad, stmt.contains(bad));
        int body = s.indexOf("static Intent hostIntent(");
        assertTrue("the switch first, the helper lookup after it", s.indexOf("if (!on(c)) return null;", body) < s.indexOf("helperHost(c)", body));
        assertTrue("no helper: the v0.9.40 start, unchanged", s.indexOf("Intent it = new Intent(c, SolHostActivity.class)") > i);
    }

    @Test public void removalAlsoAsksTheHelperBehindTheSwitch() throws Exception {
        String s = src("SolHost.java");
        int i = s.indexOf("public static int removeIfQuickstep(Context c, String why) {");
        String body = s.substring(i, s.indexOf("\n    }\n", i));
        assertTrue(body.indexOf("removeWanted(true, Mode.isCustom(c))") < body.indexOf("askHelperToClose(c, why)"));
        int a = s.indexOf("private static void askHelperToClose(");
        String ab = s.substring(a, s.indexOf("\n    }\n", a));
        assertTrue("only the helper, only our key", ab.contains("setPackage(HELPER_PKG)") && ab.contains("checkSignatures(c.getPackageName(), HELPER_PKG) != PackageManager.SIGNATURE_MATCH) return;"));
        assertTrue("no receiver permission: the helper requests none (review 1)", ab.contains("sendOrderedBroadcast(ask, null,"));
        assertTrue("the ask carries its time (review 4)", ab.contains("putExtra(HELPER_AT, System.currentTimeMillis())"));
        assertTrue("not installed: nothing is sent", ab.indexOf("getApplicationInfo(HELPER_PKG, 0)") < ab.indexOf("sendOrderedBroadcast"));
        int sw = s.indexOf("public static void switched(");
        assertTrue(s.substring(sw, s.indexOf("\n    }\n", sw)).contains("askHelperToClose(c,"));
    }

    @Test public void manifestGuardsTheHelperLink() throws Exception {
        String m = read("app/src/main/AndroidManifest.xml");
        int p = m.indexOf("android:name=\"com.tj.launcher.permission.SOLHOST\"");
        assertTrue(m.substring(p, m.indexOf("/>", p)).contains("android:protectionLevel=\"signature\""));
        assertTrue(m.contains("<uses-permission android:name=\"com.tj.launcher.permission.SOLHOST\" />"));
        assertFalse("no receiver for the helper (review 1)", m.contains("SolHostStatusReceiver"));
        assertTrue("the launcher's own name stays Settings (BT1f)", m.contains("android:label=\"@string/tj_app_label\""));
    }

    @Test public void statusLineIsOneShortLine() {
        assertEquals(null, SolHost.cleanLine(null));
        assertEquals(null, SolHost.cleanLine("  "));
        assertEquals("a b", SolHost.cleanLine("a\nb"));
        assertEquals(160, SolHost.cleanLine(new String(new char[300]).replace('\0', 'x')).length());
    }

    @Test public void aFailedHelperStartFallsBack() throws Exception {
        String r = src("ReturnReset.java");
        assertTrue(r.contains("if (hosted != null && SolHost.startHosted(c, hosted)) {"));
        String s = src("SolHost.java");
        int i = s.indexOf("static boolean startHosted(Context c, Intent hosted) {");
        String b = s.substring(i, s.indexOf("\n    }\n", i));
        assertTrue("helper failed: the in-app host, as v0.9.40", b.contains("c.startActivity(new Intent(hosted).setClass(c, SolHostActivity.class));"));
        assertTrue("never throws", b.contains("catch (Throwable t2)"));
    }

    @Test public void helperWindowsCountAsOurs() throws Exception {
        String svc = src("TjAccessibilityService.java");
        int own = svc.indexOf("if (event != null && getPackageName().contentEquals(event.getPackageName() == null ? \"\" : event.getPackageName())) return;");
        int h = svc.indexOf("if (event != null && SolHost.isHelper(event.getPackageName())) return;");
        assertTrue("skipped right where our own events are", own > 0 && h > own && h - own < 200);
        int tf = svc.indexOf("private void trackForeground(AccessibilityEvent e) {");
        String tb = svc.substring(tf, tf + 900);
        assertTrue("aliased before every use", tb.indexOf("if (SolHost.isHelper(pk)) pk = getPackageName();") < tb.indexOf("noteUnlockSpeed(pk);"));
        int hf = svc.indexOf("if (getPackageName().contentEquals(pk)) return;");
        assertTrue(svc.indexOf("if (SolHost.isHelper(pk)) return;", hf) - hf < 200);
        assertTrue(src("PickerGuard.java").contains("!SolHost.isHelper(pkg)) remove(\"another app in front\")"));
    }
}
