package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** AD5 (Tj, 2026-11-06): a gesture unlock comes back to the app that was open, not the stock home. */
public class ResumeTargetTest {
    private static final String OWN = "com.tj.launcher", STOCK = "com.android.launcher3";

    @Test public void anAppOpenedInQuickstepWhileUnlockedIsRemembered() { assertTrue(ResumeTarget.remember("com.android.chrome", OWN, STOCK, false, false)); }
    @Test public void nothingIsRememberedInTheCustomLauncher() { assertFalse(ResumeTarget.remember("com.android.chrome", OWN, STOCK, true, false)); }
    @Test public void nothingIsRememberedOnTheLockScreen() { assertFalse(ResumeTarget.remember("com.android.chrome", OWN, STOCK, false, true)); }
    @Test public void ourOwnWindowsTheStockHomeAndTheSystemAreNeverTheApp() {
        assertFalse(ResumeTarget.remember(OWN, OWN, STOCK, false, false));
        assertFalse(ResumeTarget.remember(STOCK, OWN, STOCK, false, false));
        assertFalse(ResumeTarget.remember("android", OWN, STOCK, false, false));
        assertFalse(ResumeTarget.remember("com.android.systemui", OWN, STOCK, false, false));
        assertFalse(ResumeTarget.remember(null, OWN, STOCK, false, false));
        assertFalse(ResumeTarget.remember("", OWN, STOCK, false, false));
    }
    @Test public void theStockHomeMeansNothingToComeBackTo() { assertTrue(ResumeTarget.isStockHome(STOCK, STOCK)); assertFalse(ResumeTarget.isStockHome("com.android.chrome", STOCK)); assertFalse(ResumeTarget.isStockHome(null, STOCK)); }

    @Test public void theGestureStartsTheRememberedApp() { assertEquals("com.android.chrome", ResumeTarget.pick(true, "com.android.chrome", 1_000, 5_000)); }
    @Test public void switchOffMeansTheStockHome() { assertNull(ResumeTarget.pick(false, "com.android.chrome", 1_000, 5_000)); }
    @Test public void nothingRememberedMeansTheStockHome() { assertNull(ResumeTarget.pick(true, null, 1_000, 5_000)); assertNull(ResumeTarget.pick(true, "", 1_000, 5_000)); }
    @Test public void anOldMemoryIsNotBroughtBack() {
        long t = 1_000_000;
        assertEquals("a.b", ResumeTarget.pick(true, "a.b", t, t + ResumeTarget.MAX_AGE_MS));
        assertNull(ResumeTarget.pick(true, "a.b", t, t + ResumeTarget.MAX_AGE_MS + 1));
    }
    @Test public void aClockThatWentBackwardsOrNoTimestampIsNotTrusted() { assertNull(ResumeTarget.pick(true, "a.b", 10_000, 5_000)); assertNull(ResumeTarget.pick(true, "a.b", 0, 5_000)); }
    @Test public void theSwitchKeyIsStable() { assertEquals("resume_qs_app", ResumeTarget.KEY); }

    @Test public void whyNotNamesTheFirstReasonPickAnswersNull() {
        long t = 1_000_000;
        assertEquals("the switch is off", ResumeTarget.whyNot(false, "a.b", t, t + 1));
        assertEquals("no Quickstep app is remembered", ResumeTarget.whyNot(true, null, t, t + 1));
        assertEquals("no Quickstep app is remembered", ResumeTarget.whyNot(true, "", t, t + 1));
        assertEquals("the remembered time is not valid", ResumeTarget.whyNot(true, "a.b", 0, t));
        assertEquals("the remembered time is not valid", ResumeTarget.whyNot(true, "a.b", t, t - 1));
        assertEquals("the remembered app is older than 6 hours", ResumeTarget.whyNot(true, "a.b", t, t + ResumeTarget.MAX_AGE_MS + 1));
        assertEquals("an app is remembered", ResumeTarget.whyNot(true, "a.b", t, t + 5));
        assertNull(ResumeTarget.pick(true, "a.b", t, t - 1));   // consistent with whyNot
    }

    // review RV2 (2026-11-06): one app in front all day must not run out the 6 h clock
    @Test public void theAppStillInFrontAtScreenOffGetsAFreshClock() {
        long first = 1_000, off = first + ResumeTarget.MAX_AGE_MS + 5_000;       // in front for more than 6 h without a window change
        assertEquals(off, ResumeTarget.refreshedAt("a.b", "a.b", first, off));
        assertEquals("a.b", ResumeTarget.pick(true, "a.b", ResumeTarget.refreshedAt("a.b", "a.b", first, off), off + 60_000));
    }
    @Test public void anotherForegroundPackageOrNothingRememberedKeepsTheOldClock() {
        assertEquals(1_000, ResumeTarget.refreshedAt("a.b", "c.d", 1_000, 9_000));
        assertEquals(1_000, ResumeTarget.refreshedAt("a.b", null, 1_000, 9_000));
        assertEquals(1_000, ResumeTarget.refreshedAt(null, "a.b", 1_000, 9_000));
        assertEquals(1_000, ResumeTarget.refreshedAt("", "", 1_000, 9_000));
    }

    // ---- DL1: the fold of the usage events of a quiet stretch
    private static final ResumeTarget.Launchable ALL = new ResumeTarget.Launchable() { @Override public boolean is(String pkg) { return !pkg.startsWith("no.icon."); } };
    private static final String HOME_CLS = "com.android.launcher3.Launcher";

    /** the fold with no class names (an app's class never matters), our home activity named HOME_CLS */
    private static ResumeTarget.Folded fold(String rem, long at, long[] t, String[] p, ResumeTarget.Launchable l) { return ResumeTarget.foldQuiet(rem, at, t, p, null, OWN, HOME_CLS, STOCK, l); }

    @Test public void theLastAppResumedDuringTheQuietStretchIsTheRememberedOne() {
        ResumeTarget.Folded f = fold("old.app", 100, new long[] {1000, 2000, 3000}, new String[] {"first.app", "second.app", "third.app"}, ALL);
        assertEquals("third.app", f.pkg); assertEquals(3000, f.at); assertEquals("third.app", f.lastPkg);
    }
    @Test public void noEventsKeepWhatWasRememberedAtTheStart() {
        ResumeTarget.Folded f = fold("old.app", 100, new long[0], new String[0], ALL);
        assertEquals("old.app", f.pkg); assertEquals(100, f.at); assertNull(f.lastPkg);
        f = fold(null, 0, null, null, ALL);
        assertEquals(null, f.pkg);
    }
    @Test public void goingHomeForgetsAndTheNextAppRemembersAgain() {
        ResumeTarget.Folded f = ResumeTarget.foldQuiet("old.app", 100, new long[] {1000, 2000}, new String[] {OWN, "next.app"}, new String[] {HOME_CLS, "x.Main"}, OWN, HOME_CLS, STOCK, ALL);
        assertEquals("next.app", f.pkg);
        f = fold("old.app", 100, new long[] {1000, 2000}, new String[] {"next.app", STOCK}, ALL);
        assertNull("the stock home last = went home", f.pkg); assertEquals("the foreground package is the stock home", STOCK, f.lastPkg);
        f = ResumeTarget.foldQuiet("old.app", 100, new long[] {1000}, new String[] {OWN}, new String[] {HOME_CLS}, OWN, HOME_CLS, STOCK, ALL);
        assertNull("our launcher home resuming = went home (what TjHooks tells the service)", f.pkg); assertEquals(OWN, f.lastPkg);
    }
    @Test public void ourOtherActivitiesChangeNothingAsOnTheEventPath() {
        // review of DL1: rememberQuickstepApp ignores a window of our own package; only the launcher home (quickstepHomeReached) forgets
        ResumeTarget.Folded f = ResumeTarget.foldQuiet("old.app", 100, new long[] {1000, 2000}, new String[] {OWN, OWN}, new String[] {"com.tj.launcher.ControlActivity", "com.tj.launcher.RouterActivity"}, OWN, HOME_CLS, STOCK, ALL);
        assertEquals("old.app", f.pkg); assertEquals(100, f.at); assertEquals("it is still the last package in front", OWN, f.lastPkg);
        f = ResumeTarget.foldQuiet("old.app", 100, new long[] {1000}, new String[] {OWN}, null, OWN, HOME_CLS, STOCK, ALL);
        assertEquals("a class that is not known is not the home: nothing is forgotten", "old.app", f.pkg);
    }
    @Test public void systemWindowsKeyboardsAndAppsWithoutAnIconChangeNothing() {
        ResumeTarget.Folded f = fold("old.app", 100, new long[] {1, 2, 3, 4, 5, 6}, new String[] {"com.android.systemui", "android", "com.google.android.inputmethod.latin", "some.keyboard.app", "no.icon.dialog", ""}, ALL);
        assertEquals("old.app", f.pkg); assertEquals(100, f.at);
        assertEquals("android and the icon-less dialog still came to the front", "no.icon.dialog", f.lastPkg);
    }
    @Test public void aLaunchableCheckThatIsMissingDoesNotBlockTheApp() {
        ResumeTarget.Folded f = fold(null, 0, new long[] {7}, new String[] {"no.icon.app"}, null);
        assertEquals("no.icon.app", f.pkg);
    }
    @Test public void unevenArraysAreReadAsFarAsBothGo() {
        ResumeTarget.Folded f = fold(null, 0, new long[] {1, 2, 3}, new String[] {"a.b"}, ALL);
        assertEquals("a.b", f.pkg); assertEquals(1, f.at);
    }
}
