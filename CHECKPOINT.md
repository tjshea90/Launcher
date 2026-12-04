# CHECKPOINT 1848 — read me first, then TASKS.md

**Written:** 2026-12-04T01:38:37Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `badff1a2` (this checkpoint is the commit after it)

## Just done
scenario: UL16 now counts only STRAYCUSTOM lines newer than the section start (the 48 KB lock log ring drops older lines while ul writes, so the whole-log before/after count changed without a redirect), VO5 allows the 4th reconnect when the launcher process restarted before phase E (prints both pids), volog saves why a process ended (events/crash buffers); handoff test 54 green; about to re-run vo, e1 and ad,rb,ul as three runs

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. Dispatch emulator.yml sections 'vo', 'e1', 'ad,rb,ul' on ccr-08246583-9xx85y (three runs), read each with the gh api recipe; the product code is unchanged since 54dc1503 (only tools/emulator_scenario.sh + docs differ). If UL16 now fails with an INFO line 'UL16: STRAYCUSTOM lines written since the section started' showing a line, that is a REAL redirect: investigate TAS strayCustom (3440-3490) and whether quiet/DM1 caused it before any release. If vo shows pids 16216->16471 again, read vo-events-*.txt in the artifact for the cause. e1 failing again with ResolverActivity = the known native crash class (rerun once more). When all three are green with run #882 green, finish the release steps of ckpt 1846.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
  8d4ea92c ckpt 1846: gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QU
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
  da46818f ckpt 1844: DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pe
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
  98553e0c ckpt 1840: DL1d: review fixes applied (newest-400 usage window with overflow, fold afte
  97b6a1e1 ckpt 1839: DL1d: QuietWiringTest (7) + QuietRulesTest (13) + ResumeTargetTest (20) gree
  6d37c9a2 ckpt 1838: DL1d: emulator section qu (NOT qm: qm exists = CG1f) + gate-map line + workf
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
