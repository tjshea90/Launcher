#!/usr/bin/env python3
"""fd_analyze.py - does the patch follow the stock power menu's fade-OUT, frame by frame? (FD1, emulator section fd)

Two independent sources, because the emulator's film alone is too coarse (its software renderer shows the stock scrim in ~100 ms steps):
  TRACE  atrace (tag view) shows when SystemUI's own animator really starts and ends and when SystemUI draws a frame; the helper's FDCLOSE line (debug builds) holds
         what the patch drew in every display frame. Both carry the uptime clock, so "patch minus stock" is known for every frame, whatever the renderer shows.
  FILM   tools/pt_analyze.py (close_max) is printed next to it by the scenario.

  python3 -I tools/fd_analyze.py <label> <atrace text> <helper log> --sui PID [--depth 0.20]
  python3 -I tools/fd_analyze.py --selftest
Prints: FDM label=.. began=<the start the helper computed> first=<SystemUI's first frame of the fade-out> (both ms after the sign) match=<same / late / early: is it the same display frame> anim=<the animator in the trace>
gone=<the window's removal> frames=<frames the patch drew> gap=<worst gap> suigap=<worst gap of SystemUI's own frames> scans=<node searches during the fade-out>/<ms they took> darkest= / brightest= <how far the patch is from the
stock curve in the worst DISPLAY frame, % of the screen's brightness, counting that a patch that is not redrawn stands still> off=<ms it is 3 % or more away>
The stock curve starts at SystemUI's first frame and is never moved: Android 10's ValueAnimator has the code for that (commitAnimationFrame) but nothing calls it (review of FD1; checked in the bytecode). An animator that ends later
than 300 ms after its first frame only means that its last frames came late.
"""

import re
import sys

CLOSE = 300.0
FRAME = 1000.0 / 60


def progress(t):
    """how much of the stock scrim is left t ms after the fade-out's first frame (LogAccelerateInterpolator(100, 0))"""
    if t <= 0:
        return 1.0
    if t >= CLOSE:
        return 0.0
    x = t / CLOSE
    return 1.0 - (1.0 - (1.0 - 100.0 ** -(1.0 - x)) / (1.0 - 0.01))


def parse_trace(text, sui):
    """-> (animator spans [(start, end)], SystemUI frame starts, vsync-app times), all in uptime ms."""
    off = 0.0
    m = re.search(r"\s(\d+\.\d+): tracing_mark_write: trace_event_clock_sync: parent_ts=(\d+\.\d+)", text)
    if m:
        off = float(m.group(2)) - float(m.group(1))
    spans, open_, frames, vs = [], {}, [], []
    for m in re.finditer(r"\s(\d+\.\d+): tracing_mark_write: ([SFBC])\|(\d+)\|([^|\n]*)(?:\|(-?\d+))?", text):
        t = (float(m.group(1)) + off) * 1000.0
        k, pid, name, cookie = m.group(2), int(m.group(3)), m.group(4), m.group(5)
        if k == "C" and name == "VSYNC-app":
            vs.append(t)
        if pid != sui:
            continue
        if k == "S" and name == "animator":
            open_[cookie] = t
        elif k == "F" and name == "animator" and cookie in open_:
            spans.append((open_.pop(cookie), t))
        elif k == "B" and name.startswith("Choreographer#doFrame"):
            frames.append(t)
    return spans, frames, vs


def analyse(sign, trace, spans, frames, vs, depth=0.20, gone=None):
    """sign = uptime ms of the sign; trace = [(ms after the sign, share of the open look the patch drew)]"""
    cand = [s for s in spans if sign - 60 <= s[0] <= sign + 200 and 200 <= s[1] - s[0] <= 900]
    if not cand:
        return {"error": "no fade-out animator of SystemUI near the sign (%d spans)" % len(spans)}
    # SystemUI may run other animators at the same moment (Home also closes its panels): the dialog's is the one that ends when its window goes away
    st, en = min(cand, key=lambda s: abs(s[0] - sign)) if gone is None else min(cand, key=lambda s: abs(s[1] - sign - gone))
    after = [f for f in frames if f >= st]   # a frame that began before the animator was started belongs to the touch, not to the fade-out
    first = after[0] if after else st
    grid = [v for v in vs if v <= first + 0.5]
    begin = grid[-1] if grid and first - grid[-1] < 40 else first   # the animator takes the display frame's own time as its start
    end_rel = begin + CLOSE - sign
    gaps = [b - a for a, b in zip(after, after[1:]) if a < en]
    # what is SEEN: in every display frame the patch shows what it drew LAST (a patch that is not redrawn stands still while the screen gets brighter); after its window's removal it rests
    held, t = [], (begin - sign) % FRAME
    while t <= end_rel + 2 * FRAME:
        p = 1.0
        for a, v in trace:
            if a <= t + 1:
                p = v
        if gone is not None and t > gone:
            p = 0.0
        held.append(depth * (progress(sign + t - begin) - p) * 100.0)
        t += FRAME
    off = FRAME * sum(1 for e in held if abs(e) >= 3.0)
    gaps = [b - a for a, b in zip(after, after[1:]) if a < en]
    return {"anim": "%+.0f/%+.0f" % (st - sign, en - sign), "first": first - sign, "begin": begin - sign, "suigap": "%.0f" % (max(gaps) if gaps else 0),
            "darkest": "%.1f" % min(min(held), 0.0), "brightest": "+%.1f" % max(max(held), 0.0), "off": "%.0f" % off}


def selftest():
    sui = 100
    begin, sign = 10008.0, 10000.0
    lines = ["x-1 ( 1) [0] .... 5.000000: tracing_mark_write: trace_event_clock_sync: parent_ts=5.000000"]
    def mark(t, s): lines.append("ui-100 ( 100) [0] .... %.6f: tracing_mark_write: %s" % (t / 1000.0, s))
    mark(begin - 8.3, "S|100|animator|7")
    for i in range(20):
        mark(begin + i * 16.6667 - 0.2, "C|50|VSYNC-app|%d" % (i % 2)); mark(begin + i * 16.6667 + 1, "B|100|Choreographer#doFrame")
    mark(begin + 301, "F|100|animator|7")
    spans, fr, vs = parse_trace("\n".join(lines), sui)
    assert len(spans) == 1 and len(fr) == 20 and len(vs) == 20, (spans, len(fr), len(vs))
    exact = [(begin - sign + i * 16.6667, progress(i * 16.6667)) for i in range(20)]
    a = analyse(sign, exact, spans, fr, vs)
    assert abs(a["begin"] - 8) < 1 and float(a["darkest"]) > -0.5 and float(a["brightest"]) < 0.5 and float(a["off"]) == 0, a
    late = analyse(sign, [(t, progress(t - 8 - 30)) for t, _ in exact], spans, fr, vs)   # a patch that runs 30 ms behind must be seen as late, whatever the animator's end says
    assert -9 < float(late["darkest"]) < -6 and float(late["brightest"]) < 0.5, late
    stuck = analyse(sign, [(17.0, 0.99), (134.0, 0.95)], spans, fr, vs, gone=356.0)   # two frames, then a scan blocks the thread until the window is gone
    assert float(stuck["darkest"]) < -18 and float(stuck["off"]) > 60, stuck
    old = [(t, max(0.10, progress(t + 12 - 40))) for t, _ in exact] + [(320.0, 0.10)]   # the model of v0.9.44: 40 ms after the click, a lead of 10, a floor of 10 %
    b = analyse(sign, old, spans, fr, vs)
    assert float(b["darkest"]) < -4, b
    print("fd_analyze selftest OK: exact model %s %%; model of v0.9.44 %s %%; 30 ms late %s %%; blocked by a scan %s %%" % (a["darkest"], b["darkest"], late["darkest"], stuck["darkest"]))
    return 0


def main(argv):
    if "--selftest" in argv:
        return selftest()
    if len(argv) < 3:
        print(__doc__)
        return 2
    label, tr, lg = argv[0], open(argv[1], errors="replace").read(), open(argv[2], errors="replace").read()
    sui = int(argv[argv.index("--sui") + 1])
    depth = float(argv[argv.index("--depth") + 1]) if "--depth" in argv else 0.20
    spans, frames, vs = parse_trace(tr, sui)
    n = 0
    for m in re.finditer(r"FDCLOSE sign=(\d+) began=(-?\d+) end=(\w+) endafter=(\d+) frames=(\d+) gap=(\d+) scans=(\S+) trace=([ 0-9:-]*)", lg):
        n += 1
        sign, began, how, gone, nf, gap, scans, tr_ = m.groups()
        pts = [(float(a), int(b) / 1000.0) for a, b in re.findall(r"(-?\d+):(\d+)", tr_)]
        r = analyse(float(sign), pts, spans, frames, vs, depth, float(gone) if how in ("removed", "scan") else None)
        if "error" in r:
            print("FDM label=%s began=%s gone=%s:%s frames=%s scans=%s error=%s" % (label, began, how, gone, nf, scans, r["error"]))
            continue
        d = int(began) - r["first"]
        print("FDM label=%s began=%s first=%+.0f match=%s anim=%s gone=%s:%s frames=%s gap=%s suigap=%s scans=%s darkest=%s brightest=%s off=%s" % (
            label, began, r["first"], "late" if d >= 9 else "early" if d <= -9 else "same", r["anim"], how, gone, nf, gap, r["suigap"], scans, r["darkest"], r["brightest"], r["off"]))
    if n == 0:
        print("FDM label=%s error=the patch did not follow this close (no FDCLOSE line)%s" % (label, "; SystemUI animators of 200-900 ms: " + ", ".join("%.0f+%.0f" % (s[0], s[1] - s[0]) for s in spans if 200 <= s[1] - s[0] <= 900) if spans else ""))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
