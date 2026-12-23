package com.tj.launcher;

import android.app.ActivityManager;
import android.bluetooth.BluetoothAdapter;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import android.util.Log;
import com.android.launcher3.notification.NotificationListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Tj (2026-11-02): double Home back to the custom launcher "automatically and immediately closes all apps and clears all notifications and turns off all
 * connections ... and automatically and immediately opens the solitaire app". Each step is isolated (a failure in one never blocks the next), uses only normal
 * permissions (no secure settings, no lock-screen code), and the whole thing has a master switch in Launcher control.
 */
public final class ReturnReset {
    private static final String TAG = "TjReset";
    public static final String KEY = "return_reset";            // master switch, default ON
    public static final String APP_KEY = "return_app_label";    // label substring of the app to open, default "solitaire"
    public static final String DEFAULT_APP = "solitaire";
    public static final String CLEAR_NOTIF_KEY = "reset_clear_notifications";   // default ON
    public static final String CLEAR_RECENTS_KEY = "reset_clear_recents";       // default ON
    public static final String COVER_KEY = "reset_black_cover";                  // default ON: black cover while the reset drives the shade / Recents

    /**
     * BE2 / BE3 (Tj, 2026-11-07: "If it is better, do not start the custom launcher with solitaire, but start it with no apps at all and completely clear the recent apps list every time the custom launcher starts" /
     * "the custom launcher must be immediate or as close as possible"). CLEAN START: a custom session begins with the custom home alone on screen and an EMPTY Recents list; no stand-in app is started (a cold
     * Solitaire start on this 2 GB tablet was what kept the black cover up for seconds, and its task was one more card). "Begins" = a Quickstep session ends (plain PIN, double Home, the return methods) or the
     * tablet booted; NOT every unlock of a custom-only session and NOT every restart of our process (the system kills it under memory pressure: clearing then would close what Tj is using).
     * Shipped default ON; debug builds default OFF so the older emulator sections (written for the Solitaire behaviour) keep testing it; the new section sets it explicitly. OFF = the old Solitaire behaviour exactly.
     */
    public static final String CLEAN_START_KEY = "clean_start";
    /** Set at a new boot (clean start only): the persisted Recents list of the last boot is cleared at the first unlock. */
    public static final String BOOT_CLEAN_KEY = "clean_pending_boot";

    /** Pure: the default of the clean-start switch. */
    static boolean cleanStartDefault(boolean debuggable) { return !debuggable; }
    static boolean isDebuggable(Context c) { return (c.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0; }
    public static boolean cleanStart(Context c) { return Features.get(c, CLEAN_START_KEY, cleanStartDefault(isDebuggable(c))); }
    /** DB1 (Tj, 2026-11-28): the switch "Tidy up on Back to custom" (tile and icon). Release default ON, debug default OFF (the older emulator sections keep their expectations). OFF = the return exactly as before. */
    public static boolean tidyReturn(Context c) { return Features.get(c, TidyRules.KEY, TidyRules.defaultOn(isDebuggable(c))); }
    /** DB1: the one-line result of the last tidy return (Launcher control, the tablet report). */
    public static final String TIDY_LAST_KEY = "tidy_last";
    /** Seconds since the epoch when the boot flag was set (it expires after a day: code review 2026-11-07, a flag that outlived its boot would have cleared a later custom-only session). */
    public static final String BOOT_CLEAN_AT_KEY = "clean_pending_boot_at";
    static final int BOOT_CLEAN_MAX_AGE_S = 24 * 3600;
    /** Pure: is a boot flag set at {@code atS} still valid at {@code nowS}? */
    static boolean bootCleanValid(boolean flag, int atS, int nowS) { return flag && atS > 0 && nowS >= atS && nowS - atS <= BOOT_CLEAN_MAX_AGE_S; }
    private static int nowS() { return (int) (System.currentTimeMillis() / 1000L); }
    public static boolean bootCleanPending(Context c) { return bootCleanValid(Features.get(c, BOOT_CLEAN_KEY, false), Features.getInt(c, BOOT_CLEAN_AT_KEY, 0), nowS()); }
    public static void markBootClean(Context c) { if (cleanStart(c)) { Features.setInt(c, BOOT_CLEAN_AT_KEY, nowS()); Features.set(c, BOOT_CLEAN_KEY, true); } }
    public static void clearBootClean(Context c) { if (Features.get(c, BOOT_CLEAN_KEY, false)) Features.set(c, BOOT_CLEAN_KEY, false); }

    /**
     * BE3: does the complete clear of Recents have anything to do? Not when nothing was used since the last clear: the dirty flag, the tracker, Android's own usage log (any app resumed since, whoever opened it) and
     * a fresh boot all say "yes"; the first run after an install and any doubt count as "yes" too.
     */
    static boolean recentsNeeded(Context c) { return recentsNeededCheap(c) || !AppOrigin.usedSinceClearCached(c).isEmpty(); }   // the usage log is read at the LOCK (AppOrigin.refreshUsedCacheAsync), not on the unlock path

    /** The same without the usage-log query (a few preference reads): for the Enter tap, which runs on the main thread while the cover must go up at once. */
    static boolean recentsNeededCheap(Context c) {
        return !AppOrigin.tracked(c) || !AppOrigin.pending(c).isEmpty() || RecentsDirty.isDirty(c) || bootCleanPending(c);
    }

    public static boolean clearNotifications(Context c) { return Features.get(c, CLEAR_NOTIF_KEY, true); }
    public static boolean clearRecents(Context c) { return Features.get(c, CLEAR_RECENTS_KEY, true); }

    private ReturnReset() {}

    public static boolean enabled(Context c) { return Features.get(c, KEY, true); }

    /**
     * AC2 / AC8 (Tj, 2026-11-05: "I turned off the feature to automatically open solitaire, yet I see it in the Quickstep launcher recent apps often"; "it opens solitaire also. I turned the solitaire setting off,
     * so it shouldn't load it under the lock screen"). ROOT CAUSE: the "Open Solitaire" switch ({@link TjHooks#STARTUP_KEY}) was read only when the launcher STARTS; the lock-screen preparation started the target
     * app on every locked wake whatever the switch said, and every wake left a Solitaire task that Quickstep's Recents then listed. The preparation now asks this first.
     * (The RETURN reset keeps its own controls, the app-name box and "Plain (no app)": Tj asked for that behaviour on 2026-11-02.)
     */
    public static boolean autoOpenWanted(Context c) { return SolitaireMode.autoOpen(SolitaireMode.on(c), cleanStart(c), Features.get(c, TjHooks.STARTUP_KEY, true)); }   // BE3: a clean start never opens a stand-in app; HS5: Solitaire mode always does
    public static String appLabel(Context c) { return Features.getString(c, APP_KEY, DEFAULT_APP); }

    /**
     * N6: is the INVISIBLE path possible right now? Needs the shell helper (adb, once per boot) and the switch. Checked on the main thread: a refused local connection fails at once.
     * Cached for 4 s so the Enter-tap check and the unlock itself do not both pay for it.
     */
    private static volatile long invisAt = 0;
    private static volatile boolean invisVal = false;
    public static boolean invisibleReady(Context c) {
        if (!ShellHelper.enabled(c)) return false;
        long now = android.os.SystemClock.uptimeMillis();
        if (now - invisAt < 4000) return invisVal;
        boolean v = ShellHelper.reachable();
        invisVal = v; invisAt = now;
        return v;
    }

    /** The packages to force-stop on return: what Quickstep opened (or, before anything is tracked, every launchable app except the custom ones). Never us, the stock launcher, the keyboard, the target app. */
    private static java.util.List<String> invisibleTargets(Context c) {
        ComponentName stock = StockLauncher.cached(c);   // A9 (CW1): planning only, the same stock home for a minute
        String ime = null;
        String cur = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        if (cur != null && cur.contains("/")) ime = cur.substring(0, cur.indexOf('/'));
        String target = SolitaireMode.keepsTarget(SolitaireMode.on(c), cleanStart(c)) ? targetPackage(c) : null;   // BE3: a clean start has no stand-in: Solitaire is an app like any other; HS5: Solitaire mode keeps it
        java.util.Set<String> pkgs = new java.util.LinkedHashSet<>();
        if (AppOrigin.tracked(c)) pkgs.addAll(AppOrigin.pending(c));
        else {
            java.util.Set<String> keep = AppOrigin.custom(c);
            for (ResolveInfo ri : c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0))
                if (!keep.contains(ri.activityInfo.packageName)) pkgs.add(ri.activityInfo.packageName);
        }
        java.util.List<String> out = new ArrayList<>();
        for (String p : pkgs) {
            if (p.equals(target)) continue;
            if (ResetPolicy.shouldKill(p, c.getPackageName(), stock == null ? null : stock.getPackageName(), ime)) out.add(p);
        }
        return out;
    }

    /** BE2: the same guard for the Recents sweep. */
    static TaskOrigin.Guard guardFor(Context c) { return guard(c); }

    /** AA3: what may be closed at all (never this app, the stock launcher, the keyboard, the system). */
    private static TaskOrigin.Guard guard(final Context c) {
        ComponentName stock = StockLauncher.cached(c);   // A9 (CW1)
        final String stockPkg = stock == null ? null : stock.getPackageName();
        String cur = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        final String ime = (cur != null && cur.contains("/")) ? cur.substring(0, cur.indexOf('/')) : null;
        final String self = c.getPackageName();
        final boolean sol = SolitaireMode.on(c);
        final String keep = sol ? targetPackage(c) : null;   // HS5: in Solitaire mode no clean-up (force-stop, Recents by id, tidy, pocket, the hidden-app sweep) ever closes the app the return ends on
        return new TaskOrigin.Guard() { @Override public boolean mayClose(String pkg) { return SolitaireMode.mayClose(sol, keep, pkg, ResetPolicy.shouldKill(pkg, self, stockPkg, ime)); } };
    }

    /**
     * Solitaire (or the target app) at once; the Quickstep apps are force-stopped BEHIND it: Recents cards, notifications and processes vanish with no shade, no Recents screen, no cover.
     * BE3: in a clean start nothing is opened at all: the custom home is already the screen, and every Recents task is removed by id behind it (complete clear).
     */
    private static void runInvisible(final Context app, final boolean clean, final boolean pocket, final String tidyVia, final boolean sol) {
        final long t0 = android.os.SystemClock.uptimeMillis();
        new Thread(new Runnable() { @Override public void run() {
            // review 0.9.35: the planning (usage-log query, Settings read, first-run launcher query) runs here, not on the main thread before the home is settled; every value is used only below.
            // The usage window is bounded by Mode.qsEndAt (stored before this call) and the target is skipped by name, so the result is the same a few ms later.
            final java.util.List<String> pkgs; final boolean first; final String target; final TaskOrigin.Guard guard;
            try {   // an uncaught throw on this thread would kill the process (it used to surface on the caller's thread): log and skip the clean-up instead
                pkgs = invisibleTargets(app);
                first = !AppOrigin.tracked(app);
                target = SolitaireMode.keepsTarget(sol, clean) ? targetPackage(app) : null;
                guard = guard(app);
            } catch (Throwable t) { Log.e(TAG, "return planning failed", t); invisAt = 0; return; }
            try { radiosOff(app, pocket); } catch (Throwable t) { Log.e(TAG, "radios failed", t); }
            TaskOrigin.Outcome oc = TaskOrigin.finish(app, pkgs, target, guard, clean);   // AA3: ground truth from the helper's task list when a start-of-session snapshot exists
            final TidyPlan td = tidyVia != null ? tidyStop(app, oc.stop, guard) : null;   // DB1: what is TRUE now (cards, notifications, processes), not only where an app was opened
            final java.util.List<String> stop = td != null ? td.stop : (pocket ? pocketStop(app, oc.stop, guard) : oc.stop);   // CH1: every OPEN app (a Recents card or a notification) except LinkMeter, keyboards, system apps
            int n = ShellHelper.forceStop(stop);
            int m = (n >= 0 && !oc.removeIds.isEmpty()) ? ShellHelper.removeTasks(oc.removeIds) : 0;
            if (n >= 0) { AppOrigin.clearQuickstep(app); AppOrigin.setTracked(app); }
            if (clean && n >= 0 && oc.listed && m >= 0) { RecentsDirty.clear(app); clearBootClean(app); }   // BE3: the list was read and every task removed (no cap: the helper client sends them in chunks): the next return has nothing to redo
            invisAt = 0;
            String line = "INVISIBLE: " + (n < 0 ? "the shell helper stopped answering, " + stop.size() + " apps NOT stopped (next return uses the cover method)" : "force-stopped " + n + " of " + stop.size() + " apps" + (pocket ? " (pocket return: every open app)" : "")
                    + (first ? " (first run: every non-custom app)" : "") + " in " + (android.os.SystemClock.uptimeMillis() - t0) + " ms; no cover, no shade, no Recents screen; " + oc.note + (m != 0 ? " [task removal answered " + m + "]" : ""));
            report(app, line);
            if (td != null) {   // DB1: what was decided, written BEFORE the second look (a cut-off or a hung call must not lose it); then the second look
                String tl = TidyRules.line(tidyVia, true, Math.max(n, 0), td.cards, td.notifying, td.running, stop, null, n < 0 ? "NOT stopped: the helper stopped answering" : (n < stop.size() ? "the helper stopped " + n + " of " + stop.size() + " planned" : td.note));   // the REAL count, not the plan
                LockLog.add(app, "TIDY", tl); Features.setStringAsync(app, TIDY_LAST_KEY, tl);
                if (n >= 0) tidyLook(app, tidyVia, td, t0);
            }
        } }, "tj-reset-invisible").start();
        finalStep(app, clean, sol);
    }

    /** HS5: the last step of every return: Solitaire (Solitaire mode), else the home (a clean clean-up) or the target app, exactly as before. */
    private static void finalStep(Context app, boolean clean, boolean sol) {
        try {
            switch (SolitaireMode.ending(sol, clean)) {
                case SolitaireMode.END_SOLITAIRE: openApp(app, true); break;
                case SolitaireMode.END_HOME: settleHome(app); break;
                default: openApp(app);
            }
        } catch (Throwable t) { Log.e(TAG, "open app failed", t); }
    }

    /**
     * O4: the clean-up WITHOUT opening anything: force-stop Quickstep's apps (their notifications go with them), remove their Recents cards, radios off. Used at LOCK, so the unlock has nothing left to do.
     * Only with the shell helper (nothing here touches the screen). Returns false (and does nothing) when the helper is not reachable. BE3: with a clean start EVERY Recents task goes (complete clear).
     */
    public static boolean cleanAtLock(final Context c) {
        final Context app = c.getApplicationContext();
        if (!enabled(app) || !invisibleReady(app)) return false;
        final long t0 = android.os.SystemClock.uptimeMillis();
        final boolean clean = cleanStart(app);
        final java.util.List<String> pkgs = invisibleTargets(app);
        final boolean first = !AppOrigin.tracked(app);
        final boolean sol = SolitaireMode.on(app);
        final String target = SolitaireMode.keepsTarget(sol, clean) ? targetPackage(app) : null;
        final TaskOrigin.Guard guard = guard(app);
        new Thread(new Runnable() { @Override public void run() {
            try { radiosOff(app); } catch (Throwable t) { Log.e(TAG, "radios failed", t); }
            TaskOrigin.Outcome oc = TaskOrigin.finish(app, pkgs, target, guard, clean);   // AA3
            int n = ShellHelper.forceStop(oc.stop);
            int m = (n >= 0 && !oc.removeIds.isEmpty()) ? ShellHelper.removeTasks(oc.removeIds) : 0;
            if (n >= 0) { AppOrigin.clearQuickstep(app); AppOrigin.setTracked(app); }
            if (clean && n >= 0 && oc.listed && m >= 0) { RecentsDirty.clear(app); clearBootClean(app); }
            invisAt = 0;
            String line = "AT LOCK: " + (n < 0 ? "the shell helper stopped answering, " + oc.stop.size() + " apps NOT stopped" : "force-stopped " + n + " of " + oc.stop.size() + " apps" + (first ? " (first run: every non-custom app)" : "") + " in " + (android.os.SystemClock.uptimeMillis() - t0) + " ms; " + oc.note + (m != 0 ? " [task removal answered " + m + "]" : "") + " ")
                    + "; the unlock has nothing left to close";
            report(app, line);
            LockLog.add(app, "CLEANLOCK", (clean ? "complete clear: " : "") + oc.note);   // BE3: the persistent log shows what the lock-time clean-up did (it was only in the report before)
        } }, "tj-lock-clean").start();
        return true;
    }

    public static void run(final Context c) { run(c, false); }

    /**
     * CH1: {@code pocket} = the "Pocket return" switch is ON and the return came from the tile or the icon ({@link PocketRules#active}). Then the clean-up is the COMPLETE one whatever the clean-start switch
     * says (no stand-in app: Tj's list ends with the custom launcher, empty Recents), every open app but LinkMeter / the keyboards / system apps is force-stopped, and the radios are left to
     * {@link PocketReturn} (the tablet's Wi-Fi goes off when the phone has its order; Bluetooth stays on, LinkMeter reaches the phone over it). {@code pocket} false = the code below as it always was.
     */
    public static void run(final Context c, final boolean pocket) { run(c, pocket, null); }

    /** DB2b: the names of the installed apps, read on a low-priority thread while the Recents clear runs (the shade rows are matched against them at the end). */
    private static java.util.concurrent.FutureTask<java.util.Map<String, java.util.List<String>>> startLabels(final Context app) {
        java.util.concurrent.FutureTask<java.util.Map<String, java.util.List<String>>> t = new java.util.concurrent.FutureTask<java.util.Map<String, java.util.List<String>>>(new java.util.concurrent.Callable<java.util.Map<String, java.util.List<String>>>() {
            @Override public java.util.Map<String, java.util.List<String>> call() { return installedLabels(app); } });
        Thread lt = new Thread(t, "tj-tidy-labels"); lt.setPriority(Thread.MIN_PRIORITY); lt.start();
        return t;
    }

    /**
     * DB1: {@code tidyVia} = "tile" / "icon" when the return came from the tile or the icon with the tidy switch ON ({@link TidyRules#active}), else null. A tidy return stops every app that is open, notifying or
     * running (the facts, not where it was opened) and looks a second time ({@link #tidyStop}, {@link #tidyLook}); without the helper it always does the COMPLETE Recents clear (swiping the cards ends the services
     * that stop with their task). {@code tidyVia} null = the code below as it always was.
     */
    public static void run(final Context c, final boolean pocket, final String tidyVia) {
        if (!enabled(c)) return;
        final Context app = c.getApplicationContext();
        final boolean tidy = tidyVia != null;
        final boolean clean = cleanStart(app) || pocket || tidy;
        final boolean sol = SolitaireMode.on(app);   // HS5: the return ends in Solitaire whatever the clean-up was; OFF = every line below as in v0.9.35
        if (Exp.has("fast") && clean && clearRecents(app) && TjAccessibilityService.get() != null) {   // SO1 research switch "fast" (debug builds only)
            Exp.Push fp = Exp.push(app);
            if (fp != null) { runFast(app, TjAccessibilityService.get(), fp, pocket, tidyVia, clearNotifications(app), clean, sol); return; }
        }
        if (invisibleReady(app)) { NotifSightings.takeSince(app); runInvisible(app, clean, pocket, tidyVia, sol); return; }   // DB2b review: the "heard since the last tidy" list never outlives a return that did not read it
        if (!tidy) NotifSightings.takeSince(app);
        // DB2b: a tidy return WITHOUT the helper reads the names of the installed apps while the Recents clear runs (the shade rows are matched against them at the end)
        // DT1 F6b: only when the accessibility service runs (only runTidyNoHelper reads the names); a service that came up in between gets its task below, started late
        final java.util.concurrent.FutureTask<java.util.Map<String, java.util.List<String>>> labelsTask = !tidy || TjAccessibilityService.get() == null ? null : startLabels(app);
        // W1: the slow, blocking parts (a binder call per app, Wi-Fi/Bluetooth) run on their own thread, so the main thread starts pressing "Clear all" at once.
        new Thread(new Runnable() { @Override public void run() {
            try { killApps(app, pocket || tidy, sol); } catch (Throwable t) { Log.e(TAG, "kill failed", t); }
            try { radiosOff(app, pocket); } catch (Throwable t) { Log.e(TAG, "radios failed", t); }
        } }, "tj-reset-bg").start();
        final boolean notif = clearNotifications(app), recents = clearRecents(app);
        TjAccessibilityService svc = TjAccessibilityService.get();
        if (svc != null && recents && clean) { Exp.Push ep = Exp.push(app); if (ep != null) { runPush(app, svc, ep, pocket || tidy, tidyVia, notif, labelsTask, clean, sol); return; } }   // SO1 research switch "push" (debug builds only); only where the clean-up is the complete one (a clean-up that must spare some cards needs the Recents screen)
        if (tidy && svc != null) { runTidyNoHelper(app, svc, tidyVia, recents, labelsTask != null ? labelsTask : startLabels(app), sol); return; }   // DB2b: the complete clear, then what still holds something is force-stopped through Settings
        if (tidy) { NotifSightings.takeSince(app); String nl = TidyRules.noHelperLine(tidyVia, false); LockLog.add(app, "TIDY", nl); Features.setStringAsync(app, TIDY_LAST_KEY, nl); }   // DT1 F6b: nothing reads the "heard since" list on this path, so it goes (the DB2b rule above)   // DB1: say plainly what this path can and cannot do
        if (svc != null && (notif || recents)) {
            // B4: look first. Nothing in the status bar = no shade step; Recents untouched since the last clear = no Recents step. Both skipped = the home at once, nothing else on screen.
            Boolean icons = notif ? svc.hasNotificationIcons() : Boolean.FALSE;
            final boolean seen = notif && NotifSightings.dirty(app);   // BH1: something was posted since the shade was last cleared; a SILENT notification has no status-bar icon but the shade lists it
            final boolean doShade = NotifSightings.shadeStepWanted(notif, icons, seen);
            if (doShade) NotifSightings.clearDirty(app);   // whatever arrives from here on sets it again
            // D5: only apps opened from QUICKSTEP are closed; apps opened from the custom launcher stay. First run after install (untracked) clears everything once.
            // BE3 (clean start): complete clear = Recents "Clear all", whenever anything was used since the last clear (no label matching: nothing can be mis-matched or missed)
            final boolean tracked = AppOrigin.tracked(app);
            final java.util.Set<String> pendPkgs = AppOrigin.pending(app);
            final boolean doRecents = recents && (tidy || (clean ? recentsNeeded(app) : (!tracked || !pendPkgs.isEmpty())));   // DB1: a tidy return always clears Recents completely (no "nothing used since the last clear" shortcut: the tracking may be blind)
            final java.util.Set<String> labels = (!clean && tracked && !AppOrigin.custom(app).isEmpty()) ? labelsOf(app, pendPkgs) : null;   // selective dismissal only when something must be preserved
            // AI1: why an app was (not) closed is now in the lock log. v0.7.6 (review): LockLog cuts a line at 200 characters, so the decision flags and the COUNTS come first and the unbounded lists last
            LockLog.add(app, "RESET", "plan: " + (clean ? "clean start, " : "") + "tracked=" + tracked + ", Recents step=" + doRecents + ", shade step=" + doShade + " (icons=" + icons + ", seen=" + seen + "), pending=" + pendPkgs.size() + ", kept(custom)=" + AppOrigin.custom(app).size() + ", cards to close=" + labels + ", opened in Quickstep=" + pendPkgs);
            if (!doShade && !doRecents) {
                fastActive = false;
                svc.appendReport("nothing to clear (status bar shows no notifications" + (recents ? ", no app was opened from Quickstep since the last clear" : "") + "): " + (clean && !sol ? "the custom home stays" : "Solitaire at once"));
                Log.i(TAG, "RESET nothing to clear: " + (clean && !sol ? "the custom home stays" : "Solitaire at once"));
                finalStep(app, clean, sol);
                return;
            }
            final boolean fast = AnimationSpeedup.begin(app);   // Y2b: no animations while the reset runs (restored below, and by three failsafes)
            fastActive = fast;
            if (Features.get(app, COVER_KEY, true)) svc.showResetCover();   // the shade / Recents are driven behind a black cover: you never see them flicker
            // Android Go has no Notification access, and killBackgroundProcesses is not enough: press "Clear all" in the real shade / Recents, THEN open the app (BE3: then show the home).
            try { svc.runReset(doShade, doRecents, labels, seen, clean, new Runnable() { @Override public void run() {
                finalStep(app, clean, sol);   // the flags (dirty, boot) are cleared by the Recents step ITSELF, and only when it really finished (code review 2026-11-07)
                AnimationSpeedup.restoreLater(app, clean && !sol ? 2000 : (fast ? 700 : 0)); } }); return; }   // BF1: a clean start releases the animations the moment the custom home is in front (TjAccessibilityService.settleHome, or its own 1.5 s timeout); this timer is only the backstop. The Solitaire flow keeps its 700 ms
            catch (Throwable t) { Log.e(TAG, "accessibility reset failed, using the simple reset", t); svc.hideResetCover(); }
        } else if (svc == null && (notif || recents)) {
            Features.setStringAsync(app, TjAccessibilityService.RESET_REPORT_KEY, "Accessibility helper is OFF: notifications and Recents were NOT cleared (turn it on in Accessibility settings).");
        } else {
            Features.setStringAsync(app, TjAccessibilityService.RESET_REPORT_KEY, "Both Clear all switches are OFF.");
        }
        if (notif) { try { clearNotifications(); } catch (Throwable t) { Log.e(TAG, "notifications failed", t); } }
        finalStep(app, clean, sol);
        AnimationSpeedup.restoreLater(app, 0);
    }

    /**
     * BE3 (clean start): the custom home is the screen. After the clean-up (or when there was nothing to clean) the accessibility helper makes sure the custom launcher is the front window (one Home press if
     * Recents or the shade is still up) and takes the black cover away THE MOMENT it is: the cover used to stay until a cold Solitaire start was verified, which on this tablet took seconds.
     */
    static void settleHome(Context c) {
        TjAccessibilityService svc = TjAccessibilityService.get();
        if (svc != null) { svc.settleHome(); return; }
        try {   // no accessibility helper: nothing to press and nothing to watch, so start the custom home itself (quiet: the router's pre-arm start, no Home press, no stand-in app)
            Context app = c.getApplicationContext();
            app.startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(app.getPackageName()).putExtra(RouterActivity.EXTRA_PREARM, "custom").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        } catch (Throwable t) { Log.e(TAG, "settle home without the helper failed", t); }
    }

    /** True while this reset runs with the animations off: the waits can be shorter. */
    public static volatile boolean fastActive = false;

    /** The app labels of these packages (what a Recents card says). */
    private static java.util.Set<String> labelsOf(Context c, java.util.Set<String> pkgs) {
        java.util.Set<String> out = new java.util.HashSet<>();
        PackageManager pm = c.getPackageManager();
        for (String p : pkgs) {
            try { out.add(String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(p, 0)))); } catch (Throwable ignored) { }
        }
        return out;
    }

    private static void killApps(Context c) { killApps(c, false, false); }

    private static void killApps(Context c, boolean pocket, boolean sol) { killApps(c, pocket, sol, false); }

    /** {@code sys} (SO1 "push" / "fast" only): system apps too, because "Clear all" closed the ones that had a card and the invisible clear leaves every process alone. */
    private static void killApps(Context c, boolean pocket, boolean sol, boolean sys) {
        PackageManager pm = c.getPackageManager();
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        ComponentName stock = StockLauncher.find(c);
        String ime = null;
        String cur = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        if (cur != null && cur.contains("/")) ime = cur.substring(0, cur.indexOf('/'));
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        java.util.Set<String> keep = AppOrigin.custom(c);
        String solPkg = sol ? targetPackage(c) : null;   // HS5: the app the return ends on is never asked to close
        int n = 0;
        for (ResolveInfo ri : pm.queryIntentActivities(launcher, 0)) {
            String pkg = ri.activityInfo.packageName;
            if (!pocket && keep.contains(pkg)) continue;   // D5: apps opened from the custom launcher stay open (CH1: not in a pocket return: every open app closes)
            if (pocket && (sys ? PocketRules.keepOwn(pkg) : PocketRules.keepPackage(pkg) || isSystemApp(c, pkg))) continue;   // sys: Settings, the Play Store ... too: "Clear all" closed them when they had a card (e1, 51425343486: Settings stayed alive)
            if (!SolitaireMode.mayClose(sol, solPkg, pkg, true)) continue;
            if (ResetPolicy.shouldKill(pkg, c.getPackageName(), stock == null ? null : stock.getPackageName(), ime)) {
                am.killBackgroundProcesses(pkg);
                n++;
            }
        }
        Log.i(TAG, "asked Android to close " + n + " apps");
    }

    private static void clearNotifications() {
        NotificationListener l = NotificationListener.getInstanceIfConnected();
        if (l == null) { Log.i(TAG, "notifications NOT cleared: notification access is not enabled for the launcher"); return; }
        l.cancelAllNotifications();
        Log.i(TAG, "cleared notifications");
    }

    static void radiosOff(Context c) { radiosOff(c, false); }

    /** CH1: {@code pocket} = leave BOTH radios alone here: the tablet's Wi-Fi is switched off by {@link PocketReturn} at the right moment, and Bluetooth stays on (LinkMeter's way to the phone). */
    static void radiosOff(Context c, boolean pocket) {
        if (pocket) { Log.i(TAG, "radios left to the pocket return (Wi-Fi off after the phone's order, Bluetooth stays on)"); return; }
        final boolean keep = RadioIconHide.keepsRadiosOn(c);   // BS1 + BS2 (Tj): Wi-Fi and Bluetooth stay on (only if they already are: nothing here turns one on), only their symbols go
        WifiManager wm = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wm != null && wm.isWifiEnabled()) {
            if (keep) Log.i(TAG, "wifi left on (BS1: its symbol is hidden instead)");
            else { boolean ok = wm.setWifiEnabled(false); Log.i(TAG, "wifi off -> " + ok); }
        }
        BluetoothAdapter bt = BluetoothAdapter.getDefaultAdapter();
        if (bt != null && bt.isEnabled()) {
            if (PocketReturn.holdsBluetooth()) Log.i(TAG, "bluetooth left on (CH1: a pocket run is putting the phone to sleep over it)");   // review CH1: the lock rules run at the side key; LinkMeter's phone job needs Bluetooth for up to two minutes
            else if (keep) Log.i(TAG, "bluetooth left on (BS2: its symbol is hidden instead)");
            else { boolean ok = bt.disable(); Log.i(TAG, "bluetooth off -> " + ok); }
        }
    }

    /** CH1: a system app that no update replaced (never force-stopped by the pocket return); an unknown package counts as system (never touched). */
    static boolean isSystemApp(Context c, String pkg) {
        try {
            int f = c.getPackageManager().getApplicationInfo(pkg, 0).flags;
            return (f & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0 && (f & android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
        } catch (Throwable t) { return true; }
    }

    private static PocketRules.Facts pocketFacts(final Context app, final TaskOrigin.Guard guard) {
        return new PocketRules.Facts() {
            @Override public boolean mayClose(String pkg) { return guard.mayClose(pkg); }
            @Override public boolean isSystemApp(String pkg) { return ReturnReset.isSystemApp(app, pkg); }
        };
    }

    // ------------------------------------------------------------------------------------------------ DB2b: the tidy return WITHOUT the shell helper

    /** Installed apps by lower-cased label, user apps only (system apps that no update replaced never match a row of the shade). Blocking (a resource lookup per app): off the main thread. */
    static java.util.Map<String, java.util.List<String>> installedLabels(Context c) {
        java.util.Map<String, java.util.List<String>> m = new java.util.HashMap<>();
        try {
            PackageManager pm = c.getPackageManager();
            for (android.content.pm.ApplicationInfo ai : pm.getInstalledApplications(0)) {
                boolean system = (ai.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0 && (ai.flags & android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
                if (system || PocketRules.keepPackage(ai.packageName)) continue;
                String key = ShadeStopRules.labelKey(ai.loadLabel(pm));
                if (key == null) continue;
                java.util.List<String> l = m.get(key);
                if (l == null) { l = new ArrayList<>(); m.put(key, l); }
                l.add(ai.packageName);
            }
        } catch (Throwable t) { Log.e(TAG, "labels failed", t); }
        return m;
    }

    /** The packages among these that Android already holds in its "stopped" state (nothing of them runs: a Settings visit would find the Force stop button grey). */
    static java.util.Set<String> stoppedAmong(Context c, java.util.Collection<String> pkgs) {
        java.util.Set<String> out = new java.util.HashSet<>();
        PackageManager pm = c.getPackageManager();
        for (String p : pkgs) { try { if ((pm.getApplicationInfo(p, 0).flags & android.content.pm.ApplicationInfo.FLAG_STOPPED) != 0) out.add(p); } catch (Throwable ignored) { } }
        return out;
    }

    /**
     * DB2b (Tj, 2026-11-28 19:03: "I don't have the helper ... the return ... should close all apps that are unnecessary ... as quick as possible"): behind the black cover, (1) the COMPLETE Recents clear (cards by
     * swiping: the services that stop with their task end), (2) the notification shade: "Clear all", then the rows that STAY are the ongoing notifications of foreground services, (3) those apps (never more than
     * {@link ShadeStopRules#MAX_APPS}, never one that must live, never one that is already stopped) are force-stopped through Settings > App info, one after the other, (4) the custom home settles as always.
     * Nothing here waits on the main thread; the shade and Settings steps are accessibility looks every 40 / 120 ms; with nothing in the status bar and no notification heard since the last tidy the whole of (2) and (3) is skipped.
     */
    private static void runTidyNoHelper(final Context app, final TjAccessibilityService svc, final String via, final boolean recents, final java.util.concurrent.FutureTask<java.util.Map<String, java.util.List<String>>> labelsTask, final boolean sol) {
        final long t0 = android.os.SystemClock.uptimeMillis();
        final boolean fast = AnimationSpeedup.begin(app);   // no animations while it runs (restored below and by the usual failsafes)
        fastActive = fast;
        if (Features.get(app, COVER_KEY, true)) { svc.showResetCover(); svc.keepResetCover(11_000L); }   // the usual 4.5 s failsafe is shorter than Recents + the shade read; the Settings queue moves it again for its own budget
        final Runnable finish = new Runnable() { @Override public void run() {
            finalStep(app, true, sol);   // HS5: Solitaire mode ends in Solitaire (cold start: the Recents clear above closed its task), else the home as before
            AnimationSpeedup.restoreLater(app, sol ? 700 : 2000);
        } };
        final Runnable tail = new Runnable() { @Override public void run() { try { tidyTail(app, svc, via, labelsTask, t0, finish); } catch (Throwable t) { Log.e(TAG, "tidy tail failed", t); finish.run(); } } };
        LockLog.add(app, "RESET", "plan: tidy without the helper, Recents step=" + recents + ", the shade is read at the end");
        if (!recents) { tail.run(); return; }
        try { svc.runReset(false, true, null, false, true, tail); }
        catch (Throwable t) { Log.e(TAG, "accessibility reset failed, tidy goes on", t); tail.run(); }
    }

    /**
     * SO1: set by the PIN unlock when it did NOT start the custom home again because Solitaire already stands in front of it. Only then may a return trust "Solitaire is in front": every other way has just started the home, so
     * Solitaire lies BEHIND it although the window list still names it for a moment, and the push would close it (run 51403450350, plan idle, round 4).
     */
    static volatile boolean solitaireStands = false;
    private static boolean takeStands() { boolean v = solitaireStands; solitaireStands = false; return v; }

    /**
     * SO1 (Tj, 2026-12-23, research switch "push", debug builds only): the return WITHOUT the Recents screen. Solitaire is started at once, right after the custom home; the cards are pushed out behind it on a worker (no screen
     * needed), and only when the shade really has to be read the black cover stays up for that. {@code there} = Solitaire already stands in front (a plain PIN: it was started behind the lock screen), so nothing is started.
     * A push that did not work leaves the "Recents is dirty" flags alone (a real build would then take the old path).
     */
    private static void runPush(final Context app, final TjAccessibilityService svc, final Exp.Push ep, final boolean all, final String via, final boolean notif,
                                final java.util.concurrent.FutureTask<java.util.Map<String, java.util.List<String>>> labelsTask, final boolean clean, final boolean sol) {
        final long t0 = android.os.SystemClock.uptimeMillis();
        final String pkg = targetPackage(app);
        final boolean there = takeStands() && pkg != null && svc.isForeground(pkg);
        if (!there) startTargetBehindLock(app);   // one start, no look yet
        final long t1 = android.os.SystemClock.uptimeMillis();
        fastActive = AnimationSpeedup.begin(app);
        final boolean tidy = via != null, cover = Features.get(app, COVER_KEY, true);
        if (cover && !there && !Exp.has("nocover")) { svc.showResetCover(); if (tidy) svc.keepResetCover(11_000L); }
        Exp.log("runPush there=" + there + " start " + (t1 - t0) + " ms, cover " + (android.os.SystemClock.uptimeMillis() - t1) + " ms");
        final java.util.concurrent.CountDownLatch pushed = new java.util.concurrent.CountDownLatch(1), front = new java.util.concurrent.CountDownLatch(1);
        final boolean late = Exp.has("late") && !there;   // "late": the cards wait until Solitaire is in front (at most 1.5 s), so Android starts Solitaire without the push beside it
        final Thread pushThread = new Thread(new Runnable() { @Override public void run() {
            if (late) try { front.await(1500, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) { }
            boolean ok = false;
            try { ok = ep.push(app); } finally { pushed.countDown(); }
            if (ok) { RecentsDirty.clear(app); AppOrigin.clearQuickstep(app); AppOrigin.setTracked(app); clearBootClean(app); }
            closeApps(app, all, sol);   // the trim leaves the processes alone ("Clear all" did not, system apps included)
            Exp.log("push and kill done +" + (android.os.SystemClock.uptimeMillis() - t0) + " ms");
            android.os.SystemClock.sleep(500); ep.tidy(app);
            android.os.SystemClock.sleep(1000);   // killBackgroundProcesses passes over an app that Android has not put in the background yet ("Clear all" marks such an app and closes it later): ask once more (sopush run 51399497344, CS-B3)
            if (Mode.isCustom(app)) closeApps(app, all, sol);
        } }, "tj-push");
        pushThread.start();
        new Thread(new Runnable() { @Override public void run() {   // the look at the status bar costs a walk through SystemUI's tree: not on the main thread, which Android needs to finish the hand-over
            final Boolean icons = svc.hasNotificationIcons(); final boolean seen = NotifSightings.dirty(app); final java.util.List<String> since = NotifSightings.sincePackages(app);
            final boolean shade = NotifSightings.shadeStepWanted(notif || tidy, icons, seen) || (tidy && !since.isEmpty());
            LockLog.add(app, "RESET", "plan: " + (clean ? "clean start, " : "") + (tidy ? "tidy, " : "") + "Recents emptied without its screen, shade step=" + shade + " (icons=" + icons + ", seen=" + seen + ", since=" + since.size() + ")");
            Exp.log("shade=" + shade + " icons=" + icons + " seen=" + seen + " since=" + since + " +" + (android.os.SystemClock.uptimeMillis() - t0) + " ms");
            if (shade) { front.countDown(); try { pushed.await(1500, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) { } }   // services that end with their task must be gone before the rows are read (DB2b)
            MAIN.post(new Runnable() { @Override public void run() {
                final Runnable finish = new Runnable() { @Override public void run() { if (there && !shade) { svc.hideResetCover(); front.countDown(); } else confirmTarget(app, sol, clean, front, shade); AnimationSpeedup.restoreLater(app, clean && !sol ? 2000 : 700); } };
                if (!shade) { finish.run(); return; }
                if (cover) { svc.showResetCover(); svc.keepResetCover(11_000L); }
                if (tidy) { try { tidyTail(app, svc, via, labelsTask != null ? labelsTask : startLabels(app), t0, finish); } catch (Throwable t) { Log.e(TAG, "tidy tail failed", t); finish.run(); } }
                else { NotifSightings.clearDirty(app); svc.runReset(true, false, null, true, clean, finish); }
            } });
        } }, "tj-push-look").start();
    }

    private static volatile android.content.pm.ActivityInfo fastTarget; private static volatile String fastTargetKey;
    /** SO1 "fast": Solitaire's start screen from memory when it was resolved before in this process (the lookup loads the app's label again every time). A start that fails forgets it. */
    private static boolean startFast(Context app) {
        if (!autoOpenWanted(app)) return false;
        String pkg = targetForAction(app);
        if (pkg == null) return false;
        String key = pkg + "|" + appLabel(app);
        android.content.pm.ActivityInfo ai = key.equals(fastTargetKey) ? fastTarget : null;
        if (ai == null) { ai = targetLaunchInfo(app); if (ai == null) return false; fastTarget = ai; fastTargetKey = key; }
        ResolveInfo ri = new ResolveInfo(); ri.activityInfo = ai;
        try { launchOnce(app, ri, 0, SolitaireMode.on(app)); return true; }
        catch (Throwable t) { fastTargetKey = null; Log.e(TAG, "fast start failed", t); startTargetBehindLock(app); return true; }
    }

    /**
     * SO1 (research switch "fast", debug builds only): {@link #runPush} with everything that can wait taken off the main thread and out of Solitaire's way. Order: Solitaire is started, the plain cover goes up, the method returns
     * (Android needs this thread to hand the screen over). A worker asks for the shell helper (then the old invisible path runs), looks whether the shade must be read, waits for Solitaire, and only then empties Recents and closes
     * the apps. With something to clear in the shade the cards go first, as in {@link #runPush}.
     */
    private static void runFast(final Context app, final TjAccessibilityService svc, final Exp.Push ep, final boolean pocket, final String via, final boolean notif, final boolean clean, final boolean sol) {
        final long t0 = android.os.SystemClock.uptimeMillis();
        final boolean tidy = via != null, all = pocket || tidy, cover = Features.get(app, COVER_KEY, true);
        final String pkg = targetPackage(app), left = svc.takeLastApp();
        final boolean there = takeStands() && sol && pkg != null && svc.isForeground(pkg);
        if (!there) startFast(app);
        final long t1 = android.os.SystemClock.uptimeMillis();
        fastActive = false;
        if (cover && !there && !Exp.has("nocover")) { svc.showResetCover(); if (tidy) svc.keepResetCover(11_000L); }
        final long t2 = android.os.SystemClock.uptimeMillis();
        final java.util.concurrent.CountDownLatch front = new java.util.concurrent.CountDownLatch(1);
        final Thread th = new Thread(new Runnable() { @Override public void run() {
            if (invisibleReady(app)) { NotifSightings.takeSince(app); MAIN.post(new Runnable() { @Override public void run() { runInvisible(app, clean, pocket, via, sol); } }); return; }
            if (!tidy) NotifSightings.takeSince(app);
            // An app can start a foreground service (and show its notification) as an ANSWER to being left (Kestrel's "keep your page ready"; run 51404720761, scenario hold). "late" = seen doing it: the cover stays until its
            // notification is there. "" = an app of Tj's that could (it asks for the permission) and was never watched: the cover stays as long as the shipped clean-up needs before it looks. "quick" = watched, nothing came.
            final String how = left == null ? "quick" : lateState(app, left);
            final long until = "late".equals(how) ? 900 : how.isEmpty() ? 450 : 0;
            Boolean icons = svc.hasNotificationIcons();
            while (icons == null && android.os.SystemClock.uptimeMillis() - t0 < 500) { android.os.SystemClock.sleep(30); icons = svc.hasNotificationIcons(); }   // the quick-settings panel is still closing over the status bar
            boolean shade = shadeWanted(app, svc, notif, tidy, t0, "first look (start " + (t1 - t0) + ", cover " + (t2 - t1) + ", left " + left + " [" + how + "])");
            while (!shade && android.os.SystemClock.uptimeMillis() - t0 < until) { android.os.SystemClock.sleep(40); shade = shadeWanted(app, svc, notif, tidy, t0, null); }
            LockLog.add(app, "RESET", "plan: " + (clean ? "clean start, " : "") + (tidy ? "tidy, " : "") + "Recents emptied without its screen, shade step=" + shade + (until > 0 ? " (waited for " + left + ")" : ""));
            if (!shade) {
                MAIN.post(new Runnable() { @Override public void run() { if (there) { svc.hideResetCover(); front.countDown(); } else confirmTarget(app, sol, clean, front, false); } });
                try { front.await(1500, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) { }
            }
            if (!Mode.isCustom(app)) return;   // gone to Quickstep meanwhile: nothing of it is closed
            final boolean ok = ep.push(app), alone = svc.peekLastApp() == null;   // an app that came in front since the home start may lie before the home: then the canary does not speak for it
            if (ok && alone) { RecentsDirty.clear(app); AppOrigin.clearQuickstep(app); AppOrigin.setTracked(app); clearBootClean(app); }
            Features.setStringAsync(app, TjAccessibilityService.RESET_REPORT_KEY, "recents: " + (ok ? "emptied without its screen" : "the invisible clear did NOT work") + " (+" + (android.os.SystemClock.uptimeMillis() - t0) + " ms)");
            if (shade) fastShade(app, svc, via, clean, sol, cover, t0, front);
            closeApps(app, all, sol);
            try { radiosOff(app, pocket); } catch (Throwable t) { Log.e(TAG, "radios failed", t); }
            Exp.log("push and kill done +" + (android.os.SystemClock.uptimeMillis() - t0) + " ms");
            android.os.SystemClock.sleep(400); ep.tidy(app);
            boolean came = false;
            for (int look = 0; look < 2; look++) {   // later looks: only to learn. The game is on screen: it is never covered again. What came late is closed by the next return (its sighting stays noted)
                long at = look == 0 ? 800 : 1800, w = t0 + at - android.os.SystemClock.uptimeMillis();
                if (w > 0) android.os.SystemClock.sleep(w);
                if (!Mode.isCustom(app)) return;
                if (look == 1) closeApps(app, all, sol);   // see runPush: an app that was not in the background yet
                if (left != null && !came && NotifSightings.sincePackages(app).contains(left)) {
                    came = true; setLateState(app, left, "late");
                    LockLog.add(app, "RESET", "a notification came after the return (" + left + "): the next return waits for it");
                }
            }
            if (left != null && !came && !shade && how.isEmpty()) setLateState(app, left, "quick");
            Exp.log("later looks: came=" + came + " how=" + how);
            if (shade) { android.os.SystemClock.sleep(2500); if (Mode.isCustom(app)) svc.rememberStayingIcons(); }
        } }, "tj-fast");
        th.start();
    }

    /** SO1 "fast": what is known of the app being left: "late", "quick", or "" (an installed app that asks for foreground services and was never watched since its last update). */
    private static String lateState(Context c, String pkg) {
        try {
            android.content.pm.PackageInfo pi = c.getPackageManager().getPackageInfo(pkg, PackageManager.GET_PERMISSIONS);
            if (isSystemApp(c, pkg) || PocketRules.keepPackage(pkg)) return "quick";   // never force-stopped anyway
            String v = c.getSharedPreferences("tj_so_late", 0).getString(pkg, "");
            if (v.endsWith(":" + pi.lastUpdateTime)) return v.substring(0, v.indexOf(':'));
            return pi.requestedPermissions != null && java.util.Arrays.asList(pi.requestedPermissions).contains("android.permission.FOREGROUND_SERVICE") ? "" : "quick";
        } catch (Throwable t) { return ""; }
    }
    private static void setLateState(Context c, String pkg, String how) {
        try { c.getSharedPreferences("tj_so_late", 0).edit().putString(pkg, how + ":" + c.getPackageManager().getPackageInfo(pkg, 0).lastUpdateTime).apply(); } catch (Throwable ignored) { }
    }

    /** SO1 "fast": is there anything the shade must be read for? */
    private static boolean shadeWanted(Context app, TjAccessibilityService svc, boolean notif, boolean tidy, long t0, String log) {
        final Boolean icons = svc.hasNotificationIcons(); final boolean seen = NotifSightings.dirty(app); final java.util.List<String> since = NotifSightings.sincePackages(app);
        final boolean shade = NotifSightings.shadeStepWanted(notif || tidy, icons, seen) || (tidy && !since.isEmpty());
        if (log != null || shade) Exp.log("shade=" + shade + " icons=" + icons + " seen=" + seen + " since=" + since + " +" + (android.os.SystemClock.uptimeMillis() - t0) + " ms " + (log == null ? "(waited)" : log));
        return shade;
    }

    private static void fastShade(final Context app, final TjAccessibilityService svc, final String via, final boolean clean, final boolean sol, final boolean cover, final long t0, final java.util.concurrent.CountDownLatch front) {
        MAIN.post(new Runnable() { @Override public void run() {
            fastActive = AnimationSpeedup.begin(app);
            if (cover) { svc.showResetCover(); svc.keepResetCover(11_000L); }
            final Runnable finish = new Runnable() { @Override public void run() { confirmTarget(app, sol, clean, front, true); AnimationSpeedup.restoreLater(app, clean && !sol ? 2000 : 700); } };
            if (via != null) { try { tidyTail(app, svc, via, startLabels(app), t0, finish); } catch (Throwable t) { Log.e(TAG, "tidy tail failed", t); finish.run(); } }
            else { NotifSightings.clearDirty(app); svc.runReset(true, false, null, true, clean, finish); }
        } });
    }

    private static void closeApps(Context app, boolean all, boolean sol) {
        try { killApps(app, all, sol, all); } catch (Throwable t) { Log.e(TAG, "kill failed", t); }
    }

    /** SO1 (research switch "push"): Solitaire was started already; look until it is in front, start it again only when it does not come (or when a Settings visit went over it). */
    private static void confirmTarget(Context app, boolean sol, boolean clean, java.util.concurrent.CountDownLatch front, boolean afterShade) {
        String pkg = sol ? targetForAction(app) : null;
        List<String> labels = new ArrayList<>();
        List<ResolveInfo> ris = pkg == null ? new ArrayList<ResolveInfo>() : launchablesOf(app, pkg, labels);
        if (ris.isEmpty()) { front.countDown(); finalStep(app, clean, sol); return; }
        int i = Math.max(0, ResetPolicy.pickLabel(labels, appLabel(app)));
        TjAccessibilityService svc = TjAccessibilityService.get();
        if (afterShade && svc != null && !svc.isForeground(pkg)) launchOnce(app, ris.get(i), 0, true);   // after the shade or a Settings visit something else may be in front: started again it only comes forward
        verifyFast(app, ris.get(i), labels.get(i), front);
    }

    private static void tidyTail(final Context app, final TjAccessibilityService svc, final String via, final java.util.concurrent.FutureTask<java.util.Map<String, java.util.List<String>>> labelsTask, final long t0, final Runnable finish) {
        svc.keepResetCover(9_000L);   // Recents took its time: the shade read and the plan still fit under the cover
        final Boolean icons = svc.hasNotificationIcons();
        final boolean seen = NotifSightings.dirty(app);
        final java.util.List<String> since = NotifSightings.sincePackages(app);
        if (!NotifSightings.shadeStepWanted(true, icons, seen) && since.isEmpty()) {   // nothing in the status bar, nothing heard since the last tidy: no shade visit, no Settings visit
            String l = ShadeStopRules.line(via, "none", 0, 0, null, android.os.SystemClock.uptimeMillis() - t0, "no notification in the status bar or heard since the last tidy");
            LockLog.add(app, "TIDY", l); Features.setStringAsync(app, TIDY_LAST_KEY, l);
            finish.run();
            return;
        }
        final boolean clearAll = clearNotifications(app);   // Tj's "Clear notifications" switch still decides whether "Clear all" is pressed; the rows that stay are read either way
        if (clearAll) NotifSightings.clearDirty(app);
        final java.util.List<String> iconsBefore = Exp.has("icons") || Exp.has("fast") ? svc.iconTexts() : null;   // SO1: an app counts as cleared only when its icon was there before "Clear all" and is gone after it
        svc.readShade(clearAll, new TjAccessibilityService.ShadeRead() { @Override public void done(final boolean rows0, final java.util.List<String> texts0, final String note) {
            new Thread(new Runnable() { @Override public void run() {   // the plan reads the label list (a worker may still be filling it) and the package manager: never on the main thread
                boolean rows = rows0; java.util.List<String> texts = texts0;
                if (iconsBefore != null && note != null && note.contains("Clear all pressed") && note.contains("list NOT found")) {   // SO1: the shade closed itself after "Clear all": ask the icons what stayed
                    java.util.List<String> stay = svc.iconsLeft(since, iconsBefore, 500);
                    if (stay != null) { since.clear(); since.addAll(stay); texts = new java.util.ArrayList<>(); rows = !stay.isEmpty(); }
                }
                java.util.Map<String, java.util.List<String>> labels = null;
                if (texts != null && !texts.isEmpty()) {   // review item 5 (v0.9.39): no shade rows = nothing to match, so no wait for the label list (the result is empty either way)
                    try { labels = labelsTask.get(1500, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (Throwable ignored) { }
                }
                final java.util.List<String> fromShade = ShadeStopRules.packagesForTexts(texts, labels);
                NotifSightings.takeSince(app);
                if (isDebuggable(app)) LockLog.add(app, "TIDY", "debug: the shade showed " + texts.size() + " texts " + (texts.size() > 12 ? texts.subList(0, 12) : texts) + "; matched " + fromShade);   // debug builds only (the CI emulator shows nothing of Tj's): says how a Settings / SystemUI of another make words its rows
                java.util.Set<String> all = new java.util.LinkedHashSet<>(fromShade); all.addAll(since);
                final ShadeStopRules.Plan plan = ShadeStopRules.plan(fromShade, since, rows, tidyFacts(app, guard(app)), stoppedAmong(app, all));
                final String why = labels == null && texts != null && !texts.isEmpty() ? "app names not read in time; " + note : note;
                if (plan.stop.isEmpty()) {
                    String l = ShadeStopRules.line(via, plan.basis, plan.shadeApps, plan.skipped, null, android.os.SystemClock.uptimeMillis() - t0, why);
                    LockLog.add(app, "TIDY", l); Features.setStringAsync(app, TIDY_LAST_KEY, l); report(app, "TIDY " + l);
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(finish);
                    return;
                }
                new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() { @Override public void run() {
                    svc.forceStopApps(plan.stop, "tidy " + via, new Runnable() { @Override public void run() {
                        String l = ShadeStopRules.line(via, plan.basis, plan.shadeApps, plan.skipped, svc.lastForceStopResults(), android.os.SystemClock.uptimeMillis() - t0, why);
                        LockLog.add(app, "TIDY", l); Features.setStringAsync(app, TIDY_LAST_KEY, l); report(app, "TIDY " + l);
                        finish.run();
                    } });
                } });
            } }, "tj-tidy-plan").start();
        } });
    }

    // ------------------------------------------------------------------------------------------------ DB1: the tidy return

    /** What the helper says is TRUE right now (a field is null when it could not answer). */
    private static final class TidyRead {
        java.util.LinkedHashMap<Integer, String> tasks;
        java.util.Set<String> notified, running;
        boolean oldHelper;
        boolean none() { return tasks == null && notified == null && running == null; }
    }

    /** Blocking: three helper calls (about 0.3 s on the tablet). */
    private static TidyRead tidyRead() {
        TidyRead r = new TidyRead();
        r.tasks = ShellHelper.listTasks();
        r.notified = ShellHelper.notifPackages();
        r.running = ShellHelper.runningPackages();
        r.oldHelper = r.running == null && ShellHelper.lastWasUnknownCommand();   // a helper started before this app was updated does not know PROCPKGS
        return r;
    }

    /** Packages that host something Android bound for the person (an enabled accessibility service or notification listener, the live wallpaper): a force-stop would unbind it until the next boot. */
    static java.util.Set<String> boundHosts(Context c) {
        String acc = null, nl = null, wall = null;
        try { acc = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES); } catch (Throwable ignored) { }
        try { nl = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners"); } catch (Throwable ignored) { }
        try { android.app.WallpaperInfo wi = android.app.WallpaperManager.getInstance(c).getWallpaperInfo(); if (wi != null) wall = wi.getPackageName(); } catch (Throwable ignored) { }
        return TidyRules.hostPackages(acc, nl, wall);
    }

    private static TidyRules.Facts tidyFacts(final Context app, final TaskOrigin.Guard guard) {
        final java.util.Set<String> bound = boundHosts(app);
        return new TidyRules.Facts() {
            @Override public boolean mayClose(String pkg) { return guard.mayClose(pkg); }
            @Override public boolean isSystemApp(String pkg) { return ReturnReset.isSystemApp(app, pkg); }
            @Override public boolean hostsBoundService(String pkg) { return bound.contains(pkg); }
        };
    }

    /** What {@link #tidyStop} decided and saw: the list to stop, the task ids that existed (the second look leaves an app with a NEWER task alone), the counts for the log. */
    private static final class TidyPlan {
        java.util.List<String> stop = new ArrayList<>();
        java.util.Set<Integer> seenIds = new java.util.LinkedHashSet<>();
        int cards, notifying, running;
        String note = "";
        TidyRules.Facts facts;
    }

    /** DB1 (blocking): the old decision plus every app that has a card in Recents, a notification, or a live process, minus what must live ({@link TidyRules#stopList}). */
    private static TidyPlan tidyStop(Context app, java.util.List<String> origin, TaskOrigin.Guard guard) {
        TidyPlan p = new TidyPlan();
        p.facts = tidyFacts(app, guard);
        TidyRead r = tidyRead();
        java.util.Collection<String> cards = r.tasks == null ? null : r.tasks.values();
        if (r.tasks != null) p.seenIds.addAll(r.tasks.keySet());
        p.stop = TidyRules.stopList(origin, cards, r.notified, r.running, p.facts);
        p.cards = cards == null ? -1 : new java.util.HashSet<>(cards).size();   // -1 = the helper could not read that list (printed "?")
        p.notifying = r.notified == null ? -1 : r.notified.size();
        p.running = r.running == null ? -1 : r.running.size();
        if (r.oldHelper) p.note = "the helper is older than this app (no process list): start it again";
        else if (r.none()) p.note = "the helper answered nothing: old rules only";
        return p;
    }

    /**
     * DB1: the second look. An app reacts to being left AFTER the return looked (Kestrel starts its "keep your page ready" foreground service in onStop, a moment after the home start): read what is TRUE again and
     * stop what is still open, notifying or running by the same rules, never an app that owns a task that did not exist when the tidy began (somebody opened it a moment ago). At most two looks, the deadline is
     * checked FIRST ({@link TidyRules#lookAllowed}). Blocking: only on the reset thread; the main thread never waits for it.
     */
    private static void tidyLook(Context app, String via, TidyPlan p, long t0) {
        java.util.List<String> found = new ArrayList<>();
        java.util.List<String> left = new ArrayList<>();
        String note = "";
        long[] delays = TidyRules.lookDelaysMs();
        for (int round = 0; round < delays.length; round++) {
            long since = android.os.SystemClock.uptimeMillis() - t0;
            if (!TidyRules.lookAllowed(round, since)) { note = "look " + (round + 1) + " skipped: time is up"; break; }
            try { Thread.sleep(Math.min(delays[round], Math.max(0L, TidyRules.TOTAL_CAP_MS - since))); } catch (InterruptedException e) { note = "interrupted"; break; }
            TidyRead r = tidyRead();
            if (r.none()) { note = "the helper stopped answering at look " + (round + 1); break; }
            if (r.tasks == null) { note = "look " + (round + 1) + " skipped: no task list, so an app opened a moment ago cannot be told from a leftover"; break; }   // review 2026-11-28: never stop on a guess
            java.util.List<String> more = TidyRules.secondLook(p.seenIds, r.tasks, r.notified, r.running, p.facts);
            left = new ArrayList<>();
            if (r.notified != null) for (String n : r.notified) if (!more.contains(n)) left.add(n);   // still notifying and kept on purpose (LinkMeter, the system, an app opened a moment ago)
            if (more.isEmpty()) break;
            int n = ShellHelper.forceStop(more);
            if (n < 0) { note = "the helper stopped answering while stopping " + more.size(); break; }
            found.addAll(more);
            if (round == delays.length - 1) note = "last stop not re-read";
        }
        String ll = TidyRules.lookLine(found, left, note);
        LockLog.add(app, "TIDY", ll);
        Features.setStringAsync(app, TIDY_LAST_KEY, ll);
        report(app, "TIDY " + ll);
    }

    /** CH1 (blocking: two helper calls): the old decision plus every app with a card in Recents or a notification in the shade. */
    private static java.util.List<String> pocketStop(Context app, java.util.List<String> origin, TaskOrigin.Guard guard) {
        java.util.LinkedHashMap<Integer, String> tasks = ShellHelper.listTasks();
        java.util.Set<String> notified = ShellHelper.notifPackages();
        return PocketRules.stopList(origin, tasks == null ? null : tasks.values(), notified, pocketFacts(app, guard));
    }

    /**
     * CH1 step 10: at the LOCK, in the custom launcher, close the apps that have a notification (force-stop: their notifications go with them) so the lock screen shows none. Helper only; one blocking
     * round on its own thread. Recents is left to the lock's own drawer-only sweep (what Tj opened from the custom launcher stays until the next pocket return).
     */
    public static void pocketCleanAtLock(final Context c) {
        final Context app = c.getApplicationContext();
        final TaskOrigin.Guard guard = guard(app);
        new Thread(new Runnable() { @Override public void run() {
            try {
                java.util.List<String> stop = PocketRules.stopList(null, null, ShellHelper.notifPackages(), pocketFacts(app, guard));
                int n = stop.isEmpty() ? 0 : ShellHelper.forceStop(stop);
                LockLog.add(app, "POCKET", "at lock: " + (n < 0 ? "the helper stopped answering, " + stop.size() + " notifying app(s) NOT stopped" : "closed " + n + " notifying app(s) " + stop));
            } catch (Throwable t) { Log.e(TAG, "pocket lock clean failed", t); }
        } }, "tj-pocket-lock").start();
    }

    private static volatile String cachedLabel, cachedPkg;
    private static volatile long cachedAt = 0;
    private static volatile boolean refreshing = false;
    /** Review LOW2 (2026-11-12): a stored "no app" ("") was taken on trust in this process and its background re-check has not landed yet ({@link #targetForAction}). */
    private static volatile boolean noneUnchecked = false;
    private static final long TARGET_TTL_MS = 10 * 60_000;
    private static final long NO_TARGET_TTL_MS = 5 * 60_000;   // "no such app installed" is re-checked off the calling thread after 5 min (CA1 S7: was 30 s = a label scan of every app, ~350 ms on the tablet, every 30 s in Quickstep once Solitaire is gone)

    /**
     * Package of the app we open / keep in Recents (e.g. Solitaire), or null. AB2 (efficiency): finding it means asking Android for the label of EVERY launchable app (a resource lookup in each APK: on
     * the MT8168 that is 100+ ms and it ran on the main thread every 30 s, on every return to the custom launcher and on every app launch). Now the answer is kept for 10 minutes, REMEMBERED in
     * the preferences across process restarts (checked to still be installed), and re-checked on a background thread; only the very first lookup for a label scans on the calling thread.
     */
    /** CA1 S7 review LOW7: an app was installed: a remembered "no such app" is re-checked at the next ask (off the calling thread), not 5 minutes later. */
    public static void forgetMissingTarget() { if (cachedPkg == null) cachedAt = -NO_TARGET_TTL_MS - 1; }   // older than any TTL even right after a boot (elapsedRealtime small)

    public static String targetPackage(Context c) {
        final Context app = c.getApplicationContext();
        final String label = appLabel(app);
        long now = android.os.SystemClock.elapsedRealtime();
        if (cachedLabel != null && cachedLabel.equals(label)) {
            String known = cachedPkg;
            if (known != null && !isInstalled(app, known)) return scanTarget(app, label);          // uninstalled since: look again now (the rare case; one cheap package lookup otherwise)
            if (now - cachedAt > (known == null ? NO_TARGET_TTL_MS : TARGET_TTL_MS) && !refreshing) refreshTargetAsync(app, label);
            return known;
        }
        String saved = Features.getString(app, "target_pkg_for_" + label.toLowerCase(java.util.Locale.ROOT), null);
        int kind = savedKind(saved);
        if (kind == SAVED_NO_APP) {                     // BY1a A2: the last full scan found no app for this label: a known "none", re-checked off the calling thread (it was a full label scan on the calling thread, often main, in every new process)
            cachedPkg = null; cachedAt = now; cachedLabel = label;
            noneUnchecked = true;
            refreshTargetAsync(app, label);
            return null;
        }
        if (kind == SAVED_PACKAGE && isInstalled(app, saved)) {
            cachedLabel = label; cachedPkg = saved; cachedAt = now;
            refreshTargetAsync(app, label);            // is there a better match now? (off the calling thread)
            return saved;
        }
        return scanTarget(app, label);                  // the first time ever for this label
    }

    /** BY1a A2 (pure): what a stored answer of {@link #scanTarget} means: nothing stored (never scanned for this label), "" (the scan found no app), or a package (still to be checked as installed). */
    static final int SAVED_NOTHING = 0, SAVED_NO_APP = 1, SAVED_PACKAGE = 2;
    static int savedKind(String saved) { return saved == null ? SAVED_NOTHING : saved.isEmpty() ? SAVED_NO_APP : SAVED_PACKAGE; }

    private static boolean isInstalled(Context c, String pkg) {
        try { c.getPackageManager().getApplicationInfo(pkg, 0); return true; } catch (PackageManager.NameNotFoundException e) { return false; }
    }

    /** The slow, complete search; stores the answer in memory and in the preferences. */
    private static String scanTarget(Context app, String label) {
        long t0 = android.os.SystemClock.elapsedRealtime();
        List<String> labels = new ArrayList<>();
        List<ResolveInfo> ris = launchables(app, labels);
        int i = ResetPolicy.pickLabel(labels, label);
        String pkg = i < 0 ? null : ris.get(i).activityInfo.packageName;
        cachedPkg = pkg; cachedLabel = label; cachedAt = android.os.SystemClock.elapsedRealtime();
        Features.setString(app, "target_pkg_for_" + label.toLowerCase(java.util.Locale.ROOT), pkg == null ? "" : pkg);
        noneUnchecked = false;
        Log.i(TAG, "target app for '" + label + "' = " + pkg + " (full scan of " + ris.size() + " apps took " + (android.os.SystemClock.elapsedRealtime() - t0) + " ms)");
        return pkg;
    }

    /**
     * The target for a path that ACTS on the answer (starts the app, or goes Home because there is none). Review LOW2 (2026-11-12): a stored "no app" taken on trust in a new process while its background
     * re-check is still running could send the startup Home although the app was installed since (clean start off, Solitaire reinstalled, process restarted): such a "none" is checked now, once (the
     * scan these paths always ran before BY1a A2; never on the common paths).
     */
    private static String targetForAction(Context c) {
        String pkg = targetPackage(c);
        if (pkg == null && noneUnchecked) { Context app = c.getApplicationContext(); pkg = scanTarget(app, appLabel(app)); }
        return pkg;
    }

    private static void refreshTargetAsync(final Context app, final String label) {
        if (refreshing) return;
        refreshing = true;
        new Thread(new Runnable() { @Override public void run() {
            try { scanTarget(app, label); } catch (Throwable t) { Log.e(TAG, "target refresh failed", t); } finally { refreshing = false; }
        } }, "tj-target-scan").start();
    }

    /** The launchable activities of ONE package (a handful, not the whole phone) and the index of the one whose label best matches ours (0 if none does). */
    private static List<ResolveInfo> launchablesOf(Context c, String pkg, List<String> labelsOut) {
        PackageManager pm = c.getPackageManager();
        List<ResolveInfo> ris = pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg), 0);
        for (ResolveInfo ri : ris) labelsOut.add(String.valueOf(ri.loadLabel(pm)));
        return ris;
    }

    /** Label of the app we would open, or null if none is installed (used by Launcher control's status line). */
    public static String findAppLabel(Context c) {
        String pkg = targetPackage(c);
        if (pkg == null) return null;
        List<String> labels = new ArrayList<>();
        launchablesOf(c, pkg, labels);
        int i = ResetPolicy.pickLabel(labels, appLabel(c));
        return labels.isEmpty() ? null : labels.get(i < 0 ? 0 : i);
    }

    /** HS10: the start screen of the app we would open (the one {@link #launchOnce} starts), or null when none is installed. */
    static android.content.pm.ActivityInfo targetLaunchInfo(Context c) {
        String pkg = targetForAction(c);
        if (pkg == null) return null;
        List<String> labels = new ArrayList<>();
        List<ResolveInfo> ris = launchablesOf(c, pkg, labels);
        if (ris.isEmpty()) return null;
        int i = ResetPolicy.pickLabel(labels, appLabel(c));
        return ris.get(i < 0 ? 0 : i).activityInfo;
    }

    private static List<ResolveInfo> launchables(Context c, List<String> labelsOut) {
        PackageManager pm = c.getPackageManager();
        List<ResolveInfo> ris = pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        for (ResolveInfo ri : ris) labelsOut.add(String.valueOf(ri.loadLabel(pm)));
        return ris;
    }

    /** N3: start the target app once, with no verification loop and no Home press: used while the lock screen still covers everything (the accessibility check cannot see behind it). */
    public static void startTargetBehindLock(Context c) {
        Context app = c.getApplicationContext();
        if (!autoOpenWanted(app)) { Log.i(TAG, "lock-screen preparation: the target app is NOT started (\"Open Solitaire automatically\" is off)"); return; }   // AC2/AC8
        String pkg = targetForAction(app);
        if (pkg == null) return;
        List<String> labels = new ArrayList<>();
        List<ResolveInfo> ris = launchablesOf(app, pkg, labels);
        if (ris.isEmpty()) return;
        int i = ResetPolicy.pickLabel(labels, appLabel(app));
        launchOnce(app, ris.get(i < 0 ? 0 : i), 0);
    }

    /** N3: might the return reset have anything to do (used to decide whether the black cover goes up at the Enter tap)? */
    public static boolean mayHaveWork(Context c) {
        if (!enabled(c) || invisibleReady(c)) return false;   // the invisible path needs no cover
        return clearNotifications(c) || (clearRecents(c) && (cleanStart(c) ? recentsNeededCheap(c) : (!AppOrigin.tracked(c) || !AppOrigin.pending(c).isEmpty())));
    }

    /** Puts the target app in front because the custom launcher just STARTED (boot / restart). Same safe, verified launch as the return reset; nothing else is touched. */
    public static void openStartupApp(Context c) { Context app = c.getApplicationContext(); openApp(app, SolitaireMode.on(app)); }

    /**
     * HS5: a plain PIN unlock of a custom session in Solitaire mode: Solitaire in front (the lock preparation usually started it behind the keyguard already: then this only confirms it and takes the cover away).
     * Returns false (nothing done) when Solitaire mode is off.
     */
    public static boolean openSolitaireAfterUnlock(Context c) {
        Context app = c.getApplicationContext();
        if (!SolitaireMode.on(app) || !enabled(app)) return false;
        openApp(app, true);
        return true;
    }

    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());

    /** Starts the target app and makes sure it ends up in FRONT: re-starts it (harmless if already on top) up to 3 more times, checking with the accessibility helper when it is on. */
    private static void openApp(final Context c) { openApp(c, false); }

    /** HS5: {@code solitaire} = Solitaire mode: started whatever the clean start says, without the window animation, and not started again when it is already in front. */
    private static void openApp(final Context c, final boolean solitaire) {
        if (!solitaire && cleanStart(c)) { settleHome(c); return; }   // BE3: a clean start never starts a stand-in app
        final long t0 = android.os.SystemClock.elapsedRealtime();
        final List<String> labels = new ArrayList<>();
        String targetPkg = targetForAction(c);                     // AB2: cached, no label loading for every installed app (LOW2: an unchecked stored "none" is checked once)
        List<ResolveInfo> ris = targetPkg == null ? new ArrayList<ResolveInfo>() : launchablesOf(c, targetPkg, labels);
        int i = ris.isEmpty() ? -1 : Math.max(0, ResetPolicy.pickLabel(labels, appLabel(c)));
        Log.i(TAG, "openApp: target resolved in " + (android.os.SystemClock.elapsedRealtime() - t0) + " ms");
        if (i < 0) {
            Log.i(TAG, "no app matching '" + appLabel(c) + "' found"); report(c, "app: no app matching '" + appLabel(c) + "' is installed");
            // Nothing to put in front, so leave Recents / the shade ourselves (found by the E1 emulator test: Recents stayed open). No Solitaire start can race with this Home press.
            TjAccessibilityService svc = TjAccessibilityService.get();
            if (svc != null) { svc.hideResetCover(); svc.goHome(); }
            return;
        }
        final ResolveInfo ri = ris.get(i);
        final String label = labels.get(i);
        if (solitaire) {
            TjAccessibilityService svc = TjAccessibilityService.get();
            if (svc != null && !ProfileSession.homeJustStarted() && svc.isForeground(ri.activityInfo.packageName)) { svc.hideResetCover(); report(c, "app: " + label + " is already on screen (Solitaire mode)"); return; }   // the lock preparation put it there: no second start, no flicker
        }
        launchOnce(c, ri, 0, solitaire);
        scheduleVerify(c, ri, label, 1);
    }

    private static void launchOnce(Context c, ResolveInfo ri, int attempt) { launchOnce(c, ri, attempt, SolitaireMode.on(c)); }

    private static void launchOnce(Context c, ResolveInfo ri, int attempt, boolean solitaire) {
        Intent hosted = SolHost.hostIntent(c, ri.activityInfo, solitaire, SolitaireMode.noAnimation(solitaire));   // HS10: switch OFF (the default) = null after one preference read, the start below is unchanged
        if (hosted != null && SolHost.startHosted(c, hosted)) { Log.i(TAG, "start app attempt " + (attempt + 1) + " (through the Solitaire host)"); return; }   // HS11 review 3: a start that fails falls through to the normal start
        Intent it = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED | (attempt > 0 ? Intent.FLAG_ACTIVITY_REORDER_TO_FRONT : 0)
                        | (SolitaireMode.noAnimation(solitaire) ? Intent.FLAG_ACTIVITY_NO_ANIMATION : 0));   // HS5: Solitaire mode = full screen at once, no slide
        c.startActivity(it);
        Log.i(TAG, "start app attempt " + (attempt + 1));
    }

    private static void scheduleVerify(final Context c, final ResolveInfo ri, final String label, final int attempt) {
        if (attempt == 1 && (Exp.has("look") || Exp.pushOn() || ProfileSession.homeJustStarted())) { verifyFast(c, ri, label, null); return; }   // SO1 research switches (debug builds only)
        MAIN.postDelayed(new Runnable() { @Override public void run() {
            try {
                TjAccessibilityService svc = TjAccessibilityService.get();
                if (!Mode.isCustom(c)) { if (svc != null) svc.hideResetCover(); return; }   // review item 2 (v0.9.39): the owner went to Quickstep meanwhile (handshake, triple Home): a late start must not put the app back over it
                boolean front = svc != null && svc.isForeground(ri.activityInfo.packageName);
                if (front) { report(c, "app: " + label + " is on screen" + (attempt > 1 ? " (needed " + attempt + " starts)" : "")); if (svc != null) svc.hideResetCover(); return; }
                if (attempt >= 5) { if (svc != null) svc.hideResetCover(); report(c, "app: " + label + " was started " + attempt + " times but could not be confirmed on screen" + (svc == null ? " (accessibility helper off, cannot check)" : "")); return; }
                launchOnce(c, ri, attempt);                 // not in front yet (e.g. the home screen came up late): bring it forward again
                scheduleVerify(c, ri, label, attempt + 1);
            } catch (Throwable t) { Log.e(TAG, "verify failed", t); }
        } }, attempt == 1 ? (fastActive ? 300 : 450) : 500);
    }

    /** SO1 (research switches "look" and "push", debug builds only): the same rule as {@link #scheduleVerify} (a start that did not take is repeated after 450, then every 500 ms, five starts at most), but looked at every 40 ms, so the cover goes when Solitaire is in front and not at the next half second. */
    private static void verifyFast(final Context c, final ResolveInfo ri, final String label, final java.util.concurrent.CountDownLatch front) {
        final long t0 = android.os.SystemClock.uptimeMillis();
        final int[] starts = {1};
        MAIN.postDelayed(new Runnable() { @Override public void run() {
            try {
                TjAccessibilityService svc = TjAccessibilityService.get();
                if (!Mode.isCustom(c)) { if (svc != null) svc.hideResetCover(); return; }
                long dt = android.os.SystemClock.uptimeMillis() - t0;
                if (svc != null && svc.isForeground(ri.activityInfo.packageName)) { Exp.log("in front +" + dt + " ms, starts=" + starts[0]); if (front != null) front.countDown(); report(c, "app: " + label + " is on screen" + (starts[0] > 1 ? " (needed " + starts[0] + " starts)" : "")); svc.hideResetCover(); return; }
                if (dt >= 450 + 500L * (starts[0] - 1)) {
                    if (starts[0] >= 5) { if (svc != null) svc.hideResetCover(); report(c, "app: " + label + " was started " + starts[0] + " times but could not be confirmed on screen" + (svc == null ? " (accessibility helper off, cannot check)" : "")); return; }
                    launchOnce(c, ri, starts[0]); starts[0]++;
                }
                MAIN.postDelayed(this, 40);
            } catch (Throwable t) { Log.e(TAG, "verify failed", t); }
        } }, 40);
    }

    private static void report(Context c, String line) {
        TjAccessibilityService svc = TjAccessibilityService.get();
        if (svc != null) svc.appendReport(line);
        else Features.setStringAsync(c, TjAccessibilityService.RESET_REPORT_KEY, line);
        Log.i(TAG, line);
    }
}
