# CHECKPOINT 1825 — read me first, then TASKS.md

**Written:** 2026-12-03T20:28:48Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `e863eeb9` (this checkpoint is the commit after it)

## Just done
DK1a: launcher service facts verified against code + Tj's own tablet report; design (soft mute default ON via pure A11yProfile + setServiceInfo, hard off opt-in) written to research/A11Y_COST_2026-12-03.md; nothing coded yet

## Do this next
DK1a rest: read ProfileSession, RouterActivity, ReturnTile, ReturnMethods, AnimationSpeedup, tools/gate-map.txt + tools/emulator_scenario.sh (how a section reads dumpsys accessibility); then code app/src/main/java/com/tj/launcher/A11yProfile.java (pure) + A11yProfileTest + glue in TjAccessibilityService (applyProfile, SCREEN_OFF first line, Mode.set hook). Parallel: linkmeter FloatingPhoneAccess/FloatingPhone/CallWatch read (LM1), browser research/A11Y_REVIEWS_2026-12-03.md claim table + PageA11y AUTO = off unless screen reader even when no service is on yet. Heartbeat trig_017AmLwDveEDrbNwXQeGFHz2

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  eea98408 ckpt 1824: DK1 written: Tj's accessibility request (launcher part + five other-AI revie
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
