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
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * SP2 (Tj, 2026-12-22): full speed without waiting for a night on the charger. Android 10 (the tablet) installs an app without turning it into machine code: it is
 * interpreted until the tablet has been idle on its charger, after EVERY update. This class does once per install what that nightly job does: it
 * hands Android the launcher's own profile (assets/dexopt/baseline.prof, made from app/src/main/baseline-prof.txt) and has Android compile the app from
 * it: the same machine code, and so the same memory, as after that night. That runs in Android's own low-priority process.
 *
 * IT NEVER ENDS OR RESTARTS THIS PROCESS: it is the home app and holds the lock-screen service. A process that runs keeps the code it started with; the
 * machine code is used from the next start of the process on, at the latest after a restart of the tablet.
 *
 * No permission, no library; when anything here fails, the launcher simply runs as it did before. The adb setup item COMPILE_SELF (everything, by cable) stays.
 */
final class SpeedUp {
    private static final String TAG = "TjSpeedUp";
    /** The home screen, the lock screen and everything the start does come first. */
    static final long WAIT_MS = 90_000L;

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
            p.edit().putLong("done", at).commit();
            Log.i(TAG, "already compiled: " + size / 1024 + " KB");
            return;
        }
        int tries = p.getLong("tried", -1L) == at ? p.getInt("tries", 0) : 0;
        p.edit().putLong("tried", at).putInt("tries", tries + 1).commit(); // written first: a crash here can never repeat for ever
        long t = SystemClock.elapsedRealtime();
        String said = handOver(c) ? compile(c.getPackageName()) : "no profile";
        size = compiledSize(c);
        if (size > 0) {
            p.edit().putLong("done", at).commit();
            DexoptWatch.refreshAsync(c, true); // Launcher control and the tablet report say it at once
        }
        Log.i(TAG, (size > 0 ? "compiled in " : "not compiled after ") + (SystemClock.elapsedRealtime() - t) + " ms, " + size / 1024 + " KB, try "
                + (tries + 1) + ", used from the next start on: " + said);
    }

    /** Puts the profile where Android 9 and newer keep what they learn about an app; this app may write its own. */
    private static boolean handOver(Context c) {
        File f = new File("/data/misc/profiles/cur/" + Process.myUid() / 100000 + "/" + c.getPackageName() + "/primary.prof");
        try (InputStream in = c.getAssets().open("dexopt/baseline.prof"); OutputStream out = new FileOutputStream(f)) {
            copy(in, out);
            return true;
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "profile not handed over: " + e);
            return false;
        }
    }

    private static String compile(String pkg) {
        java.lang.Process p = null;
        try {
            p = new ProcessBuilder("/system/bin/cmd", "package", "compile", "-m", "speed-profile", "-f", pkg).redirectErrorStream(true).start();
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
