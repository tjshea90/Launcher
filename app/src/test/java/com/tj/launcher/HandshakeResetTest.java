package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** HS1: the double erase is switched on ONCE; if Tj turns it off afterwards it stays off, also after a "Restore everything" that clears the feature switches. */
public class HandshakeResetTest {
    /** Two separate stores, like on the tablet: the feature switches (cleared by Restore everything) and the once-file (never cleared by the app). */
    static final class Fake implements HandshakeReset.Store {
        Boolean erase2 = null;      // null = not stored (the code default, ON, applies)
        boolean marker = false;
        int writes = 0;
        @Override public boolean done() { return marker; }
        @Override public void markDone() { marker = true; }
        @Override public void switchDoubleEraseOn() { erase2 = true; writes++; }
        void restoreEverything() { erase2 = null; }   // Features.allOff: the switches go, the once-file stays
    }

    @Test public void firstStartSwitchesTheDoubleEraseOn() {
        Fake f = new Fake();
        f.erase2 = false;           // Tj had turned it off and forgot which method is on
        assertTrue(HandshakeReset.apply(f));
        assertEquals(Boolean.TRUE, f.erase2);
        assertTrue(f.marker);
    }

    @Test public void turnedOffAgainStaysOffOverRestartsAndUpdates() {
        Fake f = new Fake();
        HandshakeReset.apply(f);
        f.erase2 = false;           // Tj switches it off in Launcher control
        for (int start = 0; start < 5; start++) assertFalse(HandshakeReset.apply(f));
        assertEquals(Boolean.FALSE, f.erase2);
        assertEquals(1, f.writes);
    }

    @Test public void restoreEverythingDoesNotReArmIt() {
        Fake f = new Fake();
        HandshakeReset.apply(f);
        f.restoreEverything();
        f.erase2 = false;           // switched off again after the restore
        assertFalse(HandshakeReset.apply(f));
        assertEquals(Boolean.FALSE, f.erase2);
    }

    @Test public void theMarkerIsNotAFeatureSwitch() {
        assertFalse(HandshakeReset.DONE_KEY.startsWith("unlock_m_"));
        assertFalse("tj_features".equals(HandshakeReset.PREFS));   // Features.allOff clears tj_features
        assertEquals("unlock_m_erase2", UnlockMethods.Method.ERASE2.prefKey());
    }
}
