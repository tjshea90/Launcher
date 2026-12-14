package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

/**
 * DB1 (Tj, 2026-11-28): the tile / icon "Back to custom" must tidy up: every app that is not needed is stopped, whatever its origin, and no notification stays.
 * Found on Kestrel's own "keep your page ready" hold: a foreground service with an ongoing silent notification that the app starts in onStop, i.e. AFTER a one-shot, origin-based clean-up looked.
 * Everything that can be decided without a device is decided here.
 */
public class TidyRulesTest {

    private static final String KESTREL = "app.kestrel.browser.gecko";

    private static Set<String> set(String... s) { return new HashSet<>(Arrays.asList(s)); }
    private static Set<Integer> ids(Integer... i) { return new HashSet<>(Arrays.asList(i)); }

    /** A fake device: {@code system} apps are held back, {@code refused} fail the old rule (us, the stock launcher, the keyboard, the core system), {@code bound} host an enabled accessibility service / listener / the wallpaper. */
    private static TidyRules.Facts facts(final Set<String> system, final Set<String> refused, final Set<String> bound) {
        return new TidyRules.Facts() {
            @Override public boolean mayClose(String pkg) { return !refused.contains(pkg); }
            @Override public boolean isSystemApp(String pkg) { return system.contains(pkg); }
            @Override public boolean hostsBoundService(String pkg) { return bound.contains(pkg); }
        };
    }

    private static TidyRules.Facts plain() { return facts(set(), set(), set()); }

    // ---------------------------------------------------------------- the switch and when it applies

    @Test public void keyIsStableAndDefaultsFollowTheRepoConvention() {
        assertEquals("tidy_return", TidyRules.KEY);   // stored in the preferences: renaming it would reset Tj's choice
        assertTrue("release: ON", TidyRules.defaultOn(false));
        assertFalse("debug: OFF (the older emulator sections keep their expectations)", TidyRules.defaultOn(true));
    }

    @Test public void switchOffIsNeverActive() {
        for (String via : new String[] { PocketRules.VIA_TILE, PocketRules.VIA_ICON, "home2", "volcode", "flurry", "", null }) assertFalse("via " + via, TidyRules.active(false, via));
    }

    @Test public void onlyTheTileAndTheIconTidy() {
        assertTrue(TidyRules.active(true, PocketRules.VIA_TILE));
        assertTrue(TidyRules.active(true, PocketRules.VIA_ICON));
        assertTrue("Tj 2026-12-14: double Home tidies like the tile", TidyRules.active(true, PocketRules.VIA_HOME2));
        for (String via : new String[] { "volcode", "backs", "volboth", "flurry", "rshake", "rknock", "", null, "TILE", "plain-pin" }) assertFalse("via " + via, TidyRules.active(true, via));
    }

    @Test public void tidyDoesNotDependOnThePocketSwitch() {
        // the pocket switch is a different input: tidy answers from its own switch and the way the return came
        assertTrue(TidyRules.active(true, PocketRules.VIA_TILE));
        assertFalse(PocketRules.active(false, PocketRules.VIA_TILE));
    }

    // ---------------------------------------------------------------- what is stopped

    @Test public void aServiceOnlyAppWithNoCardIsStoppedWhenItIsRunningOrNotifying() {
        // Kestrel's hold: no Recents card (the task was removed or never listed), not in the origin list, an ongoing notification and a live process
        List<String> out = TidyRules.stopList(Collections.<String>emptyList(), Collections.<String>emptyList(), Arrays.asList(KESTREL), Arrays.asList(KESTREL), plain());
        assertEquals(Arrays.asList(KESTREL), out);
        assertEquals("running alone is enough", Arrays.asList(KESTREL), TidyRules.stopList(null, null, null, Arrays.asList(KESTREL), plain()));
        assertEquals("a notification alone is enough", Arrays.asList(KESTREL), TidyRules.stopList(null, null, Arrays.asList(KESTREL), null, plain()));
    }

    @Test public void anAppOfTheCustomWorldIsStoppedToo() {
        // origin-based rules spared an app both worlds use; tidy asks only "is it open, notifying or running": Tj said all unnecessary apps
        assertEquals(Arrays.asList("com.shared.app"), TidyRules.stopList(null, Arrays.asList("com.shared.app"), Arrays.asList("com.shared.app"), Arrays.asList("com.shared.app"), plain()));
    }

    @Test public void orderIsOriginCardsNotifiedRunningWithoutDuplicates() {
        List<String> out = TidyRules.stopList(Arrays.asList("a.one", "a.two"), Arrays.asList("a.two", "a.three"), Arrays.asList("a.three", "a.four"), Arrays.asList("a.four", "a.five", "a.one"), plain());
        assertEquals(Arrays.asList("a.one", "a.two", "a.three", "a.four", "a.five"), out);
    }

    @Test public void listsMayBeMissingAndNamesBlank() {
        assertEquals(Collections.emptyList(), TidyRules.stopList(null, null, null, null, plain()));
        assertEquals(Collections.singletonList("a.x"), TidyRules.stopList(null, Arrays.asList(null, "", "a.x"), Arrays.asList("a.x"), Arrays.asList((String) null), plain()));
    }

    @Test public void neverLinkMeterKeyboardsInfrastructureOrTheOldRuleRefusals() {
        Set<String> refused = set("com.tj.launcher", "com.android.launcher3", "com.android.systemui", "com.swoop.ime");
        String[] never = { PocketRules.LINKMETER_PKG, "com.google.android.inputmethod.latin", "com.google.android.gms", "com.google.android.webview", "com.tj.launcher", "com.android.launcher3", "com.android.systemui", "com.swoop.ime" };
        for (String p : never) {
            List<String> out = TidyRules.stopList(Arrays.asList(p), Arrays.asList(p), Arrays.asList(p), Arrays.asList(p), facts(set(), refused, set()));
            assertEquals(p, Collections.emptyList(), out);
        }
    }

    @Test public void systemAppsFromCardsNotificationsAndProcessesAreHeldBack() {
        Set<String> system = set("com.android.settings", "com.android.contacts", "android.process.media");
        List<String> out = TidyRules.stopList(null, Arrays.asList("com.android.settings", "a.user"), Arrays.asList("com.android.contacts"), Arrays.asList("android.process.media", "a.other"), facts(system, set(), set()));
        assertEquals(Arrays.asList("a.user", "a.other"), out);
    }

    @Test public void theOldOriginDecisionKeepsItsOldMeaning() {
        // what Quickstep opened was already decided by the old rule, which also closes system apps Quickstep opened (Files, Calculator); only the NEW sources hold system apps back
        Set<String> system = set("com.android.documentsui");
        assertEquals(Arrays.asList("com.android.documentsui"), TidyRules.stopList(Arrays.asList("com.android.documentsui"), null, null, null, facts(system, set(), set())));
        assertEquals(Collections.emptyList(), TidyRules.stopList(null, Arrays.asList("com.android.documentsui"), null, null, facts(system, set(), set())));
    }

    @Test public void aHostOfABoundServiceIsSparedFromTheNewSourcesOnly() {
        // force-stopping an enabled accessibility service / listener / the live wallpaper unbinds it until the next boot
        Set<String> bound = set("com.helper.access", "com.live.wall");
        List<String> out = TidyRules.stopList(null, Arrays.asList("com.helper.access", "a.user"), Arrays.asList("com.live.wall"), Arrays.asList("com.helper.access", "com.live.wall", "a.proc"), facts(set(), set(), bound));
        assertEquals(Arrays.asList("a.user", "a.proc"), out);
    }

    @Test public void anAppThatIsOnlyInstalledIsNeverAdded() {
        // the lists are what is OPEN, NOTIFYING or RUNNING: an installed app that is none of these keeps its "not stopped" state (a force-stop would silence its pushes)
        assertEquals(Collections.singletonList("a.open"), TidyRules.stopList(Collections.<String>emptyList(), Collections.singletonList("a.open"), Collections.<String>emptyList(), Collections.<String>emptyList(), plain()));
    }

    // ---------------------------------------------------------------- the second look

    private static LinkedHashMap<Integer, String> tasks(Object... idPkg) {
        LinkedHashMap<Integer, String> m = new LinkedHashMap<>();
        for (int i = 0; i < idPkg.length; i += 2) m.put((Integer) idPkg[i], (String) idPkg[i + 1]);
        return m;
    }

    @Test public void secondLookStopsWhatTheFirstStopMissedOrWhatTheLeaveStarted() {
        // Kestrel's hold started after the first look: the process runs, the ongoing notification is there, its old card (id 7) survived
        List<String> out = TidyRules.secondLook(ids(7), tasks(7, KESTREL), Arrays.asList(KESTREL), Arrays.asList(KESTREL, "a.quiet"), plain());
        assertEquals(Arrays.asList(KESTREL, "a.quiet"), out);
    }

    @Test public void secondLookLeavesAnAppTheUserOpenedAfterTheReturnAlone() {
        // task 9 did not exist when the tidy began: somebody opened that app a moment ago. It runs, but it is not a leftover.
        List<String> out = TidyRules.secondLook(ids(7), tasks(7, "a.old", 9, "a.new"), Arrays.asList("a.new"), Arrays.asList("a.old", "a.new"), plain());
        assertEquals(Arrays.asList("a.old"), out);
    }

    @Test public void secondLookWithNothingLeftIsEmpty() {
        assertEquals(Collections.emptyList(), TidyRules.secondLook(ids(7), new LinkedHashMap<Integer, String>(), Collections.<String>emptyList(), Collections.<String>emptyList(), plain()));
        assertEquals(Collections.emptyList(), TidyRules.secondLook(null, null, null, null, plain()));
    }

    @Test public void secondLookUsesTheSameKeepRulesAsTheFirstStop() {
        List<String> out = TidyRules.secondLook(ids(7), tasks(7, PocketRules.LINKMETER_PKG), Arrays.asList(PocketRules.LINKMETER_PKG, "com.android.settings"), Arrays.asList("com.android.settings"), facts(set("com.android.settings"), set(), set()));
        assertEquals(Collections.emptyList(), out);
    }

    @Test public void theLooksAreBoundedAndEndBeforeTheCap() {
        long sum = 0;
        for (long d : TidyRules.LOOK_DELAYS_MS) { assertTrue(d > 0); sum += d; }
        assertEquals("two looks at most", 2, TidyRules.LOOK_DELAYS_MS.length);
        assertTrue("the waits alone leave room for the helper calls under the cap", sum + 2000L < TidyRules.TOTAL_CAP_MS);
        assertTrue(TidyRules.TOTAL_CAP_MS <= 8000L);
    }

    @Test public void theLooksCannotBeChangedByACaller() {
        long[] a = TidyRules.LOOK_DELAYS_MS.clone();
        TidyRules.lookDelaysMs()[0] = 999999L;
        assertEquals(a[0], TidyRules.lookDelaysMs()[0]);
    }

    @Test public void deadlineIsCheckedFirst() {
        assertFalse("past the cap: no further look, whatever the round", TidyRules.lookAllowed(0, TidyRules.TOTAL_CAP_MS));
        assertFalse(TidyRules.lookAllowed(1, TidyRules.TOTAL_CAP_MS + 1));
        assertTrue(TidyRules.lookAllowed(0, 0));
        assertTrue(TidyRules.lookAllowed(1, 1000));
        assertFalse("only two looks exist", TidyRules.lookAllowed(2, 0));
        assertFalse(TidyRules.lookAllowed(-1, 0));
    }

    // ---------------------------------------------------------------- packages that host a bound service

    @Test public void componentListsGiveTheirPackages() {
        // Settings.Secure.enabled_accessibility_services / enabled_notification_listeners: "pkg/Class:pkg2/pkg2.Class2"
        Set<String> p = TidyRules.hostPackages("com.tj.launcher/com.tj.launcher.TjAccessibilityService:com.other.access/.Svc", "com.listener.app/com.listener.app.L", "live.wall.pkg");
        assertEquals(set("com.tj.launcher", "com.other.access", "com.listener.app", "live.wall.pkg"), p);
    }

    @Test public void componentListsToleratePlaceholdersAndGarbage() {
        assertEquals(Collections.emptySet(), TidyRules.hostPackages((String) null, "", "null", ":::", " "));
        assertEquals(set("a.b"), TidyRules.hostPackages("a.b/.C", "garbage-without-dots"));
    }

    // ---------------------------------------------------------------- the line the lock log and the report carry

    @Test public void theLogLineIsOneLineAndCapped() {
        List<String> many = new ArrayList<>();
        for (int i = 0; i < 80; i++) many.add("com.example.application.number" + i);
        String line = TidyRules.line("tile", true, 80, 3, 2, 70, many, Arrays.asList("a.left"), "kept: LinkMeter");
        assertFalse(line.contains("\n"));
        assertTrue("capped: " + line.length(), line.length() <= TidyRules.LINE_MAX);
        assertTrue(line.contains("tile"));
        assertTrue("counts first", line.indexOf("stopped 80") >= 0 && line.indexOf("stopped 80") < line.indexOf("com.example"));
    }

    @Test public void theLogLineSaysPlainlyWhenThereIsNoHelper() {
        String line = TidyRules.noHelperLine("icon", true);
        assertTrue(line, line.contains("no shell helper"));
        assertTrue(line, line.contains("Recents"));
        assertFalse(line.contains("\n"));
    }
    @Test public void anUnreadableListPrintsAQuestionMarkNotZero() {
        // td run #801: "notifying 0" could not be told from "the helper's notification read failed"
        String l = TidyRules.line("tile", true, 1, 5, -1, 21, Arrays.asList(KESTREL), null, "");
        assertTrue(l, l.contains("cards 5") && l.contains("notifying ?") && l.contains("running 21"));
        assertTrue(TidyRules.line("tile", true, 0, -1, 0, -1, null, null, "").contains("cards ?"));
    }

    @Test public void theNoHelperLineNamesTheLimitOfForegroundServices() {
        // td run #801 phase D: without the helper the Recents clear did not end a foreground service. Android stops a service with its task ONLY when the manifest says stopWithTask="true" (the default is false)
        String l = TidyRules.noHelperLine("tile", true);
        assertTrue(l, l.contains("stopWithTask"));
        assertFalse(l, l.contains("ends with its card"));
    }

    @Test public void theSecondLookLineSaysWhatWasFoundAndWhatStaysOnPurpose() {
        String l = TidyRules.lookLine(Arrays.asList(KESTREL), Arrays.asList(PocketRules.LINKMETER_PKG), "");
        assertTrue(l, l.contains("stopped 1 more") && l.contains(KESTREL) && l.contains("kept on purpose") && l.contains(PocketRules.LINKMETER_PKG));
        assertEquals("second look: nothing was left", TidyRules.lookLine(null, null, null));
        List<String> many = new ArrayList<>();
        for (int i = 0; i < 80; i++) many.add("com.example.application.number" + i);
        String c = TidyRules.lookLine(many, many, "x\ny");
        assertTrue(c.length() <= TidyRules.LINE_MAX);
        assertFalse(c.contains("\n"));
    }
}
