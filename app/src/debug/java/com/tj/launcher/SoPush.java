package com.tj.launcher;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import java.util.List;

/**
 * SO1 (Tj, 2026-12-23, research, DEBUG BUILDS ONLY: this class is in src/debug): empty Android's Recents list WITHOUT opening the Recents screen.
 *
 * Android 10 keeps at most config_maxNumVisibleRecentTasks_lowRam (9) cards on a low-memory device: whenever a card is added, every older card beyond the 9th whose task lies behind the home screen is removed the way a
 * swipe removes it (RecentTasks.trimInactiveRecentTasks -> removeTaskByIdLocked, services told, the process left alone). So nine blank cards of our own push every app out. A blank card is only started "behind"
 * (option android.activity.avoidMoveToFront), so Android makes the record and the card and never launches it: no process work, no window, nothing on screen. Then each one is removed again
 * (AppTask.finishAndRemoveTask: a record that was never launched is destroyed at once, nothing stays behind).
 *
 * The canary is one more blank card made BEFORE the home start: it then lies behind the home like the apps. If the push removed it, every card older than it (= every app) is gone too; if it is still there, the push did not
 * work on this Android and the caller must fall back to the Recents screen.
 */
public final class SoPush implements Exp.Push {
    private static final String KEY_AVOID = "android.activity.avoidMoveToFront";
    private static int serial = 0;

    /** The number of cards this Android keeps, or -1 when it does not work by a small fixed number (then the push is not possible). */
    static int max(Context c) {
        try {
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (android.os.Build.VERSION.SDK_INT != 29 || !am.isLowRamDevice()) return -1;
            Resources r = Resources.getSystem();
            int id = r.getIdentifier("config_maxNumVisibleRecentTasks_lowRam", "integer", "android");
            int n = id == 0 ? -1 : r.getInteger(id);
            return n >= 1 && n <= 16 ? n : -1;
        } catch (Throwable t) { return -1; }
    }

    @Override public boolean supported(Context c) { return max(c) > 0; }

    /** The nine pushers are flagged "not in Recents": Android counts them all the same, but no Recents screen ever shows one, even if this process dies before it takes them away. The canary must NOT have the flag (it would be trimmed for the flag, not by the push). */
    private static void card(Context c, String tag) {
        Bundle o = new Bundle();
        o.putBoolean(KEY_AVOID, true);
        c.startActivity(new Intent(c, SoFillerActivity.class).setData(Uri.parse("so:" + tag + "/" + (++serial)))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION | Intent.FLAG_ACTIVITY_NO_USER_ACTION
                        | ("f".equals(tag) ? Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS : 0)), o);
    }

    @Override public void canary(Context c) {
        long t0 = SystemClock.uptimeMillis();
        try { card(c.getApplicationContext(), "canary"); } catch (Throwable t) { android.util.Log.e("RA", "canary failed", t); }
        Exp.log("canary made in " + (SystemClock.uptimeMillis() - t0) + " ms");
    }

    private static boolean isFiller(ActivityManager.AppTask t, String tag) {
        try {
            Intent i = t.getTaskInfo().baseIntent;
            if (i == null || i.getComponent() == null || !i.getComponent().getClassName().equals(SoFillerActivity.class.getName())) return false;
            return tag == null || String.valueOf(i.getData()).startsWith("so:" + tag + "/");
        } catch (Throwable x) { return false; }
    }

    /** Blocking (a few binder calls per card): any thread. */
    @Override public boolean push(Context c) {
        Context app = c.getApplicationContext();
        ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
        long t0 = SystemClock.uptimeMillis();
        int n = max(app), made = 0, canaries = 0, before = 0;
        boolean ok = false;
        try {
            for (ActivityManager.AppTask t : am.getAppTasks()) if (isFiller(t, "canary")) before++;
            for (int i = 0; i < n; i++) { card(app, "f"); made++; }
            long t1 = SystemClock.uptimeMillis();
            List<ActivityManager.AppTask> l = am.getAppTasks();
            for (ActivityManager.AppTask t : l) if (isFiller(t, "canary")) canaries++;
            ok = before > 0 && canaries == 0;
            Exp.log("push " + (ok ? "ok" : "FAILED") + " max=" + n + " made=" + made + ", canary before=" + before + " after=" + canaries + ", total " + (SystemClock.uptimeMillis() - t0) + " ms (cards " + (t1 - t0) + ")");
        } catch (Throwable t) { android.util.Log.e("RA", "push failed", t); }
        return ok;
    }

    /** Takes every blank card away again (they were never launched: Android drops the record at once). Any thread; also right after a start of the process, for cards a killed process left. */
    @Override public void tidy(Context c) {
        long t0 = SystemClock.uptimeMillis();
        int removed = 0;
        try {
            for (ActivityManager.AppTask t : ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getAppTasks()) if (isFiller(t, null)) { t.finishAndRemoveTask(); removed++; }
        } catch (Throwable t) { android.util.Log.e("RA", "tidy failed", t); }
        Exp.log("fillers removed=" + removed + " in " + (SystemClock.uptimeMillis() - t0) + " ms");
    }
}
