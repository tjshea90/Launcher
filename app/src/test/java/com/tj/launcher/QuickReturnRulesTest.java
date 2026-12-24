package com.tj.launcher;

import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** SO1: the pure rules of "Solitaire first". */
public class QuickReturnRulesTest {
    @Test public void onInTheReleaseOffInDebugBuilds() { assertTrue(QuickReturnRules.defaultOn(false)); assertFalse(QuickReturnRules.defaultOn(true)); }

    @Test public void onlyOnAndroid10LowRamWithTheHiddenHome() {
        assertTrue(QuickReturnRules.supported(29, true, 9, true));
        assertFalse(QuickReturnRules.supported(30, true, 9, true));
        assertFalse(QuickReturnRules.supported(28, true, 9, true));
        assertFalse(QuickReturnRules.supported(29, false, 9, true));
        assertFalse("the home is an ordinary task: Android would not trim the apps behind it", QuickReturnRules.supported(29, true, 9, false));
        assertFalse(QuickReturnRules.supported(29, true, -1, true));
        assertFalse(QuickReturnRules.supported(29, true, 0, true));
        assertFalse(QuickReturnRules.supported(29, true, 17, true));
    }

    @Test public void thePushWorkedOnlyWithoutTheCanary() {
        assertTrue(QuickReturnRules.worked(0, 9, 9));
        assertTrue(QuickReturnRules.worked(0, 6, 9));
        assertFalse(QuickReturnRules.worked(0, 5, 9));
        assertFalse(QuickReturnRules.worked(1, 9, 9));
        assertFalse(QuickReturnRules.worked(0, 0, 1));
        assertTrue(QuickReturnRules.worked(0, 1, 1));
    }

    @Test public void twoFailuresInARowOnTheSameBuildGiveUp() {
        String s = null;
        assertFalse(QuickReturnRules.gaveUp(s, "b1"));
        s = QuickReturnRules.afterResult(s, "b1", false); assertFalse(QuickReturnRules.gaveUp(s, "b1"));
        s = QuickReturnRules.afterResult(s, "b1", true); assertEquals(0, QuickReturnRules.fails(s, "b1"));
        s = QuickReturnRules.afterResult(s, "b1", false);
        s = QuickReturnRules.afterResult(s, "b1", false); assertTrue(QuickReturnRules.gaveUp(s, "b1"));
        assertFalse("a new Android build tries again", QuickReturnRules.gaveUp(s, "b2"));
        assertFalse("another build whose name begins the same", QuickReturnRules.gaveUp("b1|2", "b"));
        assertEquals(0, QuickReturnRules.fails("b1|x", "b1"));
    }

    @Test public void anAppThatMayComeLateIsWaitedFor() {
        assertEquals(900, QuickReturnRules.waitMs(QuickReturnRules.LATE));
        assertEquals(450, QuickReturnRules.waitMs(QuickReturnRules.UNKNOWN));
        assertEquals(0, QuickReturnRules.waitMs(QuickReturnRules.QUICK));
        assertEquals(QuickReturnRules.UNKNOWN, QuickReturnRules.learned(null, 7, true));
        assertEquals("cannot hold a service: no wait", QuickReturnRules.QUICK, QuickReturnRules.learned(null, 7, false));
        assertEquals(QuickReturnRules.LATE, QuickReturnRules.learned(QuickReturnRules.store(QuickReturnRules.LATE, 7), 7, true));
        assertEquals(QuickReturnRules.QUICK, QuickReturnRules.learned(QuickReturnRules.store(QuickReturnRules.QUICK, 7), 7, true));
        assertEquals("updated since: watched again", QuickReturnRules.UNKNOWN, QuickReturnRules.learned(QuickReturnRules.store(QuickReturnRules.QUICK, 7), 8, true));
    }

    @Test public void anAppIsClearedOnlyWhenItsIconWasThereAndIsGone() {
        List<String> pk = Arrays.asList("a", "b");
        Map<String, String> l = new HashMap<>(); l.put("a", "Mail"); l.put("b", "Kestrel");
        List<String> both = Arrays.asList("Mail notification: 1 new", "Kestrel notification: Page ready");
        assertEquals(Collections.emptyList(), QuickReturnRules.stillThere(pk, l, both, Collections.<String>emptyList()));
        assertEquals(Arrays.asList("b"), QuickReturnRules.stillThere(pk, l, both, Arrays.asList("Kestrel notification: Page ready")));
        assertEquals("no icon before: nothing can be said, so it counts as there", Arrays.asList("b"), QuickReturnRules.stillThere(pk, l, Arrays.asList("Mail notification: 1 new"), Collections.<String>emptyList()));
        l.put("a", null);
        assertEquals("unknown name: as before", Arrays.asList("a"), QuickReturnRules.stillThere(pk, l, both, Collections.<String>emptyList()));
        assertEquals("a name inside another icon's text only means one visit too many", Arrays.asList("a"), QuickReturnRules.stillThere(Arrays.asList("a"), Collections.singletonMap("a", "Mail"), both, Arrays.asList("Mailbox notification: x")));
    }

    @Test public void theIconOfAnAppThatIsKeptIsNoNews() {
        String lm = "LinkMeter notification: linked";
        assertTrue(QuickReturnRules.news(Arrays.asList(lm), Collections.<String>emptySet()));
        assertFalse(QuickReturnRules.news(Arrays.asList(lm), Collections.singleton(lm)));
        assertTrue("other words = looked at again", QuickReturnRules.news(Arrays.asList("LinkMeter notification: alert"), Collections.singleton(lm)));
        assertFalse(QuickReturnRules.news(Arrays.asList(KeepAlivePolicy.TITLE), Collections.<String>emptySet()));
        assertFalse(QuickReturnRules.news(Collections.<String>emptyList(), Collections.<String>emptySet()));
        assertTrue(QuickReturnRules.news(Arrays.asList(lm, "Mail notification: 1"), Collections.singleton(lm)));
    }

    @Test public void aHomeStartedAMomentAgoIsFresh() {
        assertFalse(QuickReturnRules.homeFresh(0, 100));
        assertTrue(QuickReturnRules.homeFresh(100, 100));
        assertTrue(QuickReturnRules.homeFresh(100, 1599));
        assertFalse(QuickReturnRules.homeFresh(100, 1600));
        assertFalse("a clock that went back", QuickReturnRules.homeFresh(100, 50));
    }

    @Test public void theAppThatIsLeftIsTheLastOneThatIsNoHome() {
        java.util.List<String> not = java.util.Arrays.asList("own", "stock", "settings", "sol");
        assertEquals(1, QuickReturnRules.lastApp(new String[] { "a", "kestrel", "stock", "own", "sol" }, not));
        assertEquals(2, QuickReturnRules.lastApp(new String[] { "a", "stock", "b" }, not));
        assertEquals(-1, QuickReturnRules.lastApp(new String[] { "own", null, "settings" }, not));
        assertEquals(-1, QuickReturnRules.lastApp(new String[0], not));
    }

    @Test public void anIconNamesAnAppOnlyWhenBothAreKnown() {
        java.util.List<String> texts = java.util.Arrays.asList("Kestrel notification: page kept", null);
        assertTrue(QuickReturnRules.names(texts, "Kestrel"));
        assertFalse(QuickReturnRules.names(texts, "LinkMeter"));
        assertFalse(QuickReturnRules.names(texts, ""));
        assertFalse(QuickReturnRules.names(texts, null));
        assertFalse(QuickReturnRules.names(null, "Kestrel"));
    }
}
