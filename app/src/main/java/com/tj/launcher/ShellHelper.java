package com.tj.launcher;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.Collection;

/** N6 client: talks to {@link ShellServer} if the adb command was run since the last boot. Every call is bounded and never throws. */
public final class ShellHelper {
    public static final String KEY = "invisible_cleanup";     // switch, default ON (does nothing unless the helper is running)
    private ShellHelper() {}
    /** The longest answer a job may return to the app (the server caps its own output at 60 KB; PROBE / SHOTS print more): a process squatting on the port can never stream the app out of memory (CG1 review C). */
    private static final int MAX_ANSWER_CHARS = 2_000_000;

    public static boolean enabled(android.content.Context c) { return Features.get(c, KEY, true); }

    /** Why the last attempt failed (shown in the log / Control), e.g. "unix: Permission denied; tcp: Connection refused". */
    public static volatile String lastError = "";

    private static String talk(java.io.InputStream is, java.io.OutputStream os, String line) throws java.io.IOException {
        PrintWriter w = new PrintWriter(new OutputStreamWriter(os), true);
        w.println(line);
        return new BufferedReader(new InputStreamReader(is)).readLine();
    }

    private static String ask(String line, int timeoutMs) {
        StringBuilder err = new StringBuilder();
        LocalSocket s = new LocalSocket();
        try {
            s.connect(new LocalSocketAddress(ShellProtocol.SOCKET, LocalSocketAddress.Namespace.ABSTRACT));
            s.setSoTimeout(timeoutMs);
            String r = talk(s.getInputStream(), s.getOutputStream(), line);
            if (r != null) { lastError = ""; return r; }
            err.append("unix: no answer; ");
        } catch (Throwable t) {
            err.append("unix: ").append(t.getClass().getSimpleName()).append(" ").append(t.getMessage()).append("; ");
        } finally {
            try { s.close(); } catch (Throwable ignored) { }
        }
        for (int port = ShellProtocol.TCP_PORT_FIRST; port <= ShellProtocol.TCP_PORT_LAST; port++) {
            java.net.Socket t = new java.net.Socket();
            try {
                t.connect(new java.net.InetSocketAddress("127.0.0.1", port), 300);
                t.setSoTimeout(timeoutMs);
                String r = talk(t.getInputStream(), t.getOutputStream(), line);
                if (r != null && r.startsWith("OK")) { lastError = ""; return r; }
                err.append("tcp ").append(port).append(": ").append(r).append("; ");
            } catch (Throwable e) {
                err.append("tcp ").append(port).append(": ").append(e.getClass().getSimpleName()).append(" ").append(e.getMessage()).append("; ");
                // DS1 L-03: no break on a refused port. The helper takes the FIRST FREE port of the range, so a second
                // start can sit on a later one while the first port is empty (askLong already tries them all).
            } finally {
                try { t.close(); } catch (Throwable ignored) { }
            }
        }
        lastError = err.toString();
        return null;
    }

    /**
     * Is the helper reachable? Safe to call from the MAIN thread: Android throws NetworkOnMainThreadException for a TCP connect there (that is what made run 45 report "tcp ...: null"),
     * so the PING runs on its own short-lived thread and the caller waits at most ~700 ms (a refused connection answers in a few ms).
     */
    public static boolean reachable() {
        final boolean[] r = {false};
        Thread t = new Thread(new Runnable() { @Override public void run() { r[0] = running(); } }, "tj-shell-ping");
        t.start();
        try { t.join(700); } catch (InterruptedException ignored) { }
        return r[0];
    }

    /** Everything the helper printed after its "OK" line (for RUN / PROBE / A11YON), or null if it could not be reached / refused. Blocking, long timeout: call off the main thread. */
    private static String askLong(String line, int timeoutMs) {
        for (int port = ShellProtocol.TCP_PORT_FIRST; port <= ShellProtocol.TCP_PORT_LAST; port++) {
            java.net.Socket t = new java.net.Socket();
            try {
                t.connect(new java.net.InetSocketAddress("127.0.0.1", port), 400);
                t.setSoTimeout(timeoutMs);
                PrintWriter w = new PrintWriter(new OutputStreamWriter(t.getOutputStream()), true);
                w.println(line);
                BufferedReader r = new BufferedReader(new InputStreamReader(t.getInputStream()));
                String first = r.readLine();
                if (first == null || !first.startsWith("OK")) { lastError = "refused: " + first; return null; }
                StringBuilder sb = new StringBuilder(); String l;
                while ((l = r.readLine()) != null) { sb.append(l).append('\n'); if (sb.length() > MAX_ANSWER_CHARS) break; }
                return sb.toString();
            } catch (java.net.ConnectException e) {
                // nothing on this port: try the next one (the helper takes the first free port of the range)
            } catch (Throwable e) { lastError = e.getClass().getSimpleName() + " " + e.getMessage(); return null; }
            finally { try { t.close(); } catch (Throwable ignored) { } }
        }
        return null;
    }

    /**
     * CG1f review C: like {@link #askLong} but through the abstract unix socket FIRST, the way {@link #running()} reaches the helper (the tablet may refuse loopback TCP to this app, HLP2: PING would answer and a
     * TCP-only long answer never arrive), then loopback TCP. Only the commands that need it use it; the older jobs keep their TCP route unchanged. null = not reachable or refused ({@link #lastError} says why).
     */
    private static String askLongAny(String line, int timeoutMs) {
        LocalSocket s = new LocalSocket();
        boolean connected = false;
        try {
            s.connect(new LocalSocketAddress(ShellProtocol.SOCKET, LocalSocketAddress.Namespace.ABSTRACT));
            connected = true;
            s.setSoTimeout(timeoutMs);
            PrintWriter w = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true);
            w.println(line);
            BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream()));
            String first = r.readLine();
            if (first == null || !first.startsWith("OK")) { lastError = "refused: " + first; return null; }
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = r.readLine()) != null) { sb.append(l).append('\n'); if (sb.length() > MAX_ANSWER_CHARS) break; }
            lastError = "";
            return sb.toString();
        } catch (Throwable e) {
            lastError = "unix: " + e.getClass().getSimpleName() + " " + e.getMessage();
            if (connected) return null;   // the helper was there and the answer failed: TCP would only ask it again
        } finally {
            try { s.close(); } catch (Throwable ignored) { }
        }
        return askLong(line, timeoutMs);   // nothing on the unix socket: the loopback TCP route
    }

    /** Runs one allow-listed job (ShellProtocol.RUN) and returns its output, or null. */
    public static String run(String jobId) { return askLong("RUN " + jobId, 60_000); }
    /** Photographs the stock Settings pages + dumps their screen structure into Downloads/launcher-probe/shots (about 1.5 minutes). */
    public static String shots() { return askLong("SHOTS", 300_000); }
    /** Copies the tablet's Settings / SystemUI / stock launcher / framework APKs into Downloads/launcher-probe/apk. */
    public static String apks() { return askLong("APKS", 300_000); }
    /** The side-key / "no power menu" readiness test (about 13 s, see ShellProtocol.isKeyTest). Blocking: call off the main thread. */
    public static String keyTest() { return askLong("KEYTEST", 45_000); }
    /** Runs the whole read-only probe list bundled in the APK. */
    public static String probe() { return askLong("PROBE", 300_000); }
    /** Adds the accessibility helper to the enabled services. */
    public static String a11yOn() { return askLong("A11YON", 20_000); }

    /** Is the shell helper running right now? (a refused connection fails at once, so this is cheap) */
    public static boolean running() {
        String r = ask("PING", 1500);
        boolean up = r != null && r.startsWith("OK");
        if (!up) android.util.Log.i("TjReset", "shell helper not reachable: " + lastError);
        return up;
    }

    /** AA3: id -> package of every task Android lists in Recents (the helper reads `dumpsys activity recents`), or null if the helper cannot be reached. Blocking: call off the main thread. */
    public static java.util.LinkedHashMap<Integer, String> listTasks() {
        String r = askLong("LISTTASKS", 20_000);
        if (r == null) return null;
        java.util.LinkedHashMap<Integer, String> out = new java.util.LinkedHashMap<>();
        for (String l : r.split("\\n")) {
            String[] w = l.trim().split("\\s+");
            if (w.length == 2) { try { out.put(Integer.parseInt(w[0]), w[1]); } catch (NumberFormatException ignored) { } }
        }
        return out;
    }

    /** AB3: every app that has a notification in the shade right now, or null if the helper cannot be reached. Blocking: call off the main thread. */
    public static java.util.Set<String> notifPackages() {
        String r = askLong("NOTIFPKGS", 20_000);
        if (r == null) return null;
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (String l : r.split("\\n")) { String t = l.trim(); if (!t.isEmpty() && t.indexOf(' ') < 0) out.add(t); }
        return out;
    }

    /**
     * DB1: every app that has a live process right now (the helper reads {@code ps}), or null if the helper cannot be reached OR is older than this app (a helper started before an update answers "ERR unknown
     * command": {@link #lastError} then says "refused: ERR unknown command"; start it again). Blocking: call off the main thread.
     */
    public static java.util.Set<String> runningPackages() {
        String r = askLong("PROCPKGS", 20_000);
        procUnknown = r == null && lastError != null && lastError.contains("ERR unknown command");   // read right after THIS call, not later (another thread's call may overwrite lastError)
        if (r == null) return null;
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (String l : r.split("\\n")) { String t = l.trim(); if (!t.isEmpty() && t.indexOf(' ') < 0) out.add(t); }
        return out;
    }

    /** DB1: true when the last failed call was an older helper that does not know the command. */
    public static boolean lastWasUnknownCommand() { return procUnknown; }
    private static volatile boolean procUnknown;

    /** CG1f: the text of {@code dumpsys meminfo com.android.launcher3} as the shell user sees it (an app uid is refused), or null when the helper cannot be reached. Blocking: call off the main thread. */
    public static String stockMeminfo() { return askLongAny("STOCKMEM", 25_000); }

    /** CI1 (SR1): force-stops the stock launcher through the helper (the one package of the constant command STOCKRESTART). True = the helper did it; false = no helper, an older helper ("ERR unknown command": start it again) or the call failed ({@link #lastError}). Blocking: call off the main thread. */
    public static boolean stockRestart() {
        String r = ask("STOCKRESTART", 25_000);
        if (r != null && r.startsWith("OK")) return true;
        if (r != null) lastError = r.trim();
        return false;
    }

    /** AA3: removes exactly these Recents tasks (the helper re-checks the deny-list per id). @return how many were removed, or -1 if the helper could not be reached. Blocking. */
    public static int removeTasks(Collection<Integer> ids) { return sendInChunks("RMTASKS", ids); }   // the helper takes at most MAX_PACKAGES ids per line (BE2: a complete clear can have more tasks than that)

    /** Force-stops the packages (the helper re-checks its deny-list). @return how many it stopped, or -1 if the helper could not be reached. Blocking: call off the main thread. */
    public static int forceStop(Collection<String> pkgs) { return sendInChunks("FORCESTOP", pkgs); }   // DR1 (Gemini F1): chunked like RMTASKS; one long line lost every package after the 40th

    /** One {@code verb} line per {@link ShellProtocol#MAX_PACKAGES} items; the first number of each "OK n ..." answer is summed. -1 as soon as one line is not answered OK (the lines before it were done). */
    private static int sendInChunks(String verb, Collection<?> items) {
        if (items == null || items.isEmpty()) return 0;
        int total = 0;
        // de-duplicated first (code review): the helper drops a repeat only WITHIN a line, so a name in two chunks would be stopped and counted twice; one long line never had that
        for (String line : ShellProtocol.chunkLines(verb, new java.util.LinkedHashSet<Object>(items), ShellProtocol.MAX_PACKAGES)) {
            String r = ask(line, 25_000);
            if (r == null || !r.startsWith("OK")) return -1;
            try { total += Integer.parseInt(r.substring(2).trim().split("\\s+")[0]); } catch (NumberFormatException e) { /* counted as 0 */ }
        }
        return total;
    }

    /** BN1: writes master_mono / master_balance (private system settings, see ShellProtocol.setSystem) through the helper. @return true when the helper did it. Blocking: call off the main thread. */
    public static boolean setSystem(String key, String value) {
        if (ShellProtocol.setSystem("SETSYS " + key + " " + value) == null) return false;
        String r = ask("SETSYS " + key + " " + value, 8_000);
        return r != null && r.startsWith("OK");
    }
}
