# CHECKPOINT 1864 — read me first, then TASKS.md

**Written:** 2026-12-04T04:00:42Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `0060b8cf` (this checkpoint is the commit after it)

## Just done
DO1 ticked: yt-lite merged (main 4fe2f83 -> 2c162ce fast-forward, CI run #19 green, Release m9-skip-screen-reader-work with the APK, clients.json 200) and cleaned up (docs only: HANDOFF.md 153 KB -> 54 KB, history moved verbatim to docs/history, README/CLAUDE.md/NOTICE say merged, handoff-save run), docs on main as f67027a (run #20 green) and 471bed4 (run #21 building); repo description+topics refused by the proxy (403) so Tj pastes them

## Do this next
send Tj the plain-words report for 'Merge and clean up the yt lite repo' (Release link on its own line; description+topics text in yt-lite HANDOFF NEXT STEPS M10 item 2; old Releases + session branch left alone; nothing run on the tablet), check yt-lite CI run #21 id 47263148204 is green. Then WAITING ON Tj only: install Launcher v0.9.28 + Kestrel alpha127 and test the Back-to-custom-launcher tile, a tablet report after a laggy PIN moment (bash tools/tablet-intake.sh), the deep-sleep A/B (DK1f), the pending offer to turn the volume-code return method off by default. No heartbeat armed.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  ed1c5a00 ckpt 1863: DO1 (yt-lite merge): MERGED: git push origin 2c162ce:refs/heads/main fast-fo
  f2646891 ckpt 1862: DO1 written (Tj: Merge and clean up the yt lite repo): inspected yt-lite rea
  5e7ad016 ckpt 1861: DN1a + DN1c ticked: Q1 answered per app, Q2 fixed on Kestrel's side (alpha12
  eb76a2a9 ckpt 1860: v0.9.28 RELEASED and RECORDED: android.yml run #69 id 47256176840 green, Rel
  fa0e9d68 ckpt 1859: v0.9.28 (code 67) dispatched ONCE: android.yml full_build=true run #69 id 47
  5dc4bc51 ckpt 1858: gated v0.9.28 (code 67) and pushed it: the handoff self-test, the full unit 
  e946ae23 ckpt 1857: DM1e: reviewer report applied to the emulator scenario: N5 key probe now sto
  0d81a922 ckpt 1856: version 67 / 0.9.28 set; emulator run #889 id 47251367208 (section n, head 2
  21f54cda ckpt 1855: DM1e built: FailsafeKeys.KONAMI_DEFAULT=false (konami() reads it), Launcher 
  cd88cb90 ckpt 1854: DM1e written in Tj's words + FINDING: tablet reports 11-09/10 show failsafe_
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
