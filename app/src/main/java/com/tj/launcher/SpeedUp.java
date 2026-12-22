package com.tj.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * SP2 (Tj, 2026-12-22): full speed without waiting for a night on the charger. Android 10 (the tablet) installs an app without turning it into machine code: it is
 * interpreted until the tablet has been idle on its charger, after EVERY update. This class asks once per install for what that nightly job does (the same command,
 * without -f, so a complete compile by the Setup item COMPILE_SELF is left alone): Android compiles the app from its profile, in its own low-priority process: the same machine
 * code, and so the same memory, as after that night.
 *
 * THE PROFILE is not written here. androidx.profileinstaller (in the APK through other libraries) puts the launcher's own one, made from app/src/main/baseline-prof.txt, where
 * Android looks for it, about 5 s after the first start of an install and only once per install. Never copy assets/dexopt/baseline.prof there: inside it the code is called
 * "classes.dex", Android 10 looks for "base.apk", compiles nothing, says "Success", and the library's good file is gone.
 *
 * IT NEVER ENDS OR RESTARTS THIS PROCESS: it is the home app and holds the lock-screen service. A process that runs keeps the code it started with; the
 * machine code is used from the next start of the process on, at the latest after a restart of the tablet.
 *
 * No permission. When the compile fails, the launcher runs interpreted as after any update, and the profile is asked for again at the next start. The adb setup item
 * COMPILE_SELF (everything, by cable) stays.
 */
final class SpeedUp {
    private static final String TAG = "TjSpeedUp";
    /** The home screen, the lock screen and everything the start does come first. */
    static final long WAIT_MS = 90_000L;
    /** Written by androidx.profileinstaller when it has put its profile in place; it does that once per install. */
    private static final String PROFILE_DONE = "profileinstaller_profileWrittenFor_lastUpdateTime.dat";

    private SpeedUp() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("speedup", Context.MODE_PRIVATE);
    }

    private static long installed(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).lastUpdateTime;
        } catch (PackageManager.NameNotFoundException e) {
            return 0L;
        }
    }

    private static boolean needed(Context c) {
        SharedPreferences p = prefs(c);
        return SpeedRules.due(Build.VERSION.SDK_INT, (c.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0, installed(c),
                p.getLong("done", -1L), p.getLong("tried", -1L), p.getInt("tries", 0));
    }

    /** Called from {@code Application.onCreate} of the MAIN process: {@link #WAIT_MS} later, on a short-lived background thread, this install is compiled if it still has to be. */
    static void soon(Context context) {
        if (Build.VERSION.SDK_INT > SpeedRules.MAX_SDK) {
            return;
        }
        final Context c = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                Thread t = new Thread(() -> {
                    try {
                        Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                        run(c);
                    } catch (Throwable e) {
                        Log.w(TAG, "not compiled: " + e);
                    }
                }, "TjSpeedUp");
                t.setDaemon(true);
                t.start();
            } catch (Throwable e) { // no thread to be had: never a reason for the home app to fall over
                Log.w(TAG, "not started: " + e);
            }
        }, WAIT_MS);
    }

    private static void run(Context c) {
        if (!needed(c)) {
            return;
        }
        SharedPreferences p = prefs(c);
        long at = installed(c);
        long size = compiledSize(c);
        if (size > 0) { // Android's nightly job was faster
            p.edit().putLong("done", at).putLong("saidFor", at).putString("said", size / 1024 + " KB of machine code").commit();
            Log.i(TAG, "already compiled: " + size / 1024 + " KB");
            return;
        }
        int tries = p.getLong("tried", -1L) == at ? p.getInt("tries", 0) : 0;
        p.edit().putLong("tried", at).putInt("tries", tries + 1).commit(); // written first: a crash here can never repeat for ever
        long t = SystemClock.elapsedRealtime();
        String said = compile(c.getPackageName());
        size = compiledSize(c);
        if (size > 0) {
            p.edit().putLong("done", at).putLong("saidFor", at).putString("said", size / 1024 + " KB of machine code, in use from the launcher's next start").commit();
        } else {
            p.edit().putLong("saidFor", at).putString("said", "try " + (tries + 1) + " gave no machine code: " + said).commit();
            new File(c.getFilesDir(), PROFILE_DONE).delete(); // a failed compile takes the profile with it: the library writes it again at the next start
        }
        DexoptWatch.refreshAsync(c, true); // Launcher control and the tablet report say it at once
        Log.i(TAG, (size > 0 ? "compiled in " : "not compiled after ") + (SystemClock.elapsedRealtime() - t) + " ms, " + size / 1024 + " KB, try "
                + (tries + 1) + ", used from the next start on: " + said);
    }

    /** What came of it for THIS install, for Launcher control and the tablet report (Android's own word "speed-profile" is printed even when nothing was compiled); "" when nothing was tried yet. */
    static String describe(Context c) {
        try {
            SharedPreferences p = prefs(c);
            return p.getLong("saidFor", -1L) == installed(c) ? p.getString("said", "") : "";
        } catch (RuntimeException e) {
            return "";
        }
    }

    private static String compile(String pkg) {
        java.lang.Process p = null;
        try {
            p = new ProcessBuilder("/system/bin/cmd", "package", "compile", "-m", "speed-profile", pkg).redirectErrorStream(true).start();
            p.getOutputStream().close();
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            copy(p.getInputStream(), b);
            boolean ended = p.waitFor(5, TimeUnit.SECONDS);
            String s = b.toString().trim();
            return (s.length() > 200 ? s.substring(0, 200) : s) + (ended ? "" : " (still running)");
        } catch (IOException | RuntimeException e) {
            return e.toString();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "interrupted";
        } finally {
            if (p != null) {
                p.destroy();
            }
        }
    }

    /** Bytes of machine code Android has for this install; 0 when it has none to speak of (it always keeps a small file). */
    private static long compiledSize(Context c) {
        try {
            File apk = new File(c.getApplicationInfo().sourceDir);
            long dex = 0L;
            try (ZipFile z = new ZipFile(apk)) {
                for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) {
                    ZipEntry x = e.nextElement();
                    if (x.getName().startsWith("classes") && x.getName().endsWith(".dex")) {
                        dex += x.getSize();
                    }
                }
            }
            for (String isa : new String[] {"arm", "arm64", "x86", "x86_64"}) {
                long odex = new File(apk.getParentFile(), "oat/" + isa + "/base.odex").length();
                if (SpeedRules.compiled(odex, dex)) {
                    return odex;
                }
            }
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "size not known: " + e);
        }
        return 0L;
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] b = new byte[8192];
        for (int n = in.read(b); n > 0; n = in.read(b)) {
            out.write(b, 0, n);
        }
    }
}
