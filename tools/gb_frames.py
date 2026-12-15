#!/usr/bin/env python3
"""GO1 (Tj, 2026-12-15): read one `dumpsys gfxinfo <pkg> framestats` dump and print ONE line of numbers.

Usage: python3 -I tools/gb_frames.py <dump file>
Prints: frames=<n> janky=<n> jank_pct=<x> p50=<ms> p90=<ms> p99=<ms> fs_rows=<n> burst_ms=<ms> burst_frames=<n> worst_ms=<ms>
- frames / janky / percentiles: the summary lines gfxinfo keeps since the last `reset` (all frames).
- fs_rows / burst_*: the framestats table (last 120 frames at most): the FIRST burst of frames (gap between frames < 120 ms)
  = how long one animation (for example the app drawer opening) kept the launcher's renderer busy, first frame start to last frame end.
- worst_ms: the slowest single frame in the table (FrameCompleted - IntendedVsync).
Self-test: python3 -I tools/gb_frames.py --selftest
"""
import re
import sys


def parse(text):
    out = {}
    m = re.search(r"Total frames rendered:\s*(\d+)", text)
    out["frames"] = int(m.group(1)) if m else -1
    m = re.search(r"Janky frames:\s*(\d+)\s*\(([\d.]+)%\)", text)
    out["janky"] = int(m.group(1)) if m else -1
    out["jank_pct"] = float(m.group(2)) if m else -1.0
    for p in ("50", "90", "99"):
        m = re.search(p + r"th percentile:\s*(\d+)ms", text)
        out["p" + p] = int(m.group(1)) if m else -1
    rows = []
    cols = None
    inside = False
    for line in text.splitlines():
        line = line.strip()
        if line.startswith("---PROFILEDATA---"):
            inside = not inside
            cols = None
            continue
        if not inside or not line:
            continue
        parts = [p for p in line.split(",") if p != ""]
        if cols is None:
            if parts and parts[0] == "Flags":
                cols = parts
            continue
        try:
            vals = [int(x) for x in parts]
        except ValueError:
            continue
        if len(vals) < len(cols):
            continue
        r = dict(zip(cols, vals))
        if r.get("Flags", 0) != 0:   # non-zero flags = a frame that does not count (window change, first draw after a resize)
            continue
        if r.get("IntendedVsync", 0) <= 0 or r.get("FrameCompleted", 0) <= 0:
            continue
        rows.append((r["IntendedVsync"], r["FrameCompleted"]))
    rows.sort()
    out["fs_rows"] = len(rows)
    if rows:
        start = rows[0][0]
        end = rows[0][1]
        n = 1
        for iv, fc in rows[1:]:
            if iv - end > 120_000_000:
                break
            end = max(end, fc)
            n += 1
        out["burst_ms"] = round((end - start) / 1e6, 1)
        out["burst_frames"] = n
        out["worst_ms"] = round(max(fc - iv for iv, fc in rows) / 1e6, 1)
    else:
        out["burst_ms"] = -1
        out["burst_frames"] = 0
        out["worst_ms"] = -1
    return out


def fmt(d):
    keys = ["frames", "janky", "jank_pct", "p50", "p90", "p99", "fs_rows", "burst_ms", "burst_frames", "worst_ms"]
    return " ".join(f"{k}={d[k]}" for k in keys)


def selftest():
    hdr = "Flags,IntendedVsync,Vsync,OldestInputEvent,NewestInputEvent,HandleInputStart,AnimationStart,PerformTraversalsStart,DrawStart,SyncQueued,SyncStart,IssueDrawCommandsStart,SwapBuffers,FrameCompleted,DequeueBufferDuration,QueueBufferDuration,"
    def row(iv, fc, flags=0):
        return f"{flags},{iv},{iv},0,0,0,0,0,0,0,0,0,0,{fc},0,0,"
    ms = 1_000_000
    body = [row(1000 * ms, 1010 * ms), row(1016 * ms, 1030 * ms), row(1033 * ms, 1060 * ms), row(1050 * ms, 1055 * ms, flags=1), row(2000 * ms, 2005 * ms)]
    text = ("Total frames rendered: 10\nJanky frames: 2 (20.00%)\n50th percentile: 9ms\n90th percentile: 21ms\n99th percentile: 40ms\n"
            "---PROFILEDATA---\n" + hdr + "\n" + "\n".join(body) + "\n---PROFILEDATA---\n")
    d = parse(text)
    assert d["frames"] == 10 and d["janky"] == 2 and d["jank_pct"] == 20.0, d
    assert d["p90"] == 21 and d["fs_rows"] == 4, d
    assert d["burst_frames"] == 3 and d["burst_ms"] == 60.0, d
    assert d["worst_ms"] == 27.0, d
    print("gb_frames selftest OK")


if __name__ == "__main__":
    if len(sys.argv) > 1 and sys.argv[1] == "--selftest":
        selftest()
        sys.exit(0)
    try:
        with open(sys.argv[1], encoding="utf-8", errors="replace") as f:
            print(fmt(parse(f.read())))
    except Exception as e:  # never break the scenario
        print(f"frames=? error={type(e).__name__}")
