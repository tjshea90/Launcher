# CHECKPOINT 1851 — read me first, then TASKS.md

**Written:** 2026-12-04T01:55:56Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `8124b040` (this checkpoint is the commit after it)

## Just done
v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint green) and pushed at 8124b040; android.yml full_build dispatched: run 47247425403 (#68), in progress

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. When run 47247425403 is completed + success: gh api repos/tjshea90/launcher/releases/tags/v0.9.27 --jq '.html_url, (.assets[]|.name)'; then bash tools/record-release.sh v0.9.27 'v0.9.27: quiet while unlocked (helper unlisted for other apps while the stock launcher is unlocked and settled, no unbind) + PIN typing counters + no pad check / pencil search for a key press with the pad up; android.yml run #68 id 47247425403 green' (ONLY after green; build.gradle.kts must still say 0.9.27), tick DL1e in TASKS.md (release link), ckpt, then the plain-words answer to Tj (confirm=NO list; quiet while unlocked what/limits; PIN lag findings P1-P7, what changed, what the next report must show = the 'PIN typing (DM1b)' line, ask him to send a report right after a lag; P4 input filter his call; gate = CI emulator, nothing run on the tablet) with the Release link as plain text on its own line, then delete_trigger the heartbeat. If the run is red: read its log (gh api repos/tjshea90/launcher/actions/jobs/<job>/logs | grep -aE 'error|FAIL'), fix, do not record.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  8124b040 ckpt 1850: gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit 
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
  8d4ea92c ckpt 1846: gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QU
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
  da46818f ckpt 1844: DM1b+DM1c built and JVM-tested: PinTypingStats (new, 6 tests), EventNoise.pe
  a949a10e ckpt 1843: DM1a audit written: research/PIN_LAG_2026-12-04.md (P1 pad confirm per event
  d4d63501 ckpt 1842: DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line afte
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
```
