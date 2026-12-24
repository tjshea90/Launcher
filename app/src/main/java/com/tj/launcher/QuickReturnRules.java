package com.tj.launcher;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * SO1 (Tj, 2026-12-23: "improve the speed of returning to the custom launcher solitaire so it returns as fast as possible without breaking anything or slowing anything else down or compromising any feature" / "Yes, build it
 * too"): the pure rules of "Solitaire first" ({@link ReturnReset#run}: the game is started at once, Recents is emptied behind it without its screen by {@link RecentsPush}, the apps are closed after it). No Android in here
 * (QuickReturnRulesTest). The study with all numbers: research/SO1_SOLITAIRE_RETURN_2026-12-23.md.
 */
public final class QuickReturnRules {
    private QuickReturnRules() {}

    /** The switch in Launcher control. Release default ON, debug default OFF (house rule: the older emulator sections keep their premises; section so sets it). OFF = every return waits for the clean-up on screen, as in v0.9.45. */
    public static final String KEY = "solitaire_first";
    static boolean defaultOn(boolean debuggable) { return !debuggable; }

    // ------------------------------------------------------------------ can it work here?

    /**
     * Android 10 (API 29) on a low-memory device keeps a small fixed number of cards ({@code max}, 9 on this Go tablet) and trims every older one that lies behind the home. {@code homeType} = our home is a HOME-type screen (switch
     * "Hide the launcher from Recents completely"): only then does Android treat the apps as lying behind the home (second review: without it the canary goes and the apps stay).
     */
    static boolean supported(int sdk, boolean lowRam, int max, boolean homeType) { return sdk == 29 && lowRam && homeType && max >= 1 && max <= 16; }

    /** Did the push work? No canary left, and most of our cards are really there (one or two places may be taken by a card that came in between: Solitaire, a settings page). */
    static boolean worked(int canariesLeft, int cardsThere, int max) { return canariesLeft == 0 && cardsThere >= Math.max(1, max - 3); }

    /** Two failures in a row on the same Android build = this Android does not do it: the old way from then on (a new build tries again). */
    static final int GIVE_UP_AFTER = 2;
    /** The stored count of failures in a row, "build|n"; another build counts from 0. */
    static int fails(String stored, String build) {
        if (stored == null || build == null || !stored.startsWith(build + "|")) return 0;
        try { return Integer.parseInt(stored.substring(build.length() + 1)); } catch (NumberFormatException e) { return 0; }
    }
    static String afterResult(String stored, String build, boolean ok) { return build + "|" + (ok ? 0 : fails(stored, build) + 1); }
    static boolean gaveUp(String stored, String build) { return fails(stored, build) >= GIVE_UP_AFTER; }

    // ------------------------------------------------------------------ apps that show a notification only when they are LEFT

    static final String LATE = "late", QUICK = "quick", UNKNOWN = "";
    /**
     * An app can start a foreground service, and show its notification, as an ANSWER to being left (Kestrel's "keep your page ready"). The return must see it, so it waits: for an app seen doing it until its notification is there
     * (at most 0.9 s), for one that could and was never watched as long as the clean-up on screen needs before it looks (0.45 s), else not at all.
     */
    static long waitMs(String how) { return LATE.equals(how) ? 900L : UNKNOWN.equals(how) ? 450L : 0L; }
    /** {@code stored} = "late:<last update>" / "quick:<last update>"; what was learned is forgotten when the app is updated. */
    static String learned(String stored, long lastUpdate, boolean asksForeground) {
        if (stored != null && stored.endsWith(":" + lastUpdate)) return stored.startsWith(LATE + ":") ? LATE : QUICK;
        return asksForeground ? UNKNOWN : QUICK;
    }
    static String store(String how, long lastUpdate) { return how + ":" + lastUpdate; }

    /** Which of the screens that came in front, oldest first, was the last app? The index, or -1. {@code notApps}: our own package, the stock home, Settings, Solitaire. */
    static int lastApp(String[] pkgs, Collection<String> notApps) {
        for (int i = pkgs.length - 1; i >= 0; i--) if (pkgs[i] != null && !notApps.contains(pkgs[i])) return i;
        return -1;
    }

    // ------------------------------------------------------------------ what stayed after "Clear all"

    /**
     * After "Clear all" the shade closes itself, so its list cannot be read any more; up to v0.9.45 that counted as "something stayed" and every app heard since the last return was force-stopped through Settings (1.6 s fast, 4 s
     * at the tablet's speed, each). The status bar's icons say it: an app is cleared when its icon was there BEFORE and is gone AFTER. No icon before (silent icons hidden, a notification heard a moment ago and not drawn yet) or an
     * unknown name = nothing can be said = it still counts as there, as before. {@code labels}: package -> app name (null when unknown); the icon texts read "&lt;app name&gt; notification: ...".
     */
    static List<String> stillThere(Collection<String> pkgs, Map<String, String> labels, List<String> before, List<String> after) {
        List<String> out = new ArrayList<>();
        for (String p : pkgs) {
            String l = labels.get(p);
            if (l == null || l.isEmpty() || !names(before, l) || names(after, l)) out.add(p);
        }
        return out;
    }
    /** Does one of the icon texts name this app? Unknown texts or label = no. */
    static boolean names(List<String> texts, String label) {
        if (texts != null && label != null && !label.isEmpty()) for (String t : texts) if (t != null && t.contains(label)) return true;
        return false;
    }

    /** Is an icon a reason to open the shade? Not our own, and not one an app that is always kept (LinkMeter) showed, word for word, after the last clean-up. */
    static boolean news(List<String> texts, Collection<String> staying) {
        for (String t : texts) if (!KeepAlivePolicy.isOurIcon(t) && !staying.contains(t)) return true;
        return false;
    }

    // ------------------------------------------------------------------ the home that was started a moment ago

    /** For this long after the custom home was started, "Solitaire is already on screen" is not believed: the window list still names it while the home is on its way to the front. */
    static final long HOME_FRESH_MS = 1500L;
    static boolean homeFresh(long startedAt, long now) { return startedAt != 0 && now >= startedAt && now - startedAt < HOME_FRESH_MS; }
}
