# CHECKPOINT 1849 — read me first, then TASKS.md

**Written:** 2026-12-04T01:40:14Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `a398cca8` (this checkpoint is the commit after it)

## Just done
re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1), 47245220633 (#888 ad,rb,ul); product code unchanged since the gated 54dc1503

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. Read runs 47245214080 / 47245217486 / 47245220633 when completed (about 10-15 min from 01:39Z): J=$(gh api repos/tjshea90/launcher/actions/runs/<id>/jobs --jq '.jobs[0].id'); gh api repos/tjshea90/launcher/actions/jobs/$J/logs | grep -aE '===== RESULTS|[0-9TZ:.-]+ FAIL|INFO  UL16|INFO  VO E|NATIVE CRASH #[0-9]+ of'. (gh api returns HTTP 502 now and then: retry.) Artifacts: gh api repos/tjshea90/launcher/actions/runs/<id>/artifacts, then .../artifacts/<artifact id>/zip into a NEW scratchpad dir. All green -> release steps of ckpt 1846; a red -> see ckpt 1848.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
  8d4ea92c ckpt 1846: gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QU
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
  da46818f ckpt 1844: DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pe
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
  98553e0c ckpt 1840: DL1d: review fixes applied (newest-400 usage window with overflow, fold afte
  97b6a1e1 ckpt 1839: DL1d: QuietWiringTest (7) + QuietRulesTest (13) + ResumeTargetTest (20) gree
```
