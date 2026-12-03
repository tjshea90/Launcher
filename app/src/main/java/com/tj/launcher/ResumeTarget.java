package com.tj.launcher;

/**
 * AD5 (Tj, 2026-11-06: "when I unlock to quickstep, it minimizes my open apps and goes to the home screen. Is this necessary?"). No. A handshake used to start the stock HOME behind the lock screen, which covered the app
 * Tj was in. Now the gesture brings back the Quickstep app that was in front when the tablet locked (started like a tap on its icon: its task comes forward exactly as it was); with nothing to come back to it is the
 * stock home as before. Pure rules, JVM-tested; {@link TjAccessibilityService} remembers the app and starts it.
 */
public final class ResumeTarget {
    public static final String KEY = "resume_qs_app";   // switch in Launcher control, default ON
    /** An app remembered longer ago than this is not brought back (its task is probably gone; the stock home is the honest answer). */
    public static final long MAX_AGE_MS = 6L * 60 * 60 * 1000;

    private ResumeTarget() {}

    /** The stock launcher's package (home AND its Recents screen): in front = there is no app to come back to. */
    public static boolean isStockHome(String pkg, String stockHomePkg) { return pkg != null && pkg.equals(stockHomePkg); }

    /**
     * Should this window be remembered as "the Quickstep app Tj is in"? Only while Quickstep is active and the tablet is unlocked; never our own launcher / Solitaire stand-in windows (those belong to the custom
     * account), the stock launcher, the system UI, "android" (system dialogs) or an empty name. (Keyboards are filtered by the caller.)
     */
    public static boolean remember(String pkg, String ownPkg, String stockHomePkg, boolean customMode, boolean keyguardLocked) {
        if (pkg == null || pkg.isEmpty() || customMode || keyguardLocked) return false;
        if (pkg.equals(ownPkg) || pkg.equals(stockHomePkg)) return false;
        return !"android".equals(pkg) && !"com.android.systemui".equals(pkg);
    }

    /**
     * Review RV2 (2026-11-06): the remembered time is stamped only when the foreground package CHANGES, so with one app in front all day the 6 h limit would run from when it first came forward and the resume
     * would silently stop. At the moment the screen goes off the app that is still in front is, by definition, the one Tj had open: refresh its time. Anything else keeps the old time.
     */
    public static long refreshedAt(String remembered, String foreground, long rememberedAtMs, long nowMs) {
        if (remembered == null || remembered.isEmpty() || !remembered.equals(foreground)) return rememberedAtMs;
        return nowMs;
    }

    /** Plain-words reason why {@link #pick} answered null (for the lock log and the tablet report: "why did the gesture open the stock home?"). Mirrors pick()'s conditions in the same order. */
    public static String whyNot(boolean enabled, String remembered, long rememberedAtMs, long nowMs) {
        if (!enabled) return "the switch is off";
        if (remembered == null || remembered.isEmpty()) return "no Quickstep app is remembered";
        if (rememberedAtMs <= 0 || nowMs < rememberedAtMs) return "the remembered time is not valid";
        if (nowMs - rememberedAtMs > MAX_AGE_MS) return "the remembered app is older than 6 hours";
        return "an app is remembered";
    }

    /** What the gesture starts: the remembered app (switch on, remembered recently), or null = the stock home. */
    public static String pick(boolean enabled, String remembered, long rememberedAtMs, long nowMs) {
        if (!enabled || remembered == null || remembered.isEmpty()) return null;
        if (rememberedAtMs <= 0 || nowMs < rememberedAtMs || nowMs - rememberedAtMs > MAX_AGE_MS) return null;
        return remembered;
    }

    // ------------------------------------------------------------ DL1: quiet while unlocked hears no window events; the usage events of that stretch say what they would have said

    /** Does this package have a launcher icon (the service answers from the package manager, with a small cache)? */
    public interface Launchable { boolean is(String pkg); }

    /** The remembered app and its time ({@code pkg} null = nothing to come back to), and the last package that came to the front (what the service's foreground tracking would hold: any window but the system UI and the keyboards; null = none). */
    public static final class Folded {
        public final String pkg; public final long at; public final String lastPkg;
        public Folded(String pkg, long at, String lastPkg) { this.pkg = pkg; this.at = at; this.lastPkg = lastPkg; }
    }

    /** Windows the service ignores before it asks anything else (the same list as TjAccessibilityService.trackForeground): the system UI and keyboards. */
    public static boolean isNoise(String pkg) {
        return pkg == null || "com.android.systemui".equals(pkg) || pkg.startsWith("com.google.android.inputmethod") || pkg.contains("inputmethod") || pkg.contains("keyboard") || pkg.contains("swiftkey");
    }

    /**
     * DL1: what the service would have remembered had it heard the windows. The same per-window rules as its {@code rememberQuickstepApp} and {@code quickstepHomeReached}, applied in time order to the activities that were
     * RESUMED during the quiet stretch ({@code times}, {@code packages}, {@code classes}: parallel arrays, oldest first): the stock home = Tj went home (nothing to come back to); OUR launcher home activity
     * ({@code ownHomeClass}) resuming = the same (TjHooks tells the service so); our other activities change nothing (the event path ignores them); the system UI, keyboards, "android" and windows without an icon
     * change nothing; any other app with an icon becomes the remembered one at that event's time. Starts from what was remembered when the stretch began.
     */
    public static Folded foldQuiet(String remembered, long rememberedAtMs, long[] times, String[] packages, String[] classes, String ownPkg, String ownHomeClass, String stockHomePkg, Launchable launchable) {
        String qs = remembered, last = null; long at = rememberedAtMs;
        int n = Math.min(times == null ? 0 : times.length, packages == null ? 0 : packages.length);
        for (int i = 0; i < n; i++) {
            String pk = packages[i];
            if (pk == null || pk.isEmpty() || isNoise(pk)) continue;
            last = pk;
            String cls = classes != null && i < classes.length ? classes[i] : null;
            if (isStockHome(pk, stockHomePkg)) { qs = null; continue; }
            if (pk.equals(ownPkg)) { if (ownHomeClass != null && ownHomeClass.equals(cls)) qs = null; continue; }
            if (!remember(pk, ownPkg, stockHomePkg, false, false)) continue;
            if (launchable != null && !launchable.is(pk)) continue;
            qs = pk; at = times[i];
        }
        return new Folded(qs, at, last);
    }
}
