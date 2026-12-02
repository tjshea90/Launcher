#!/usr/bin/env python3
"""pr3_table.py - turn the `INFO  PR3 ...` lines of an emulator.yml run of section pr3 (DE2 paired A/B) into one table.
Usage: python3 -I tools/pr3_table.py <job-log-file> [...]      (the job log: gh api repos/<owner>/<repo>/actions/jobs/<job id>/logs > file)
Rows: base1 / exp / base2 x compile state.  Cold = LaunchState COLD runs only (a run that reports HOT / WARM / UNKNOWN is not a cold start and is dropped);
a state with fewer than 5 cold runs or a native crash inside it is marked BAD. Numbers in KB (PSS) or ms (cold) or ticks of 10 ms (cpu)."""
import re, sys, statistics

def rows(path):
    out, sizes, crash = [], {}, 0
    for line in open(path, encoding="utf-8", errors="replace"):
        line = re.sub(r"^\S+Z ", "", line.rstrip("\n"))
        m = re.match(r"INFO  PR3 size (\w+): apk file (\d+) bytes; dex=(\d+).*?arsc=(\d+).*?entries: (\d+) bytes in (\d+) files", line)
        if m: sizes[m.group(1)] = m.groups()[1:]
        if line.startswith("INFO  NATIVE CRASH #") and "detail" not in line and "frames" not in line: crash += 1
        m = re.match(r"INFO  PR3 RESULT (\w+) ([\w-]+): cold median=\S+ ms, runs:(.*?) \| mem\(KB\)(.*)$", line)
        if not m: continue
        tag, st, runs, rest = m.groups()
        if any(o["tag"] == tag and o["st"] == st and o["_len"] >= len(line) for o in out): continue   # the same line shows twice in a job log (stream + RESULTS block, which cuts it): keep the longer
        out = [o for o in out if not (o["tag"] == tag and o["st"] == st)]
        cold = [int(x) for x in re.findall(r"(\d+)\(COLD\)", runs)]
        def g(k):
            mm = re.search(re.escape(k) + r"=(\d+)", rest); return int(mm.group(1)) if mm else None
        cpu = re.search(r"cpu_ticks=(\d+)", rest)
        jank = re.search(r"Janky frames: (\d+) \(([\d.]+)%\)", rest); tot = re.search(r"Total frames rendered: (\d+)", rest)
        odex = re.search(r"base\.odex=(\d+)", rest)
        out.append(dict(_len=len(line), tag=tag, st=st, n=len(cold), med=int(statistics.median(cold)) if cold else None, lo=min(cold) if cold else None,
                        total=g("TOTAL"), native=g("Native Heap"), code=g("Code"), java=g("Java Heap"), apk=g(".apk_mmap"), dex=g(".dex_mmap"), oat=g(".oat_mmap"), art=g(".art_mmap"),
                        cpu=int(cpu.group(1)) if cpu else None, jank=(jank.group(2) + "% of " + tot.group(1)) if jank and tot else "-", odex=int(odex.group(1)) if odex else None))
    return out, sizes, crash

for p in sys.argv[1:]:
    r, sizes, crash = rows(p)
    print("##", p.split("/")[-1], "| native crashes seen in the log:", crash)
    for k, v in sizes.items(): print(f"   size {k}: apk {v[0]}  dex {v[1]}  arsc {v[2]}  entries {v[3]} B / {v[4]} files")
    print("| tag | state | cold n | median ms | best ms | PSS total | Native | Code | Java | .apk | .dex | .oat | .art | cpu ticks | janky | odex B |")
    print("| :- | :- | -: | -: | -: | -: | -: | -: | -: | -: | -: | -: | -: | -: | :- | -: |")
    for x in r:
        bad = " BAD" if x["n"] < 5 else ""
        if "CRASHED" in x.get("_raw", ""): bad += " CRASHED"
        print(f"| {x['tag']} | {x['st']}{bad} | {x['n']} | {x['med']} | {x['lo']} | {x['total']} | {x['native']} | {x['code']} | {x['java']} | {x['apk']} | {x['dex']} | {x['oat']} | {x['art']} | {x['cpu']} | {x['jank']} | {x['odex']} |")
