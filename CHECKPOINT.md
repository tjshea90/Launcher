# CHECKPOINT 1858 — read me first, then TASKS.md

**Written:** 2026-12-04T03:02:20Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `27f2f8ca` (this checkpoint is the commit after it)

## Just done
gated v0.9.28 (code 67) and pushed it: the handoff self-test, the full unit suite + lint
and the versionCode check all passed here. NOT yet built - GitHub has not been asked.

## Do this next
TRIGGER THE BUILD: mcp__github__actions_run_trigger, method run_workflow, workflow
android.yml, ref main, inputs {"full_build": "true"}. When that run is green,
confirm the Release is published (get_release_by_tag is enough) and then run:
  bash tools/record-release.sh v0.9.28 "v0.9.28: the Konami key code is OFF by default and a reset cannot turn it back on (the custom launcher's helper asks Android for the key-event input filter only when a key method is switched on); Launcher control says so"

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  e946ae23 ckpt 1857: DM1e: reviewer report applied to the emulator scenario: N5 key probe now sto
  0d81a922 ckpt 1856: version 67 / 0.9.28 set; emulator run #889 id 47251367208 (section n, head 2
  21f54cda ckpt 1855: DM1e built: FailsafeKeys.KONAMI_DEFAULT=false (konami() reads it), Launcher 
  cd88cb90 ckpt 1854: DM1e written in Tj's words + FINDING: tablet reports 11-09/10 show failsafe_
  6b4a4a60 ckpt 1853: answered Tj's question what the Konami failsafe is (FailsafeKeys N5: Vol Up,
  e989eedd ckpt 1852: v0.9.27 RELEASED and RECORDED: android.yml run #68 id 47247425403 green, Rel
  360d6eb8 ckpt 1851: v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint gree
  8124b040 ckpt 1850: gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit 
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
