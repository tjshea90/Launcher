package com.tj.launcher;

/**
 * DL1 (Tj, 2026-12-03 late: "can you make the launcher not advertise that accessibility service is on? Or just keep it turned off in the unlocked mode and turn it back on ... as soon as I press the
 * side key ... the accessibility service only needs to be on for the lock screen and custom launcher, but confirm this"). Design, evidence and what changes: research/A11Y_COST_2026-12-03.md section DL1.
 *
 * <b>QUIET WHILE UNLOCKED.</b> Other apps (Compose: the whole screen-tree walk; WebView: its accessibility mode) react to "an accessibility service is on", which they read as
 * {@code getEnabledAccessibilityServiceList(-1)} (the system lists a bound service only while its feedback type is not 0) and, for Views, from the event types the services ask for. A service can change
 * both at run time ({@code setServiceInfo}: Android 10 copies eventTypes and feedbackType, and lists by the LIVE value). So while Quickstep is unlocked and settled this service sets both to 0 (it stays BOUND:
 * its receivers, guests, animation hold and process priority are untouched, nothing is unbound and nothing in the enabled-services list changes) and sets them back to the full values the moment it needs events.
 * While quiet it receives no events at all, so what events fed in that profile is replaced elsewhere (see the service: dirty marks at entry, the remembered app folded from the usage events at the screen off).
 *
 * Pure rules, JVM-tested ({@code QuietRulesTest}); {@link TjAccessibilityService} applies them. EVERY doubt means FULL (fail-open): an unknown fact, an exception, a read-back that does not match.
 */
public final class QuietRules {
    /** Launcher control switch ("Quiet while unlocked"). */
    public static final String KEY = "quiet_unlocked";

    /** Default ON in the release, OFF in a debug build (house rule: ScrimMeasure.defaultOn, recents_sweep, clean_start): the older emulator sections keep their expectations; the new section switches it on. */
    public static boolean defaultOn(boolean debuggable) { return !debuggable; }

    /**
     * The values of {@code res/xml/tj_accessibility.xml}, written out because a service that comes back after a restart must put EXACTLY these on (the system keeps the connection's info object inside one
     * system-server run, so a new instance may find the quiet values); {@code QuietRulesTest} pins both to the file. AccessibilityEvent.TYPE_VIEW_CLICKED 1, TYPE_WINDOW_STATE_CHANGED 32,
     * TYPE_NOTIFICATION_STATE_CHANGED 64, TYPE_WINDOW_CONTENT_CHANGED 2048, TYPE_WINDOWS_CHANGED 4194304; AccessibilityServiceInfo.FEEDBACK_GENERIC 16.
     */
    public static final int FULL_EVENT_TYPES = 1 | 32 | 64 | 2048 | 4194304;
    public static final int FULL_FEEDBACK = 16;

    /** Full for this long after anything that starts a stretch the service must see: the connect, the screen on or off, the unlock, a mode change. The unlock choice's own follow-up looks end within 1.5 s ({@code ProfileSession.VERIFY_DELAYS_MS}). */
    public static final long SETTLE_MS = 6_000L;
    /** Full for this long after the Home key or the Recents key (the stray stock home screen, the hidden-app sweep and the Recents filter need events exactly there). */
    public static final long KEY_LINGER_MS = 8_000L;

    private QuietRules() {}

    /** What the service knows right now; every field is read fresh by the caller. */
    public static final class Facts {
        public boolean switchOn, quickstepMode, keyguardLocked, screenOn, lockCycleOpen, handshakeArmed, failOpen, automationOff, usageMissing;
        /** how long the service must still stay full because of a recent event (0 = nothing holds it) */
        public long holdLeftMs;
    }

    /** The FIRST condition that keeps the service full, in words (lock log, tablet report, Launcher control), or "" when quiet is wanted: one function for the decision and the words, so they cannot disagree. */
    public static String why(Facts f) {
        if (!f.switchOn) return "switch off";
        if (f.automationOff) return "automation paused";
        if (f.failOpen) return "fail-open window";
        if (!f.screenOn) return "screen off";
        if (f.keyguardLocked) return "lock screen";
        if (!f.quickstepMode) return "custom launcher";
        if (f.lockCycleOpen) return "lock cycle still open";
        if (f.handshakeArmed) return "unlock handshake armed";
        if (f.usageMissing) return "usage access missing (the remembered app cannot be followed while quiet)";
        if (f.holdLeftMs > 0) return "settling (" + f.holdLeftMs + " ms left)";
        return "";
    }

    public static boolean wanted(Facts f) { return why(f).isEmpty(); }

    /** After a "full" answer: how often, and how soon, the service looks again when the reason passes by itself (a settle hold, a lock cycle, a handshake): a handful of one-shot looks, never a poll. */
    public static final int RETRY_MAX = 5;
    public static final long RETRY_MS = 2_000L;

    /**
     * Is the FIRST reason that keeps the service full one that goes away by itself (the settle hold, the lock cycle, the unlock handshake)? Then a few more looks are worth it. A steady reason (switch off, custom
     * launcher, lock screen, screen off, pause, fail-open, usage access missing) waits for its own trigger: the wake, the unlock, the mode change, the switch. Same order as {@link #why}.
     */
    public static boolean passesBySelf(Facts f) {
        if (!f.switchOn || f.automationOff || f.failOpen || !f.screenOn || f.keyguardLocked || !f.quickstepMode) return false;
        if (f.lockCycleOpen || f.handshakeArmed) return true;
        if (f.usageMissing) return false;
        return f.holdLeftMs > 0;
    }

    /** True when the CLOSE_SYSTEM_DIALOGS reason is a press of the Home key or the Recents key (or the assistant): events are needed for a while. "globalactions" (the power menu) is the lock-adjacent case: full anyway. */
    public static boolean keyWakes(String reason) { return "homekey".equals(reason) || "recentapps".equals(reason) || "assist".equals(reason) || "globalactions".equals(reason); }

    /** Pure: the uptime until which the service must stay full, after an event that asks for {@code forMs} more (never shortens an existing hold). */
    public static long holdUntil(long currentHoldUntil, long nowUptime, long forMs) { return Math.max(currentHoldUntil, nowUptime + Math.max(forMs, 0)); }

    /** Pure: how long the hold still has to run (0 when over or when the clock went backwards by more than the hold could ever be). */
    public static long holdLeft(long holdUntil, long nowUptime) {
        long left = holdUntil - nowUptime;
        return left <= 0 || left > 10 * 60_000L ? 0 : left;
    }

    /** After a "settling" answer: when to look again (the hold's end plus a little, never sooner than 250 ms: no busy loop). */
    public static long lookAgainInMs(long holdLeftMs) { return Math.max(holdLeftMs + 50, 250); }

    /** The read-back after a switch: does what the system holds equal what was asked? */
    public static boolean readBackOk(boolean wantedQuiet, int eventTypes, int feedbackType) {
        return wantedQuiet ? (eventTypes == 0 && feedbackType == 0) : (eventTypes == FULL_EVENT_TYPES && feedbackType == FULL_FEEDBACK);
    }

    /** Per-state counters and wake reasons live in the service; this is the text of the tablet report line. */
    public static String reportLine(boolean switchOn, boolean quietNow, String why, long quietMs, long fullMs, int entries, int wakes, int reasserts, int captures, int captureFails) {
        long total = Math.max(quietMs + fullMs, 1);
        return "Quiet while unlocked: " + (switchOn ? "on" : "off") + ", now " + (quietNow ? "QUIET" : "full (" + (why == null || why.isEmpty() ? "?" : why) + ")")
                + "; quiet " + (quietMs / 1000) + " s of " + (total / 1000) + " s (" + (quietMs * 100 / total) + " %), " + entries + " entries, " + wakes + " wakes, "
                + reasserts + " read-back repairs, remembered-app lookups " + captures + " (" + captureFails + " failed)";
    }
}
