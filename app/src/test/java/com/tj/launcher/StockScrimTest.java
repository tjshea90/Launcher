package com.tj.launcher;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** SB1: the stock menu's dimming worked out from Android 10's own source must be what the tablet itself measured on 2026-11-07. */
public class StockScrimTest {
    private static final int TEXT = StockScrim.HINT_DARK_TEXT, THEME = StockScrim.HINT_DARK_THEME;

    @Test public void theTabletsOwnMeasurementIsReproduced() {   // research: scale 0.7999 / 0.8001 / 0.8002, offset 6.01 / 6.99 / 6.98, rms 0.28 (a dark wallpaper)
        ScrimFit.Transform t = StockScrim.look(THEME, false);
        assertArrayEquals(new float[] { 0.7999f, 0.8001f, 0.8002f }, t.s, 0.0005f);
        assertArrayEquals(new float[] { 6.01f, 6.99f, 6.98f }, t.o, 0.05f);
        // what the patch missed without a measurement: black stayed black, the screen around it did not
        assertArrayEquals(new float[] { 0, 0, 0 }, StockScrim.PLAIN.o, 0f);
    }

    @Test public void theColourFollowsTheWallpapersHintsAndTheTheme() {
        assertEquals(0x000000, StockScrim.colour(0, false));
        assertEquals(0x202124, StockScrim.colour(0, true));
        assertEquals(0x202124, StockScrim.colour(THEME, false));
        assertEquals(0xDADCE0, StockScrim.colour(TEXT, false));
        assertEquals("dark text wins (Tonal.applyFallback asks it first), in night mode too", 0xDADCE0, StockScrim.colour(TEXT | THEME, true));
        assertArrayEquals(new float[] { 44, 44, 45 }, StockScrim.look(TEXT, false).o, 0f);
        assertNull("nothing is guessed while the hints are not known", StockScrim.look(StockScrim.UNKNOWN, true));
    }

    @Test public void aMeasurementOfTheOtherThemeIsCorrectedOnlyWhenTheColourDependsOnIt() {
        ScrimFit.Transform m = new ScrimFit.Transform(new float[] { .8f, .8f, .8f }, new float[] { .2f, -.1f, 0 }, 9000, .3);
        assertArrayEquals(new float[] { 6.2f, 6.9f, 7 }, StockScrim.forTheme(m, false, true, 0).o, 0.001f);
        assertSame("same theme", m, StockScrim.forTheme(m, true, true, 0));
        assertSame("a dark wallpaper has the dark colour in both themes", m, StockScrim.forTheme(m, false, true, THEME));
        assertSame("hints not known", m, StockScrim.forTheme(m, false, true, StockScrim.UNKNOWN));
        assertNull(StockScrim.forTheme(null, false, true, 0));
    }

    @Test public void theSignatureOfAnotherRotation() {
        String up = PatchShot.sig(42, 0, 600, 1024);
        assertEquals(PatchShot.sig(42, 1, 1024, 600), StockScrim.sigAt(up, 1));
        assertEquals(PatchShot.sig(42, 2, 600, 1024), StockScrim.sigAt(up, 2));
        assertEquals(up, StockScrim.sigAt(PatchShot.sig(42, 3, 1024, 600), 0));
        assertEquals("42", StockScrim.idOf(up));
        for (String bad : new String[] { null, "", "42", "42|r0", "42|x|600x1024" }) assertNull(StockScrim.sigAt(bad, 1));
        assertEquals("", StockScrim.idOf(null));
    }

    @Test public void storedHintsBelongToOneWallpaper() {
        assertEquals(2, StockScrim.storedHints("42#2", "42"));
        assertEquals(0, StockScrim.storedHints("42#0", "42"));
        for (String s : new String[] { "", null, "41#2", "42", "42#", "42#x" }) assertEquals(StockScrim.UNKNOWN, StockScrim.storedHints(s, "42"));
    }

    @Test public void sameLookIsTheSamePicture() {
        assertTrue(StockScrim.sameAs(StockScrim.look(0, false), StockScrim.PLAIN));
        assertFalse(StockScrim.sameAs(StockScrim.look(THEME, false), StockScrim.PLAIN));
        assertEquals("0.800 of the brightness, tint +6 / +7 / +7 (worked out from the wallpaper)", StockScrim.describe(StockScrim.look(THEME, false), "worked out from the wallpaper"));
        assertTrue(StockScrim.describe(null, "why").contains("no tint (why)"));
    }

    @Test public void defaults() { assertTrue(StockScrim.defaultOn(false)); assertFalse("the older emulator sections keep their premises", StockScrim.defaultOn(true)); }
}
