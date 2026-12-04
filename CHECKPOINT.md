# CHECKPOINT 1852 — read me first, then TASKS.md

**Written:** 2026-12-04T02:00:12Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `9aea005e` (this checkpoint is the commit after it)

## Just done
v0.9.27 RELEASED and RECORDED: android.yml run #68 id 47247425403 green, Release https://github.com/tjshea90/Launcher/releases/tag/v0.9.27 (Launcher 9.8 MB, Eleven, PhoneGuide APKs), BUILDLOG line written; TASKS DL1/DL1c/DL1d/DL1e and DM1b/DM1c ticked with the gate evidence; heartbeat trig_017utQUN61FrvnN5BgFShWzw DELETED (rule 6: nothing Claude-owned is left)

## Do this next
NOTHING CLAUDE-OWNED IS LEFT; no heartbeat is armed. WAITING ON TJ: (1) install v0.9.27 from the Release page; (2) after a laggy PIN moment send the tablet report (bash tools/tablet-intake.sh <file>, then read research/tablet/LATEST.md: the 'PIN typing (DM1b)' line decides DM1d: our calls into SystemUI around a tap vs event age vs CPU clock vs input filter; CG1B E2 follows only if pad checks still run at taps); (3) say whether other apps feel lighter with the helper quiet while unlocked. Standing: DK1f A/B (YT Lite 1.6.0 about screen, both accessibility services off), task #9 (rename repo / merge branch to main, Tj's). P4 (accessibility input filter on all day by the Konami failsafe default / volume methods) is Tj's decision: switch is in Launcher control. At the start of the next long job arm ONE heartbeat again (CLAUDE.md Auto-resume).

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  360d6eb8 ckpt 1851: v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint gree
  8124b040 ckpt 1850: gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit 
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
  8d4ea92c ckpt 1846: gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QU
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
  da46818f ckpt 1844: DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pe
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
