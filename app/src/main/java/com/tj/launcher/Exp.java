package com.tj.launcher;

import android.content.Context;

/**
 * HS9 (Tj, 2026-12-15: return-path A/B on the CI emulator), SO1 (2026-12-23): DEBUG-BUILD-ONLY experiment switches. {@link #cur} is set only by {@code BackToCustomActivity} and {@link #init} in a debuggable build. In a release build
 * it stays empty, so every {@link #has} is false and every {@link #log} silent. For measuring in ONE build and one boot (tools/so_section.sh):
 * "v47" (SO3) = blank cards that an earlier return left are not taken away when Quickstep begins ({@link RecentsPush#leftOver});
 * "old" = every way back behaves as in v0.9.45; "v46" = as in v0.9.46 (Android's own notification list is not read, the first button that begins with "Clear all" is pressed); "fix" = the clean-up on screen with the SO1 repairs (= the switch "Solitaire first" OFF); "rel" = the release default of that switch in a debug build; "base" = none of them, only
 * the timing lines (tag RA); "unheard" (SO2) = an app's own off button is not known from its notification ({@link OffSwitch}), so it is pressed in the panel; nopre, modeasync: HS9.
 */
final class Exp {
    private Exp() {}
    static volatile String cur = "";
    /** What {@link #cur} is when no intent said otherwise: "" or the global setting tj_exp, which only the CI scenario writes (its tokens), so the ordinary emulator checks can run with a switch. */
    static volatile String base = "";
    /** The switches given with the last test start ("exp_keep"), for a return that carries no extra of its own (the real quick-settings tile). */
    static volatile String kept;
    /** Called once at the start of the main process; a release build returns at the first look and reads nothing. */
    static void init(Context c) {
        if (!ReturnReset.isDebuggable(c)) return;
        String g = android.provider.Settings.Global.getString(c.getContentResolver(), "tj_exp");
        base = cur = g == null ? "" : g;
    }
    static boolean has(String k) { String c = cur; return !c.isEmpty() && ("," + c + ",").contains("," + k + ","); }
    static void log(String s) { if (!cur.isEmpty()) android.util.Log.i("RA", s); }
}
