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
        assertTrue(QuickReturnRules.conclusive(1, 9, 9));    // AH9 F2: all cards there and the canary still stands: this Android does not trim
        assertFalse(QuickReturnRules.conclusive(1, 8, 9));
        assertFalse(QuickReturnRules.conclusive(0, 0, 9));   // Android held every start back: says nothing about the trimming
        assertFalse(QuickReturnRules.conclusive(0, 5, 9));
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
        assertEquals(900, QuickReturnRules.waitMs(QuickReturnRules.UNKNOWN));
        assertEquals(0, QuickReturnRules.waitMs(QuickReturnRules.QUICK));
        assertEquals(QuickReturnRules.UNKNOWN, QuickReturnRules.learned(null, 7, true, false));
        assertEquals("cannot hold a service: no wait", QuickReturnRules.QUICK, QuickReturnRules.learned(null, 7, false, false));
        assertEquals(QuickReturnRules.LATE, QuickReturnRules.learned(QuickReturnRules.store(QuickReturnRules.LATE, 7), 7, true, false));
        assertEquals(QuickReturnRules.QUICK, QuickReturnRules.learned(QuickReturnRules.store(QuickReturnRules.QUICK, 7), 7, true, false));
        assertEquals("updated since: watched again", QuickReturnRules.UNKNOWN, QuickReturnRules.learned(QuickReturnRules.store(QuickReturnRules.QUICK, 7), 8, true, false));
    }

    /** SO2: Kestrel is updated every few days; an app that never answered late is not waited for again just because it is new. */
    @Test public void anUpdateDoesNotMakeAQuickAppUnknownWhenAndroidsListIsRead() {
        String q = QuickReturnRules.store(QuickReturnRules.QUICK, 7), l = QuickReturnRules.store(QuickReturnRules.LATE, 7);
        assertEquals(QuickReturnRules.QUICK, QuickReturnRules.learned(q, 8, true, true));
        assertEquals("one that did answer late is looked at again", QuickReturnRules.UNKNOWN, QuickReturnRules.learned(l, 8, true, true));
        assertEquals(QuickReturnRules.LATE, QuickReturnRules.learned(l, 7, true, true));
        assertEquals("never seen", QuickReturnRules.UNKNOWN, QuickReturnRules.learned(null, 8, true, true));
    }

    /** SO2: Android 10's panel has two buttons that begin with the same words; the X of the silent part stands above the real one. */
    @Test public void clearAllIsNotTheXOfTheSilentNotifications() {
        assertEquals(2, QuickReturnRules.buttonFits("Clear all", "clear all"));
        assertEquals(2, QuickReturnRules.buttonFits(" CLEAR ALL ", "clear all"));
        assertEquals("the same button by its description", 1, QuickReturnRules.buttonFits("Clear all notifications.", "clear all"));
        assertEquals(0, QuickReturnRules.buttonFits("Clear all silent notifications", "clear all"));
        assertEquals(0, QuickReturnRules.buttonFits("Do not clear all", "clear all"));
        assertEquals(0, QuickReturnRules.buttonFits(null, "clear all"));
    }

    /** SO2: Kestrel ends its service by itself when its card is taken away; a visit to Settings costs about 4 s on the tablet. */
    @Test public void anAppGetsTimeToEndWithItsCard() {
        assertTrue(QuickReturnRules.waitsForCard(0, false));
        assertTrue(QuickReturnRules.waitsForCard(2_499, false));
        assertFalse(QuickReturnRules.waitsForCard(2_500, false));
        assertTrue("known to stay: a short look, should an update have changed it", QuickReturnRules.waitsForCard(499, true));
        assertFalse(QuickReturnRules.waitsForCard(500, true));
        assertFalse("no card was taken away", QuickReturnRules.waitsForCard(Long.MAX_VALUE, false));
    }

    /** Run 51491659098: at (and below) the tablet's speed Android stopped the app that was left more than 0.9 s after it was left, so its notification came after the wait and stayed. */
    @Test public void theWaitLastsUntilTheAppWasReallyStopped() {
        String l = QuickReturnRules.LATE, u = QuickReturnRules.UNKNOWN, q = QuickReturnRules.QUICK;
        long no = QuickReturnRules.NOT_STOPPED, blind = QuickReturnRules.STOP_UNKNOWN;
        for (String how : new String[] { l, u }) {
            assertTrue("the first 0.9 s always", QuickReturnRules.waitsOn(how, 899, 800) && QuickReturnRules.waitsOn(how, 0, blind));
            assertTrue("not stopped yet: wait on", QuickReturnRules.waitsOn(how, 1500, no));
            assertTrue("stopped a moment ago: its answer is on the way", QuickReturnRules.waitsOn(how, 1500, 599));
            assertFalse("it had its time", QuickReturnRules.waitsOn(how, 1500, 600));
            assertFalse("never longer than this, whatever Android says", QuickReturnRules.waitsOn(how, 4000, no));
            assertTrue("a cold start of the game", QuickReturnRules.waitsOn(how, 3900, no));
            assertFalse("without usage access as before: 0.9 s", QuickReturnRules.waitsOn(how, 900, blind));
        }
        assertFalse("an app that never answers costs nothing", QuickReturnRules.waitsOn(q, 0, no) || QuickReturnRules.waitsOn(q, 100, 0));
        assertFalse("left minutes ago", QuickReturnRules.waitsOn(l, 60000, no));
    }

    @Test public void theStopOfTheScreenThatWasInFrontCounts() {
        int on = QuickstepUsage.RESUMED, off = QuickstepUsage.STOPPED;
        java.util.List<QuickstepUsage.Ev> e = new java.util.ArrayList<>();
        assertEquals("Android's own number for ACTIVITY_STOPPED", 23, off);
        assertEquals(0, QuickstepUsage.stoppedAt(e, "k"));
        e.add(new QuickstepUsage.Ev(5, off, "other", "O"));
        assertEquals("another app", 0, QuickstepUsage.stoppedAt(e, "k"));
        e.add(new QuickstepUsage.Ev(10, on, "k", "Page"));
        e.add(new QuickstepUsage.Ev(12, off, "k", "Start"));
        assertEquals("its own older screen, stopped because the newer one came", 0, QuickstepUsage.stoppedAt(e, "k"));
        e.add(new QuickstepUsage.Ev(20, off, "k", "Page"));
        assertEquals(20, QuickstepUsage.stoppedAt(e, "k"));
        e.add(new QuickstepUsage.Ev(25, on, "k", "Page"));
        assertEquals("in front again", 0, QuickstepUsage.stoppedAt(e, "k"));
        assertEquals("it came in front before the events that were read", 30, QuickstepUsage.stoppedAt(java.util.Collections.singletonList(new QuickstepUsage.Ev(30, off, "k", "Page")), "k"));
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

    /** SO2: one slow moment of the tablet must not send every later return from Kestrel to Settings. */
    @Test public void anAppStaysOnlyWhenItWasSeenTwiceInARowAndNotForEver() {
        long up = 1_700_000_000_000L, t = up + 5_000L, day = 24 * 3_600_000L;
        assertFalse(QuickReturnRules.stays(null, up, t));
        assertFalse("another version's wording says nothing", QuickReturnRules.stays("1700000000000", up, t));
        String once = QuickReturnRules.staysAgain(null, up, t), twice = QuickReturnRules.staysAgain(once, up, t + 1000);
        assertFalse(QuickReturnRules.stays(once, up, t + 1000));
        assertTrue(QuickReturnRules.stays(twice, up, t + 2000));
        assertEquals("a third time does not start the two days again", twice, QuickReturnRules.staysAgain(twice, up, t + day));
        assertTrue(QuickReturnRules.stays(twice, up, t + day));
        assertFalse("after two days it gets its full time again", QuickReturnRules.stays(twice, up, t + 3 * day));
        assertFalse("an update forgets it", QuickReturnRules.stays(twice, up + 1, t + 2000));
        assertFalse("the clock was set back", QuickReturnRules.stays(twice, up, t));
    }
}
