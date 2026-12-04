# CHECKPOINT 1844 — read me first, then TASKS.md

**Written:** 2026-12-04T00:30:33Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `dfd5822a` (this checkpoint is the commit after it)

## Just done
DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pencilSearchOnEvent also drops content changes while the pad is up and no cover is shown + new padConfirmOnEvent (EventNoiseTest 17), service wiring (pinStatsClick first in onAccessibilityEvent, onCall in bouncerShown/updatePencil/evaluate, keyFilterOn, perfLine) + PinTypingWiringTest 4; QU12 loosened after run 881's lock log (SCREEN_ON arrives 24 ms before SCREEN_OFF on the CI emulator); TASKS DL1/DM1 updated honestly (no ticks without the gate)

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. NEXT IN ORDER: (1) /code-review high on the DM1 diff only (EventNoise.java, PinTypingStats.java, TjAccessibilityService.java hunks marked DM1b/DM1c) then apply real findings; (2) bash tools/test_handoff.sh + bash tools/gradle.sh ':app:testDebugUnitTest' (whole app suite, detached, until-loop on exit=) and ':app:lintDebug' as ship.sh does; (3) bash tools/gate.sh v0.9.26 -> dispatch the printed runs with gh api -X POST repos/tjshea90/launcher/actions/workflows/emulator.yml/dispatches -f ref=ccr-08246583-9xx85y -f 'inputs[sections]=<list>' (3 runs, ~30 min each; include qu so the corrected QU12 runs; fl/b6 film the pencil after a cancelled pad: they are the residual risk of CG1B E1); read each with gh api .../runs/<id>/jobs then .../jobs/<job>/logs | grep -aE '===== RESULTS|FAIL'; (4) only when green: tick DL1c/d + DM1b/c in TASKS.md, bash ship.sh 'v0.9.27 quiet while unlocked + PIN typing counters', android.yml full_build via gh api, record-release; (5) plain-words answer to Tj (confirm=NO list; quiet-while-unlocked what/limits; PIN lag: what was found P1-P7, what changed, what the next tablet report must show: the 'PIN typing (DM1b)' line, ask Tj to send it after a lag; P4 input filter = his call, Konami failsafe/volume methods in Launcher control; nothing run on the tablet); delete heartbeat after

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
  98553e0c ckpt 1840: DL1d: review fixes applied (newest-400 usage window with overflow, fold afte
  97b6a1e1 ckpt 1839: DL1d: QuietWiringTest (7) + QuietRulesTest (13) + ResumeTargetTest (20) gree
  6d37c9a2 ckpt 1838: DL1d: emulator section qu (NOT qm: qm exists = CG1f) + gate-map line + workf
  6a9faa5c ckpt 1837: DL1c: quiet-while-unlocked integrated in TjAccessibilityService (hold/evalua
  405862b0 ckpt 1836: DL1c: QuietRulesTest (12) + ResumeTargetTest (20) green, JVM only; service i
  460c3000 ckpt 1835: DL1c in progress: QuietRules.java + QuietRulesTest.java written, ResumeTarge
  3043d5f1 ckpt 1834: DL1: confirm answer + new finding (setServiceInfo changes feedbackType at ru
```

(7 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
