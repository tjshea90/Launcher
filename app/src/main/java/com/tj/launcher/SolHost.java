package com.tj.launcher;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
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

    /**
     * HS11 (Tj, 2026-12-16: the card read "Settings Solitaire"; "Make it just called solitaire", then "Helper app"): the Solitaire helper, a tiny second app whose label IS "Solitaire".
     * Recents titles a card "<app label> <task label>", and this app's label must stay "Settings" (BT1f), so when the helper is installed (signed with our key) the hosted task lives
     * in the helper and its card reads "Solitaire". Without the helper everything below works exactly as v0.9.40 (the task is ours, the card reads "Settings Solitaire").
     * The names match the helper's com.tj.solitairehost.Proto (SolHostTest checks).
     */
    static final String HELPER_PKG = "com.tj.solitairehost";
    static final String HELPER_HOST = "com.tj.solitairehost.HostActivity";
    static final String HELPER_CLOSE = "com.tj.solitairehost.CLOSE";
    static final String HELPER_AT = "at";
    static final String PERM = "com.tj.launcher.permission.SOLHOST";

    /** Pure: is this package the Solitaire helper? (its windows count as ours: never the app in front, never closed or killed by a clean-up) */
    public static boolean isHelper(CharSequence pkg) { return pkg != null && HELPER_PKG.contentEquals(pkg); }

    /** Pure: may the start go to the helper? Installed, enabled, its host screen there, and signed with OUR key (else it could be anyone's app called that). */
    static boolean helperUsable(boolean installed, boolean enabled, boolean hostThere, boolean sameKey) {
        return installed && enabled && hostThere && sameKey;
    }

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
        ComponentName helper = helperHost(c);
        if (helper != null) {
            Intent h = new Intent().setComponent(helper)
                    .putExtra(EXTRA_PKG, ai.packageName).putExtra(EXTRA_CLS, ai.name).putExtra(EXTRA_NO_ANIM, noAnimation)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | (noAnimation ? Intent.FLAG_ACTIVITY_NO_ANIMATION : 0));
            status(c, "Solitaire is opened inside the Solitaire helper's task (its Recents card reads Solitaire)");
            return h;
        }
        Intent it = new Intent(c, SolHostActivity.class)
                .putExtra(EXTRA_PKG, ai.packageName).putExtra(EXTRA_CLS, ai.name).putExtra(EXTRA_NO_ANIM, noAnimation)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | (noAnimation ? Intent.FLAG_ACTIVITY_NO_ANIMATION : 0));
        return it;
    }

    /**
     * HS11 review 3: starts a host intent from {@link #hostIntent}. The helper may be updated, turned off or uninstalled between the check and the start (the in-app host could not):
     * then the in-app host is used, as v0.9.40. False = neither could be started; the caller then starts Solitaire the normal way. Never throws.
     */
    static boolean startHosted(Context c, Intent hosted) {
        if (hosted == null) return false;
        try { c.startActivity(hosted); return true; }
        catch (Throwable t) {
            Log.e(TAG, "host start failed", t);
            ComponentName cn = hosted.getComponent();
            if (cn == null || !HELPER_PKG.equals(cn.getPackageName())) return false;
            try {
                c.startActivity(new Intent(hosted).setClass(c, SolHostActivity.class));
                status(c, "the Solitaire helper could not be started (" + t.getClass().getSimpleName() + "), so the launcher's own host was used");
                return true;
            } catch (Throwable t2) { Log.e(TAG, "own host start failed", t2); return false; }
        }
    }

    /** HS11: the helper's host screen when the helper can be used, else null (the launcher's own host is used, as v0.9.40). Two package-manager lookups; never throws. */
    static ComponentName helperHost(Context c) {
        try {
            PackageManager pm = c.getPackageManager();
            ApplicationInfo app;
            try { app = pm.getApplicationInfo(HELPER_PKG, 0); } catch (PackageManager.NameNotFoundException e) { return null; }
            ComponentName cn = new ComponentName(HELPER_PKG, HELPER_HOST);
            boolean host;
            try { host = pm.getActivityInfo(cn, 0).enabled; } catch (PackageManager.NameNotFoundException e) { host = false; }
            boolean key = pm.checkSignatures(c.getPackageName(), HELPER_PKG) == PackageManager.SIGNATURE_MATCH;
            return helperUsable(true, app.enabled, host, key) ? cn : null;
        } catch (Throwable t) { Log.e(TAG, "helper check failed", t); return null; }
    }

    /** HS11: Launcher control's words about the helper. */
    static String helperLine(Context c) {
        try {
            try { c.getPackageManager().getApplicationInfo(HELPER_PKG, 0); } catch (PackageManager.NameNotFoundException e) { return "the Solitaire helper is not installed, so the card reads \"Settings Solitaire\""; }
            return helperHost(c) != null ? "the Solitaire helper is installed, so the card reads \"Solitaire\"" : "the Solitaire helper is installed but cannot be used (another signing key, or turned off)";
        } catch (Throwable t) { return "could not check the Solitaire helper"; }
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
            return hostable(ai) ? "your Solitaire can be held in a task this launcher closes; " + helperLine(c) : "your Solitaire always opens in its own task, so at the handshake its app is closed instead (its card goes when Recents opens)";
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
            askHelperToClose(c, why);
            if (n == 0) closeUnhostable(c, why);
            return n;
        } catch (Throwable t) { Log.e(TAG, "remove failed", t); return 0; }
    }

    /** The switch was flipped (Launcher control): any hosted task is closed whatever the mode, so turning it OFF leaves no Solitaire behind in a task of ours (the next start is the normal one). */
    public static void switched(Context c, boolean nowOn) {
        try { removeAll(c, nowOn ? "switch turned ON" : "switch turned OFF"); askHelperToClose(c, nowOn ? "switch turned ON" : "switch turned OFF"); status(c, nowOn ? "ON: Solitaire will open inside a task this launcher can close" : "OFF: Solitaire opens the normal way"); } catch (Throwable t) { Log.e(TAG, "switch tidy failed", t); }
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

    /**
     * HS11: the helper's tasks can only be removed by the helper itself (Android lets an app remove its own tasks only), so it is asked to. An ordered broadcast to the helper's package,
     * sent only when it carries our key; its receiver only takes it from an app holding our signature permission. The answer is how many it closed plus its last status line.
     * Nothing is sent when the helper is not installed. The ask carries its time: the helper ignores a stale ask and leaves a Solitaire started after it (review 4). Never throws.
     * (closeUnhostable needs no answer: it does something only for a Solitaire that cannot be hosted at all, and such a Solitaire never goes to the helper either.)
     */
    private static void askHelperToClose(Context c, final String why) {
        try {
            try { c.getPackageManager().getApplicationInfo(HELPER_PKG, 0); } catch (PackageManager.NameNotFoundException e) { return; }
            if (c.getPackageManager().checkSignatures(c.getPackageName(), HELPER_PKG) != PackageManager.SIGNATURE_MATCH) return;   // only OUR helper (the ask carries no data worth hiding, but nothing goes to a stranger)
            final Context app = c.getApplicationContext();
            Intent ask = new Intent(HELPER_CLOSE).setPackage(HELPER_PKG).putExtra("why", why).putExtra(HELPER_AT, System.currentTimeMillis())
                    .addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES | Intent.FLAG_RECEIVER_FOREGROUND);
            app.sendOrderedBroadcast(ask, null, new BroadcastReceiver() {   // review 1: no receiver permission (the helper requests none); its receiver is guarded by OUR permission instead
                @Override public void onReceive(Context cx, Intent i) {
                    int n = getResultCode();
                    String line = cleanLine(getResultData());
                    if (line != null && n <= 0) status(app, "the Solitaire helper says: " + line);
                    if (n > 0) {
                        status(app, "Solitaire was closed and taken out of Recents by the Solitaire helper (" + why + ")");
                        LockLog.add(app, "SOLHOST", "the Solitaire helper closed " + n + " hosted task(s): " + why);
                    } else if (n < 0) LockLog.add(app, "SOLHOST", "the Solitaire helper did not answer (" + why + ")");
                    Log.i(TAG, "helper remove (" + why + "): " + n);
                }
            }, main(), -1, null, null);
        } catch (Throwable t) { Log.e(TAG, "helper close failed", t); }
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

    /** Pure: a status line from the helper as shown (one line, at most 160 characters), or null. */
    static String cleanLine(String line) {
        if (line == null) return null;
        String s = line.replace('\n', ' ').replace('\r', ' ').trim();
        if (s.isEmpty()) return null;
        return s.length() > 160 ? s.substring(0, 160) : s;
    }

    static void status(Context c, String line) {
        try { Features.setStringAsync(c, STATUS_KEY, TimeFmt.hms(System.currentTimeMillis()) + "  " + line); } catch (Throwable ignored) { }
        Log.i(TAG, line);
    }
}
