package com.tj.launcher;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * DB2b (Tj, 2026-11-28 19:03 UTC: "I don't have the helper ... The return to custom launcher app and quick settings tile should close all apps that are unnecessary and do everything else this button already does as
 * quick as possible"). Without the shell helper the launcher cannot ask Android which apps still run something (the lists need the shell uid, or DUMP + PACKAGE_USAGE_STATS: emulator probe {@code nh}, run 817,
 * research/DB2_NO_HELPER_2026-11-28.md), and it cannot {@code am force-stop}. What it CAN do: (1) every foreground service must show a notification that "Clear all" does not remove, so after the Recents clear
 * the notification shade still lists exactly the apps that hold something; (2) press Settings > App info > Force stop + OK for those apps, behind the black cover, as Tj would by hand.
 *
 * <p>This class is only the decisions (pure, JVM-tested in {@code ShadeStopRulesTest}): which app a row of the shade belongs to, which apps are stopped (never more than {@link #MAX_APPS}, never one that must live, never one
 * that is already in Android's stopped state), how long the drive may take, the lock-log line. The shade read and the Settings drive live in {@code TjAccessibilityService}; the wiring in {@code ReturnReset}.
 */
public final class ShadeStopRules {
    private ShadeStopRules() {}

    /** At most this many apps are force-stopped through Settings in one return (each costs about 1.5-3 s behind the cover); the rest is left and said so in the lock log. */
    public static final int MAX_APPS = 4;
    /** The whole queue may take this long (ms) for {@code n} apps: a base for the first Settings start, then a budget per app. Checked on every look of the drive. */
    static final long BASE_MS = 3_000L, PER_APP_MS = 4_000L;

    public static long queueCapMs(int apps) { return apps <= 0 ? 0L : BASE_MS + apps * PER_APP_MS; }

    /** The lower-cased, trimmed label an app is looked up by (null / empty = no key). */
    public static String labelKey(CharSequence label) {
        if (label == null) return null;
        String t = label.toString().trim().toLowerCase(Locale.ROOT);
        return t.isEmpty() ? null : t;
    }

    /**
     * The pieces of one text of the shade that can be an app name: the whole text and its parts split at ", ", " • " and " · " and line ends (a row can be described as "Kestrel, Keeping your page ready, now").
     * Only the exact label of an installed app counts as a match, so a title that merely CONTAINS an app's name does not.
     */
    static List<String> pieces(CharSequence text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        String t = text.toString();
        String whole = labelKey(t);
        if (whole == null) return out;
        out.add(whole);
        for (String p : t.split(",|\\u2022|\\u00b7|\\n")) { String k = labelKey(p); if (k != null && !out.contains(k)) out.add(k); }
        return out;
    }

    /**
     * The packages whose label appears among the texts of the shade, in the order of the texts, no duplicates. {@code labelToPkgs} maps {@link #labelKey} to the installed apps that carry that label
     * (built from the NON-system apps only: the system's own rows, such as "Android System" or "Settings", never match). A label that is shared by more than {@link #MAX_SHARED} apps is too vague to act on.
     */
    static final int MAX_SHARED = 2;
    public static List<String> packagesForTexts(Collection<? extends CharSequence> texts, Map<String, List<String>> labelToPkgs) {
        Set<String> out = new LinkedHashSet<>();
        if (texts == null || labelToPkgs == null) return new ArrayList<>(out);
        for (CharSequence t : texts) {
            for (String piece : pieces(t)) {
                List<String> pk = labelToPkgs.get(piece);
                if (pk == null || pk.isEmpty() || pk.size() > MAX_SHARED) continue;
                out.addAll(pk);
            }
        }
        return new ArrayList<>(out);
    }

    /** What {@link #plan} decided. */
    public static final class Plan {
        public final List<String> stop;     // in this order, at most MAX_APPS
        public final int shadeApps;         // apps found in the shade (before the keep rules)
        public final int skipped;           // found but not stopped: kept on purpose, already stopped, or over the cap
        public final String basis;          // "shade", "sightings" or "none"
        Plan(List<String> stop, int shadeApps, int skipped, String basis) { this.stop = stop; this.shadeApps = shadeApps; this.skipped = skipped; this.basis = basis; }
    }

    /**
     * The apps to force-stop through Settings. {@code fromShade}: the apps whose name sits on a row that stayed in the shade after "Clear all" (ongoing = a foreground service). {@code shadeHadRows}: the shade showed
     * at least one row (so an empty match means "could not read it", not "nothing is there"); then {@code fromSightings} (apps whose notification the accessibility service heard since the last tidy) is the fallback,
     * at most {@link #FALLBACK_MAX} of them: a guess must stay small. Every candidate passes the keep rules of {@link TidyRules#stopList} (never LinkMeter, the keyboards, the infrastructure, us, the stock launcher,
     * a system app that no update replaced, a host of an enabled accessibility service / notification listener / the live wallpaper) and {@code alreadyStopped} apps are left (nothing runs there: no Settings visit,
     * no grey-button wait). Order: as found; the cap is {@link #MAX_APPS}.
     */
    static final int FALLBACK_MAX = 2;
    public static Plan plan(Collection<String> fromShade, Collection<String> fromSightings, boolean shadeHadRows, TidyRules.Facts facts, Set<String> alreadyStopped) {
        List<String> shade = fromShade == null ? new ArrayList<String>() : new ArrayList<>(new LinkedHashSet<>(fromShade));
        List<String> candidates = shade;
        String basis = shade.isEmpty() ? "none" : "shade";
        if (shade.isEmpty() && shadeHadRows && fromSightings != null && !fromSightings.isEmpty()) {
            candidates = new ArrayList<>();
            for (String p : new LinkedHashSet<>(fromSightings)) { if (candidates.size() >= FALLBACK_MAX) break; candidates.add(p); }
            basis = "sightings";
        }
        List<String> allowed = TidyRules.stopList(null, null, candidates, null, facts);   // the keep rules, once
        List<String> stop = new ArrayList<>();
        int skipped = candidates.size() - allowed.size();
        for (String p : allowed) {
            if (alreadyStopped != null && alreadyStopped.contains(p)) { skipped++; continue; }
            if (stop.size() >= MAX_APPS) { skipped++; continue; }
            stop.add(p);
        }
        return new Plan(stop, candidates.size(), skipped, basis);
    }

    // ------------------------------------------------------------------------------------------------ the line the lock log carries

    /** Pure: the outcome of one app of the queue, as one word for the line. */
    public static String word(int outcome) {
        switch (outcome) {
            case StockForceStop.OUT_RESTARTED: return "stopped";
            case StockForceStop.OUT_NOT_RUNNING: return "not running";
            case StockForceStop.OUT_FAILED: return "FAILED";
            default: return "left";
        }
    }

    /**
     * One line (LockLog cuts at {@link TidyRules#LINE_MAX}): the way back, "no helper", where the list came from, what was stopped and how long it took. {@code stopped} is "package=word" pairs.
     */
    public static String line(String via, String basis, int shadeApps, int skipped, List<String> stopped, long ms, String note) {
        StringBuilder b = new StringBuilder();
        b.append("via ").append(via).append(" (no helper): ").append(basis).append(" found ").append(shadeApps).append(", Force stop ").append(stopped == null ? 0 : stopped.size());
        if (skipped > 0) b.append(", kept/skipped ").append(skipped);
        b.append(", ").append(ms).append(" ms");
        if (stopped != null && !stopped.isEmpty()) b.append("; ").append(stopped);
        if (note != null && !note.isEmpty()) b.append("; ").append(note);
        return TidyRules.cap(b.toString(), TidyRules.LINE_MAX);
    }
}
