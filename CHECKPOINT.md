# CHECKPOINT 1850 — read me first, then TASKS.md

**Written:** 2026-12-04T01:54:09Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `16b52dc8` (this checkpoint is the commit after it)

## Just done
gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit suite + lint
and the versionCode check all passed here. NOT yet built - GitHub has not been asked.

## Do this next
TRIGGER THE BUILD: mcp__github__actions_run_trigger, method run_workflow, workflow
android.yml, ref main, inputs {"full_build": "true"}. When that run is green,
confirm the Release is published (get_release_by_tag is enough) and then run:
  bash tools/record-release.sh v0.9.27 "v0.9.27: quiet while unlocked (the helper is unlisted for other apps while the stock launcher is unlocked and settled, no unbind) + PIN typing counters (report line) + no pad check or pencil search for a key press while the PIN pad is up"

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
  8d4ea92c ckpt 1846: gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QU
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
  da46818f ckpt 1844: DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pe
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
  98553e0c ckpt 1840: DL1d: review fixes applied (newest-400 usage window with overflow, fold afte
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
