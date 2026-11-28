# CHECKPOINT 1714 — read me first, then TASKS.md

**Written:** 2026-11-28T15:52:18Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `7470f968` (this checkpoint is the commit after it)

## Just done
DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + processes, no notification left, Kestrel browser notification seen) written into TASKS.md as DB1a-d; Kestrel repos attached read-only (Kestrel-Private cloned to /home/user/kestrel-private, Browser cloning to /home/user/tjshea90/browser)

## Do this next
DB1a: read /home/user/tjshea90/browser (grep startForeground / Notification / setOngoing / foregroundServiceType) for what Kestrel posts, then ShellHelper.notifPackages + ShellProtocol NOTIFPKGS parser + TaskOrigin.finish to see why it was not stopped; write research/DB1_RETURN_TIDY_2026-11-28.md BEFORE any code

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  5d72e97a ckpt 1713: DA1 FINISHED 2026-11-28: no product code changed, no release. Measured (runs
  4bf879b5 ckpt 1712: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #800 id 460924849
  be0acfae ckpt 1711: DA1b: pr2 run 3 prepared (true verify baseline via compile -m verify -f, sta
  15eb44cd ckpt 1710: DA1b: run #799 id 46091238924 RESULT: release apk profile pipeline WORKS (pr
  9b11c154 ckpt 1709: DA1: LESSONS.md section for this pass (profiler method, debuggable apk caps 
  7cb3367c ckpt 1708: DA1b: run #798 id 46086858124 FAILED in the workflow step 'Build the release
  13c38769 ckpt 1707: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #798 id 460868581
  12357dd7 ckpt 1706: DA1b: run #797 id 46084969954 (sections pr,pr2) read: PIN unlock = 9 ms main
  6a741e60 ckpt 1705: DA1: heartbeat armed (trig_01TAXAYoGyEPAhuzh7PzBQm8, cron 1 */2 * * *, first
  c3a5ca9d ckpt 1704: DA1b: findings of run #796 written (research/DA1_PERF_PROBE_2026-11-27.md, T
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
