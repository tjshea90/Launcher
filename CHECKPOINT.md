# CHECKPOINT 1837 — read me first, then TASKS.md

**Written:** 2026-12-03T23:42:00Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `898ac2f9` (this checkpoint is the commit after it)

## Just done
DL1c: quiet-while-unlocked integrated in TjAccessibilityService (hold/evaluate/enter/leave/fold/read-back, hooks in lockReceiver, prefWatch, closeDialogs, connect, unbind), switch in Launcher control, report line; compiles, QuietRulesTest 13 green (trig_017utQUN61FrvnN5BgFShWzw)

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. NEXT: (1) gate-map.txt entry qm + emulator_scenario.sh section qm (dumpsys accessibility eventTypes/feedbackType empty while quiet, back to full after screen off) + tools/test_handoff.sh agreement; (2) JVM test for the service source pins (hooks present, no polling) if cheap; (3) /code-review high; (4) tools/gate.sh; (5) ship.sh, android.yml full_build, record-release.sh; (6) final plain-words answer to Tj. Gradle: ':app:testDebugUnitTest --tests ...' only.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  405862b0 ckpt 1836: DL1c: QuietRulesTest (12) + ResumeTargetTest (20) green, JVM only; service i
  460c3000 ckpt 1835: DL1c in progress: QuietRules.java + QuietRulesTest.java written, ResumeTarge
  3043d5f1 ckpt 1834: DL1: confirm answer + new finding (setServiceInfo changes feedbackType at ru
  9e63d34f ckpt 1833: cross-repo state 2026-12-03 23:10Z: YT Lite 1.7.0 built+docs pushed (tubehau
  21bd8593 ckpt 1832: cross-repo state 2026-12-03 22:35Z: YT Lite plan M9 written in tubehaus-go H
  16d772c1 ckpt 1831: DL1 written: Tj's go-ahead for launcher deep sleep (off in unlocked mode, on
  6b58b820 ckpt 1830: AX1/DK1 round finished 2026-12-03: browser alpha126 released and recorded; c
  f9ee7b08 ckpt 1829: cross-repo state 2026-12-03 21:30Z: browser alpha126 shipped + recorded (run
  00a67483 ckpt 1828: DK1 decided and written: research/A11Y_COST_2026-12-03.md DECISION section (
  ec1dc48a ckpt 1827: cross-repo state 2026-12-03 21:10Z: browser alpha126 gated+pushed+DISPATCHED
```

(10 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
