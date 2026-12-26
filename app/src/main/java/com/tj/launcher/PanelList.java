package com.tj.launcher;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructPollfd;
import android.util.Log;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * SO2 (Tj, 2026-12-26: "it still took a long time to return ... It also left Microsoft outlook notifications in the notification panel"): Android's own list of the notifications that are there NOW. Up to v0.9.46 the return
 * guessed: which app was HEARD posting (nothing is heard while the helper is quiet), whose icon is gone from the status bar, which rows the panel shows. The guesses cost seconds (an app whose service had ended with its card was
 * still force-stopped through Settings) and missed what stayed. The tablet holds the two one-time grants this needs (DUMP and PACKAGE_USAGE_STATS, TASKS CC1c); without them {@link #read} says null and the return works as before.
 *
 * What is read: "--dump-priority CRITICAL" makes Android's notification service print the list alone, texts left out (its default); of that only the package, the id and the flags are kept, in memory, never logged with a text.
 */
final class PanelList {
    private PanelList() {}
    private static final String TAG = "TjPanel";
    private static final String[] ARGS = { "--dump-priority", "CRITICAL" };
    /** Notification.FLAG_ONGOING_EVENT, FLAG_NO_CLEAR: "Clear all" takes only what has neither (StatusBarNotification.isClearable). */
    private static final int ONGOING = 0x2, NO_CLEAR = 0x20;

    static final class Note {
        final String pkg, record; final int id, flags;
        Note(String pkg, int id, String record, int flags) { this.pkg = pkg; this.id = id; this.record = record; this.flags = flags; }
        boolean clearable() { return (flags & (ONGOING | NO_CLEAR)) == 0; }
        /** This one post: Android makes a new record ({@code record} is its number) every time an app posts, with the same id too. */
        String key() { return pkg + "|" + id + "|" + record; }
        @Override public String toString() { return pkg + (clearable() ? "" : "*"); }   // * = cannot be cleared
    }

    // ================================================================ pure rules (PanelListTest)

    /**
     * The list out of the service's text; null when it is anything else (a refusal, another Android's wording): then nobody may conclude "nothing is there". An empty text is an empty list (Android prints no heading then).
     * One entry begins with "    NotificationRecord(0x...: pkg=<package> user=... id=<id> tag=..." and carries its own line "      flags=0x<hex>" a little below; a tag is an app's own words, so nothing after the id is looked at.
     */
    static List<Note> parse(String text) {
        if (text == null) return null;
        List<Note> out = new ArrayList<>();
        if (text.trim().isEmpty()) return out;
        boolean heading = false; String pkg = null, record = ""; int id = 0;
        for (String l : text.split("\n")) {
            if (l.trim().equals("Notification List:")) heading = true;
            else if (l.startsWith("    NotificationRecord(0x")) {
                if (pkg != null) return null;   // the entry before had no flags line: not the wording this was written for
                int a = l.indexOf(": pkg="), e = a < 0 ? -1 : l.indexOf(' ', a + 6), i = e < 0 ? -1 : l.indexOf(" id=", e), j = i < 0 ? -1 : l.indexOf(' ', i + 4);
                if (j < 0) return null;
                pkg = l.substring(a + 6, e);
                record = l.substring("    NotificationRecord(0x".length(), a);
                try { id = Integer.parseInt(l.substring(i + 4, j)); } catch (NumberFormatException x) { return null; }
            } else if (pkg != null && l.startsWith("      flags=0x")) {
                try { out.add(new Note(pkg, id, record, (int) Long.parseLong(l.substring("      flags=0x".length()).trim(), 16))); } catch (NumberFormatException x) { return null; }
                pkg = null;
            }
        }
        return heading && pkg == null ? out : null;
    }

    /** What "Clear all" would take away: not our own, and not what it could not take away before ({@code stubborn}: {@link Note#key}). */
    static List<Note> clearable(Collection<Note> notes, String own, Set<String> stubborn) {
        List<Note> out = new ArrayList<>();
        for (Note n : notes) if (n.clearable() && !n.pkg.equals(own) && !stubborn.contains(n.key())) out.add(n);
        return out;
    }

    /** The apps with a notification that cannot be cleared: they still run something (a foreground service must show one). */
    static List<String> holding(Collection<Note> notes) {
        Set<String> out = new LinkedHashSet<>();
        for (Note n : notes) if (!n.clearable()) out.add(n.pkg);
        return new ArrayList<>(out);
    }

    static List<String> packages(Collection<Note> notes) {
        Set<String> out = new LinkedHashSet<>();
        for (Note n : notes) out.add(n.pkg);
        return new ArrayList<>(out);
    }

    // ================================================================ Android side

    /** Android 10 only (the wording above), and only with both grants. */
    static boolean usable(Context c) {
        return android.os.Build.VERSION.SDK_INT == 29 && !Exp.has("old") && !Exp.has("v46") && c.checkSelfPermission("android.permission.DUMP") == PackageManager.PERMISSION_GRANTED
                && c.checkSelfPermission("android.permission.PACKAGE_USAGE_STATS") == PackageManager.PERMISSION_GRANTED;
    }

    /** One line for the tablet report (blocking): can the list be read here, and which apps are in it now? * = cannot be cleared. */
    static String report(Context c) {
        if (!usable(c)) return "not used here (another Android, or DUMP / PACKAGE_USAGE_STATS not granted)";
        long t0 = SystemClock.uptimeMillis();
        List<Note> l = read(c);
        if (l == null) return "NOT READABLE (the return guesses as in v0.9.46)";
        long ms = SystemClock.uptimeMillis() - t0;
        Set<String> who = new LinkedHashSet<>();
        for (Note n : l) who.add(n.toString());
        return "readable in " + ms + " ms, " + l.size() + " there now: " + who;
    }

    private static volatile IBinder service;

    /** Blocking (a few ms in the system, {@code LIMIT_MS} at most): never on the main thread. Null = it cannot be said. */
    static final long LIMIT_MS = 700L;
    static List<Note> read(Context c) {
        ParcelFileDescriptor in = null, out = null;
        try {
            if (!usable(c)) return null;
            IBinder b = service;
            if (b == null || !b.isBinderAlive()) service = b = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "notification");
            if (b == null) return null;
            final long end = SystemClock.uptimeMillis() + LIMIT_MS;
            ParcelFileDescriptor[] p = ParcelFileDescriptor.createPipe();
            in = p[0]; out = p[1];
            b.dumpAsync(out.getFileDescriptor(), ARGS);   // one way: a full pipe never blocks us, and the wait below has an end
            out.close(); out = null;
            java.io.ByteArrayOutputStream all = new java.io.ByteArrayOutputStream(16384);
            byte[] buf = new byte[8192];
            StructPollfd f = new StructPollfd(); f.fd = in.getFileDescriptor(); f.events = (short) OsConstants.POLLIN;
            for (;;) {
                long left = end - SystemClock.uptimeMillis();
                if (left <= 0 || Os.poll(new StructPollfd[] { f }, (int) left) == 0) return null;
                int n = Os.read(in.getFileDescriptor(), buf, 0, buf.length);
                if (n <= 0) break;
                all.write(buf, 0, n);
            }
            List<Note> l = parse(all.toString("UTF-8"));
            if (l == null) Log.w(TAG, "the notification list was not readable (" + all.size() + " bytes)");
            return l;
        } catch (Throwable t) { Log.e(TAG, "notification list failed", t); return null; }
        finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) { }
            try { if (out != null) out.close(); } catch (Throwable ignored) { }
        }
    }
}
