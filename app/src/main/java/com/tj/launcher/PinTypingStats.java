package com.tj.launcher;

/**
 * DM1b (Tj, 2026-12-04: "Sometimes on the lock screen, it is laggy when I'm typing the pin"). Nothing in the repo could say WHAT is late while a PIN is typed, so the tablet report gets one line that decides between
 * the candidates of research/PIN_LAG_2026-12-04.md: (1) our own calls into SystemUI's UI thread (pad check, pencil search, power-menu scan) that overlap a tap or start right after it, (2) the helper's own
 * thread being late (the age of a click event when it reaches us), (3) the CPU sitting at its lowest clock when the finger comes down, (4) the key-event input filter being on (every touch passes through system_server).
 * No behaviour change: plain counters on the main thread, pure and JVM-tested. A click is one SystemUI VIEW_CLICKED event while the PIN pad is known to be up (a key of the pad or its Enter).
 */
public final class PinTypingStats {
    /** our calls that START this long after a click's own time (or were still running at that time) count as "around the tap" */
    public static final long WINDOW_MS = 150L;
    /** an event that reached us later than this was waiting for something (our own thread, or the system) */
    public static final long LATE_MS = 100L;
    public static final int PAD = 0, PENCIL = 1, SCAN = 2;

    private long clicks, ageSum, ageMax, late;
    private long clockReadings, clockUnreadable, clockAtLowest, clockMin = Long.MAX_VALUE, clockMax;
    private long overTap, afterTap, callMs, callMax;
    private final long[] byKind = new long[3];
    private long lastClickAt = Long.MIN_VALUE / 2;
    private int lastKind = -1;
    private long lastStart, lastEnd = Long.MIN_VALUE / 2;

    /** Pure: is {@code curKhz} at the lowest clock the CPU has ({@code minKhz})? Unknown values (<= 0) are never "lowest". */
    public static boolean atLowest(long curKhz, long minKhz) { return curKhz > 0 && minKhz > 0 && curKhz <= minKhz + minKhz / 10; }

    /**
     * One click of the pad reached the helper. {@code eventAt}: the event's own time (uptime ms), {@code handledAt}: when this thread got to it; {@code curKhz} / {@code minKhz}: the CPU clock now and its lowest
     * (-1 = unreadable).
     */
    public void onClick(long eventAt, long handledAt, long curKhz, long minKhz) {
        clicks++;
        long age = Math.max(0, handledAt - eventAt);
        ageSum += age; if (age > ageMax) ageMax = age; if (age > LATE_MS) late++;
        if (curKhz > 0) {
            clockReadings++; if (curKhz < clockMin) clockMin = curKhz; if (curKhz > clockMax) clockMax = curKhz;
            if (atLowest(curKhz, minKhz)) clockAtLowest++;
        } else clockUnreadable++;
        lastClickAt = eventAt;
        if (lastKind >= 0 && lastEnd >= eventAt) add(lastKind, lastEnd - lastStart, true);   // a call that was still running when the finger came down (it is handled before this event: same thread)
    }

    /** One of our calls into SystemUI's windows ({@code kind}) ran from {@code start} to {@code end} (uptime ms). */
    public void onCall(int kind, long start, long end) {
        if (kind < 0 || kind >= byKind.length) return;
        lastKind = kind; lastStart = start; lastEnd = end;
        if (start >= lastClickAt && start - lastClickAt <= WINDOW_MS) add(kind, end - start, false);
    }

    private void add(int kind, long ms, boolean overlapped) {
        ms = Math.max(0, ms);
        if (overlapped) overTap++; else afterTap++;
        byKind[kind]++; callMs += ms; if (ms > callMax) callMax = ms;
    }

    /** The line for the tablet report. {@code keyFilterOn}: Android's accessibility input filter is installed for this helper (every touch passes through system_server's main thread). */
    public String line(boolean keyFilterOn) {
        String filter = "; key-event input filter " + (keyFilterOn ? "ON (every touch passes through system_server)" : "off");
        if (clicks == 0) return "PIN typing (DM1b): no key click seen with the PIN pad up yet" + filter;
        long calls = overTap + afterTap;
        return "PIN typing (DM1b): " + clicks + " key clicks; event age avg " + (ageSum / clicks) + " ms, max " + ageMax + " ms, " + late + " later than " + LATE_MS + " ms"
                + "; CPU clock at the click: " + (clockReadings == 0 ? "unreadable (" + clockUnreadable + ")" : "lowest in " + clockAtLowest + " of " + clockReadings + " (" + (clockMin / 1000) + "-" + (clockMax / 1000) + " MHz seen)" + (clockUnreadable == 0 ? "" : ", " + clockUnreadable + " unreadable"))
                + "; our calls into SystemUI around a tap (running at it " + overTap + ", started within " + WINDOW_MS + " ms after " + afterTap + "): " + calls
                + (calls == 0 ? "" : " (pad checks " + byKind[PAD] + ", pencil searches " + byKind[PENCIL] + ", power-menu scans " + byKind[SCAN] + "; " + callMs + " ms in all, longest " + callMax + " ms)")
                + filter;
    }
}
