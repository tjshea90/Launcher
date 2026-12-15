package com.tj.launcher;

/**
 * HS9 (Tj, 2026-12-15: return-path A/B on the CI emulator): DEBUG-BUILD-ONLY experiment switches. {@link #cur} is set only by {@code BackToCustomActivity} in a debuggable build, from the intent extra "exp"
 * (comma list: nopre, modeasync). In a release build it is never set, so every {@link #has} is false. Research only: nothing here is a shipped behaviour; the shipped default is untouched.
 */
final class Exp {
    private Exp() {}
    static volatile String cur = "";
    static boolean has(String k) { return !cur.isEmpty() && cur.contains(k); }
    static void log(String s) { if (!cur.isEmpty()) android.util.Log.i("RA", s); }
}
