package com.tj.launcher;

import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;

/**
 * DB2c (Tj, 2026-11-28: "Make the launcher work with as many features as possible without the adb helper"): turning the launcher's own accessibility service on used to be a helper job ("A11YON": the shell wrote
 * the two secure settings). The app holds WRITE_SECURE_SETTINGS (the one-time adb grant that Tj's tablet already has: tablet report 2026-11-10), so it can write them itself, with the very same merge
 * ({@link ShellProtocol#mergeA11y}: our service is added to the list, every other enabled service stays). Without that grant the helper job is the way, exactly as before.
 */
final class A11yEnable {
    private A11yEnable() {}

    static boolean canSelfEnable(Context c) {
        try { return c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") == PackageManager.PERMISSION_GRANTED; } catch (Throwable t) { return false; }
    }

    /** The answer text of the helper job ("OK" first line) or an "ERR ..." / null like {@link ShellHelper#a11yOn}. Blocking only for the two settings writes: call off the main thread like the helper job. */
    static String run(Context c) {
        if (!canSelfEnable(c)) return ShellHelper.a11yOn();
        try {
            String cur = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            String merged = ShellProtocol.mergeA11y(cur == null ? "" : cur.trim());
            if (!Settings.Secure.putString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, merged)) return "ERR Android refused to write the accessibility list";
            Settings.Secure.putInt(c.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 1);
            return "OK\naccessibility services now: " + Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) + " (written by the app itself, no helper)";
        } catch (Throwable t) {
            return ShellHelper.a11yOn();   // the grant was there but the write failed: the helper may still be able to
        }
    }
}
