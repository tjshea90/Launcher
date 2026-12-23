package com.tj.launcher;

/**
 * AZ1 (Tj, 2026-11-06 20:40: "the wallpaper patch on the lock screen is almost perfect, but there is a slight flicker when I press the side key to open the power menu. I think this is when it is darkening to
 * match the darker lock screen when the power menu displays ... can the darkening to match the background be faster or fade so it doesn't appear like a flicker?").
 *
 * What the stock menu does (Android 10 source, research/AOSP10_BATTERYSAVER_AND_POWERMENU_2026-11-06.md): {@code GlobalActionsDialog.ActionsDialog.show()} fades its OWN background scrim in over
 * {@link #OPEN_MS} ms with {@code Interpolators.FAST_OUT_SLOW_IN} = {@code PathInterpolator(0.4, 0, 0.2, 1)}; the scrim alpha is {@code 0.2 * curve(t)}. It is not a window dim, so nothing can switch it off
 * from outside, and the animator-duration setting would only make it instant. Our patch is an accessibility overlay ABOVE that dialog and must reproduce the dim itself. Switching it in ONE step (v0.8.0) made the
 * patch darker than its still-bright surround for ~200 ms, and lighter than it for as long as the node scan delayed the redraw: that is the flicker.
 * The cure is to follow the SAME curve from the SAME start. The start is the accessibility event of the new dialog window (its {@code getEventTime()} is {@code SystemClock.uptimeMillis()} of the sender, the
 * same clock as ours), so whatever lag there is between the dialog and our reaction is skipped in the curve instead of showing as a step: at the first frame the patch already has the brightness of the
 * surround. Pure functions, JVM-tested; {@link TjAccessibilityService} draws.
 */
public final class PatchFade {
    /** The stock dialog's fade-in (ViewPropertyAnimator.setDuration(300)). */
    public static final long OPEN_MS = 300;
    /**
     * Added to the elapsed time of every frame (the patch darkens that much EARLIER). Theory: the dialog's window-state event is created in the first traversal of its window, the same frame in which the scrim animation
     * starts, and both the patch and the scrim are composed through the same pipeline, so about 0 (a vsync at most). Measured on the Android 10 emulator, section "pt" (run 249, animations on, the event handled
     * 2-15 ms after its creation; worst patch-vs-surround mismatch while the menu opens): lead -25 ms: 3.3 % (patch a little late), 0: 2.8 % (late), 25: 4.2 % (early, then late), 50: 5.6 % (early), 80: 7.7 % (early);
     * the old one-step dim: 26 %. 10 sits between the two best; Launcher control has a +-100 ms nudge for a tablet that differs.
     */
    public static final long LEAD_MS = 10;
    /** A window event older than this is not the one that opened the menu: its scrim is complete, so there is nothing to follow (the patch goes straight to its final brightness, as before). */
    public static final long FRESH_MS = 600;
    /** The node scan of a freshly opened menu waits this long (it blocks the thread that must redraw the patch every frame): the fade plus a margin. */
    public static final long SETTLE_MS = OPEN_MS + 30;

    private PatchFade() {}

    /** {@code Interpolators.FAST_OUT_SLOW_IN}: y of the cubic Bezier (0,0) (0.4,0) (0.2,1) (1,1) at x, for x in 0..1 (the x(s) of that curve is monotonic, so a bisection finds s). */
    public static float fastOutSlowIn(float x) {
        if (x <= 0f) return 0f;
        if (x >= 1f) return 1f;
        double lo = 0, hi = 1, s = 0.5;
        for (int i = 0; i < 30; i++) {
            s = (lo + hi) / 2;
            double u = 1 - s;
            double bx = 3 * u * u * s * 0.4 + 3 * u * s * s * 0.2 + s * s * s;
            if (bx < x) lo = s; else hi = s;
        }
        return (float) (3 * (1 - s) * s * s + s * s * s);
    }

    /** How much of the stock scrim is there {@code elapsedMs} after the dialog began to fade in: 0 = none, 1 = complete. */
    public static float openProgress(long elapsedMs) {
        if (elapsedMs <= 0) return 0f;
        if (elapsedMs >= OPEN_MS) return 1f;
        return fastOutSlowIn(elapsedMs / (float) OPEN_MS);
    }

    /**
     * How long ago the dialog began to fade in, judged from the newest window event: {@code now - eventMs} when that event is fresh, else {@link #OPEN_MS} (= complete, no fade). {@code eventMs} 0 = no event seen.
     */
    public static long lagMs(long nowMs, long eventMs) {
        if (eventMs <= 0 || nowMs < eventMs) return OPEN_MS;
        long lag = nowMs - eventMs;
        return lag > FRESH_MS ? OPEN_MS : lag;
    }

    /** True while a frame drawn {@code nowMs} still has something to follow: the elapsed time (plus the lead) has not reached the end of the stock fade. */
    public static boolean fading(long nowMs, long startMs) { return fading(nowMs, startMs, LEAD_MS); }
    public static boolean fading(long nowMs, long startMs, long leadMs) { return nowMs + leadMs - startMs < OPEN_MS; }

    /** The progress to draw at {@code nowMs} for a fade that started at {@code startMs} (uptime ms; may lie in the past): the lead is added so the frame is right when it is SEEN. */
    public static float progressAt(long nowMs, long startMs) { return progressAt(nowMs, startMs, LEAD_MS); }
    public static float progressAt(long nowMs, long startMs, long leadMs) { return openProgress(nowMs + leadMs - startMs); }

    /** The brightness between the resting value and the open value: {@code progress} 0 = resting, 1 = open (the stock scrim complete). */
    public static float mix(float kRest, float kOpen, float progress) { return kRest + (kOpen - kRest) * progress; }

    // ---------------------------------------------------------------- BC2: the fade-OUT
    // Tj, 2026-11-07 (v0.8.3): "the fading is perfect when I press the side key, but when the power menu is open, and I press in the middle of the screen to close the power menu, or pull up from the bottom to type the
    // pin, the wallpaper patch flickers for a split second, because the screen fades for a short time during these events."
    // Android 10 GlobalActionsDialog.ActionsDialog.dismiss(): the layout fades out over 300 ms with LogAccelerateInterpolator(100, 0) and the scrim alpha is (1 - interpolated) * 0.2; the window is removed at the
    // end (research/AOSP10_BATTERYSAVER_AND_POWERMENU_2026-11-06.md). The v0.8.3 patch held its dark open look until a node scan noticed the window was gone: on the `pt` film the surround was back to 1.000
    // while the patch stayed at 0.799 for another ~100 ms (close_max 0.16 - 0.20). The cure is the one of the fade-in: follow the same curve from the same start.

    /** The stock dismissal: ViewPropertyAnimator.setDuration(300). */
    public static final long CLOSE_MS = 300;

    /**
     * {@code LogAccelerateInterpolator(100, 0)} (SystemUI): slow start, fast end. {@code computeLog(t) = -100^-t + 1}; {@code getInterpolation(t) = 1 - computeLog(1 - t) / computeLog(1)}.
     * 0 at t = 0; 9 % at half time; 39 % at 0.8; 63 % at 0.9; 1 at t = 1.
     */
    public static float logAccelerate(float t) {
        if (t <= 0f) return 0f;
        if (t >= 1f) return 1f;
        double scale = 1.0 / (1.0 - Math.pow(100.0, -1.0));
        return (float) (1.0 - (1.0 - Math.pow(100.0, -(1.0 - t))) * scale);
    }

    /** How much of the stock scrim is still there {@code elapsedMs} after the dialog began to fade OUT: 1 = complete (nothing has happened yet), 0 = gone. */
    public static float closeProgress(long elapsedMs) {
        if (elapsedMs <= 0) return 1f;
        if (elapsedMs >= CLOSE_MS) return 0f;
        return 1f - logAccelerate(elapsedMs / (float) CLOSE_MS);
    }

    /** The progress to draw at {@code nowMs} for a fade-out that began at {@code startMs} (uptime ms; may lie in the past or a few ms ahead): the lead is added so the frame is right when it is SEEN. */
    public static float closeProgressAt(long nowMs, long startMs, long leadMs) { return closeProgress(nowMs + leadMs - startMs); }

    /**
     * The stock animator starts a little AFTER the sign that told us (SystemUI's main thread runs the click / the broadcast, the animator's first frame comes later) and the dialog's window is removed only at its end:
     * run #296 saw the window removed 341 ms after the click, run #299 397 ms (the emulator's SystemUI answered 40 and 97 ms late). The model therefore starts this long after the sign ...
     */
    public static final long CLOSE_START_DELAY_MS = 40;
    /** ... and never goes below this share of the open look until the dialog's removal (or the timer) ends the fade-out: a late animator must not leave the patch brighter than its scrim (run #299: +10 % over the last 50 ms). */
    public static final float CLOSE_FLOOR = 0.10f;

    /** What the patch draws while it follows the fade-out: {@link #closeProgressAt}, but never below {@link #CLOSE_FLOOR}. */
    public static float closeLook(long nowMs, long startMs, long leadMs) { return Math.max(CLOSE_FLOOR, closeProgressAt(nowMs, startMs, leadMs)); }

    /**
     * FD1 (Tj, 2026-12-23: "it doesn't lighten back up with the rest of the screen"): when the stock fade-out really begins. The click handler starts the animator; Android 10's ValueAnimator takes the time of the FIRST
     * display frame after that as its start (ValueAnimator.doAnimationFrame) and every later frame shows curve(frame - start). Display frames have the same times in every process, so with the time of any frame of our own
     * the start is known to the millisecond: the first frame of the grid after the sign. (The model of v0.8.4 began 40 ms after the click, tuned on the CI emulator: up to 28 ms late on a real display, at the steepest part.)
     * @param signMs  uptime ms of the sign of the dismissal (the click's own time)
     * @param frameMs uptime ms of any display frame (AnimationUtils.currentAnimationTimeMillis() inside a draw)
     */
    public static long firstFrameAfter(long signMs, long frameMs, float intervalMs) {
        double i = intervalMs >= 4f && intervalMs <= 50f ? intervalMs : 1000.0 / 60;
        return Math.round(frameMs + (Math.floor((signMs - frameMs) / i) + 1) * i);
    }

    /** FD1: a Back key (our own, or the navigation bar's) reaches the stock dialog this much after the sign of it (3-5 ms on the emulator, section fd). */
    public static final long KEY_MS = 5;

    // FD1: does THIS device's SystemUI start later than the first display frame? ValueAnimator moves its own start when the first frame of the animation takes longer than two display frames (commitAnimationFrame): on
    // the CI emulator, whose software renderer needs 50-110 ms for that frame, the stock fade-out ends 25-85 ms later than on a device that draws in time. Nothing says so while it runs, but the dialog's window is
    // removed when the fade-out ends, so the past closings tell: the launcher measures, no constant is tuned to one machine.
    /** How many closings are remembered. */
    public static final int LATE_KEEP = 5;
    /** The window goes away up to one display frame after the end of the curve, and the event about that takes a few ms more: this much is no delay. */
    public static final int GONE_LAG_MS = 17;
    /** A smaller delay is noise (0 is used), a larger one than {@link #DELAY_MAX_MS} is not believed. */
    public static final int DELAY_MIN_MS = 12, DELAY_MAX_MS = 80;

    /**
     * The start delay to use from now on, from the last closings: {@code late} = window gone - (first display frame after the sign + {@link #CLOSE_MS}), a ring of {@link #LATE_KEEP}, {@code count} values were ever written.
     * Fewer than three closings change nothing. The second smallest counts, not the middle one: a single busy closing can only be LATE, and a patch that follows a little early is less visible than one that stays dark.
     */
    public static int startDelay(int[] late, int count, int current) {
        int n = Math.min(count, late.length);
        if (n < 3) return current;
        int[] v = java.util.Arrays.copyOf(late, n);
        java.util.Arrays.sort(v);
        int d = v[1] - GONE_LAG_MS;
        return d < DELAY_MIN_MS ? 0 : Math.min(d, DELAY_MAX_MS);
    }

    /** True while a frame drawn at {@code nowMs} still has something to follow (the fade-out is not over). */
    public static boolean closing(long nowMs, long startMs, long leadMs) { return nowMs + leadMs - startMs < CLOSE_MS; }
}
