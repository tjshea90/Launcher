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
        int none = at(w, "if (cards && !RecentsPush.cards(app)) { fallBack("), push = at(w, "if (!RecentsPush.worked(app)) {"), back = w.indexOf("fallBack(app, pocket, via, me);", push), marks = at(w, "markRecentsClean(app)");
        assertTrue("the fallback runs before anything is marked as clean", none < push && push < back && back < marks);
        assertTrue("an app that came in front meanwhile keeps the marks", w.contains("if (svc.peekLastApp(pkg) == null) markRecentsClean(app);"));
        assertTrue("an exception ends in the clean-up on screen too", method(r, "private static void runQuick(").contains("fallBack(app, pocket, via, me);"));
        String f = method(r, "private static void fallBack(");
        assertTrue("never once the session is Quickstep's again; the apps without a card are closed first", at(f, "if (!Mode.isCustom(app)) { coverOff(app); return; }") < at(f, "closeApps(app, true, pocket, false, java.util.Collections.<String>emptySet());") && at(f, "closeApps(app, true, pocket, false, java.util.Collections.<String>emptySet());") < at(f, "runOnScreen(app, pocket, via)"));
        assertTrue("Settings is not closed just before a visit to it, nor after one (its cold start cost 1.15 s); without a visit it goes with the last look", w.contains("closeApps(app, cards, pocket, settingsVisited, not);")
                && r.contains("if (settingsStay && StockForceStop.SETTINGS_PKG.equals(pkg)) continue;") && r.contains("killApps(app, cards || pocket, true, cards, settingsStay, spare);") && r.contains("settingsVisited = true;") && method(r, "private static void runQuick(").contains("settingsVisited = false;"));
        assertTrue("nothing is closed once the session is Quickstep's again", at(w, "if (!Mode.isCustom(app)) { coverOff(app); return; }") < at(w, "closeApps(app, cards, pocket, shade, new ArrayList<>(spare));"));
    }

    /** Fourth review H1: "Quiet while unlocked" marks the shade as dirty in nearly every Quickstep session, so the shade step is wanted at the first look; Kestrel's notification comes only 0.3 to 0.9 s after it was left. */
    @Test public void theWaitForALateNotificationAlsoRunsWhenTheShadeIsOpenedAnyway() throws Exception {
        String w = method(java("ReturnReset.java"), "private static void quickWorker(");
        at(w, "while ((!shade || !heard) && QuickReturnRules.waitsOn(how, android.os.SystemClock.uptimeMillis() - t0 + leftFor, stoppedFor) && me == quickRun.get() && Mode.isCustom(app))");
        assertTrue("a fixed time is not enough on a slow device: the wait asks Android whether the app was stopped yet, about every 0.12 s", w.contains("if (waits++ % 3 == 2) stoppedFor = stoppedFor(app, left, leftWall);") && w.contains("if (waits++ % 2 == 1) stoppedFor = stoppedFor(app, left, leftWall);"));
        String sf = method(java("ReturnReset.java"), "private static long stoppedFor(Context app, String left, long leftWall) {");
        at(sf, "QuickstepUsage.stoppedAt(app, left, leftWall - 10_000)");
        at(sf, "return at < 0 ? QuickReturnRules.STOP_UNKNOWN : at == 0 ? QuickReturnRules.NOT_STOPPED : Math.max(0, System.currentTimeMillis() - at);");
        at(w, "leftWall = System.currentTimeMillis() - (android.os.SystemClock.uptimeMillis() - t0) - leftFor,");
        String us = method(java("QuickstepUsage.java"), "static long stoppedAt(Context c, String pkg, long fromMs) {");
        assertTrue("no usage access is not the same as 'not stopped yet'", us.contains("if (!usageAllowed(c)) return -1;") && us.contains("ty == RESUMED || ty == STOPPED"));
        assertTrue("sixth review: an app that was replaced during the quiet stretch was left then, not now; and nothing is learned about it", at(w, "leftFor = Math.max(leftFor, now - r.times[0] - ") < at(w, "final String how =") && w.contains("QuickReturnRules.UNKNOWN.equals(how) && leftFor < QuickReturnRules.MAX_WAIT_MS) setLateState(app, left, QuickReturnRules.QUICK);"));
        assertTrue("after a quiet stretch the app being left comes from Android's own list", at(w, "if (quietFrom > 0) {") < at(w, "final String how ="));
        assertTrue("fifth review: only a notification since the app was LEFT is its answer; one from earlier in the session must not end the wait", w.contains("leftAt = t0 - leftFor - 100;") && w.split("NotifSightings.heardSince\\(left, leftAt\\)", -1).length == 4 && w.split("sincePackages", -1).length == 2 && w.contains("java.util.List<String> since = NotifSightings.sincePackages(app), hold = new ArrayList<>();"));
        assertTrue("a plain PIN never waits: its app was left when the screen went off", at(w, "if (!tidy) left = null;") < at(w, "final String how ="));
        String n = java("NotifSightings.java");
        assertTrue("whoever sees the time of a sighting sees the flag and the list too", n.contains("record(app, pkg, now); HEARD.put(pkg, up);"));
        assertTrue("an app opened while quiet is known after the quiet stretch", method(java("TjAccessibilityService.java"), "private void quietFold(").contains("lastApp = isApp(f.lastPkg) ? f.lastPkg : null; lastAppLeftAt = 0;"));
    }

    /** SO2 (Tj, 2026-12-26: about 5 seconds from Kestrel or LinkMeter, and Outlook's notification stayed): what is done in the panel and in Settings follows Android's own list, not what was heard. */
    @Test public void whatIsClearedAndStoppedFollowsAndroidsOwnList() throws Exception {
        String r = java("ReturnReset.java"), w = method(r, "private static void quickWorker("), p = method(r, "private static void panelStep(");
        assertTrue("the list is read after the push took the cards away", at(w, "if (!RecentsPush.worked(app)) {") < at(w, "PanelList.read(app);"));
        assertTrue("a list that cannot be read is not an empty one: the return then works as before", w.contains("final boolean known = notes != null;") && w.contains("if (shade && known) panelStep(") && w.contains("else if (shade) quickShade("));
        assertTrue("an app whose card went gets time to end by itself before Settings is opened for it", at(p, "QuickReturnRules.waitsForCard(") < at(p, "svc.forceStopApps("));
        assertTrue("only what still holds on is stopped, by the keep rules, a few at most", p.contains("new ArrayList<>(stay); stop.removeAll(stoppedAmong(app, stay));") && p.contains("ShadeStopRules.MAX_APPS") && r.contains("TidyRules.stopList(null, null, notif ? PanelList.holding(notes) : PanelList.packages(notes), null, facts)"));
        assertTrue("the step always ends, whatever happens in it", p.contains("finally { done.countDown(); }") && at(p, "} catch (Throwable t) {") < at(p, "onMain(\"panel step end\""));
        assertTrue("an app that ended by itself with its card is never learned as one to wait for", w.contains("(plan.stopped.contains(left) || PanelList.holding(now).contains(left))"));
        String c = method(java("TjAccessibilityService.java"), "String clearPanel(");
        assertTrue("cleared is what Android's list says, not that a button was pressed; and no Back press reaches the game", c.contains("PanelList.clearable(l, app.getPackageName(), stubborn).size()") && c.contains("ACTION_CLOSE_SYSTEM_DIALOGS") && !c.contains("GLOBAL_ACTION_BACK"));
        assertTrue("the X of the silent notifications is not the button", method(java("TjAccessibilityService.java"), "private boolean pressInRoots(").contains("QuickReturnRules.buttonFits(t.toString(), label)"));
        assertTrue("the times of every return stand in the tablet report, in the release build too", w.contains("LockLog.add(app, \"RESET\", \"times (ms): Recents \""));
    }

    /** SO2, the tablet's report of 2026-12-25 19:30: 5.6 of 8 seconds in Settings for Swell, and Outlook's notification back 4 s after the clean-up. */
    @Test public void anAppWithItsOwnOffButtonNeedsNoSettingsAndAMailAppIsNotClosedWhileItIsCleared() throws Exception {
        String r = java("ReturnReset.java"), w = method(r, "private static void quickWorker("), p = method(r, "private static void panelStep("), l = method(r, "private static void clearLate(");
        assertTrue("the button is pressed right away and its result waited for before it is decided whether the panel is needed", at(w, "switchOff(plan.hold);") < at(w, "while (!java.util.Collections.disjoint(plan.hold, off) && ") && at(w, "while (!java.util.Collections.disjoint(plan.hold, off) && ") < at(w, "shade = plan.wanted();"));
        assertTrue("... only for apps this return may stop", method(r, "void look(Context app,").contains("hold = tidy ? TidyRules.stopList(") && w.contains("if (tidy && !hold.isEmpty()) switchOff(TidyRules.stopList(null, null, hold, null, tidyFacts(app, guard(app))));"));
        assertTrue("not heard: the real button in the panel; Settings never, because it costs seconds", at(p, "svc.pressInPanel(") < at(p, "svc.forceStopApps(") && p.contains("final java.util.List<String> stay = plan.settings();") && r.contains("if (!OffSwitch.known(p)) l.add(p);") && at(p, "OffSwitch.giveUp(p);") < at(p, "svc.forceStopApps("));
        assertTrue("what is being cleared is not closed in the same moment", at(w, "spare.addAll(plan.clear);") < at(w, "closeApps(app, cards, pocket, shade, new ArrayList<>(spare));") && method(r, "private static void killApps(Context c, boolean pocket, boolean sol, boolean sys, boolean settingsStay, java.util.Collection<String> spare) {").contains("if (spare.contains(pkg)) continue;"));
        assertTrue("a late one is cleared once, soon after the return, only while the game is in front, and never by polling", l.contains("NotifSightings.awaitNews(app, left);") && at(l, "!svc.isForeground(pkg)) { NotifSightings.raiseDirty(app); return; }") < at(l, "panelStep(") && l.split("panelStep\\(", -1).length == 2 && l.contains("LATE_MS"));
        assertTrue("what is posted while the list is read is not lost: the mark goes first", at(w, "NotifSightings.clearDirty(app);") < at(w, "PanelList.read(app);") && at(l, "NotifSightings.clearDirty(app);") < at(l, "PanelList.read(app);") && !p.contains("clearDirty"));
        assertTrue("a tap never reaches the game or the panel under the cover", at(p, "svc.showResetCover();") < at(p, "svc.coverTakesTouches();"));
        assertTrue("an error after the return never starts a second clean-up in the middle of the game", w.contains("try { clearLate(") && w.contains("catch (RuntimeException e)"));
        assertTrue("no cover while Solitaire's picture is taken", at(l, "svc.picturingSolitaire()") < at(l, "panelStep("));
        assertTrue("the panel never stays open when Clear all was not needed any more", p.contains("if (open) app.sendBroadcast(new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));"));
        String c = method(java("TjAccessibilityService.java"), "String clearPanel(");
        assertTrue("nothing left to clear = no search for a button; and an end whatever happens", at(c, "isEmpty()) { left = 0; break; }") < at(c, "android.os.SystemClock.sleep(40);") && at(c, "if (now - t0 >= 6000L) break;") < at(c, "if (pressedAt != 0) {"));
        String n = method(java("NotifSightings.java"), "private static void record(");
        assertTrue("whoever waits is woken after the mark is set", at(n, "putBoolean(\"dirty\", true)") < at(n, "NotifSightings.class.notifyAll();"));
        assertTrue("the helper keeps the button of an app in the list when it hears its notification", java("TjAccessibilityService.java").contains("OffSwitch.heard(getApplicationContext(), event.getPackageName(), event.getParcelableData());"));
    }

    /** Fourth review H4, G1, G2, G3. */
    @Test public void aReturnThatIsCutShortLeavesNothingBehind() throws Exception {
        String r = java("ReturnReset.java"), w = method(r, "private static void quickWorker(");
        int step = at(w, "shadeDone.await(");
        assertTrue("back to Quickstep during the shade step: the cover goes at once", w.indexOf("if (!Mode.isCustom(app)) { coverOff(app); return; }", step) > step);
        assertTrue(method(r, "private static void fallBack(").contains("if (!Mode.isCustom(app)) { coverOff(app); return; }"));
        assertTrue("a shade step without an end ends the return", w.indexOf("if (!ended) { gameUnderneath = false;", step) > step);
        assertTrue("no blank card stays, however the return ended", method(r, "private static void runQuick(").contains("if (me == quickRun.get()) RecentsPush.tidy(app);"));
        assertTrue(method(r, "private static void coverOff(").contains("svc.hideResetCover()"));
        String t = java("TjAccessibilityService.java");
        int prep = at(t, "final boolean prepared = preArmedThisLock;");
        assertTrue("the game counts as standing there only after the lock preparation, asked before the flag is reset", prep < t.indexOf("preArmedThisLock = false; preCleanedThisLock = false;", prep) && t.indexOf("final boolean gameStands = prepared && ", prep) > prep);
        assertTrue("... and at the first unlock after a restart, where no home is started", t.contains("ReturnReset.run(app, false, null, standsInFront(ReturnReset.targetPackage(app)));"));
        assertTrue("the resume call raises the cover only over the home (H3)", method(t, "void coverOldLayout(").contains("if (TjHooks.launcherInFront() && !keyguardLocked()) waitForProfile(why, 0);"));
    }

    /** Third review F6: Android's launch boost is switched on by every blank card and off only by a screen that is resumed afterwards. */
    @Test public void theGameIsStartedAfterTheLastCard() throws Exception {
        String r = java("ReturnReset.java"), w = method(r, "private static void quickWorker(");
        int first = at(w, "RecentsPush.cards(app)"), second = w.indexOf("RecentsPush.cards(app)", first + 1);
        assertTrue("two pushes at most: before the game, and after a visit to Settings", second > 0 && w.indexOf("RecentsPush.cards(app)", second + 1) < 0);
        assertTrue(w.substring(first, second).contains("if (!there) startTarget(app); else if (cards) RecentsPush.tick(app);"));
        assertTrue(w.substring(second).contains("if (settingsVisited && !svc.isForeground(pkg)) startTarget(app); else if (again) RecentsPush.tick(app);"));
        assertFalse("the caller's main thread must not start the game before the cards", method(r, "private static void runQuick(").contains("startTarget("));
        assertFalse("no card may be made anywhere else", (java("ProfileSession.java") + java("TjAccessibilityService.java") + java("RouterActivity.java")).contains("RecentsPush.cards("));
    }

    @Test public void theStepsOnTheMainThreadNeverLeaveTheCover() throws Exception {
        String r = java("ReturnReset.java"), w = method(r, "private static void quickWorker(") + method(r, "private static void quickShade(") + method(r, "private static void fallBack(");
        assertFalse("every step goes through onMain, which catches everything and takes the cover away (third review F5)", w.contains("MAIN.post"));
        assertTrue(method(r, "private static void onMain(").contains("svc.hideResetCover();"));
    }

    @Test public void theOldLayoutIsNeverSeen() throws Exception {
        assertTrue(method(java("RouterActivity.java"), "private boolean startOurs(").contains("cv.coverOldLayout(\"Home press\", true)"));
        assertTrue(method(java("TjHooks.java"), "public static void onLauncherResumed(").contains("cv.coverOldLayout(\"home shown again\", false)"));
        assertTrue("a blank card is never flagged", java("RecentsGuard.java").contains("if (isBlankCard(info)) continue;"));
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

    /** SO3 (Tj, 2026-12-29: blank "Settings" cards in Quickstep's recent apps): a return can leave its cards behind (its process died; Android held their start back until the return was over). */
    @Test public void aQuickstepSessionNeverStartsWithOldBlankCards() throws Exception {
        assertTrue(java("Mode.java").contains("if (quickstepBegins) TaskOrigin.sessionStart(c);"));
        String s = method(java("TaskOrigin.java"), "public static void sessionStart(final Context c) {");
        assertTrue("off the main thread: nothing waits for it", at(s, "new Thread(") < at(s, "RecentsPush.leftOver(app);"));
        assertTrue("whatever became of the snapshot (no shell helper = an early return), and only when the unlock is over", at(s, "if (!ShellHelper.enabled(app)") < at(s, "finally { android.os.SystemClock.sleep(1000); RecentsPush.leftOver(app); }"));
        String p = java("RecentsPush.java"), l = method(p, "static synchronized void leftOver(Context c) {"), t = method(p, "static synchronized int tidy(Context c) {");
        assertTrue("a push whose cards are not counted yet is left alone, or it would count as failed (two of those switch the quick return off)", at(l, "if (judging || Mode.isCustom(c) || ") < at(l, "tidy(c)"));
        String c = method(p, "static synchronized boolean cards(Context c) {"), w = method(p, "static synchronized boolean worked(Context c) {");
        assertTrue(at(c, "if (!usable(app)) return false;") < at(c, "judging = true;") && at(c, "judging = true;") < at(c, "card(app, \"canary\", false);"));
        assertTrue("never left standing", w.contains("judging = false;") && t.contains("judging = false;"));
        assertTrue("nothing but blank cards is ever closed", t.contains("if (!isBlank(t, null)) continue;")
                && method(p, "private static boolean isBlank(ActivityManager.AppTask t, String kind) {").contains("!BlankCardActivity.class.getName().equals(i.getComponent().getClassName())) return false;"));
        assertTrue("one card that has gone already does not save the others", t.contains("try { t.finishAndRemoveTask(); n++; } catch (Throwable x)"));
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
