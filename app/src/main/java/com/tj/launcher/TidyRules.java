package com.tj.launcher;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * DB1 (Tj, 2026-11-28): "When I do the quick settings tile or app drawer app to return to the custom launcher ... I want it to close and end processes for all unnecessary apps. It needs to tidy up. ...
 * I saw a notification in the custom launcher for my kestrel browser app ... I want no notifications at all and a proper shutdown of unnecessary apps and processes when I press the return button."
 *
 * <p>The cause (research/DB1_RETURN_TIDY_2026-11-28.md): Kestrel's own "keep your page ready" hold is a foreground service with an ongoing, silent notification that the browser starts in
 * {@code onStop}, i.e. a moment AFTER the return left it; the old clean-up looked once, decided by where an app was opened ({@link AppOrigin}), and never looked again. Tidy asks what is TRUE
 * instead: which apps are open (a Recents card), notifying, or running a process, stops all of them except the ones that must live, and looks a second time.
 *
 * <p>Only decisions live here (pure, JVM-tested in {@code TidyRulesTest}); {@link ReturnReset} reads the facts and does the stopping. The switch OFF is the launcher exactly as before.
 */
public final class TidyRules {
    private TidyRules() {}

    /** The switch in Launcher control. Release default ON, debug default OFF (the repo's convention for a new Tj-facing behaviour: the older emulator sections keep their expectations; the new section sets it). */
    public static final String KEY = "tidy_return";
    public static boolean defaultOn(boolean debuggable) { return !debuggable; }

    /**
     * Does this return tidy? Only the tile and the drawer icon (Tj named exactly these two); the double Home press, the key / flurry / shake methods and a plain PIN unlock are not tidy returns.
     * Independent of the Pocket switch: that one adds the phone / Wi-Fi / preload steps, this one is about closing what is not needed.
     */
    public static boolean active(boolean switchOn, String via) {
        return switchOn && (PocketRules.VIA_TILE.equals(via) || PocketRules.VIA_ICON.equals(via));
    }

    /** What the device is asked per package (the glue backs it with PackageManager and Settings); a fake in the tests. */
    public interface Facts extends PocketRules.Facts {
        /**
         * The package hosts something Android has bound for the person: an enabled accessibility service, a notification listener or the live wallpaper. A force-stop would unbind it until the next boot,
         * so apps found only by what they are DOING now (cards, notifications, processes) are spared when this is true. (The old origin decision is not touched.)
         */
        boolean hostsBoundService(String pkg);
    }

    /**
     * The packages tidy force-stops: what the old clean-up already decided ({@code origin}: apps Quickstep opened, decided by the old rule which also closes the system apps Quickstep opened), plus every app
     * that is OPEN ({@code cards}: a Recents card), NOTIFYING ({@code notified}) or RUNNING ({@code running}: a live process) right now. Order: origin, cards, notified, running; no duplicates. Never LinkMeter,
     * the keyboards or the infrastructure of {@link PocketRules#keepPackage}, never what the old rule refuses (us, the stock launcher, the keyboard in use, the core system), and from the three NEW sources
     * never a system app that no update replaced, never a host of a bound service. An app that is only INSTALLED is never added: a force-stop puts an app into Android's "stopped" state, which silences its
     * pushes until it is opened again, so only what is open, notifying or running is stopped. Every list may be null (the helper could not answer).
     */
    public static List<String> stopList(Collection<String> origin, Collection<String> cards, Collection<String> notified, Collection<String> running, Facts facts) {
        Set<String> out = new LinkedHashSet<>();
        add(out, origin, facts, false);
        add(out, cards, facts, true);
        add(out, notified, facts, true);
        add(out, running, facts, true);
        return new ArrayList<>(out);
    }

    private static void add(Set<String> out, Collection<String> in, Facts facts, boolean fresh) {
        if (in == null) return;
        for (String p : in) {
            if (p == null || p.isEmpty() || out.contains(p)) continue;
            if (PocketRules.keepPackage(p) || !facts.mayClose(p)) continue;
            if (fresh && (facts.isSystemApp(p) || facts.hostsBoundService(p))) continue;
            out.add(p);
        }
    }

    /**
     * The second look, some time after the first stop: what is STILL open, notifying or running, by the same rules, except an app that now owns a Recents task that did not exist when the tidy began
     * ({@code seenTaskIds} = the ids of the first read): somebody opened it after the return, it is not a leftover. A service that the leave itself started (Kestrel's hold) has no new task, so it is caught.
     */
    public static List<String> secondLook(Collection<Integer> seenTaskIds, Map<Integer, String> tasksNow, Collection<String> notified, Collection<String> running, Facts facts) {
        Set<Integer> seen = seenTaskIds == null ? Collections.<Integer>emptySet() : new HashSet<>(seenTaskIds);
        List<String> cards = new ArrayList<>();
        Set<String> opened = new HashSet<>();
        if (tasksNow != null) for (Map.Entry<Integer, String> e : tasksNow.entrySet()) {
            if (e.getValue() == null) continue;
            if (seen.contains(e.getKey())) cards.add(e.getValue()); else opened.add(e.getValue());
        }
        List<String> out = stopList(null, cards, notified, running, facts);
        out.removeAll(opened);
        return out;
    }

    // ------------------------------------------------------------------------------------------------ how long the looks take (deadline first)

    /** Pause before the first look and before the second (ms): an app's onStop handler and a service it starts are up within a second of the home start. At most two looks. */
    static final long[] LOOK_DELAYS_MS = { 1100L, 1500L };
    /** Nothing in the tidy waits past this (ms since it began): a hung helper call must never hold the reset thread for ever. */
    public static final long TOTAL_CAP_MS = 7000L;

    /** A copy: callers may not change the table. */
    public static long[] lookDelaysMs() { return LOOK_DELAYS_MS.clone(); }

    /** The deadline is checked FIRST: is look number {@code round} (0 or 1) still allowed {@code elapsedMs} after the tidy began? */
    public static boolean lookAllowed(int round, long elapsedMs) {
        return round >= 0 && round < LOOK_DELAYS_MS.length && elapsedMs < TOTAL_CAP_MS;
    }

    // ------------------------------------------------------------------------------------------------ packages that host a bound service

    private static final Pattern PKG = Pattern.compile("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$");

    /**
     * The packages named in component lists such as Settings.Secure {@code enabled_accessibility_services} / {@code enabled_notification_listeners} ("pkg/Class:pkg2/pkg2.Class2"), or a bare package
     * (the live wallpaper's). Placeholders ("null", empty) and anything that is not a package name are skipped.
     */
    public static Set<String> hostPackages(String... lists) {
        Set<String> out = new LinkedHashSet<>();
        if (lists == null) return out;
        for (String l : lists) {
            if (l == null) continue;
            for (String part : l.split(":")) {
                String t = part.trim();
                if (t.isEmpty() || t.equals("null")) continue;
                int slash = t.indexOf('/');
                String pkg = slash > 0 ? t.substring(0, slash) : t;
                if (PKG.matcher(pkg).matches()) out.add(pkg);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ the line the lock log and the reset report carry

    /** LockLog cuts a line at 200 characters: the decision and the COUNTS come first, the unbounded lists last. */
    public static final int LINE_MAX = 200;

    /** One line: the way back, whether the helper was there, the counts, what was left, what was stopped, a note. Never longer than {@link #LINE_MAX}, never a newline. */
    public static String line(String via, boolean helper, int stoppedCount, int cards, int notifying, int running, List<String> stopped, List<String> left, String note) {
        StringBuilder b = new StringBuilder();
        b.append("via ").append(via).append(helper ? "" : " (no helper)").append(": stopped ").append(stoppedCount)
                .append(" (cards ").append(count(cards)).append(", notifying ").append(count(notifying)).append(", running ").append(count(running)).append(")");
        if (left != null && !left.isEmpty()) b.append("; LEFT ").append(left.size()).append(' ').append(left);
        if (stopped != null && !stopped.isEmpty()) b.append("; ").append(stopped);
        if (note != null && !note.isEmpty()) b.append("; ").append(note);
        return cap(b.toString(), LINE_MAX);
    }

    /** The line after the second look: what it found and stopped, what still notifies on purpose, a note. */
    public static String lookLine(List<String> found, List<String> left, String note) {
        StringBuilder b = new StringBuilder("second look: ");
        if (found == null || found.isEmpty()) b.append("nothing was left"); else b.append("stopped ").append(found.size()).append(" more ").append(found);
        if (left != null && !left.isEmpty()) b.append("; still notifying, kept on purpose ").append(left);
        if (note != null && !note.isEmpty()) b.append("; ").append(note);
        return cap(b.toString(), LINE_MAX);
    }

    /** The honest line when no shell helper answered: what the on-screen path can and cannot do. */
    public static String noHelperLine(String via, boolean accessibilityOn) {
        return cap("via " + via + ": no shell helper (the adb line is not running): " + (accessibilityOn
                ? "complete Recents clear + background processes only; an app's foreground service (Kestrel's hold) survives both unless its manifest says stopWithTask, only the helper ends it"
                : "the accessibility helper is off too: only background processes were asked to close"), LINE_MAX);
    }

    /** A list the helper could not read is -1: print "?", never a 0 that looks like "nothing there" (td run #801: notifying 0 beside a notification that was there). */
    private static String count(int n) { return n < 0 ? "?" : String.valueOf(n); }

    static String cap(String s, int max) {
        String t = s.replace('\r', ' ').replace('\n', ' ').trim();
        return t.length() <= max ? t : t.substring(0, max - 1) + "…";
    }
}
