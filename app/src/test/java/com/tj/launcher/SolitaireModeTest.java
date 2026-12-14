package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/**
 * HS5 (v0.9.36): Solitaire mode. The pure rules are tested for real; the Android-only wiring (the return's ending, the clean-up guard, the unlock, the boot start, the patch flavour) is pinned in the
 * source, because the behaviour itself can only be judged on the tablet (no CI emulator section is written for it: the CI image has no Solitaire app).
 */
public class SolitaireModeTest {
    private static String read(String rel) throws Exception {
        File f = new File("src/main/java/com/tj/launcher/" + rel);
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/" + rel);
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    @Test public void switchIsOffByDefault() {
        assertFalse(SolitaireMode.defaultOn());
        assertEquals("solitaire_mode", SolitaireMode.KEY);
        assertFalse("never the old startup_open key (its default is ON)", SolitaireMode.KEY.equals(TjHooks.STARTUP_KEY));
    }

    @Test public void autoOpenKeepsTheOldRuleWhenOff() {
        // OFF: exactly v0.9.35 (!cleanStart && startupOpen)
        assertFalse(SolitaireMode.autoOpen(false, true, true));
        assertTrue(SolitaireMode.autoOpen(false, false, true));
        assertFalse(SolitaireMode.autoOpen(false, false, false));
        assertFalse(SolitaireMode.autoOpen(false, true, false));
        // ON: always, whatever the clean start and the old switch say
        assertTrue(SolitaireMode.autoOpen(true, true, true));
        assertTrue(SolitaireMode.autoOpen(true, true, false));
        assertTrue(SolitaireMode.autoOpen(true, false, false));
    }

    @Test public void theReturnEndsInSolitaireOnlyInSolitaireMode() {
        assertEquals(SolitaireMode.END_HOME, SolitaireMode.ending(false, true));
        assertEquals(SolitaireMode.END_APP, SolitaireMode.ending(false, false));
        assertEquals(SolitaireMode.END_SOLITAIRE, SolitaireMode.ending(true, true));    // a tidy / pocket / clean-start clean-up still ends in Solitaire
        assertEquals(SolitaireMode.END_SOLITAIRE, SolitaireMode.ending(true, false));
    }

    @Test public void theCleanUpNeverClosesSolitaireInSolitaireMode() {
        assertFalse(SolitaireMode.mayClose(true, "com.x.solitaire", "com.x.solitaire", true));
        assertTrue(SolitaireMode.mayClose(true, "com.x.solitaire", "com.other", true));
        assertFalse(SolitaireMode.mayClose(true, "com.x.solitaire", "com.other", false));      // the old guard still decides for every other app
        assertTrue("OFF: the old guard alone", SolitaireMode.mayClose(false, "com.x.solitaire", "com.x.solitaire", true));
        assertTrue(SolitaireMode.mayClose(true, null, "com.x.solitaire", true));               // no target found: nothing special
        assertTrue(SolitaireMode.keepsTarget(true, true));
        assertTrue(SolitaireMode.keepsTarget(false, false));
        assertFalse(SolitaireMode.keepsTarget(false, true));
    }

    @Test public void primeCurtainAnimationAndDelayFollowTheSwitch() {
        assertTrue(SolitaireMode.primeWanted(false, "tile"));
        assertFalse(SolitaireMode.primeWanted(true, "tile"));
        assertFalse(SolitaireMode.primeWanted(false, null));
        assertTrue(SolitaireMode.curtainAllowed(false));
        assertFalse(SolitaireMode.curtainAllowed(true));
        assertTrue(SolitaireMode.noAnimation(true));
        assertFalse(SolitaireMode.noAnimation(false));
        assertEquals(350L, SolitaireMode.startupDelayMs(false));
        assertEquals(0L, SolitaireMode.startupDelayMs(true));
    }

    private static SolitaireMode.PatchFacts ready() {
        SolitaireMode.PatchFacts f = new SolitaireMode.PatchFacts();
        f.modeOn = f.coverMode = f.customMode = f.unlocked = f.targetKnown = f.targetInFront = f.rectKnown = f.cropValid = true;
        return f;
    }

    @Test public void patchWindowRules() {
        assertEquals("", SolitaireMode.patchWhyNot(ready()));
        SolitaireMode.PatchFacts f = ready(); f.modeOn = false; assertFalse(SolitaireMode.patchWhyNot(f).isEmpty()); assertFalse(SolitaireMode.needsCalibration(f));
        f = ready(); f.unlocked = false; assertFalse(SolitaireMode.patchWhyNot(f).isEmpty());
        f = ready(); f.targetInFront = false; assertFalse(SolitaireMode.patchWhyNot(f).isEmpty()); assertFalse(SolitaireMode.needsCalibration(f));
        f = ready(); f.coverMode = false; assertFalse(SolitaireMode.patchWhyNot(f).isEmpty()); assertFalse(SolitaireMode.needsCalibration(f));
        f = ready(); f.cropValid = false; assertFalse(SolitaireMode.patchWhyNot(f).isEmpty()); assertTrue("only the crop missing = calibrate", SolitaireMode.needsCalibration(f));
        f.calibrating = true; assertFalse(SolitaireMode.needsCalibration(f));
        f = ready(); f.cropValid = false; f.rectKnown = false; assertFalse("the menu's place must be learned first", SolitaireMode.needsCalibration(f));
    }

    @Test public void calibrationIsRareAndQuiet() {
        assertTrue(SolitaireMode.calAllowed(0, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, false, true));
        assertFalse("permission", SolitaireMode.calAllowed(0, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, false, false));
        assertFalse("another calibration", SolitaireMode.calAllowed(0, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, true, true));
        assertFalse("day limit", SolitaireMode.calAllowed(SolitaireMode.CAL_MAX_PER_DAY, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, false, true));
        assertFalse("gap", SolitaireMode.calAllowed(1, SolitaireMode.CAL_MIN_GAP_MS - 1, Long.MAX_VALUE, Long.MAX_VALUE, false, true));
        assertFalse("menu a moment ago", SolitaireMode.calAllowed(0, Long.MAX_VALUE, 2999, Long.MAX_VALUE, false, true));
        assertFalse("screen just on", SolitaireMode.calAllowed(0, Long.MAX_VALUE, Long.MAX_VALUE, SolitaireMode.CAL_SETTLE_MS - 1, false, true));
    }

    @Test public void onlyAStillTableIsStored() {
        assertTrue(SolitaireMode.uniformEnough(3, 4, 2));
        assertTrue(SolitaireMode.uniformEnough(SolitaireMode.UNIFORM_MAX_SD, 0, 0));
        assertFalse(SolitaireMode.uniformEnough(40, 4, 2));
        assertFalse(SolitaireMode.uniformEnough(2, 2, SolitaireMode.UNIFORM_MAX_SD + 0.1));
    }

    @Test public void signatureAndMeta() {
        String a = SolitaireMode.sig("p", 5, 0, 600, 1024, 1, 2, 3, 4);
        assertFalse(a.equals(SolitaireMode.sig("p", 6, 0, 600, 1024, 1, 2, 3, 4)));   // the app was updated
        assertFalse(a.equals(SolitaireMode.sig("p", 5, 1, 600, 1024, 1, 2, 3, 4)));   // rotation
        assertFalse(a.equals(SolitaireMode.sig("p", 5, 0, 600, 1024, 1, 2, 3, 5)));   // the menu moved
        assertTrue(SolitaireShot.metaMatches(a + "#10#20", a));
        assertFalse(SolitaireShot.metaMatches(a + "#10#20", a + "x"));
        assertFalse(SolitaireShot.metaMatches("", a));
        assertFalse(SolitaireShot.metaMatches(a + "#10#20", ""));
        assertFalse(SolitaireShot.metaMatches("#1", a));
    }

    @Test public void wiringInTheReturn() throws Exception {
        String rr = read("ReturnReset.java");
        assertTrue(rr.contains("SolitaireMode.autoOpen(SolitaireMode.on(c), cleanStart(c), Features.get(c, TjHooks.STARTUP_KEY, true))"));
        assertTrue("the guard keeps Solitaire", rr.contains("SolitaireMode.mayClose(sol, keep, pkg, ResetPolicy.shouldKill(pkg, self, stockPkg, ime))"));
        assertTrue("the clean start no longer vetoes Solitaire mode", rr.contains("if (!solitaire && cleanStart(c)) { settleHome(c); return; }"));
        assertTrue(rr.contains("case SolitaireMode.END_SOLITAIRE: openApp(app, true); break;"));
        assertFalse("every ending goes through finalStep", rr.contains("if (clean) settleHome(app); else openApp(app);"));
        assertTrue("the tidy without the helper ends in finalStep too", rr.contains("finalStep(app, true, sol);"));
        assertTrue(rr.contains("SolitaireMode.noAnimation(solitaire) ? Intent.FLAG_ACTIVITY_NO_ANIMATION : 0"));
        String ps = read("ProfileSession.java");
        assertTrue("no prime when the return ends in Solitaire", ps.contains("if (SolitaireMode.primeWanted(SolitaireMode.on(app), pocketVia))"));
        String th = read("TjHooks.java");
        assertTrue("boot / restart", th.contains("SolitaireMode.startupDelayMs(SolitaireMode.on(c))"));
        String ca = read("ControlActivity.java");
        assertTrue(ca.contains("Features.set(ControlActivity.this, SolitaireMode.KEY, v); } });"));
    }

    @Test public void wiringInTheService() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertTrue("plain PIN unlock", s.contains("ReturnReset.openSolitaireAfterUnlock(app)"));
        assertTrue("no home curtain before Solitaire", s.contains("!SolitaireMode.curtainAllowed(SolitaireMode.on(this))"));
        assertTrue("the third flavour is chosen", s.contains("if (solReal != null) { targetIsLock = true; targetIsApp = true; return solReal; }"));
        assertTrue("cardless over Solitaire only with its crop", s.contains("return !homePatchReady() && !appPatchReady();"));
        assertTrue("no crop = the card over the whole panel", s.contains("if ((patchHomeMode || patchAppMode) && !patchRestable) return full;"));
        assertTrue("never resting over the live game", s.contains("else if (patchAppMode) { patchRestable = patchShotBmp != null; vis = false; }"));
        assertTrue("the lock calibration never runs for it", s.contains("if (!patchLockMode || patchHomeMode || patchAppMode || patchView == null || calBusy || lockBmp == null) return;"));
        assertTrue("a keyguard-class event while unlocked does not hide it", s.contains("if ((patchHomeMode || patchAppMode) && !keyguardLockedFast()) return;"));
        assertTrue("the screenshot is routed to the Solitaire calibration", s.contains("if (solCalRunning) { try { solShotObserved(); }"));
        int a = s.indexOf("private Rect appPatchTarget()");
        assertTrue(a > 0);
        assertTrue("the switch is the first test (zero cost while OFF)", s.indexOf("if (!SolitaireMode.on(this)) return null;", a) - a < 200);
    }
}
