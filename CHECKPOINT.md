# CHECKPOINT 1843 — read me first, then TASKS.md

**Written:** 2026-12-04T00:23:22Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `3db3f881` (this checkpoint is the commit after it)

## Just done
DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event, P2 pencil whole-tree search per content change while the pad is up = CG1B E1 never built, P3 trackUnlockKey, P4 input filter on all day via Konami default, P5 extra windows, P6 CPU clock, P7 other services); run 881 (qu with lock-log diagnostics) pending

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. NEXT IN ORDER: (1) read run 47235076776 (qu #881): JOB=$(gh api repos/tjshea90/launcher/actions/runs/47235076776/jobs --jq .jobs[0].id); gh api repos/tjshea90/launcher/actions/jobs/$JOB/logs | grep -aE '===== RESULTS|FAIL|INFO  QU' -> read the INFO 'QU: the screen before the key' line (lock log order of SCREEN_OFF/SCREEN_ON): if the helper really never leaves at SCREEN_OFF fix TjAccessibilityService.lockReceiver (DL1 block :3213-3218, quietHold/quietLeave :1899-1976); if the emulator orders it differently loosen QU12 to what is seen and say so; (2) DM1b+DM1c in the SAME release as DL1 (one gate): DM1c = CG1B E1 in EventNoise.pencilSearchOnEvent (drop the CLICK restriction: no pencil search while pad up and no cover) + new pure EventNoise.padConfirmOnEvent(type, fromSystemUi, pinPadUp) used in onAccessibilityEvent before scheduleLockUpdate (TAS:94) + trackUnlockKey first for a pad click (TAS:95-96); DM1b = report line 'PIN typing' (per key click: event age, CPU clock via /sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq, our SystemUI calls within 150 ms after it) in perfLine TAS:4012; JVM tests in EventNoiseTest + a pin in QuietWiringTest style; (3) TASKS DL1c-e + DM1 ticks, research doc status log; (4) /code-review high, bash tools/gate.sh v0.9.26 (3 runs), ship.sh, android.yml full_build, record-release; (5) answer Tj in plain words: confirm=NO list, quiet-while-unlocked, PIN-lag findings + what the next tablet report must show; delete heartbeat

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
  98553e0c ckpt 1840: DL1d: review fixes applied (newest-400 usage window with overflow, fold afte
  97b6a1e1 ckpt 1839: DL1d: QuietWiringTest (7) + QuietRulesTest (13) + ResumeTargetTest (20) gree
  6d37c9a2 ckpt 1838: DL1d: emulator section qu (NOT qm: qm exists = CG1f) + gate-map line + workf
  6a9faa5c ckpt 1837: DL1c: quiet-while-unlocked integrated in TjAccessibilityService (hold/evalua
  405862b0 ckpt 1836: DL1c: QuietRulesTest (12) + ResumeTargetTest (20) green, JVM only; service i
  460c3000 ckpt 1835: DL1c in progress: QuietRules.java + QuietRulesTest.java written, ResumeTarge
  3043d5f1 ckpt 1834: DL1: confirm answer + new finding (setServiceInfo changes feedbackType at ru
  9e63d34f ckpt 1833: cross-repo state 2026-12-03 23:10Z: YT Lite 1.7.0 built+docs pushed (tubehau
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
