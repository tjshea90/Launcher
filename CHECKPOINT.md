# CHECKPOINT 1853 — read me first, then TASKS.md

**Written:** 2026-12-04T02:08:58Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `e007f7dc` (this checkpoint is the commit after it)

## Just done
answered Tj's question what the Konami failsafe is (FailsafeKeys N5: Vol Up,Up,Down,Down,Back,Back,Up,Down within 20 s, custom mode + unlocked -> Quickstep; switch 'Key code anywhere in the custom launcher' in Launcher control > Safety, default ON; it keeps the key-event input filter on in custom mode = P4, inferred not measured; the filter also stays on while a lock-screen volume/Back handshake is selected)

## Do this next
NOTHING CLAUDE-OWNED, no heartbeat armed. WAITING ON TJ: install v0.9.27; tablet report after a laggy PIN moment (tools/tablet-intake.sh, read the 'PIN typing (DM1b)' line); P4 decision (Konami switch off as the test); DK1f A/B; task #9.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  e989eedd ckpt 1852: v0.9.27 RELEASED and RECORDED: android.yml run #68 id 47247425403 green, Rel
  360d6eb8 ckpt 1851: v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint gree
  8124b040 ckpt 1850: gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit 
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
  8d4ea92c ckpt 1846: gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QU
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
  da46818f ckpt 1844: DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pe
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
```

(4 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
