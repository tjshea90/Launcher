package com.tj.launcher;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * B4 (Tj, 2026-11-03: "only close apps if there are apps to close"): has any app other than Solitaire been opened since the last time Recents was cleared?
 * The accessibility helper marks it when an unrelated app's window appears (while Quickstep is on, or when the launch-flag method is off, because only then do other
 * apps end up in Recents); a successful Recents "Clear all" resets it. If it is clean, the double-Home reset skips the Recents step entirely.
 * Unknown (never tracked) counts as dirty: the first reset always clears.
 */
public final class RecentsDirty {
    private static final String PREFS = "tj_dirty";
    private RecentsDirty() {}

    // DQ1 (as Features.p / HiddenApps.p, AB2): one handle per process. Context.getSharedPreferences takes a global lock and a map lookup on every call, and Android hands back the same object every time.
    private static volatile SharedPreferences sp;
    private static SharedPreferences p(Context c) { SharedPreferences s = sp; if (s == null) { s = c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE); sp = s; } return s; }
    public static boolean isDirty(Context c) { return p(c).getBoolean("dirty", true); }
    public static void mark(Context c) { if (!isDirty(c)) p(c).edit().putBoolean("dirty", true).commit(); }
    public static void clear(Context c) { p(c).edit().putBoolean("dirty", false).apply(); }   // CY1 B1: in-memory value at once; a lost write leaves "dirty" = one redundant Recents step (the safe direction); mark() keeps commit()

    /** BN8e: at most one DIRTY line per package per minute in the lock log (ordinary use of Quickstep apps wrote about six a minute and pushed everything else out of the report's excerpt). */
    public static final long LOG_GAP_MS = 60_000L;

    /** Pure rule with the caller's own map: may the DIRTY line of {@code pkg} be written now? Bounded (32 packages), and a clock that went backwards logs again. */
    public static boolean shouldLog(java.util.Map<String, Long> last, String pkg, long nowMs, long gapMs) {
        Long at = last.get(pkg);
        if (at != null && nowMs >= at && nowMs - at < gapMs) return false;
        if (at == null && last.size() >= 32) last.clear();
        last.put(pkg, nowMs);
        return true;
    }

    /** Pure rule (JVM-testable): does a window of {@code pkg} appearing mean Recents may now hold another app? */
    public static boolean shouldMark(String pkg, String ourPkg, String stockLauncherPkg, String imePkg, String targetPkg, boolean otherAppsLandInRecents) {
        if (!otherAppsLandInRecents || pkg == null || pkg.isEmpty()) return false;
        if (pkg.equals(ourPkg) || SolHost.isHelper(pkg) || pkg.equals(stockLauncherPkg) || pkg.equals(imePkg) || pkg.equals(targetPkg)) return false;
        return !(pkg.equals("android") || pkg.equals("com.android.systemui") || pkg.startsWith("com.android.inputmethod")
                || pkg.equals("com.android.permissioncontroller") || pkg.equals("com.google.android.permissioncontroller"));
    }
}
