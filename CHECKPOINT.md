# CHECKPOINT 1859 — read me first, then TASKS.md

**Written:** 2026-12-04T03:04:04Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `5dc4bc51` (this checkpoint is the commit after it)

## Just done
v0.9.28 (code 67) dispatched ONCE: android.yml full_build=true run #69 id 47256176840 on 5dc4bc51; tiered gate before it all green (runs 890/891/892: 42/31/43 PASS, 0 FAIL; the reviewer's prediction held: nothing stored showed want=false has=true then key filter OFF, so the check reads want=)

## Do this next
1) wait for run 47256176840 (gh api repos/tjshea90/launcher/actions/runs/47256176840 --jq .status); 2) gh api repos/tjshea90/launcher/releases/tags/v0.9.28 --jq '.html_url, (.assets[]|.name)'; 3) bash tools/record-release.sh v0.9.28 with the identical note from the ship.sh log (only after green); 4) tick DM1e + DN1b/DN1c in TASKS with run ids, ckpt; 5) Kestrel run 47255678370 (alpha127): same routine in /home/user/browser (tag kestrel-g-v0.3.0-alpha127, record-release with docs/handoff/ALPHA127_RELEASE_NOTE.txt); 6) answer Tj in plain words (Q1 per app, Q2 + both Release links, Konami correction, volcode offer, what was NOT run on the tablet); 7) delete heartbeat trig_01N2H1duYNuLyaH2F6FkBPqR when both are recorded and only Tj-blocked items remain.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  5dc4bc51 ckpt 1858: gated v0.9.28 (code 67) and pushed it: the handoff self-test, the full unit 
  e946ae23 ckpt 1857: DM1e: reviewer report applied to the emulator scenario: N5 key probe now sto
  0d81a922 ckpt 1856: version 67 / 0.9.28 set; emulator run #889 id 47251367208 (section n, head 2
  21f54cda ckpt 1855: DM1e built: FailsafeKeys.KONAMI_DEFAULT=false (konami() reads it), Launcher 
  cd88cb90 ckpt 1854: DM1e written in Tj's words + FINDING: tablet reports 11-09/10 show failsafe_
  6b4a4a60 ckpt 1853: answered Tj's question what the Konami failsafe is (FailsafeKeys N5: Vol Up,
  e989eedd ckpt 1852: v0.9.27 RELEASED and RECORDED: android.yml run #68 id 47247425403 green, Rel
  360d6eb8 ckpt 1851: v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint gree
  8124b040 ckpt 1850: gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit 
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
```
