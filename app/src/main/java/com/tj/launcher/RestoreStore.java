package com.tj.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import java.util.Map;

/**
 * Every system setting this app ever changes is recorded here FIRST (its previous value), so one call puts Android back exactly as it was.
 * Today nothing writes to system settings (the permission-based features arrive later, each default OFF), so restoreAll() mainly turns the
 * launcher's own switches off. The secure-setting restore is real and unit-tested-by-design: it only writes values we snapshotted, only when
 * the permission was granted, and never writes any lock-screen SETTING (the lock-screen number overlay is the helper's own switch and is turned off here).
 */
public final class RestoreStore {
    private static final String PREFS = "tj_restore";
    private RestoreStore() {}

    private static SharedPreferences p(Context c) { return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE); }

    /** Records the current value of a Settings.Secure key once (never overwrites an existing snapshot). */
    public static synchronized void snapshotSecure(Context c, String key) {   // v0.7.6 (review of AK1): synchronized: two threads start at every process start, a second read after the first write would store the CHANGED value as the original
        SharedPreferences sp = p(c);
        if (sp.contains("secure:" + key)) return;
        String cur = Settings.Secure.getString(c.getContentResolver(), key);
        sp.edit().putString("secure:" + key, cur == null ? "\u0000null" : cur).commit();
    }

    /** Same as {@link #snapshotSecure} for Settings.Global (the value the system had before we first changed it). */
    public static void snapshotGlobal(Context c, String key) {
        SharedPreferences sp = p(c);
        if (sp.contains("global:" + key)) return;
        String cur = Settings.Global.getString(c.getContentResolver(), key);
        sp.edit().putString("global:" + key, cur == null ? "\u0000null" : cur).commit();
    }

    /**
     * Replaces the snapshot with what the system has NOW. Only for a moment when the launcher is NOT holding a changed value (the caller checks): then whatever is there IS the original,
     * also when another tool changed it since the first snapshot (a stale snapshot would overwrite that newer value on the next restore).
     */
    public static void resnapshotGlobal(Context c, String key) {
        String cur = Settings.Global.getString(c.getContentResolver(), key);
        p(c).edit().putString("global:" + key, cur == null ? "\u0000null" : cur).commit();
    }

    public static boolean hasGlobalSnapshot(Context c, String key) { return p(c).contains("global:" + key); }

    /** The snapshotted Settings.Global value, or {@code fallback} if none (or it was unset). */
    public static String globalSnapshot(Context c, String key, String fallback) {
        String v = p(c).getString("global:" + key, null);
        return v == null || "\u0000null".equals(v) ? fallback : v;
    }

    public static boolean hasSnapshot(Context c) { return !p(c).getAll().isEmpty(); }

    /** AK1: puts ONE snapshotted secure setting back and forgets that snapshot (a switch that turns a single feature off). True when something was restored. Never throws. */
    public static synchronized boolean restoreSecure(Context c, String key) {
        try {
            SharedPreferences sp = p(c);
            String v = sp.getString("secure:" + key, null);
            if (v == null) return false;
            Settings.Secure.putString(c.getContentResolver(), key, "\u0000null".equals(v) ? null : v);
            sp.edit().remove("secure:" + key).commit();
            return true;
        } catch (Throwable t) { android.util.Log.e("TjRestore", "could not restore " + key, t); return false; }
    }

    /** Restores every snapshotted secure setting that we can write, forgets the snapshot, and turns every launcher feature switch off. */
    public static void restoreAll(Context c) {
        SharedPreferences sp = p(c);
        for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
            String k = e.getKey();
            if ((!k.startsWith("secure:") && !k.startsWith("global:")) || !(e.getValue() instanceof String)) continue;
            String v = (String) e.getValue();
            try {
                if (k.startsWith("global:")) Settings.Global.putString(c.getContentResolver(), k.substring(7), "\u0000null".equals(v) ? null : v);
                else Settings.Secure.putString(c.getContentResolver(), k.substring(7), "\u0000null".equals(v) ? null : v);
            } catch (Throwable t) {
                android.util.Log.e("TjRestore", "could not restore " + k, t); // no permission: nothing was changed by us either
            }
        }
        try { AnimationSpeedup.restoreIfPending(c); } catch (Throwable ignored) { }
        try { RadioIconHide.restoreIfHeld(c); } catch (Throwable ignored) { }   // BS1: the hidden-symbol list goes back too (our own saved original in Settings.Global, not a snapshot in this store)
        try { NotifQuiet.restoreIfHeld(c); } catch (Throwable ignored) { }   // BH1: the pop-up banner setting goes back too (our own saved original, not a snapshot in this store)
        sp.edit().clear().commit();
        // ONE commit: clear everything, then write the switches that are ON by default in the shipped app as OFF (restore = off). Before, allOff + 16 commits left a window where those read ON, and cost 17 flash syncs.
        Features.resetAllOff(c, LockNumber.KEY, PickerGuard.KEY, PatchRest.KEY, RecentsFilter.KEY, LockQuiet.KEY, LockQuiet.RESTORE_KEY, KeepAlivePolicy.KEY, ImmersiveProfile.KEY, DemoModeProfile.KEY, AnimationPolicy.KEY, VpnOffRules.KEY, RadioIconHold.KEY, NotifQuietPolicy.KEY, Unified.KEY, SettingsSpoof.KEY, RouterActivity.HOME_TYPE_KEY);
        // AC1 (v0.7.3): the Two-profiles switches (pre-arm, radios, pre-clean) are NOT written false here any more. The old code did, so a breaker trip silently disabled the very things Tj depends on and he had to find and
        // re-enable them by hand. "Nothing of ours switches launchers for you" is now the PAUSE ({@link CrashGuard#automationOff}), which every one of those rules reads; Restore and the breaker set it, and the next deliberate
        // way back to the custom launcher clears it.
        KeepAliveService.stop(c);
        try { VpnOff.retract(c); } catch (Throwable ignored) { }   // CE1: ... and no longer tells LinkMeter's Fast Wi-Fi which world this is (the word is removed)
        try { HomeProfile.syncNow(c, "restore everything"); } catch (Throwable ignored) { }
        try { SettingsSpoof.syncSoon(c, "restore everything"); } catch (Throwable ignored) { }
        try { AnimationSpeedup.syncNow(c, "restore everything"); } catch (Throwable ignored) { }   // BF1: allOff() above made the switch read its default (ON) for a few ms, long enough for the window heartbeat to take the animations off again: this closing look sees the switch OFF and puts them back for good
    }
}
