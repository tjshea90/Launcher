#!/usr/bin/env python3
"""GO1 (section gb): sums the atrace sections of ONE process from an `atrace --async_stop` text dump.

Usage: python3 -I tools/gb_trace.py <trace.txt> <pid> [top_n]
Prints one line:  sections=<n> main_ms=<sum of top-level main-thread sections> rt_ms=<RenderThread top-level> top=<name:ms:count;...>
"top" lists the section names (any depth, any thread of the pid) with the largest total time, so a reader can see what the first
app-drawer open spends its time on (RV CreateView / RV OnBindView = views made or bound, inflate, Choreographer#doFrame, DrawFrame, Upload ...).
--selftest checks the parser on a tiny made-up trace.
"""
import re
import sys
from collections import defaultdict

LINE = re.compile(r'^\s*(?P<task>.+?)-(?P<tid>\d+)\s+\(\s*(?P<tgid>[\d-]+)\)\s+\[\d+\]\s+\S+\s+(?P<ts>\d+\.\d+):\s+tracing_mark_write:\s+(?P<msg>.*)$')
LINE_NOTGID = re.compile(r'^\s*(?P<task>.+?)-(?P<tid>\d+)\s+\[\d+\]\s+\S+\s+(?P<ts>\d+\.\d+):\s+tracing_mark_write:\s+(?P<msg>.*)$')


def parse(lines, pid):
    stacks = defaultdict(list)        # tid -> [(name, start)]
    total = defaultdict(float)        # name -> ms
    count = defaultdict(int)
    main_ms = rt_ms = 0.0
    n = 0
    names = {}
    for ln in lines:
        m = LINE.match(ln) or LINE_NOTGID.match(ln)
        if not m:
            continue
        tid = int(m.group('tid'))
        task = m.group('task').strip()
        names[tid] = task
        ts = float(m.group('ts')) * 1000.0
        msg = m.group('msg').strip()
        if msg.startswith('B|'):
            parts = msg.split('|', 2)
            if len(parts) < 3 or parts[1] != str(pid):
                continue
            stacks[tid].append((parts[2], ts))
        elif msg.startswith('E'):
            parts = msg.split('|')
            if len(parts) > 1 and parts[1] and parts[1] != str(pid):
                continue
            if not stacks[tid]:
                continue
            name, st = stacks[tid].pop()
            d = ts - st
            total[name] += d
            count[name] += 1
            n += 1
            if not stacks[tid]:
                if tid == pid:
                    main_ms += d
                elif 'RenderThread' in task:
                    rt_ms += d
    return n, main_ms, rt_ms, total, count


def fmt(n, main_ms, rt_ms, total, count, top_n=8):
    top = sorted(total.items(), key=lambda kv: -kv[1])[:top_n]
    t = ';'.join(f"{k.replace(' ', '_')[:40]}:{v:.1f}:{count[k]}" for k, v in top)
    return f"sections={n} main_ms={main_ms:.1f} rt_ms={rt_ms:.1f} top={t}"


def selftest():
    tr = [
        ' com.tj.launcher-100   (  100) [001] ...1   10.000000: tracing_mark_write: B|100|Choreographer#doFrame',
        ' com.tj.launcher-100   (  100) [001] ...1   10.001000: tracing_mark_write: B|100|RV CreateView',
        ' com.tj.launcher-100   (  100) [001] ...1   10.004000: tracing_mark_write: E|100',
        ' com.tj.launcher-100   (  100) [001] ...1   10.010000: tracing_mark_write: E|100',
        '     RenderThread-105   (  100) [002] ...1   10.011000: tracing_mark_write: B|100|DrawFrame',
        '     RenderThread-105   (  100) [002] ...1   10.016000: tracing_mark_write: E|100',
        '     other-200   (  200) [002] ...1   10.011000: tracing_mark_write: B|200|DrawFrame',
        '     other-200   (  200) [002] ...1   10.019000: tracing_mark_write: E|200',
    ]
    n, mm, rt, tot, cnt = parse(tr, 100)
    assert n == 3, n
    assert abs(mm - 10.0) < 1e-6, mm
    assert abs(rt - 5.0) < 1e-6, rt
    assert abs(tot['RV CreateView'] - 3.0) < 1e-6
    print("gb_trace selftest OK:", fmt(n, mm, rt, tot, cnt))


if __name__ == '__main__':
    if len(sys.argv) > 1 and sys.argv[1] == '--selftest':
        selftest()
        sys.exit(0)
    if len(sys.argv) < 3:
        print(__doc__)
        sys.exit(2)
    with open(sys.argv[1], errors='replace') as f:
        res = parse(f, int(sys.argv[2]))
    print(fmt(*res, top_n=int(sys.argv[3]) if len(sys.argv) > 3 else 8))
