package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** SO2: an app that holds on is switched off by the button of its own notification ({@link OffSwitch}). */
public class OffSwitchTest {
    @Test public void onlyAppsWhoseButtonIsKnown() {
        assertTrue(OffSwitch.known("com.tj.swell"));
        assertFalse(OffSwitch.known("com.tj.linkmeter"));
        assertFalse(OffSwitch.known("com.microsoft.office.outlook"));
        assertFalse(OffSwitch.known(null));
    }

    @Test public void theButtonIsFoundByItsWordsAndNoOther() {
        CharSequence[] swell = { "Quieter", "Louder", "Turn off" };
        assertEquals(2, OffSwitch.pick(swell, "Turn off"));
        assertEquals("some versions of Android write buttons in capitals", 2, OffSwitch.pick(new CharSequence[] { "QUIETER", null, " TURN OFF " }, "Turn off"));
        assertEquals("part of the words is not the button", -1, OffSwitch.pick(new CharSequence[] { "Turn off sound", "Off" }, "Turn off"));
        assertEquals(-1, OffSwitch.pick(null, "Turn off"));
        assertEquals(-1, OffSwitch.pick(swell, null));
        assertEquals(-1, OffSwitch.pick(swell, " "));
    }

    @Test public void itGetsMoreThanAMomentButLessThanSettingsWouldTake() { assertTrue(OffSwitch.GONE_MS >= 1000 && OffSwitch.GONE_MS <= 2000); }
}
