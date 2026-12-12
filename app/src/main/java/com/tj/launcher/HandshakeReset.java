package com.tj.launcher;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * HS1 (Tj, 2026-12-12: "I forgot the secret handshake ... when i install it, it automatically resets the secret handshake to allow the double erase then pin however if i turn this secret handshake back off in
 * the settings, keep it turned off"). At the FIRST start of the version that carries this class, the lock-screen method "Double erase" ({@link UnlockMethods.Method#ERASE2}) is switched ON, once. Nothing else
 * changes: the other lock-screen methods, the secret entrances and every other switch keep what Tj stored.
 *
 * The "done" marker lives in its OWN preferences file, NOT in {@link Features}: "Restore everything" and the crash breaker call {@link Features#allOff}, which clears that whole file. A marker kept there would be
 * cleared with it, and the next process start would switch the double erase back on after Tj had turned it off. Here it survives everything except Android's own Clear data (a fresh start, where the double erase
 * is on by default anyway).
 */
public final class HandshakeReset {
    static final String PREFS = "tj_once";
    static final String DONE_KEY = "hs1_double_erase_reset";

    private HandshakeReset() {}

    /** What the reset needs from the world (a fake in HandshakeResetTest). */
    interface Store {
        boolean done();
        void markDone();
        void switchDoubleEraseOn();
    }

    /** Pure: switches the double erase on and marks the reset done, unless it was done before. @return true when it acted this time. */
    static boolean apply(Store s) {
        if (s.done()) return false;
        s.switchDoubleEraseOn();   // first: a crash between the two writes repeats the (harmless) switch-on rather than skip it
        s.markDone();
        return true;
    }

    /** Called once per MAIN process start from {@link TjApplication}. Cheap (one preference read after the first time), exception-safe. */
    public static void run(final Context c) {
        try {
            final SharedPreferences once = c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            boolean acted = apply(new Store() {
                @Override public boolean done() { return once.getBoolean(DONE_KEY, false); }
                @Override public void markDone() { once.edit().putBoolean(DONE_KEY, true).commit(); }
                @Override public void switchDoubleEraseOn() { Features.set(c, UnlockMethods.Method.ERASE2.prefKey(), true); }
            });
            if (acted) LockLog.add(c, "MIGRATE", "HS1: lock-screen method Double erase switched on once by this update (the other methods are unchanged)");
        } catch (Throwable t) { android.util.Log.e("TjMigrate", "handshake reset failed", t); }
    }
}
