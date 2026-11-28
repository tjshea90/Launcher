# CHECKPOINT 1715 — read me first, then TASKS.md

**Written:** 2026-11-28T16:00:39Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `a470d8c7` (this checkpoint is the commit after it)

## Just done
DB1a findings written (Kestrel KeepReadyService = ongoing MIN foreground notification started in onStop, default 1 h; our cleanup is one-shot + origin-based; 4 ways it is missed)

## Do this next
DB1b design -> code: (1) PocketRules.tidy(via)/ReturnReset.run(c,pocket,tidy) for tile/icon whatever the Pocket switch says, switch tidy_return release ON/debug OFF in ControlActivity; (2) ShellProtocol PROCPKGS job + parseProcessPackages + ShellHelper.runningPackages; (3) stop list = origin+cards+notified+running with keep rules + bound-service guard; (4) verify pass (second look, deadline-first, skip packages with NEW task ids); (5) helper-less: always complete Recents clear on tidy; JVM tests first (fail before fix), then emulator section td with testnotifier hold-on-stop app

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  a470d8c7 ckpt 1714: DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + 
  5d72e97a ckpt 1713: DA1 FINISHED 2026-11-28: no product code changed, no release. Measured (runs
  4bf879b5 ckpt 1712: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #800 id 460924849
  be0acfae ckpt 1711: DA1b: pr2 run 3 prepared (true verify baseline via compile -m verify -f, sta
  15eb44cd ckpt 1710: DA1b: run #799 id 46091238924 RESULT: release apk profile pipeline WORKS (pr
  9b11c154 ckpt 1709: DA1: LESSONS.md section for this pass (profiler method, debuggable apk caps 
  7cb3367c ckpt 1708: DA1b: run #798 id 46086858124 FAILED in the workflow step 'Build the release
  13c38769 ckpt 1707: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #798 id 460868581
  12357dd7 ckpt 1706: DA1b: run #797 id 46084969954 (sections pr,pr2) read: PIN unlock = 9 ms main
  6a741e60 ckpt 1705: DA1: heartbeat armed (trig_01TAXAYoGyEPAhuzh7PzBQm8, cron 1 */2 * * *, first
```
