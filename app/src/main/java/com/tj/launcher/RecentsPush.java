package com.tj.launcher;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

/**
 * SO1 (Tj, 2026-12-23): empties Android's Recents list WITHOUT opening the Recents screen, so nothing on screen waits for it.
 *
 * Android 10 keeps at most config_maxNumVisibleRecentTasks_lowRam (9) cards on a low-memory device: whenever a card is added, every older card beyond the 9th whose task lies behind the home screen is removed the way a swipe
 * removes it (RecentTasks.trimInactiveRecentTasks -> removeTaskByIdLocked: services that end with their task are told; the process is left alone). So nine blank cards of our own push every app out. A blank card is only started
 * "behind" (option android.activity.avoidMoveToFront): Android makes the record and the card at the very BOTTOM of the stack order (ActivityStarter.getLaunchStack: onTop = !avoidMoveToFront) and never launches it: no process
 * work, no window, nothing on screen, nothing that could come in front of Solitaire. Then each one is removed again (AppTask.finishAndRemoveTask: a record that was never launched is destroyed at once, nothing stays behind).
 *
 * The proof that it worked is the canary: one more blank card made just before the nine, newer than every app's card and behind the home like them. If the push removed it, everything older that lies behind the home is gone too. If
 * it is still there the caller runs the clean-up on screen, as before. The caller has started the custom home BEFORE the push, so the apps do lie behind it.
 *
 * The nine must NOT be flagged "exclude from recents" (Android then trims each one when the next arrives and nothing is pushed out). Numbers, spikes and what was ruled out: research/SO1_SOLITAIRE_RETURN_2026-12-23.md.
 */
final class RecentsPush {
    private static final String TAG = "TjPush";
    private static final String KEY_AVOID = "android.activity.avoidMoveToFront";   // ActivityOptions.setAvoidMoveToFront (hidden), read from the options bundle by Android itself
    private static final String PREFS = "tj_quick_return", FAILS = "push_fails";
    private static int serial = 0;
    private static volatile int max = -2;   // -2 = not looked up yet; it cannot change while the process lives

    private RecentsPush() {}

    private static SharedPreferences p(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }

    /** Can it work on this device, and has it not failed twice in a row on this Android build? Cheap: one lookup per process, then two preference reads. */
    static boolean usable(Context c) {
        try {
            if (max == -2) max = lookUpMax(c);
            boolean lowRam = max > 0;   // lookUpMax says -1 on any other device
            return QuickReturnRules.supported(android.os.Build.VERSION.SDK_INT, lowRam, max, Features.get(c, RouterActivity.HOME_TYPE_KEY, true))
                    && !QuickReturnRules.gaveUp(p(c).getString(FAILS, null), android.os.Build.FINGERPRINT);
        } catch (Throwable t) { Log.e(TAG, "check failed", t); return false; }
    }

    private static int lookUpMax(Context c) {
        if (android.os.Build.VERSION.SDK_INT != 29 || !((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).isLowRamDevice()) return -1;
        Resources r = Resources.getSystem();
        int id = r.getIdentifier("config_maxNumVisibleRecentTasks_lowRam", "integer", "android");
        return id == 0 ? -1 : r.getInteger(id);
    }

    private static void card(Context c, String kind) {
        Bundle o = new Bundle();
        o.putBoolean(KEY_AVOID, true);
        c.startActivity(new Intent(c, BlankCardActivity.class).setData(Uri.parse("tj:" + kind + "/" + (++serial)))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION | Intent.FLAG_ACTIVITY_NO_USER_ACTION), o);
    }

    /** {@code kind} null = any blank card. */
    private static boolean isBlank(ActivityManager.AppTask t, String kind) {
        try {
            Intent i = t.getTaskInfo().baseIntent;
            if (i == null || i.getComponent() == null || !BlankCardActivity.class.getName().equals(i.getComponent().getClassName())) return false;
            return kind == null || String.valueOf(i.getData()).startsWith("tj:" + kind + "/");
        } catch (Throwable x) { return false; }
    }

    /** Blocking (a few binder calls per card, about 50 to 150 ms): never on the main thread. True = everything that lay behind the home is out of Recents. The blank cards stay until {@link #tidy}. */
    static synchronized boolean push(Context c) {
        Context app = c.getApplicationContext();
        ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
        long t0 = SystemClock.uptimeMillis();
        int canaries = 0, cards = 0;
        boolean ok = false;
        try {
            if (!usable(app)) return false;
            card(app, "canary");
            for (int i = 0; i < max; i++) card(app, "card");
            for (ActivityManager.AppTask t : am.getAppTasks()) { if (isBlank(t, "canary")) canaries++; else if (isBlank(t, "card")) cards++; }
            ok = QuickReturnRules.worked(canaries, cards, max) && !Exp.has("failpush");   // "failpush": the CI scenario plays an Android on which it does not work (debug builds only)
        } catch (Throwable t) { Log.e(TAG, "push failed", t); }
        String stored = p(app).getString(FAILS, null);
        if (!ok || QuickReturnRules.fails(stored, android.os.Build.FINGERPRINT) > 0) p(app).edit().putString(FAILS, QuickReturnRules.afterResult(stored, android.os.Build.FINGERPRINT, ok)).apply();
        Log.i(TAG, "push " + (ok ? "ok" : "FAILED") + " max=" + max + " there=" + cards + " canary=" + canaries + ", total " + (SystemClock.uptimeMillis() - t0) + " ms");
        if (!ok) tidy(app);
        return ok;
    }

    /** Takes every blank card away again. Any thread but the main one; also when the helper connects, for cards that a killed process left. */
    static synchronized void tidy(Context c) {
        try {
            int n = 0;
            for (ActivityManager.AppTask t : ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getAppTasks()) if (isBlank(t, null)) { t.finishAndRemoveTask(); n++; }
            if (n > 0) Log.i(TAG, "blank cards taken away: " + n);
        } catch (Throwable t) { Log.e(TAG, "tidy failed", t); }
    }
}
