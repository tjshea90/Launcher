# CHECKPOINT 1716 — read me first, then TASKS.md

**Written:** 2026-11-28T16:03:30Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `243dc22a` (this checkpoint is the commit after it)

## Just done
DB1: research/DB1_RETURN_TIDY_2026-11-28.md written (Kestrel KeepReadyService evidence, 4 ways our return misses it, decisions: tidy on every tile/icon return + switch tidy_return release ON/debug OFF, stop list from facts incl. new PROCPKGS helper job, second look, helper-less complete Recents clear, bound-service guard); nothing coded yet

## Do this next
WRITE THE FAILING JVM TESTS FIRST in app/src/test/java/com/tj/launcher/: TidyRulesTest.java (new; PocketRules.tidy(switchOn,via), TidyRules.stopList(origin,cards,notified,running,facts), TidyRules.secondLook(...) skipping new task ids, bound-service guard), ShellProtocolTest additions (isProcPkgs + parseProcessPackages on toybox 'ps -A -o USER,NAME' text); run 'bash tools/gradle.sh testDebugUnitTest --tests com.tj.launcher.TidyRulesTest' to see them FAIL (compile error counts); then implement: TidyRules.java + PocketRules.tidy, ShellProtocol/ShellServer/ShellHelper PROCPKGS, ReturnReset.run(c,pocket,tidy)+runInvisible+tidyStop+tidyVerify+killApps, ProfileSession.returnToCustom passes tidy, ControlActivity toggle tidy_return; then testnotifier hold mode + emulator section td + gate-map.txt + emulator.yml description; read research/DB1_RETURN_TIDY_2026-11-28.md first

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  3c09a442 ckpt 1715: DB1a findings written (Kestrel KeepReadyService = ongoing MIN foreground not
  a470d8c7 ckpt 1714: DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + 
  5d72e97a ckpt 1713: DA1 FINISHED 2026-11-28: no product code changed, no release. Measured (runs
  4bf879b5 ckpt 1712: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #800 id 460924849
  be0acfae ckpt 1711: DA1b: pr2 run 3 prepared (true verify baseline via compile -m verify -f, sta
  15eb44cd ckpt 1710: DA1b: run #799 id 46091238924 RESULT: release apk profile pipeline WORKS (pr
  9b11c154 ckpt 1709: DA1: LESSONS.md section for this pass (profiler method, debuggable apk caps 
  7cb3367c ckpt 1708: DA1b: run #798 id 46086858124 FAILED in the workflow step 'Build the release
  13c38769 ckpt 1707: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #798 id 460868581
  12357dd7 ckpt 1706: DA1b: run #797 id 46084969954 (sections pr,pr2) read: PIN unlock = 9 ms main
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
