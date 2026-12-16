package com.tj.solitairehost;

import android.content.ComponentName;

/**
 * HS11: the names the launcher and this helper share. The launcher has the same strings in com.tj.launcher.SolHost (a unit test there checks they match this file).
 * Pure: no Android calls, so the rules below run in plain unit tests.
 */
public final class Proto {
    private Proto() { }

    /** The signature permission that guards both directions. */
    public static final String PERM = "com.tj.launcher.permission.SOLHOST";
    /** Launcher to helper: close every task this app holds (ordered broadcast; the result code is how many). */
    public static final String ACTION_CLOSE = "com.tj.solitairehost.CLOSE";
    /** On the CLOSE ask: when the launcher asked (wall clock). The answer's result DATA is the helper's last status line (review 1: no broadcast back, so no permission requested). */
    public static final String EXTRA_AT = "at";
    /** An ask older than this when it arrives is ignored (review 4: the owner may already be back in the custom launcher, with Solitaire wanted). */
    public static final long ASK_MAX_AGE_MS = 5000;
    /** The extras the launcher puts on the start (the same names the launcher's own host used). */
    public static final String EXTRA_PKG = "com.tj.launcher.solhost.pkg";
    public static final String EXTRA_CLS = "com.tj.launcher.solhost.cls";
    public static final String EXTRA_NO_ANIM = "com.tj.launcher.solhost.noanim";

    /** Is this task one this app made to hold Solitaire? (its first screen is {@link HostActivity}) */
    public static boolean isHostTask(ComponentName base, String ourPkg) {
        return base != null && ourPkg != null && ourPkg.equals(base.getPackageName()) && HostActivity.class.getName().equals(base.getClassName());
    }

    /** Pure (review 4): should the CLOSE ask close a task made at {@code createdAt} (0 = unknown)? Not when the ask is stale, nor for a task made AFTER the ask (a Solitaire wanted again). */
    public static boolean closeWanted(long askAt, long receivedAt, long createdAt) {
        if (askAt > 0 && receivedAt - askAt > ASK_MAX_AGE_MS) return false;
        return askAt <= 0 || createdAt <= 0 || createdAt <= askAt;
    }

    /** A task stamp ("t" + task id, a wall-clock Long) older than a day can never decide a close (an ask older than {@link #ASK_MAX_AGE_MS} is ignored anyway): safe to drop. */
    public static boolean staleStamp(String key, Object value, long now) {
        return key != null && key.length() > 1 && key.charAt(0) == 't' && value instanceof Long && (Long) value < now - 86_400_000L;
    }

    /** May the host start this screen? Only a real component of another app (never one of ours: that would loop). */
    public static boolean startable(String pkg, String cls, String ourPkg) {
        return pkg != null && !pkg.isEmpty() && cls != null && !cls.isEmpty() && !pkg.equals(ourPkg);
    }
}
