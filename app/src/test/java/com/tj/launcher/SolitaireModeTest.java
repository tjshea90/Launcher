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
 * source. HS7 (v0.9.38): the emulator section sp now plays it with Calendar standing in for Solitaire (menu over the app, Home, Recents, both patches on).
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

    /** HS6 (Tj, 2026-12-14): the screenshot was taken but the menu showed the replacement card. Every screenshot of Solitaire is kept now; only a menu opened after the request keeps one out. */
    @Test public void everyScreenshotOfSolitaireIsKept() throws Exception {
        assertTrue("menu opened after the request", SolitaireMode.menuSinceAsked(5000, 4000));
        assertTrue("menu opened at the request", SolitaireMode.menuSinceAsked(4000, 4000));
        assertFalse("menu closed long before the request", SolitaireMode.menuSinceAsked(1000, 4000));
        String s = read("TjAccessibilityService.java");
        int a = s.indexOf("private void solShotObserved()"), b = s.indexOf("private void solCalFinish(boolean ok", a);
        assertTrue(a > 0 && b > a);
        String ingest = s.substring(a, b);
        assertFalse("no refusal for cards under the slot (v0.9.36 threw those crops away)", ingest.contains("uniformEnough("));
        assertFalse("no colour test for the menu (white cards look like the menu's panel)", ingest.contains("looksLikeMenu("));
        assertFalse(ingest.contains("sol_cal_refused"));
        assertTrue("the menu is kept out by time", ingest.contains("SolitaireMode.menuSinceAsked(menuUpAtMs, solCalLastStartUp)"));
        assertTrue("the crop is stored", ingest.contains("SolitaireShot.save(app, rot, crop, sig, cr[0], cr[1])"));
        assertFalse("v0.9.36's refused crops left no 'refused today' to wait for", s.contains("solRefusedToday("));
        assertFalse("a fresh day counter: the update may calibrate today", "sol_cal_day".equals(SolitaireMode.CAL_DAY_KEY));
    }

    /** HS6: the menu's place is measured again at every opening and moves by 1-2 px; that must not throw the crop away (v0.9.36 had the exact window in the signature). */
    @Test public void signatureAndMeta() {
        String a = SolitaireMode.sig("p", 5, 0, 600, 1024);
        assertFalse(a.equals(SolitaireMode.sig("p", 6, 0, 600, 1024)));   // the app was updated
        assertFalse(a.equals(SolitaireMode.sig("p", 5, 1, 600, 1024)));   // rotation
        assertFalse(a.equals(SolitaireMode.sig("p", 5, 0, 1024, 600)));   // display size
        assertFalse(a.equals(SolitaireMode.sig("q", 5, 0, 600, 1024)));   // another target app
        // a crop = window (450,560)-(582,705) + 24 px margin
        String meta = SolitaireShot.meta(a, 426, 536, 180, 193);
        int[] p = SolitaireShot.metaPos(meta, a);
        assertTrue(p != null && p[0] == 426 && p[1] == 536 && p[2] == 180 && p[3] == 193);
        assertTrue("the window it was taken for", SolitaireShot.metaFits(meta, a, 450, 560, 582, 705));
        assertTrue("the menu re-measured 2 px off", SolitaireShot.metaFits(meta, a, 452, 558, 584, 707));
        assertFalse("the menu really moved (font size): taken again", SolitaireShot.metaFits(meta, a, 450, 600, 582, 745));
        assertFalse("another signature", SolitaireShot.metaFits(meta, a + "x", 450, 560, 582, 705));
        assertTrue("a v0.9.36 meta (no size, window in the signature) is no match", SolitaireShot.metaPos(a + "|450,560,582,705#426#536", a + "|450,560,582,705") == null);
        assertTrue(SolitaireShot.metaPos("", a) == null);
        assertTrue(SolitaireShot.metaPos(meta, "") == null);
        assertTrue(SolitaireShot.metaPos(a + "#1#2#0#5", a) == null);
        assertTrue(SolitaireShot.metaPos(a + "#1#2#x#5", a) == null);
        // the patch path end to end (pure part): a stored crop + a wobbled menu = the patch window may exist, no calibration
        SolitaireMode.PatchFacts f = ready(); f.cropValid = SolitaireShot.metaFits(meta, a, 452, 558, 584, 707);
        assertEquals("", SolitaireMode.patchWhyNot(f));
        assertFalse(SolitaireMode.needsCalibration(f));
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

    @Test public void aPictureThatWasAskedFor() {   // SB1 (Tj, 2026-12-23: "add one feature to recalibrate (Take a new photo) the solitaire patch")
        assertEquals(SolitaireMode.FRONT_SETTLE_MS, SolitaireMode.frontWaitMs(0));
        assertEquals(1000, SolitaireMode.frontWaitMs(SolitaireMode.FRONT_SETTLE_MS - 1000));
        assertEquals(0, SolitaireMode.frontWaitMs(Long.MAX_VALUE));
        assertTrue("no daily limit, no minute between two", SolitaireMode.askAllowed(SolitaireMode.ASK_GAP_MS, 60_000, 60_000, false, true));
        assertFalse("the last try was a moment ago", SolitaireMode.askAllowed(SolitaireMode.ASK_GAP_MS - 1, 60_000, 60_000, false, true));
        assertFalse("the power menu was just open", SolitaireMode.askAllowed(Long.MAX_VALUE, 2999, 60_000, false, true));
        assertFalse("the screen just came on", SolitaireMode.askAllowed(Long.MAX_VALUE, 60_000, 500, false, true));
        assertFalse(SolitaireMode.askAllowed(Long.MAX_VALUE, 60_000, 60_000, true, true));
        assertFalse(SolitaireMode.askAllowed(Long.MAX_VALUE, 60_000, 60_000, false, false));
    }
    @Test public void aPictureThatWasAskedForIsWired() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertTrue("a stored picture does not stop it", s.contains("if (!solNeedsCal && !(ask && pictured)) return;"));
        assertTrue("it starts while the old picture is in use", s.contains("if (targetIsApp && !solCalRunning && Features.getInt(this, SolitaireMode.ASK_KEY, 0) > 0"));
        assertTrue("counted when it starts", s.contains("if (ask) Features.setIntAsync(this, SolitaireMode.ASK_KEY, askLeft - 1); else solCalStartsToday(true);"));
        assertTrue("done = not asked for any more", s.contains("if (ok) { Features.setIntAsync(this, SolitaireMode.ASK_KEY, 0);"));
    }
    @Test public void wiringInTheService() throws Exception {
        String s = read("TjAccessibilityService.java");
        assertTrue("plain PIN unlock", s.contains("ReturnReset.openSolitaireAfterUnlock(app)"));
        assertTrue("no home curtain before Solitaire", s.contains("!SolitaireMode.curtainAllowed(SolitaireMode.on(this))"));
        assertTrue("the third flavour is chosen", s.contains("if (solReal != null) { targetIsLock = true; targetIsApp = true; return solReal; }"));
        assertTrue("HS6: the crop is valid when it covers the window (not for one exact window)", s.contains("SolitaireShot.has(this, rotation(), solSig(tgt), win.left, win.top, win.right, win.bottom)"));
        assertTrue("HS6: the stored crop is loaded with the window-free signature", s.contains("SolitaireShot.load(this, rotation(), solSig(tgt))"));
        assertTrue("HS6: a crop that no longer covers the window is taken again", s.contains("if (!PatchShot.covers(l.left, l.top, l.bmp.getWidth(), l.bmp.getHeight(), rect.left, rect.top, rect.right, rect.bottom)) {"));
        assertTrue("cardless over Solitaire only with its crop", s.contains("return !homePatchReady() && !appPatchReady();"));
        assertTrue("no crop = the card over the whole panel", s.contains("if ((patchHomeMode || patchAppMode) && !patchRestable) return full;"));
        assertTrue("never resting over the live game", s.contains("else if (patchAppMode) { patchRestable = patchShotBmp != null; vis = false; }"));
        assertTrue("the lock calibration never runs for it", s.contains("if (!patchLockMode || patchHomeMode || patchAppMode || patchView == null || calBusy || lockBmp == null) return;"));
        assertTrue("a keyguard-class event while unlocked does not hide it", s.contains("if ((patchHomeMode || patchAppMode) && !keyguardLockedFast()) return;"));
        assertTrue("the screenshot is routed to the Solitaire calibration", s.contains("if (solCalRunning) { try { solShotObserved(); }"));
        assertTrue("HS7 root cause: our own overlay windows never become 'the app in front'", s.contains("if (pk.equals(getPackageName()) && !ownActivity(e.getClassName().toString())) return;"));
        assertTrue("HS7: the window list puts a wrong 'in front' right", s.contains("f.targetInFront = tgt != null && (tgt.equals(fgPkg) || healFront(tgt));"));
        int cw = s.indexOf("private boolean cardWanted()");
        assertTrue(cw > 0);
        assertTrue("HS7: never the redrawn card while Solitaire is in front (the FIRST test of cardWanted)", s.indexOf("if (patchAppMode || solitaireFront()) return false;", cw) - cw < 400);
        assertTrue("HS7: the patch goes in the same event that says Solitaire left", s.contains("handler.removeCallbacks(layerRefresh); refreshLayers(); }"));
        assertTrue("HS7 (Tj 07:37Z): home and Solitaire patches switch in place, without a new window", s.contains("private boolean swapFlavour(Rect want, boolean toApp)"));
        int a = s.indexOf("private Rect appPatchTarget()");
        assertTrue(a > 0);
        assertTrue("the switch is the first test (zero cost while OFF)", s.indexOf("if (!SolitaireMode.on(this)) return null;", a) - a < 200);
    }
}
