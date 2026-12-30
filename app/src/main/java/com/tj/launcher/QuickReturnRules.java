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

    /**
     * AH9 F2: does a push that did not work say anything about this Android? Only when every card is there and the canary still stands: then it does not trim. Fewer cards = Android held their start back (it does for up to 5 s after
     * a press of Home); counted as a failure, two such returns in a row switched "Solitaire first" off for good.
     */
    static boolean conclusive(int canariesLeft, int cardsThere, int max) { return canariesLeft > 0 && cardsThere >= max; }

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
     * An app can start a foreground service, and show its notification, as an ANSWER to being left (Kestrel's "keep your page ready"). The return must see it, so it waits until its notification is there: for an app seen doing it,
     * and for one that could and was not watched since its last update. Every other app: not at all. This is the time it always gets (0.45 s was too short at the tablet's speed: run 51484592632); {@link #waitsOn} says when it gets more.
     */
    static long waitMs(String how) { return QUICK.equals(how) ? 0L : 900L; }
    /** {@code stoppedFor} of {@link #waitsOn}: Android has not stopped the app's screen yet / nobody can say (no usage access). */
    static final long NOT_STOPPED = -1L, STOP_UNKNOWN = -2L;
    /** After its screen was stopped an app gets this long to show its notification (0.12 s was the most in the raw rounds); and no return waits longer than this in all. The limit is far above what was seen (1.4 s) because the game may
     *  have to start cold on the tablet; reaching it costs nothing that shows: the game is not at rest before, and the cover's own limit is 11 s. */
    static final long AFTER_STOP_MS = 600L, MAX_WAIT_MS = 4000L;
    /**
     * Wait on for the notification of the app that was left {@code leftFor} ms ago and whose screen Android stopped {@code stoppedFor} ms ago? The app answers in its {@code onStop}, and Android calls that only when a screen that came
     * after it has come to rest: in the quick return that is the GAME, later than any fixed time on a slow device (run 51491659098, slower than the tablet: over 0.9 s in 10 of 10 returns, the app and its notification stayed).
     */
    static boolean waitsOn(String how, long leftFor, long stoppedFor) {
        if (leftFor < waitMs(how)) return true;
        if (QUICK.equals(how) || stoppedFor == STOP_UNKNOWN || leftFor >= MAX_WAIT_MS) return false;
        return stoppedFor < AFTER_STOP_MS;   // NOT_STOPPED is below it
    }
    /** {@code stored} = "late:<last update>" / "quick:<last update>"; what was learned is forgotten when the app is updated. SO2, {@code checked} (Android's own list is read after every return, {@link PanelList}): an app that never
     *  answered late is not waited for again just because it was updated (Kestrel is, every few days); should an update change that, the first return sees it and the next one waits. */
    static String learned(String stored, long lastUpdate, boolean asksForeground, boolean checked) {
        if (stored != null && (stored.endsWith(":" + lastUpdate) || checked && stored.startsWith(QUICK + ":"))) return stored.startsWith(LATE + ":") ? LATE : QUICK;
        return asksForeground ? UNKNOWN : QUICK;
    }
    static String store(String how, long lastUpdate) { return how + ":" + lastUpdate; }

    /**
     * SO2: an app still holds on to its service {@code since} ms after the push took its card away. Give it time to end by itself (Kestrel does, on its own main thread, which has its tabs to close first), or go to Settings for it
     * (about 4 s on the tablet)? {@code stays}: it was seen not to end by itself since its last update.
     */
    static final long CARD_GONE_MS = 2500L, CARD_GONE_KNOWN_MS = 500L;
    static boolean waitsForCard(long since, boolean stays) { return since < (stays ? CARD_GONE_KNOWN_MS : CARD_GONE_MS); }
    /**
     * What is remembered of an app that did not end by itself in time: "last update|times in a row|when". It counts as one that stays from the second time in a row on (once can be a slow moment of the tablet, and the short time would
     * then send every later return to Settings), and only for two days: with the short time nobody would see that it ends by itself after all.
     */
    static final long STAYS_FOR_MS = 48 * 3_600_000L;
    private static int stayed(String stored, long lastUpdate, long now) {
        try { String[] w = stored.split("\\|"); long at = Long.parseLong(w[2]); return Long.parseLong(w[0]) != lastUpdate || now < at || now - at > STAYS_FOR_MS ? 0 : Integer.parseInt(w[1]); } catch (RuntimeException e) { return 0; }
    }
    static boolean stays(String stored, long lastUpdate, long now) { return stayed(stored, lastUpdate, now) >= 2; }
    static String staysAgain(String stored, long lastUpdate, long now) { int n = stayed(stored, lastUpdate, now); return n >= 2 ? stored : lastUpdate + "|" + (n + 1) + "|" + now; }   // the two days run from the second time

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
    private static boolean names(List<String> texts, String label) {
        for (String t : texts) if (t != null && t.contains(label)) return true;
        return false;
    }

    /**
     * SO2: does a node of the screen carry the button's words? 2 = exactly {@code label} (lower case), 1 = it only begins with them, 0 = no. "Clear all silent notifications" (Android 10: the X of the panel's silent part) is another
     * button: 0 for "clear all". Pressed instead of the real one it took the silent notifications and left every other (a mail) where it was.
     */
    static int buttonFits(String text, String label) {
        String t = text == null ? "" : text.trim().toLowerCase(java.util.Locale.ROOT);
        return t.equals(label) ? 2 : t.startsWith(label) && !t.startsWith(label + " silent") ? 1 : 0;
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
