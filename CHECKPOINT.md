# CHECKPOINT 1846 — read me first, then TASKS.md

**Written:** 2026-12-04T01:09:13Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `d1074424` (this checkpoint is the commit after it)

## Just done
gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QUIET left (screen off)') and gear; one known emulator native crash in libhwui, healed, no FAIL. Run 883 (47237996218) FAILED ONLY at the runner: the ffmpeg setup action timed out after 4 min (no section ran): re-dispatched the same sections as run 885 (47240656012, x1,e1,b6,ad,an,fp,rb,ul,ul2) on d1074424 (docs-only diff from the gated 54dc1503). Run 884 (47237998400, base,legacy,o,ac,uf,rt,pf,vo) still running

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. Container was restarted once; the background watcher was lost and re-created. WAIT for runs 47237998400 (#884) and 47240656012 (#885, about 31 min from 01:07Z): gh api repos/tjshea90/launcher/actions/runs/<id> --jq .status = completed (retry on HTTP 502, it is transient); then read each: J=$(gh api repos/tjshea90/launcher/actions/runs/<id>/jobs --jq '.jobs[0].id'); gh api repos/tjshea90/launcher/actions/jobs/$J/logs | grep -aE '===== RESULTS|[0-9TZ:.-]+ FAIL|NATIVE CRASH #'. If #885 fails at the ffmpeg setup again, re-dispatch it (infra flake, not our code). Only when 882+884+885 are all green (0 FAIL): bump versionCode 66 / versionName 0.9.27 in app/build.gradle.kts, tick DL1c/d/e prerequisites + DM1b/c in TASKS.md, write the research-doc status lines (A11Y_COST and PIN_LAG), then bash ship.sh 'v0.9.27: quiet while unlocked + PIN typing counters', android.yml full_build=true via gh api (CLAUDE.md recipe), bash tools/record-release.sh v0.9.27 'note' only after green, Release link as plain text. THEN the plain-words answer to Tj (confirm=NO list, what quiet does and does not do, PIN lag P1-P7 findings + what changed + what the next report must show: the 'PIN typing (DM1b)' line, ask him to send a report after a lag; P4 input filter is his call; nothing run on the tablet). Delete the heartbeat after.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
  da46818f ckpt 1844: DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pe
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
  98553e0c ckpt 1840: DL1d: review fixes applied (newest-400 usage window with overflow, fold afte
  97b6a1e1 ckpt 1839: DL1d: QuietWiringTest (7) + QuietRulesTest (13) + ResumeTargetTest (20) gree
  6d37c9a2 ckpt 1838: DL1d: emulator section qu (NOT qm: qm exists = CG1f) + gate-map line + workf
  6a9faa5c ckpt 1837: DL1c: quiet-while-unlocked integrated in TjAccessibilityService (hold/evalua
  405862b0 ckpt 1836: DL1c: QuietRulesTest (12) + ResumeTargetTest (20) green, JVM only; service i
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
