package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;

/** SB1: one brightness per patch; a patch without its own value looks exactly as before the update. */
public class PatchToneTest {
    private static final int NO = PatchTone.UNSET;

    @Test public void withoutAnOwnValueTheTwoOlderSettingsKeepTheirExactEffect() {
        assertEquals(1f, PatchTone.factor(NO, 0, 0, false), 0f);
        assertEquals((1f + 4 / 100f) * (1f - 6 / 100f), PatchTone.factor(NO, -6, 4, false), 0f);
        assertEquals(-2, PatchTone.percent(NO, -6, 4, false));
        assertEquals("a tint the patch did without before: the old correction made up for it", 1f, PatchTone.factor(NO, 6, 4, true), 0f);
        assertEquals(0, PatchTone.percent(NO, 6, 4, true));
    }

    @Test public void anOwnValueStandsAlone() {
        for (boolean fresh : new boolean[] { false, true }) {
            assertEquals(1.07f, PatchTone.factor(7, -6, 4, fresh), 1e-6f);
            assertEquals(7, PatchTone.percent(7, -6, 4, fresh));
            assertEquals("0 is a value too", 1f, PatchTone.factor(0, -6, 4, fresh), 0f);
        }
        assertEquals(PatchTone.MAX, PatchTone.percent(900, 0, 0, false));
        assertEquals(PatchTone.MIN, PatchTone.percent(-900, 0, 0, false));
        assertEquals(PatchTone.MAX, PatchTone.clamp(PatchTone.MAX + 1));
    }

    @Test public void threeDifferentKeys() {
        java.util.Set<String> k = new java.util.HashSet<>();
        for (int p : new int[] { PatchTone.LOCK, PatchTone.HOME, PatchTone.SOLITAIRE }) { k.add(PatchTone.key(p)); assertTrue(PatchTone.isKey(PatchTone.key(p))); }
        assertEquals(3, k.size());
        assertFalse(PatchTone.isKey("patch_dim_pct")); assertFalse(PatchTone.isKey(null));
    }

    @Test public void theVolumeKeysStopByThemselves() {
        long now = 1_000_000_000L;
        assertTrue(PatchTone.tuning(now + PatchTone.TUNE_MS, now));
        assertFalse(PatchTone.tuning(now, now));
        assertFalse(PatchTone.tuning(0, now));
        assertFalse("the clock was set back: not on for days", PatchTone.tuning(now + PatchTone.TUNE_MS + 1, now));
    }

    @Test public void wiring() throws Exception {
        String s = read("TjAccessibilityService.java"), c = read("ControlActivity.java"), sol = read("SolitaireShot.java");
        assertTrue("a key costs one comparison while the adjustment is off", s.contains("if (ev != null && tuneUntil != 0 && tuneKey(ev)) return true;"));
        assertTrue("a key is consumed only with the menu open over a visible patch", s.contains("overlayShown && !closing && patchView != null && patchView.getAlpha() > 0.5f; }"));
        assertTrue("a worked-out look is no measurement: the lock screen is still measured once", s.contains("st.haveMeasurement = scrimExact || scrimStored();"));
        assertTrue("the resting photo stays the real pixels", s.contains("if (rest) setDim(p, restDim(true)); else setOpenLook(p, fadeProgress());"));
        assertTrue("three separate rows", c.contains("PatchTone.LOCK);") && c.contains("PatchTone.HOME);") && c.contains("if (sol) toneStepper(\"Solitaire patch brightness\", PatchTone.SOLITAIRE);"));
        assertFalse("the two shared settings have no row any more", c.contains("PATCH_DIM_KEY") || c.contains("PATCH_SCRIM_KEY"));
        assertFalse("asking for a new picture never throws the old one away", c.contains("SolitaireShot.forget") || c.contains("SolitaireShot.invalidate"));
        assertTrue("a picture replaces the old one only when it is completely written", sol.contains("if (!tmp.renameTo(f))"));
    }

    private static String read(String name) throws Exception {
        java.nio.file.Path p = Paths.get("src/main/java/com/tj/launcher", name);
        if (!Files.exists(p)) p = Paths.get("app/src/main/java/com/tj/launcher", name);
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }
}
