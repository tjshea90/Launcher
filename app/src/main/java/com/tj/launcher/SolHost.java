package com.tj.launcher;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.List;

/**
 * HS10 (Tj, 2026-12-15: "Build it as an option in launcher settings i can toggle on or off, off should ensure that the launcher functions exactly as it does now without this feature"):
 * "Keep Solitaire out of the unlocked launcher".
 *
 * Why: the lock preparation starts Solitaire behind the lock screen so a PIN unlock shows it at once. A secret handshake then puts Quickstep on top of that
 * live Solitaire, and Recents is one shared list, so Solitaire's card (and the running game) sits in the unlocked launcher.
 * Android only lets an app remove ITS OWN tasks (no helper, no adb: Tj has neither). So with the switch ON every Solitaire start made by the custom
 * launcher goes through {@link SolHostActivity}: our own task, whose first screen starts Solitaire's screen INSIDE that task. When the owner goes to
 * Quickstep the whole task (Solitaire's screens with it) is closed and taken out of Recents with {@link ActivityManager.AppTask#finishAndRemoveTask()}.
 * The cost (told to Tj before he chose it): after a handshake Solitaire starts fresh at the next return to the custom launcher.
 *
 * OFF (the default): every entry point here returns at once (before any other work) and the launcher behaves exactly as v0.9.39.
 */
public final class SolHost {
    private SolHost() { }

    private static final String TAG = "TjSolHost";
    /** The switch (Launcher control). Default OFF in every build. */
    public static final String KEY = "sol_keep_out";
    /** One status line for Launcher control ("what happened last"). */
    public static final String STATUS_KEY = "sol_keep_out_status";
    /** The extras SolHostActivity reads. */
    static final String EXTRA_PKG = "com.tj.launcher.solhost.pkg";
    static final String EXTRA_CLS = "com.tj.launcher.solhost.cls";
    static final String EXTRA_NO_ANIM = "com.tj.launcher.solhost.noanim";

    /** How long after the switch into Quickstep the hosted task is closed (Quickstep's own home is put in front first, so nothing flashes). */
    static final long[] SWEEP_DELAYS_MS = {350, 1500};

    public static boolean on(Context c) { return Features.get(c, KEY, false); }

    // ---------------------------------------------------------------- pure rules (unit tested)

    /** May Solitaire's start screen live inside a task that is not its own? Not when Android always gives it its own task (singleTask, singleInstance, document mode). */
    static boolean hostable(int launchMode, int documentLaunchMode) {
        if (launchMode == ActivityInfo.LAUNCH_SINGLE_TASK || launchMode == ActivityInfo.LAUNCH_SINGLE_INSTANCE) return false;
        return documentLaunchMode == ActivityInfo.DOCUMENT_LAUNCH_NONE;
    }

    /** Should a Solitaire start go through the host? Only with the switch ON, Solitaire mode ON, and a start screen that can be hosted. */
    static boolean routeStart(boolean switchOn, boolean solitaireMode, boolean hostable) {
        return switchOn && solitaireMode && hostable;
    }

    /** Should a tap on Solitaire's icon in the drawer go through the host? As {@link #routeStart}, and only in the custom launcher and only for the Solitaire package. */
    static boolean routeDrawer(boolean switchOn, boolean solitaireMode, boolean custom, String pkg, String targetPkg, boolean hostable) {
        return switchOn && solitaireMode && custom && pkg != null && pkg.equals(targetPkg) && hostable;
    }

    /** Should the hosted task be closed now? Only with the switch ON and outside the custom launcher (the owner is in Quickstep). */
    static boolean removeWanted(boolean switchOn, boolean custom) {
        return switchOn && !custom;
    }

    /** Is this task one of ours made by the host? (its first screen is SolHostActivity) */
    static boolean isHostTask(ComponentName base, String ourPkg) {
        return base != null && ourPkg != null && ourPkg.equals(base.getPackageName()) && SolHostActivity.class.getName().equals(base.getClassName());
    }

    // ---------------------------------------------------------------- the start

    static boolean hostable(ActivityInfo ai) { return ai != null && hostable(ai.launchMode, ai.documentLaunchMode); }

    /**
     * The intent that starts Solitaire through the host, or null (start it the normal way). The first check is the switch, so OFF costs one preference read.
     * The intent is the SAME every time (same component, no action, no data): Android then brings an existing host task to the front instead of adding a second host.
     */
    static Intent hostIntent(Context c, ActivityInfo ai, boolean solitaireMode, boolean noAnimation) {
        if (!on(c)) return null;
        boolean ok = hostable(ai);
        if (!routeStart(true, solitaireMode, ok)) {
            if (solitaireMode && ai != null && !ok) status(c, "Solitaire always opens in its own task, so it starts the normal way; at the handshake its app is closed instead");
            return null;
        }
        Intent it = new Intent(c, SolHostActivity.class)
                .putExtra(EXTRA_PKG, ai.packageName).putExtra(EXTRA_CLS, ai.name).putExtra(EXTRA_NO_ANIM, noAnimation)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | (noAnimation ? Intent.FLAG_ACTIVITY_NO_ANIMATION : 0));
        return it;
    }

    /** Drawer tap (launcher3 BaseDraggingActivity.startActivitySafely): the host intent for a Solitaire icon in the custom launcher, else null. */
    public static Intent forDrawer(Context c, Intent launch) {
        try {
            if (!on(c) || launch == null) return null;   // OFF: nothing else is looked at
            ComponentName cn = launch.getComponent();
            if (cn == null) return null;
            boolean sol = SolitaireMode.on(c);
            boolean custom = Mode.isCustom(c);
            if (!sol || !custom) return null;
            String target = ReturnReset.targetPackage(c);
            if (!cn.getPackageName().equals(target)) return null;
            ActivityInfo ai = c.getPackageManager().getActivityInfo(cn, 0);
            if (!routeDrawer(true, true, true, cn.getPackageName(), target, hostable(ai))) return null;
            Log.i(TAG, "drawer: Solitaire goes through the host");
            return hostIntent(c, ai, true, SolitaireMode.noAnimation(true));
        } catch (Throwable t) { Log.e(TAG, "drawer route failed", t); return null; }
    }

    /** Launcher control: how the switch will work with the Solitaire that is installed (one package-manager lookup; nothing when Solitaire mode is off). */
    public static String describe(Context c) {
        try {
            if (!SolitaireMode.on(c)) return "Solitaire mode is off, so this switch does nothing";
            ActivityInfo ai = ReturnReset.targetLaunchInfo(c);
            if (ai == null) return "no Solitaire app found";
            return hostable(ai) ? "your Solitaire can be held in a task this launcher closes" : "your Solitaire always opens in its own task, so at the handshake its app is closed instead (its card goes when Recents opens)";
        } catch (Throwable t) { return "could not check"; }
    }

    // ---------------------------------------------------------------- the removal

    private static Handler main;   // lazy: the pure rules above load this class in plain unit tests
    private static Handler main() { if (main == null) main = new Handler(Looper.getMainLooper()); return main; }

    /** Mode.set: Quickstep just began. With the switch ON, close the hosted task a moment later (after Quickstep's home is in front). OFF: returns at once. */
    static void onQuickstepBegins(Context c) { sweepSoon(c, "Quickstep began"); }

    /** The same sweep, by name: the handshake was accepted (also when a Quickstep session outlived the lock, so the mode does not flip and Mode.set never calls {@link #onQuickstepBegins}). */
    public static void sweepSoon(Context c, final String why) {
        try {
            if (!on(c)) return;
            final Context app = c.getApplicationContext();
            for (long d : SWEEP_DELAYS_MS) main().postDelayed(new Runnable() { @Override public void run() { removeIfQuickstep(app, why); } }, d);
        } catch (Throwable t) { Log.e(TAG, "schedule failed", t); }
    }

    /** Closes every hosted Solitaire task (and its Recents card) when the switch is ON and the owner is not in the custom launcher. Returns how many were closed. */
    public static int removeIfQuickstep(Context c, String why) {
        try {
            if (!on(c)) return 0;
            if (!removeWanted(true, Mode.isCustom(c))) return 0;
            int n = removeAll(c, why);
            if (n == 0) closeUnhostable(c, why);
            return n;
        } catch (Throwable t) { Log.e(TAG, "remove failed", t); return 0; }
    }

    /** The switch was flipped (Launcher control): any hosted task is closed whatever the mode, so turning it OFF leaves no Solitaire behind in a task of ours (the next start is the normal one). */
    public static void switched(Context c, boolean nowOn) {
        try { removeAll(c, nowOn ? "switch turned ON" : "switch turned OFF"); status(c, nowOn ? "ON: Solitaire will open inside a task this launcher can close" : "OFF: Solitaire opens the normal way"); } catch (Throwable t) { Log.e(TAG, "switch tidy failed", t); }
    }

    /** Should Solitaire's process be closed instead? (it could not be hosted: it always opens in its own task, which only Android itself may remove) */
    static boolean killInstead(boolean solitaireMode, boolean hostable, boolean inFront) {
        return solitaireMode && !hostable && !inFront;
    }

    /**
     * The fallback for a Solitaire that always opens in its own task (singleTask / singleInstance / document mode): its task cannot be removed by us, so its PROCESS is closed
     * (killBackgroundProcesses, which Android only does for an app that is not on screen). Solitaire is then not running in the unlocked launcher; the card that stays is closed by the
     * Recents filter (v0.9.39) when Recents opens. The next return starts Solitaire fresh, the same cost as the hosted way.
     */
    private static void closeUnhostable(Context c, String why) {
        try {
            if (!SolitaireMode.on(c)) return;
            ActivityInfo ai = ReturnReset.targetLaunchInfo(c);
            if (ai == null || hostable(ai)) return;
            TjAccessibilityService svc = TjAccessibilityService.get();
            boolean inFront = svc != null && svc.isForeground(ai.packageName);
            if (!killInstead(true, false, inFront)) return;
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) return;
            am.killBackgroundProcesses(ai.packageName);
            status(c, "Solitaire opens in its own task, so its app was closed instead (" + why + "); its card is closed when Recents opens");
            LockLog.add(c, "SOLHOST", "closed the Solitaire app (own task, cannot be hosted): " + why);
        } catch (Throwable t) { Log.e(TAG, "close fallback failed", t); }
    }

    private static int removeAll(Context c, String why) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        if (am == null) return 0;
        List<ActivityManager.AppTask> tasks = am.getAppTasks();
        int n = 0;
        for (ActivityManager.AppTask t : tasks) {
            try {
                ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                ComponentName base = info == null || info.baseIntent == null ? null : info.baseIntent.getComponent();
                if (!isHostTask(base, c.getPackageName())) continue;
                t.finishAndRemoveTask();
                n++;
            } catch (Throwable e) { Log.e(TAG, "one task failed", e); }   // the task went away meanwhile
        }
        if (n > 0) {
            status(c, "Solitaire was closed and taken out of Recents (" + why + ")");
            LockLog.add(c, "SOLHOST", "closed " + n + " hosted Solitaire task(s): " + why);
        }
        Log.i(TAG, "remove (" + why + "): " + n);
        return n;
    }

    static void status(Context c, String line) {
        try { Features.setStringAsync(c, STATUS_KEY, TimeFmt.hms(System.currentTimeMillis()) + "  " + line); } catch (Throwable ignored) { }
        Log.i(TAG, line);
    }
}
