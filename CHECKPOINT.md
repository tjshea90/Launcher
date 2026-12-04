# CHECKPOINT 1861 — read me first, then TASKS.md

**Written:** 2026-12-04T03:18:22Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `eb76a2a9` (this checkpoint is the commit after it)

## Just done
DN1a + DN1c ticked: Q1 answered per app, Q2 fixed on Kestrel's side (alpha127 released + recorded, run #329 id 47255678370). Both releases are out and recorded: Launcher v0.9.28 (run #69 id 47256176840), Kestrel G alpha127

## Do this next
ONLY Tj-blocked items remain: DM1d (tablet report after a laggy PIN moment: bash tools/tablet-intake.sh <file>, then read research/tablet/LATEST.md 'PIN typing (DM1b)' line incl. the key-event input filter state), DN1d (press the Back-to-custom tile after installing alpha127 + v0.9.28; if the Kestrel notification still shows send a report right after: 'Last run:' in Launcher control + the lock log line 'via tile (no helper)'), DK1f (deep-sleep A/B), YT Lite task 9 (rename/merge to main). Heartbeat trig_01N2H1duYNuLyaH2F6FkBPqR deleted at this checkpoint. Offer pending to Tj: switch the volume-code return method (return_m_volcode, default ON, keeps the key filter on in Quickstep mode) default OFF too, if he says so.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  eb76a2a9 ckpt 1860: v0.9.28 RELEASED and RECORDED: android.yml run #69 id 47256176840 green, Rel
  fa0e9d68 ckpt 1859: v0.9.28 (code 67) dispatched ONCE: android.yml full_build=true run #69 id 47
  5dc4bc51 ckpt 1858: gated v0.9.28 (code 67) and pushed it: the handoff self-test, the full unit 
  e946ae23 ckpt 1857: DM1e: reviewer report applied to the emulator scenario: N5 key probe now sto
  0d81a922 ckpt 1856: version 67 / 0.9.28 set; emulator run #889 id 47251367208 (section n, head 2
  21f54cda ckpt 1855: DM1e built: FailsafeKeys.KONAMI_DEFAULT=false (konami() reads it), Launcher 
  cd88cb90 ckpt 1854: DM1e written in Tj's words + FINDING: tablet reports 11-09/10 show failsafe_
  6b4a4a60 ckpt 1853: answered Tj's question what the Konami failsafe is (FailsafeKeys N5: Vol Up,
  e989eedd ckpt 1852: v0.9.27 RELEASED and RECORDED: android.yml run #68 id 47247425403 green, Rel
  360d6eb8 ckpt 1851: v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint gree
```
