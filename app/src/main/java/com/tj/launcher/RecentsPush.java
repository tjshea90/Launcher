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
    private static final String PREFS = "tj_quick_return", FAILS = "push_fails2";   // AH9 F2: a new name, so a count that held-back cards had run up is forgotten
    private static int serial = 0;
    private static final String TICK = "tick";
    private static long startedAt, lastCardAt;   // uptime
    private static volatile java.util.concurrent.CountDownLatch ticked;
    private static boolean judging;   // SO3: cards are made and not counted yet (guarded by this class, like all that makes, counts or takes away)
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

    private static void card(Context c, String kind, boolean launch) {
        Bundle o = new Bundle();
        o.putBoolean(KEY_AVOID, !launch);
        c.startActivity(new Intent(c, BlankCardActivity.class).setData(Uri.parse("tj:" + kind + "/" + (++serial)))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION | Intent.FLAG_ACTIVITY_NO_USER_ACTION
                        | (launch ? Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS : 0)), o);
    }

    /** {@code kind} null = any blank card. */
    private static boolean isBlank(ActivityManager.AppTask t, String kind) {
        try {
            Intent i = t.getTaskInfo().baseIntent;
            if (i == null || i.getComponent() == null || !BlankCardActivity.class.getName().equals(i.getComponent().getClassName())) return false;
            return kind == null || String.valueOf(i.getData()).startsWith("tj:" + kind + "/");
        } catch (Throwable x) { return false; }
    }

    /**
     * The first half: makes the cards. Blocking (one binder call per card, 50 to 100 ms in all): never on the main thread. False = it cannot be tried here. THE NEXT THING THAT IS STARTED MUST BE THE GAME ({@link #tick} when the game
     * already stands in front): Android asks the power manager for its "an app is being launched" boost at every start, a blank card's too, and takes it back only when a freshly resumed screen reports idle
     * (ActivityStarter.startActivityUnchecked, RootActivityContainer.allResumedActivitiesIdle; third review F6). With the cards last, some makers' boost would stay on for as long as the game is played.
     */
    static synchronized boolean cards(Context c) {
        Context app = c.getApplicationContext();
        startedAt = SystemClock.uptimeMillis();
        if (!usable(app)) return false;
        judging = true;
        try {
            card(app, "canary", false);
            for (int i = 0; i < max; i++) card(app, "card", false);
            lastCardAt = SystemClock.uptimeMillis();
            return true;
        } catch (Throwable t) { Log.e(TAG, "cards failed", t); result(app, false); tidy(app); return false; }
    }

    /** The second half (three binder calls and one per card of ours): did it work? True = everything that lay behind the home is out of Recents. The blank cards stay until {@link #tidy}; after a failure they are taken away here. */
    static synchronized boolean worked(Context c) {
        Context app = c.getApplicationContext();
        int canaries = 0, cards = 0;
        boolean ok = false, looked = false;
        judging = false;
        try {
            for (ActivityManager.AppTask t : ((ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE)).getAppTasks()) { if (isBlank(t, "canary")) canaries++; else if (isBlank(t, "card")) cards++; }
            looked = true;
            ok = QuickReturnRules.worked(canaries, cards, max) && !Exp.has("failpush");   // "failpush": the CI scenario plays an Android on which it does not work (debug builds only)
        } catch (Throwable t) { Log.e(TAG, "push failed", t); }
        boolean counts = ok || !looked || Exp.has("failpush") || QuickReturnRules.conclusive(canaries, cards, max);
        if (counts) result(app, ok);   // the return still falls back on screen when it did not work, counted or not
        Log.i(TAG, "push " + (ok ? "ok" : "FAILED") + " max=" + max + " there=" + cards + " canary=" + canaries + ", total " + (SystemClock.uptimeMillis() - startedAt) + " ms (cards made in " + (lastCardAt - startedAt) + " ms, the last at " + lastCardAt + ")" + (counts ? "" : ", not counted: Android held the cards back"));
        if (!ok) tidy(app);
        return ok;
    }

    private static void result(Context app, boolean ok) {
        String stored = p(app).getString(FAILS, null);
        if (!ok || QuickReturnRules.fails(stored, android.os.Build.FINGERPRINT) > 0) p(app).edit().putString(FAILS, QuickReturnRules.afterResult(stored, android.os.Build.FINGERPRINT, ok)).apply();
    }

    /** Given up on this Android (two failures in a row)? For the switch's text. */
    static boolean gaveUp(Context c) { try { return QuickReturnRules.gaveUp(p(c).getString(FAILS, null), android.os.Build.FINGERPRINT); } catch (Throwable t) { return false; } }

    /**
     * The game already stands in front and is not started again: one blank card is launched for real. It has no window and finishes in onCreate, so nothing is seen; the game is paused and resumed once (as every plain PIN return up to
     * v0.9.45 did, behind the cover too), reports idle, and Android takes the launch boost back ({@link #cards} says why). Waits until that card has gone, 700 ms at most.
     */
    static void tick(Context c) {
        try {
            java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
            ticked = l;
            card(c.getApplicationContext(), TICK, true);
            boolean came = l.await(700, java.util.concurrent.TimeUnit.MILLISECONDS);
            Log.i(TAG, "tick " + (came ? "done" : "NOT seen") + " +" + (SystemClock.uptimeMillis() - lastCardAt) + " ms after the last card");
        } catch (Throwable t) { Log.e(TAG, "tick failed", t); }
    }
    /** {@link BlankCardActivity} was launched. True = that was asked for. */
    static boolean launched(Uri data) {
        java.util.concurrent.CountDownLatch l = ticked;
        boolean asked = l != null && String.valueOf(data).startsWith("tj:" + TICK + "/");
        if (asked) { ticked = null; l.countDown(); }
        return asked;
    }

    /** Takes every blank card away again; says how many. Any thread but the main one; also when the helper connects, for cards that a killed process left. */
    static synchronized int tidy(Context c) {
        judging = false;
        int n = 0;
        try {
            for (ActivityManager.AppTask t : ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getAppTasks()) {
                if (!isBlank(t, null)) continue;
                try { t.finishAndRemoveTask(); n++; } catch (Throwable x) { Log.w(TAG, "this blank card had gone already", x); }   // SO3: Android throws for a card that it took away itself a moment ago; the others still go
            }
            if (n > 0) Log.i(TAG, "blank cards taken away: " + n);
        } catch (Throwable t) { Log.e(TAG, "tidy failed", t); }
        return n;
    }

    /**
     * SO3 (Tj, 2026-12-29: blank "Settings" cards in the recent apps "on the unlocked side"): a Quickstep session began a second ago. Whatever an earlier return left there goes now: one
     * look at our own tasks, on the thread that the session's start has anyway ({@link TaskOrigin#sessionStart}), after the unlock; nothing waits for it and no return is touched. A return can leave cards when Android holds their start back (it does for up to
     * 5 s after a press of Home, and makes them after the return has tidied) or when this process dies in the middle. A push that is under way is left alone: {@link #worked} still has to count its cards, and that return tidies itself.
     */
    static synchronized void leftOver(Context c) {
        if (judging || Mode.isCustom(c) || Exp.has("v47")) return;   // custom again: a newer return may be at work, and its cards must stay until they are counted; "v47": the emulator compares with v0.9.47 in one build
        long t0 = System.nanoTime();
        int n = tidy(c);
        Exp.log("blank cards left by an earlier return: " + n + ", looked for in " + (System.nanoTime() - t0) / 1000 + " us");
        if (n > 0) LockLog.add(c, "RESET", n + " blank card(s) of an earlier return were still in Recents when Quickstep began: taken away ("
                + (lastCardAt == 0 ? "the launcher was restarted since it made them" : "the last ones were made " + (SystemClock.uptimeMillis() - lastCardAt) / 1000 + " s awake ago") + ")");   // says which of the two ways it was
    }
}
