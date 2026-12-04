package com.tj.launcher;

/**
 * DM1b (Tj, 2026-12-04: "Sometimes on the lock screen, it is laggy when I'm typing the pin"). Nothing in the repo could say WHAT is late while a PIN is typed, so the tablet report gets one line that decides between
 * the candidates of research/PIN_LAG_2026-12-04.md: (1) our own calls into SystemUI's UI thread (pad check, pencil search, power-menu scan) that overlap a tap or start right after it, (2) the helper's own
 * thread being late (the age of a click event when it reaches us), (3) the CPU sitting at its lowest clock when the click is handled (a little AFTER the finger came down: a vendor touch boost may already have
 * raised it, so "never lowest" does not rule a slow clock out), (4) the key-event input filter being on (every touch passes through system_server).
 * No behaviour change: plain counters, pure and JVM-tested. A click is one SystemUI VIEW_CLICKED event while the PIN pad is known to be up (a key of the pad or its Enter).
 * The methods are synchronized (the report may be built on another thread than the service's; 64-bit fields on a 32-bit CPU). Each call into SystemUI is counted ONCE, either as "started within the window after a
 * tap" or, if it was not, as "still running at the next tap"; only the LAST call before a click is checked for the second case (an earlier one that also ran into the tap is not counted: a slight undercount).
 */
public final class PinTypingStats {
    /** our calls that START this long after a click's own time (or were still running at that time) count as "around the tap" */
    public static final long WINDOW_MS = 150L;
    /** an event that reached us later than this was waiting for something (our own thread, or the system) */
    public static final long LATE_MS = 100L;
    public static final int PAD = 0, PENCIL = 1, SCAN = 2;
    /** the state of Android's key-event input filter for the helper: not read yet (or the service info was not there), off, on */
    public static final int FILTER_UNKNOWN = -1, FILTER_OFF = 0, FILTER_ON = 1;

    private long clicks, ageSum, ageMax, late;
    private long clockReadings, clockUnreadable, clockNoMin, clockAtLowest, clockMin = Long.MAX_VALUE, clockMax;
    private long overTap, afterTap, callMs, callMax;
    private final long[] byKind = new long[3];
    private long lastClickAt = Long.MIN_VALUE / 2;
    private int lastKind = -1;
    private long lastStart, lastEnd = Long.MIN_VALUE / 2;
    private boolean lastCounted = true;   // the last call was already counted (as "after a tap"): it is never counted a second time as "running at the next tap"

    /** Pure: is {@code curKhz} at the lowest clock the CPU has ({@code minKhz})? Unknown values (<= 0) are never "lowest". */
    public static boolean atLowest(long curKhz, long minKhz) { return curKhz > 0 && minKhz > 0 && curKhz <= minKhz + minKhz / 10; }

    /** Back to zero (the helper connected again: the report's other counters start over at that moment too). */
    public synchronized void reset() {
        clicks = ageSum = ageMax = late = 0;
        clockReadings = clockUnreadable = clockNoMin = clockAtLowest = clockMax = 0; clockMin = Long.MAX_VALUE;
        overTap = afterTap = callMs = callMax = 0;
        java.util.Arrays.fill(byKind, 0L);
        lastClickAt = Long.MIN_VALUE / 2; lastKind = -1; lastStart = 0; lastEnd = Long.MIN_VALUE / 2; lastCounted = true;
    }

    /**
     * One click of the pad reached the helper. {@code eventAt}: the event's own time (uptime ms), {@code handledAt}: when this thread got to it; {@code curKhz} / {@code minKhz}: the CPU clock now and its lowest
     * (-1 = unreadable; with an unreadable lowest clock the click is never judged "lowest" and the line says so).
     */
    public synchronized void onClick(long eventAt, long handledAt, long curKhz, long minKhz) {
        clicks++;
        long age = Math.max(0, handledAt - eventAt);
        ageSum += age; if (age > ageMax) ageMax = age; if (age > LATE_MS) late++;
        if (curKhz > 0) {
            clockReadings++; if (curKhz < clockMin) clockMin = curKhz; if (curKhz > clockMax) clockMax = curKhz;
            if (minKhz <= 0) clockNoMin++;
            else if (atLowest(curKhz, minKhz)) clockAtLowest++;
        } else clockUnreadable++;
        lastClickAt = eventAt;
        if (lastKind >= 0 && !lastCounted && lastEnd >= eventAt) {   // a call that was still running when the finger came down (it is handled before this event: same thread), and not counted yet
            add(lastKind, lastEnd - lastStart, true);
            lastCounted = true;
        }
    }

    /** One of our calls into SystemUI's windows ({@code kind}) ran from {@code start} to {@code end} (uptime ms). */
    public synchronized void onCall(int kind, long start, long end) {
        if (kind < 0 || kind >= byKind.length) return;
        lastKind = kind; lastStart = start; lastEnd = end; lastCounted = false;
        if (start >= lastClickAt && start - lastClickAt <= WINDOW_MS) { add(kind, end - start, false); lastCounted = true; }
    }

    private void add(int kind, long ms, boolean overlapped) {
        ms = Math.max(0, ms);
        if (overlapped) overTap++; else afterTap++;
        byKind[kind]++; callMs += ms; if (ms > callMax) callMax = ms;
    }

    private String clockText() {
        if (clockReadings == 0) return "unreadable (" + clockUnreadable + ")";
        long judged = clockReadings - clockNoMin;
        String s = (judged == 0 ? "the CPU's lowest clock is unknown" : "lowest in " + clockAtLowest + " of " + judged) + " (" + (clockMin / 1000) + "-" + (clockMax / 1000) + " MHz seen)";
        if (clockNoMin > 0 && judged > 0) s += ", " + clockNoMin + " not judged (lowest clock unknown)";
        if (clockUnreadable > 0) s += ", " + clockUnreadable + " unreadable";
        return s;
    }

    /** The line for the tablet report. {@code keyFilter}: Android's accessibility input filter for this helper (ON = every touch passes through system_server's main thread), one of the FILTER_ constants. */
    public synchronized String line(int keyFilter) {
        String filter = "; key-event input filter " + (keyFilter == FILTER_ON ? "ON (every touch passes through system_server)" : keyFilter == FILTER_OFF ? "off" : "unknown (not read yet)");
        if (clicks == 0) return "PIN typing (DM1b): no key click seen with the PIN pad up yet" + filter;
        long calls = overTap + afterTap;
        return "PIN typing (DM1b): " + clicks + " key clicks; event age avg " + (ageSum / clicks) + " ms, max " + ageMax + " ms, " + late + " later than " + LATE_MS + " ms"
                + "; CPU clock when the click was handled (a little after the finger came down): " + clockText()
                + "; our calls into SystemUI around a tap (running at it " + overTap + ", started within " + WINDOW_MS + " ms after " + afterTap + "): " + calls
                + (calls == 0 ? "" : " (pad checks " + byKind[PAD] + ", pencil searches " + byKind[PENCIL] + ", power-menu scans " + byKind[SCAN] + "; " + callMs + " ms in all, longest " + callMax + " ms)")
                + filter;
    }
}
