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
    /** Helper to launcher: one status line for Launcher control. */
    public static final String ACTION_STATUS = "com.tj.launcher.SOLHOST_STATUS";
    public static final String EXTRA_LINE = "line";
    public static final String LAUNCHER_PKG = "com.tj.launcher";
    /** The extras the launcher puts on the start (the same names the launcher's own host used). */
    public static final String EXTRA_PKG = "com.tj.launcher.solhost.pkg";
    public static final String EXTRA_CLS = "com.tj.launcher.solhost.cls";
    public static final String EXTRA_NO_ANIM = "com.tj.launcher.solhost.noanim";

    /** Is this task one this app made to hold Solitaire? (its first screen is {@link HostActivity}) */
    public static boolean isHostTask(ComponentName base, String ourPkg) {
        return base != null && ourPkg != null && ourPkg.equals(base.getPackageName()) && HostActivity.class.getName().equals(base.getClassName());
    }

    /** May the host start this screen? Only a real component of another app (never one of ours: that would loop). */
    public static boolean startable(String pkg, String cls, String ourPkg) {
        return pkg != null && !pkg.isEmpty() && cls != null && !cls.isEmpty() && !pkg.equals(ourPkg);
    }
}
