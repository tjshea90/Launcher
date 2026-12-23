package com.tj.launcher;

import android.content.Context;

/**
 * HS9 (Tj, 2026-12-15: return-path A/B on the CI emulator), SO1 (Tj, 2026-12-23: study of the return to Solitaire): DEBUG-BUILD-ONLY experiment switches. {@link #cur} is set only by {@code BackToCustomActivity} in a
 * debuggable build, from the intent extra "exp" (comma list: nopre, modeasync; SO1: look, push, nocover). In a release build it is never set, so every {@link #has} is false. Research only: nothing here is a shipped
 * behaviour; the shipped default is untouched.
 */
final class Exp {
    private Exp() {}
    static volatile String cur = "";
    /** SO1: what {@link #cur} is when no intent said otherwise: "" or, in a debug build on the CI emulator, the global setting tj_exp (written only by the scenario's token {@code sopush}), so the ordinary emulator checks can run with a switch ON. */
    static volatile String base = "";
    /** SO1: the switches given with the last test start ("exp_keep"), for a return that carries no extra of its own (the real quick-settings tile). Debug builds only, like {@link #cur}. */
    static volatile String kept;
    /** Called once at the start of the main process; a release build returns at the first look and reads nothing. */
    static void init(Context c) {
        if (!ReturnReset.isDebuggable(c)) return;
        String g = android.provider.Settings.Global.getString(c.getContentResolver(), "tj_exp");
        base = cur = g == null ? "" : g;
    }
    static boolean has(String k) { String c = cur; return !c.isEmpty() && ("," + c + ",").contains("," + k + ","); }
    /** One of the switches that empty Recents without its screen is on. */
    static boolean pushOn() { return has("push") || has("fast"); }
    static void log(String s) { if (!cur.isEmpty()) android.util.Log.i("RA", s); }

    /** SO1: the tool behind the switches "push" and "fast" (= push after Solitaire is in front, no work on the main thread that can wait, the shade's rows read before "Clear all"). Its class ({@code SoPush}) is in src/debug, so a release build does not even hold it. */
    interface Push { boolean supported(Context c); boolean push(Context c); void tidy(Context c); }
    private static Push push;
    /** The tool, or null: switch off, a release build, or an Android on which it cannot work. */
    static synchronized Push push(Context c) {
        if (!has("push") && !has("fast")) return null;
        try {
            if (push == null) push = (Push) Class.forName("com.tj.launcher.SoPush").getDeclaredConstructor().newInstance();
            return push.supported(c) ? push : null;
        } catch (Throwable t) { android.util.Log.e("RA", "no push tool", t); return null; }
    }
}
