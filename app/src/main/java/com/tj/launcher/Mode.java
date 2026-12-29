package com.tj.launcher;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Which launcher answers the Home button: our ported Launcher3 (CUSTOM) or the stock Quickstep (QUICKSTEP).
 * Stored in plain app preferences (no secure settings, no lock-screen state). CUSTOM is the default.
 */
public final class Mode {
    public static final String CUSTOM = "custom";
    public static final String QUICKSTEP = "quickstep";
    private static final String PREFS = "tj_mode";
    private static final String KEY = "mode";

    private Mode() {}

    // BY1a A3: the last two Home presses live in memory, not in tj_mode.xml (that write, with its fsync at the router's stop, ran on the main thread at EVERY Home press).
    // Only the router reads them, and a double Home (0.9 s) or the L10 triple press (0.8 s apart) happens inside one process. The old stored keys "lastHome" / "lastHome2" are no longer read.
    private static volatile long lastHome = 0, lastHome2 = 0;

    public static long lastHomePressMs(Context c) { return lastHome; }

    /** Called on every Home press, must stay cheap: memory only (BY1a A3). */
    public static synchronized void recordHomePress(Context c, long now) {
        lastHome2 = lastHome;
        lastHome = now;
    }

    /** The Home press before the last one (the L10 failsafe needs three in a row). */
    public static long homePressBeforeLastMs(Context c) { return lastHome2; }

    /** AI1: when the current / last Quickstep session began and ended (ms; 0 = unknown, e.g. a session that began before this version). */
    public static long qsStartAt(Context c) { return prefs(c).getLong("qsStartAt", 0); }
    public static long qsEndAt(Context c) { return prefs(c).getLong("qsEndAt", 0); }

    /** When the mode last changed (ms): the stray-Quickstep guard waits a moment after a deliberate change (late window events from the screen we just left). */
    public static long changedAt(Context c) { return prefs(c).getLong("changedAt", 0); }

    /** AC1: when the last unlock that CONFIRMED a Quickstep session (a handshake) happened (ms). With {@link #changedAt} it dates the start of the current Quickstep session. */
    public static long confirmedAt(Context c) { return prefs(c).getLong("qsConfirmedAt", 0); }
    public static void confirmQuickstep(Context c, long now) { prefs(c).edit().putLong("qsConfirmedAt", now).commit(); }
    /**
     * A7 (CW1): the same stamp without the disk wait. The in-memory value is updated at once (the router and the service share this process and read it from memory); a process kill in the few ms before the
     * write lands loses ONLY this later stamp, and the earlier one (committed when the handshake was accepted) still dates the session after the lock it came from.
     */
    public static void confirmQuickstepAsync(Context c, long now) { prefs(c).edit().putLong("qsConfirmedAt", now).apply(); }

    /** AC1: the start of the current Quickstep session = the later of the mode change and the last handshake unlock; 0 = unknown (a test helper wrote the mode without a time). */
    public static long sessionRefMs(Context c) { return Math.max(changedAt(c), confirmedAt(c)); }

    /** W5: while a fail-open window is active (the router had to fall back to the stock launcher because ours would not start) the stray-Quickstep guard stands down. */
    public static long failOpenUntil(Context c) { return prefs(c).getLong("failOpenUntil", 0); }
    public static void markFailOpen(Context c, long untilMs) { prefs(c).edit().putLong("failOpenUntil", untilMs).commit(); }

    // AB2: one handle per process (see Features.p)
    private static volatile SharedPreferences cached;
    private static SharedPreferences prefs(Context c) {
        SharedPreferences s = cached;
        if (s == null) { s = c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE); cached = s; }
        return s;
    }

    public static String get(Context c) {
        String m = prefs(c).getString(KEY, CUSTOM);
        return QUICKSTEP.equals(m) ? QUICKSTEP : CUSTOM;
    }

    public static boolean isCustom(Context c) { return CUSTOM.equals(get(c)); }

    /** CG1a: the last mode changes, newest first, each "HH:mm:ss from>to by Class.method:line" (six entries): a Features key, so the tablet report keeps them far longer than the 100-line lock log. */
    public static final String FLIPS_KEY = "mode_flips";
    private static final int FLIPS_KEEP = 6;

    /** CG1a (pure): puts {@code entry} in front of the stored list and keeps the newest {@code keep}. */
    static String pushFlip(String stored, String entry, int keep) {
        StringBuilder b = new StringBuilder(entry);
        if (stored != null && !stored.isEmpty()) {
            String[] old = stored.split(" ; ");
            for (int i = 0; i < old.length && i < keep - 1; i++) b.append(" ; ").append(old[i]);
        }
        return b.toString();
    }

    /** CG1a: who changed the mode (the first stack frame outside this class), one lock-log line and one report key per REAL change. The cost (a stack walk and a log line) is paid at a change, a few a day. */
    private static void noteFlip(Context c, String from, String to) {
        try {
            String who = "?";
            for (StackTraceElement f : new Throwable().getStackTrace()) {
                if (!Mode.class.getName().equals(f.getClassName())) { who = f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1) + "." + f.getMethodName() + ":" + f.getLineNumber(); break; }
            }
            String entry = TimeFmt.hms(System.currentTimeMillis()) + " " + from + ">" + to + " by " + who;
            LockLog.add(c, "MODE", from + " -> " + to + " by " + who);
            Features.setStringAsync(c, FLIPS_KEY, pushFlip(Features.getString(c, FLIPS_KEY, ""), entry, FLIPS_KEEP));
        } catch (Throwable ignored) { }
    }

    /** commit() (not apply): the router reads this a moment later, possibly after our process is killed. */
    public static void set(Context c, String mode) { set(c, mode, 0); }

    /**
     * A7 (CW1): as {@link #set(Context, String)}, and when {@code confirmedAtMs > 0} the handshake stamp {@link #confirmQuickstep} goes into the SAME editor, so one commit (one fsync) carries both
     * where the handshake flips the mode. Both values are durable together before the call returns, exactly as the two separate commits were.
     */
    public static void set(Context c, String mode, long confirmedAtMs) {
        String m = QUICKSTEP.equals(mode) ? QUICKSTEP : CUSTOM;
        String before = get(c);
        boolean quickstepBegins = QUICKSTEP.equals(m) && CUSTOM.equals(before);
        boolean quickstepEnds = CUSTOM.equals(m) && QUICKSTEP.equals(before);
        if (!m.equals(before)) noteFlip(c, before, m);
        long nowMs = System.currentTimeMillis();
        SharedPreferences.Editor ed = prefs(c).edit().putString(KEY, m).putLong("changedAt", nowMs);
        if (quickstepBegins) ed.putLong("qsStartAt", nowMs);   // AI1: the Quickstep session's own start and end (changedAt moves at EVERY change): the clean-up asks Android's usage log what was used in between
        if (quickstepEnds) ed.putLong("qsEndAt", nowMs);
        if (confirmedAtMs > 0) ed.putLong("qsConfirmedAt", confirmedAtMs);   // A7
        if (Exp.has("modeasync")) ed.apply(); else ed.commit();   // HS9: research switch (debug builds only)
        if (quickstepBegins) SolHost.onQuickstepBegins(c);   // HS10: switch OFF (the default) = returns at once; ON = the hosted Solitaire task is closed a moment later
        try { AnimationSpeedup.syncNow(c, "mode " + m); } catch (Throwable ignored) { }   // BF1 (Tj: animations off ONLY inside Quickstep, back on "immediately ... in the custom launcher"): first thing after the mode is stored, before the slower profile switches below
        try { SettingsSpoof.syncSoon(c, "mode " + m); } catch (Throwable ignored) { }   // BN1: the Settings look-alike's drawer entry exists only in the custom mode (level-triggered, a few seconds late on a background thread: never on the unlock path)
        try { HomeProfile.syncNow(c, "mode " + m); } catch (Throwable ignored) { }   // CV1: the one launcher holds the custom OR the unlocked profile: a mode flip brings the model (layout database, app lists) in line, behind the lock screen / the return cover
        if (quickstepBegins) BatterySaverGuard.noteQuickstepBegins(c);   // review of BA2: only a session that begins while the tablet is UNLOCKED counts for the saver memory
        if (quickstepEnds) StockForceStop.afterQuickstepSession(c);   // CT1 (SR2): the same without the helper: one more piece of debt, 45 s later the Settings Force stop if enough piled up
        if (quickstepEnds) StockRefresh.afterQuickstepSession(c);   // CI1 (SR1): a Quickstep session ended: 45 s later a reading decides whether the (leaky) stock launcher process is restarted
        if (quickstepBegins) AppOrigin.invalidateUsedCache();   // BE3: apps used in this session are not in a cache made before it
        if (quickstepBegins) TaskOrigin.sessionStart(c);   // AA3: remember which tasks are the custom account's BEFORE Quickstep opens anything (needs the shell helper). SO3: the same thread takes old blank cards out of Recents a second later, helper or not
        KeyboardSwitch.apply(c, m);
        TileProfile.apply(c, m);
        ImmersiveProfile.apply(c, m);  // AA1: status bar hidden while the custom launcher is active (opt-in, needs the adb grant)
        if (BatterySaverPolicy.modeSetChecks(CUSTOM.equals(m), quickstepEnds, BatterySaverGuard.strict(c))) BatterySaverGuard.check(c, "the custom launcher became active", false, quickstepEnds);   // BA2: a Quickstep session ending = the saver's state right now is Quickstep's: remembered before the switch-off.  AC3: battery saver turned on in Quickstep is switched off the moment custom begins; AN1: only at a REAL change ("strict" keeps the old way); AZ2: Quickstep is never touched (the v0.7.5 switch-ON is gone: it left Android's state machine out of step)
        // (Q3's retail-demo flag was REMOVED by the AB1 safety audit: see DemoModeProfile)       // D6: one quick-settings tile in custom mode, Tj's three in Quickstep (needs the adb grant)   // V2: stock keyboard in custom mode, Gboard in Quickstep (BX1; only if switched on and adb-granted)
    }
}
