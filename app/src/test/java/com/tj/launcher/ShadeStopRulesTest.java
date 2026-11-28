package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

/** DB2b: the decisions of the helper-free tidy (which app a row of the shade is, which apps Settings force-stops, how long it may take, the log line). */
public class ShadeStopRulesTest {

    private static final String KESTREL = "app.kestrel.browser.gecko";

    private static Set<String> set(String... s) { return new HashSet<>(Arrays.asList(s)); }

    private static TidyRules.Facts facts(final Set<String> system, final Set<String> refused, final Set<String> bound) {
        return new TidyRules.Facts() {
            @Override public boolean mayClose(String pkg) { return !refused.contains(pkg); }
            @Override public boolean isSystemApp(String pkg) { return system.contains(pkg); }
            @Override public boolean hostsBoundService(String pkg) { return bound.contains(pkg); }
        };
    }

    private static TidyRules.Facts plain() { return facts(set(), set(), set()); }

    private static Map<String, List<String>> labels(String... pairs) {
        Map<String, List<String>> m = new HashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            String k = ShadeStopRules.labelKey(pairs[i]);
            List<String> l = m.get(k); if (l == null) { l = new ArrayList<>(); m.put(k, l); }
            l.add(pairs[i + 1]);
        }
        return m;
    }

    // ---------------------------------------------------------------- which app is a row

    @Test public void labelKeyIsTrimmedLowerCaseOrNull() {
        assertEquals("kestrel", ShadeStopRules.labelKey("  Kestrel "));
        assertEquals(null, ShadeStopRules.labelKey("   "));
        assertEquals(null, ShadeStopRules.labelKey(null));
    }

    @Test public void aRowThatIsJustTheAppNameMatches() {
        List<String> r = ShadeStopRules.packagesForTexts(Arrays.asList("Kestrel"), labels("Kestrel", KESTREL));
        assertEquals(Arrays.asList(KESTREL), r);
    }

    @Test public void aComposedRowDescriptionMatchesItsFirstPartButNotAMereMention() {
        Map<String, List<String>> l = labels("Kestrel", KESTREL, "Mail", "com.mail");
        assertEquals(Arrays.asList(KESTREL), ShadeStopRules.packagesForTexts(Arrays.asList("Kestrel, Keeping your page ready, now"), l));
        assertEquals("a title that only CONTAINS a name is not that app", Collections.emptyList(), ShadeStopRules.packagesForTexts(Arrays.asList("Kestrel is great", "New Mail from Kestrel support"), l));
        assertEquals(Arrays.asList(KESTREL), ShadeStopRules.packagesForTexts(Arrays.asList("Kestrel • now"), l));
        assertEquals(Arrays.asList(KESTREL), ShadeStopRules.packagesForTexts(Arrays.asList("KESTREL\nKeeping your page ready"), l));
    }

    @Test public void aLabelSharedByManyAppsIsTooVagueAndEveryTextIsNullSafe() {
        Map<String, List<String>> l = labels("Notes", "a.notes", "Notes", "b.notes", "Notes", "c.notes", "Kestrel", KESTREL);
        assertEquals(Arrays.asList(KESTREL), ShadeStopRules.packagesForTexts(Arrays.asList("Notes", null, "", "Kestrel"), l));
        assertEquals(Collections.emptyList(), ShadeStopRules.packagesForTexts(null, l));
        assertEquals(Collections.emptyList(), ShadeStopRules.packagesForTexts(Arrays.asList("Kestrel"), null));
    }

    @Test public void twoAppsWithOneLabelAreBothFoundAndNoDuplicates() {
        Map<String, List<String>> l = labels("Player", "a.player", "Player", "b.player");
        assertEquals(Arrays.asList("a.player", "b.player"), ShadeStopRules.packagesForTexts(Arrays.asList("Player", "Player, playing"), l));
    }

    // ---------------------------------------------------------------- the plan

    @Test public void theShadeListIsTheListAndTheCapIsFour() {
        List<String> shade = Arrays.asList("a.one", "a.two", "a.three", "a.four", "a.five", "a.six");
        ShadeStopRules.Plan p = ShadeStopRules.plan(shade, null, true, plain(), null);
        assertEquals(Arrays.asList("a.one", "a.two", "a.three", "a.four"), p.stop);
        assertEquals("shade", p.basis);
        assertEquals(6, p.shadeApps);
        assertEquals(2, p.skipped);
    }

    @Test public void whatMustLiveIsNeverPlanned() {
        TidyRules.Facts f = facts(set("sys.app"), set("com.tj.launcher"), set("bound.app"));
        ShadeStopRules.Plan p = ShadeStopRules.plan(Arrays.asList("com.tj.launcher", "sys.app", "bound.app", PocketRules.LINKMETER_PKG, KESTREL), null, true, f, null);
        assertEquals(Arrays.asList(KESTREL), p.stop);
        assertEquals(4, p.skipped);
    }

    @Test public void anAppAlreadyInTheStoppedStateIsNotVisitedInSettings() {
        ShadeStopRules.Plan p = ShadeStopRules.plan(Arrays.asList("a.one", KESTREL), null, true, plain(), set("a.one"));
        assertEquals(Arrays.asList(KESTREL), p.stop);
        assertEquals(1, p.skipped);
    }

    @Test public void anEmptyShadeStopsNothingAndAnUnreadableOneFallsBackToAtMostTwoSightings() {
        ShadeStopRules.Plan none = ShadeStopRules.plan(null, Arrays.asList("x.a"), false, plain(), null);
        assertTrue("no rows in the shade: the sightings are NOT used", none.stop.isEmpty());
        assertEquals("none", none.basis);
        ShadeStopRules.Plan unread = ShadeStopRules.plan(Collections.<String>emptyList(), Arrays.asList("x.a", "x.b", "x.c"), true, plain(), null);
        assertEquals("rows were there but no name matched: a guess, kept small", Arrays.asList("x.a", "x.b"), unread.stop);
        assertEquals("sightings", unread.basis);
    }

    @Test public void theShadeWinsOverTheSightings() {
        ShadeStopRules.Plan p = ShadeStopRules.plan(Arrays.asList(KESTREL), Arrays.asList("x.a"), true, plain(), null);
        assertEquals(Arrays.asList(KESTREL), p.stop);
        assertEquals("shade", p.basis);
    }

    @Test public void planNeverFailsOnNulls() {
        ShadeStopRules.Plan p = ShadeStopRules.plan(null, null, false, plain(), null);
        assertTrue(p.stop.isEmpty());
        assertEquals(0, p.shadeApps);
    }

    // ---------------------------------------------------------------- time and text

    @Test public void theQueueBudgetGrowsPerAppAndIsZeroForNone() {
        assertEquals(0L, ShadeStopRules.queueCapMs(0));
        assertEquals(7_000L, ShadeStopRules.queueCapMs(1));
        assertEquals(19_000L, ShadeStopRules.queueCapMs(4));
        assertTrue("the cover must outlive it", ShadeStopRules.queueCapMs(ShadeStopRules.MAX_APPS) < 30_000L);
    }

    @Test public void wordsAndTheLineAreShortAndOneLine() {
        assertEquals("stopped", ShadeStopRules.word(StockForceStop.OUT_RESTARTED));
        assertEquals("not running", ShadeStopRules.word(StockForceStop.OUT_NOT_RUNNING));
        assertEquals("FAILED", ShadeStopRules.word(StockForceStop.OUT_FAILED));
        assertEquals("left", ShadeStopRules.word(StockForceStop.OUT_ABORTED));
        String l = ShadeStopRules.line("tile", "shade", 3, 1, Arrays.asList(KESTREL + "=stopped"), 2300, "");
        assertTrue(l, l.startsWith("via tile (no helper): shade found 3, Force stop 1, kept/skipped 1, 2300 ms; [" + KESTREL));
        assertFalse(l.contains("\n"));
        List<String> many = new ArrayList<>();
        for (int i = 0; i < 40; i++) many.add("some.long.package.name" + i + "=stopped");
        assertTrue(ShadeStopRules.line("icon", "sightings", 40, 0, many, 99999, "note").length() <= TidyRules.LINE_MAX);
    }
}
